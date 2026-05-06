package com.crs.model;

import java.util.Objects;

/**
 * A course offered by the institution. Identified by {@code courseCode}
 * (e.g. {@code CS201}). Credit hours feed directly into the credit-hour CGPA
 * calculation in {@link com.crs.service.EligibilityService}.
 */
public final class Course {

    private final String courseCode;
    private String title;
    private int creditHours;
    private int semester;
    private String instructor;
    private int capacity;

    public Course(String courseCode, String title, int creditHours,
                  int semester, String instructor, int capacity) {
        this.courseCode  = User.requireNonBlank(courseCode, "courseCode");
        this.title       = User.requireNonBlank(title,      "title");
        this.creditHours = requirePositive(creditHours,     "creditHours");
        this.semester    = requirePositive(semester,        "semester");
        this.instructor  = User.requireNonBlank(instructor, "instructor");
        this.capacity    = requirePositive(capacity,        "capacity");
    }

    public String courseCode() { return courseCode; }
    public String title()      { return title; }
    public int creditHours()   { return creditHours; }
    public int semester()      { return semester; }
    public String instructor() { return instructor; }
    public int capacity()      { return capacity; }

    public void rename(String title)               { this.title = User.requireNonBlank(title, "title"); }
    public void reassignInstructor(String instr)   { this.instructor = User.requireNonBlank(instr, "instructor"); }
    public void resize(int newCapacity)            { this.capacity = requirePositive(newCapacity, "capacity"); }

    private static int requirePositive(int value, String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive, got " + value);
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course other)) return false;
        return courseCode.equals(other.courseCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseCode);
    }

    @Override
    public String toString() {
        return "%s — %s (%d credit-hours)".formatted(courseCode, title, creditHours);
    }
}
