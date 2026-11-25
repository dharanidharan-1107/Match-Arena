package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.MatchmakingQueue;
import com.hexaware.matcharena.exception.DuplicateEntryException;
import com.hexaware.matcharena.exception.InvalidDataException;

import java.util.List;

/**
 * Data Access Object (DAO) interface for MatchmakingQueue entities.
 * Defines operations for queuing players, managing queue state, and retrieving matchmaking entries.
 */
public interface MatchmakingQueueDAO {

    /**
     * Adds a player entry into the matchmaking queue.
     *
     * @param entry the MatchmakingQueue entry to add
     * @throws DuplicateEntryException if the player is already queued
     */
    void addToQueue(MatchmakingQueue entry) throws DuplicateEntryException;

    /**
     * Retrieves a matchmaking queue entry by its unique identifier.
     *
     * @param queueId the unique ID of the queue entry
     * @return the MatchmakingQueue entry if found
     * @throws InvalidDataException if the queue ID is invalid or the entry is not found
     */
    MatchmakingQueue getQueueEntryById(int queueId) throws InvalidDataException;

    /**
     * Retrieves all entries currently recorded in the matchmaking queue table.
     *
     * @return a List of all MatchmakingQueue entries
     */
    List<MatchmakingQueue> getAllQueueEntries();

    /**
     * Updates an existing matchmaking queue entry's state or preferences.
     *
     * @param entry the MatchmakingQueue entry containing updated data
     * @throws InvalidDataException if the entry is invalid or not found
     */
    void updateQueueEntry(MatchmakingQueue entry) throws InvalidDataException;

    /**
     * Removes an entry from the matchmaking queue by its unique ID.
     *
     * @param queueId the unique ID of the queue entry to remove
     * @throws InvalidDataException if the queue ID is invalid or not found
     */
    void removeFromQueue(int queueId) throws InvalidDataException;

    /**
     * Retrieves a matchmaking queue entry associated with a specific player ID.
     *
     * @param playerId the unique ID of the player
     * @return the MatchmakingQueue entry for the given player
     * @throws InvalidDataException if the player ID is invalid or not found in the queue
     */
    MatchmakingQueue getQueueEntryByPlayerId(int playerId) throws InvalidDataException;

    /**
     * Retrieves all queue entries with a status of 'WAITING'.
     *
     * @return a List of MatchmakingQueue entries waiting to be matched
     */
    List<MatchmakingQueue> getWaitingPlayers();
}
