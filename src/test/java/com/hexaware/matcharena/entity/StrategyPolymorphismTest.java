package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests verifying TC06: polymorphic execution of RankedStrategy and CasualStrategy
 * against the same queue snapshot with no type-checking in the caller.
 */
public class StrategyPolymorphismTest {

    @Test
    public void testSameQueueEvaluatedPolymorphically() {
        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> sameQueue = List.of(
                new MatchmakingQueue(1, 51, "NA", 1400, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(2, 52, "NA", 1520, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(3, 53, "NA", 1600, now.minusSeconds(5), "WAITING", "RANKED"),
                new MatchmakingQueue(4, 54, "NA", 1650, now.minusSeconds(5), "WAITING", "RANKED")
        );

        List<MatchmakingStrategy> strategies = List.of(
                new RankedStrategy(),
                new CasualStrategy()
        );

        List<MatchFormationResult> rankedMatches = strategies.get(0).formMatches(sameQueue, now);
        List<MatchFormationResult> casualMatches = strategies.get(1).formMatches(sameQueue, now);

        assertTrue(rankedMatches.isEmpty(), "RankedStrategy strict +/-100 band must not match 250 spread");
        assertEquals(1, casualMatches.size(), "CasualStrategy +/-300 band should match the same queue");
        assertEquals("CasualStrategy", casualMatches.get(0).getStrategyName());
    }
}
