package com.alexu.cse223.labyrinth.domain.model;

/**
 * A cell on the maze grid. {@code x} is the column, {@code y} is the row,
 * (0, 0) is the top-left cell, and {@code y} grows downwards.
 *
 * @param x the column
 * @param y the row
 */
public record Position(int x, int y) {

    /**
     * Returns the cell {@code dx} columns and {@code dy} rows away.
     * The result may be outside the maze; {@code Maze} treats that as a wall.
     *
     * @param dx columns to add (negative = left)
     * @param dy rows to add (negative = up)
     * @return a new position, this one is unchanged
     */
    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    /**
     * Steps between this cell and another, ignoring walls.
     *
     * @param other the other cell
     * @return {@code |dx| + |dy|}
     */
    public int manhattanDistance(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
}
