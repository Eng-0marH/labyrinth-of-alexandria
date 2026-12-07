package com.alexu.cse223.labyrinth.domain.engine;

import com.alexu.cse223.labyrinth.domain.events.*;
import com.alexu.cse223.labyrinth.domain.model.*;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 * The turn loop and the rules of one game.
 *
 * <p>One turn is: the hero moves one cell, the effects of the new cell are applied,
 * every enemy moves one cell according to its strategy, collisions are checked again,
 * a gem may appear, and listeners are told what happened through domain events.
 *
 * <p>The engine never knows about the HUD, HTTP or Angular. It only publishes
 * {@link GameEvent}s to registered {@link GameEventListener}s.
 *
 * <p>All randomness comes from the injected {@link RandomSource}; the engine never
 * calls {@code Math.random()}.
 */
public class GameEngine {

    private final GameState state;
    private final EnemyMovementStrategy enemyStrategy;
    private final GemSpawner gemSpawner;
    private final RandomSource random;
    private final List<GameEventListener> listeners = new ArrayList<>();

    /**
     * Creates an engine for one game.
     *
     * <p>For a replayable game, {@code random} must be the same instance that
     * {@code gemSpawner} uses, and it should be a {@code SeededRandomSource}.
     *
     * @param state         the game this engine plays and mutates
     * @param enemyStrategy how enemies choose their next cell
     * @param gemSpawner    decides whether a gem appears after a turn
     * @param random        the source of randomness used for enemy movement
     */
    public GameEngine(GameState state, EnemyMovementStrategy enemyStrategy,
                      GemSpawner gemSpawner, RandomSource random) {
        this.state = state;
        this.enemyStrategy = enemyStrategy;
        this.gemSpawner = gemSpawner;
        this.random = random;
    }

    /**
     * Registers what happens in this game,
     * for example the HUD projector or an event log.
     *
     * @param listener the listener to add
     */
    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    /**
     * Plays one turn: the hero moves, cell effects apply, enemies move, collisions
     * are checked, a gem may spawn, and the turn is counted.
     *
     * <p>A move into a wall or off the grid is rejected and does not consume a turn.
     * A move on a finished game is rejected as well.
     *
     * @param direction where the hero tries to go
     * @throws IllegalMoveException if the target is a wall or outside the maze
     * @throws GameOverException    if the game has already been won or lost
     */
    public void move(Direction direction) {
        if (state.isOver()) {
            throw new GameOverException("The game is already over (" + state.status() + "); no more moves are accepted");
        }
        Position from = hero().position();
        Position to = direction.move(from);
        if (state.maze().typeAt(to) == CellType.WALL) {
            throw new IllegalMoveException("Cannot move " + direction + " from " + from + ": " + to + " is a wall or outside the maze");
        }

        state.nextTurn();
        hero().moveTo(to);
        publish(new HeroMoved(from, to));

        applyCellEffects();
        if (state.isOver()) {
            return;
        }

        if (enemyReachedHero()) {
            loseLifeAndReturnToEntrance();
            if (state.isOver()) {
                return;
            }
        }

        moveEnemies();
        if (enemyReachedHero()) {
            loseLifeAndReturnToEntrance();
            if (state.isOver()) {
                return;
            }
        }

        gemSpawner.spawn(state);
    }

    /**
     * Applies what the cell under the hero does: win on the exit, lose a life in a well,
     * teleport through a loophole, pick up a gem.
     */
    private void applyCellEffects() {
        Position position = hero().position();
        CellType type = state.maze().typeAt(position);
        switch (type) {
            case EXIT -> {
                endGame(GameStatus.WON);
                return;
            }
            case WELL -> {
                loseLifeAndReturnToEntrance();
                return;
            }
            case LOOPHOLE -> teleport(position);
            default -> {
                // FLOOR, ENTRANCE and WALL need no effect. The hero can never be on a WALL.
            }
        }
        collectGemAt(hero().position());
    }

    private void teleport(Position from) {
        Position partner = state.maze().partnerOf(from);
        if (partner == null) {
            return; // invalid maze; the validator pairs loopholes
        }
        hero().moveTo(partner);
        publish(new TeleportedThroughLoophole(from, partner));
    }

    private void collectGemAt(Position position) {
        if (state.gems().remove(position)) {
            hero().collectGem();
            publish(new GemCollected(position, hero().lives()));
        }
    }

    private void loseLifeAndReturnToEntrance() {
        hero().loseLife();
        hero().moveTo(state.maze().entrance());
        publish(new LifeLost(hero().lives()));
        if (hero().lives() <= 0) {
            endGame(GameStatus.LOST);
        }
    }

    /**
     * Moves every enemy once, in list order. An illegal answer from the strategy
     * (wall, well, loophole, or a cell taken by another enemy) means the enemy stays.
     */
    private void moveEnemies() {
        Maze maze = state.maze();
        for (Enemy enemy : state.enemies()) {
            Position target = enemyStrategy.nextMove(enemy, maze, hero().position(), random);
            if (isFreeEnemyCell(enemy, target)) {
                enemy.moveTo(target);
            }
        }
    }

    private boolean isFreeEnemyCell(Enemy moving, Position target) {
        CellType type = state.maze().typeAt(target);
        if (type == CellType.WALL || type == CellType.WELL || type == CellType.LOOPHOLE) {
            return false;
        }
        for (Enemy other : state.enemies()) {
            if (other != moving && other.position().equals(target)) {
                return false;
            }
        }
        return true;
    }

    private boolean enemyReachedHero() {
        Position heroPosition = hero().position();
        for (Enemy enemy : state.enemies()) {
            if (enemy.position().equals(heroPosition)) {
                return true;
            }
        }
        return false;
    }

    private void endGame(GameStatus status) {
        state.setStatus(status);
        publish(new GameEnded(status));
    }

    private void publish(GameEvent event) {
        for (GameEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }

    private Hero hero() {
        return state.hero();
    }
}
