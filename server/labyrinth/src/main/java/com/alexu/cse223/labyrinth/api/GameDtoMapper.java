package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.events.GameEvent;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.GameStatus;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.repository.GameSession;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Translates internal domain objects into the API DTOs expected by the Angular front end.
 *
 * <p>Acts as a boundary adapter between domain conventions ({@code (x, y)}, {@code PLAYING},
 * named levels) and client conventions ({@code {row, column}}, {@code IN_PROGRESS}, numeric levels).
 */
public class GameDtoMapper {

    /**
     * Maps a {@link GameSession} and the events from the latest turn into a {@link GameStateDto}.
     *
     * @param session    the live game session
     * @param turnEvents events emitted during the turn (may be empty)
     * @return API response DTO
     */
    public GameStateDto toGameStateDto(GameSession session, List<GameEvent> turnEvents) {
        GameState state = session.state();
        Maze maze = state.maze();

        CellType[][] cells = new CellType[maze.height()][maze.width()];
        for (int row = 0; row < maze.height(); row++) {
            for (int col = 0; col < maze.width(); col++) {
                cells[row][col] = maze.typeAt(new Position(col, row));
            }
        }

        List<PositionDto> enemies = state.enemies().stream()
                .map(enemy -> PositionDto.from(enemy.position()))
                .toList();

        List<PositionDto> gems = state.gems().stream()
                .map(PositionDto::from)
                .toList();

        List<GameEventDto> eventDtos = turnEvents.stream()
                .map(event -> new GameEventDto(event.getClass().getSimpleName(), event.toString()))
                .toList();

        int score = state.hero().gemsCollected() * 10
                + (state.status() == GameStatus.WON ? 100 : 0);

        long elapsedSeconds = Duration.between(session.startedAt(), Instant.now()).getSeconds();

        return new GameStateDto(
                session.id(),
                mapStatus(state.status()),
                score,
                elapsedSeconds,
                cells,
                PositionDto.from(state.hero().position()),
                enemies,
                gems,
                toHudDto(session.hudProjector()),
                eventDtos
        );
    }

    /**
     * Maps a {@link HudProjector} observer into a {@link HudDto}.
     *
     * @param hud the event-driven HUD projector
     * @return API HUD DTO
     */
    public HudDto toHudDto(HudProjector hud) {
        return new HudDto(
                hud.lives(),
                PositionDto.from(hud.heroPosition()),
                hud.turnNumber(),
                hud.gemsCollected(),
                levelIdToNumber(hud.levelId()),
                hud.levelId(),
                hud.compassBearingDegrees()
        );
    }

    private String mapStatus(GameStatus status) {
        return switch (status) {
            case PLAYING -> "IN_PROGRESS";
            case WON -> "WON";
            case LOST -> "LOST";
        };
    }

    private int levelIdToNumber(String levelId) {
        if (levelId == null) {
            return 1;
        }
        return switch (levelId.toUpperCase()) {
            case "EASY" -> 1;
            case "MEDIUM" -> 2;
            case "HARD" -> 3;
            default -> 4;
        };
    }
}