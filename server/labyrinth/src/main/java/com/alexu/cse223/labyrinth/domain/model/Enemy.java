package com.alexu.cse223.labyrinth.domain.model;

/**
 * A guardian that patrols the maze. It only stores its position.
 * How it chooses where to go is decided by an EnemyMovementStrategy.
 */
public class Enemy {

    private Position position;

    /**
     * Creates an enemy on a cell.
     *
     * @param start the cell the enemy starts on
     */
    public Enemy(Position start) {
        this.position = start;
    }

    /**
     * Gives the enemy's current cell.
     *
     * @return the current position
     */
    public Position position() {
        return position;
    }

    /**
     * Puts the enemy on a cell.
     *
     * @param newPosition the cell to stand on
     */
    public void moveTo(Position newPosition) {
        this.position = newPosition;
    }
}
