package com.alexu.cse223.labyrinth.domain;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/** Test helpers: build small mazes from text without running the validator. */
public final class TestMazes {

    private TestMazes() {
    }

    /**
     * Builds a maze from rows of text: # wall, . floor, E entrance, X exit, W well,
     * digits 1-9 for loophole pairs. Not validated, so tests can use tiny or broken mazes.
     */
    public static Maze parse(String... rows) {
        CellType[][] grid = new CellType[rows.length][rows[0].length()];
        Map<Character, List<Position>> digits = new HashMap<>();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char c = rows[y].charAt(x);
                grid[y][x] = switch (c) {
                    case '#' -> CellType.WALL;
                    case '.' -> CellType.FLOOR;
                    case 'E' -> CellType.ENTRANCE;
                    case 'X' -> CellType.EXIT;
                    case 'W' -> CellType.WELL;
                    default -> {
                        digits.computeIfAbsent(c, k -> new ArrayList<>()).add(new Position(x, y));
                        yield CellType.LOOPHOLE;
                    }
                };
            }
        }
        Map<Position, Position> pairs = new HashMap<>();
        for (List<Position> ends : digits.values()) {
            if (ends.size() == 2) {
                pairs.put(ends.get(0), ends.get(1));
                pairs.put(ends.get(1), ends.get(0));
            }
        }
        return new Maze(grid, pairs);
    }

    /** A random source that always answers the same index, for exact assertions. */
    public static RandomSource fixed(int index) {
        return new RandomSource() {
            @Override
            public int nextInt(int bound) {
                return Math.min(index, bound - 1);
            }

            @Override
            public double nextDouble() {
                return 0.0;
            }
        };
    }
}
