package com.crs.service;

import com.crs.exception.ValidationException;
import com.crs.model.Course;
import com.crs.model.Enrolment;
import com.crs.model.Student;
import com.crs.model.enums.Grade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies the Course Retrieval Policy is enforced by the service. */
class EnrolmentServiceTest {

    private TestSupport ctx;

    @BeforeEach
    void setUp() throws IOException {
        ctx = new TestSupport();
        ctx.studentRepo.save(new Student("S001", "Alex", "Tan", "BCS", 2, "alex@u.edu"));
        ctx.courseRepo.save(new Course("OOP", "OO Programming", 3, 1, "Dr Hayat", 30));
    }

    @Test
    void firstAttemptCreatesInProgressEnrolment() {
        Enrolment e = ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        assertEquals(1, e.attemptNumber());
        assertTrue(e.status().name().equals("IN_PROGRESS"));
    }

    @Test
    void cannotEnrolWhileAlreadyInProgress() {
        ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        assertThrows(ValidationException.class,
                () -> ctx.enrolment.enrol(ctx.officer, "S001", "OOP"));
    }

    @Test
    void cannotEnrolAfterPassing() {
        Enrolment e = ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        ctx.enrolment.recordFinalGrade(ctx.officer, "S001", "OOP", e.attemptNumber(), Grade.A);
        assertThrows(ValidationException.class,
                () -> ctx.enrolment.enrol(ctx.officer, "S001", "OOP"));
    }

    @Test
    void canRetakeAfterFailing_upToThreeAttempts() {
        // Attempt 1
        Enrolment e1 = ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        ctx.enrolment.recordFinalGrade(ctx.officer, "S001", "OOP", e1.attemptNumber(), Grade.F);

        // Attempt 2
        Enrolment e2 = ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        assertEquals(2, e2.attemptNumber());
        ctx.enrolment.recordFinalGrade(ctx.officer, "S001", "OOP", e2.attemptNumber(), Grade.F);

        // Attempt 3 (last)
        Enrolment e3 = ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        assertEquals(3, e3.attemptNumber());
        ctx.enrolment.recordFinalGrade(ctx.officer, "S001", "OOP", e3.attemptNumber(), Grade.F);

        // Attempt 4 must be refused
        assertThrows(ValidationException.class,
                () -> ctx.enrolment.enrol(ctx.officer, "S001", "OOP"));
    }

    @Test
    void canEnrolForADifferentCourseIndependently() {
        ctx.courseRepo.save(new Course("DB", "Databases", 3, 1, "Dr Lee", 30));
        ctx.enrolment.enrol(ctx.officer, "S001", "OOP");
        Enrolment db = ctx.enrolment.enrol(ctx.officer, "S001", "DB");
        assertEquals(1, db.attemptNumber());   // Independent counter per course
    }
}
