package com.alexu.cse223.labyrinth.domain.strategy;

import java.util.Collection;

/**
 * Thrown when a level name is not registered. The REST layer should report it as 400
 * (the client sent a level that does not exist).
 */
public class UnknownLevelException extends IllegalArgumentException {

    /**
     * Creates the exception.
     *
     * @param level the name that was asked for
     * @param known the names that are registered, shown in the message
     */
    public UnknownLevelException(String level, Collection<String> known) {
        super("Unknown level '" + level + "'. Known levels: " + known);
    }
}
