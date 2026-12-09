package com.alexu.cse223.labyrinth.domain.adapter;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Reads a UTF-8 text resource from the classpath. */
final class ClasspathText {

    private ClasspathText() {
    }

    /**
     * Reads a whole resource.
     *
     * @param path the resource path without a leading slash, for example "mazes/pharos.json"
     * @return the file content
     * @throws IllegalArgumentException if the resource does not exist or cannot be read
     */
    static String read(String path) {
        try (InputStream in = ClasspathText.class.getResourceAsStream("/" + path)) {
            if (in == null) {
                throw new IllegalArgumentException("Maze resource not found on the classpath: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read maze resource " + path, e);
        }
    }
}
