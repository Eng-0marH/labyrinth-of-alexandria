package com.alexu.cse223.labyrinth.domain.model;

import java.util.Random;

/**
 * A RandomSource that starts from a seed number.
 * The same seed always gives the same sequence of numbers, so a game can be replayed.
 */
public class SeededRandomSource implements RandomSource {

    private final Random random;

    /**
     * Creates a random source from a seed.
     *
     * @param seed the starting number, the same seed gives the same sequence
     */
    public SeededRandomSource(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }

    @Override
    public double nextDouble() {
        return random.nextDouble();
    }
}
