package com.alexu.cse223.labyrinth.domain.repository;

import java.util.Optional;

/**
 * Persistence contract for storing and retrieving active {@link GameSession}s by id.
 * Hides the storage mechanism (in-memory map, database, etc.) behind an interface.
 */
public interface GameRepository {

    /**
     * Stores or replaces a game session under its id.
     *
     * @param session the session to store
     */
    void save(GameSession session);

    /**
     * Looks up a game session by its unique id.
     *
     * @param gameId the id of the game
     * @return an {@link Optional} containing the session, or empty if not found
     */
    Optional<GameSession> findById(String gameId);

    /**
     * Removes a game session by id.
     *
     * @param gameId the id of the game to remove
     * @return true if a session existed and was removed, false otherwise
     */
    boolean deleteById(String gameId);

    /**
     * Removes all stored game sessions. Primarily used to keep unit tests independent.
     */
    void clear();
}