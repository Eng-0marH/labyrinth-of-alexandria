package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.events.GameEventLog;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import java.time.Duration;
import java.time.Instant;

/**
 * Holds all live components and metadata for a single active game session.
 *
 * <p>Stored in {@link GameRegistry} under its unique {@code id} so subsequent
 * HTTP requests can resume the exact same game state, engine, and observers.
 */
public class GameSession {

    private final String id;
    private final String playerName;
    private final String mazeId;
    private final String levelId;
    private final long seed;
    private final GameState state;
    private final GameEngine engine;
    private final HudProjector hudProjector;
    private final GameEventLog eventLog;
    private final Instant startedAt;
    private Instant endedAt;

    /**
     * Creates a new game session.
     *
     * @param id           unique identifier for this game
     * @param playerName   name of the player
     * @param mazeId       id of the maze loaded from the catalog
     * @param levelId      difficulty level name (e.g. "EASY", "MEDIUM", "HARD")
     * @param seed         random seed used for deterministic replay and restart
     * @param state        current domain state of the game
     * @param engine       turn engine executing the rules
     * @param hudProjector observer projecting HUD data from events
     * @param eventLog     observer recording domain events
     */
    public GameSession(String id, String playerName, String mazeId, String levelId, long seed,
                       GameState state, GameEngine engine, HudProjector hudProjector,
                       GameEventLog eventLog) {
        this.id = id;
        this.playerName = playerName;
        this.mazeId = mazeId;
        this.levelId = levelId;
        this.seed = seed;
        this.state = state;
        this.engine = engine;
        this.hudProjector = hudProjector;
        this.eventLog = eventLog;
        this.startedAt = Instant.now();
    }

    /** @return the unique game id */
    public String id() { return id; }

    /** @return the player's name */
    public String playerName() { return playerName; }

    /** @return the maze id used to create this game */
    public String mazeId() { return mazeId; }

    /** @return the difficulty level name */
    public String levelId() { return levelId; }

    /** @return the random seed used for this game */
    public long seed() { return seed; }

    /** @return the mutable domain state */
    public GameState state() { return state; }

    /** @return the game engine for this session */
    public GameEngine engine() { return engine; }

    /** @return the HUD observer attached to this session's engine */
    public HudProjector hudProjector() { return hudProjector; }

    /** @return the event log observer attached to this session's engine */
    public GameEventLog eventLog() { return eventLog; }

    /** @return the timestamp when this session started */
    public Instant startedAt() { return startedAt; }

    /**
     * Stops the clock. Only the first call counts, so the elapsed time cannot grow
     * after the game has ended.
     *
     * @param when the moment the game ended
     */
    public void markEnded(Instant when) {
        if (endedAt == null) {
            endedAt = when;
        }
    }

    /**
     * Time played so far, in whole seconds. Stays fixed once {@link #markEnded(Instant)}
     * has been called; before that it counts up to the current moment.
     *
     * @return seconds between the start and the end (or now while the game is running)
     */
    public long elapsedSeconds() {
        Instant end = (endedAt != null) ? endedAt : Instant.now();
        return Duration.between(startedAt, end).getSeconds();
    }
}