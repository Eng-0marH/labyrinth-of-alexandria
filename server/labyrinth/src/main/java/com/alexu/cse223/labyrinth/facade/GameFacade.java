package com.alexu.cse223.labyrinth.facade;

import com.alexu.cse223.labyrinth.domain.adapter.MazeCatalog;
import com.alexu.cse223.labyrinth.domain.creation.EnemyFactory;
import com.alexu.cse223.labyrinth.domain.creation.GuardianEnemyFactory;
import com.alexu.cse223.labyrinth.domain.engine.GameEngine;
import com.alexu.cse223.labyrinth.domain.engine.GemSpawner;
import com.alexu.cse223.labyrinth.domain.events.GameEventLog;
import com.alexu.cse223.labyrinth.domain.events.HudProjector;
import com.alexu.cse223.labyrinth.domain.model.Direction;
import com.alexu.cse223.labyrinth.domain.model.Enemy;
import com.alexu.cse223.labyrinth.domain.model.GameState;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import com.alexu.cse223.labyrinth.domain.model.RandomSource;
import com.alexu.cse223.labyrinth.domain.model.SeededRandomSource;
import com.alexu.cse223.labyrinth.domain.repository.GameNotFoundException;
import com.alexu.cse223.labyrinth.domain.repository.GameRegistry;
import com.alexu.cse223.labyrinth.domain.repository.GameRepository;
import com.alexu.cse223.labyrinth.domain.repository.GameSession;
import com.alexu.cse223.labyrinth.domain.strategy.EnemyMovementStrategy;
import com.alexu.cse223.labyrinth.domain.strategy.LevelProfile;
import com.alexu.cse223.labyrinth.domain.strategy.LevelRegistry;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.LongFunction;

/**
 * Single entry point into the Labyrinth game domain (the Facade pattern).
 *
 * <p>Coordinates maze loading, enemy creation, engine setup, observer registration,
 * and session persistence so the REST layer never interacts directly with internal
 * domain classes.
 */
public class GameFacade {

    /** Default probability of spawning a gem on each valid turn. */
    public static final double DEFAULT_GEM_PROBABILITY = 0.15;

    /** Default maximum number of gems allowed on the board simultaneously. */
    public static final int DEFAULT_MAX_GEMS = 3;

    private final GameRepository repository;
    private final MazeCatalog mazeCatalog;
    private final LevelRegistry levelRegistry;
    private final EnemyFactory enemyFactory;
    private final LongFunction<RandomSource> randomSourceFactory;

    /**
     * Creates a facade wired to the shared {@link GameRegistry} and default levels.
     */
    public GameFacade() {
        this(
                GameRegistry.getInstance(),
                GameRegistry.getInstance().mazeCatalog(),
                LevelRegistry.withDefaults(),
                new GuardianEnemyFactory(),
                SeededRandomSource::new
        );
    }

    /**
     * Creates a facade with explicit collaborators (useful for dependency injection and testing).
     *
     * @param repository          store for active game sessions
     * @param mazeCatalog         catalogue of available mazes
     * @param levelRegistry       registry mapping level names to enemy strategies
     * @param enemyFactory        factory creating enemies for a maze
     * @param randomSourceFactory builds a deterministic {@link RandomSource} from a seed
     */
    public GameFacade(GameRepository repository,
                      MazeCatalog mazeCatalog,
                      LevelRegistry levelRegistry,
                      EnemyFactory enemyFactory,
                      LongFunction<RandomSource> randomSourceFactory) {
        this.repository = repository;
        this.mazeCatalog = mazeCatalog;
        this.levelRegistry = levelRegistry;
        this.enemyFactory = enemyFactory;
        this.randomSourceFactory = randomSourceFactory;
    }

    /**
     * Lists all mazes available to start a new game.
     *
     * @return list of maze metadata (id and display name)
     */
    public List<MazeCatalog.MazeInfo> listMazes() {
        return mazeCatalog.list();
    }

    /**
     * Lists all difficulty levels available to start a new game.
     *
     * @return the registered level names in registration order, for example [EASY, MEDIUM, HARD]
     */
    public List<String> listLevels() {
        return levelRegistry.levels();
    }

