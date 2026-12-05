package com.alexu.cse223.labyrinth.domain.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Everything that makes up one running game: the maze, the hero, the enemies,
 * the gems on the board, the status and the turn count.
 * It only stores state. The rules are in GameEngine.
 */
public class GameState {

    private final Maze maze;
    private final Hero hero;
    private final List<Enemy> enemies;
    private final Set<Position> gems = new HashSet<>();
    private GameStatus status = GameStatus.PLAYING;
    private int turns = 0;

    /**
     * Creates a new game with the hero on the maze entrance, no gems, and turn 0.
     *
     * @param maze    the maze to play in, must have an entrance
     * @param enemies the enemies, already placed on their starting cells
     */
    public GameState(Maze maze, List<Enemy> enemies) {
        this.maze = maze;
        this.hero = new Hero(maze.entrance());
        this.enemies = enemies;
    }

    /**
     * Gives the maze.
     *
     * @return the maze of this game
     */
    public Maze maze() {
        return maze;
    }

    /**
     * Gives the hero.
     *
     * @return the hero of this game
     */
    public Hero hero() {
        return hero;
    }

    /**
     * Gives the enemies. The list itself is returned, not a copy.
     *
     * @return the enemies of this game
     */
    public List<Enemy> enemies() {
        return enemies;
    }

    /**
     * Gives the positions of the gems lying on the board. The set itself is returned,
     * so the engine can add and remove gems. A Set cannot hold the same cell twice.
     *
     * @return the gem positions
     */
    public Set<Position> gems() {
        return gems;
    }

    /**
     * Gives the status of the game.
     *
     * @return PLAYING, WON or LOST
     */
    public GameStatus status() {
        return status;
    }

    /**
     * Gives the number of turns played so far.
     *
     * @return the turn count, 0 for a new game
     */
    public int turns() {
        return turns;
    }

    /**
     * Tells whether the game has ended.
     *
     * @return true if the status is WON or LOST
     */
    public boolean isOver() {
        return status != GameStatus.PLAYING;
    }

    /**
     * Changes the status, for example to WON or LOST.
     *
     * @param newStatus the new status
     */
    public void setStatus(GameStatus newStatus) {
        this.status = newStatus;
    }

    /**
     * Counts one more turn.
     */
    public void nextTurn() {
        turns++;
    }
}
