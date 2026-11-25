package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing an entry on the Leaderboard in the Match Arena system.
 */
public class LeaderboardEntry {

    private int leaderboardId;
    private int playerId;
    private int rankPosition;
    private int totalWins = 0;
    private int totalLosses = 0;
    private double winRate = 0.00;
    private int skillRating = 1000;
    private LocalDateTime lastUpdated;

    // No-arg constructor
    public LeaderboardEntry() {
        this.totalWins = 0;
        this.totalLosses = 0;
        this.winRate = 0.00;
        this.skillRating = 1000;
    }

    // All-args constructor
    public LeaderboardEntry(int leaderboardId, int playerId, int rankPosition,
                            int totalWins, int totalLosses, double winRate,
                            int skillRating, LocalDateTime lastUpdated) {
        this.leaderboardId = leaderboardId;
        this.playerId = playerId;
        this.rankPosition = rankPosition;
        this.totalWins = totalWins;
        this.totalLosses = totalLosses;
        this.winRate = winRate;
        this.skillRating = skillRating;
        this.lastUpdated = lastUpdated;
    }

    // Getters and Setters
    public int getLeaderboardId() {
        return leaderboardId;
    }

    public void setLeaderboardId(int leaderboardId) {
        this.leaderboardId = leaderboardId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public int getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(int rankPosition) {
        this.rankPosition = rankPosition;
    }

    public int getTotalWins() {
        return totalWins;
    }

    public void setTotalWins(int totalWins) {
        this.totalWins = totalWins;
    }

    public int getTotalLosses() {
        return totalLosses;
    }

    public void setTotalLosses(int totalLosses) {
        this.totalLosses = totalLosses;
    }

    public double getWinRate() {
        return winRate;
    }

    public void setWinRate(double winRate) {
        this.winRate = winRate;
    }

    public int getSkillRating() {
        return skillRating;
    }

    public void setSkillRating(int skillRating) {
        this.skillRating = skillRating;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public String toString() {
        return "LeaderboardEntry{" +
                "leaderboardId=" + leaderboardId +
                ", playerId=" + playerId +
                ", rankPosition=" + rankPosition +
                ", totalWins=" + totalWins +
                ", totalLosses=" + totalLosses +
                ", winRate=" + winRate +
                ", skillRating=" + skillRating +
                ", lastUpdated=" + lastUpdated +
                '}';
    }
}
