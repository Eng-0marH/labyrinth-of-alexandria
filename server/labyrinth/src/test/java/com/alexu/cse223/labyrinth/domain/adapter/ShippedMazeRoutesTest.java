package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Playability check for the shipped mazes: no single corridor may be the only route from
 * the entrance to an exit. Otherwise one enemy standing in that corridor makes the maze
 * unwinnable, which is exactly what happened before the mazes were redesigned.
 */
class ShippedMazeRoutesTest {

    private final MazeCatalog catalog = MazeCatalog.shipped();

    @Test
    void noSingleCorridorIsTheOnlyRouteToAnExit() {
        for (MazeCatalog.MazeInfo info : catalog.list()) {
            Maze maze = catalog.load(info.id());
            Position entrance = maze.entrance();
            for (int y = 0; y < maze.height(); y++) {
                for (int x = 0; x < maze.width(); x++) {
                    Position from = new Position(x, y);
                    if (!walkable(maze, from)) {
                        continue;
                    }
                    // Each passage is checked once: to the right or down.
                    for (Direction direction : List.of(Direction.RIGHT, Direction.DOWN)) {
                        Position to = direction.move(from);
                        if (!walkable(maze, to)) {
                            continue;
                        }
                        for (Position exit : maze.exits()) {
                            assertTrue(reachableWithout(maze, entrance, exit, from, to),
                                    info.id() + ": removing the corridor " + from + " -> " + to
                                            + " cuts off the exit " + exit);
                        }
                    }
                }
            }
        }
    }

    /** Breadth-first search that pretends one corridor does not exist. */
    private boolean reachableWithout(Maze maze, Position start, Position goal,
                                     Position blockedA, Position blockedB) {
        Set<Position> seen = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(goal)) {
                return true;
            }
            for (Direction direction : Direction.values()) {
                Position next = direction.move(current);
                if (isSameCorridor(current, next, blockedA, blockedB)) {
                    continue;
                }
                if (walkable(maze, next) && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return false;
    }

    private boolean isSameCorridor(Position a, Position b, Position c, Position d) {
        return (a.equals(c) && b.equals(d)) || (a.equals(d) && b.equals(c));
    }

    /** The hero can walk on everything but walls and wells. */
    private boolean walkable(Maze maze, Position position) {
        CellType type = maze.typeAt(position);
        return type != CellType.WALL && type != CellType.WELL;
    }
}
