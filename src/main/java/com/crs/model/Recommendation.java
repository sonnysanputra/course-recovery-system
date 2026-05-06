package com.crs.model;

import java.util.Objects;

/**
 * A recommendation entered by an Officer/Admin to support a student's recovery
 * of a specific course (e.g. "Practise weekly past-year papers").
 *
 * <p>Identity is the synthetic {@code recommendationId}.
 */
public final class Recommendation {

    private final String recommendationId;
    private final String studentId;
    private final String courseCode;
    private String focusArea;
    private String description;
    private boolean active;

    public Recommendation(String recommendationId, String studentId, String courseCode,
                          String focusArea, String description) {
        this.recommendationId = User.requireNonBlank(recommendationId, "recommendationId");
        this.studentId        = User.requireNonBlank(studentId,        "studentId");
        this.courseCode       = User.requireNonBlank(courseCode,       "courseCode");
        this.focusArea        = User.requireNonBlank(focusArea,        "focusArea");
        this.description      = User.requireNonBlank(description,      "description");
        this.active           = true;
    }

    public String recommendationId() { return recommendationId; }
    public String studentId()        { return studentId; }
    public String courseCode()       { return courseCode; }
    public String focusArea()        { return focusArea; }
    public String description()      { return description; }
    public boolean isActive()        { return active; }

    public void retarget(String focusArea, String description) {
        this.focusArea   = User.requireNonBlank(focusArea,   "focusArea");
        this.description = User.requireNonBlank(description, "description");
    }

    public void retire()  { this.active = false; }
    public void revive()  { this.active = true; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recommendation other)) return false;
        return recommendationId.equals(other.recommendationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recommendationId);
    }

    @Override
    public String toString() {
        return "%s — %s/%s — %s".formatted(recommendationId, studentId, courseCode, focusArea);
    }
}
