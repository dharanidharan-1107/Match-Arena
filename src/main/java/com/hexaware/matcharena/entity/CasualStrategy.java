package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Casual matchmaking strategy prioritizing fast match formation.
 * Uses a looser skill band, faster band widening, and accepts any waiting queue entry.
 */
public class CasualStrategy extends MatchmakingStrategy {

    public static final int DEFAULT_TEAM_SIZE = 2;
    public static final int DEFAULT_BASE_SKILL_BAND = 300;
    public static final int DEFAULT_MAX_SKILL_BAND = 800;
    public static final long DEFAULT_WIDENING_INTERVAL_SECONDS = 15L;
    public static final int DEFAULT_WIDENING_STEP = 100;

    public CasualStrategy() {
        this(DEFAULT_TEAM_SIZE, DEFAULT_BASE_SKILL_BAND, DEFAULT_MAX_SKILL_BAND,
                DEFAULT_WIDENING_INTERVAL_SECONDS, DEFAULT_WIDENING_STEP);
    }

    public CasualStrategy(int teamSize) {
        this(teamSize, DEFAULT_BASE_SKILL_BAND, DEFAULT_MAX_SKILL_BAND,
                DEFAULT_WIDENING_INTERVAL_SECONDS, DEFAULT_WIDENING_STEP);
    }

    public CasualStrategy(int teamSize, int baseSkillBand, int maxSkillBand,
                          long wideningIntervalSeconds, int wideningStep) {
        super("CasualStrategy", "CASUAL", teamSize, baseSkillBand, maxSkillBand,
                wideningIntervalSeconds, wideningStep);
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
        return entry != null && entry.isWaiting();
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

        return (maxRating - minRating) <= widestAllowed;
    }
}
