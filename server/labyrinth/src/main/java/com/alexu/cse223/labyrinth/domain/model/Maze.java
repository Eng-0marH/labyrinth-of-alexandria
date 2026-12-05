package com.alexu.cse223.labyrinth.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The maze: a grid of cells plus the loophole pairs.
 * It only stores and answers questions. It does not check that the maze is valid.
 */
public class Maze {

    private final CellType[][] grid; // used as grid[y][x]: row first, then column
    private final Map<Position, Position> loopholePairs;

    /**
     * Creates a maze from a grid and its loophole pairs.
     *
     * @param grid          the cells, indexed as grid[y][x]
     * @param loopholePairs maps each loophole to its partner, listed in both directions
     */
    public Maze(CellType[][] grid, Map<Position, Position> loopholePairs) {
        this.grid = grid;
        this.loopholePairs = loopholePairs;
    }

    /**
     * Gives the number of columns.
     *
     * @return the width of the maze
     */
    public int width() {
        return grid[0].length;
    }

    /**
     * Gives the number of rows.
     *
     * @return the height of the maze
     */
    public int height() {
        return grid.length;
    }

    /**
     * Tells what kind of cell is at a position. Positions outside the grid count as WALL,
     * so "off the grid" and "into a wall" are handled the same way.
     *
     * @param position the cell to look at
     * @return the cell type, WALL if the position is outside the grid
     */
    public CellType typeAt(Position position) {
        boolean inside = position.x() >= 0 && position.x() < width()
                && position.y() >= 0 && position.y() < height();
        if (!inside) {
            return CellType.WALL;
        }
        return grid[position.y()][position.x()];
    }

    /**
     * Finds the entrance, where the hero starts and returns after losing a life.
     *
     * @return the position of the ENTRANCE cell, or null if the maze has none
     */
    public Position entrance() {
        List<Position> found = positionsOf(CellType.ENTRANCE);
        if (found.isEmpty()) {
            return null;
        }
        return found.get(0);
    }

    /**
     * Finds all exits.
     *
     * @return the positions of every EXIT cell, empty if there are none
     */
    public List<Position> exits() {
        return positionsOf(CellType.EXIT);
    }

    /**
     * Gives the other end of a loophole.
     *
     * @param loophole the position of a LOOPHOLE cell
     * @return the position of its partner, or null if it has none
     */
    public Position partnerOf(Position loophole) {
        return loopholePairs.get(loophole);
    }

    private List<Position> positionsOf(CellType type) {
        List<Position> result = new ArrayList<>();
        for (int y = 0; y < height(); y++) {
            for (int x = 0; x < width(); x++) {
                if (grid[y][x] == type) {
                    result.add(new Position(x, y));
                }
            }
        }
        return result;
    }
}
