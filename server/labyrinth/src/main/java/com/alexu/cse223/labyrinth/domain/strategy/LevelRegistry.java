package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Maps a level name to its {@link LevelProfile}. The registry is the only place that knows which
 * levels exist, so adding a fourth level means one new strategy class plus one
 * {@link #register(LevelProfile)} line; no existing class changes.
 */
public class LevelRegistry {

    private final Map<String, LevelProfile> profiles = new LinkedHashMap<>();

    /**
     * Creates a registry that already holds EASY, MEDIUM and HARD.
     *
     * @return a registry filled by {@link DefaultLevels#registerAll(LevelRegistry)}
     */
    public static LevelRegistry withDefaults() {
        LevelRegistry registry = new LevelRegistry();
        DefaultLevels.registerAll(registry);
        return registry;
    }

    /**
     * Adds a level.
     *
     * @param profile the level to add
     * @return this registry, so calls can be chained
     * @throws IllegalArgumentException if a level with the same name is already registered
     */
    public LevelRegistry register(LevelProfile profile) {
        if (profiles.containsKey(profile.id())) {
            throw new IllegalArgumentException("Level " + profile.id() + " is already registered");
        }
        profiles.put(profile.id(), profile);
        return this;
    }

    /**
     * Looks a level up. The name is case-insensitive.
     *
     * @param level the level name, for example "hard"
     * @return the registered profile
     * @throws UnknownLevelException if no such level is registered
     */
    public LevelProfile profile(String level) {
        LevelProfile profile = level == null ? null : profiles.get(level.trim().toUpperCase(Locale.ROOT));
        if (profile == null) {
            throw new UnknownLevelException(level, profiles.keySet());
        }
        return profile;
    }

    /**
     * Builds the movement strategy of a level.
     *
     * @param level the level name (case-insensitive)
     * @return a new strategy instance
     * @throws UnknownLevelException if no such level is registered
     */
    public EnemyMovementStrategy strategyFor(String level) {
        return profile(level).newStrategy();
    }

    /**
     * Lists the registered level names in registration order.
     *
     * @return the names, for example [EASY, MEDIUM, HARD]
     */
    public List<String> levels() {
        return new ArrayList<>(profiles.keySet());
    }
}
