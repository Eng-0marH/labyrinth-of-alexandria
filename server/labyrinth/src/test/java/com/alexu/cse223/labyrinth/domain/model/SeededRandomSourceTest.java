package com.alexu.cse223.labyrinth.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SeededRandomSourceTest {

    @Test
    void sameSeedGivesSameNumbers() {
        SeededRandomSource first = new SeededRandomSource(42);
        SeededRandomSource second = new SeededRandomSource(42);

        for (int i = 0; i < 10; i++) {
            assertEquals(first.nextInt(100), second.nextInt(100));
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    @Test
    void nextIntStaysBelowTheBound() {
        SeededRandomSource random = new SeededRandomSource(1);

        for (int i = 0; i < 100; i++) {
            int number = random.nextInt(4);
            assertTrue(number >= 0 && number < 4);
        }
    }

    @Test
    void nextDoubleStaysBetweenZeroAndOne() {
        SeededRandomSource random = new SeededRandomSource(1);

        for (int i = 0; i < 100; i++) {
            double number = random.nextDouble();
            assertTrue(number >= 0.0 && number < 1.0);
        }
    }
}
