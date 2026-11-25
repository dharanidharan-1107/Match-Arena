package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.MatchParticipant;
import com.hexaware.matcharena.exception.DuplicateEntryException;
import com.hexaware.matcharena.exception.InvalidDataException;

import java.util.List;

/**
 * Data Access Object (DAO) interface for MatchParticipant entities.
 * Defines operations for adding, updating, removing, and querying participants within matches.
 */
public interface MatchParticipantDAO {

    /**
     * Adds a participant to a match.
     *
     * @param participant the MatchParticipant entity to add
     * @throws DuplicateEntryException if the participant has already been added to the match
     */
    void addParticipant(MatchParticipant participant) throws DuplicateEntryException;

    /**
     * Retrieves a match participant by their unique participant ID.
     *
     * @param participantId the unique ID of the match participant
     * @return the MatchParticipant entity if found
     * @throws InvalidDataException if the participant ID is invalid or not found
     */
    MatchParticipant getParticipantById(int participantId) throws InvalidDataException;

    /**
     * Retrieves all match participants from the database.
     *
     * @return a List of all MatchParticipant entities
     */
    List<MatchParticipant> getAllParticipants();

    /**
     * Updates an existing participant's assignment or team details.
     *
     * @param participant the MatchParticipant entity with updated details
     * @throws InvalidDataException if the participant is invalid or not found
     */
    void updateParticipant(MatchParticipant participant) throws InvalidDataException;

    /**
     * Removes a participant from a match by their participant ID.
     *
     * @param participantId the unique ID of the match participant to remove
     * @throws InvalidDataException if the participant ID is invalid or not found
     */
    void removeParticipant(int participantId) throws InvalidDataException;

    /**
     * Retrieves all participants associated with a specific match.
     *
     * @param matchId the unique ID of the match
     * @return a List of MatchParticipant entities participating in the match
     */
    List<MatchParticipant> getParticipantsByMatchId(int matchId);

    /**
     * Retrieves all match participant entries associated with a specific player.
     *
     * @param playerId the unique ID of the player
     * @return a List of MatchParticipant entities for the specified player
     */
    List<MatchParticipant> getParticipantsByPlayerId(int playerId);
}
