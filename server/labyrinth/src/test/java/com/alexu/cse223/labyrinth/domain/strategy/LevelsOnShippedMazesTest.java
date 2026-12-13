package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.adapter.MazeCatalog;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.creation.GuardianEnemyFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Plays whole games with the real levels on the shipped mazes: checks that enemies keep
 * obeying the rules, and that a seed replays identically.
 */
class LevelsOnShippedMazesTest {

    private final MazeCatalog catalog = MazeCatalog.shipped();
    private final LevelRegistry levels = LevelRegistry.withDefaults();
    private final EnemyFactory factory = new GuardianEnemyFactory();

    /** Plays up to 300 hero moves and returns the enemy positions after every turn. */
    private List<String> play(String mazeId, String level, long seed, boolean checkRules) {
        Maze maze = catalog.load(mazeId);
        LevelProfile profile = levels.profile(level);
        SeededRandomSource random = new SeededRandomSource(seed);
        List<Enemy> enemies = factory.createEnemies(maze, profile.enemyCount(), random);
        GameState state = new GameState(maze, enemies);
        GameEngine engine = new GameEngine(state, profile.newStrategy(), new GemSpawner(0.15, 3, random), random);

        SeededRandomSource hero = new SeededRandomSource(seed + 1000);
        Direction[] directions = Direction.values();
        List<String> trace = new ArrayList<>();
        for (int i = 0; i < 300 && !state.isOver(); i++) {
            try {
                engine.move(directions[hero.nextInt(directions.length)]);
            } catch (IllegalMoveException e) {
                continue; // bumped into a wall: no turn was used
            }
            List<Position> where = state.enemies().stream().map(enemy -> enemy.position()).toList();
            trace.add(where.toString());
            if (checkRules) {
                Set<Position> distinct = new HashSet<>(where);
                assertEquals(where.size(), distinct.size(), "two enemies share a cell on turn " + state.turns());
                for (Position p : where) {
                    assertTrue(LegalMoves.isEnterable(maze, p), "enemy on forbidden cell " + p);
                }
            }
        }
        return trace;
    }

    @Test
    void enemiesObeyTheRulesOnEveryMazeAndLevel() {
        for (MazeCatalog.MazeInfo info : catalog.list()) {
            for (String level : levels.levels()) {
                for (long seed = 1; seed <= 5; seed++) {
                    play(info.id(), level, seed, true);
                }
            }
        }
    }

    @Test
    void aSeedReplaysIdentically() {
        for (String level : levels.levels()) {
            assertEquals(play("catacombs", level, 123, false), play("catacombs", level, 123, false), level);
        }
    }

    @Test
    void differentSeedsPlayDifferently() {
        assertTrue(!play("serapeum", "EASY", 1, false).equals(play("serapeum", "EASY", 2, false)));
    }

    @Test
    void hardEnemiesStayCloserToAStandingHeroThanEasyOnes() {
        // the hero steps back and forth next to the entrance while the enemies move
        assertTrue(averageGap("HARD") < averageGap("EASY"));
    }

    /** Mean Manhattan distance between enemies and the hero while she paces near the entrance. */
    private double averageGap(String level) {
        Maze maze = catalog.load("pharos");
        Position home = maze.entrance();
        double total = 0;
        int samples = 0;
        for (long seed = 1; seed <= 10; seed++) {
            LevelProfile profile = levels.profile(level);
            SeededRandomSource random = new SeededRandomSource(seed);
            List<Enemy> enemies = factory.createEnemies(maze, profile.enemyCount(), random);
            GameState state = new GameState(maze, enemies);
            GameEngine engine = new GameEngine(state, profile.newStrategy(), new GemSpawner(0, 0, random), random);
            for (int turn = 0; turn < 12 && !state.isOver(); turn++) {
                // step out of the entrance, then back, so she stays in the same area
                engine.move(towardHome(maze, state.hero().position(), home));
                Position hero = state.hero().position();
                for (Enemy enemy : state.enemies()) {
                    total += enemy.position().manhattanDistance(hero);
                    samples++;
                }
            }
        }
        return total / samples;
    }

    /** A legal direction that brings the hero closer to the entrance (or any legal one if none). */
    private Direction towardHome(Maze maze, Position from, Position home) {
        Direction best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Direction direction : Direction.values()) {
            Position next = direction.move(from);
            if (maze.typeAt(next) == CellType.WALL) {
                continue;
            }
            int distance = next.manhattanDistance(home);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = direction;
            }
        }
        if (best == null) {
            throw new IllegalStateException("No legal move from " + from);
        }
        return best;
    }
}
