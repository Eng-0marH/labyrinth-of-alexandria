package com.alexu.cse223.labyrinth.api;

/**
 * Serializable summary of a single domain event emitted during a turn.
 *
 * @param type    simple event name (e.g. "HeroMoved", "LifeLost", "GemCollected")
 * @param details human-readable description of the event
 */
public record GameEventDto(String type, String details) {
}