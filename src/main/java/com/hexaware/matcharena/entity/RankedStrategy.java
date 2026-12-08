package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Competitive ranked matchmaking strategy.
 * Enforces a strict skill band, slower widening over wait time, RANKED mode preference,
 * and balanced average team ratings.
 */
public class RankedStrategy extends MatchmakingStrategy {

    public static final int DEFAULT_TEAM_SIZE = 2;
    public static final int DEFAULT_BASE_SKILL_BAND = 100;
    public static final int DEFAULT_MAX_SKILL_BAND = 250;
    public static final long DEFAULT_WIDENING_INTERVAL_SECONDS = 30L;
    public static final int DEFAULT_WIDENING_STEP = 25;
    public static final double DEFAULT_MAX_TEAM_AVG_DIFF = 150.0;

    private final double maxTeamAvgDiff;

    public RankedStrategy() {
        this(DEFAULT_TEAM_SIZE, DEFAULT_BASE_SKILL_BAND, DEFAULT_MAX_SKILL_BAND,
                DEFAULT_WIDENING_INTERVAL_SECONDS, DEFAULT_WIDENING_STEP, DEFAULT_MAX_TEAM_AVG_DIFF);
    }

    public RankedStrategy(int teamSize) {
        this(teamSize, DEFAULT_BASE_SKILL_BAND, DEFAULT_MAX_SKILL_BAND,
                DEFAULT_WIDENING_INTERVAL_SECONDS, DEFAULT_WIDENING_STEP, DEFAULT_MAX_TEAM_AVG_DIFF);
    }

    public RankedStrategy(int teamSize, int baseSkillBand, int maxSkillBand,
                          long wideningIntervalSeconds, int wideningStep, double maxTeamAvgDiff) {
        super("RankedStrategy", "RANKED", teamSize, baseSkillBand, maxSkillBand,
                wideningIntervalSeconds, wideningStep);
        if (maxTeamAvgDiff < 0) {
            throw new IllegalArgumentException("Max team average difference cannot be negative: " + maxTeamAvgDiff);
        }
        this.maxTeamAvgDiff = maxTeamAvgDiff;
    }

    @Override
    public int getAllowedSkillBand(long waitSeconds) {
        long clampedWait = Math.max(0L, waitSeconds);
        long intervals = clampedWait / getWideningIntervalSeconds();
        long expanded = getBaseSkillBand() + (intervals * getWideningStep());
        return (int) Math.min(getMaxSkillBand(), expanded);
    }

    @Override
    public boolean isEligibleEntry(MatchmakingQueue entry) {
        return entry != null && entry.isWaiting() && "RANKED".equals(entry.getPreferredMode());
    }

    @Override
    public boolean canFormGroup(List<MatchmakingQueue> group, LocalDateTime now) {
        if (group == null || group.size() != getTeamSize() * 2) {
            return false;
        }
        int minRating = Integer.MAX_VALUE;
        int maxRating = Integer.MIN_VALUE;
        int widestAllowed = getBaseSkillBand();

        for (MatchmakingQueue entry : group) {
            if (!isEligibleEntry(entry)) {
                return false;
            }
            minRating = Math.min(minRating, entry.getSkillRating());
            maxRating = Math.max(maxRating, entry.getSkillRating());
            widestAllowed = Math.max(widestAllowed, getAllowedSkillBand(entry.getWaitSeconds(now)));
        }

        if ((maxRating - minRating) > widestAllowed) {
            return false;
        }

        Map<String, List<MatchmakingQueue>> teams = splitBalancedTeams(group);
        double avgA = teams.get("TEAM_A").stream().mapToInt(MatchmakingQueue::getSkillRating).average().orElse(0.0);
        double avgB = teams.get("TEAM_B").stream().mapToInt(MatchmakingQueue::getSkillRating).average().orElse(0.0);
        return Math.abs(avgA - avgB) <= maxTeamAvgDiff;
    }

    public double getMaxTeamAvgDiff() {
        return maxTeamAvgDiff;
    }
}
