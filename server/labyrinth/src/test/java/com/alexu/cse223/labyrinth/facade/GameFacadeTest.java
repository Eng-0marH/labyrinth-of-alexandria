package com.alexu.cse223.labyrinth.facade;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.domain.engine.IllegalMoveException;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.repository.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameFacadeTest {

    private GameFacade facade;

    @BeforeEach
    void setUp() {
        GameRegistry.getInstance().clear();
        facade = new GameFacade();
    }

    @Test
    void startsMovesChecksHudAndRestartsDeterministically() {
        assertFalse(facade.listMazes().isEmpty());

        GameSession started = facade.startGame("  ", "catacombs", "EASY", 99L);
        assertEquals("Explorer", started.playerName());
        Position startPos = started.state().hero().position();

        // Try each direction until we find one open floor neighbor
        Direction openDir = null;
        for (Direction dir : Direction.values()) {
            try {
                facade.move(started.id(), dir);
                openDir = dir;
                break;
            } catch (IllegalMoveException ignored) {
                // Wall in this direction; try next
            }
        }
        assertNotNull(openDir, "Entrance must have at least one open neighbor");
        assertEquals(1, facade.getHud(started.id()).turnNumber());

        // Restart brings hero back to start with turn 0 and same seed
        GameSession restarted = facade.restart(started.id());
        assertEquals(started.id(), restarted.id());
        assertEquals(startPos, restarted.state().hero().position());
        assertEquals(0, restarted.hudProjector().turnNumber());

        facade.deleteGame(started.id());
        assertThrows(GameNotFoundException.class, () -> facade.getGame(started.id()));
    }

    @Test
    void rejectsMissingArgumentsAndUnknownIds() {
        assertThrows(IllegalArgumentException.class, () -> facade.startGame("Bilal", "", "EASY", 1L));
        assertThrows(GameNotFoundException.class, () -> facade.getGame("missing-id"));
        assertThrows(GameNotFoundException.class, () -> facade.deleteGame("missing-id"));

        GameSession session = facade.startGame("Bilal", "catacombs", "EASY", 1L);
        assertThrows(IllegalArgumentException.class, () -> facade.move(session.id(), null));
    }
}