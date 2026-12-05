package com.alexu.cse223.labyrinth.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HeroTest {

    private final Hero hero = new Hero(new Position(1, 1));

    @Test
    void startsWithThreeLivesNoGemsAndGivenPosition() {
        assertEquals(new Position(1, 1), hero.position());
        assertEquals(3, hero.lives());
        assertEquals(0, hero.gemsCollected());
    }

    @Test
    void moveToChangesPosition() {
        hero.moveTo(new Position(2, 1));

        assertEquals(new Position(2, 1), hero.position());
    }

    @Test
    void loseLifeTakesOneLife() {
        hero.loseLife();

        assertEquals(2, hero.lives());
    }

    @Test
    void collectGemGivesOneLifeAndCountsTheGem() {
        hero.loseLife();

        hero.collectGem();

        assertEquals(3, hero.lives());
        assertEquals(1, hero.gemsCollected());
    }

    @Test
    void livesAreCappedAtFiveButGemsStillCount() {
        for (int i = 0; i < 4; i++) {
            hero.collectGem();
        }

        assertEquals(5, hero.lives());
        assertEquals(4, hero.gemsCollected());
    }
}
