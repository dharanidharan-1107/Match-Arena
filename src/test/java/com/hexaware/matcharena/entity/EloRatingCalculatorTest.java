package com.hexaware.matcharena.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JUnit 5 tests for EloRatingCalculator.
 */
public class EloRatingCalculatorTest {

    @Test
    public void testEqualRatedPlayersGainAndLoseSymmetrically() {
        RatingCalculator calc = new EloRatingCalculator(32);
        int winnerNew = calc.calculateNewRating(1500, 1500, true);
        int loserNew = calc.calculateNewRating(1500, 1500, false);

        assertEquals(1516, winnerNew);
        assertEquals(1484, loserNew);
    }

    @Test
    public void testUpsetWinAwardsLargerDelta() {
        RatingCalculator calc = new EloRatingCalculator();
        int upsetGain = calc.calculateRatingDelta(1200, 1600, true);
        int favoriteGain = calc.calculateRatingDelta(1600, 1200, true);

        assertTrue(upsetGain > favoriteGain);
    }

    @Test
    public void testInvalidKFactorOrRatingsThrowException() {
        assertThrows(IllegalArgumentException.class, () -> new EloRatingCalculator(0));
        RatingCalculator calc = new EloRatingCalculator();
        assertThrows(IllegalArgumentException.class, () -> calc.calculateNewRating(-1, 1000, true));
        assertThrows(IllegalArgumentException.class, () -> calc.calculateNewRating(1000, 6000, false));
    }
}
