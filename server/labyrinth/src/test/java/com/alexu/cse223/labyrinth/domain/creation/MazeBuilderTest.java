package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class MazeBuilderTest {

    /** An 8x8 maze: a corridor along row 1 from the entrance to the exit. */
    private MazeBuilder corridor() {
        MazeBuilder builder = new MazeBuilder(8, 8);
        for (int x = 1; x <= 6; x++) {
            builder.cell(x, 1, CellType.FLOOR);
        }
        return builder.cell(1, 1, CellType.ENTRANCE).cell(6, 1, CellType.EXIT);
    }

    @Test
    void buildsAMazeCellByCell() {
        Maze maze = corridor().cell(3, 1, CellType.WELL).cell(3, 2, CellType.FLOOR).cell(4, 2, CellType.FLOOR)
                .cell(5, 2, CellType.FLOOR).cell(2, 2, CellType.FLOOR).build();

        assertEquals(8, maze.width());
        assertEquals(8, maze.height());
        assertEquals(new Position(1, 1), maze.entrance());
        assertEquals(List.of(new Position(6, 1)), maze.exits());
        assertEquals(CellType.WELL, maze.typeAt(new Position(3, 1)));
        assertEquals(CellType.WALL, maze.typeAt(new Position(0, 0)));
    }

    @Test
    void startsAsAllWall() {
        MazeBuilder builder = new MazeBuilder(8, 8);
        InvalidMazeException e = assertThrows(InvalidMazeException.class, builder::build);
        assertTrue(e.getMessage().contains("ENTRANCE"));
    }

    @Test
    void recordsLoopholePairsInBothDirections() {
        Maze maze = corridor()
                .loopholePair(new Position(3, 1), new Position(5, 1))
                .build();
        assertEquals(CellType.LOOPHOLE, maze.typeAt(new Position(3, 1)));
        assertEquals(new Position(5, 1), maze.partnerOf(new Position(3, 1)));
        assertEquals(new Position(3, 1), maze.partnerOf(new Position(5, 1)));
    }

    @Test
    void rejectsBadLoopholePairs() {
        MazeBuilder builder = corridor();
        assertThrows(IllegalArgumentException.class,
                () -> builder.loopholePair(new Position(3, 1), new Position(3, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> builder.loopholePair(new Position(3, 1), new Position(30, 1)));
        builder.loopholePair(new Position(3, 1), new Position(4, 1));
        assertThrows(IllegalArgumentException.class,
                () -> builder.loopholePair(new Position(4, 1), new Position(5, 1)));
    }

    @Test
    void overwritingALoopholeDissolvesItsPair() {
        MazeBuilder builder = corridor().loopholePair(new Position(3, 1), new Position(4, 1));
        builder.cell(3, 1, CellType.FLOOR);
        // (4,1) is still a LOOPHOLE cell but its pair is gone, so the maze is invalid
        InvalidMazeException e = assertThrows(InvalidMazeException.class, builder::build);
        assertTrue(e.getMessage().contains("has no partner"));
    }

    @Test
    void rejectsCellsOutsideTheGrid() {
        MazeBuilder builder = new MazeBuilder(8, 8);
        assertThrows(IllegalArgumentException.class, () -> builder.cell(8, 0, CellType.FLOOR));
        assertThrows(IllegalArgumentException.class, () -> builder.cell(0, -1, CellType.FLOOR));
    }

    @Test
    void rejectsAnEmptyGrid() {
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder(0, 8));
        assertThrows(IllegalArgumentException.class, () -> new MazeBuilder(8, 0));
    }

    @Test
    void builtMazesAreIndependentOfTheBuilder() {
        MazeBuilder builder = corridor();
        Maze first = builder.build();
        builder.cell(3, 1, CellType.WALL); // would cut the corridor
        assertEquals(CellType.FLOOR, first.typeAt(new Position(3, 1)));
    }

    @Test
    void usesTheValidatorItWasGiven() {
        MazeValidator lenient = new MazeValidator() {
            @Override
            public void validate(Maze maze) {
                // accept anything
            }
        };
        Maze tiny = new MazeBuilder(3, 3, lenient).build();
        assertEquals(3, tiny.width());
        assertNull(tiny.entrance());
    }
}
