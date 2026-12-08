package com.hexaware.matcharena.entity;

import java.util.Collections;
import java.util.List;

/**
 * Value object representing the outcome of forming a match via a MatchmakingStrategy.
 * Contains the formed Match, assigned MatchParticipants, and balance metrics.
 */
public class MatchFormationResult {

    private final Match match;
    private final List<MatchParticipant> participants;
    private final String strategyName;
    private final int minSkillRating;
    private final int maxSkillRating;
    private final double teamAAvgRating;
    private final double teamBAvgRating;

    public MatchFormationResult(Match match, List<MatchParticipant> participants,
                                String strategyName, int minSkillRating, int maxSkillRating,
                                double teamAAvgRating, double teamBAvgRating) {
        if (match == null) {
            throw new IllegalArgumentException("Match cannot be null");
        }
        if (participants == null || participants.isEmpty()) {
            throw new IllegalArgumentException("Participants list cannot be null or empty");
        }
        this.match = match;
        this.participants = Collections.unmodifiableList(participants);
        this.strategyName = strategyName;
        this.minSkillRating = minSkillRating;
        this.maxSkillRating = maxSkillRating;
        this.teamAAvgRating = teamAAvgRating;
        this.teamBAvgRating = teamBAvgRating;
    }

    public Match getMatch() {
        return match;
    }

    public List<MatchParticipant> getParticipants() {
        return participants;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public int getMinSkillRating() {
        return minSkillRating;
    }

    public int getMaxSkillRating() {
        return maxSkillRating;
    }

    public int getSkillSpread() {
        return maxSkillRating - minSkillRating;
    }

    public double getTeamAAvgRating() {
        return teamAAvgRating;
    }

    public double getTeamBAvgRating() {
        return teamBAvgRating;
    }

    public double getTeamRatingDelta() {
        return Math.abs(teamAAvgRating - teamBAvgRating);
    }

    @Override
    public String toString() {
        return "MatchFormationResult{" +
                "strategy='" + strategyName + '\'' +
                ", matchType='" + match.getMatchType() + '\'' +
                ", region='" + match.getRegion() + '\'' +
                ", participants=" + participants.size() +
                ", skillSpread=" + getSkillSpread() +
                ", teamAAvg=" + String.format("%.1f", teamAAvgRating) +
                ", teamBAvg=" + String.format("%.1f", teamBAvgRating) +
                '}';
    }
}
