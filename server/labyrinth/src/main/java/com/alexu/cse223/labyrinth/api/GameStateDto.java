package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.model.CellType;
import java.util.List;

/**
 * Full game snapshot returned to the client after starting, moving, querying, or restarting.
 *
 * @param gameId         unique session identifier
 * @param status         game status ("IN_PROGRESS", "WON", or "LOST")
 * @param score          computed score based on gems collected and win bonus
 * @param elapsedSeconds seconds elapsed since the session started
 * @param mazeCells      2D grid indexed as {@code mazeCells[row][column]}
 * @param heroPosition   hero's current position
 * @param enemyPositions current positions of all enemies
 * @param gemPositions   current positions of all uncollected gems
 * @param hud            event-projected HUD snapshot
 * @param events         domain events emitted during the latest turn
 */
public record GameStateDto(
        String gameId,
        String status,
        int score,
        long elapsedSeconds,
        CellType[][] mazeCells,
        PositionDto heroPosition,
        List<PositionDto> enemyPositions,
        List<PositionDto> gemPositions,
        HudDto hud,
        List<GameEventDto> events
) {
}