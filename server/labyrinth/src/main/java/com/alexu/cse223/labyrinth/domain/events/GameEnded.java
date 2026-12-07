package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.GameStatus;

/**
 * The game finished.
 *
 * @param status how it ended: WON or LOST
 */
public record GameEnded(GameStatus status) implements GameEvent {
}
