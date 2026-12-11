package com.alexu.cse223.labyrinth.domain.model;

/**
 * The kinds of cell a maze is made of. Each cell is exactly one of these.
 */
public enum CellType {
    /** A solid wall; nothing can enter it. */
    WALL,
    /** Open ground. */
    FLOOR,
    /** Where the hero starts and returns to after losing a life. */
    ENTRANCE,
    /** Reaching it wins the game. */
    EXIT,
    /** A shaft: entering costs one life. */
    WELL,
    /** A portal to the paired LOOPHOLE cell. */
    LOOPHOLE
}
