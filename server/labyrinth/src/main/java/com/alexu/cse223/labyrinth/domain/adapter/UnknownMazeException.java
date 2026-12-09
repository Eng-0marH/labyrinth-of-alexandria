package com.alexu.cse223.labyrinth.domain.adapter;

import java.util.Collection;

/**
 * Thrown when a maze id is not in the catalogue. The REST layer should report it as 404.
 */
public class UnknownMazeException extends RuntimeException {

    /**
     * Creates the exception.
     *
     * @param id    the id that was asked for
     * @param known the ids that exist, shown in the message
     */
    public UnknownMazeException(String id, Collection<String> known) {
        super("Unknown maze '" + id + "'. Known mazes: " + known);
    }
}
