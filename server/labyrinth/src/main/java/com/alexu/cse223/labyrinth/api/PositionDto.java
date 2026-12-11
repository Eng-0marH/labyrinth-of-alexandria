package com.alexu.cse223.labyrinth.api;

import com.alexu.cse223.labyrinth.domain.model.Position;

/**
 * Grid coordinate formatted for the Angular client ({@code row} = y, {@code column} = x).
 *
 * @param row    zero-based row index (top to bottom)
 * @param column zero-based column index (left to right)
 */
public record PositionDto(int row, int column) {

    /**
     * Converts a domain {@link Position} into a {@code PositionDto}.
     *
     * @param position domain position where {@code x} is column and {@code y} is row
     * @return corresponding DTO
     */
    public static PositionDto from(Position position) {
        return new PositionDto(position.y(), position.x());
    }
}