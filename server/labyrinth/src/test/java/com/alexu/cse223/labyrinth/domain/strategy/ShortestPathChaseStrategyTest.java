package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.TestMazes;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import org.junit.jupiter.api.Test;

class ShortestPathChaseStrategyTest {

    private final ShortestPathChaseStrategy strategy = new ShortestPathChaseStrategy();

    // The hero at (3,1) is only 2 cells away as the crow flies, but 6 steps along the corridor.
    private final Maze detour = TestMazes.parse(
            "#######",
            "#.#...#",
            "#.#.#.#",
            "#...#.#",
            "#######");

    @Test
    void takesTheFirstStepOfTheShortestPathNotTheGreedyOne() {
        Enemy enemy = new Enemy(new Position(1, 1));
        // greedy would try RIGHT (a wall); the shortest path starts by going DOWN
        assertEquals(new Position(1, 2), strategy.nextMove(enemy, detour, new Position(3, 1), TestMazes.fixed(0)));
    }

    @Test
    void reachesAStandingHeroInExactlyTheShortestNumberOfSteps() {
        Enemy enemy = new Enemy(new Position(1, 1));
        Position hero = new Position(3, 1);
        int steps = 0;
        while (!enemy.position().equals(hero) && steps < 20) {
            enemy.moveTo(strategy.nextMove(enemy, detour, hero, TestMazes.fixed(0)));
            steps++;
        }
        assertEquals(6, steps);
        assertEquals(hero, enemy.position());
    }

    @Test
    void followsAMovingHeroBecausePathsAreRecomputedEachTurn() {
        Enemy enemy = new Enemy(new Position(1, 1));
        // hero first sits at (3,1), then jumps to (5,3): the enemy re-plans from wherever it is
        enemy.moveTo(strategy.nextMove(enemy, detour, new Position(3, 1), TestMazes.fixed(0)));
        assertEquals(new Position(1, 2), enemy.position());
        enemy.moveTo(strategy.nextMove(enemy, detour, new Position(5, 3), TestMazes.fixed(0)));
        assertEquals(new Position(1, 3), enemy.position());
    }

    @Test
    void breaksTiesInDirectionOrder() {
        Maze room = TestMazes.parse(
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####");
        Enemy enemy = new Enemy(new Position(1, 1));
        // DOWN and RIGHT are equally short; UP, DOWN, LEFT, RIGHT order picks DOWN
        assertEquals(new Position(1, 2), strategy.nextMove(enemy, room, new Position(3, 3), TestMazes.fixed(0)));
    }

    @Test
    void stepsOntoTheHeroWhenAdjacent() {
        Enemy enemy = new Enemy(new Position(1, 1));
        assertEquals(new Position(1, 2), strategy.nextMove(enemy, detour, new Position(1, 2), TestMazes.fixed(0)));
    }

    @Test
    void gathersNextToAHeroStandingOnALoophole() {
        Maze maze = TestMazes.parse(
                "#######",
                "#.....#",
                "#..1..#",
                "#.....#",
                "#1....#",
                "#######");
        Position hero = new Position(3, 2); // a loophole: enemies may not enter it
        Enemy enemy = new Enemy(new Position(1, 2));
        enemy.moveTo(strategy.nextMove(enemy, maze, hero, TestMazes.fixed(0)));
        assertEquals(new Position(2, 2), enemy.position());
        // now adjacent: it cannot step onto the loophole, so it stays
        assertEquals(new Position(2, 2), strategy.nextMove(enemy, maze, hero, TestMazes.fixed(0)));
    }

    @Test
    void walksAroundWellsAndNeverEntersThem() {
        Maze maze = TestMazes.parse(
                "#######",
                "#..W..#",
                "#.....#",
                "#######");
        Enemy enemy = new Enemy(new Position(1, 1));
        Position hero = new Position(5, 1);
        for (int i = 0; i < 6 && !enemy.position().equals(hero); i++) {
            enemy.moveTo(strategy.nextMove(enemy, maze, hero, TestMazes.fixed(0)));
            assertTrue(LegalMoves.isEnterable(maze, enemy.position()));
        }
        assertEquals(hero, enemy.position());
    }

    @Test
    void wandersWhenTheHeroCannotBeReachedOnFoot() {
        Maze maze = TestMazes.parse(
                "#######",
                "#..#..#",
                "#..#.1#",
                "#1.#..#",
                "#######");
        Enemy enemy = new Enemy(new Position(1, 1));
        Position hero = new Position(5, 2); // other region, reachable only through the loophole
        // random walk from (1,1): neighbours are DOWN (1,2) and RIGHT (2,1) in that order
        assertEquals(new Position(1, 2), strategy.nextMove(enemy, maze, hero, TestMazes.fixed(0)));
        assertEquals(new Position(2, 1), strategy.nextMove(enemy, maze, hero, TestMazes.fixed(1)));
    }

    @Test
    void isDeterministicAndIgnoresTheRandomSource() {
        Enemy enemy = new Enemy(new Position(1, 1));
        Position hero = new Position(3, 1);
        assertEquals(
                strategy.nextMove(enemy, detour, hero, new SeededRandomSource(1)),
                strategy.nextMove(enemy, detour, hero, new SeededRandomSource(999)));
    }
}
