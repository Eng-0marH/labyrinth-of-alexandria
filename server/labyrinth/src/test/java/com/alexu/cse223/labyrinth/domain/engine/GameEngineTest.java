package com.alexu.cse223.labyrinth.domain.engine;

import static com.alexu.cse223.labyrinth.domain.model.CellType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GameEngineTest {

    // Two simple enemy behaviours, enough for the engine tests. B owns the real strategies.
    private static final EnemyMovementStrategy STAY = (enemy, maze, hero, random) -> enemy.position();
    private static final EnemyMovementStrategy CHASE = (enemy, maze, hero, random) -> hero;

    // ---- small mazes used by the tests ---------------------------------------------

    private static final CellType[][] CORRIDOR = {
            {WALL, WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, FLOOR, FLOOR, WALL},
            {WALL, WALL, WALL, WALL, WALL}
    };

    private static final CellType[][] WIDE = {
            {WALL, WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, FLOOR, FLOOR, WALL},
            {WALL, FLOOR, FLOOR, FLOOR, WALL},
            {WALL, WALL, WALL, WALL, WALL}
    };

    private static final CellType[][] EXIT_MAZE = {
            {WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, EXIT, WALL},
            {WALL, WALL, WALL, WALL}
    };

    private static final CellType[][] WELL_MAZE = {
            {WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, WELL, WALL},
            {WALL, WALL, WALL, WALL}
    };

    private static final CellType[][] GEM_MAZE = {
            {WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, FLOOR, WALL},
            {WALL, WALL, WALL, WALL}
    };

    private static final CellType[][] LOOPHOLE_MAZE = {
            {WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, LOOPHOLE, WALL},
            {WALL, LOOPHOLE, WALL, WALL}
    };

    private static final Map<Position, Position> LOOPHOLE_PAIRS = Map.of(
            new Position(2, 1), new Position(1, 2),
            new Position(1, 2), new Position(2, 1));

    // ---- helpers -------------------------------------------------------------------

    private static GameState state(CellType[][] grid, Enemy... enemies) {
        return new GameState(new Maze(grid, Map.of()), List.of(enemies));
    }

    private static GameState state(CellType[][] grid, Map<Position, Position> loopholes, Enemy... enemies) {
        return new GameState(new Maze(grid, loopholes), List.of(enemies));
    }

    /** An engine that never spawns gems, so a test only sees the rule it is checking. */
    private static GameEngine engine(GameState state, EnemyMovementStrategy strategy) {
        return new GameEngine(state, strategy, new GemSpawner(0.0, 0, new SeededRandomSource(1)),
                new SeededRandomSource(2));
    }

    // ---- tests ---------------------------------------------------------------------

    @Test
    void movesAreValidated() {
        GameState state = state(CORRIDOR);
        GameEngine engine = engine(state, STAY);

        // A legal move moves the hero and counts one turn.
        engine.move(Direction.RIGHT);
        assertEquals(new Position(2, 1), state.hero().position());
        assertEquals(1, state.turns());

        // A wall is rejected and does not count as a turn.
        assertThrows(IllegalMoveException.class, () -> engine.move(Direction.UP));
        assertEquals(new Position(2, 1), state.hero().position());
        assertEquals(1, state.turns());

        // A finished game accepts no move.
        state.setStatus(GameStatus.WON);
        assertThrows(GameOverException.class, () -> engine.move(Direction.DOWN));
    }

    @Test
    void exitWinsTheGame() {
        GameState state = state(EXIT_MAZE);
        List<GameEvent> events = new ArrayList<>();
        GameEngine engine = engine(state, STAY);
        engine.addListener(events::add);

        engine.move(Direction.RIGHT);

        assertEquals(GameStatus.WON, state.status());
        assertEquals(2, events.size());
        assertInstanceOf(HeroMoved.class, events.get(0));
        assertInstanceOf(GameEnded.class, events.get(1));
    }

    @Test
    void wellCostsALifeAndCanLoseTheGame() {
        GameState state = state(WELL_MAZE);
        List<GameEvent> events = new ArrayList<>();
        GameEngine engine = engine(state, STAY);
        engine.addListener(events::add);

        engine.move(Direction.RIGHT);
        assertEquals(2, state.hero().lives());
        assertEquals(new Position(1, 1), state.hero().position());
        assertEquals(GameStatus.PLAYING, state.status());
        assertInstanceOf(LifeLost.class, events.get(1));

        // One life left, then the well takes it: the game is lost.
        state.hero().loseLife();
        engine.move(Direction.RIGHT);
        assertEquals(GameStatus.LOST, state.status());
        assertInstanceOf(GameEnded.class, events.get(events.size() - 1));
    }

    @Test
    void loopholeTeleportsOnce() {
        GameState state = state(LOOPHOLE_MAZE, LOOPHOLE_PAIRS);
        List<GameEvent> events = new ArrayList<>();
        GameEngine engine = engine(state, STAY);
        engine.addListener(events::add);

        engine.move(Direction.RIGHT);

        // (2,1) sends the hero to (1,2). If the partner triggered again, it would be back on (2,1).
        assertEquals(new Position(1, 2), state.hero().position());
        assertInstanceOf(TeleportedThroughLoophole.class, events.get(1));
    }

    @Test
    void gemsGiveLifeUpToTheCapAndCanSpawn() {
        // Pick-up: a missing life comes back and the gem disappears.
        GameState state = state(GEM_MAZE);
        state.hero().loseLife();
        state.gems().add(new Position(2, 1));
        List<GameEvent> events = new ArrayList<>();
        GameEngine engine = engine(state, STAY);
        engine.addListener(events::add);

        engine.move(Direction.RIGHT);
        assertEquals(3, state.hero().lives());
        assertEquals(1, state.hero().gemsCollected());
        assertTrue(state.gems().isEmpty());
        assertInstanceOf(GemCollected.class, events.get(1));

        // At 5 lives a gem still counts, but lives stay at 5.
        GameState full = state(GEM_MAZE);
        for (int i = 0; i < 4; i++) {
            full.hero().collectGem();
        }
        full.gems().add(new Position(2, 1));
        engine(full, STAY).move(Direction.RIGHT);
        assertEquals(5, full.hero().lives());
        assertEquals(5, full.hero().gemsCollected());

        // Spawning: with probability 1 a gem appears after a turn.
        GameState spawn = state(CORRIDOR);
        GemSpawner spawner = new GemSpawner(1.0, 3, new SeededRandomSource(1));
        new GameEngine(spawn, STAY, spawner, new SeededRandomSource(2)).move(Direction.RIGHT);
        assertEquals(1, spawn.gems().size());
    }

    @Test
    void enemiesCostALifeAndOnlyMoveToLegalCells() {
        // The hero walks into an enemy.
        GameState heroIntoEnemy = state(CORRIDOR, new Enemy(new Position(2, 1)));
        engine(heroIntoEnemy, STAY).move(Direction.RIGHT);
        assertEquals(2, heroIntoEnemy.hero().lives());
        assertEquals(new Position(1, 1), heroIntoEnemy.hero().position());

        // The enemy walks into the hero.
        GameState enemyIntoHero = state(CORRIDOR, new Enemy(new Position(3, 1)));
        engine(enemyIntoHero, CHASE).move(Direction.RIGHT);
        assertEquals(2, enemyIntoHero.hero().lives());

        // A strategy answer on a wall is ignored: the enemy stays.
        Enemy blocked = new Enemy(new Position(3, 1));
        EnemyMovementStrategy intoWall = (enemy, maze, hero, random) -> new Position(0, 1);
        engine(state(CORRIDOR, blocked), intoWall).move(Direction.RIGHT);
        assertEquals(new Position(3, 1), blocked.position());

        // Two enemies never share a cell.
        Enemy first = new Enemy(new Position(2, 1));
        Enemy second = new Enemy(new Position(3, 1));
        EnemyMovementStrategy intoOtherEnemy = (enemy, maze, hero, random) -> new Position(3, 1);
        engine(state(WIDE, first, second), intoOtherEnemy).move(Direction.DOWN);
        assertNotEquals(first.position(), second.position());
    }

    @Test
    void enemyCannotStepOntoTheEntrance() {
        // The hero falls into the well and returns to the entrance; the enemy below tries to follow.
        CellType[][] wellWithEnemy = {
                {WALL, WALL, WALL, WALL},
                {WALL, ENTRANCE, WELL, WALL},
                {WALL, FLOOR, WALL, WALL},
                {WALL, WALL, WALL, WALL}
        };
        Enemy enemy = new Enemy(new Position(1, 2));
        GameState state = state(wellWithEnemy, enemy);
        engine(state, CHASE).move(Direction.RIGHT);

        assertEquals(2, state.hero().lives());              // only the well costs a life
        assertEquals(new Position(1, 2), enemy.position()); // the enemy was stopped
    }
}
