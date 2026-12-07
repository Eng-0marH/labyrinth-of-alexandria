package com.alexu.cse223.labyrinth.domain.engine;

/**
 * Thrown when a move is attempted on a game that has already been won or lost.
 * The REST layer maps this to HTTP 409.
 */
public class GameOverException extends RuntimeException {

    /**
     * Creates the exception with a message explaining why no move was accepted.
     *
     * @param message what state the game is in
     */
    public GameOverException(String message) {
        super(message);
    }
}
