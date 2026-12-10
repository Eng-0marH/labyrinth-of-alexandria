package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.model.Direction;

/**
 * JSON request body for {@code POST /api/games/{id}/moves}.
 *
 * @param direction the direction the hero attempts to move (UP, DOWN, LEFT, RIGHT)
 */
public record MoveRequest(Direction direction) {
}