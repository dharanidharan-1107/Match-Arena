package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Pure in-memory analytics methods implemented using Java Streams and lambdas.
 * Performs no database access and handles empty/null collections and boundary inputs safely.
 */
public final class MatchArenaAnalytics {

    private MatchArenaAnalytics() {
    }

    /**
     * Filters players by status (case-insensitive).
     */
    public static List<Player> getPlayersByStatus(List<Player> players, String status) {
        if (players == null || players.isEmpty() || status == null || status.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String target = status.trim().toUpperCase();
        return players.stream()
                .filter(Objects::nonNull)
                .filter(p -> target.equalsIgnoreCase(p.getStatus()))
                .collect(Collectors.toList());
    }

    /**
     * Groups queue entries by region and counts how many fall into each group.
     */
    public static Map<String, Long> getQueueDepthByRegion(List<MatchmakingQueue> entries) {
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyMap();
        }
        return entries.stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getRegion() != null && !e.getRegion().isBlank())
                .collect(Collectors.groupingBy(
                        e -> e.getRegion().trim().toUpperCase(),
                        LinkedHashMap::new,
                        Collectors.counting()
                ));
    }

    /**
     * Returns waiting queue entries whose wait duration meets or exceeds the supplied threshold.
     */
    public static List<MatchmakingQueue> getLongWaitingPlayers(List<MatchmakingQueue> entries,
                                                               LocalDateTime now,
                                                               Duration threshold) {
        if (entries == null || entries.isEmpty() || threshold == null || threshold.isNegative()) {
            return Collections.emptyList();
        }
        LocalDateTime reference = (now != null) ? now : LocalDateTime.now();
        long thresholdSeconds = threshold.getSeconds();
        return entries.stream()
                .filter(Objects::nonNull)
                .filter(MatchmakingQueue::isWaiting)
                .filter(e -> e.getQueueStartTime() != null && e.getWaitSeconds(reference) >= thresholdSeconds)
                .collect(Collectors.toList());
    }

    /**
     * Overload accepting threshold in seconds.
     */
    public static List<MatchmakingQueue> getLongWaitingPlayers(List<MatchmakingQueue> entries,
                                                               LocalDateTime now,
                                                               long thresholdSeconds) {
        if (thresholdSeconds < 0) {
            return Collections.emptyList();
        }
        return getLongWaitingPlayers(entries, now, Duration.ofSeconds(thresholdSeconds));
    }

    /**
     * Sorts players by skillRating descending (breaking ties by wins descending, then playerId ascending)
     * and returns up to topN players.
     */
    public static List<Player> getTopPlayers(List<Player> players, int topN) {
        if (players == null || players.isEmpty() || topN <= 0) {
            return Collections.emptyList();
        }
        Comparator<Player> rankingOrder = Comparator
                .comparingInt(Player::getSkillRating).reversed()
                .thenComparing(Comparator.comparingInt(Player::getWins).reversed())
                .thenComparingInt(Player::getPlayerId);

        return players.stream()
                .filter(Objects::nonNull)
                .sorted(rankingOrder)
                .limit(topN)
                .collect(Collectors.toList());
    }
}
