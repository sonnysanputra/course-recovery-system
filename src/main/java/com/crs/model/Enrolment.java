package com.crs.model;

import com.crs.model.enums.EnrolmentStatus;
import com.crs.model.enums.Grade;

import java.util.Objects;
import java.util.Optional;

/**
 * A student's enrolment in a single course in a single attempt.
 *
 * <p>The Course Retrieval Policy from the assignment is enforced here:
 * <ul>
 *   <li>Three attempt opportunities only.</li>
 *   <li>Attempt 2 covers only the failed component(s).</li>
 *   <li>Attempt 3 requires re-doing all components.</li>
 * </ul>
 * The {@code attemptNumber} field tells you which attempt this record represents.
 *
 * <p>Identity is the triple (studentId, courseCode, attemptNumber).
 */
public final class Enrolment {

    /** Maximum attempts allowed per the Course Retrieval Policy. */
    public static final int MAX_ATTEMPTS = 3;

    private final String studentId;
    private final String courseCode;
    private final int attemptNumber;
    private EnrolmentStatus status;
    private Grade finalGrade;       // null until the course is completed

    public Enrolment(String studentId, String courseCode, int attemptNumber,
                     EnrolmentStatus status, Grade finalGrade) {
        this.studentId     = User.requireNonBlank(studentId,  "studentId");
        this.courseCode    = User.requireNonBlank(courseCode, "courseCode");
        this.attemptNumber = requireAttemptInRange(attemptNumber);
        this.status        = Objects.requireNonNull(status, "status");
        this.finalGrade    = finalGrade;
        validateGradeForStatus();
    }

    /** Convenience for a brand-new active enrolment (attempt 1, in progress, no grade yet). */
    public static Enrolment startFirstAttempt(String studentId, String courseCode) {
        return new Enrolment(studentId, courseCode, 1, EnrolmentStatus.IN_PROGRESS, null);
    }

    public String studentId()           { return studentId; }
    public String courseCode()          { return courseCode; }
    public int attemptNumber()          { return attemptNumber; }
    public EnrolmentStatus status()     { return status; }
    public Optional<Grade> finalGrade() { return Optional.ofNullable(finalGrade); }

    /** Has the student passed this enrolment? */
    public boolean isPassed() {
        return status == EnrolmentStatus.PASSED;
    }

    /** Has the student failed this enrolment? */
    public boolean isFailed() {
        return status == EnrolmentStatus.FAILED;
    }

    /** Mark this enrolment as completed with a final grade — derives PASSED/FAILED automatically. */
    public void complete(Grade finalGrade) {
        Objects.requireNonNull(finalGrade, "finalGrade");
        this.finalGrade = finalGrade;
        this.status     = finalGrade.isPass() ? EnrolmentStatus.PASSED : EnrolmentStatus.FAILED;
    }

    public void withdraw() {
        if (status != EnrolmentStatus.IN_PROGRESS) {
            throw new IllegalStateException("can only withdraw an IN_PROGRESS enrolment");
        }
        this.status = EnrolmentStatus.WITHDRAWN;
        this.finalGrade = null;
    }

    private static int requireAttemptInRange(int attempt) {
        if (attempt < 1 || attempt > MAX_ATTEMPTS) {
            throw new IllegalArgumentException(
                    "attemptNumber must be 1.." + MAX_ATTEMPTS + ", got " + attempt);
        }
        return attempt;
    }

    private void validateGradeForStatus() {
        boolean completed = status == EnrolmentStatus.PASSED || status == EnrolmentStatus.FAILED;
        if (completed && finalGrade == null) {
            throw new IllegalArgumentException(
                    "completed enrolment (" + status + ") must have a final grade");
        }
        if (!completed && finalGrade != null) {
            throw new IllegalArgumentException(
                    "non-completed enrolment (" + status + ") must not have a final grade");
        }
        if (status == EnrolmentStatus.PASSED && finalGrade.isFail()) {
            throw new IllegalArgumentException("PASSED enrolment cannot carry a failing grade");
        }
        if (status == EnrolmentStatus.FAILED && finalGrade.isPass()) {
            throw new IllegalArgumentException("FAILED enrolment cannot carry a passing grade");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrolment other)) return false;
        return attemptNumber == other.attemptNumber
                && studentId.equals(other.studentId)
                && courseCode.equals(other.courseCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseCode, attemptNumber);
    }

    @Override
    public String toString() {
        return "%s/%s (attempt %d, %s%s)".formatted(
                studentId, courseCode, attemptNumber, status,
                finalGrade == null ? "" : ", grade=" + finalGrade.label());
    }
}
