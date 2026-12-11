package com.alexu.cse223.labyrinth.domain.model;

/**
 * The four directions the hero can move in.
 * Remember: y grows downwards, so UP means y - 1.
 */
public enum Direction {
    /** One row up: y - 1. */
    UP(0, -1),
    /** One row down: y + 1. */
    DOWN(0, 1),
    /** One column left: x - 1. */
    LEFT(-1, 0),
    /** One column right: x + 1. */
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Gives the cell next to a position in this direction.
     * May be outside the maze; the Maze class checks that.
     *
     * @param from the starting position
     * @return the neighbouring position, "from" is unchanged
     */
    public Position move(Position from) {
        return from.translate(dx, dy);
    }
}
