package com.alexu.cse223.labyrinth.domain.model;

/**
 * The player's explorer. Holds the position, the lives and the gems collected.
 * It only stores state. The rules (when to lose a life, when to teleport) are in GameEngine.
 */
public class Hero {

    /** Lives the hero starts with. */
    public static final int START_LIVES = 3;

    /** Lives can never go above this. */
    public static final int MAX_LIVES = 5;

    private Position position;
    private int lives = START_LIVES;
    private int gemsCollected = 0;

    /**
     * Creates a hero with 3 lives and no gems.
     *
     * @param start the cell the hero starts on, normally the maze entrance
     */
    public Hero(Position start) {
        this.position = start;
    }

    /**
     * Gives the hero's current cell.
     *
     * @return the current position
     */
    public Position position() {
        return position;
    }

    /**
     * Gives the lives left.
     *
     * @return the lives, between 0 and MAX_LIVES
     */
    public int lives() {
        return lives;
    }

    /**
     * Gives the number of gems picked up so far.
     *
     * @return the gem count, also counts gems picked up at full lives
     */
    public int gemsCollected() {
        return gemsCollected;
    }

    /**
     * Puts the hero on a cell. Used for normal moves, teleporting and returning to the entrance.
     *
     * @param newPosition the cell to stand on
     */
    public void moveTo(Position newPosition) {
        this.position = newPosition;
    }

    /**
     * Takes one life away.
     */
    public void loseLife() {
        lives--;
    }

    /**
     * Picks up a gem: the gem count goes up by one and the hero gains a life, up to MAX_LIVES.
     */
    public void collectGem() {
        gemsCollected++;
        lives = Math.min(lives + 1, MAX_LIVES);
    }
}
