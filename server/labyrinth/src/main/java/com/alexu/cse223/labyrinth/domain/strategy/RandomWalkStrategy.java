package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.List;

/**
 * Easy level: the enemy wanders blindly. Each turn it picks one of its legal neighbours
 * with equal probability and ignores where the hero is.
 */
public class RandomWalkStrategy implements EnemyMovementStrategy {

    /**
     * Picks a uniformly random legal neighbour.
     *
     * @param enemy        the enemy that is about to move
     * @param maze         the maze it walks in
     * @param heroPosition ignored: a blind wanderer does not know where the hero is
     * @param random       the source of randomness, used exactly once when a move exists
     * @return a random enterable neighbour, or the enemy's own cell if it is boxed in
     */
    @Override
    public Position nextMove(Enemy enemy, Maze maze, Position heroPosition, RandomSource random) {
        List<Position> options = LegalMoves.neighbours(maze, enemy.position());
        if (options.isEmpty()) {
            return enemy.position();
        }
        return LegalMoves.pickRandom(options, random);
    }
}
