package com.alexu.cse223.labyrinth.domain.repository;

import static org.junit.jupiter.api.Assertions.*;

import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameRegistryTest {

    @BeforeEach
    void cleanRegistry() {
        GameRegistry.getInstance().clear();
    }

    @Test
    void returnsSameSingletonInstance() {
        GameRegistry first = GameRegistry.getInstance();
        GameRegistry second = GameRegistry.getInstance();
        assertSame(first, second);
        assertNotNull(first.mazeCatalog());
    }

    @Test
    void savesFindsAndDeletesSessionsById() {
        GameRegistry registry = GameRegistry.getInstance();
        GameFacade facade = new GameFacade();

        GameSession session = facade.startGame("Bilal", "catacombs", "EASY", 123L);
        assertTrue(registry.findById(session.id()).isPresent());
        assertTrue(registry.findById(null).isEmpty());
        assertTrue(registry.findById("non-existent").isEmpty());

        assertTrue(registry.deleteById(session.id()));
        assertFalse(registry.deleteById(session.id()));
        assertFalse(registry.deleteById(null));
        assertTrue(registry.findById(session.id()).isEmpty());
    }
}