package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.BanRecord;
import com.hexaware.matcharena.entity.EloRatingCalculator;
import com.hexaware.matcharena.entity.LeaderboardEntry;
import com.hexaware.matcharena.entity.Match;
import com.hexaware.matcharena.entity.MatchFormationResult;
import com.hexaware.matcharena.entity.MatchParticipant;
import com.hexaware.matcharena.entity.MatchResult;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.MatchmakingStrategy;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.entity.RankedStrategy;
import com.hexaware.matcharena.entity.RatingCalculator;
import com.hexaware.matcharena.exception.MatchNotFoundException;
import com.hexaware.matcharena.exception.PlayerBannedException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

/**
 * Thread-safe in-memory implementation of IMatchArenaService.
 * Executes all matchmaking, moderation, leaderboard, and rating rules in memory
 * using concurrent collections and per-region locks before database integration.
 */
public class InMemoryMatchArenaService implements IMatchArenaService {

    private final Map<Integer, Player> players = new ConcurrentHashMap<>();
    private final Map<Integer, MatchmakingQueue> queueEntries = new ConcurrentHashMap<>();
    private final Map<Integer, Match> matches = new ConcurrentHashMap<>();
    private final Map<Integer, List<MatchParticipant>> matchParticipants = new ConcurrentHashMap<>();
    private final Map<Integer, MatchResult> matchResults = new ConcurrentHashMap<>();
    private final Map<Integer, Integer> matchWinningTeams = new ConcurrentHashMap<>();
    private final Map<Integer, LeaderboardEntry> leaderboard = new ConcurrentHashMap<>();
    private final Map<Integer, BanRecord> activeBans = new ConcurrentHashMap<>();
    private final Map<String, ReentrantLock> regionLocks = new ConcurrentHashMap<>();

    private final AtomicInteger queueIdSeq = new AtomicInteger(1);
    private final AtomicInteger matchIdSeq = new AtomicInteger(1);
    private final AtomicInteger participantIdSeq = new AtomicInteger(1);
    private final AtomicInteger resultIdSeq = new AtomicInteger(1);
    private final AtomicInteger leaderboardIdSeq = new AtomicInteger(1);

    private volatile MatchmakingStrategy strategy;
    private final RatingCalculator ratingCalculator;

    public InMemoryMatchArenaService() {
        this(new RankedStrategy(), new EloRatingCalculator());
    }

    public InMemoryMatchArenaService(MatchmakingStrategy strategy) {
        this(strategy, new EloRatingCalculator());
    }

    public InMemoryMatchArenaService(MatchmakingStrategy strategy, RatingCalculator ratingCalculator) {
        if (strategy == null) {
            throw new IllegalArgumentException("MatchmakingStrategy cannot be null");
        }
        if (ratingCalculator == null) {
            throw new IllegalArgumentException("RatingCalculator cannot be null");
        }
        this.strategy = strategy;
        this.ratingCalculator = ratingCalculator;
    }

    public void registerPlayer(Player player) {
        if (player == null) {
            throw new IllegalArgumentException("Player cannot be null");
        }
        player.validate();
        players.put(player.getPlayerId(), player);
        leaderboard.computeIfAbsent(player.getPlayerId(), id -> {
            LeaderboardEntry entry = new LeaderboardEntry(
                    leaderboardIdSeq.getAndIncrement(),
                    player.getPlayerId(),
                    0,
                    player.getWins(),
                    player.getLosses(),
                    player.getWinRate(),
                    player.getSkillRating(),
                    LocalDateTime.now()
            );
            return entry;
        });
    }

    public void registerPlayers(Collection<Player> batch) {
        if (batch == null) {
            return;
        }
        for (Player player : batch) {
            registerPlayer(player);
        }
    }

    public Player getPlayer(int playerId) throws PlayerNotFoundException {
        Player player = players.get(playerId);
        if (player == null) {
            throw new PlayerNotFoundException("Player not found with ID: " + playerId);
        }
        return player;
    }

