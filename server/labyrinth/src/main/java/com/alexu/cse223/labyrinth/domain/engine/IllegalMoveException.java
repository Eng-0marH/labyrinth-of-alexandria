package com.alexu.cse223.labyrinth.domain.engine;

/**
 * Thrown when the hero tries a move that the rules reject, for example into a wall
 * or off the grid. Such a move does not consume a turn.
 * The REST layer maps this to HTTP 400.
 */
public class IllegalMoveException extends RuntimeException {

    /**
     * Creates the exception with a message explaining the rejected move.
     *
     * @param message what was wrong with the move
     */
    public IllegalMoveException(String message) {
        super(message);
    }
}
