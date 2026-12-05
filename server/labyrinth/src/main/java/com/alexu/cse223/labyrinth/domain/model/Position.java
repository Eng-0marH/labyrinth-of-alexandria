package com.alexu.cse223.labyrinth.domain.model;

/**
 * A cell coordinate on the maze grid. x is the column, y is the row.
 * (0, 0) is the top-left cell, and y grows downwards.
 *
 * @param x the column
 * @param y the row
 */
public record Position(int x, int y) {

    /**
     * Gives the position shifted by dx columns and dy rows.
     * May be outside the maze; the Maze class checks that.
     *
     * @param dx columns to move (negative = left)
     * @param dy rows to move (negative = up)
     * @return a new position, this one is unchanged
     */
    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    /**
     * Distance in steps between two positions if there were no walls.
     *
     * @param other the position to measure to
     * @return |dx| + |dy|, never negative
     */
    public int manhattanDistance(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}