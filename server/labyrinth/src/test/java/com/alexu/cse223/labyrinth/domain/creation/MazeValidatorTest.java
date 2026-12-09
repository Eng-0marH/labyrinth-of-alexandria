package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.TestMazes;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MazeValidatorTest {

    private final MazeValidator validator = new MazeValidator();

    private static boolean mentions(List<String> problems, String text) {
        return problems.stream().anyMatch(p -> p.contains(text));
    }

    @Test
    void acceptsAValidMaze() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.....#",
                "#.####.#",
                "#.#..#.#",
                "#.#.##.#",
                "#.#...X#",
                "#......#",
                "########");
        assertEquals(List.of(), validator.problems(maze));
        validator.validate(maze); // does not throw
    }

    @Test
    void rejectsMazesThatAreTooSmallOrTooLarge() {
        Maze small = TestMazes.parse(
                "#####",
                "#E.X#",
                "#####");
        assertTrue(mentions(validator.problems(small), "size 5x3"));

        String wall = "#".repeat(41);
        String[] rows = new String[8];
        java.util.Arrays.fill(rows, wall);
        rows[1] = "#E" + ".".repeat(37) + "X#"; // 41 wide
        Maze wide = TestMazes.parse(rows);
        assertTrue(mentions(validator.problems(wide), "size 41x8"));
    }

    @Test
    void acceptsTheSizeLimitsThemselves() {
        String[] rows = new String[8];
        java.util.Arrays.fill(rows, "#".repeat(40));
        rows[1] = "#E" + ".".repeat(36) + "X#";
        assertEquals(List.of(), validator.problems(TestMazes.parse(rows)));
    }

    @Test
    void rejectsAMazeWithoutAnEntrance() {
        Maze maze = TestMazes.parse(
                "########",
                "#......#",
                "#.....X#",
                "########",
                "########",
                "########",
                "########",
                "########");
        assertTrue(mentions(validator.problems(maze), "exactly one ENTRANCE but found 0"));
    }

    @Test
    void rejectsAMazeWithTwoEntrances() {
        Maze maze = TestMazes.parse(
                "########",
                "#E....E#",
                "#.....X#",
                "########",
                "########",
                "########",
                "########",
                "########");
        assertTrue(mentions(validator.problems(maze), "exactly one ENTRANCE but found 2"));
    }

    @Test
    void rejectsAMazeWithoutAnExit() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.....#",
                "#......#",
                "########",
                "########",
                "########",
                "########",
                "########");
        assertTrue(mentions(validator.problems(maze), "at least one EXIT"));
    }

    @Test
    void rejectsAnExitThatIsWalledOff() {
        Maze maze = TestMazes.parse(
                "########",
                "#E..#.X#",
                "#...#..#",
                "########",
                "########",
                "########",
                "########",
                "########");
        List<String> problems = validator.problems(maze);
        assertTrue(mentions(problems, "EXIT at (6, 1) cannot be reached"));
    }

    @Test
    void reportsEveryUnreachableExit() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.#.X.#",
                "#..#X..#",
                "########",
                "########",
                "########",
                "########",
                "########");
        List<String> problems = validator.problems(maze);
        assertEquals(2, problems.stream().filter(p -> p.contains("cannot be reached")).count());
    }

    @Test
    void anExitBehindOnlyAWellCountsAsUnreachable() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.W.X.#",
                "#..#...#",
                "########",
                "########",
                "########",
                "########",
                "########");
        assertTrue(mentions(validator.problems(maze), "cannot be reached"));
    }

    @Test
    void aLoopholeCanConnectTwoSeparateRooms() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.1#..#",
                "#...#.X#",
                "#...#..#",
                "#..#####",
                "#.......",
                "#.......",
                "########");
        // exit room is only reachable by walking into loophole 1... but 1 has no partner here
        assertTrue(mentions(validator.problems(maze), "has no partner"));

        Maze paired = TestMazes.parse(
                "########",
                "#E.1#1.#",
                "#...#.X#",
                "#...#..#",
                "########",
                "########",
                "########",
                "########");
        assertEquals(List.of(), validator.problems(paired));
    }

    @Test
    void rejectsALoopholeWithoutAPartner() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.1..X#",
                "#......#",
                "########",
                "########",
                "########",
                "########",
                "########");
        assertTrue(mentions(validator.problems(maze), "LOOPHOLE at (3, 1) has no partner"));
    }

    @Test
    void rejectsAThreeWayLoopholeBecauseNoPairIsFormed() {
        Maze maze = TestMazes.parse(
                "########",
                "#E.1.1.#",
                "#.....X#",
                "#..1...#",
                "########",
                "########",
                "########",
                "########");
        assertEquals(3, validator.problems(maze).stream().filter(p -> p.contains("has no partner")).count());
    }

    @Test
    void rejectsAPairThatIsNotSymmetricOrPointsAtANonLoophole() {
        CellType[][] grid = new CellType[8][8];
        for (CellType[] row : grid) {
            java.util.Arrays.fill(row, CellType.WALL);
        }
        for (int x = 1; x < 7; x++) {
            grid[1][x] = CellType.FLOOR;
        }
        grid[1][1] = CellType.ENTRANCE;
        grid[1][6] = CellType.EXIT;
        grid[1][3] = CellType.LOOPHOLE;
        grid[1][4] = CellType.LOOPHOLE;
        Position a = new Position(3, 1);
        Position b = new Position(4, 1);

        Map<Position, Position> oneWay = new HashMap<>();
        oneWay.put(a, b); // b -> a is missing
        assertTrue(mentions(validator.problems(new Maze(grid, oneWay)), "has no partner"));

        Map<Position, Position> toFloor = new HashMap<>();
        toFloor.put(a, new Position(2, 1)); // a FLOOR cell
        toFloor.put(b, a);
        assertTrue(mentions(validator.problems(new Maze(grid, toFloor)), "is not a LOOPHOLE cell"));

        Map<Position, Position> self = new HashMap<>();
        self.put(a, a);
        self.put(b, b);
        assertTrue(mentions(validator.problems(new Maze(grid, self)), "its own partner"));
    }

    @Test
    void detectsAsymmetricPairBetweenThreeLoopholes() {
        CellType[][] grid = new CellType[8][8];
        for (CellType[] row : grid) {
            java.util.Arrays.fill(row, CellType.WALL);
        }
        for (int x = 1; x < 7; x++) {
            grid[1][x] = CellType.FLOOR;
        }
        grid[1][1] = CellType.ENTRANCE;
        grid[1][6] = CellType.EXIT;
        Position a = new Position(2, 1);
        Position b = new Position(3, 1);
        Position c = new Position(4, 1);
        grid[1][2] = CellType.LOOPHOLE;
        grid[1][3] = CellType.LOOPHOLE;
        grid[1][4] = CellType.LOOPHOLE;
        Map<Position, Position> pairs = new HashMap<>();
        pairs.put(a, b);
        pairs.put(b, c); // b's partner is c, but a's partner is b
        pairs.put(c, b);
        assertTrue(mentions(validator.problems(new Maze(grid, pairs)), "is not symmetric"));
    }

    @Test
    void collectsAllProblemsAndValidateThrowsThemTogether() {
        Maze maze = TestMazes.parse(
                "########",
                "#......#",
                "#......#",
                "########",
                "########",
                "########",
                "########",
                "########");
        InvalidMazeException e = assertThrows(InvalidMazeException.class, () -> validator.validate(maze));
        assertEquals(2, e.problems().size());
        assertTrue(e.getMessage().startsWith("Invalid maze: "));
        assertTrue(e.getMessage().contains("ENTRANCE"));
        assertTrue(e.getMessage().contains("EXIT"));
    }
}
