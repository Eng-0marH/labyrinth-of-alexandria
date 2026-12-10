package com.alexu.cse223.labyrinth.domain.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observer that records every {@link GameEvent} published during a game session.
 * Keeps both the full history and a buffer of events from the most recent turn.
 */
public class GameEventLog implements GameEventListener {

    private final List<GameEvent> history = new ArrayList<>();
    private final List<GameEvent> recentEvents = new ArrayList<>();

    /**
     * Records an incoming domain event.
     *
     * @param event the event published by the game engine
     */
    @Override
    public void onEvent(GameEvent event) {
        history.add(event);
        recentEvents.add(event);
    }

    /**
     * Returns an unmodifiable view of all events recorded since the game started.
     *
     * @return full event history in chronological order
     */
    public List<GameEvent> history() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Returns all events recorded since the last call to this method and clears the recent buffer.
     *
     * @return list of events from the latest turn
     */
    public List<GameEvent> drainRecentEvents() {
        List<GameEvent> copy = List.copyOf(recentEvents);
        recentEvents.clear();
        return copy;
    }
}