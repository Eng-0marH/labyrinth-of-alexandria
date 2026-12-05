package com.alexu.cse223.labyrinth.domain.model;

/**
 * this interface is Where all randomness in the game comes from
 * for random numbers and never calls Math.random().
 */
public interface RandomSource {

    /**
     * Gives a random whole number from 0 up to(but not including) bound.
     *
     * @param bound the upper limit, must be greater than 0
     * @return a number between 0 and bound - 1
     */
    int nextInt(int bound);

    /**
     * Gives a random decimal number from 0.0 up to(but not including) 1.0
     * Used for chances: "if nextDouble() is below 0.15, a gem appears"
     *
     * @return a number from 0.0 (included) to 1.0 (not included)
     */
    double nextDouble();
}
