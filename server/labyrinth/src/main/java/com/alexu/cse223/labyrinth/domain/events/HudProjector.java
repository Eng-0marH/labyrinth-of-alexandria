package com.alexu.cse223.labyrinth.domain.events;

import com.alexu.cse223.labyrinth.domain.model.Hero;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.Position;
import java.util.List;

/**
 * Observer that maintains the current HUD state purely from domain events published
 * by {@link com.alexu.cse223.labyrinth.domain.engine.GameEngine}.
 *
 * <p>The engine never references this class directly; it only notifies registered
 * {@link GameEventListener}s.
 */
public class HudProjector implements GameEventListener {

    private final Position entrance;
    private final List<Position> exits;
    private final String levelId;

    private int lives;
    private Position heroPosition;
    private int turnNumber;
    private int gemsCollected;
    private double compassBearingDegrees;

    /**
     * Creates a HUD projector initialized to the starting state of a game.
     *
     * @param maze    the maze being played (used for entrance and exit coordinates)
     * @param levelId the difficulty level name (e.g. "EASY", "MEDIUM", "HARD")
     */
    public HudProjector(Maze maze, String levelId) {
        this.entrance = maze.entrance();
        this.exits = maze.exits();
        this.levelId = levelId;
        this.lives = Hero.START_LIVES;
        this.heroPosition = entrance;
        this.turnNumber = 0;
        this.gemsCollected = 0;
        this.compassBearingDegrees = calculateBearingToNearestExit(this.heroPosition);
    }

    /**
     * Updates the projected HUD values in response to a domain event.
     *
     * @param event the event published by the game engine
     */
    @Override
    public void onEvent(GameEvent event) {
        if (event instanceof HeroMoved moved) {
            this.heroPosition = moved.to();
            this.turnNumber++;
            this.compassBearingDegrees = calculateBearingToNearestExit(this.heroPosition);
        } else if (event instanceof TeleportedThroughLoophole teleported) {
            this.heroPosition = teleported.to();
            this.compassBearingDegrees = calculateBearingToNearestExit(this.heroPosition);
        } else if (event instanceof LifeLost lifeLost) {
            this.lives = lifeLost.livesLeft();
            this.heroPosition = entrance;
            this.compassBearingDegrees = calculateBearingToNearestExit(this.heroPosition);
        } else if (event instanceof GemCollected gemCollected) {
            this.lives = gemCollected.livesNow();
            this.gemsCollected++;
        }
    }

    /**
     * Returns the hero's remaining lives.
     *
     * @return lives remaining (0 to 5)
     */
    public int lives() {
        return lives;
    }

    /**
     * Returns the hero's current grid position.
     *
     * @return current position
     */
    public Position heroPosition() {
        return heroPosition;
    }

    /**
     * Returns the number of turns taken so far.
     *
     * @return turn count
     */
    public int turnNumber() {
        return turnNumber;
    }

    /**
     * Returns the total number of gems collected in this game.
     *
     * @return gems collected
     */
    public int gemsCollected() {
        return gemsCollected;
    }

    /**
     * Returns the difficulty level identifier.
     *
     * @return level name (e.g. "EASY")
     */
    public String levelId() {
        return levelId;
    }

    /**
     * Returns the compass bearing in degrees towards the nearest exit.
     * {@code 0} is North, {@code 90} is East, {@code 180} is South, {@code 270} is West.
     *
     * @return bearing angle in {@code [0, 360)}
     */
    public double compassBearingDegrees() {
        return compassBearingDegrees;
    }

    private double calculateBearingToNearestExit(Position from) {
        if (exits.isEmpty() || from == null) {
            return 0.0;
        }
        Position nearest = exits.get(0);
        int bestDist = from.manhattanDistance(nearest);
        for (int i = 1; i < exits.size(); i++) {
            Position candidate = exits.get(i);
            int dist = from.manhattanDistance(candidate);
            if (dist < bestDist) {
                bestDist = dist;
                nearest = candidate;
            }
        }
        double dx = nearest.x() - from.x();
        double dy = nearest.y() - from.y();
        double degrees = Math.toDegrees(Math.atan2(dx, -dy));
        return (degrees + 360.0) % 360.0;
    }
}