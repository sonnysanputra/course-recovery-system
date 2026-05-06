package com.crs.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IdGeneratorTest {

    @Test
    void monotonicSequence() {
        IdGenerator gen = new IdGenerator("U", 3, 0);
        assertEquals("U001", gen.next());
        assertEquals("U002", gen.next());
        assertEquals("U003", gen.next());
    }

    @Test
    void respectsStartingValue() {
        IdGenerator gen = new IdGenerator("S", 4, 99);
        assertEquals("S0100", gen.next());
    }

    @Test
    void resetWorks() {
        IdGenerator gen = new IdGenerator("R", 2, 0);
        gen.next(); gen.next();
        gen.resetTo(50);
        assertEquals("R51", gen.next());
    }

    @Test
    void rejectsBadConfig() {
        assertThrows(IllegalArgumentException.class, () -> new IdGenerator("", 3, 0));
        assertThrows(IllegalArgumentException.class, () -> new IdGenerator("X", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new IdGenerator("X", 10, 0));
    }
}
