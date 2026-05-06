package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.model.Course;
import com.crs.model.Enrolment;
import com.crs.model.Student;
import com.crs.model.enums.Grade;
import com.crs.repository.CourseRepository;
import com.crs.repository.EnrolmentRepository;
import com.crs.repository.StudentRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Eligibility checks for progression to the next level of study.
 *
 * <p>Per the assignment brief:
 * <ul>
 *   <li>CGPA ≥ 2.0 required.</li>
 *   <li>No more than 3 failed courses.</li>
 * </ul>
 *
 * <p>CGPA is the standard credit-hour-weighted formula:
 * <pre>
 *   CGPA = sum(grade_point_i × credit_hours_i) / sum(credit_hours_i)
 * </pre>
 *
 * <p>Only the <b>latest attempt</b> for each (student, course) pair is counted —
 * a passed retake replaces an earlier fail.
 */
public class EligibilityService {

    public static final double CGPA_THRESHOLD = 2.0;
    public static final int MAX_FAILED_COURSES = 3;

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrolmentRepository enrolments;

    public EligibilityService(StudentRepository students,
                              CourseRepository courses,
                              EnrolmentRepository enrolments) {
        this.students   = students;
        this.courses    = courses;
        this.enrolments = enrolments;
    }

    /** A snapshot of one student's progression eligibility. */
    public record EligibilityReport(
            Student student,
            double cgpa,
            int totalCreditHours,
            int failedCourseCount,
            boolean eligible,
            String reason) {
    }

    public EligibilityReport reportFor(String studentId) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));

        Map<String, Course> coursesByCode = courses.findAll().stream()
                .collect(Collectors.toMap(Course::courseCode, c -> c));

        // Use only the latest attempt per course
        Map<String, Enrolment> latest = enrolments.findByStudent(studentId).stream()
                .collect(Collectors.toMap(
                        Enrolment::courseCode,
                        e -> e,
                        (a, b) -> a.attemptNumber() >= b.attemptNumber() ? a : b));

        double weightedSum = 0.0;
        int totalCredits = 0;
        int failed = 0;

        for (Enrolment e : latest.values()) {
            Course course = coursesByCode.get(e.courseCode());
            if (course == null) continue;       // skip orphan enrolment records
            if (e.finalGrade().isEmpty()) continue;     // ignore IN_PROGRESS / WITHDRAWN

            Grade grade = e.finalGrade().get();
            int credits = course.creditHours();
            weightedSum += grade.gradePoint() * credits;
            totalCredits += credits;
            if (e.isFailed()) failed++;
        }

        double cgpa = totalCredits == 0 ? 0.0 : weightedSum / totalCredits;

        boolean cgpaOk = cgpa >= CGPA_THRESHOLD;
        boolean failsOk = failed <= MAX_FAILED_COURSES;
        boolean eligible = cgpaOk && failsOk;

        java.util.List<String> reasons = new java.util.ArrayList<>(2);
        if (!cgpaOk)  reasons.add("CGPA " + fmt(cgpa) + " < " + CGPA_THRESHOLD);
        if (!failsOk) reasons.add(failed + " failed courses (max " + MAX_FAILED_COURSES + ")");
        String reason = eligible
                ? "Meets all progression criteria"
                : String.join("; ", reasons);

        return new EligibilityReport(student, round2(cgpa), totalCredits, failed, eligible, reason);
    }

    /** Bulk: run eligibility for every student. Useful for the "list ineligible students" view. */
    public List<EligibilityReport> reportForAll() {
        return students.findAll().stream()
                .map(s -> reportFor(s.studentId()))
                .toList();
    }

    /** Just the ineligible ones — exact answer to the brief's first eligibility bullet. */
    public List<EligibilityReport> ineligibleStudents() {
        return reportForAll().stream()
                .filter(r -> !r.eligible())
                .toList();
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static String fmt(double v) {
        return String.format("%.2f", v);
    }
}
