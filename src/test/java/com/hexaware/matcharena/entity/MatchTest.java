package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for Match entity lifecycle and encapsulation rules.
 */
public class MatchTest {

    @Test
    public void testMatchLifecycleAndDuration() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 12, 0, 0);
        Match match = new Match(10, "RANKED", "ASIA", "PENDING", start, null, start);
        assertTrue(match.isValid());

        match.startMatch();
        assertEquals("IN_PROGRESS", match.getStatus());

        match.completeMatch(start.plusMinutes(15));
        assertEquals("COMPLETED", match.getStatus());
        assertEquals(900L, match.getDurationSeconds());

        assertThrows(IllegalStateException.class, match::cancelMatch);
    }

    @Test
    public void testEndTimeBeforeStartTimeRejected() {
        LocalDateTime now = LocalDateTime.now();
        assertThrows(IllegalArgumentException.class,
                () -> new Match(1, "CASUAL", "NA", "COMPLETED", now, now.minusSeconds(30), now));
    }

    @Test
    public void testInvalidMatchAttributesThrowException() {
        Match match = new Match();
        assertThrows(IllegalArgumentException.class, () -> match.setMatchId(-1));
        assertThrows(IllegalArgumentException.class, () -> match.setMatchType("CUSTOM"));
        assertThrows(IllegalArgumentException.class, () -> match.setStatus("PAUSED"));
        assertThrows(IllegalArgumentException.class, () -> match.setRegion(null));
    }
}
