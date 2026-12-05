package com.alexu.cse223.labyrinth.domain.model;

/**
 * The kinds of cell a maze is made of. Each cell is exactly one of these.
 */
public enum CellType {
    WALL,
    FLOOR,
    ENTRANCE,
    EXIT,
    WELL,
    LOOPHOLE
}