    @Override
    public MatchmakingQueue enqueuePlayer(int playerId, String region)
            throws PlayerNotFoundException, PlayerBannedException {
        return enqueuePlayerAt(playerId, region, LocalDateTime.now());
    }

    public MatchmakingQueue enqueuePlayerAt(int playerId, String region, LocalDateTime joinedAt)
            throws PlayerNotFoundException, PlayerBannedException {
        Player player = getPlayer(playerId);
        LocalDateTime now = (joinedAt != null) ? joinedAt : LocalDateTime.now();

        BanRecord ban = activeBans.get(playerId);
        if (ban != null) {
            if (ban.isActiveAt(now)) {
                throw new PlayerBannedException(
                        playerId,
                        ban.getReason(),
                        ban.getBannedUntil(),
                        "Player " + playerId + " is banned until " + ban.getBannedUntil() + ": " + ban.getReason()
                );
            }
            activeBans.remove(playerId);
            if ("BANNED".equals(player.getStatus())) {
                player.setStatus("ONLINE");
            }
        }
        if ("BANNED".equals(player.getStatus())) {
            throw new PlayerBannedException("Player " + playerId + " is currently banned from queueing");
        }

        String normalizedRegion = normalizeRegion(region, player.getRegion());
        ReentrantLock lock = regionLocks.computeIfAbsent(normalizedRegion, r -> new ReentrantLock());
        lock.lock();
        try {
            for (MatchmakingQueue existing : queueEntries.values()) {
                if (existing.getPlayerId() == playerId && existing.isWaiting()) {
                    return existing;
                }
            }
            int queueId = queueIdSeq.getAndIncrement();
            MatchmakingQueue entry = new MatchmakingQueue(
                    queueId,
                    playerId,
                    normalizedRegion,
                    player.getSkillRating(),
                    now,
                    "WAITING",
                    strategy.getMatchType()
            );
            queueEntries.put(queueId, entry);
            return entry;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean dequeuePlayer(long queueEntryId) {
        MatchmakingQueue entry = queueEntries.get((int) queueEntryId);
        if (entry == null) {
            return false;
        }
        ReentrantLock lock = regionLocks.computeIfAbsent(entry.getRegion(), r -> new ReentrantLock());
        lock.lock();
        try {
            if (!entry.isWaiting()) {
                return false;
            }
            entry.cancel();
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public MatchFormationResult formMatch(String region) {
        return formMatchAt(region, LocalDateTime.now());
    }

    public MatchFormationResult formMatchAt(String region, LocalDateTime now) {
        if (region == null || region.trim().isEmpty()) {
            return null;
        }
        String normalizedRegion = region.trim().toUpperCase();
        LocalDateTime reference = (now != null) ? now : LocalDateTime.now();

        ReentrantLock lock = regionLocks.computeIfAbsent(normalizedRegion, r -> new ReentrantLock());
        lock.lock();
        try {
            List<MatchmakingQueue> waitingInRegion = queueEntries.values().stream()
                    .filter(MatchmakingQueue::isWaiting)
                    .filter(e -> normalizedRegion.equals(e.getRegion()))
                    .collect(Collectors.toList());

            if (waitingInRegion.size() < strategy.getTeamSize() * 2) {
                return null;
            }

            List<MatchFormationResult> formed = strategy.formMatches(waitingInRegion, reference);
            if (formed.isEmpty()) {
                return null;
            }

            MatchFormationResult candidate = formed.get(0);
            Map<Integer, MatchmakingQueue> byPlayer = waitingInRegion.stream()
                    .collect(Collectors.toMap(MatchmakingQueue::getPlayerId, e -> e, (a, b) -> a));

            for (MatchParticipant p : candidate.getParticipants()) {
                MatchmakingQueue entry = byPlayer.get(p.getPlayerId());
                if (entry == null || !entry.isWaiting()) {
                    return null;
                }
            }

            int assignedMatchId = matchIdSeq.getAndIncrement();
            Match persistedMatch = new Match(
                    assignedMatchId,
                    candidate.getMatch().getMatchType(),
                    normalizedRegion,
                    "IN_PROGRESS",
                    reference,
                    null,
                    reference
            );

            List<MatchParticipant> persistedParticipants = new ArrayList<>(candidate.getParticipants().size());
            for (MatchParticipant p : candidate.getParticipants()) {
                MatchmakingQueue entry = byPlayer.get(p.getPlayerId());
                entry.markMatched();
                persistedParticipants.add(new MatchParticipant(
                        participantIdSeq.getAndIncrement(),
                        assignedMatchId,
                        p.getPlayerId(),
                        p.getTeam(),
                        reference
                ));
            }

            matches.put(assignedMatchId, persistedMatch);
            matchParticipants.put(assignedMatchId, persistedParticipants);

            return new MatchFormationResult(
                    persistedMatch,
                    persistedParticipants,
                    candidate.getStrategyName(),
                    candidate.getMinSkillRating(),
                    candidate.getMaxSkillRating(),
                    candidate.getTeamAAvgRating(),
                    candidate.getTeamBAvgRating()
            );
        } finally {
            lock.unlock();
        }
    }

    @Override
    public MatchResult submitMatchResult(int matchId, int winningTeam) throws MatchNotFoundException {
        Match match = matches.get(matchId);
        if (match == null) {
            throw new MatchNotFoundException("Match not found with ID: " + matchId);
        }
        if (winningTeam != 1 && winningTeam != 2) {
            throw new IllegalArgumentException("Winning team must be 1 (TEAM_A) or 2 (TEAM_B): " + winningTeam);
        }

        if ("PENDING".equals(match.getStatus())) {
            match.startMatch();
        }
        LocalDateTime completedAt = LocalDateTime.now();
        if ("IN_PROGRESS".equals(match.getStatus())) {
            match.completeMatch(completedAt);
        }

        String winTeamName = (winningTeam == 1) ? "TEAM_A" : "TEAM_B";
        String loseTeamName = (winningTeam == 1) ? "TEAM_B" : "TEAM_A";

        List<MatchParticipant> participants = matchParticipants.getOrDefault(matchId, List.of());
        Integer winnerId = participants.stream()
                .filter(p -> winTeamName.equals(p.getTeam()))
                .map(MatchParticipant::getPlayerId)
                .findFirst()
                .orElse(null);
        Integer loserId = participants.stream()
                .filter(p -> loseTeamName.equals(p.getTeam()))
                .map(MatchParticipant::getPlayerId)
                .findFirst()
                .orElse(null);

        MatchResult result = new MatchResult(
                resultIdSeq.getAndIncrement(),
                matchId,
                winnerId,
                loserId,
                16,
                10,
                (int) match.getDurationSeconds(),
                completedAt
        );
        result.validate();
        matchResults.put(matchId, result);
        matchWinningTeams.put(matchId, winningTeam);
        return result;
    }

    @Override
    public Player updateRating(int playerId, int matchId)
            throws PlayerNotFoundException, MatchNotFoundException {
        Player player = getPlayer(playerId);
        Match match = matches.get(matchId);
        MatchResult result = matchResults.get(matchId);
        Integer winningTeam = matchWinningTeams.get(matchId);
        if (match == null || result == null || winningTeam == null) {
            throw new MatchNotFoundException("Completed match result not found for match ID: " + matchId);
        }

        List<MatchParticipant> participants = matchParticipants.getOrDefault(matchId, List.of());
        String playerTeam = participants.stream()
                .filter(p -> p.getPlayerId() == playerId)
                .map(MatchParticipant::getTeam)
                .findFirst()
                .orElseThrow(() -> new PlayerNotFoundException(
                        "Player " + playerId + " did not participate in match " + matchId));

        String winTeamName = (winningTeam == 1) ? "TEAM_A" : "TEAM_B";
        boolean won = winTeamName.equals(playerTeam);

        int opponentAvgRating = (int) Math.round(participants.stream()
                .filter(p -> !playerTeam.equals(p.getTeam()))
                .map(p -> players.get(p.getPlayerId()))
                .filter(p -> p != null)
                .mapToInt(Player::getSkillRating)
                .average()
                .orElse(player.getSkillRating()));

        int delta = ratingCalculator.calculateRatingDelta(player.getSkillRating(), opponentAvgRating, won);
        if (won) {
            player.recordWin(Math.max(0, delta));
        } else {
            player.recordLoss(Math.max(0, -delta));
        }

        LeaderboardEntry entry = leaderboard.computeIfAbsent(playerId, id -> new LeaderboardEntry(
                leaderboardIdSeq.getAndIncrement(),
                playerId,
                0,
                0,
                0,
                0.0,
                player.getSkillRating(),
                LocalDateTime.now()
        ));
        entry.recordMatchOutcome(won, player.getSkillRating());
        return player;
    }

    @Override
    public List<LeaderboardEntry> getLeaderboardSnapshot(String region, int topN) {
        if (topN <= 0) {
            return Collections.emptyList();
        }
        String normalizedRegion = (region == null || region.trim().isEmpty())
                ? "GLOBAL"
                : region.trim().toUpperCase();

        List<LeaderboardEntry> filtered = leaderboard.values().stream()
                .filter(entry -> {
                    if ("GLOBAL".equals(normalizedRegion)) {
                        return true;
                    }
                    Player p = players.get(entry.getPlayerId());
                    return p != null && normalizedRegion.equals(p.getRegion());
                })
                .sorted(Comparator.comparingInt(LeaderboardEntry::getSkillRating).reversed()
                        .thenComparing(Comparator.comparingInt(LeaderboardEntry::getTotalWins).reversed())
                        .thenComparingInt(LeaderboardEntry::getPlayerId))
                .limit(topN)
                .collect(Collectors.toList());

        for (int i = 0; i < filtered.size(); i++) {
            filtered.get(i).setRankPosition(i + 1);
        }
        return filtered;
    }

    @Override
    public void banPlayer(int playerId, Duration duration, String reason) throws PlayerNotFoundException {
        Player player = getPlayer(playerId);
        if (duration == null || duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Ban duration must be positive");
        }
        LocalDateTime now = LocalDateTime.now();
        BanRecord record = new BanRecord(playerId, reason, now, now.plus(duration));
        activeBans.put(playerId, record);
        player.setStatus("BANNED");
    }

    @Override
    public void unbanPlayer(int playerId) throws PlayerNotFoundException {
        Player player = getPlayer(playerId);
        activeBans.remove(playerId);
        if ("BANNED".equals(player.getStatus())) {
            player.setStatus("ONLINE");
        }
    }

    public List<Player> getAllPlayers() {
        return new ArrayList<>(players.values());
    }

    public List<MatchmakingQueue> getWaitingQueueEntries() {
        return queueEntries.values().stream()
                .filter(MatchmakingQueue::isWaiting)
                .collect(Collectors.toList());
    }

    public List<MatchmakingQueue> getWaitingQueueEntries(String region) {
        if (region == null || region.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String normalized = region.trim().toUpperCase();
        return queueEntries.values().stream()
                .filter(MatchmakingQueue::isWaiting)
                .filter(e -> normalized.equals(e.getRegion()))
                .collect(Collectors.toList());
    }

    public List<MatchmakingQueue> getAllQueueEntries() {
        return new ArrayList<>(queueEntries.values());
    }

    public List<String> getActiveRegions() {
        return queueEntries.values().stream()
                .filter(MatchmakingQueue::isWaiting)
                .map(MatchmakingQueue::getRegion)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public int getFormedMatchCount() {
        return matches.size();
    }

    public MatchmakingStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(MatchmakingStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("MatchmakingStrategy cannot be null");
        }
        this.strategy = strategy;
    }

    private String normalizeRegion(String region, String fallback) {
        if (region != null && !region.trim().isEmpty()) {
            return region.trim().toUpperCase();
        }
        return (fallback != null && !fallback.trim().isEmpty()) ? fallback.trim().toUpperCase() : "GLOBAL";
    }
}
