package com.alexu.cse223.labyrinth.api;

/**
 * JSON request body for {@code POST /api/games}.
 *
 * <p>Accepts either {@code mazeId} (spec) or {@code mazeName} (Angular client), and a level
 * name such as {@code "EASY"}. The name is matched case-insensitively by {@code LevelRegistry}.
 *
 * @param playerName optional display name for the player
 * @param mazeId     maze identifier (takes priority if provided)
 * @param mazeName   alias for {@code mazeId} used by the Angular client
 * @param level      difficulty level name (e.g. "EASY")
 * @param seed       optional random seed for deterministic replay
 */
public record StartGameRequest(
        String playerName,
        String mazeId,
        String mazeName,
        String level,
        Long seed
) {
    /**
     * Resolves the maze identifier from {@code mazeId} or {@code mazeName}.
     *
     * @return the chosen maze id, or {@code null} if neither was supplied
     */
    public String resolvedMazeId() {
        if (mazeId != null && !mazeId.isBlank()) {
            return mazeId;
        }
        return mazeName;
    }

    /**
     * Normalizes the level name: trims spaces and keeps {@code null} when no level was sent.
     * The registry is case-insensitive, so {@code "easy"} and {@code "EASY"} are the same level.
     *
     * @return the trimmed level name, or {@code null}
     */
    public String resolvedLevel() {
        return level == null ? null : level.trim();
    }
}