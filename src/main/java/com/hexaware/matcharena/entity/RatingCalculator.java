package com.hexaware.matcharena.entity;

/**
 * Contract for calculating player skill rating adjustments after a match outcome.
 */
public interface RatingCalculator {

    /**
     * Computes the updated skill rating after a match.
     *
     * @param playerRating   current rating of the player
     * @param opponentRating rating (or average rating) of the opponent
     * @param won            true if the player won, false if lost
     * @return updated skill rating bounded within valid domain limits
     */
    int calculateNewRating(int playerRating, int opponentRating, boolean won);

    /**
     * Computes the signed rating change (delta) for a match outcome.
     *
     * @param playerRating   current rating of the player
     * @param opponentRating rating of the opponent
     * @param won            true if the player won, false if lost
     * @return positive or negative rating delta
     */
    default int calculateRatingDelta(int playerRating, int opponentRating, boolean won) {
        return calculateNewRating(playerRating, opponentRating, won) - playerRating;
    }
}
