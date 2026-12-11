package com.alexu.cse223.labyrinth.domain.strategy;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared helpers for enemy strategies: which cells an enemy may stand on and which
 * neighbours it can step to. Keeping the rule "enemies walk only on FLOOR" in one place
 * means the three strategies cannot disagree about it.
 */
public final class LegalMoves {

    private LegalMoves() {
    }

    /**
     * Tells whether an enemy may stand on a cell. Enemies walk only on FLOOR cells.
     * The ENTRANCE and EXIT are safe cells for the hero, and WALL, WELL and LOOPHOLE are
     * never enterable; cells outside the grid count as WALL.
     *
     * @param maze     the maze to look in
     * @param position the cell to test
     * @return true for FLOOR cells, false otherwise
     */
    public static boolean isEnterable(Maze maze, Position position) {
        CellType type = maze.typeAt(position);
        return type == CellType.FLOOR;
    }

    /**
     * Lists the cells an enemy can step to from a position. The order is always the order of
     * {@link Direction#values()} (UP, DOWN, LEFT, RIGHT), so results are deterministic.
     *
     * @param maze the maze to look in
     * @param from the cell the enemy stands on
     * @return the enterable neighbouring cells, empty if the enemy is boxed in
     */
    public static List<Position> neighbours(Maze maze, Position from) {
        List<Position> result = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            Position next = direction.move(from);
            if (isEnterable(maze, next)) {
                result.add(next);
            }
        }
        return result;
    }

    /**
     * Picks one cell uniformly at random.
     *
     * @param options the candidate cells, must not be empty
     * @param random  the source of randomness (never {@code Math.random()})
     * @return one of the options
     * @throws IllegalArgumentException if {@code options} is empty
     */
    public static Position pickRandom(List<Position> options, RandomSource random) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("Cannot pick from an empty list of cells");
        }
        return options.get(random.nextInt(options.size()));
    }
}
