package com.alexu.cse223.labyrinth.domain.creation;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Checks that a {@link Maze} obeys the rules of the game (spec section 2.1):
 * <ul>
 *   <li>width and height between {@value #MIN_SIZE} and {@value #MAX_SIZE};</li>
 *   <li>exactly one ENTRANCE and at least one EXIT;</li>
 *   <li>every LOOPHOLE has a distinct LOOPHOLE partner, and the pairing is symmetric;</li>
 *   <li>every EXIT can be reached from the ENTRANCE (breadth-first search).</li>
 * </ul>
 * {@code Maze} itself only stores cells; this class is the one place that judges them.
 */
public class MazeValidator {

    /** Smallest allowed width or height. */
    public static final int MIN_SIZE = 8;
    /** Largest allowed width or height. */
    public static final int MAX_SIZE = 40;

    /**
     * Finds every rule the maze breaks.
     *
     * @param maze the maze to check
     * @return the problems, one sentence each; empty if the maze is valid
     */
    public List<String> problems(Maze maze) {
        List<String> problems = new ArrayList<>();
        checkSize(maze, problems);

        List<Position> entrances = cellsOf(maze, CellType.ENTRANCE);
        List<Position> exits = cellsOf(maze, CellType.EXIT);
        if (entrances.size() != 1) {
            problems.add("expected exactly one ENTRANCE but found " + entrances.size());
        }
        if (exits.isEmpty()) {
            problems.add("expected at least one EXIT but found none");
        }
        checkLoopholes(maze, problems);

        if (entrances.size() == 1) {
            Set<Position> reachable = reachableFrom(maze, entrances.get(0));
            for (Position exit : exits) {
                if (!reachable.contains(exit)) {
                    problems.add("the EXIT at " + describe(exit) + " cannot be reached from the ENTRANCE");
                }
            }
        }
        return problems;
    }

    /**
     * Checks a maze and rejects it if it breaks any rule.
     *
     * @param maze the maze to check
     * @throws InvalidMazeException listing every broken rule
     */
    public void validate(Maze maze) {
        List<String> problems = problems(maze);
        if (!problems.isEmpty()) {
            throw new InvalidMazeException(problems);
        }
    }

    private void checkSize(Maze maze, List<String> problems) {
        if (maze.width() < MIN_SIZE || maze.width() > MAX_SIZE
                || maze.height() < MIN_SIZE || maze.height() > MAX_SIZE) {
            problems.add("size " + maze.width() + "x" + maze.height() + " is outside the allowed range "
                    + MIN_SIZE + ".." + MAX_SIZE);
        }
    }

    private void checkLoopholes(Maze maze, List<String> problems) {
        for (Position loophole : cellsOf(maze, CellType.LOOPHOLE)) {
            Position partner = maze.partnerOf(loophole);
            if (partner == null) {
                problems.add("the LOOPHOLE at " + describe(loophole) + " has no partner");
            } else if (partner.equals(loophole)) {
                problems.add("the LOOPHOLE at " + describe(loophole) + " is its own partner");
            } else if (maze.typeAt(partner) != CellType.LOOPHOLE) {
                problems.add("the partner of the LOOPHOLE at " + describe(loophole) + " is not a LOOPHOLE cell");
            } else if (!loophole.equals(maze.partnerOf(partner))) {
                problems.add("the LOOPHOLE pair at " + describe(loophole) + " and " + describe(partner)
                        + " is not symmetric");
            }
        }
    }

    /**
     * Breadth-first search for the cells the hero can reach. She cannot enter walls or wells
     * (a well costs a life and sends her back), and stepping on a loophole lands her on its
     * partner, which is where the search continues.
     */
    private Set<Position> reachableFrom(Maze maze, Position start) {
        Set<Position> seen = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        seen.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction direction : Direction.values()) {
                Position next = direction.move(current);
                CellType type = maze.typeAt(next);
                if (type == CellType.WALL || type == CellType.WELL) {
                    continue;
                }
                if (type == CellType.LOOPHOLE) {
                    next = maze.partnerOf(next);
                    if (next == null) {
                        continue;
                    }
                }
                if (seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen;
    }

    private List<Position> cellsOf(Maze maze, CellType type) {
        List<Position> result = new ArrayList<>();
        for (int y = 0; y < maze.height(); y++) {
            for (int x = 0; x < maze.width(); x++) {
                Position position = new Position(x, y);
                if (maze.typeAt(position) == type) {
                    result.add(position);
                }
            }
        }
        return result;
    }

    private String describe(Position position) {
        return "(" + position.x() + ", " + position.y() + ")";
    }
}
