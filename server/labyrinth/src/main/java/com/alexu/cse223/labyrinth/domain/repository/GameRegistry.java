package com.alexu.cse223.labyrinth.domain.repository;

import com.alexu.cse223.labyrinth.domain.adapter.MazeCatalog;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe Singleton holding all live {@link GameSession}s and the shipped {@link MazeCatalog}.
 *
 * <p>Uses the Initialization-on-Demand Holder idiom so the sole instance is created lazily
 * and safely across threads without synchronization overhead on every {@link #getInstance()} call.
 */
public final class GameRegistry implements GameRepository {

    private final Map<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final MazeCatalog mazeCatalog;

    /** Private constructor prevents external instantiation. */
    private GameRegistry() {
        this.mazeCatalog = MazeCatalog.shipped();
    }

    /** Lazy, thread-safe holder guaranteed by JVM class initialization. */
    private static final class Holder {
        private static final GameRegistry INSTANCE = new GameRegistry();
    }

    /**
     * Returns the single shared {@code GameRegistry} instance.
     *
     * @return the sole registry instance
     */
    public static GameRegistry getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Returns the shared catalogue of available mazes.
     *
     * @return the maze catalogue
     */
    public MazeCatalog mazeCatalog() {
        return mazeCatalog;
    }

    @Override
    public void save(GameSession session) {
        sessions.put(session.id(), session);
    }

    @Override
    public Optional<GameSession> findById(String gameId) {
        if (gameId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(sessions.get(gameId));
    }

    @Override
    public boolean deleteById(String gameId) {
        if (gameId == null) {
            return false;
        }
        return sessions.remove(gameId) != null;
    }

    @Override
    public void clear() {
        sessions.clear();
    }
}