    /**
     * Starts a new game session, wires the HUD and event-log observers, and saves it.
     *
     * @param playerName display name of the player (defaults to {@code "Explorer"} if blank)
     * @param mazeId     identifier of the maze in {@link MazeCatalog}
     * @param level      difficulty level identifier (e.g. {@code "EASY"}, {@code "MEDIUM"}, {@code "HARD"})
     * @param seed       optional random seed for deterministic play; generated if {@code null}
     * @return the newly created {@link GameSession}
     */
    public GameSession startGame(String playerName, String mazeId, String level, Long seed) {
        if (mazeId == null || mazeId.isBlank()) {
            throw new IllegalArgumentException("Maze id is required");
        }
        String cleanPlayer = (playerName == null || playerName.isBlank()) ? "Explorer" : playerName.trim();
        long actualSeed = (seed != null) ? seed : ThreadLocalRandom.current().nextLong();
        String gameId = UUID.randomUUID().toString();

        GameSession session = buildSession(gameId, cleanPlayer, mazeId.trim(), level, actualSeed);
        repository.save(session);
        return session;
    }

    /**
     * Retrieves an active game session by its unique identifier.
     *
     * @param gameId the game session id
     * @return the matching {@link GameSession}
     * @throws GameNotFoundException if no session exists with {@code gameId}
     */
    public GameSession getGame(String gameId) {
        return repository.findById(gameId)
                .orElseThrow(() -> new GameNotFoundException(gameId));
    }

    /**
     * Advances the specified game by one turn in the given direction.
     *
     * @param gameId    the game session id
     * @param direction the direction the hero attempts to move
     * @return the updated {@link GameSession}
     * @throws GameNotFoundException if no session exists with {@code gameId}
     * @throws IllegalArgumentException if {@code direction} is {@code null}
     */
    public GameSession move(String gameId, Direction direction) {
        if (direction == null) {
            throw new IllegalArgumentException("Move direction is required");
        }
        GameSession session = getGame(gameId);
        session.engine().move(direction);
        if (session.state().isOver()) {
            session.markEnded(Instant.now());
        }
        return session;
    }

    /**
     * Returns the current HUD projection for the specified game.
     *
     * @param gameId the game session id
     * @return the session's {@link HudProjector}
     * @throws GameNotFoundException if no session exists with {@code gameId}
     */
    public HudProjector getHud(String gameId) {
        return getGame(gameId).hudProjector();
    }

    /**
     * Resets an existing game back to its initial state using the same maze, level, and seed.
     *
     * @param gameId the game session id to restart
     * @return the freshly reset {@link GameSession}
     * @throws GameNotFoundException if no session exists with {@code gameId}
     */
    public GameSession restart(String gameId) {
        GameSession existing = getGame(gameId);
        GameSession restarted = buildSession(
                existing.id(),
                existing.playerName(),
                existing.mazeId(),
                existing.levelId(),
                existing.seed()
        );
        repository.save(restarted);
        return restarted;
    }

    /**
     * Deletes an active game session from the repository.
     *
     * @param gameId the game session id to remove
     * @throws GameNotFoundException if no session exists with {@code gameId}
     */
    public void deleteGame(String gameId) {
        if (!repository.deleteById(gameId)) {
            throw new GameNotFoundException(gameId);
        }
    }

    private GameSession buildSession(String gameId, String playerName, String mazeId,
                                     String level, long seed) {
        Maze maze = mazeCatalog.load(mazeId);
        LevelProfile profile = levelRegistry.profile(level);
        RandomSource random = randomSourceFactory.apply(seed);

        List<Enemy> enemies = enemyFactory.createEnemies(maze, profile.enemyCount(), random);
        GameState state = new GameState(maze, enemies);
        GemSpawner gemSpawner = new GemSpawner(DEFAULT_GEM_PROBABILITY, DEFAULT_MAX_GEMS, random);
        EnemyMovementStrategy strategy = profile.newStrategy();

        GameEngine engine = new GameEngine(state, strategy, gemSpawner, random);
        HudProjector hudProjector = new HudProjector(maze, profile.id());
        GameEventLog eventLog = new GameEventLog();

        engine.addListener(hudProjector);
        engine.addListener(eventLog);

        return new GameSession(
                gameId,
                playerName,
                mazeId,
                profile.id(),
                seed,
                state,
                engine,
                hudProjector,
                eventLog
        );
    }
}