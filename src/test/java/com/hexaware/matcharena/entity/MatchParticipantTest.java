package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for MatchParticipant entity validation.
 */
public class MatchParticipantTest {

    @Test
    public void testValidParticipantCreationAndNormalization() {
        LocalDateTime now = LocalDateTime.now();
        MatchParticipant participant = new MatchParticipant(1, 5, 42, "team_b", now);
        assertTrue(participant.isValid());
        assertEquals("TEAM_B", participant.getTeam());
        assertEquals(42, participant.getPlayerId());
    }

    @Test
    public void testInvalidParticipantFieldsThrowException() {
        MatchParticipant participant = new MatchParticipant();
        assertThrows(IllegalArgumentException.class, () -> participant.setParticipantId(-1));
        assertThrows(IllegalArgumentException.class, () -> participant.setMatchId(-2));
        assertThrows(IllegalArgumentException.class, () -> participant.setPlayerId(0));
        assertThrows(IllegalArgumentException.class, () -> participant.setTeam("TEAM_C"));
        assertThrows(IllegalArgumentException.class, () -> participant.setTeam(null));
    }
}
