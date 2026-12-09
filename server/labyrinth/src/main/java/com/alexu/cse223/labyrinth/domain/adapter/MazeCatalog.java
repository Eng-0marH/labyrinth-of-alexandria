package com.alexu.cse223.labyrinth.domain.adapter;

import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The mazes the game can offer, loadable by id. Each entry is a {@link MazeSource}, so mazes in
 * different formats sit side by side. Adding a maze is one resource file plus one
 * {@link #register} line in {@link #shipped()}.
 */
public class MazeCatalog {

    /**
     * What the API lists for each maze.
     *
     * @param id   the id used to start a game
     * @param name a readable name for the start screen
     */
    public record MazeInfo(String id, String name) {
    }

    private record Entry(MazeInfo info, MazeSource source) {
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    /**
     * Builds the catalogue of mazes that ship with the game: {@code catacombs} and
     * {@code pharos} (JSON), {@code serapeum} (legacy text).
     *
     * @return a catalogue holding the three shipped mazes
     * @throws IllegalArgumentException if a shipped resource file is missing
     */
    public static MazeCatalog shipped() {
        return new MazeCatalog()
                .register("catacombs", "Catacombs of Kom El-Shoqafa", JsonMazeSource.fromResource("mazes/catacombs.json"))
                .register("serapeum", "The Serapeum", LegacyTextMazeAdapter.fromResource("mazes/serapeum.txt"))
                .register("pharos", "Under the Pharos", JsonMazeSource.fromResource("mazes/pharos.json"));
    }

    /**
     * Adds a maze to the catalogue.
     *
     * @param id     the id used to load it
     * @param name   a readable name
     * @param source where the maze comes from
     * @return this catalogue, so calls can be chained
     * @throws IllegalArgumentException if the id is already taken
     */
    public MazeCatalog register(String id, String name, MazeSource source) {
        if (entries.containsKey(id)) {
            throw new IllegalArgumentException("Maze id '" + id + "' is already registered");
        }
        entries.put(id, new Entry(new MazeInfo(id, name), source));
        return this;
    }

    /**
     * Lists the available mazes in registration order.
     *
     * @return one {@link MazeInfo} per maze
     */
    public List<MazeInfo> list() {
        List<MazeInfo> result = new ArrayList<>();
        for (Entry entry : entries.values()) {
            result.add(entry.info());
        }
        return result;
    }

    /**
     * Tells whether an id exists.
     *
     * @param id the maze id
     * @return true if the catalogue has a maze with this id
     */
    public boolean contains(String id) {
        return entries.containsKey(id);
    }

    /**
     * Loads a maze by id. The maze is read and validated again on every call.
     *
     * @param id the maze id
     * @return a valid maze
     * @throws UnknownMazeException if no maze has this id
     * @throws com.alexu.cse223.labyrinth.domain.creation.InvalidMazeException if the maze data is broken
     */
    public Maze load(String id) {
        Entry entry = entries.get(id);
        if (entry == null) {
            throw new UnknownMazeException(id, entries.keySet());
        }
        return entry.source().load();
    }
}
