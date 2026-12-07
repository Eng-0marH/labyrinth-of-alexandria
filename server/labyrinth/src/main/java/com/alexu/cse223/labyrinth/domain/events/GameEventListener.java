package com.alexu.cse223.labyrinth.domain.events;

/**
 * Anything that wants to be told what happens in a game, for example the HUD or an event log.
 * Temporary stand-in written by Role A; C owns the real interface.
 */
public interface GameEventListener {

    /**
     * Called by the engine every time something happens.
     *
     * @param event what happened
     */
    void onEvent(GameEvent event);
}
