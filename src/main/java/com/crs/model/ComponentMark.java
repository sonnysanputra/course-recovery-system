package com.crs.model;

import java.util.Objects;

/**
 * A single mark a student earned on a specific assessment component.
 *
 * <p>Identity is (studentId, courseCode, componentName). The {@code passed}
 * flag is derived once at construction from {@code marksObtained / totalMarks ≥ 50%}
 * — the assignment doesn't define a per-component pass mark, so 50% is a
 * defensible default; if your institution differs, change {@link #PASS_FRACTION}.
 */
public final class ComponentMark {

    /** Per-component pass threshold, expressed as a fraction of total marks. */
    public static final double PASS_FRACTION = 0.50;

    private final String studentId;
    private final String courseCode;
    private final String componentName;
    private final double marksObtained;
    private final int totalMarks;
    private final boolean passed;

    public ComponentMark(String studentId, String courseCode, String componentName,
                         double marksObtained, int totalMarks) {
        this.studentId     = User.requireNonBlank(studentId,     "studentId");
        this.courseCode    = User.requireNonBlank(courseCode,    "courseCode");
        this.componentName = User.requireNonBlank(componentName, "componentName");

        if (totalMarks <= 0) {
            throw new IllegalArgumentException("totalMarks must be positive, got " + totalMarks);
        }
        if (marksObtained < 0 || marksObtained > totalMarks) {
            throw new IllegalArgumentException(
                    "marksObtained must be in [0, " + totalMarks + "], got " + marksObtained);
        }
        this.marksObtained = marksObtained;
        this.totalMarks    = totalMarks;
        this.passed        = marksObtained / totalMarks >= PASS_FRACTION;
    }

    public String studentId()    { return studentId; }
    public String courseCode()   { return courseCode; }
    public String componentName(){ return componentName; }
    public double marksObtained(){ return marksObtained; }
    public int totalMarks()      { return totalMarks; }
    public boolean isPassed()    { return passed; }
    public boolean isFailed()    { return !passed; }

    /** @return percentage out of 100. */
    public double percentage() {
        return 100.0 * marksObtained / totalMarks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentMark other)) return false;
        return studentId.equals(other.studentId)
                && courseCode.equals(other.courseCode)
                && componentName.equals(other.componentName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, courseCode, componentName);
    }

    @Override
    public String toString() {
        return "%s/%s/%s = %.2f/%d (%s)".formatted(
                studentId, courseCode, componentName, marksObtained, totalMarks,
                passed ? "PASS" : "FAIL");
    }
}
