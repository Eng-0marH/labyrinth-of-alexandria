package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.CellType;

/**
 * The characters both text-based maze formats share: {@code #} wall, {@code .} floor,
 * {@code E} entrance, {@code X} exit, {@code W} well. Loopholes are written differently by each
 * format, so they are handled by the formats themselves.
 */
final class MazeGlyphs {

    private MazeGlyphs() {
    }

    /**
     * Translates a shared character into a cell type.
     *
     * @param glyph the character from a maze file
     * @return the cell type, or null if the character is not one of the shared ones
     */
    static CellType cellFor(char glyph) {
        return switch (glyph) {
            case '#' -> CellType.WALL;
            case '.' -> CellType.FLOOR;
            case 'E' -> CellType.ENTRANCE;
            case 'X' -> CellType.EXIT;
            case 'W' -> CellType.WELL;
            default -> null;
        };
    }
}
