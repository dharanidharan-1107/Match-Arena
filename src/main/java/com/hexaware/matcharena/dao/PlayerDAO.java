package com.hexaware.matcharena.dao;

import com.hexaware.matcharena.entity.Player;
import com.hexaware.matcharena.exception.DuplicateEntryException;
import com.hexaware.matcharena.exception.PlayerNotFoundException;

import java.util.List;

/**
 * Data Access Object (DAO) interface for Player entities.
 * Defines persistence and retrieval operations for player records in the Match Arena system.
 */
public interface PlayerDAO {

    /**
     * Inserts a new player into the database.
     *
     * @param player the Player entity to insert
     * @throws DuplicateEntryException if a player with the same username or email already exists
     */
    void insertPlayer(Player player) throws DuplicateEntryException;

    /**
     * Retrieves a player by their unique identifier.
     *
     * @param playerId the unique ID of the player
     * @return the Player entity if found
     * @throws PlayerNotFoundException if no player exists with the given ID
     */
    Player getPlayerById(int playerId) throws PlayerNotFoundException;

    /**
     * Retrieves all players from the database.
     *
     * @return a List of all Player entities
     */
    List<Player> getAllPlayers();

    /**
     * Updates an existing player's details in the database.
     *
     * @param player the Player entity containing updated information
     * @throws PlayerNotFoundException if the player does not exist
     */
    void updatePlayer(Player player) throws PlayerNotFoundException;

    /**
     * Deletes a player from the database by their unique identifier.
     *
     * @param playerId the unique ID of the player to delete
     * @throws PlayerNotFoundException if no player exists with the given ID
     */
    void deletePlayer(int playerId) throws PlayerNotFoundException;

    /**
     * Retrieves a player by their unique username.
     *
     * @param username the username of the player
     * @return the Player entity if found
     * @throws PlayerNotFoundException if no player exists with the given username
     */
    Player getPlayerByUsername(String username) throws PlayerNotFoundException;

    /**
     * Retrieves a player by their unique email address.
     *
     * @param email the email address of the player
     * @return the Player entity if found
     * @throws PlayerNotFoundException if no player exists with the given email
     */
    Player getPlayerByEmail(String email) throws PlayerNotFoundException;

    /**
     * Retrieves all players matching a specific online/presence status.
     *
     * @param status the status to filter by (e.g., 'ONLINE', 'OFFLINE', 'IN_MATCH')
     * @return a List of Player entities matching the status
     */
    List<Player> getPlayersByStatus(String status);

    /**
     * Retrieves the top players ordered by skill rating in descending order.
     *
     * @param limit the maximum number of players to retrieve
     * @return a List of the top Player entities by skill rating
     */
    List<Player> getTopPlayersBySkillRating(int limit);
}
