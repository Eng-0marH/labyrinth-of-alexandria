package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.ArrayList;
import java.util.List;

/**
 * Medium level: the enemy hunts the hero when it senses her. Within the sensing radius
 * (measured in Manhattan distance) it takes the step that most reduces the distance to the hero,
 * ignoring walls in between, so it can get stuck behind a wall. Outside the radius, or when no
 * neighbour gets it closer, it wanders like {@link RandomWalkStrategy}.
 */
public class GreedyChaseStrategy implements EnemyMovementStrategy {

    /** The sensing radius used by the default MEDIUM level. */
    public static final int DEFAULT_SENSING_RADIUS = 5;

    private final int sensingRadius;
    private final EnemyMovementStrategy wander = new RandomWalkStrategy();

    /**
     * Creates a greedy chaser.
     *
     * @param sensingRadius how far away (Manhattan distance, in cells) the enemy notices the hero
     * @throws IllegalArgumentException if the radius is not positive
     */
    public GreedyChaseStrategy(int sensingRadius) {
        if (sensingRadius <= 0) {
            throw new IllegalArgumentException("The sensing radius must be positive, got " + sensingRadius);
        }
        this.sensingRadius = sensingRadius;
    }

    /**
     * Gives the sensing radius.
     *
     * @return the Manhattan distance within which the enemy hunts
     */
    public int sensingRadius() {
        return sensingRadius;
    }

    /**
     * Chooses the next cell: a step closer to the hero if she is within the sensing radius and
     * some neighbour is strictly closer, a random step otherwise. Ties between equally good
     * steps are broken at random.
     *
     * @param enemy        the enemy that is about to move
     * @param maze         the maze it walks in
     * @param heroPosition where the hero is now
     * @param random       the source of randomness (tie-breaks and wandering)
     * @return the chosen enterable neighbour, or the enemy's own cell if it is boxed in
     */
    @Override
    public Position nextMove(Enemy enemy, Maze maze, Position heroPosition, RandomSource random) {
        Position from = enemy.position();
        int current = from.manhattanDistance(heroPosition);
        if (current > sensingRadius) {
            return wander.nextMove(enemy, maze, heroPosition, random);
        }

        List<Position> closest = new ArrayList<>();
        int best = current; // a step must be strictly better than staying where we are
        for (Position option : LegalMoves.neighbours(maze, from)) {
            int distance = option.manhattanDistance(heroPosition);
            if (distance < best) {
                best = distance;
                closest.clear();
            }
            if (distance == best && distance < current) {
                closest.add(option);
            }
        }
        if (closest.isEmpty()) {
            return wander.nextMove(enemy, maze, heroPosition, random);
        }
        return LegalMoves.pickRandom(closest, random);
    }
}
