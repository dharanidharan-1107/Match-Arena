package com.hexaware.matcharena.main;

import com.hexaware.matcharena.dao.InMemoryMatchArenaService;
import com.hexaware.matcharena.dao.MatchArenaAnalytics;
import com.hexaware.matcharena.dao.MatchmakingPipeline;
import com.hexaware.matcharena.entity.CasualStrategy;
import com.hexaware.matcharena.entity.LeaderboardEntry;
import com.hexaware.matcharena.entity.MatchFormationResult;
import com.hexaware.matcharena.entity.MatchResult;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.entity.RegionQueueStats;
import com.hexaware.matcharena.exception.MatchNotFoundException;
import com.hexaware.matcharena.exception.PlayerBannedException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Console demonstration for Sprint 3:
 * - IMatchArenaService in-memory operations
 * - Custom exception handling (PlayerNotFoundException, PlayerBannedException)
 * - In-memory Stream analytics
 * - Real-time simulated pipeline (Virtual Threads, ArrayBlockingQueue, Scheduled sweep,
 *   CompletableFuture.allOf aggregation & fan-out, and end-to-end latency metrics)
 */
public class SimulationDemo {

    private static final List<String> REGIONS = List.of("NA", "EU", "ASIA", "SA", "OCE");

    public static void main(String[] args) {
        runDemo();
    }

    public static void runDemo() {
        System.out.println("============================================================");
        System.out.println("  MATCH ARENA - SPRINT 3 ADVANCED PROGRAMMING DEMO");
        System.out.println("============================================================");

        demonstrateServiceAndExceptions();
        demonstrateInMemoryAnalytics();
        demonstrateRealTimePipeline();

        System.out.println("\n============================================================");
        System.out.println("  Sprint 3 Simulation & Service Demo Completed");
        System.out.println("============================================================");
    }

    private static void demonstrateServiceAndExceptions() {
        System.out.println("\n[1] In-Memory IMatchArenaService & Custom Exceptions");
        System.out.println("------------------------------------------------------------");

        InMemoryMatchArenaService service = new InMemoryMatchArenaService();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 1; i <= 5; i++) {
            service.registerPlayer(new Player(
                    i, "player_" + i, "p" + i + "@matcharena.io", "NA",
                    1500 + (i * 10), i, 1, "ONLINE", now.minusDays(5), now));
        }

        try {
            service.enqueuePlayer(9999, "NA");
        } catch (PlayerNotFoundException e) {
            System.out.println("Caught PlayerNotFoundException: " + e.getMessage());
        } catch (PlayerBannedException e) {
            System.out.println("Unexpected ban error: " + e.getMessage());
        }

        try {
            service.banPlayer(5, Duration.ofHours(2), "Match dodging");
            service.enqueuePlayer(5, "NA");
        } catch (PlayerBannedException e) {
            System.out.println("Caught PlayerBannedException: " + e.getMessage());
        } catch (PlayerNotFoundException e) {
            System.out.println("Unexpected not found error: " + e.getMessage());
        }

