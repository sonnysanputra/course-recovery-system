package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.exception.ValidationException;
import com.crs.model.AssessmentComponent;
import com.crs.model.Course;
import com.crs.model.User;
import com.crs.model.enums.Permission;
import com.crs.repository.AssessmentComponentRepository;
import com.crs.repository.CourseRepository;

import java.util.List;

/** Course catalogue + per-course assessment components. */
public class CourseService {

    private final CourseRepository courses;
    private final AssessmentComponentRepository components;
    private final AuthService auth;

    public CourseService(CourseRepository courses,
                         AssessmentComponentRepository components,
                         AuthService auth) {
        this.courses    = courses;
        this.components = components;
        this.auth       = auth;
    }

    public Course addCourse(User actor, Course course) {
        auth.requirePermission(actor, Permission.MANAGE_COURSES);
        courses.findById(course.courseCode()).ifPresent(c -> {
            throw new ValidationException("Course code already in use: " + c.courseCode());
        });
        courses.save(course);
        return course;
    }

    public Course updateCourse(User actor, String courseCode, String title,
                               String instructor, int capacity) {
        auth.requirePermission(actor, Permission.MANAGE_COURSES);
        Course course = courses.findById(courseCode)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseCode));
        course.rename(title);
        course.reassignInstructor(instructor);
        course.resize(capacity);
        courses.save(course);
        return course;
    }

    public List<Course> listCourses() {
        return courses.findAll();
    }

    public Course getCourse(String courseCode) {
        return courses.findById(courseCode)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseCode));
    }

    // ── Assessment components ────────────────────────────────────────

    public AssessmentComponent addComponent(User actor, AssessmentComponent component) {
        auth.requirePermission(actor, Permission.MANAGE_COURSES);
        if (!courses.existsById(component.courseCode())) {
            throw new NotFoundException("Course not found: " + component.courseCode());
        }
        validateTotalWeight(component, /*excludeName*/ null);
        components.save(component);
        return component;
    }

    public List<AssessmentComponent> listComponents(String courseCode) {
        return components.findByCourse(courseCode);
    }

    /** Defensive guard: per-course weight totals shouldn't exceed 100%. */
    private void validateTotalWeight(AssessmentComponent newComp, String excludeName) {
        double total = components.findByCourse(newComp.courseCode()).stream()
                .filter(c -> excludeName == null || !c.name().equals(excludeName))
                .mapToDouble(AssessmentComponent::weightPercent)
                .sum() + newComp.weightPercent();
        if (total > 100.0001) {
            throw new ValidationException(
                    "Total component weight would exceed 100%% for "
                            + newComp.courseCode() + " (got " + total + ")");
        }
    }
}
