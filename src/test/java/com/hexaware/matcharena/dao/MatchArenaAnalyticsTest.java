package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for TC08: In-memory Stream analytics with normal data, ties, and empty/null edge cases.
 */
public class MatchArenaAnalyticsTest {

    @Test
    public void testGetPlayersByStatusAndEmptyEdgeCases() {
        LocalDateTime now = LocalDateTime.now();
        List<Player> players = List.of(
                new Player(1, "p_one", "p1@ma.io", "NA", 1400, 5, 2, "ONLINE", now, now),
                new Player(2, "p_two", "p2@ma.io", "NA", 1600, 8, 1, "OFFLINE", now, now),
                new Player(3, "p_three", "p3@ma.io", "EU", 1500, 3, 4, "ONLINE", now, now)
        );

        List<Player> online = MatchArenaAnalytics.getPlayersByStatus(players, "online");
        assertEquals(2, online.size());
        assertTrue(MatchArenaAnalytics.getPlayersByStatus(List.of(), "ONLINE").isEmpty());
        assertTrue(MatchArenaAnalytics.getPlayersByStatus(null, "ONLINE").isEmpty());
    }

    @Test
    public void testGetQueueDepthByRegion() {
        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> entries = List.of(
                new MatchmakingQueue(1, 10, "NA", 1400, now, "WAITING", "RANKED"),
                new MatchmakingQueue(2, 11, "na", 1450, now, "WAITING", "RANKED"),
                new MatchmakingQueue(3, 12, "EU", 1500, now, "WAITING", "CASUAL")
        );

        Map<String, Long> depth = MatchArenaAnalytics.getQueueDepthByRegion(entries);
        assertEquals(2L, depth.get("NA"));
        assertEquals(1L, depth.get("EU"));
        assertTrue(MatchArenaAnalytics.getQueueDepthByRegion(List.of()).isEmpty());
    }

    @Test
    public void testGetLongWaitingPlayers() {
        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> entries = List.of(
                new MatchmakingQueue(1, 1, "NA", 1500, now.minusSeconds(120), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 2, "NA", 1500, now.minusSeconds(10), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 3, "NA", 1500, now.minusSeconds(200), "MATCHED", "RANKED")
        );

        List<MatchmakingQueue> longWaiters = MatchArenaAnalytics.getLongWaitingPlayers(
                entries, now, Duration.ofSeconds(60));
        assertEquals(1, longWaiters.size());
        assertEquals(1, longWaiters.get(0).getPlayerId());
        assertTrue(MatchArenaAnalytics.getLongWaitingPlayers(List.of(), now, Duration.ofSeconds(60)).isEmpty());
    }

    @Test
    public void testGetTopPlayersHandlesTiesAndEmptyList() {
        LocalDateTime now = LocalDateTime.now();
        List<Player> players = List.of(
                new Player(1, "tie_lower_wins", "t1@ma.io", "NA", 1800, 10, 2, "ONLINE", now, now),
                new Player(2, "tie_higher_wins", "t2@ma.io", "NA", 1800, 15, 2, "ONLINE", now, now),
                new Player(3, "top_star", "t3@ma.io", "EU", 2100, 30, 1, "ONLINE", now, now),
                new Player(4, "rookie", "t4@ma.io", "ASIA", 1200, 1, 5, "ONLINE", now, now)
        );

        List<Player> top3 = MatchArenaAnalytics.getTopPlayers(players, 3);
        assertEquals(3, top3.size());
        assertEquals(3, top3.get(0).getPlayerId());
        assertEquals(2, top3.get(1).getPlayerId());
        assertEquals(1, top3.get(2).getPlayerId());
        assertTrue(MatchArenaAnalytics.getTopPlayers(List.of(), 5).isEmpty());
        assertTrue(MatchArenaAnalytics.getTopPlayers(players, 0).isEmpty());
    }
}
