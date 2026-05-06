package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.exception.ValidationException;
import com.crs.model.Course;
import com.crs.model.Enrolment;
import com.crs.model.Student;
import com.crs.model.User;
import com.crs.model.enums.EnrolmentStatus;
import com.crs.model.enums.Grade;
import com.crs.model.enums.Permission;
import com.crs.repository.CourseRepository;
import com.crs.repository.EnrolmentRepository;
import com.crs.repository.StudentRepository;

import java.util.Optional;

/**
 * Enrolment operations and the Course Retrieval Policy.
 *
 * <p>Course Retrieval Policy (per the assignment):
 * <ul>
 *   <li>Each course allows at most {@value Enrolment#MAX_ATTEMPTS} attempts.</li>
 *   <li>Attempt 2 is for resitting only the failed component(s).</li>
 *   <li>Attempt 3 (the final chance) requires re-doing all assessment components.</li>
 * </ul>
 *
 * <p>This service enforces those rules at the point of enrolment — you can't
 * enrol for attempt 4, you can't re-enrol while attempt 1 is still IN_PROGRESS,
 * and so on.
 */
public class EnrolmentService {

    private final StudentRepository students;
    private final CourseRepository courses;
    private final EnrolmentRepository enrolments;
    private final AuthService auth;

    public EnrolmentService(StudentRepository students,
                            CourseRepository courses,
                            EnrolmentRepository enrolments,
                            AuthService auth) {
        this.students   = students;
        this.courses    = courses;
        this.enrolments = enrolments;
        this.auth       = auth;
    }

    /** Register a student into a course, applying the retrieval policy. */
    public Enrolment enrol(User actor, String studentId, String courseCode) {
        auth.requirePermission(actor, Permission.MANAGE_ENROLMENTS);

        Student student = students.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));
        Course course = courses.findById(courseCode)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseCode));

        Optional<Enrolment> latest = enrolments.findLatestAttempt(student.studentId(), course.courseCode());

        if (latest.isPresent()) {
            Enrolment last = latest.get();
            switch (last.status()) {
                case IN_PROGRESS -> throw new ValidationException(
                        "Student already enrolled in " + course.courseCode() + " (attempt "
                                + last.attemptNumber() + " is still in progress)");
                case PASSED -> throw new ValidationException(
                        "Student has already passed " + course.courseCode() + "; no need to retake");
                case FAILED, WITHDRAWN -> {
                    int next = last.attemptNumber() + 1;
                    if (next > Enrolment.MAX_ATTEMPTS) {
                        throw new ValidationException(
                                "All " + Enrolment.MAX_ATTEMPTS + " attempts at "
                                + course.courseCode() + " have been exhausted");
                    }
                    Enrolment fresh = new Enrolment(
                            student.studentId(), course.courseCode(),
                            next, EnrolmentStatus.IN_PROGRESS, null);
                    enrolments.save(fresh);
                    return fresh;
                }
            }
        }

        Enrolment first = Enrolment.startFirstAttempt(student.studentId(), course.courseCode());
        enrolments.save(first);
        return first;
    }

    /** Award the final grade for an enrolment — also derives PASSED/FAILED. */
    public Enrolment recordFinalGrade(User actor, String studentId, String courseCode,
                                      int attemptNumber, Grade finalGrade) {
        auth.requirePermission(actor, Permission.MANAGE_ENROLMENTS);

        Enrolment e = enrolments.findAll().stream()
                .filter(x -> x.studentId().equalsIgnoreCase(studentId)
                          && x.courseCode().equalsIgnoreCase(courseCode)
                          && x.attemptNumber() == attemptNumber)
                .findFirst()
                .orElseThrow(() -> new NotFoundException(
                        "Enrolment not found: " + studentId + "/" + courseCode + "#" + attemptNumber));

        if (e.status() != EnrolmentStatus.IN_PROGRESS) {
            throw new ValidationException("Enrolment is already " + e.status() + " — cannot grade");
        }
        e.complete(finalGrade);
        enrolments.save(e);
        return e;
    }
}
