package com.alexu.cse223.labyrinth.api;

/**
 * JSON request body for {@code POST /api/games}.
 *
 * <p>Accepts either {@code mazeId} (spec) or {@code mazeName} (Angular client), and either
 * a level name ({@code "EASY"}, {@code "MEDIUM"}, {@code "HARD"}) or a level number
 * ({@code 1}, {@code 2}, {@code 3}).
 *
 * @param playerName optional display name for the player
 * @param mazeId     maze identifier (takes priority if provided)
 * @param mazeName   alias for {@code mazeId} used by the Angular client
 * @param level      difficulty level name or number (e.g. "EASY" or "1")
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
     * Normalizes numeric levels from the Angular client ({@code "1" -> "EASY"},
     * {@code "2" -> "MEDIUM"}, {@code "3" -> "HARD"}) while passing named levels
     * straight through to {@code LevelRegistry}.
     *
     * @return normalized level identifier
     */
    public String resolvedLevel() {
        if (level == null) {
            return null;
        }
        return switch (level.trim()) {
            case "1" -> "EASY";
            case "2" -> "MEDIUM";
            case "3" -> "HARD";
            default -> level.trim();
        };
    }
}