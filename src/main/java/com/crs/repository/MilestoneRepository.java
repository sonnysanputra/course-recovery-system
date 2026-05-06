package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.Milestone;

import java.nio.file.Path;
import java.util.List;

/** CSV row schema: {@code milestoneId, studentId, courseCode, studyWeek, description, taskAction, completed}. */
public class MilestoneRepository extends CsvRepository<Milestone, String> {

    public MilestoneRepository(Path dataDirectory) {
        super(dataDirectory, "milestones.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("milestoneId", "studentId", "courseCode", "studyWeek",
                "description", "taskAction", "completed");
    }

    @Override
    protected List<String> encode(Milestone m) {
        return List.of(
                m.milestoneId(), m.studentId(), m.courseCode(),
                Integer.toString(m.studyWeek()),
                m.description(), m.taskAction(),
                Boolean.toString(m.isCompleted()));
    }

    @Override
    protected Milestone decode(List<String> f) {
        if (f.size() != 7) {
            throw new DataAccessException("Expected 7 columns for Milestone, got " + f.size());
        }
        return new Milestone(
                f.get(0), f.get(1), f.get(2),
                Integer.parseInt(f.get(3)),
                f.get(4), f.get(5),
                Boolean.parseBoolean(f.get(6)));
    }

    @Override
    protected String keyOf(Milestone m) {
        return m.milestoneId();
    }

    public List<Milestone> findFor(String studentId, String courseCode) {
        return findAll().stream()
                .filter(m -> m.studentId().equalsIgnoreCase(studentId)
                          && m.courseCode().equalsIgnoreCase(courseCode))
                .toList();
    }
}
