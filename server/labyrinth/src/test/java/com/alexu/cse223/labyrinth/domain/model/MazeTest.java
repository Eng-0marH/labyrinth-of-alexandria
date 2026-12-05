package com.alexu.cse223.labyrinth.domain.model;

import static com.alexu.cse223.labyrinth.domain.model.CellType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MazeTest {

    // 5 columns x 3 rows
    private final CellType[][] grid = {
            {WALL, WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, LOOPHOLE, FLOOR, EXIT},
            {WALL, LOOPHOLE, FLOOR, WELL, WALL}
    };
    private final Position loopholeA = new Position(2, 1);
    private final Position loopholeB = new Position(1, 2);
    private final Maze maze = new Maze(grid, Map.of(loopholeA, loopholeB, loopholeB, loopholeA));

    @Test
    void sizeIsColumnsByRows() {
        assertEquals(5, maze.width());
        assertEquals(3, maze.height());
    }

    @Test
    void typeAtGivesTheCellType() {
        assertEquals(WELL, maze.typeAt(new Position(3, 2)));
        assertEquals(FLOOR, maze.typeAt(new Position(3, 1)));
    }

    @Test
    void positionsOutsideTheGridAreWalls() {
        assertEquals(WALL, maze.typeAt(new Position(-1, 1)));
        assertEquals(WALL, maze.typeAt(new Position(5, 1)));
        assertEquals(WALL, maze.typeAt(new Position(1, -1)));
        assertEquals(WALL, maze.typeAt(new Position(1, 3)));
    }

    @Test
    void entranceAndExitsAreFound() {
        assertEquals(new Position(1, 1), maze.entrance());
        assertEquals(List.of(new Position(4, 1)), maze.exits());
    }

    @Test
    void partnerOfWorksBothWaysAndIsNullForOtherCells() {
        assertEquals(loopholeB, maze.partnerOf(loopholeA));
        assertEquals(loopholeA, maze.partnerOf(loopholeB));
        assertNull(maze.partnerOf(new Position(3, 1)));
    }
}
