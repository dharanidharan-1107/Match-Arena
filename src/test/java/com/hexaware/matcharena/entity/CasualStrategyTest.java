package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for CasualStrategy covering loose skill bands and faster matching.
 */
public class CasualStrategyTest {

    @Test
    public void testLooseSkillBandFormsMatchQuickly() {
        LocalDateTime now = LocalDateTime.now();
        List<MatchmakingQueue> queue = List.of(
                new MatchmakingQueue(1, 41, "NA", 1100, now.minusSeconds(5), "WAITING", "CASUAL"),
                new MatchmakingQueue(2, 42, "NA", 1250, now.minusSeconds(5), "WAITING", "CASUAL"),
                new MatchmakingQueue(3, 43, "NA", 1320, now.minusSeconds(5), "WAITING", "CASUAL"),
                new MatchmakingQueue(4, 44, "NA", 1390, now.minusSeconds(5), "WAITING", "RANKED")
        );

        CasualStrategy strategy = new CasualStrategy();
        List<MatchFormationResult> results = strategy.formMatches(queue, now);

        assertEquals(1, results.size());
        assertEquals("CASUAL", results.get(0).getMatch().getMatchType());
        assertEquals(290, results.get(0).getSkillSpread());
    }

    @Test
    public void testCasualWidensFasterThanRanked() {
        CasualStrategy casual = new CasualStrategy();
        RankedStrategy ranked = new RankedStrategy();

        assertTrue(casual.getAllowedSkillBand(0) > ranked.getAllowedSkillBand(0));
        assertTrue(casual.getAllowedSkillBand(30) > ranked.getAllowedSkillBand(30));
    }
}
