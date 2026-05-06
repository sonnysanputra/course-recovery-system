package com.crs.model;

import java.util.Objects;

/**
 * A week-by-week task in a student's recovery plan for a specific course.
 *
 * <p>Mirrors the example in the assignment brief:
 * <pre>
 *   Course        | Study Week | Task
 *   --------------|------------|----------------------------------
 *   OOP           | Week 1–2   | Review all lecture topics
 *   OOP           | Week 3     | Meeting with module lecturer
 *   OOP           | Week 4     | Take recovery exam
 * </pre>
 *
 * <p>Identity is the synthetic {@code milestoneId}.
 */
public final class Milestone {

    private final String milestoneId;
    private final String studentId;
    private final String courseCode;
    private int studyWeek;
    private String description;
    private String taskAction;
    private boolean completed;

    public Milestone(String milestoneId, String studentId, String courseCode,
                     int studyWeek, String description, String taskAction,
                     boolean completed) {
        this.milestoneId = User.requireNonBlank(milestoneId, "milestoneId");
        this.studentId   = User.requireNonBlank(studentId,   "studentId");
        this.courseCode  = User.requireNonBlank(courseCode,  "courseCode");
        this.studyWeek   = requirePositiveWeek(studyWeek);
        this.description = User.requireNonBlank(description, "description");
        this.taskAction  = User.requireNonBlank(taskAction,  "taskAction");
        this.completed   = completed;
    }

    public String milestoneId()  { return milestoneId; }
    public String studentId()    { return studentId; }
    public String courseCode()   { return courseCode; }
    public int studyWeek()       { return studyWeek; }
    public String description()  { return description; }
    public String taskAction()   { return taskAction; }
    public boolean isCompleted() { return completed; }

    public void reschedule(int studyWeek)         { this.studyWeek = requirePositiveWeek(studyWeek); }
    public void describe(String description)      { this.description = User.requireNonBlank(description, "description"); }
    public void retask(String taskAction)         { this.taskAction = User.requireNonBlank(taskAction, "taskAction"); }
    public void markComplete()                    { this.completed = true; }
    public void markIncomplete()                  { this.completed = false; }

    private static int requirePositiveWeek(int week) {
        if (week < 1 || week > 52) {
            throw new IllegalArgumentException("studyWeek must be 1..52, got " + week);
        }
        return week;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Milestone other)) return false;
        return milestoneId.equals(other.milestoneId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(milestoneId);
    }

    @Override
    public String toString() {
        return "%s — %s/%s — Week %d — %s".formatted(
                milestoneId, studentId, courseCode, studyWeek, description);
    }
}
