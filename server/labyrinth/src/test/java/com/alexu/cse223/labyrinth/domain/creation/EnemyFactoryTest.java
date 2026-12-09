package com.alexu.cse223.labyrinth.domain.creation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.TestMazes;
import com.alexu.cse223.labyrinth.domain.adapter.MazeCatalog;
import com.alexu.cse223.labyrinth.domain.model.CellType;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class EnemyFactoryTest {

    private final EnemyFactory factory = new GuardianEnemyFactory();
    private final Maze catacombs = MazeCatalog.shipped().load("catacombs");

    private static List<Position> positions(List<Enemy> enemies) {
        List<Position> result = new ArrayList<>();
        for (Enemy enemy : enemies) {
            result.add(enemy.position());
        }
        return result;
    }

    @Test
    void createsTheRequestedNumberOfEnemiesOnDistinctFloorCells() {
        List<Enemy> enemies = factory.createEnemies(catacombs, 3, new SeededRandomSource(1));
        assertEquals(3, enemies.size());
        assertEquals(3, new HashSet<>(positions(enemies)).size());
        for (Enemy enemy : enemies) {
            assertEquals(CellType.FLOOR, catacombs.typeAt(enemy.position()));
        }
    }

    @Test
    void startsEnemiesFarFromTheEntranceWhenThereIsRoom() {
        Position entrance = catacombs.entrance();
        for (long seed = 0; seed < 20; seed++) {
            for (Enemy enemy : factory.createEnemies(catacombs, 4, new SeededRandomSource(seed))) {
                assertTrue(enemy.position().manhattanDistance(entrance) >= EnemyFactory.MIN_SPAWN_DISTANCE);
            }
        }
    }

    @Test
    void sameSeedGivesTheSamePlacementAndDifferentSeedsDiffer() {
        List<Position> a = positions(factory.createEnemies(catacombs, 3, new SeededRandomSource(5)));
        List<Position> b = positions(factory.createEnemies(catacombs, 3, new SeededRandomSource(5)));
        List<Position> c = positions(factory.createEnemies(catacombs, 3, new SeededRandomSource(6)));
        assertEquals(a, b);
        assertNotEquals(a, c);
    }

    @Test
    void fallsBackToTheFarthestCellsInASmallMaze() {
        Maze corridor = TestMazes.parse(
                "#####",
                "#E..#",
                "#.#.#",
                "#####");
        // every floor cell is within 5 of the entrance, so the two farthest are used: (3,2) and (3,1)
        List<Position> placed = positions(factory.createEnemies(corridor, 2, new SeededRandomSource(1)));
        assertEquals(List.of(new Position(3, 2), new Position(3, 1)), placed);
    }

    @Test
    void neverUsesFloorThatEnemiesCannotWalkTo() {
        Maze maze = TestMazes.parse(
                "#######",
                "#E..#.#",
                "#...#.#",
                "#######");
        // 5 floor cells on the left reachable, 2 sealed off on the right
        assertEquals(5, factory.createEnemies(maze, 5, new SeededRandomSource(1)).size());
        assertThrows(IllegalArgumentException.class, () -> factory.createEnemies(maze, 6, new SeededRandomSource(1)));
    }

    @Test
    void doesNotPlaceEnemiesAcrossAWell() {
        Maze maze = TestMazes.parse(
                "#######",
                "#E.W..#",
                "#######");
        // (4,1),(5,1) are behind a well: unreachable on foot, so only (2,1) is usable
        assertEquals(List.of(new Position(2, 1)), positions(factory.createEnemies(maze, 1, new SeededRandomSource(1))));
        assertThrows(IllegalArgumentException.class, () -> factory.createEnemies(maze, 2, new SeededRandomSource(1)));
    }

    @Test
    void rejectsNonPositiveCounts() {
        assertThrows(IllegalArgumentException.class, () -> factory.createEnemies(catacombs, 0, new SeededRandomSource(1)));
        assertThrows(IllegalArgumentException.class, () -> factory.createEnemies(catacombs, -1, new SeededRandomSource(1)));
    }

    @Test
    void subclassesDecideWhatIsCreated() {
        Set<Position> asked = new HashSet<>();
        EnemyFactory recording = new EnemyFactory() {
            @Override
            protected Enemy createEnemy(Position start) {
                asked.add(start);
                return new Enemy(start);
            }
        };
        List<Enemy> enemies = recording.createEnemies(catacombs, 3, new SeededRandomSource(2));
        assertEquals(3, asked.size());
        assertEquals(asked, new HashSet<>(positions(enemies)));
    }
}
