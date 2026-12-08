package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.LatencyMetrics;
import com.hexaware.matcharena.entity.MatchFormationResult;
import com.hexaware.matcharena.entity.MatchNotification;
import com.hexaware.matcharena.entity.MatchParticipant;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.entity.QueueJoinEvent;
import com.hexaware.matcharena.entity.RegionQueueStats;
import com.hexaware.matcharena.exception.PlayerBannedException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Real-time matchmaking pipeline orchestrator using Java concurrency primitives:
 * - Virtual threads for QueueJoinProducer sessions
 * - ArrayBlockingQueue for bounded intake backpressure
 * - ExecutorService worker pool for queue consumption and match formation
 * - ScheduledExecutorService for periodic skill-band widening sweeps
 * - CompletableFuture.allOf for concurrent regional queue aggregation and match-found fan-out
 */
public class MatchmakingPipeline implements AutoCloseable {

    public static final int DEFAULT_QUEUE_CAPACITY = 1024;
    public static final int DEFAULT_WORKER_THREADS = 8;
    public static final long DEFAULT_SWEEP_INTERVAL_SECONDS = 10L;

    private final InMemoryMatchArenaService service;
    private final BlockingQueue<QueueJoinEvent> boundedQueue;
    private final ExecutorService workerPool;
    private final ExecutorService fanOutPool;
    private final ScheduledExecutorService sweepScheduler;
    private final LatencyMetrics metrics = new LatencyMetrics();
    private final Map<Integer, Long> joinNanoByPlayer = new ConcurrentHashMap<>();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicInteger sweepCycles = new AtomicInteger(0);
    private volatile Consumer<MatchNotification> notificationListener = n -> { };
    private final long sweepIntervalMillis;
    private final long sweepVirtualWaitBoostSeconds;

    public MatchmakingPipeline(InMemoryMatchArenaService service) {
        this(service, DEFAULT_QUEUE_CAPACITY, DEFAULT_WORKER_THREADS,
                TimeUnit.SECONDS.toMillis(DEFAULT_SWEEP_INTERVAL_SECONDS), 0L);
    }

