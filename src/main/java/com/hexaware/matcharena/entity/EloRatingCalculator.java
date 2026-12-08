package com.hexaware.matcharena.entity;

/**
 * Standard Elo rating calculator implementation with configurable K-factor.
 */
public class EloRatingCalculator implements RatingCalculator {

    public static final int DEFAULT_K_FACTOR = 32;

    private final int kFactor;

    public EloRatingCalculator() {
        this(DEFAULT_K_FACTOR);
    }

    public EloRatingCalculator(int kFactor) {
        if (kFactor <= 0) {
            throw new IllegalArgumentException("K-factor must be positive: " + kFactor);
        }
        this.kFactor = kFactor;
    }

    @Override
    public int calculateNewRating(int playerRating, int opponentRating, boolean won) {
        if (playerRating < Player.MIN_SKILL_RATING || playerRating > Player.MAX_SKILL_RATING) {
            throw new IllegalArgumentException("Invalid playerRating: " + playerRating);
        }
        if (opponentRating < Player.MIN_SKILL_RATING || opponentRating > Player.MAX_SKILL_RATING) {
            throw new IllegalArgumentException("Invalid opponentRating: " + opponentRating);
        }

        double expectedScore = 1.0 / (1.0 + Math.pow(10.0, (opponentRating - playerRating) / 400.0));
        double actualScore = won ? 1.0 : 0.0;
        int updated = (int) Math.round(playerRating + kFactor * (actualScore - expectedScore));

        return Math.max(Player.MIN_SKILL_RATING, Math.min(Player.MAX_SKILL_RATING, updated));
    }

    public int getKFactor() {
        return kFactor;
    }
}
