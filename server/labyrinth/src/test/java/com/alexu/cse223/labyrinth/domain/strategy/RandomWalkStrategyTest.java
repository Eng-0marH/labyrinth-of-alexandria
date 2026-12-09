package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.TestMazes;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RandomWalkStrategyTest {

    private final RandomWalkStrategy strategy = new RandomWalkStrategy();
    private final Position farHero = new Position(1, 1);

    private final Maze room = TestMazes.parse(
            "#####",
            "#...#",
            "#...#",
            "#...#",
            "#####");

    @Test
    void picksTheNeighbourSelectedByTheRandomSource() {
        Enemy enemy = new Enemy(new Position(2, 2));
        // neighbours are listed UP, DOWN, LEFT, RIGHT
        assertEquals(new Position(2, 1), strategy.nextMove(enemy, room, farHero, TestMazes.fixed(0)));
        assertEquals(new Position(2, 3), strategy.nextMove(enemy, room, farHero, TestMazes.fixed(1)));
        assertEquals(new Position(1, 2), strategy.nextMove(enemy, room, farHero, TestMazes.fixed(2)));
        assertEquals(new Position(3, 2), strategy.nextMove(enemy, room, farHero, TestMazes.fixed(3)));
    }

    @Test
    void neverSteppesIntoWallWellOrLoophole() {
        Maze maze = TestMazes.parse(
                "#####",
                "#W1.#",
                "#.E.#",
                "#W#1#",
                "#####");
        Enemy enemy = new Enemy(new Position(2, 2));
        SeededRandomSource random = new SeededRandomSource(1);
        for (int i = 0; i < 200; i++) {
            Position next = strategy.nextMove(enemy, maze, farHero, random);
            assertTrue(LegalMoves.isEnterable(maze, next), "stepped onto " + next);
            assertEquals(1, next.manhattanDistance(enemy.position()));
        }
    }

    @Test
    void staysPutWhenBoxedIn() {
        Maze maze = TestMazes.parse(
                "#####",
                "#.W.#",
                "#W.W#",
                "#.W.#",
                "#####");
        Enemy enemy = new Enemy(new Position(2, 2));
        assertEquals(new Position(2, 2), strategy.nextMove(enemy, maze, farHero, new SeededRandomSource(5)));
    }

    @Test
    void ignoresWhereTheHeroIs() {
        Enemy enemy = new Enemy(new Position(2, 2));
        Position a = strategy.nextMove(enemy, room, new Position(2, 1), TestMazes.fixed(1));
        Position b = strategy.nextMove(enemy, room, new Position(3, 3), TestMazes.fixed(1));
        assertEquals(a, b);
    }

    @Test
    void everyNeighbourIsReachedOnASeededWalk() {
        Enemy enemy = new Enemy(new Position(2, 2));
        SeededRandomSource random = new SeededRandomSource(42);
        List<Position> seen = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Position next = strategy.nextMove(enemy, room, farHero, random);
            if (!seen.contains(next)) {
                seen.add(next);
            }
        }
        assertEquals(4, seen.size());
    }

    @Test
    void sameSeedGivesSameWalk() {
        assertEquals(walk(7), walk(7));
    }

    private List<Position> walk(long seed) {
        Enemy enemy = new Enemy(new Position(2, 2));
        SeededRandomSource random = new SeededRandomSource(seed);
        List<Position> path = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            enemy.moveTo(strategy.nextMove(enemy, room, farHero, random));
            path.add(enemy.position());
        }
        return path;
    }
}
