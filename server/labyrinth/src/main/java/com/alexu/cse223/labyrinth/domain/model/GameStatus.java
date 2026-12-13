package com.alexu.cse223.labyrinth.domain.model;

/**
 * The stage a game is in: still Playing, won, or lost.
 * Moves are only accepted while the status is PLAYING.
 */
public enum GameStatus {
    /** The game is still running. */
    PLAYING,
    /** The hero reached an exit. */
    WON,
    /** The hero has no lives left. */
    LOST
}
