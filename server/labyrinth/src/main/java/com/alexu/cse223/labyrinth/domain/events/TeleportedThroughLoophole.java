package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * The hero stepped on a loophole and was moved to its partner
 *
 * @param from the loophole the hero stepped on
 * @param to   the partner loophole the hero arrived at
 */
public record TeleportedThroughLoophole(Position from, Position to) implements GameEvent {
}
