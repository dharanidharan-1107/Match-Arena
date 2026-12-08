package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for RankedStrategy covering TC01, TC02, and TC03 scenarios.
 */
public class RankedStrategyTest {

    @Test
    public void testFormsBalancedMatchWhenEnoughCompatiblePlayers() {
        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> queue = List.of(
                new MatchmakingQueue(1, 11, "NA", 1500, now.minusSeconds(10), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 12, "NA", 1540, now.minusSeconds(10), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 13, "NA", 1480, now.minusSeconds(10), "WAITING", "RANKED"),
                new MatchmakingQueue(4, 14, "NA", 1520, now.minusSeconds(10), "WAITING", "RANKED")
        );

        RankedStrategy strategy = new RankedStrategy();
        List<MatchFormationResult> results = strategy.formMatches(queue, now);

        assertEquals(1, results.size());
        MatchFormationResult result = results.get(0);
        assertEquals(4, result.getParticipants().size());
        assertEquals("RANKED", result.getMatch().getMatchType());
        assertTrue(result.getTeamRatingDelta() <= strategy.getMaxTeamAvgDiff());
    }

    @Test
    public void testTooFewCompatiblePlayersLeavesQueueUnchanged() {
        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> queue = List.of(
                new MatchmakingQueue(1, 21, "NA", 1200, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 22, "NA", 1500, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 23, "NA", 1900, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(4, 24, "NA", 2300, now.minusSeconds(5), "WAITING", "RANKED")
        );

        RankedStrategy strategy = new RankedStrategy();
        List<MatchFormationResult> results = strategy.formMatchesAndClaim(queue, now);

        assertTrue(results.isEmpty(), "No match should be forced when skill gaps exceed band");
        assertTrue(queue.stream().allMatch(MatchmakingQueue::isWaiting), "Queue entries must remain WAITING");
    }

    @Test
    public void testWideningSkillBandMatchesLongWaitingPlayer() {
        LocalDateTime now = LocalDateTime.now();
        RankedStrategy strategy = new RankedStrategy();

        // Fresh queue entries (5s wait -> +/-100 band): spread 175 is too wide
        List<MatchmakingQueue> freshQueue = List.of(
                new MatchmakingQueue(1, 31, "EU", 1400, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 32, "EU", 1450, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 33, "EU", 1520, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(4, 34, "EU", 1575, now.minusSeconds(5), "WAITING", "RANKED")
        );
        assertTrue(strategy.formMatches(freshQueue, now).isEmpty());

        // After 120s wait -> band widens to 100 + (4 * 25) = 200 -> spread 175 matches
        List<MatchmakingQueue> waitedQueue = List.of(
                new MatchmakingQueue(1, 31, "EU", 1400, now.minusSeconds(120), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 32, "EU", 1450, now.minusSeconds(120), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 33, "EU", 1520, now.minusSeconds(120), "WAITING", "RANKED"),
                new MatchmakingQueue(4, 34, "EU", 1575, now.minusSeconds(120), "WAITING", "RANKED")
        );
        assertEquals(1, strategy.formMatches(waitedQueue, now).size());
    }
}
