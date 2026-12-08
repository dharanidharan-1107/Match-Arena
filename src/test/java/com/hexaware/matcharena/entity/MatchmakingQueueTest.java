package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for MatchmakingQueue entity validation and state transitions.
 */
public class MatchmakingQueueTest {

    @Test
    public void testWaitSecondsAndStateTransitions() {
        LocalDateTime joinedAt = LocalDateTime.of(2026, 12, 1, 10, 0, 0);
        MatchmakingQueue entry = new MatchmakingQueue(1, 101, "NA", 1450, joinedAt, "WAITING", "RANKED");

        assertTrue(entry.isValid());
        assertTrue(entry.isWaiting());
        assertEquals(45L, entry.getWaitSeconds(joinedAt.plusSeconds(45)));

        entry.markMatched();
        assertEquals("MATCHED", entry.getStatus());
        assertFalse(entry.isWaiting());
        assertThrows(IllegalStateException.class, entry::cancel);
    }

    @Test
    public void testCancelFromWaiting() {
        MatchmakingQueue entry = new MatchmakingQueue(2, 102, "EU", 1200,
                LocalDateTime.now().minusSeconds(10), "WAITING", "CASUAL");
        entry.cancel();
        assertEquals("CANCELLED", entry.getStatus());
        assertThrows(IllegalStateException.class, entry::markMatched);
    }

    @Test
    public void testValidationRejectsInvalidValues() {
        MatchmakingQueue entry = new MatchmakingQueue();
        assertThrows(IllegalArgumentException.class, () -> entry.setQueueId(-1));
        assertThrows(IllegalArgumentException.class, () -> entry.setPlayerId(0));
        assertThrows(IllegalArgumentException.class, () -> entry.setSkillRating(-10));
        assertThrows(IllegalArgumentException.class, () -> entry.setSkillRating(6000));
        assertThrows(IllegalArgumentException.class, () -> entry.setStatus("QUEUED"));
        assertThrows(IllegalArgumentException.class, () -> entry.setPreferredMode("ARCADE"));
        assertThrows(IllegalArgumentException.class, () -> entry.setRegion(""));
    }
}
