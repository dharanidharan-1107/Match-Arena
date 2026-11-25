package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.MatchResult;
import com.hexaware.matcharena.exception.DuplicateEntryException;
import com.hexaware.matcharena.exception.InvalidDataException;
import com.hexaware.matcharena.exception.MatchNotFoundException;

import java.util.List;

/**
 * Data Access Object (DAO) interface for MatchResult entities.
 * Defines persistence and lookup operations for post-match scores, winners, and statistics.
 */
public interface MatchResultDAO {

    /**
     * Inserts a match result into the database.
     *
     * @param result the MatchResult entity to insert
     * @throws DuplicateEntryException if a result for this match already exists
     */
    void insertResult(MatchResult result) throws DuplicateEntryException;

    /**
     * Retrieves a match result by its unique result ID.
     *
     * @param resultId the unique ID of the match result
     * @return the MatchResult entity if found
     * @throws InvalidDataException if the result ID is invalid or not found
     */
    MatchResult getResultById(int resultId) throws InvalidDataException;

    /**
     * Retrieves all recorded match results.
     *
     * @return a List of all MatchResult entities
     */
    List<MatchResult> getAllResults();

    /**
     * Updates an existing match result in the database.
     *
     * @param result the MatchResult entity containing updated details
     * @throws InvalidDataException if the result is invalid or not found
     */
    void updateResult(MatchResult result) throws InvalidDataException;

    /**
     * Deletes a match result from the database by its unique identifier.
     *
     * @param resultId the unique ID of the result to delete
     * @throws InvalidDataException if the result ID is invalid or not found
     */
    void deleteResult(int resultId) throws InvalidDataException;

    /**
     * Retrieves the match result associated with a specific match ID.
     *
     * @param matchId the unique ID of the match
     * @return the MatchResult entity for the given match
     * @throws MatchNotFoundException if no result or match exists with the specified match ID
     */
    MatchResult getResultByMatchId(int matchId) throws MatchNotFoundException;
}
