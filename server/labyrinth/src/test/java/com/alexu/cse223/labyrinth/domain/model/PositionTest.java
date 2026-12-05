package com.alexu.cse223.labyrinth.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void translateReturnsNewPosition() {
        Position start = new Position(2, 3);

        Position moved = start.translate(1, -1);

        assertEquals(new Position(3, 2), moved);
        assertEquals(new Position(2, 3), start);
    }

    @Test
    void translateCanLeaveTheGrid() {
        assertEquals(new Position(-1, 0), new Position(0, 0).translate(-1, 0));
    }

    @Test
    void samePositionsAreEqual() {
        assertEquals(new Position(4, 5), new Position(4, 5));
        assertNotEquals(new Position(4, 5), new Position(5, 4));
    }

    @Test
    void manhattanDistanceAddsTheDifferences() {
        assertEquals(7, new Position(1, 1).manhattanDistance(new Position(4, 5)));
        assertEquals(0, new Position(3, 3).manhattanDistance(new Position(3, 3)));
    }
}
