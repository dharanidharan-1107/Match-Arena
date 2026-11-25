package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.LeaderboardEntry;
import com.hexaware.matcharena.exception.DuplicateEntryException;
import com.hexaware.matcharena.exception.InvalidDataException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;

import java.util.List;

/**
 * Data Access Object (DAO) interface for LeaderboardEntry entities.
 * Defines operations for managing player rankings, win rates, and leaderboard standing records.
 */
public interface LeaderboardEntryDAO {

    /**
     * Inserts a new leaderboard entry into the database.
     *
     * @param entry the LeaderboardEntry entity to insert
     * @throws DuplicateEntryException if an entry for the player already exists
     */
    void insertEntry(LeaderboardEntry entry) throws DuplicateEntryException;

    /**
     * Retrieves a leaderboard entry by its unique leaderboard ID.
     *
     * @param leaderboardId the unique ID of the leaderboard entry
     * @return the LeaderboardEntry entity if found
     * @throws InvalidDataException if the leaderboard ID is invalid or not found
     */
    LeaderboardEntry getEntryById(int leaderboardId) throws InvalidDataException;

    /**
     * Retrieves all leaderboard entries.
     *
     * @return a List of all LeaderboardEntry entities
     */
    List<LeaderboardEntry> getAllEntries();

    /**
     * Updates an existing leaderboard entry's stats or rank position.
     *
     * @param entry the LeaderboardEntry entity with updated data
     * @throws InvalidDataException if the entry is invalid or not found
     */
    void updateEntry(LeaderboardEntry entry) throws InvalidDataException;

    /**
     * Deletes a leaderboard entry by its unique identifier.
     *
     * @param leaderboardId the unique ID of the leaderboard entry to delete
     * @throws InvalidDataException if the leaderboard ID is invalid or not found
     */
    void deleteEntry(int leaderboardId) throws InvalidDataException;

    /**
     * Retrieves the leaderboard entry associated with a specific player.
     *
     * @param playerId the unique ID of the player
     * @return the LeaderboardEntry entity for the specified player
     * @throws PlayerNotFoundException if no leaderboard entry exists for the given player
     */
    LeaderboardEntry getEntryByPlayerId(int playerId) throws PlayerNotFoundException;

    /**
     * Retrieves the top leaderboard entries ordered by rank position or skill rating.
     *
     * @param limit the maximum number of top entries to return
     * @return a List of the top LeaderboardEntry entities
     */
    List<LeaderboardEntry> getTopEntries(int limit);
}
