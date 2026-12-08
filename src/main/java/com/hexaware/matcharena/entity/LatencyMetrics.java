package com.hexaware.matcharena.entity;

import java.util.Arrays;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe latency and throughput instrumentation for the real-time matchmaking pipeline.
 */
public class LatencyMetrics {

    private final AtomicInteger enqueuedCount = new AtomicInteger(0);
    private final AtomicInteger matchedPlayerCount = new AtomicInteger(0);
    private final AtomicInteger matchesFormedCount = new AtomicInteger(0);
    private final AtomicInteger notificationCount = new AtomicInteger(0);
    private final ConcurrentLinkedQueue<Long> latenciesMs = new ConcurrentLinkedQueue<>();

    public void recordEnqueued() {
        enqueuedCount.incrementAndGet();
    }

    public void recordMatchFormed(int participantCount) {
        matchesFormedCount.incrementAndGet();
        matchedPlayerCount.addAndGet(participantCount);
    }

    public void recordNotification(long latencyMs) {
        notificationCount.incrementAndGet();
        latenciesMs.add(Math.max(0L, latencyMs));
    }

    public int getEnqueuedCount() {
        return enqueuedCount.get();
    }

    public int getMatchedPlayerCount() {
        return matchedPlayerCount.get();
    }

    public int getMatchesFormedCount() {
        return matchesFormedCount.get();
    }

    public int getNotificationCount() {
        return notificationCount.get();
    }

    public long getMaxLatencyMs() {
        return latenciesMs.stream().mapToLong(Long::longValue).max().orElse(0L);
    }

    public long getMinLatencyMs() {
        return latenciesMs.stream().mapToLong(Long::longValue).min().orElse(0L);
    }

    public double getAverageLatencyMs() {
        return latenciesMs.stream().mapToLong(Long::longValue).average().orElse(0.0);
    }

    public long getP95LatencyMs() {
        long[] sorted = latenciesMs.stream().mapToLong(Long::longValue).sorted().toArray();
        if (sorted.length == 0) {
            return 0L;
        }
        int index = (int) Math.ceil(sorted.length * 0.95) - 1;
        return sorted[Math.max(0, Math.min(sorted.length - 1, index))];
    }

    @Override
    public String toString() {
        return "LatencyMetrics{" +
                "enqueued=" + getEnqueuedCount() +
                ", matchesFormed=" + getMatchesFormedCount() +
                ", matchedPlayers=" + getMatchedPlayerCount() +
                ", notifications=" + getNotificationCount() +
                ", avgMs=" + String.format("%.2f", getAverageLatencyMs()) +
                ", p95Ms=" + getP95LatencyMs() +
                ", maxMs=" + getMaxLatencyMs() +
                '}';
    }
}
