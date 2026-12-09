package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter that lets the old plain-text maze format be used as a {@link MazeSource}.
 *
 * <p>One character per cell, one line per row: {@code #} wall, {@code .} floor, {@code E}
 * entrance, {@code X} exit, {@code W} well, and the digits {@code 1}-{@code 9} for loopholes,
 * where each digit must appear exactly twice (the two ends of one pair). Blank lines are ignored.
 * <pre>
 * ########
 * #E..#.X#
 * #.#1#..#
 * </pre>
 */
public class LegacyTextMazeAdapter implements MazeSource {

    private final String text;

    /**
     * Wraps maze text.
     *
     * @param text the maze in the legacy format
     */
    public LegacyTextMazeAdapter(String text) {
        this.text = text;
    }

    /**
     * Wraps a legacy maze file stored on the classpath.
     *
     * @param path the resource path without a leading slash, for example "mazes/serapeum.txt"
     * @return an adapter for that file
     * @throws IllegalArgumentException if the resource does not exist
     */
    public static LegacyTextMazeAdapter fromResource(String path) {
        return new LegacyTextMazeAdapter(ClasspathText.read(path));
    }

    /**
     * Parses the text into a validated maze.
     *
     * @return the maze
     * @throws InvalidMazeException if the rows differ in length, a character is unknown, a loophole
     *                              digit does not appear exactly twice, or the maze breaks a rule
     */
    @Override
    public Maze load() {
        List<String> rows = new ArrayList<>();
        for (String line : text.split("\\R")) {
            String row = line.stripTrailing();
            if (!row.isEmpty()) {
                rows.add(row);
            }
        }
        if (rows.isEmpty()) {
            throw new InvalidMazeException("the maze text is empty");
        }

        int width = rows.get(0).length();
        List<String> problems = new ArrayList<>();
        for (int y = 0; y < rows.size(); y++) {
            if (rows.get(y).length() != width) {
                problems.add("row " + y + " has " + rows.get(y).length() + " cells but row 0 has " + width);
            }
        }
        if (!problems.isEmpty()) {
            throw new InvalidMazeException(problems);
        }

        MazeBuilder builder = new MazeBuilder(width, rows.size());
        Map<Character, List<Position>> loopholes = new LinkedHashMap<>();
        for (int y = 0; y < rows.size(); y++) {
            for (int x = 0; x < width; x++) {
                char glyph = rows.get(y).charAt(x);
                CellType type = MazeGlyphs.cellFor(glyph);
                if (type != null) {
                    builder.cell(x, y, type);
                } else if (glyph >= '1' && glyph <= '9') {
                    loopholes.computeIfAbsent(glyph, g -> new ArrayList<>()).add(new Position(x, y));
                } else {
                    problems.add("unknown character '" + glyph + "' at (" + x + ", " + y + ")");
                }
            }
        }
        for (Map.Entry<Character, List<Position>> pair : loopholes.entrySet()) {
            if (pair.getValue().size() != 2) {
                problems.add("loophole '" + pair.getKey() + "' appears " + pair.getValue().size()
                        + " times but must appear exactly twice");
            } else {
                builder.loopholePair(pair.getValue().get(0), pair.getValue().get(1));
            }
        }
        if (!problems.isEmpty()) {
            throw new InvalidMazeException(problems);
        }
        return builder.build();
    }
}
