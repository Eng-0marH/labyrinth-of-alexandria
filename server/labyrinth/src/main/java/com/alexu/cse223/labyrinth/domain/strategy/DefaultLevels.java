package com.alexu.cse223.labyrinth.domain.strategy;

/**
 * The levels that ship with the game. To add a level, write its strategy class and add one
 * {@code register} line here.
 */
public final class DefaultLevels {

    private DefaultLevels() {
    }

    /**
     * Registers EASY (2 blind wanderers), MEDIUM (3 greedy hunters with radius
     * {@value GreedyChaseStrategy#DEFAULT_SENSING_RADIUS}) and HARD (3 shortest-path hunters).
     *
     * @param registry the registry to fill
     */
    public static void registerAll(LevelRegistry registry) {
        registry.register(new LevelProfile("EASY", 2, RandomWalkStrategy::new));
        registry.register(new LevelProfile("MEDIUM", 3,
                () -> new GreedyChaseStrategy(GreedyChaseStrategy.DEFAULT_SENSING_RADIUS)));
        registry.register(new LevelProfile("HARD", 3, ShortestPathChaseStrategy::new));
    }
}
