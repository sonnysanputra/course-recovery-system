package com.crs.service;

import com.crs.model.Course;
import com.crs.model.Enrolment;
import com.crs.model.Student;
import com.crs.model.enums.EnrolmentStatus;
import com.crs.model.enums.Grade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EligibilityServiceTest {

    private TestSupport ctx;

    @BeforeEach
    void setUp() throws IOException {
        ctx = new TestSupport();
    }

    @Test
    void cgpaIsCreditWeighted() {
        // Brief's worked example:
        //   Course 1: A (4.0) × 3 credits = 12
        //   Course 2: B (3.0) × 4 credits = 12
        //   Course 3: C (2.0) × 2 credits = 4
        //   Total = 28 / 9 = 3.11
        ctx.studentRepo.save(new Student("S001", "Alex", "Tan", "BCS", 2, "alex@u.edu"));
        ctx.courseRepo.save(new Course("C1", "Course 1", 3, 1, "Inst", 30));
        ctx.courseRepo.save(new Course("C2", "Course 2", 4, 1, "Inst", 30));
        ctx.courseRepo.save(new Course("C3", "Course 3", 2, 1, "Inst", 30));

        ctx.enrolmentRepo.save(new Enrolment("S001", "C1", 1, EnrolmentStatus.PASSED, Grade.A));
        ctx.enrolmentRepo.save(new Enrolment("S001", "C2", 1, EnrolmentStatus.PASSED, Grade.B));
        ctx.enrolmentRepo.save(new Enrolment("S001", "C3", 1, EnrolmentStatus.PASSED, Grade.C));

        EligibilityService.EligibilityReport report = ctx.eligibility.reportFor("S001");
        assertEquals(3.11, report.cgpa(), 0.01);
        assertTrue(report.eligible());
        assertEquals(0, report.failedCourseCount());
    }

    @Test
    void belowCgpaThresholdIsIneligible() {
        ctx.studentRepo.save(new Student("S001", "Alex", "Tan", "BCS", 2, "alex@u.edu"));
        ctx.courseRepo.save(new Course("C1", "Course 1", 3, 1, "Inst", 30));

        ctx.enrolmentRepo.save(new Enrolment("S001", "C1", 1, EnrolmentStatus.FAILED, Grade.D));

        var report = ctx.eligibility.reportFor("S001");
        assertFalse(report.eligible());
        assertTrue(report.reason().contains("CGPA"));
    }

    @Test
    void moreThanThreeFailedCoursesIsIneligibleEvenWithDecentCgpa() {
        ctx.studentRepo.save(new Student("S001", "Alex", "Tan", "BCS", 2, "alex@u.edu"));
        // 4 fails (D = 1.0), and 4 strong passes (A = 4.0) — average ~2.5 so CGPA passes
        for (int i = 1; i <= 4; i++) {
            ctx.courseRepo.save(new Course("F" + i, "Failed " + i, 3, 1, "Inst", 30));
            ctx.enrolmentRepo.save(new Enrolment("S001", "F" + i, 1, EnrolmentStatus.FAILED, Grade.D));
        }
        for (int i = 1; i <= 4; i++) {
            ctx.courseRepo.save(new Course("P" + i, "Passed " + i, 3, 1, "Inst", 30));
            ctx.enrolmentRepo.save(new Enrolment("S001", "P" + i, 1, EnrolmentStatus.PASSED, Grade.A));
        }
        var report = ctx.eligibility.reportFor("S001");
        assertFalse(report.eligible(), "4 failed courses should make student ineligible");
        assertTrue(report.reason().contains("failed courses"));
    }

    @Test
    void onlyLatestAttemptCounts() {
        ctx.studentRepo.save(new Student("S001", "Alex", "Tan", "BCS", 2, "alex@u.edu"));
        ctx.courseRepo.save(new Course("C1", "Course 1", 3, 1, "Inst", 30));

        // Failed first, then re-took and passed → should count as a pass with a B+
        ctx.enrolmentRepo.save(new Enrolment("S001", "C1", 1, EnrolmentStatus.FAILED, Grade.F));
        ctx.enrolmentRepo.save(new Enrolment("S001", "C1", 2, EnrolmentStatus.PASSED, Grade.B_PLUS));

        var report = ctx.eligibility.reportFor("S001");
        assertEquals(0, report.failedCourseCount());
        assertEquals(3.3, report.cgpa(), 0.01);
        assertTrue(report.eligible());
    }
}
