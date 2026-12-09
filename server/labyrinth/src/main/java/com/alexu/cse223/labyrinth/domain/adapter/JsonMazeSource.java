package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.creation.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.creation.MazeBuilder;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Reads a maze from the JSON a level editor produces:
 * <pre>
 * {
 *   "rows": ["########", "#E....X#", "#.L..L.#", ...],
 *   "loopholes": [ { "a": {"x": 2, "y": 2}, "b": {"x": 5, "y": 2} } ]
 * }
 * </pre>
 * Each string in {@code rows} is one row: {@code #} wall, {@code .} floor, {@code E} entrance,
 * {@code X} exit, {@code W} well, {@code L} loophole. Every {@code L} must be named as an end of
 * exactly one pair in {@code loopholes} (the key may be left out when there are no loopholes).
 */
public class JsonMazeSource implements MazeSource {

    private final String json;

    /**
     * Wraps maze JSON.
     *
     * @param json the maze in the level editor's format
     */
    public JsonMazeSource(String json) {
        this.json = json;
    }

    /**
     * Wraps a maze JSON file stored on the classpath.
     *
     * @param path the resource path without a leading slash, for example "mazes/pharos.json"
     * @return a source for that file
     * @throws IllegalArgumentException if the resource does not exist
     */
    public static JsonMazeSource fromResource(String path) {
        return new JsonMazeSource(ClasspathText.read(path));
    }

    /**
     * Parses the JSON into a validated maze.
     *
     * @return the maze
     * @throws InvalidMazeException if the JSON is malformed, a required field is missing or has
     *                              the wrong type, a character is unknown, a loophole pair points
     *                              at a cell that is not an {@code L}, or the maze breaks a rule
     */
    @Override
    public Maze load() {
        try {
            return parse();
        } catch (IllegalArgumentException e) {
            throw new InvalidMazeException(e.getMessage());
        }
    }

    private Maze parse() {
        Map<String, Object> root = asObject(MiniJson.parse(json), "the maze");
        List<String> rows = new ArrayList<>();
        for (Object row : asList(root.get("rows"), "\"rows\"")) {
            if (!(row instanceof String text)) {
                throw new IllegalArgumentException("every entry of \"rows\" must be a string");
            }
            rows.add(text);
        }
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("\"rows\" is empty");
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
        for (int y = 0; y < rows.size(); y++) {
            for (int x = 0; x < width; x++) {
                char glyph = rows.get(y).charAt(x);
                CellType type = glyph == 'L' ? CellType.LOOPHOLE : MazeGlyphs.cellFor(glyph);
                if (type == null) {
                    problems.add("unknown character '" + glyph + "' at (" + x + ", " + y + ")");
                } else {
                    builder.cell(x, y, type);
                }
            }
        }
        if (!problems.isEmpty()) {
            throw new InvalidMazeException(problems);
        }

        Object pairs = root.get("loopholes");
        if (pairs != null) {
            for (Object pair : asList(pairs, "\"loopholes\"")) {
                Map<String, Object> entry = asObject(pair, "a loophole pair");
                Position a = position(entry.get("a"), rows, "\"a\"");
                Position b = position(entry.get("b"), rows, "\"b\"");
                builder.loopholePair(a, b);
            }
        }
        return builder.build();
    }

    private Position position(Object value, List<String> rows, String what) {
        Map<String, Object> point = asObject(value, what);
        int x = asInt(point.get("x"), what + ".x");
        int y = asInt(point.get("y"), what + ".y");
        boolean inside = y >= 0 && y < rows.size() && x >= 0 && x < rows.get(y).length();
        if (!inside || rows.get(y).charAt(x) != 'L') {
            throw new IllegalArgumentException("loophole end " + what + " at (" + x + ", " + y
                    + ") is not an 'L' cell");
        }
        return new Position(x, y);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asObject(Object value, String what) {
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException(what + " must be a JSON object");
        }
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Object> asList(Object value, String what) {
        if (!(value instanceof List)) {
            throw new IllegalArgumentException(what + " must be a JSON array");
        }
        return (List<Object>) value;
    }

    private int asInt(Object value, String what) {
        if (!(value instanceof Double number) || number != Math.rint(number)) {
            throw new IllegalArgumentException(what + " must be a whole number");
        }
        return (int) Math.rint(number);
    }
}
