package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.adapter.MazeCatalog;
import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.repository.GameSession;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing the Labyrinth of Alexandria game over HTTP.
 *
 * <p>Depends only on {@link GameFacade} and {@link GameDtoMapper}; contains no game rules.
 */
@RestController
@RequestMapping("/api")
public class GameController {

    private final GameFacade facade;
    private final GameDtoMapper mapper;

    /**
     * Constructs the controller with its Spring-injected collaborators.
     *
     * @param facade single entry point into the game domain
     * @param mapper translates domain objects into JSON DTOs
     */
    public GameController(GameFacade facade, GameDtoMapper mapper) {
        this.facade = facade;
        this.mapper = mapper;
    }

    /**
     * Lists all mazes available to play.
     *
     * @return list of available mazes with their ids and display names
     */
    @GetMapping("/mazes")
    public List<MazeCatalog.MazeInfo> listMazes() {
        return facade.listMazes();
    }

    /**
     * Lists all difficulty levels available to play.
     *
     * @return the level names, for example ["EASY", "MEDIUM", "HARD"]
     */
    @GetMapping("/levels")
    public List<String> listLevels() {
        return facade.listLevels();
    }

    /**
     * Starts a new game session.
     *
     * @param request player name, maze id/name, difficulty level, and optional seed
     * @return HTTP 201 with the initial {@link GameStateDto}
     */
    @PostMapping("/games")
    public ResponseEntity<GameStateDto> startGame(@RequestBody StartGameRequest request) {
        GameSession session = facade.startGame(
                request.playerName(),
                request.resolvedMazeId(),
                request.resolvedLevel(),
                request.seed()
        );
        GameStateDto body = mapper.toGameStateDto(session, List.of());
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    /**
     * Retrieves the current state of an active or finished game.
     *
     * @param id the game session id
     * @return current {@link GameStateDto}
     */
    @GetMapping("/games/{id}")
    public GameStateDto getGame(@PathVariable String id) {
        GameSession session = facade.getGame(id);
        return mapper.toGameStateDto(session, List.of());
    }

    /**
     * Moves the hero one cell in the requested direction and executes one full turn.
     *
     * @param id      the game session id
     * @param request body containing the move direction
     * @return updated {@link GameStateDto} including the events emitted during the turn
     */
    @PostMapping("/games/{id}/moves")
    public GameStateDto move(@PathVariable String id, @RequestBody MoveRequest request) {
        GameSession session = facade.move(id, request.direction());
        List<GameEvent> turnEvents = session.eventLog().drainRecentEvents();
        return mapper.toGameStateDto(session, turnEvents);
    }

    /**
     * Returns the current event-projected HUD data for a game.
     *
     * @param id the game session id
     * @return current {@link HudDto}
     */
    @GetMapping("/games/{id}/hud")
    public HudDto getHud(@PathVariable String id) {
        return mapper.toHudDto(facade.getHud(id));
    }

    /**
     * Restarts an existing game using its original maze, level, and seed.
     *
     * @param id the game session id
     * @return freshly reset {@link GameStateDto}
     */
    @PostMapping("/games/{id}/restart")
    public GameStateDto restart(@PathVariable String id) {
        GameSession session = facade.restart(id);
        return mapper.toGameStateDto(session, List.of());
    }

    /**
     * Deletes a game session from memory.
     *
     * @param id the game session id
     * @return HTTP 204 No Content
     */
    @DeleteMapping("/games/{id}")
    public ResponseEntity<Void> deleteGame(@PathVariable String id) {
        facade.deleteGame(id);
        return ResponseEntity.noContent().build();
    }
}