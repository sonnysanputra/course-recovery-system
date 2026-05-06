package com.crs.model;

import com.crs.model.enums.Grade;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GradeTest {

    @Test
    void cIsThePassThreshold() {
        assertTrue(Grade.C.isPass());
        assertFalse(Grade.C_MINUS.isPass());
    }

    @Test
    void labelLookupCaseInsensitive() {
        assertEquals(Grade.A_MINUS, Grade.fromLabel("a-"));
        assertEquals(Grade.B_PLUS, Grade.fromLabel("B+"));
    }

    @Test
    void unknownLabelThrows() {
        assertThrows(IllegalArgumentException.class, () -> Grade.fromLabel("Z"));
    }

    @Test
    void gradePointsMatchScale() {
        assertEquals(4.0, Grade.A.gradePoint());
        assertEquals(0.0, Grade.F.gradePoint());
    }
}
