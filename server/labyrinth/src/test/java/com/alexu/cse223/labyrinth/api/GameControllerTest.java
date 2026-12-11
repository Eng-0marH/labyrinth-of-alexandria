package com.alexu.cse223.labyrinth.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameSession;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class GameControllerTest {

    private MockMvc mockMvc;
    private GameFacade facade;

    @BeforeEach
    void setUp() {
        GameRegistry.getInstance().clear();
        facade = new GameFacade();
        GameController controller = new GameController(facade, new GameDtoMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listsMazesAndRunsFullGameLifecycleOverHttp() throws Exception {
        mockMvc.perform(get("/api/mazes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("catacombs"));

        mockMvc.perform(get("/api/levels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("EASY"))
                .andExpect(jsonPath("$[2]").value("HARD"));

        // Start a game the way the Angular client does: maze name + level name.
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "playerName": "Bilal",
                                  "mazeName": "catacombs",
                                  "level": "EASY"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.hud.lives").value(3))
                .andExpect(jsonPath("$.hud.levelName").value("EASY"));

        // Create a deterministic session directly via facade to test moves, hud, restart, delete
        GameSession session = facade.startGame("Bilal", "catacombs", "MEDIUM", 77L);
        String id = session.id();

        mockMvc.perform(get("/api/games/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameId").value(id));

        mockMvc.perform(get("/api/games/{id}/hud", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.levelName").value("MEDIUM"));

        // Find a valid direction from entrance and perform POST /moves
        Direction validDir = findValidDirection(session);
        mockMvc.perform(post("/api/games/{id}/moves", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"" + validDir.name() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hud.turnNumber").value(1));

        mockMvc.perform(post("/api/games/{id}/restart", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hud.turnNumber").value(0));

        mockMvc.perform(delete("/api/games/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void returnsProperHttpErrorStatusesForBadRequestsNotFoundAndConflict() throws Exception {
        // 404 Not Found: unknown game id
        mockMvc.perform(get("/api/games/unknown-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // 404 Not Found: unknown maze id
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"Bilal\",\"mazeId\":\"nonexistent\",\"level\":\"EASY\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        // 400 Bad Request: unknown level
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"playerName\":\"Bilal\",\"mazeId\":\"catacombs\",\"level\":\"IMPOSSIBLE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // 400 Bad Request: illegal move into wall
        GameSession session = facade.startGame("Bilal", "catacombs", "EASY", 10L);
        Direction wallDir = findWallDirection(session);
        mockMvc.perform(post("/api/games/{id}/moves", session.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"" + wallDir.name() + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // 409 Conflict: move after game is already over
        session.state().setStatus(GameStatus.WON);
        Direction validDir = findValidDirection(session);
        mockMvc.perform(post("/api/games/{id}/moves", session.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"direction\":\"" + validDir.name() + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private Direction findValidDirection(GameSession session) {
        Maze maze = session.state().maze();
        Position hero = session.state().hero().position();
        for (Direction d : Direction.values()) {
            if (maze.typeAt(d.move(hero)) != CellType.WALL) {
                return d;
            }
        }
        throw new IllegalStateException("No valid move from " + hero);
    }

    private Direction findWallDirection(GameSession session) {
        Maze maze = session.state().maze();
        Position hero = session.state().hero().position();
        for (Direction d : Direction.values()) {
            if (maze.typeAt(d.move(hero)) == CellType.WALL) {
                return d;
            }
        }
        throw new IllegalStateException("No wall around " + hero);
    }
}