        try {
            service.unbanPlayer(5);
            for (int i = 1; i <= 4; i++) {
                service.enqueuePlayer(i, "NA");
            }
            MatchFormationResult formed = service.formMatch("NA");
            System.out.println("Formed match in memory: " + formed);

            MatchResult result = service.submitMatchResult(formed.getMatch().getMatchId(), 1);
            System.out.println("Submitted match result: matchId=" + result.getMatchId()
                    + ", winnerId=" + result.getWinnerId());

            int winnerId = result.getWinnerId();
            Player updated = service.updateRating(winnerId, formed.getMatch().getMatchId());
            System.out.println("Updated winner rating: playerId=" + updated.getPlayerId()
                    + ", newRating=" + updated.getSkillRating());

            List<LeaderboardEntry> top = service.getLeaderboardSnapshot("NA", 3);
            System.out.println("Regional NA Leaderboard Top 3:");
            for (LeaderboardEntry entry : top) {
                System.out.println("  #" + entry.getRankPosition()
                        + " playerId=" + entry.getPlayerId()
                        + " rating=" + entry.getSkillRating()
                        + " winRate=" + entry.getWinRate() + "%");
            }
        } catch (PlayerNotFoundException | PlayerBannedException | MatchNotFoundException e) {
            System.err.println("Service error: " + e.getMessage());
        }
    }

    private static void demonstrateInMemoryAnalytics() {
        System.out.println("\n[2] In-Memory Analytics (Java Streams & Lambdas)");
        System.out.println("------------------------------------------------------------");

        LocalDateTime now = LocalDateTime.now();
        List<Player> players = List.of(
                new Player(1, "alpha", "alpha@ma.io", "NA", 1820, 20, 5, "ONLINE", now, now),
                new Player(2, "bravo", "bravo@ma.io", "EU", 1950, 25, 4, "IN_MATCH", now, now),
                new Player(3, "charlie", "charlie@ma.io", "ASIA", 1600, 10, 8, "ONLINE", now, now),
                new Player(4, "delta", "delta@ma.io", "NA", 1740, 14, 6, "BANNED", now, now)
        );

        List<MatchmakingQueue> entries = List.of(
                new MatchmakingQueue(1, 1, "NA", 1820, now.minusSeconds(120), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 3, "ASIA", 1600, now.minusSeconds(15), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 4, "NA", 1740, now.minusSeconds(95), "WAITING", "RANKED")
        );

        System.out.println("ONLINE players count: "
                + MatchArenaAnalytics.getPlayersByStatus(players, "ONLINE").size());
        System.out.println("Queue depth by region: "
                + MatchArenaAnalytics.getQueueDepthByRegion(entries));
        System.out.println("Long-waiting players (>= 60s): "
                + MatchArenaAnalytics.getLongWaitingPlayers(entries, now, Duration.ofSeconds(60)).size());
        System.out.println("Top 2 players: " + MatchArenaAnalytics.getTopPlayers(players, 2)
                .stream().map(Player::getUsername).toList());
    }

    private static void demonstrateRealTimePipeline() {
        System.out.println("\n[3] Real-Time Pipeline Simulation (500 Players / 5 Regions)");
        System.out.println("------------------------------------------------------------");

        InMemoryMatchArenaService service = new InMemoryMatchArenaService(new CasualStrategy());
        LocalDateTime now = LocalDateTime.now();
        int totalPlayers = 500;
        List<Player> simulatedPlayers = new ArrayList<>(totalPlayers);

        for (int i = 1; i <= totalPlayers; i++) {
            String region = REGIONS.get((i - 1) % REGIONS.size());
            int rating = 1200 + ThreadLocalRandom.current().nextInt(400);
            Player p = new Player(i, "sim_user_" + i, "sim" + i + "@ma.io", region,
                    rating, 0, 0, "ONLINE", now, now);
            simulatedPlayers.add(p);
        }
        service.registerPlayers(simulatedPlayers);

        try (MatchmakingPipeline pipeline = new MatchmakingPipeline(service, 512, 8, 50L, 60L)) {
            pipeline.start(8);
            pipeline.submitSimulatedPlayers(simulatedPlayers, 5).join();

            long deadline = System.currentTimeMillis() + 10_000L;
            while (pipeline.getMetrics().getMatchedPlayerCount() < totalPlayers
                    && System.currentTimeMillis() < deadline) {
                Thread.sleep(25);
            }

            Map<String, RegionQueueStats> regionStats = pipeline
                    .aggregateRegionalQueuesAsync(REGIONS, LocalDateTime.now()).join();

            System.out.println("Pipeline Latency Metrics: " + pipeline.getMetrics());
            System.out.println("Remaining Regional Queue Stats: " + regionStats.values());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
