package com.alexu.cse223.labyrinth.domain.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.TestMazes;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import org.junit.jupiter.api.Test;

class GreedyChaseStrategyTest {

    private final Maze hall = TestMazes.parse(
            "###########",
            "#.........#",
            "#.........#",
            "#.........#",
            "###########");

    @Test
    void stepsTowardsAHeroWithinTheRadius() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(5);
        Enemy enemy = new Enemy(new Position(1, 2));
        Position next = strategy.nextMove(enemy, hall, new Position(4, 2), TestMazes.fixed(0));
        assertEquals(new Position(2, 2), next);
    }

    @Test
    void huntsExactlyAtTheRadiusBoundary() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(3);
        Enemy enemy = new Enemy(new Position(1, 2));
        // distance 3 == radius: hunts, whatever the random source says
        assertEquals(new Position(2, 2), strategy.nextMove(enemy, hall, new Position(4, 2), TestMazes.fixed(0)));
        assertEquals(new Position(2, 2), strategy.nextMove(enemy, hall, new Position(4, 2), TestMazes.fixed(3)));
    }

    @Test
    void wandersWhenTheHeroIsOutsideTheRadius() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(2);
        Enemy enemy = new Enemy(new Position(1, 2));
        // distance 8 > radius 2: random walk, so the fixed index decides (UP, DOWN, RIGHT are legal)
        assertEquals(new Position(1, 1), strategy.nextMove(enemy, hall, new Position(9, 2), TestMazes.fixed(0)));
        assertEquals(new Position(1, 3), strategy.nextMove(enemy, hall, new Position(9, 2), TestMazes.fixed(1)));
        assertEquals(new Position(2, 2), strategy.nextMove(enemy, hall, new Position(9, 2), TestMazes.fixed(2)));
    }

    @Test
    void breaksTiesBetweenEquallyGoodStepsWithTheRandomSource() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(9);
        Enemy enemy = new Enemy(new Position(1, 1));
        Position hero = new Position(4, 3); // DOWN and RIGHT both reduce the distance
        assertEquals(new Position(1, 2), strategy.nextMove(enemy, hall, hero, TestMazes.fixed(0)));
        assertEquals(new Position(2, 1), strategy.nextMove(enemy, hall, hero, TestMazes.fixed(1)));
    }

    @Test
    void neverEntersWallWellOrLoopholeWhileHunting() {
        Maze maze = TestMazes.parse(
                "#######",
                "#.W1..#",
                "#..#..#",
                "#######");
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(9);
        Enemy enemy = new Enemy(new Position(1, 1));
        SeededRandomSource random = new SeededRandomSource(3);
        for (int i = 0; i < 100; i++) {
            Position next = strategy.nextMove(enemy, maze, new Position(4, 1), random);
            assertTrue(LegalMoves.isEnterable(maze, next), "stepped onto " + next);
        }
    }

    @Test
    void fallsBackToWanderingWhenAWallBlocksEveryCloserStep() {
        Maze maze = TestMazes.parse(
                "#####",
                "#.#.#",
                "#...#",
                "#####");
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(9);
        Enemy enemy = new Enemy(new Position(1, 1));
        // hero at (3,1): the only legal step is DOWN to (1,2), which is not closer (distance 3 > 2)
        Position next = strategy.nextMove(enemy, maze, new Position(3, 1), TestMazes.fixed(0));
        assertEquals(new Position(1, 2), next);
    }

    @Test
    void staysPutWhenBoxedInAndHunting() {
        Maze maze = TestMazes.parse(
                "#####",
                "#.W.#",
                "#W.W#",
                "#.W.#",
                "#####");
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(9);
        Enemy enemy = new Enemy(new Position(2, 2));
        assertEquals(new Position(2, 2), strategy.nextMove(enemy, maze, new Position(3, 3), TestMazes.fixed(0)));
    }

    @Test
    void sensingRadiusIsExposedAndMustBePositive() {
        assertEquals(4, new GreedyChaseStrategy(4).sensingRadius());
        assertThrows(IllegalArgumentException.class, () -> new GreedyChaseStrategy(0));
        assertThrows(IllegalArgumentException.class, () -> new GreedyChaseStrategy(-2));
    }

    @Test
    void closesInOnAStandingHeroOnASeededRun() {
        GreedyChaseStrategy strategy = new GreedyChaseStrategy(20);
        Enemy enemy = new Enemy(new Position(1, 1));
        Position hero = new Position(9, 3);
        SeededRandomSource random = new SeededRandomSource(11);
        for (int i = 0; i < 11 && !enemy.position().equals(hero); i++) {
            enemy.moveTo(strategy.nextMove(enemy, hall, hero, random));
        }
        assertEquals(hero, enemy.position());
    }
}
