package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.Maze;

/**
 * Where a maze comes from. The game only ever asks a {@code MazeSource} for a {@link Maze};
 * whether it was written as JSON, as the legacy text format, or built in code is hidden behind
 * this interface (the target of the Adapter pattern).
 */
public interface MazeSource {

    /**
     * Reads and validates the maze.
     *
     * @return a valid maze
     * @throws InvalidMazeException if the data cannot be understood or breaks a maze rule
     */
    Maze load();
}
