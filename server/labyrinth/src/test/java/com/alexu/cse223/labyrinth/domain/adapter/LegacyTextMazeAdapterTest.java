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

class LegacyTextMazeAdapterTest {

    /** The sample maze from the design notes. */
    private static final String SAMPLE = String.join("\n",
            "########",
            "#E..#.X#",
            "#.#.#..#",
            "#.#1#.##",
            "#.#...W#",
            "#.####.#",
            "#1.....#",
            "########");

    private static InvalidMazeException reject(String text) {
        return assertThrows(InvalidMazeException.class, () -> new LegacyTextMazeAdapter(text).load());
    }

    @Test
    void loadsTheSampleMaze() {
        Maze maze = new LegacyTextMazeAdapter(SAMPLE).load();
        assertEquals(8, maze.width());
        assertEquals(8, maze.height());
        assertEquals(new Position(1, 1), maze.entrance());
        assertEquals(List.of(new Position(6, 1)), maze.exits());
        assertEquals(CellType.WELL, maze.typeAt(new Position(6, 4)));
        assertEquals(CellType.WALL, maze.typeAt(new Position(0, 0)));
        assertEquals(CellType.FLOOR, maze.typeAt(new Position(2, 1)));
        assertEquals(new Position(1, 6), maze.partnerOf(new Position(3, 3)));
        assertEquals(new Position(3, 3), maze.partnerOf(new Position(1, 6)));
    }

    @Test
    void toleratesBlankLinesCarriageReturnsAndTrailingSpaces() {
        String messy = "\n" + SAMPLE.replace("\n", "  \r\n") + "\r\n\r\n";
        assertEquals(8, new LegacyTextMazeAdapter(messy).load().height());
    }

    @Test
    void supportsSeveralLoopholePairs() {
        String text = String.join("\n",
                "########",
                "#E.1.2.#",
                "#......#",
                "#.1...2#",
                "#.....X#",
                "#......#",
                "#......#",
                "########");
        Maze maze = new LegacyTextMazeAdapter(text).load();
        assertEquals(new Position(2, 3), maze.partnerOf(new Position(3, 1)));
        assertEquals(new Position(6, 3), maze.partnerOf(new Position(5, 1)));
    }

    @Test
    void rejectsEmptyText() {
        assertTrue(reject("").getMessage().contains("empty"));
        assertTrue(reject("\n  \n").getMessage().contains("empty"));
    }

    @Test
    void rejectsRowsOfDifferentLength() {
        InvalidMazeException e = reject(SAMPLE.replace("#E..#.X#", "#E..#.X"));
        assertTrue(e.getMessage().contains("row 1 has 7 cells but row 0 has 8"));
    }

    @Test
    void rejectsUnknownCharacters() {
        InvalidMazeException e = reject(SAMPLE.replace("#E..#.X#", "#E..#?X#"));
        assertTrue(e.getMessage().contains("unknown character '?' at (5, 1)"));
    }

    @Test
    void rejectsALoopholeDigitThatDoesNotAppearExactlyTwice() {
        InvalidMazeException once = reject(SAMPLE.replace("#1.....#", "#......#"));
        assertTrue(once.getMessage().contains("loophole '1' appears 1 times"));

        InvalidMazeException thrice = reject(SAMPLE.replace("#1.....#", "#1....1#"));
        assertTrue(thrice.getMessage().contains("loophole '1' appears 3 times"));
    }

    @Test
    void reportsEveryTextProblemAtOnce() {
        InvalidMazeException e = reject(SAMPLE.replace("#E..#.X#", "#E..#?X#").replace("#1.....#", "#......#"));
        assertEquals(2, e.problems().size());
    }

    @Test
    void stillAppliesTheMazeRules() {
        InvalidMazeException e = reject(SAMPLE.replace("E", "."));
        assertTrue(e.getMessage().contains("ENTRANCE"));
    }

    @Test
    void loadsTheShippedSerapeum() {
        Maze maze = LegacyTextMazeAdapter.fromResource("mazes/serapeum.txt").load();
        assertEquals(33, maze.width());
        assertEquals(15, maze.height());
    }

    @Test
    void missingResourceIsReported() {
        assertThrows(IllegalArgumentException.class, () -> LegacyTextMazeAdapter.fromResource("mazes/nope.txt"));
    }
}
