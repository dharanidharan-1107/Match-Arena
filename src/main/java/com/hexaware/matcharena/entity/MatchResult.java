package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing the Result of a Match in the Match Arena system.
 * Enforces non-negative scores, duration rules, and distinct winner/loser validation.
 */
public class MatchResult implements Validatable {

    private int resultId;
    private int matchId;
    private Integer winnerId; // Nullable
    private Integer loserId; // Nullable
    private int winnerScore = 0;
    private int loserScore = 0;
    private Integer durationSeconds; // Nullable
    private LocalDateTime completedAt;

    // No-arg constructor
    public MatchResult() {
        this.winnerScore = 0;
        this.loserScore = 0;
    }

    // All-args constructor delegating to setters
    public MatchResult(int resultId, int matchId, Integer winnerId, Integer loserId,
                       int winnerScore, int loserScore, Integer durationSeconds,
                       LocalDateTime completedAt) {
        setResultId(resultId);
        setMatchId(matchId);
        setWinnerId(winnerId);
        setLoserId(loserId);
        setWinnerScore(winnerScore);
        setLoserScore(loserScore);
        setDurationSeconds(durationSeconds);
        setCompletedAt(completedAt);
    }

    // Domain behaviour methods
    public int getScoreMargin() {
        return Math.abs(winnerScore - loserScore);
    }

    public boolean isDraw() {
        return winnerId == null && loserId == null && winnerScore == loserScore;
    }

    @Override
    public void validate() {
        setResultId(this.resultId);
        setMatchId(this.matchId);
        setWinnerId(this.winnerId);
        setLoserId(this.loserId);
        setWinnerScore(this.winnerScore);
        setLoserScore(this.loserScore);
        setDurationSeconds(this.durationSeconds);
        if (winnerId != null && winnerScore < loserScore) {
            throw new IllegalArgumentException(
                    "Winner score (" + winnerScore + ") cannot be less than loser score (" + loserScore + ")");
        }
    }

    // Getters and Setters
    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        if (resultId < 0) {
            throw new IllegalArgumentException("Result ID cannot be negative: " + resultId);
        }
        this.resultId = resultId;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        if (matchId < 0) {
            throw new IllegalArgumentException("Match ID cannot be negative: " + matchId);
        }
        this.matchId = matchId;
    }

    public Integer getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Integer winnerId) {
        if (winnerId != null && winnerId <= 0) {
            throw new IllegalArgumentException("Winner ID must be positive: " + winnerId);
        }
        if (winnerId != null && winnerId.equals(this.loserId)) {
            throw new IllegalArgumentException("Winner ID and Loser ID cannot be the same player: " + winnerId);
        }
        this.winnerId = winnerId;
    }

    public Integer getLoserId() {
        return loserId;
    }

    public void setLoserId(Integer loserId) {
        if (loserId != null && loserId <= 0) {
            throw new IllegalArgumentException("Loser ID must be positive: " + loserId);
        }
        if (loserId != null && loserId.equals(this.winnerId)) {
            throw new IllegalArgumentException("Loser ID and Winner ID cannot be the same player: " + loserId);
        }
        this.loserId = loserId;
    }

    public int getWinnerScore() {
        return winnerScore;
    }

    public void setWinnerScore(int winnerScore) {
        if (winnerScore < 0) {
            throw new IllegalArgumentException("Winner score cannot be negative: " + winnerScore);
        }
        this.winnerScore = winnerScore;
    }

    public int getLoserScore() {
        return loserScore;
    }

    public void setLoserScore(int loserScore) {
        if (loserScore < 0) {
            throw new IllegalArgumentException("Loser score cannot be negative: " + loserScore);
        }
        this.loserScore = loserScore;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        if (durationSeconds != null && durationSeconds < 0) {
            throw new IllegalArgumentException("Duration seconds cannot be negative: " + durationSeconds);
        }
        this.durationSeconds = durationSeconds;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "resultId=" + resultId +
                ", matchId=" + matchId +
                ", winnerId=" + winnerId +
                ", loserId=" + loserId +
                ", winnerScore=" + winnerScore +
                ", loserScore=" + loserScore +
                ", durationSeconds=" + durationSeconds +
                ", completedAt=" + completedAt +
                '}';
    }
}
