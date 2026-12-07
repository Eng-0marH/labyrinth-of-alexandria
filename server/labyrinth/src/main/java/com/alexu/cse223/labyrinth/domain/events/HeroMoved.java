package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * The hero walked from one cell to another.
 *
 * @param from the cell the hero left
 * @param to   the cell the hero stepped onto
 */
public record HeroMoved(Position from, Position to) implements GameEvent {
}
