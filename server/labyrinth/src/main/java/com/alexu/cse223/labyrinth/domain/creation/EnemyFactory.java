package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.strategy.LegalMoves;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Factory Method for the inhabitants of a maze. {@link #createEnemies} decides <em>where</em>
 * enemies start (the same for every kind); the abstract {@link #createEnemy} decides <em>what</em>
 * gets created. A new kind of enemy is a new subclass, and the placement code is untouched.
 *
 * <p>Placement rules: enemies start on plain FLOOR cells that can be walked to from the entrance,
 * all on different cells, preferably at least {@value #MIN_SPAWN_DISTANCE} cells (Manhattan)
 * away from the entrance so the hero is not attacked on turn one.
 */
public abstract class EnemyFactory {

    /** Preferred minimum Manhattan distance between the entrance and an enemy's start cell. */
    public static final int MIN_SPAWN_DISTANCE = 5;

    /**
     * Creates one enemy. This is the factory method that subclasses implement.
     *
     * @param start the cell the enemy starts on
     * @return a new enemy standing on {@code start}
     */
    protected abstract Enemy createEnemy(Position start);

    /**
     * Creates and places a number of enemies. The same seed gives the same placement.
     *
     * @param maze   the maze to place them in (it must have an entrance)
     * @param count  how many enemies to create, at least 1
     * @param random the source of randomness for choosing start cells
     * @return the new enemies, each on its own FLOOR cell
     * @throws IllegalArgumentException if {@code count} is below 1 or the maze has fewer usable
     *                                  start cells than {@code count}
     */
    public final List<Enemy> createEnemies(Maze maze, int count, RandomSource random) {
        if (count < 1) {
            throw new IllegalArgumentException("Cannot create " + count + " enemies");
        }
        Position entrance = maze.entrance();
        List<Position> far = new ArrayList<>();
        List<Position> near = new ArrayList<>();
        for (Position cell : walkableFloorFrom(maze, entrance)) {
            if (cell.manhattanDistance(entrance) >= MIN_SPAWN_DISTANCE) {
                far.add(cell);
            } else {
                near.add(cell);
            }
        }

        List<Enemy> enemies = new ArrayList<>();
        while (enemies.size() < count && !far.isEmpty()) {
            enemies.add(createEnemy(far.remove(random.nextInt(far.size()))));
        }
        // Small maze: fall back to the cells farthest from the entrance.
        near.sort(Comparator.comparingInt((Position p) -> p.manhattanDistance(entrance)).reversed());
        for (Position cell : near) {
            if (enemies.size() >= count) {
                break;
            }
            enemies.add(createEnemy(cell));
        }
        if (enemies.size() < count) {
            throw new IllegalArgumentException("The maze has room for only " + enemies.size()
                    + " enemies, but " + count + " were requested");
        }
        return enemies;
    }

    /** FLOOR cells an enemy could walk to from the entrance, in breadth-first order. */
    private List<Position> walkableFloorFrom(Maze maze, Position entrance) {
        List<Position> floor = new ArrayList<>();
        Set<Position> seen = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        seen.add(entrance);
        queue.add(entrance);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (maze.typeAt(current) == CellType.FLOOR) {
                floor.add(current);
            }
            for (Position next : LegalMoves.neighbours(maze, current)) {
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return floor;
    }
}
