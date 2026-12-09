package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.alexu.cse223.labyrinth.domain.creation.MazeValidator;
import com.alexu.cse223.labyrinth.domain.model.Maze;
import java.util.List;
import org.junit.jupiter.api.Test;

class MazeCatalogTest {

    private final MazeCatalog catalog = MazeCatalog.shipped();

    @Test
    void shipsAtLeastTwoMazesInRegistrationOrder() {
        List<String> ids = catalog.list().stream().map(MazeCatalog.MazeInfo::id).toList();
        assertEquals(List.of("catacombs", "serapeum", "pharos"), ids);
        assertTrue(ids.size() >= 2);
        assertFalse(catalog.list().get(0).name().isBlank());
    }

    @Test
    void everyShippedMazeLoadsByIdAndIsValid() {
        for (MazeCatalog.MazeInfo info : catalog.list()) {
            Maze maze = catalog.load(info.id());
            assertEquals(List.of(), new MazeValidator().problems(maze), info.id());
        }
    }

    @Test
    void shippedMazesAreSeparateInstancesEachTime() {
        assertTrue(catalog.load("pharos") != catalog.load("pharos"));
    }

    @Test
    void unknownIdIsRejectedWithTheKnownIds() {
        UnknownMazeException e = assertThrows(UnknownMazeException.class, () -> catalog.load("atlantis"));
        assertTrue(e.getMessage().contains("atlantis"));
        assertTrue(e.getMessage().contains("catacombs"));
    }

    @Test
    void containsTellsWhetherAnIdExists() {
        assertTrue(catalog.contains("serapeum"));
        assertFalse(catalog.contains("atlantis"));
    }

    @Test
    void anyMazeSourceCanBeRegistered() {
        Maze pharos = catalog.load("pharos");
        MazeCatalog custom = new MazeCatalog().register("mine", "My maze", () -> pharos);
        assertEquals(List.of(new MazeCatalog.MazeInfo("mine", "My maze")), custom.list());
        assertTrue(custom.load("mine") == pharos);
    }

    @Test
    void duplicateIdsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> catalog.register("pharos", "again", () -> null));
    }
}
