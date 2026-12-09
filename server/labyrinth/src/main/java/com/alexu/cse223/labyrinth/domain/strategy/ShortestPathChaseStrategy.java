package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Hard level: the enemy hunts the hero through the maze along a shortest path, recomputed every
 * turn with a breadth-first search.
 *
 * <p>The search starts at the hero and spreads outwards over cells enemies may enter, so one
 * search gives the distance of every cell to the hero. The enemy then steps to the neighbour with
 * the smallest distance. Starting from the hero (and not from the enemy) also works when the hero
 * stands on a LOOPHOLE cell, which enemies cannot enter: they simply gather next to it.
 */
public class ShortestPathChaseStrategy implements EnemyMovementStrategy {

    private static final int UNREACHED = -1;

    private final EnemyMovementStrategy wander = new RandomWalkStrategy();

    /**
     * Chooses the next cell on a shortest walking path to the hero. Ties between equally short
     * paths are broken by the order UP, DOWN, LEFT, RIGHT, so the choice is deterministic. If the
     * hero cannot be reached on foot (for example she teleported into a separate region), the
     * enemy wanders at random instead of freezing.
     *
     * @param enemy        the enemy that is about to move
     * @param maze         the maze it walks in
     * @param heroPosition where the hero is now
     * @param random       the source of randomness, only used when the hero is unreachable
     * @return the next cell on a shortest path, or the enemy's own cell when it already stands
     *         next to a hero it cannot step onto
     */
    @Override
    public Position nextMove(Enemy enemy, Maze maze, Position heroPosition, RandomSource random) {
        Position from = enemy.position();
        int[][] distance = distancesTo(maze, heroPosition);
        int here = distanceAt(distance, from);
        if (here == UNREACHED) {
            return wander.nextMove(enemy, maze, heroPosition, random);
        }

        Position best = from;
        int bestDistance = here;
        for (Position option : LegalMoves.neighbours(maze, from)) {
            int d = distanceAt(distance, option);
            if (d != UNREACHED && d < bestDistance) {
                best = option;
                bestDistance = d;
            }
        }
        return best;
    }

    /** Breadth-first search from the hero over enterable cells; result is indexed [y][x]. */
    private int[][] distancesTo(Maze maze, Position hero) {
        int[][] distance = new int[maze.height()][maze.width()];
        for (int[] row : distance) {
            java.util.Arrays.fill(row, UNREACHED);
        }
        distance[hero.y()][hero.x()] = 0;
        Deque<Position> queue = new ArrayDeque<>();
        queue.add(hero);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            int next = distance[current.y()][current.x()] + 1;
            for (Direction direction : Direction.values()) {
                Position neighbour = direction.move(current);
                if (LegalMoves.isEnterable(maze, neighbour) && distance[neighbour.y()][neighbour.x()] == UNREACHED) {
                    distance[neighbour.y()][neighbour.x()] = next;
                    queue.add(neighbour);
                }
            }
        }
        return distance;
    }

    private int distanceAt(int[][] distance, Position position) {
        return distance[position.y()][position.x()];
    }
}
