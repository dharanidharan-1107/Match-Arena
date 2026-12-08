package com.hexaware.matcharena.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Abstract base class for polymorphic matchmaking strategies.
 * Defines the template algorithm for scanning a queue by region, computing wait-time
 * skill bands, selecting compatible groups, and balancing teams without database access.
 */
public abstract class MatchmakingStrategy {

    private final String strategyName;
    private final String matchType;
    private final int teamSize;
    private final int baseSkillBand;
    private final int maxSkillBand;
    private final long wideningIntervalSeconds;
    private final int wideningStep;
    private final AtomicInteger sequenceGenerator = new AtomicInteger(1);

    protected MatchmakingStrategy(String strategyName, String matchType, int teamSize,
                                  int baseSkillBand, int maxSkillBand,
                                  long wideningIntervalSeconds, int wideningStep) {
        if (strategyName == null || strategyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Strategy name cannot be blank");
        }
        if (matchType == null || !Match.VALID_MATCH_TYPES.contains(matchType.trim().toUpperCase())) {
            throw new IllegalArgumentException("Invalid match type: " + matchType);
        }
        if (teamSize < 1) {
            throw new IllegalArgumentException("Team size must be at least 1: " + teamSize);
        }
        if (baseSkillBand < 0) {
            throw new IllegalArgumentException("Base skill band cannot be negative: " + baseSkillBand);
        }
        if (maxSkillBand < baseSkillBand) {
            throw new IllegalArgumentException("Max skill band cannot be less than base skill band");
        }
        if (wideningIntervalSeconds <= 0) {
            throw new IllegalArgumentException("Widening interval must be positive: " + wideningIntervalSeconds);
        }
        if (wideningStep < 0) {
            throw new IllegalArgumentException("Widening step cannot be negative: " + wideningStep);
        }

        this.strategyName = strategyName.trim();
        this.matchType = matchType.trim().toUpperCase();
        this.teamSize = teamSize;
        this.baseSkillBand = baseSkillBand;
        this.maxSkillBand = maxSkillBand;
        this.wideningIntervalSeconds = wideningIntervalSeconds;
        this.wideningStep = wideningStep;
    }

    /**
     * Computes the allowed skill-rating band for a player based on their queue wait duration.
     *
     * @param waitSeconds seconds the player has been waiting in queue
     * @return allowed skill rating delta
     */
    public abstract int getAllowedSkillBand(long waitSeconds);

    /**
     * Determines whether a queue entry is eligible under this strategy.
     *
     * @param entry queue entry to evaluate
     * @return true if eligible for matching
     */
    public abstract boolean isEligibleEntry(MatchmakingQueue entry);

    /**
     * Validates whether a candidate group of players satisfies this strategy's constraints.
     *
     * @param group candidate queue entries of size teamSize * 2
     * @param now   current timestamp for wait-time calculations
     * @return true if the group can form a valid match
     */
    public abstract boolean canFormGroup(List<MatchmakingQueue> group, LocalDateTime now);

    /**
     * Forms matches from the provided queue snapshot without mutating queue entry states.
     * Allows multiple strategies to be evaluated polymorphically against the same queue.
     */
    public List<MatchFormationResult> formMatches(List<MatchmakingQueue> queueEntries, LocalDateTime now) {
        return formMatchesInternal(queueEntries, now, false);
    }

    /**
     * Forms matches and marks matched queue entries as MATCHED.
     */
    public List<MatchFormationResult> formMatchesAndClaim(List<MatchmakingQueue> queueEntries, LocalDateTime now) {
        return formMatchesInternal(queueEntries, now, true);
    }

    private List<MatchFormationResult> formMatchesInternal(List<MatchmakingQueue> queueEntries,
                                                             LocalDateTime now,
                                                             boolean claimEntries) {
        if (queueEntries == null || queueEntries.isEmpty()) {
            return List.of();
        }
        LocalDateTime referenceTime = (now != null) ? now : LocalDateTime.now();
        int requiredPlayers = teamSize * 2;

        Map<String, List<MatchmakingQueue>> byRegion = new LinkedHashMap<>();
        for (MatchmakingQueue entry : queueEntries) {
            if (entry != null && isEligibleEntry(entry)) {
                byRegion.computeIfAbsent(entry.getRegion(), k -> new ArrayList<>()).add(entry);
            }
        }

        List<MatchFormationResult> results = new ArrayList<>();
        Set<Integer> usedPlayerIds = new HashSet<>();

        for (Map.Entry<String, List<MatchmakingQueue>> regionBucket : byRegion.entrySet()) {
            List<MatchmakingQueue> candidates = regionBucket.getValue();
            candidates.sort(Comparator.comparing(
                    e -> e.getQueueStartTime() != null ? e.getQueueStartTime() : referenceTime));

            for (MatchmakingQueue anchor : candidates) {
                if (usedPlayerIds.contains(anchor.getPlayerId())) {
                    continue;
                }

                List<MatchmakingQueue> pool = new ArrayList<>();
                for (MatchmakingQueue candidate : candidates) {
                    if (candidate.getPlayerId() == anchor.getPlayerId()
                            || usedPlayerIds.contains(candidate.getPlayerId())) {
                        continue;
                    }
                    if (isPairCompatible(anchor, candidate, referenceTime)) {
                        pool.add(candidate);
                    }
                }

                pool.sort(Comparator.comparingInt(
                        c -> Math.abs(c.getSkillRating() - anchor.getSkillRating())));

                if (pool.size() + 1 < requiredPlayers) {
                    continue;
                }

                List<MatchmakingQueue> group = new ArrayList<>(requiredPlayers);
                group.add(anchor);
                for (int i = 0; i < requiredPlayers - 1; i++) {
                    group.add(pool.get(i));
                }

                if (!canFormGroup(group, referenceTime)) {
                    continue;
                }

                for (MatchmakingQueue member : group) {
                    usedPlayerIds.add(member.getPlayerId());
                    if (claimEntries) {
                        member.markMatched();
                    }
                }

                results.add(buildMatchResult(group, regionBucket.getKey(), referenceTime));
            }
        }

        return results;
    }

