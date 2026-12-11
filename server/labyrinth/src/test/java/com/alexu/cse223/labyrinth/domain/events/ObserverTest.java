package com.alexu.cse223.labyrinth.domain.events;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.model.*;
import java.util.List;
import org.junit.jupiter.api.Test;

class ObserverTest {

    private Maze sampleMaze() {
        MazeBuilder builder = new MazeBuilder(8, 8)
                .cell(1, 1, CellType.ENTRANCE)
                .cell(2, 1, CellType.FLOOR)
                .cell(3, 1, CellType.FLOOR)
                .cell(4, 1, CellType.FLOOR)
                .cell(5, 1, CellType.FLOOR)
                .cell(6, 1, CellType.EXIT)
                .cell(1, 2, CellType.FLOOR)
                .cell(2, 2, CellType.WELL)
                .loopholePair(new Position(3, 2), new Position(5, 5));
        return builder.build();
    }

    @Test
    void hudProjectorAndEventLogTrackAllDomainEvents() {
        Maze maze = sampleMaze();
        HudProjector hud = new HudProjector(maze, "EASY");
        GameEventLog log = new GameEventLog();

        // Initial state: exit is directly East (90 degrees) of entrance (1,1) -> (6,1)
        assertEquals(3, hud.lives());
        assertEquals(new Position(1, 1), hud.heroPosition());
        assertEquals(0, hud.turnNumber());
        assertEquals(0, hud.gemsCollected());
        assertEquals("EASY", hud.levelId());
        assertEquals(90.0, hud.compassBearingDegrees(), 0.01);

        // Simulate every event type
        hud.onEvent(new HeroMoved(new Position(1, 1), new Position(2, 1)));
        log.onEvent(new HeroMoved(new Position(1, 1), new Position(2, 1)));
        assertEquals(new Position(2, 1), hud.heroPosition());
        assertEquals(1, hud.turnNumber());

        hud.onEvent(new GemCollected(new Position(2, 1), 4));
        log.onEvent(new GemCollected(new Position(2, 1), 4));
        assertEquals(4, hud.lives());
        assertEquals(1, hud.gemsCollected());

        hud.onEvent(new TeleportedThroughLoophole(new Position(4, 1), new Position(5, 5)));
        log.onEvent(new TeleportedThroughLoophole(new Position(4, 1), new Position(5, 5)));
        assertEquals(new Position(5, 5), hud.heroPosition());

        hud.onEvent(new LifeLost(3));
        log.onEvent(new LifeLost(3));
        assertEquals(3, hud.lives());
        assertEquals(new Position(1, 1), hud.heroPosition());

        hud.onEvent(new GameEnded(GameStatus.WON));
        log.onEvent(new GameEnded(GameStatus.WON));

        assertEquals(5, log.history().size());
        List<GameEvent> drained = log.drainRecentEvents();
        assertEquals(5, drained.size());
        assertTrue(log.drainRecentEvents().isEmpty());
    }

    @Test
    void enginePublishesEventsToRegisteredObserversDuringTurn() {
        Maze maze = sampleMaze();
        GameState state = new GameState(maze, List.of());
        state.gems().add(new Position(2, 1));

        RandomSource random = new SeededRandomSource(42L);
        GemSpawner spawner = new GemSpawner(0.0, 3, random);
        GameEngine engine = new GameEngine(state, (enemy, m, hero, r) -> enemy.position(), spawner, random);

        HudProjector hud = new HudProjector(maze, "EASY");
        GameEventLog log = new GameEventLog();
        engine.addListener(hud);
        engine.addListener(log);

        engine.move(Direction.RIGHT);

        assertEquals(1, hud.turnNumber());
        assertEquals(1, hud.gemsCollected());
        assertEquals(4, hud.lives());
        assertEquals(2, log.history().size());
        assertInstanceOf(HeroMoved.class, log.history().get(0));
        assertInstanceOf(GemCollected.class, log.history().get(1));
    }
}