package com.alexu.cse223.labyrinth.domain.model;

/**
 * The stage a game is in: still Playing, won, or lost.
 * Moves are only accepted while the status is PLAYING.
 */
public enum GameStatus {
    PLAYING,
    WON,
    LOST
}
