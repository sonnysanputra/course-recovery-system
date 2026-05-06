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
 * Builds an academic performance report — domain object only.
 *
 * <p>{@link com.crs.service.PdfReportService} turns this into a PDF; the GUI
 * can render it as a table; tests can assert on it directly. Separating the
 * data shape from the presentation keeps each piece simple.
 */
public class ReportService {

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrolmentRepository enrolments;

    public ReportService(StudentRepository students,
                         CourseRepository courses,
                         EnrolmentRepository enrolments) {
        this.students   = students;
        this.courses    = courses;
        this.enrolments = enrolments;
    }

    public record ReportRow(String courseCode, String title, int creditHours,
                            String grade, double gradePoint) {}

    public record AcademicReport(
            Student student,
            int semester,
            List<ReportRow> rows,
            double cgpa,
            int totalCredits) {}

    /** Generate a per-semester academic report for one student. */
    public AcademicReport buildReport(String studentId, int semester) {
        Student student = students.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));

        Map<String, Course> coursesByCode = courses.findAll().stream()
                .collect(Collectors.toMap(Course::courseCode, c -> c));

        // Latest attempt per course in the requested semester
        List<Enrolment> relevant = enrolments.findByStudent(studentId).stream()
                .filter(e -> {
                    Course c = coursesByCode.get(e.courseCode());
                    return c != null && c.semester() == semester;
                })
                .filter(e -> e.finalGrade().isPresent())
                .collect(Collectors.toMap(
                        Enrolment::courseCode,
                        e -> e,
                        (a, b) -> a.attemptNumber() >= b.attemptNumber() ? a : b))
                .values().stream().toList();

        double weighted = 0;
        int credits = 0;
        List<ReportRow> rows = relevant.stream()
                .map(e -> {
                    Course c = coursesByCode.get(e.courseCode());
                    Grade g = e.finalGrade().get();
                    return new ReportRow(c.courseCode(), c.title(), c.creditHours(),
                            g.label(), g.gradePoint());
                })
                .toList();

        for (Enrolment e : relevant) {
            Course c = coursesByCode.get(e.courseCode());
            credits += c.creditHours();
            weighted += e.finalGrade().get().gradePoint() * c.creditHours();
        }
        double cgpa = credits == 0 ? 0.0 : Math.round((weighted / credits) * 100.0) / 100.0;

        return new AcademicReport(student, semester, rows, cgpa, credits);
    }
}
