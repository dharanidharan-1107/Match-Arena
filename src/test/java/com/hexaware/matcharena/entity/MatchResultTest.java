package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for MatchResult entity validation and domain helpers.
 */
public class MatchResultTest {

    @Test
    public void testValidMatchResultAndMargin() {
        MatchResult result = new MatchResult(1, 20, 101, 102, 16, 12, 740, LocalDateTime.now());
        assertTrue(result.isValid());
        assertEquals(4, result.getScoreMargin());
        assertFalse(result.isDraw());
    }

    @Test
    public void testDrawMatchResult() {
        MatchResult draw = new MatchResult(2, 21, null, null, 10, 10, 600, LocalDateTime.now());
        assertTrue(draw.isValid());
        assertTrue(draw.isDraw());
    }

    @Test
    public void testValidationRejectsSameWinnerAndLoserOrNegativeScores() {
        assertThrows(IllegalArgumentException.class,
                () -> new MatchResult(1, 10, 55, 55, 10, 5, 300, LocalDateTime.now()));

        MatchResult result = new MatchResult();
        assertThrows(IllegalArgumentException.class, () -> result.setWinnerScore(-1));
        assertThrows(IllegalArgumentException.class, () -> result.setLoserScore(-3));
        assertThrows(IllegalArgumentException.class, () -> result.setDurationSeconds(-5));

        MatchResult badScoreOrder = new MatchResult(1, 10, 11, 12, 4, 9, 200, LocalDateTime.now());
        assertFalse(badScoreOrder.isValid());
    }
}
