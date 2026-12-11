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
    void enemiesMayStandOnFloorOnly() {
        assertTrue(LegalMoves.isEnterable(maze, new Position(2, 1)));  // floor
        assertFalse(LegalMoves.isEnterable(maze, new Position(1, 1))); // entrance is safe
        assertFalse(LegalMoves.isEnterable(maze, new Position(3, 1))); // exit is safe
        assertFalse(LegalMoves.isEnterable(maze, new Position(1, 2))); // well
        assertFalse(LegalMoves.isEnterable(maze, new Position(2, 2))); // loophole
        assertFalse(LegalMoves.isEnterable(maze, new Position(0, 0))); // wall
        assertFalse(LegalMoves.isEnterable(maze, new Position(-1, 1))); // off the grid
    }

    @Test
    void neighboursComeInDirectionOrderAndSkipForbiddenCells() {
        // From the exit (3,1): DOWN is (3,2), then LEFT is (2,1). UP and RIGHT are walls.
        assertEquals(List.of(new Position(3, 2), new Position(2, 1)),
                LegalMoves.neighbours(maze, new Position(3, 1)));
        assertEquals(List.of(new Position(2, 1)), LegalMoves.neighbours(maze, new Position(1, 1)));
    }

    @Test
    void pickRandomUsesTheRandomSourceAndRejectsEmptyLists() {
        List<Position> options = List.of(new Position(0, 0), new Position(1, 1), new Position(2, 2));
        assertEquals(new Position(1, 1), LegalMoves.pickRandom(options, TestMazes.fixed(1)));
        assertThrows(IllegalArgumentException.class, () -> LegalMoves.pickRandom(List.of(), TestMazes.fixed(0)));
    }
}
