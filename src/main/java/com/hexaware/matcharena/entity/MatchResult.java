package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing the Result of a Match in the Match Arena system.
 */
public class MatchResult {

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

    // All-args constructor
    public MatchResult(int resultId, int matchId, Integer winnerId, Integer loserId,
                       int winnerScore, int loserScore, Integer durationSeconds,
                       LocalDateTime completedAt) {
        this.resultId = resultId;
        this.matchId = matchId;
        this.winnerId = winnerId;
        this.loserId = loserId;
        this.winnerScore = winnerScore;
        this.loserScore = loserScore;
        this.durationSeconds = durationSeconds;
        this.completedAt = completedAt;
    }

    // Getters and Setters
    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public int getMatchId() {
        return matchId;
    }

    public void setMatchId(int matchId) {
        this.matchId = matchId;
    }

    public Integer getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Integer winnerId) {
        this.winnerId = winnerId;
    }

    public Integer getLoserId() {
        return loserId;
    }

    public void setLoserId(Integer loserId) {
        this.loserId = loserId;
    }

    public int getWinnerScore() {
        return winnerScore;
    }

    public void setWinnerScore(int winnerScore) {
        this.winnerScore = winnerScore;
    }

    public int getLoserScore() {
        return loserScore;
    }

    public void setLoserScore(int loserScore) {
        this.loserScore = loserScore;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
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
