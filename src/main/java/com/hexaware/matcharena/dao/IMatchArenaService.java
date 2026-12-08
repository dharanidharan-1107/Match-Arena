package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.LeaderboardEntry;
import com.hexaware.matcharena.entity.MatchFormationResult;
import com.hexaware.matcharena.entity.MatchResult;
import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.exception.MatchNotFoundException;
import com.hexaware.matcharena.exception.PlayerBannedException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;

import java.time.Duration;
import java.util.List;

/**
 * Service contract for MatchArena matchmaking, match lifecycle, ratings,
 * leaderboards, and player moderation operations.
 */
public interface IMatchArenaService {

    /**
     * Adds an eligible player to the matchmaking queue for the specified region.
     *
     * @param playerId unique player identifier
     * @param region   matchmaking region
     * @return created MatchmakingQueue entry
     * @throws PlayerNotFoundException if no player exists with playerId
     * @throws PlayerBannedException   if the player currently has an active ban
     */
    MatchmakingQueue enqueuePlayer(int playerId, String region)
            throws PlayerNotFoundException, PlayerBannedException;

    /**
     * Removes a waiting player from the matchmaking queue (cancellation).
     *
     * @param queueEntryId queue entry identifier
     * @return true if removed/cancelled, false if not found or already claimed
     */
    boolean dequeuePlayer(long queueEntryId);

    /**
     * Scans the given region's queue for a compatible group of players and forms
     * a match, atomically claiming the matched queue entries.
     *
     * @param region matchmaking region
     * @return MatchFormationResult if a match formed, or null if too few compatible players
     */
    MatchFormationResult formMatch(String region);

    /**
     * Records the outcome of a completed match.
     *
     * @param matchId     unique match identifier
     * @param winningTeam winning team number (1 for TEAM_A, 2 for TEAM_B)
     * @return recorded MatchResult
     * @throws MatchNotFoundException if no match exists with matchId
     */
    MatchResult submitMatchResult(int matchId, int winningTeam) throws MatchNotFoundException;

    /**
     * Recalculates and persists a player's skill rating based on a completed match result.
     *
     * @param playerId unique player identifier
     * @param matchId  unique match identifier
     * @return updated Player with recalculated rating
     * @throws PlayerNotFoundException if the player does not exist
     * @throws MatchNotFoundException  if the match or its result does not exist
     */
    Player updateRating(int playerId, int matchId)
            throws PlayerNotFoundException, MatchNotFoundException;

    /**
     * Returns the current top-N leaderboard entries for the specified region.
     *
     * @param region region filter (or "GLOBAL" for all regions)
     * @param topN   maximum number of entries to return
     * @return ordered list of LeaderboardEntry records
     */
    List<LeaderboardEntry> getLeaderboardSnapshot(String region, int topN);

    /**
     * Temporarily bans a player from entering the matchmaking queue.
     *
     * @param playerId unique player identifier
     * @param duration ban duration
     * @param reason   moderation reason
     * @throws PlayerNotFoundException if no player exists with playerId
     */
    void banPlayer(int playerId, Duration duration, String reason) throws PlayerNotFoundException;

    /**
     * Lifts an active ban on a player.
     *
     * @param playerId unique player identifier
     * @throws PlayerNotFoundException if no player exists with playerId
     */
    void unbanPlayer(int playerId) throws PlayerNotFoundException;
}
