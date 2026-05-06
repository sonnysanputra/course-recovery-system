package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.ComponentMark;

import java.nio.file.Path;
import java.util.List;

/** CSV row schema: {@code studentId, courseCode, componentName, marksObtained, totalMarks}. */
public class ComponentMarkRepository extends CsvRepository<ComponentMark, String> {

    public ComponentMarkRepository(Path dataDirectory) {
        super(dataDirectory, "component_marks.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("studentId", "courseCode", "componentName", "marksObtained", "totalMarks");
    }

    @Override
    protected List<String> encode(ComponentMark m) {
        return List.of(
                m.studentId(), m.courseCode(), m.componentName(),
                Double.toString(m.marksObtained()),
                Integer.toString(m.totalMarks()));
    }

    @Override
    protected ComponentMark decode(List<String> f) {
        if (f.size() != 5) {
            throw new DataAccessException(
                    "Expected 5 columns for ComponentMark, got " + f.size());
        }
        return new ComponentMark(
                f.get(0), f.get(1), f.get(2),
                Double.parseDouble(f.get(3)),
                Integer.parseInt(f.get(4)));
    }

    @Override
    protected String keyOf(ComponentMark m) {
        return m.studentId() + "|" + m.courseCode() + "|" + m.componentName();
    }

    /** All marks for one student. */
    public List<ComponentMark> findByStudent(String studentId) {
        return findAll().stream()
                .filter(m -> m.studentId().equalsIgnoreCase(studentId))
                .toList();
    }

    /** All failed components for one (student, course). */
    public List<ComponentMark> findFailedFor(String studentId, String courseCode) {
        return findAll().stream()
                .filter(m -> m.studentId().equalsIgnoreCase(studentId)
                          && m.courseCode().equalsIgnoreCase(courseCode)
                          && m.isFailed())
                .toList();
    }
}
