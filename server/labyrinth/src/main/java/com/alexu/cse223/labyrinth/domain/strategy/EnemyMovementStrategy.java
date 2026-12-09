package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;

/**
 * Decides where an enemy moves next. This is the Strategy interface: each difficulty level plugs
 * in its own implementation ({@link RandomWalkStrategy}, {@link GreedyChaseStrategy},
 * {@link ShortestPathChaseStrategy}) and the {@link LevelRegistry} picks one per game.
 *
 * <p>The engine calls {@code nextMove} once per enemy per turn and ignores an answer that is a
 * wall, well, loophole or a cell another enemy occupies (that enemy then stays put).
 */
public interface EnemyMovementStrategy {

    /**
     * Chooses the next cell for an enemy. The enemy never enters WALL, WELL or LOOPHOLE cells.
     *
     * @param enemy        the enemy that is about to move
     * @param maze         the maze it walks in
     * @param heroPosition where the hero is now
     * @param random       the source of randomness
     * @return the cell to move to, or the enemy's current cell if it has no legal move
     */
    Position nextMove(Enemy enemy, Maze maze, Position heroPosition, RandomSource random);
}
