package com.alexu.cse223.labyrinth.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EnemyTest {

    @Test
    void startsOnTheGivenPosition() {
        Enemy enemy = new Enemy(new Position(3, 4));

        assertEquals(new Position(3, 4), enemy.position());
    }

    @Test
    void moveToChangesPosition() {
        Enemy enemy = new Enemy(new Position(3, 4));

        enemy.moveTo(new Position(3, 5));

        assertEquals(new Position(3, 5), enemy.position());
    }
}