    public MatchmakingPipeline(InMemoryMatchArenaService service,
                               int queueCapacity,
                               int workerThreads,
                               long sweepIntervalMillis,
                               long sweepVirtualWaitBoostSeconds) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null");
        }
        if (queueCapacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive");
        }
        if (workerThreads <= 0) {
            throw new IllegalArgumentException("Worker threads must be positive");
        }
        this.service = service;
        this.boundedQueue = new ArrayBlockingQueue<>(queueCapacity);
        this.workerPool = Executors.newFixedThreadPool(workerThreads);
        this.fanOutPool = Executors.newVirtualThreadPerTaskExecutor();
        this.sweepScheduler = Executors.newSingleThreadScheduledExecutor();
        this.sweepIntervalMillis = Math.max(20L, sweepIntervalMillis);
        this.sweepVirtualWaitBoostSeconds = Math.max(0L, sweepVirtualWaitBoostSeconds);
    }

    public void setNotificationListener(Consumer<MatchNotification> listener) {
        this.notificationListener = (listener != null) ? listener : n -> { };
    }

    /**
     * Starts worker consumers and the scheduled skill-band widening sweep job.
     */
    public void start(int consumerCount) {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        int consumers = Math.max(1, consumerCount);
        for (int i = 0; i < consumers; i++) {
            workerPool.submit(this::consumeLoop);
        }
        sweepScheduler.scheduleAtFixedRate(
                this::runWideningSweep,
                sweepIntervalMillis,
                sweepIntervalMillis,
                TimeUnit.MILLISECONDS
        );
    }

    /**
     * Spawns one virtual thread per player via QueueJoinProducer to simulate concurrent queue joins.
     */
    public CompletableFuture<Void> submitSimulatedPlayers(List<Player> players, int maxJitterMs) {
        return CompletableFuture.runAsync(() -> {
            try (ExecutorService virtualProducers = Executors.newVirtualThreadPerTaskExecutor()) {
                for (Player player : players) {
                    virtualProducers.submit(new QueueJoinProducer(
                            player.getPlayerId(),
                            player.getRegion(),
                            boundedQueue,
                            maxJitterMs
                    ));
                }
            }
        });
    }

    /**
     * Computes live queue depth and average wait time across all supplied regions concurrently.
     */
    public CompletableFuture<Map<String, RegionQueueStats>> aggregateRegionalQueuesAsync(
            List<String> regions, LocalDateTime now) {
        LocalDateTime reference = (now != null) ? now : LocalDateTime.now();
        if (regions == null || regions.isEmpty()) {
            return CompletableFuture.completedFuture(Map.of());
        }

        List<CompletableFuture<RegionQueueStats>> futures = new ArrayList<>(regions.size());
        for (String region : regions) {
            futures.add(CompletableFuture.supplyAsync(() -> {
                List<MatchmakingQueue> waiting = service.getWaitingQueueEntries(region);
                double avgWait = waiting.stream()
                        .mapToLong(e -> e.getWaitSeconds(reference))
                        .average()
                        .orElse(0.0);
                return new RegionQueueStats(region, waiting.size(), avgWait);
            }, fanOutPool));
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(ignored -> {
                    Map<String, RegionQueueStats> statsMap = new LinkedHashMap<>();
                    for (CompletableFuture<RegionQueueStats> f : futures) {
                        RegionQueueStats stats = f.join();
                        statsMap.put(stats.getRegion(), stats);
                    }
                    return statsMap;
                });
    }

    /**
     * Notifies every matched player concurrently using CompletableFuture.allOf and records latency.
     */
    public CompletableFuture<Void> fanOutMatchNotifications(MatchFormationResult formation) {
        if (formation == null) {
            return CompletableFuture.completedFuture(null);
        }
        List<MatchParticipant> participants = formation.getParticipants();
        List<CompletableFuture<Void>> futures = new ArrayList<>(participants.size());

        for (MatchParticipant participant : participants) {
            futures.add(CompletableFuture.runAsync(() -> {
                Long joinNano = joinNanoByPlayer.remove(participant.getPlayerId());
                long latencyMs = (joinNano != null)
                        ? TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - joinNano)
                        : 0L;
                metrics.recordNotification(latencyMs);
                MatchNotification notification = new MatchNotification(
                        formation.getMatch().getMatchId(),
                        participant.getPlayerId(),
                        participant.getTeam(),
                        formation.getMatch().getRegion(),
                        latencyMs
                );
                notificationListener.accept(notification);
            }, fanOutPool));
        }

        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    /**
     * Runs one widening sweep pass across all active regions, draining any newly compatible matches.
     */
    public void runWideningSweep() {
        int cycle = sweepCycles.incrementAndGet();
        LocalDateTime effectiveNow = LocalDateTime.now().plusSeconds(cycle * sweepVirtualWaitBoostSeconds);
        for (String region : service.getActiveRegions()) {
            drainRegionMatches(region, effectiveNow);
        }
    }

    private void consumeLoop() {
        while (running.get() || !boundedQueue.isEmpty()) {
            try {
                QueueJoinEvent event = boundedQueue.poll(25, TimeUnit.MILLISECONDS);
                if (event == null) {
                    continue;
                }
                joinNanoByPlayer.put(event.getPlayerId(), event.getProducedNanoTime());
                service.enqueuePlayer(event.getPlayerId(), event.getRegion());
                metrics.recordEnqueued();
                drainRegionMatches(event.getRegion(), LocalDateTime.now());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (PlayerNotFoundException | PlayerBannedException ignored) {
                // Invalid/banned join attempts are skipped safely by workers
            }
        }
    }

    private void drainRegionMatches(String region, LocalDateTime referenceTime) {
        while (true) {
            MatchFormationResult formed = service.formMatchAt(region, referenceTime);
            if (formed == null) {
                break;
            }
            metrics.recordMatchFormed(formed.getParticipants().size());
            fanOutMatchNotifications(formed).join();
        }
    }

    public LatencyMetrics getMetrics() {
        return metrics;
    }

    public BlockingQueue<QueueJoinEvent> getBoundedQueue() {
        return boundedQueue;
    }

    public int getSweepCycles() {
        return sweepCycles.get();
    }

    @Override
    public void close() {
        running.set(false);
        sweepScheduler.shutdownNow();
        workerPool.shutdown();
        try {
            workerPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        fanOutPool.close();
    }
}
