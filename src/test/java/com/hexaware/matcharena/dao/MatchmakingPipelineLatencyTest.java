package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.CasualStrategy;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.entity.RegionQueueStats;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 test for TC10: 2,000 simulated concurrent players across 5 regions
 * must all be placed into formed matches with end-to-end latency under 15 seconds.
 */
public class MatchmakingPipelineLatencyTest {

    @Test
    public void testTwoThousandPlayersAcrossFiveRegionsMatchUnderFifteenSeconds() throws Exception {
        List<String> regions = List.of("NA", "EU", "ASIA", "SA", "OCE");
        InMemoryMatchArenaService service = new InMemoryMatchArenaService(new CasualStrategy());
        LocalDateTime now = LocalDateTime.now();

        int totalPlayers = 2000;
        List<Player> players = new ArrayList<>(totalPlayers);
        for (int i = 1; i <= totalPlayers; i++) {
            String region = regions.get((i - 1) % regions.size());
            int rating = 1200 + ThreadLocalRandom.current().nextInt(500);
            players.add(new Player(i, "load_p_" + i, "load" + i + "@ma.io", region,
                    rating, 0, 0, "ONLINE", now, now));
        }
        service.registerPlayers(players);

        try (MatchmakingPipeline pipeline = new MatchmakingPipeline(service, 2048, 8, 50L, 120L)) {
            pipeline.start(8);
            long wallStartMs = System.currentTimeMillis();
            pipeline.submitSimulatedPlayers(players, 5).join();

            long deadline = wallStartMs + 15_000L;
            while (pipeline.getMetrics().getMatchedPlayerCount() < totalPlayers
                    && System.currentTimeMillis() < deadline) {
                Thread.sleep(20);
            }

            Map<String, RegionQueueStats> stats = pipeline
                    .aggregateRegionalQueuesAsync(regions, LocalDateTime.now()).join();

            assertEquals(totalPlayers, pipeline.getMetrics().getMatchedPlayerCount(),
                    "All 2,000 simulated players must be placed into matches");
            assertEquals(totalPlayers / 4, pipeline.getMetrics().getMatchesFormedCount());
            assertEquals(totalPlayers, pipeline.getMetrics().getNotificationCount());
            assertTrue(pipeline.getMetrics().getMaxLatencyMs() < 15_000L,
                    "End-to-end latency must stay under 15 seconds, was: "
                            + pipeline.getMetrics().getMaxLatencyMs() + "ms");
            assertEquals(5, stats.size());
        }
    }
}
