package com.alexu.cse223.labyrinth.domain.events;

/**
 * The hero lost a life (enemy contact or a well) and went back to the entrance.
 *
 * @param livesLeft the lives remaining after the loss
 */
public record LifeLost(int livesLeft) implements GameEvent {
}
