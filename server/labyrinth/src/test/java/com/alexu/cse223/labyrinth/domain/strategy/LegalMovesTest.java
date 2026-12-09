package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.TestMazes;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class LegalMovesTest {

    private final Maze maze = TestMazes.parse(
            "#####",
            "#E.X#",
            "#W1.#",
            "#.#1#",
            "#####");

    @Test
    void enemiesMayStandOnFloorEntranceAndExitOnly() {
        assertTrue(LegalMoves.isEnterable(maze, new Position(2, 1)));
        assertTrue(LegalMoves.isEnterable(maze, new Position(1, 1)));
        assertTrue(LegalMoves.isEnterable(maze, new Position(3, 1)));
        assertFalse(LegalMoves.isEnterable(maze, new Position(1, 2))); // well
        assertFalse(LegalMoves.isEnterable(maze, new Position(2, 2))); // loophole
        assertFalse(LegalMoves.isEnterable(maze, new Position(0, 0))); // wall
        assertFalse(LegalMoves.isEnterable(maze, new Position(-1, 1))); // off the grid
    }

    @Test
    void neighboursComeInDirectionOrderAndSkipForbiddenCells() {
        assertEquals(List.of(new Position(1, 1), new Position(3, 1)), LegalMoves.neighbours(maze, new Position(2, 1)));
        assertEquals(List.of(new Position(2, 1)), LegalMoves.neighbours(maze, new Position(1, 1)));
    }

    @Test
    void pickRandomUsesTheRandomSourceAndRejectsEmptyLists() {
        List<Position> options = List.of(new Position(0, 0), new Position(1, 1), new Position(2, 2));
        assertEquals(new Position(1, 1), LegalMoves.pickRandom(options, TestMazes.fixed(1)));
        assertThrows(IllegalArgumentException.class, () -> LegalMoves.pickRandom(List.of(), TestMazes.fixed(0)));
    }
}
