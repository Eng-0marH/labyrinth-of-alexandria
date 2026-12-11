package com.alexu.cse223.labyrinth.domain.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.GameEventLog;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class GameSessionTest {

    private final GameSession session = new GameSession(
            "game-1", "Bilal", "catacombs", "EASY", 42L,
            mock(GameState.class), mock(GameEngine.class),
            mock(HudProjector.class), mock(GameEventLog.class));

    @Test
    void elapsedTimeStopsAtTheFirstEndMark() {
        assertTrue(session.elapsedSeconds() >= 0); // still running: counts up to now

        Instant start = session.startedAt();
        session.markEnded(start.plusSeconds(7));
        assertEquals(7, session.elapsedSeconds());

        // A second mark must not move the end time.
        session.markEnded(start.plusSeconds(99));
        assertEquals(7, session.elapsedSeconds());
    }
}
