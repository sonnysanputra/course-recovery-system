package com.crs.model;

import java.util.Objects;

/**
 * An assessment component within a course (e.g. "Midterm Exam", "Assignment 1").
 *
 * <p>Why "AssessmentComponent" instead of just "Component"? — to avoid the obvious
 * clash with {@link java.awt.Component} once we get into the Swing UI layer.
 *
 * <p>Identity is the composite of (courseCode, name): two components belong to
 * the same course iff they share the course code, and within one course the name
 * is unique.
 */
public final class AssessmentComponent {

    private final String courseCode;
    private final String name;
    private double weightPercent;
    private int totalMarks;
    private String description;

    public AssessmentComponent(String courseCode, String name,
                               double weightPercent, int totalMarks,
                               String description) {
        this.courseCode    = User.requireNonBlank(courseCode, "courseCode");
        this.name          = User.requireNonBlank(name,       "name");
        this.weightPercent = requireWeight(weightPercent);
        this.totalMarks    = requirePositive(totalMarks,      "totalMarks");
        this.description   = description == null ? "" : description.trim();
    }

    public String courseCode()    { return courseCode; }
    public String name()          { return name; }
    public double weightPercent() { return weightPercent; }
    public int totalMarks()       { return totalMarks; }
    public String description()   { return description; }

    public void reweight(double weightPercent) { this.weightPercent = requireWeight(weightPercent); }
    public void retotal(int totalMarks)        { this.totalMarks = requirePositive(totalMarks, "totalMarks"); }
    public void describe(String description)   { this.description = description == null ? "" : description.trim(); }

    private static double requireWeight(double w) {
        if (w < 0 || w > 100) {
            throw new IllegalArgumentException("weightPercent must be in [0, 100], got " + w);
        }
        return w;
    }

    private static int requirePositive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive, got " + value);
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssessmentComponent other)) return false;
        return courseCode.equals(other.courseCode) && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode, name);
    }

    @Override
    public String toString() {
        return "%s/%s (%.1f%%, /%d)".formatted(courseCode, name, weightPercent, totalMarks);
    }
}
