package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class LevelRegistryTest {

    private final LevelRegistry registry = LevelRegistry.withDefaults();

    @Test
    void defaultsRegisterEasyMediumHardInOrder() {
        assertEquals(List.of("EASY", "MEDIUM", "HARD"), registry.levels());
    }

    @Test
    void eachLevelMapsToItsStrategy() {
        assertInstanceOf(RandomWalkStrategy.class, registry.strategyFor("EASY"));
        assertInstanceOf(GreedyChaseStrategy.class, registry.strategyFor("MEDIUM"));
        assertInstanceOf(ShortestPathChaseStrategy.class, registry.strategyFor("HARD"));
    }

    @Test
    void mediumUsesTheDefaultSensingRadius() {
        GreedyChaseStrategy medium = assertInstanceOf(GreedyChaseStrategy.class, registry.strategyFor("MEDIUM"));
        assertEquals(GreedyChaseStrategy.DEFAULT_SENSING_RADIUS, medium.sensingRadius());
    }

    @Test
    void lookupIsCaseInsensitiveAndTrimsWhitespace() {
        assertInstanceOf(ShortestPathChaseStrategy.class, registry.strategyFor("hard"));
        assertInstanceOf(RandomWalkStrategy.class, registry.strategyFor("  Easy "));
    }

    @Test
    void everyGameGetsItsOwnStrategyInstance() {
        assertNotSame(registry.strategyFor("EASY"), registry.strategyFor("EASY"));
    }

    @Test
    void everyLevelHasAtLeastTwoEnemies() {
        for (String level : registry.levels()) {
            assertTrue(registry.profile(level).enemyCount() >= 2, level);
        }
    }

    @Test
    void unknownOrMissingLevelIsRejectedWithTheKnownNames() {
        UnknownLevelException e = assertThrows(UnknownLevelException.class, () -> registry.strategyFor("NIGHTMARE"));
        assertTrue(e.getMessage().contains("NIGHTMARE"));
        assertTrue(e.getMessage().contains("EASY"));
        assertThrows(UnknownLevelException.class, () -> registry.profile(null));
    }

    @Test
    void duplicateRegistrationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> registry.register(new LevelProfile("easy", 2, RandomWalkStrategy::new)));
    }

    /** A brand-new strategy: it is the only new class the fourth level needs. */
    static class StandStillStrategy implements EnemyMovementStrategy {
        @Override
        public Position nextMove(Enemy enemy, Maze maze, Position heroPosition, RandomSource random) {
            return enemy.position();
        }
    }

    @Test
    void aFourthLevelNeedsOnlyANewClassAndOneRegistration() {
        registry.register(new LevelProfile("nightmare", 5, StandStillStrategy::new));

        assertEquals(List.of("EASY", "MEDIUM", "HARD", "NIGHTMARE"), registry.levels());
        assertInstanceOf(StandStillStrategy.class, registry.strategyFor("Nightmare"));
        assertEquals(5, registry.profile("NIGHTMARE").enemyCount());
        // the existing levels are untouched
        assertInstanceOf(ShortestPathChaseStrategy.class, registry.strategyFor("HARD"));
    }

    @Test
    void profileValidatesAndNormalisesItsFields() {
        assertEquals("EASY", new LevelProfile(" easy ", 1, RandomWalkStrategy::new).id());
        assertThrows(IllegalArgumentException.class, () -> new LevelProfile(" ", 2, RandomWalkStrategy::new));
        assertThrows(IllegalArgumentException.class, () -> new LevelProfile(null, 2, RandomWalkStrategy::new));
        assertThrows(IllegalArgumentException.class, () -> new LevelProfile("X", 0, RandomWalkStrategy::new));
        assertThrows(IllegalArgumentException.class, () -> new LevelProfile("X", 2, null));
    }
}
