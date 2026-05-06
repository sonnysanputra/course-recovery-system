package com.crs.model;

import com.crs.model.enums.EnrolmentStatus;
import com.crs.model.enums.Grade;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnrolmentTest {

    @Test
    void rejectsAttemptOutOfRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrolment("S001", "C1", 0, EnrolmentStatus.IN_PROGRESS, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Enrolment("S001", "C1", 4, EnrolmentStatus.IN_PROGRESS, null));
    }

    @Test
    void inProgressMustNotHaveGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrolment("S001", "C1", 1, EnrolmentStatus.IN_PROGRESS, Grade.A));
    }

    @Test
    void completedMustHaveGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrolment("S001", "C1", 1, EnrolmentStatus.PASSED, null));
    }

    @Test
    void passedRequiresPassingGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new Enrolment("S001", "C1", 1, EnrolmentStatus.PASSED, Grade.F));
    }

    @Test
    void completeDerivesStatusFromGrade() {
        Enrolment e = Enrolment.startFirstAttempt("S001", "C1");
        e.complete(Grade.B_PLUS);
        assertTrue(e.isPassed());
        assertEquals(Grade.B_PLUS, e.finalGrade().orElseThrow());

        Enrolment e2 = Enrolment.startFirstAttempt("S002", "C1");
        e2.complete(Grade.F);
        assertTrue(e2.isFailed());
        assertFalse(e2.isPassed());
    }

    @Test
    void canOnlyWithdrawWhileInProgress() {
        Enrolment e = Enrolment.startFirstAttempt("S001", "C1");
        e.complete(Grade.A);
        assertThrows(IllegalStateException.class, e::withdraw);
    }
}
