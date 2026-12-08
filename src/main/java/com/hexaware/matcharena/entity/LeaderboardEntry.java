package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;

/**
 * Entity representing an entry on the Leaderboard in the Match Arena system.
 * Enforces win-rate bounds, rank/rating constraints, and ranking recalculations.
 */
public class LeaderboardEntry implements Validatable {

    private int leaderboardId;
    private int playerId;
    private int rankPosition;
    private int totalWins = 0;
    private int totalLosses = 0;
    private double winRate = 0.00;
    private int skillRating = Player.DEFAULT_SKILL_RATING;
    private LocalDateTime lastUpdated;

    // No-arg constructor
    public LeaderboardEntry() {
        this.totalWins = 0;
        this.totalLosses = 0;
        this.winRate = 0.00;
        this.skillRating = Player.DEFAULT_SKILL_RATING;
    }

    // All-args constructor delegating to setters
    public LeaderboardEntry(int leaderboardId, int playerId, int rankPosition,
                            int totalWins, int totalLosses, double winRate,
                            int skillRating, LocalDateTime lastUpdated) {
        setLeaderboardId(leaderboardId);
        setPlayerId(playerId);
        setRankPosition(rankPosition);
        setTotalWins(totalWins);
        setTotalLosses(totalLosses);
        setWinRate(winRate);
        setSkillRating(skillRating);
        setLastUpdated(lastUpdated);
    }

    // Domain behaviour methods
    public double recalculateWinRate() {
        int totalMatches = totalWins + totalLosses;
        if (totalMatches == 0) {
            this.winRate = 0.0;
        } else {
            this.winRate = Math.round((totalWins * 10000.0) / totalMatches) / 100.0;
        }
        this.lastUpdated = LocalDateTime.now();
        return this.winRate;
    }

    public void recordMatchOutcome(boolean won, int newSkillRating) {
        setSkillRating(newSkillRating);
        if (won) {
            this.totalWins++;
        } else {
            this.totalLosses++;
        }
        recalculateWinRate();
    }

    @Override
    public void validate() {
        setLeaderboardId(this.leaderboardId);
        setPlayerId(this.playerId);
        setRankPosition(this.rankPosition);
        setTotalWins(this.totalWins);
        setTotalLosses(this.totalLosses);
        setWinRate(this.winRate);
        setSkillRating(this.skillRating);
    }

    // Getters and Setters
    public int getLeaderboardId() {
        return leaderboardId;
    }

    public void setLeaderboardId(int leaderboardId) {
        if (leaderboardId < 0) {
            throw new IllegalArgumentException("Leaderboard ID cannot be negative: " + leaderboardId);
        }
        this.leaderboardId = leaderboardId;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        if (playerId <= 0) {
            throw new IllegalArgumentException("Player ID must be positive: " + playerId);
        }
        this.playerId = playerId;
    }

    public int getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(int rankPosition) {
        if (rankPosition < 0) {
            throw new IllegalArgumentException("Rank position cannot be negative: " + rankPosition);
        }
        this.rankPosition = rankPosition;
    }

    public int getTotalWins() {
        return totalWins;
    }

    public void setTotalWins(int totalWins) {
        if (totalWins < 0) {
            throw new IllegalArgumentException("Total wins cannot be negative: " + totalWins);
        }
        this.totalWins = totalWins;
    }

    public int getTotalLosses() {
        return totalLosses;
    }

    public void setTotalLosses(int totalLosses) {
        if (totalLosses < 0) {
            throw new IllegalArgumentException("Total losses cannot be negative: " + totalLosses);
        }
        this.totalLosses = totalLosses;
    }

    public double getWinRate() {
        return winRate;
    }

    public void setWinRate(double winRate) {
        if (Double.isNaN(winRate) || winRate < 0.0 || winRate > 100.0) {
            throw new IllegalArgumentException("Win rate must be between 0.0 and 100.0: " + winRate);
        }
        this.winRate = winRate;
    }

    public int getSkillRating() {
        return skillRating;
    }

    public void setSkillRating(int skillRating) {
        if (skillRating < Player.MIN_SKILL_RATING || skillRating > Player.MAX_SKILL_RATING) {
            throw new IllegalArgumentException(
                    "Skill rating must be between " + Player.MIN_SKILL_RATING + " and " + Player.MAX_SKILL_RATING + ": " + skillRating);
        }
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
