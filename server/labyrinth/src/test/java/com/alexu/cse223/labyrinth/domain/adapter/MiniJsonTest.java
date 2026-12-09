package com.alexu.cse223.labyrinth.domain.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonTest {

    @Test
    void parsesNestedObjectsAndArrays() {
        Object value = MiniJson.parse(" { \"a\": [1, 2.5, -3e2], \"b\": {\"c\": \"x\"}, \"d\": [] , \"e\": {} } ");
        Map<?, ?> map = (Map<?, ?>) value;
        assertEquals(List.of(1.0, 2.5, -300.0), map.get("a"));
        assertEquals("x", ((Map<?, ?>) map.get("b")).get("c"));
        assertEquals(List.of(), map.get("d"));
        assertEquals(Map.of(), map.get("e"));
    }

    @Test
    void parsesLiterals() {
        Map<?, ?> map = (Map<?, ?>) MiniJson.parse("{\"t\": true, \"f\": false, \"n\": null}");
        assertEquals(Boolean.TRUE, map.get("t"));
        assertEquals(Boolean.FALSE, map.get("f"));
        assertNull(map.get("n"));
        assertTrue(map.containsKey("n"));
    }

    @Test
    void parsesStringEscapes() {
        assertEquals("a\"b\\c/d\ne\tf\rg\bh\fi A", MiniJson.parse("\"a\\\"b\\\\c\\/d\\ne\\tf\\rg\\bh\\fi \\u0041\""));
    }

    @Test
    void parsesATopLevelScalar() {
        assertEquals(7.0, MiniJson.parse("7"));
        assertEquals("hi", MiniJson.parse("\"hi\""));
    }

    @Test
    void rejectsMalformedJson() {
        for (String bad : new String[] {"", "{", "[1,", "{\"a\" 1}", "{\"a\": }", "{1: 2}", "[1 2]", "\"abc",
                "tru", "nul", "-", "1.2.3", "{\"a\":1} x", "\"\\q\"", "\"\\u12\"", "\"\\uZZZZ\"", "\"abc\\"}) {
            assertThrows(IllegalArgumentException.class, () -> MiniJson.parse(bad), "should reject: " + bad);
        }
    }

    @Test
    void errorMessagesSaySomethingUseful() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> MiniJson.parse("[1, ?]"));
        assertTrue(e.getMessage().contains("position"));
    }
}
