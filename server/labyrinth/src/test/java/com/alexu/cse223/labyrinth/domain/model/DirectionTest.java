package com.alexu.cse223.labyrinth.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DirectionTest {

    private final Position start = new Position(2, 2);

    @Test
    void upDecreasesY() {
        assertEquals(new Position(2, 1), Direction.UP.move(start));
    }

    @Test
    void downIncreasesY() {
        assertEquals(new Position(2, 3), Direction.DOWN.move(start));
    }

    @Test
    void leftDecreasesX() {
        assertEquals(new Position(1, 2), Direction.LEFT.move(start));
    }

    @Test
    void rightIncreasesX() {
        assertEquals(new Position(3, 2), Direction.RIGHT.move(start));
    }
}
