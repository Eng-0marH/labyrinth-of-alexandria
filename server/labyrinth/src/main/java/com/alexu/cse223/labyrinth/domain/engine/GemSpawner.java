package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.ArrayList;
import java.util.List;

/**
 * Decides each turn whether a new gem appears, and where.
 * A gem appears with a given probability, never above a maximum number of gems,
 * and only on a free FLOOR cell.
 */
public class GemSpawner {

    private final double probability;
    private final int maxGems;
    private final RandomSource random;

    /**
     * Creates a spawner.
     *
     * @param probability the chance of a gem per turn, from 0.0 to 1.0 (suggested 0.15)
     * @param maxGems     the most gems allowed on the board at once (suggested 3)
     * @param random      the source of randomness
     */
    public GemSpawner(double probability, int maxGems, RandomSource random) {
        this.probability = probability;
        this.maxGems = maxGems;
        this.random = random;
    }

    /**
     * Maybe puts a new gem on the board. If one appears, it is added to the game state.
     * No random number is used when the board already has the maximum number of gems.
     *
     * @param state the game to add the gem to
     * @return the position of the new gem, or null if no gem appeared
     */
    public Position spawn(GameState state) {
        if (state.gems().size() >= maxGems) {
            return null;
        }
        if (random.nextDouble() >= probability) {
            return null;
        }
        List<Position> freeCells = freeFloorCells(state);
        if (freeCells.isEmpty()) {
            return null;
        }
        Position chosen = freeCells.get(random.nextInt(freeCells.size()));
        state.gems().add(chosen);
        return chosen;
    }

    private List<Position> freeFloorCells(GameState state) {
        Maze maze = state.maze();
        List<Position> result = new ArrayList<>();
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                Position position = new Position(x, y);
                if (maze.typeAt(position) == CellType.FLOOR && isFree(state, position)) {
                    result.add(position);
                }
            }
        }
        return result;
    }

    private boolean isFree(GameState state, Position position) {
        if (state.gems().contains(position)) {
            return false;
        }
        if (state.hero().position().equals(position)) {
            return false;
        }
        for (Enemy enemy : state.enemies()) {
            if (enemy.position().equals(position)) {
                return false;
            }
        }
        return true;
    }
}
