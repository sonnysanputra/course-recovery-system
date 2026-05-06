package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.Enrolment;
import com.crs.model.enums.EnrolmentStatus;
import com.crs.model.enums.Grade;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * CSV row schema: {@code studentId, courseCode, attemptNumber, status, finalGrade}
 *
 * <p>{@code finalGrade} is empty for non-completed enrolments. Composite key is
 * (studentId, courseCode, attemptNumber) — represented as a single string for
 * compatibility with the generic Repository contract.
 */
public class EnrolmentRepository extends CsvRepository<Enrolment, String> {

    public EnrolmentRepository(Path dataDirectory) {
        super(dataDirectory, "enrolments.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("studentId", "courseCode", "attemptNumber", "status", "finalGrade");
    }

    @Override
    protected List<String> encode(Enrolment e) {
        return List.of(
                e.studentId(),
                e.courseCode(),
                Integer.toString(e.attemptNumber()),
                e.status().name(),
                e.finalGrade().map(Grade::label).orElse("")
        );
    }

    @Override
    protected Enrolment decode(List<String> f) {
        if (f.size() != 5) {
            throw new DataAccessException("Expected 5 columns for Enrolment, got " + f.size());
        }
        Grade grade = f.get(4).isBlank() ? null : Grade.fromLabel(f.get(4));
        return new Enrolment(
                f.get(0), f.get(1),
                Integer.parseInt(f.get(2)),
                EnrolmentStatus.valueOf(f.get(3)),
                grade);
    }

    @Override
    protected String keyOf(Enrolment e) {
        return e.studentId() + "|" + e.courseCode() + "|" + e.attemptNumber();
    }

    /** All enrolments for one student. */
    public List<Enrolment> findByStudent(String studentId) {
        return findAll().stream()
                .filter(e -> e.studentId().equalsIgnoreCase(studentId))
                .toList();
    }

    /** Latest attempt for one (student, course). */
    public Optional<Enrolment> findLatestAttempt(String studentId, String courseCode) {
        return findAll().stream()
                .filter(e -> e.studentId().equalsIgnoreCase(studentId)
                          && e.courseCode().equalsIgnoreCase(courseCode))
                .max((a, b) -> Integer.compare(a.attemptNumber(), b.attemptNumber()));
    }
}
