package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.Course;

import java.nio.file.Path;
import java.util.List;

/** CSV row schema: {@code courseCode, title, creditHours, semester, instructor, capacity}. */
public class CourseRepository extends CsvRepository<Course, String> {

    public CourseRepository(Path dataDirectory) {
        super(dataDirectory, "courses.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("courseCode", "title", "creditHours", "semester", "instructor", "capacity");
    }

    @Override
    protected List<String> encode(Course c) {
        return List.of(
                c.courseCode(), c.title(),
                Integer.toString(c.creditHours()),
                Integer.toString(c.semester()),
                c.instructor(),
                Integer.toString(c.capacity()));
    }

    @Override
    protected Course decode(List<String> f) {
        if (f.size() != 6) {
            throw new DataAccessException("Expected 6 columns for Course, got " + f.size());
        }
        return new Course(
                f.get(0), f.get(1),
                Integer.parseInt(f.get(2)),
                Integer.parseInt(f.get(3)),
                f.get(4),
                Integer.parseInt(f.get(5)));
    }

    @Override
    protected String keyOf(Course course) {
        return course.courseCode();
    }
}
