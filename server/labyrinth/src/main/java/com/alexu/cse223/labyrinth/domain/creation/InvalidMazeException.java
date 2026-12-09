package com.alexu.cse223.labyrinth.domain.creation;

import java.util.List;

/**
 * Thrown when a maze breaks a rule of the game or a maze file cannot be understood.
 * It carries every problem found, not just the first one, so the author can fix them in one go.
 */
public class InvalidMazeException extends RuntimeException {

    private final List<String> problems;

    /**
     * Creates the exception from a list of problems.
     *
     * @param problems one human-readable sentence per problem, must not be empty
     */
    public InvalidMazeException(List<String> problems) {
        super("Invalid maze: " + String.join("; ", problems));
        this.problems = List.copyOf(problems);
    }

    /**
     * Creates the exception for a single problem.
     *
     * @param problem a human-readable sentence
     */
    public InvalidMazeException(String problem) {
        this(List.of(problem));
    }

    /**
     * Gives every problem that was found.
     *
     * @return an unmodifiable list of problem descriptions
     */
    public List<String> problems() {
        return problems;
    }
}
