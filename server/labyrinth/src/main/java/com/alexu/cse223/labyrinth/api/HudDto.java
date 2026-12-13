package com.alexu.cse223.labyrinth.api;

/**
 * JSON representation of the HUD projected from domain events.
 *
 * @param lives                 hero's remaining lives (0..5)
 * @param heroPosition          hero's current grid coordinate
 * @param turnNumber            number of completed turns
 * @param gemsCollected         total gems collected so far
 * @param levelName             difficulty level name, for example "EASY"
 * @param compassBearingDegrees bearing in degrees towards the nearest exit (0 = N, 90 = E)
 */
public record HudDto(
        int lives,
        PositionDto heroPosition,
        int turnNumber,
        int gemsCollected,
        String levelName,
        double compassBearingDegrees
) {
}