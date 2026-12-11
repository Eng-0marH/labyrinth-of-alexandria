package com.alexu.cse223.labyrinth.domain.repository;

/**
 * Thrown when a client requests a game id that does not exist in the repository.
 * The REST layer maps this to HTTP 404.
 */
public class GameNotFoundException extends RuntimeException {

    /**
     * Creates the exception for a missing game id.
     *
     * @param gameId the id that was not found
     */
    public GameNotFoundException(String gameId) {
        super("Game not found: '" + gameId + "'");
    }
}