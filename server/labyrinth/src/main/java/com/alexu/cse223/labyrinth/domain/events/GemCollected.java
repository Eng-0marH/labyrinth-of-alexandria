package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * The hero picked up a gem.
 *
 * @param position the cell the gem was on
 * @param livesNow the hero's lives after the pick-up (never above 5)
 */
public record GemCollected(Position position, int livesNow) implements GameEvent {
}
