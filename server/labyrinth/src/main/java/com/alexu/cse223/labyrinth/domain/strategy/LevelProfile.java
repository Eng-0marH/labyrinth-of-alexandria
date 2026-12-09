package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Everything a difficulty level stands for: its name, how many enemies it has, and how to build
 * the movement strategy those enemies use. A level is data, not a class hierarchy, so inventing
 * a new level never touches an existing class.
 *
 * @param id              the level name, stored upper-case ("EASY", "HARD", ...)
 * @param enemyCount      how many enemies the level places, at least 1
 * @param strategyFactory builds a fresh strategy for each new game
 */
public record LevelProfile(String id, int enemyCount, Supplier<EnemyMovementStrategy> strategyFactory) {

    /**
     * Validates and normalises the profile.
     *
     * @throws IllegalArgumentException if the id is blank, the enemy count is below 1, or the
     *                                  factory is missing
     */
    public LevelProfile {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("A level needs a name");
        }
        if (enemyCount < 1) {
            throw new IllegalArgumentException("A level needs at least one enemy, got " + enemyCount);
        }
        if (strategyFactory == null) {
            throw new IllegalArgumentException("A level needs a strategy factory");
        }
        id = id.trim().toUpperCase(Locale.ROOT);
    }

    /**
     * Builds the movement strategy for a new game on this level.
     *
     * @return a new strategy instance
     */
    public EnemyMovementStrategy newStrategy() {
        return strategyFactory.get();
    }
}
