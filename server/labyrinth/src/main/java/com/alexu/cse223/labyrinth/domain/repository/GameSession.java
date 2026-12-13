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

    /**
     * Gives the unique id of this game. It is the {@code {id}} in every REST path.
     *
     * @return the game id
     */
    public String id() { return id; }

    /**
     * Gives the display name of the player.
     *
     * @return the player's name, "Explorer" if none was sent
     */
    public String playerName() { return playerName; }

    /**
     * Gives the id of the maze this game was loaded from.
     *
     * @return the maze id, for example "catacombs"
     */
    public String mazeId() { return mazeId; }

    /**
     * Gives the difficulty level this game runs on.
     *
     * @return the registered level name, for example "HARD"
     */
    public String levelId() { return levelId; }

    /**
     * Gives the seed that drives every random choice, so the game can be replayed.
     *
     * @return the random seed
     */
    public long seed() { return seed; }

    /**
     * Gives the live game state. The engine mutates it on every turn.
     *
     * @return the mutable domain state
     */
    public GameState state() { return state; }

    /**
     * Gives the engine that executes the turns of this game.
     *
     * @return the game engine
     */
    public GameEngine engine() { return engine; }

    /**
     * Gives the HUD observer, which turns domain events into display data.
     *
     * @return the HUD projector attached to the engine
     */
    public HudProjector hudProjector() { return hudProjector; }

    /**
     * Gives the event log observer, which keeps the events of recent turns.
     *
     * @return the event log attached to the engine
     */
    public GameEventLog eventLog() { return eventLog; }

    /**
     * Gives the moment the session was created, used for the elapsed time.
     *
     * @return the start timestamp
     */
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