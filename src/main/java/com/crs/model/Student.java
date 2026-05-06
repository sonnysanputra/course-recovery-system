package com.crs.model;

import java.util.Objects;

/**
 * A student enrolled at the institution. Students are the subject of the system —
 * they are managed by Admin/Officer users but do not log in themselves (consistent
 * with the assignment use case diagram).
 *
 * <p>Equality is by {@code studentId}. Other fields can change over time
 * (a student might switch programs or update their contact email) without
 * affecting identity.
 */
public final class Student {

    private final String studentId;
    private String firstName;
    private String lastName;
    private String programme;
    private int yearOfStudy;
    private String email;

    public Student(String studentId, String firstName, String lastName,
                   String programme, int yearOfStudy, String email) {
        this.studentId   = User.requireNonBlank(studentId,   "studentId");
        this.firstName   = User.requireNonBlank(firstName,   "firstName");
        this.lastName    = User.requireNonBlank(lastName,    "lastName");
        this.programme   = User.requireNonBlank(programme,   "programme");
        this.yearOfStudy = requirePositiveYear(yearOfStudy);
        this.email       = User.requireValidEmail(email);
    }

    public String studentId()  { return studentId; }
    public String firstName()  { return firstName; }
    public String lastName()   { return lastName; }
    public String fullName()   { return firstName + " " + lastName; }
    public String programme()  { return programme; }
    public int yearOfStudy()   { return yearOfStudy; }
    public String email()      { return email; }

    public void rename(String firstName, String lastName) {
        this.firstName = User.requireNonBlank(firstName, "firstName");
        this.lastName  = User.requireNonBlank(lastName,  "lastName");
    }

    public void changeProgramme(String programme) {
        this.programme = User.requireNonBlank(programme, "programme");
    }

    public void promoteToYear(int yearOfStudy) {
        this.yearOfStudy = requirePositiveYear(yearOfStudy);
    }

    public void changeEmail(String email) {
        this.email = User.requireValidEmail(email);
    }

    private static int requirePositiveYear(int year) {
        if (year < 1 || year > 6) {
            throw new IllegalArgumentException("year of study must be 1..6, got " + year);
        }
        return year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student other)) return false;
        return studentId.equals(other.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return "%s — %s (%s, Year %d)".formatted(studentId, fullName(), programme, yearOfStudy);
    }
}
