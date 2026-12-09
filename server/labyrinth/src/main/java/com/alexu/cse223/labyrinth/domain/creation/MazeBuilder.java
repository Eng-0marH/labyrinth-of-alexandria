package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Builder for {@link Maze}: assembles a maze piece by piece (cells, loophole pairs) and only
 * hands out a maze that passed the {@link MazeValidator}. Every maze loader goes through here,
 * so "a maze that breaks the rules never exists" is enforced in exactly one place.
 *
 * <p>A new builder is an all-WALL grid; the caller carves it out.
 */
public class MazeBuilder {

    private final CellType[][] grid; // grid[y][x]
    private final Map<Position, Position> loopholePairs = new HashMap<>();
    private final MazeValidator validator;

    /**
     * Starts an all-WALL maze, checked by a default {@link MazeValidator}.
     *
     * @param width  the number of columns, at least 1
     * @param height the number of rows, at least 1
     * @throws IllegalArgumentException if width or height is below 1
     */
    public MazeBuilder(int width, int height) {
        this(width, height, new MazeValidator());
    }

    /**
     * Starts an all-WALL maze with a custom validator.
     *
     * @param width     the number of columns, at least 1
     * @param height    the number of rows, at least 1
     * @param validator the rules the finished maze must obey
     * @throws IllegalArgumentException if width or height is below 1
     */
    public MazeBuilder(int width, int height, MazeValidator validator) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("A maze needs at least one column and one row, got "
                    + width + "x" + height);
        }
        this.grid = new CellType[height][width];
        for (CellType[] row : grid) {
            Arrays.fill(row, CellType.WALL);
        }
        this.validator = validator;
    }

    /**
     * Sets one cell. Overwriting a LOOPHOLE with another type also dissolves its pair.
     *
     * @param x    the column
     * @param y    the row
     * @param type the new cell type
     * @return this builder, so calls can be chained
     * @throws IllegalArgumentException if (x, y) is outside the grid
     */
    public MazeBuilder cell(int x, int y, CellType type) {
        requireInside(x, y);
        if (grid[y][x] == CellType.LOOPHOLE && type != CellType.LOOPHOLE) {
            Position partner = loopholePairs.remove(new Position(x, y));
            if (partner != null) {
                loopholePairs.remove(partner);
            }
        }
        grid[y][x] = type;
        return this;
    }

    /**
     * Turns two cells into a loophole pair (entering one teleports the hero to the other).
     *
     * @param a one end of the pair
     * @param b the other end
     * @return this builder, so calls can be chained
     * @throws IllegalArgumentException if a cell is outside the grid, both ends are the same
     *                                  cell, or a cell already belongs to a pair
     */
    public MazeBuilder loopholePair(Position a, Position b) {
        requireInside(a.x(), a.y());
        requireInside(b.x(), b.y());
        if (a.equals(b)) {
            throw new IllegalArgumentException("A loophole cannot be its own partner: " + a);
        }
        if (loopholePairs.containsKey(a) || loopholePairs.containsKey(b)) {
            throw new IllegalArgumentException("A loophole cell can belong to only one pair: " + a + " / " + b);
        }
        grid[a.y()][a.x()] = CellType.LOOPHOLE;
        grid[b.y()][b.x()] = CellType.LOOPHOLE;
        loopholePairs.put(a, b);
        loopholePairs.put(b, a);
        return this;
    }

    /**
     * Finishes the maze. The builder keeps its own copy of the grid, so it can be changed and
     * built again without affecting mazes already handed out.
     *
     * @return a validated maze
     * @throws InvalidMazeException listing every rule the maze breaks
     */
    public Maze build() {
        CellType[][] copy = new CellType[grid.length][];
        for (int y = 0; y < grid.length; y++) {
            copy[y] = grid[y].clone();
        }
        Maze maze = new Maze(copy, new HashMap<>(loopholePairs));
        validator.validate(maze);
        return maze;
    }

    private void requireInside(int x, int y) {
        if (x < 0 || x >= grid[0].length || y < 0 || y >= grid.length) {
            throw new IllegalArgumentException("Cell (" + x + ", " + y + ") is outside the "
                    + grid[0].length + "x" + grid.length + " grid");
        }
    }
}
