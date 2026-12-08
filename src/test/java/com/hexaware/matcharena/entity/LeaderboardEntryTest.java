package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for LeaderboardEntry entity validation and win-rate updates.
 */
public class LeaderboardEntryTest {

    @Test
    public void testWinRateRecalculationAndMatchOutcome() {
        LeaderboardEntry entry = new LeaderboardEntry(1, 101, 3, 6, 4, 60.0, 1400, LocalDateTime.now());
        assertTrue(entry.isValid());

        entry.recordMatchOutcome(true, 1420);
        assertEquals(7, entry.getTotalWins());
        assertEquals(4, entry.getTotalLosses());
        assertEquals(1420, entry.getSkillRating());
        assertEquals(63.64, entry.getWinRate());
    }

    @Test
    public void testZeroMatchesWinRateIsZero() {
        LeaderboardEntry entry = new LeaderboardEntry();
        entry.setPlayerId(5);
        assertEquals(0.0, entry.recalculateWinRate());
    }

    @Test
    public void testInvalidLeaderboardFieldsThrowException() {
        LeaderboardEntry entry = new LeaderboardEntry();
        assertThrows(IllegalArgumentException.class, () -> entry.setPlayerId(0));
        assertThrows(IllegalArgumentException.class, () -> entry.setRankPosition(-1));
        assertThrows(IllegalArgumentException.class, () -> entry.setTotalWins(-1));
        assertThrows(IllegalArgumentException.class, () -> entry.setTotalLosses(-1));
        assertThrows(IllegalArgumentException.class, () -> entry.setWinRate(-0.5));
        assertThrows(IllegalArgumentException.class, () -> entry.setWinRate(100.1));
        assertThrows(IllegalArgumentException.class, () -> entry.setSkillRating(5500));
    }
}
