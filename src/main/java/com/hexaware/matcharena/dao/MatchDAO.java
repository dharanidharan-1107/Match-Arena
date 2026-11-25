package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.Match;
import com.hexaware.matcharena.exception.MatchNotFoundException;

import java.util.List;

/**
 * Data Access Object (DAO) interface for Match entities.
 * Defines persistence, update, deletion, and query operations for matches.
 */
public interface MatchDAO {

    /**
     * Creates and records a new match in the database.
     *
     * @param match the Match entity to create
     */
    void createMatch(Match match);

    /**
     * Retrieves a match by its unique identifier.
     *
     * @param matchId the unique ID of the match
     * @return the Match entity if found
     * @throws MatchNotFoundException if no match exists with the specified ID
     */
    Match getMatchById(int matchId) throws MatchNotFoundException;

    /**
     * Retrieves all matches recorded in the database.
     *
     * @return a List of all Match entities
     */
    List<Match> getAllMatches();

    /**
     * Updates an existing match's status, timings, or configuration.
     *
     * @param match the Match entity with updated information
     * @throws MatchNotFoundException if the match does not exist
     */
    void updateMatch(Match match) throws MatchNotFoundException;

    /**
     * Deletes a match from the database by its unique identifier.
     *
     * @param matchId the unique ID of the match to delete
     * @throws MatchNotFoundException if no match exists with the specified ID
     */
    void deleteMatch(int matchId) throws MatchNotFoundException;

    /**
     * Retrieves all matches matching a given status.
     *
     * @param status the match status (e.g., 'PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')
     * @return a List of Match entities matching the status
     */
    List<Match> getMatchesByStatus(String status);

    /**
     * Retrieves all matches matching a given match type.
     *
     * @param matchType the match type (e.g., 'RANKED', 'CASUAL')
     * @return a List of Match entities matching the match type
     */
    List<Match> getMatchesByType(String matchType);
}
