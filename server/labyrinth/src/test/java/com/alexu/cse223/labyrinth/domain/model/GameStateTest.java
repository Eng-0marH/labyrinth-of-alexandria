package com.alexu.cse223.labyrinth.domain.model;

import static com.alexu.cse223.labyrinth.domain.model.CellType.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GameStateTest {

    private final CellType[][] grid = {
            {WALL, WALL, WALL, WALL},
            {WALL, ENTRANCE, FLOOR, EXIT},
            {WALL, WALL, WALL, WALL}
    };
    private final Maze maze = new Maze(grid, Map.of());
    private final Enemy enemy = new Enemy(new Position(2, 1));
    private final GameState state = new GameState(maze, List.of(enemy));

    @Test
    void newGameStartsOnTheEntranceAndIsPlaying() {
        assertEquals(new Position(1, 1), state.hero().position());
        assertEquals(GameStatus.PLAYING, state.status());
        assertEquals(0, state.turns());
        assertTrue(state.gems().isEmpty());
        assertEquals(List.of(enemy), state.enemies());
        assertFalse(state.isOver());
    }

    @Test
    void gameIsOverWhenWonOrLost() {
        state.setStatus(GameStatus.WON);
        assertTrue(state.isOver());

        state.setStatus(GameStatus.LOST);
        assertTrue(state.isOver());
    }

    @Test
    void nextTurnCountsTurns() {
        state.nextTurn();
        state.nextTurn();

        assertEquals(2, state.turns());
    }
}