    protected boolean isPairCompatible(MatchmakingQueue anchor, MatchmakingQueue candidate, LocalDateTime now) {
        int anchorBand = getAllowedSkillBand(anchor.getWaitSeconds(now));
        int candidateBand = getAllowedSkillBand(candidate.getWaitSeconds(now));
        int effectiveBand = Math.max(anchorBand, candidateBand);
        return Math.abs(anchor.getSkillRating() - candidate.getSkillRating()) <= effectiveBand;
    }

    protected Map<String, List<MatchmakingQueue>> splitBalancedTeams(List<MatchmakingQueue> group) {
        List<MatchmakingQueue> sorted = new ArrayList<>(group);
        sorted.sort(Comparator.comparingInt(MatchmakingQueue::getSkillRating).reversed());

        List<MatchmakingQueue> teamA = new ArrayList<>(teamSize);
        List<MatchmakingQueue> teamB = new ArrayList<>(teamSize);

        // Snake draft (A, B, B, A, ...) balances team skill averages
        for (int i = 0; i < sorted.size(); i++) {
            int round = i / 2;
            boolean assignToA = (round % 2 == 0) ? (i % 2 == 0) : (i % 2 == 1);
            if (assignToA && teamA.size() < teamSize) {
                teamA.add(sorted.get(i));
            } else if (teamB.size() < teamSize) {
                teamB.add(sorted.get(i));
            } else {
                teamA.add(sorted.get(i));
            }
        }

        Map<String, List<MatchmakingQueue>> teams = new HashMap<>();
        teams.put("TEAM_A", teamA);
        teams.put("TEAM_B", teamB);
        return teams;
    }

    private MatchFormationResult buildMatchResult(List<MatchmakingQueue> group,
                                                  String region,
                                                  LocalDateTime now) {
        int matchId = sequenceGenerator.getAndIncrement();
        Match match = new Match(matchId, matchType, region, "PENDING", now, null, now);

        Map<String, List<MatchmakingQueue>> teams = splitBalancedTeams(group);
        List<MatchParticipant> participants = new ArrayList<>(group.size());
        int participantSeq = 1;

        for (MatchmakingQueue entry : teams.get("TEAM_A")) {
            participants.add(new MatchParticipant(participantSeq++, matchId, entry.getPlayerId(), "TEAM_A", now));
        }
        for (MatchmakingQueue entry : teams.get("TEAM_B")) {
            participants.add(new MatchParticipant(participantSeq++, matchId, entry.getPlayerId(), "TEAM_B", now));
        }

        int minRating = group.stream().mapToInt(MatchmakingQueue::getSkillRating).min().orElse(0);
        int maxRating = group.stream().mapToInt(MatchmakingQueue::getSkillRating).max().orElse(0);
        double avgA = teams.get("TEAM_A").stream().mapToInt(MatchmakingQueue::getSkillRating).average().orElse(0.0);
        double avgB = teams.get("TEAM_B").stream().mapToInt(MatchmakingQueue::getSkillRating).average().orElse(0.0);

        return new MatchFormationResult(match, participants, strategyName, minRating, maxRating, avgA, avgB);
    }

    public String getStrategyName() {
        return strategyName;
    }

    public String getMatchType() {
        return matchType;
    }

    public int getTeamSize() {
        return teamSize;
    }

    public int getBaseSkillBand() {
        return baseSkillBand;
    }

    public int getMaxSkillBand() {
        return maxSkillBand;
    }

    public long getWideningIntervalSeconds() {
        return wideningIntervalSeconds;
    }

    public int getWideningStep() {
        return wideningStep;
    }
}
