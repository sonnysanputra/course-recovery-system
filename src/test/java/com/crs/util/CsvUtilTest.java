package com.crs.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Round-trip tests for {@link CsvUtil}. The original project's hand-rolled
 * CSV split-on-comma broke on names like {@code "Doe, John"} — these tests
 * pin down the cases that matter.
 */
class CsvUtilTest {

    @Test
    void plainFieldsRoundTrip() {
        String line = CsvUtil.encode("a", "b", "c");
        assertEquals("a,b,c", line);
        assertEquals(List.of("a", "b", "c"), CsvUtil.decode(line));
    }

    @Test
    void embeddedCommaIsQuoted() {
        String line = CsvUtil.encode("Doe, John", "B+");
        assertTrue(line.startsWith("\"Doe, John\""));
        assertEquals(List.of("Doe, John", "B+"), CsvUtil.decode(line));
    }

    @Test
    void embeddedQuoteIsEscaped() {
        String line = CsvUtil.encode("She said \"hi\"", "ok");
        assertEquals(List.of("She said \"hi\"", "ok"), CsvUtil.decode(line));
    }

    @Test
    void embeddedNewlineIsQuoted() {
        String line = CsvUtil.encode("line1\nline2", "ok");
        assertEquals(List.of("line1\nline2", "ok"), CsvUtil.decode(line));
    }

    @Test
    void emptyFieldsArePreserved() {
        String line = CsvUtil.encode("", "x", "");
        assertEquals(List.of("", "x", ""), CsvUtil.decode(line));
    }

    @Test
    void nullFieldsBecomeEmpty() {
        // Null is treated as empty so we never crash on a missing optional column.
        String line = CsvUtil.encode("a", null, "c");
        assertEquals(List.of("a", "", "c"), CsvUtil.decode(line));
    }

    @Test
    void decodeEmptyReturnsSingleEmpty() {
        // The convention "one empty cell" is consistent with most CSV libs.
        assertEquals(List.of(""), CsvUtil.decode(""));
    }
}
