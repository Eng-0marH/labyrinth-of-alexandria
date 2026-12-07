package com.alexu.cse223.labyrinth.domain.engine;

import static com.alexu.cse223.labyrinth.domain.model.CellType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GemSpawnerTest {

    // Fake random source: always gives the numbers we choose, so the test is predictable.
    private static class FixedRandom implements RandomSource {
        private final double roll;
        private final int index;

        FixedRandom(double roll, int index) {
            this.roll = roll;
            this.index = index;
        }

        @Override
        public int nextInt(int bound) {
            return index;
        }

        @Override
        public double nextDouble() {
            return roll;
        }
    }

    // One corridor: hero starts at (1,1), free FLOOR cells are (2,1) and (3,1).
    private final CellType[][] grid = {
            {WALL, WALL, WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, FLOOR, FLOOR, EXIT, WALL},
            {WALL, WALL, WALL, WALL, WALL, WALL}
    };
    private final Maze maze = new Maze(grid, Map.of());

    private GameState newState(Enemy... enemies) {
        return new GameState(maze, List.of(enemies));
    }

    @Test
    void spawnsGemWhenRollIsBelowProbability() {
        GameState state = newState();
        GemSpawner spawner = new GemSpawner(0.15, 3, new FixedRandom(0.0, 0));

        Position spawned = spawner.spawn(state);

        assertEquals(new Position(2, 1), spawned);
        assertTrue(state.gems().contains(new Position(2, 1)));
    }

    @Test
    void usesTheRandomIndexToChooseTheCell() {
        GameState state = newState();
        GemSpawner spawner = new GemSpawner(0.15, 3, new FixedRandom(0.0, 1));

        assertEquals(new Position(3, 1), spawner.spawn(state));
    }

    @Test
    void spawnsNothingWhenRollIsAboveProbability() {
        GameState state = newState();
        GemSpawner spawner = new GemSpawner(0.15, 3, new FixedRandom(0.9, 0));

        assertNull(spawner.spawn(state));
        assertTrue(state.gems().isEmpty());
    }

    @Test
    void spawnsNothingWhenMaxGemsIsReached() {
        GameState state = newState();
        state.gems().add(new Position(2, 1));
        GemSpawner spawner = new GemSpawner(1.0, 1, new FixedRandom(0.0, 0));

        assertNull(spawner.spawn(state));
        assertEquals(1, state.gems().size());
    }

    @Test
    void neverSpawnsOnHeroEnemyOrExistingGem() {
        GameState state = newState(new Enemy(new Position(2, 1)));
        GemSpawner spawner = new GemSpawner(1.0, 3, new FixedRandom(0.0, 0));

        // Hero is on (1,1) and an enemy is on (2,1): only (3,1) is free.
        assertEquals(new Position(3, 1), spawner.spawn(state));
        // Now (3,1) has a gem too: nothing is free.
        assertNull(spawner.spawn(state));
    }
}
