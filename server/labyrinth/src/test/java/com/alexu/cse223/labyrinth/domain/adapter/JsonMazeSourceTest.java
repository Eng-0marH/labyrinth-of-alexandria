package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.creation.InvalidMazeException;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class JsonMazeSourceTest {

    private static final String ROWS = """
            "rows": [
              "########",
              "#E..#L.#",
              "#...#.X#",
              "#...#..#",
              "#......#",
              "#.L....#",
              "#......#",
              "########"
            ]""";

    private static final String PAIR = """
            "loopholes": [ { "a": {"x": 5, "y": 1}, "b": {"x": 2, "y": 5} } ]""";

    private static String json(String... parts) {
        return "{" + String.join(",", parts) + "}";
    }

    private static InvalidMazeException reject(String json) {
        return assertThrows(InvalidMazeException.class, () -> new JsonMazeSource(json).load());
    }

    @Test
    void loadsAMazeWithALoopholePair() {
        Maze maze = new JsonMazeSource(json(ROWS, PAIR)).load();
        assertEquals(8, maze.width());
        assertEquals(new Position(1, 1), maze.entrance());
        assertEquals(List.of(new Position(6, 2)), maze.exits());
        assertEquals(CellType.LOOPHOLE, maze.typeAt(new Position(5, 1)));
        assertEquals(new Position(2, 5), maze.partnerOf(new Position(5, 1)));
        assertEquals(new Position(5, 1), maze.partnerOf(new Position(2, 5)));
    }

    @Test
    void theLoopholesKeyMayBeLeftOutWhenThereAreNone() {
        String rows = ROWS.replace('L', '.');
        assertEquals(8, new JsonMazeSource(json(rows)).load().height());
        assertEquals(8, new JsonMazeSource(json(rows, "\"loopholes\": []")).load().height());
    }

    @Test
    void rejectsMalformedJson() {
        assertTrue(reject("{ not json").getMessage().contains("Invalid JSON"));
    }

    @Test
    void rejectsMissingOrWronglyTypedFields() {
        assertTrue(reject("{}").getMessage().contains("\"rows\" must be a JSON array"));
        assertTrue(reject("[]").getMessage().contains("must be a JSON object"));
        assertTrue(reject("{\"rows\": [1, 2]}").getMessage().contains("must be a string"));
        assertTrue(reject("{\"rows\": []}").getMessage().contains("empty"));
        assertTrue(reject(json(ROWS, "\"loopholes\": 3")).getMessage().contains("\"loopholes\" must be a JSON array"));
        assertTrue(reject(json(ROWS, "\"loopholes\": [5]")).getMessage().contains("must be a JSON object"));
    }

    @Test
    void rejectsRowsOfDifferentLength() {
        InvalidMazeException e = reject(json(ROWS.replace("\"#E..#L.#\"", "\"#E..#L.\""), PAIR));
        assertTrue(e.getMessage().contains("row 1 has 7 cells"));
    }

    @Test
    void rejectsUnknownCharacters() {
        InvalidMazeException e = reject(json(ROWS.replace("#E..#L.#", "#E..#L?#"), PAIR));
        assertTrue(e.getMessage().contains("unknown character '?' at (6, 1)"));
    }

    @Test
    void rejectsAPairThatDoesNotPointAtLoopholeCells() {
        String bad = "\"loopholes\": [ { \"a\": {\"x\": 5, \"y\": 1}, \"b\": {\"x\": 3, \"y\": 3} } ]";
        assertTrue(reject(json(ROWS, bad)).getMessage().contains("is not an 'L' cell"));

        String outside = "\"loopholes\": [ { \"a\": {\"x\": 5, \"y\": 1}, \"b\": {\"x\": 99, \"y\": 3} } ]";
        assertTrue(reject(json(ROWS, outside)).getMessage().contains("is not an 'L' cell"));
    }

    @Test
    void rejectsCoordinatesThatAreNotWholeNumbers() {
        String fractional = "\"loopholes\": [ { \"a\": {\"x\": 5.5, \"y\": 1}, \"b\": {\"x\": 2, \"y\": 5} } ]";
        assertTrue(reject(json(ROWS, fractional)).getMessage().contains("must be a whole number"));
        String missing = "\"loopholes\": [ { \"a\": {\"y\": 1}, \"b\": {\"x\": 2, \"y\": 5} } ]";
        assertTrue(reject(json(ROWS, missing)).getMessage().contains("must be a whole number"));
    }

    @Test
    void rejectsALoopholeCellThatIsNotInAnyPair() {
        InvalidMazeException e = reject(json(ROWS, "\"loopholes\": []"));
        assertTrue(e.getMessage().contains("has no partner"));
    }

    @Test
    void rejectsAPairListedTwice() {
        String twice = "\"loopholes\": [ { \"a\": {\"x\": 5, \"y\": 1}, \"b\": {\"x\": 2, \"y\": 5} },"
                + " { \"a\": {\"x\": 5, \"y\": 1}, \"b\": {\"x\": 2, \"y\": 5} } ]";
        assertThrows(InvalidMazeException.class, () -> new JsonMazeSource(json(ROWS, twice)).load());
    }

    @Test
    void stillAppliesTheMazeRules() {
        InvalidMazeException e = reject(json(ROWS.replace('X', '.'), PAIR));
        assertTrue(e.getMessage().contains("EXIT"));
    }

    @Test
    void loadsTheShippedJsonMazes() {
        assertEquals(15, JsonMazeSource.fromResource("mazes/catacombs.json").load().width());
        assertEquals(10, JsonMazeSource.fromResource("mazes/pharos.json").load().height());
    }

    @Test
    void missingResourceIsReported() {
        assertThrows(IllegalArgumentException.class, () -> JsonMazeSource.fromResource("mazes/nope.json"));
    }
}
