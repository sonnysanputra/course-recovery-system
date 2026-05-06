package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.AssessmentComponent;

import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map.Entry;

/**
 * CSV row schema: {@code courseCode, name, weightPercent, totalMarks, description}.
 *
 * <p>Composite key is (courseCode, name) — exposed as a {@link Entry} so the
 * generic {@link Repository} contract still works.
 */
public class AssessmentComponentRepository
        extends CsvRepository<AssessmentComponent, Entry<String, String>> {

    public AssessmentComponentRepository(Path dataDirectory) {
        super(dataDirectory, "components.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("courseCode", "name", "weightPercent", "totalMarks", "description");
    }

    @Override
    protected List<String> encode(AssessmentComponent c) {
        return List.of(
                c.courseCode(), c.name(),
                Double.toString(c.weightPercent()),
                Integer.toString(c.totalMarks()),
                c.description());
    }

    @Override
    protected AssessmentComponent decode(List<String> f) {
        if (f.size() != 5) {
            throw new DataAccessException(
                    "Expected 5 columns for AssessmentComponent, got " + f.size());
        }
        return new AssessmentComponent(
                f.get(0), f.get(1),
                Double.parseDouble(f.get(2)),
                Integer.parseInt(f.get(3)),
                f.get(4));
    }

    @Override
    protected Entry<String, String> keyOf(AssessmentComponent c) {
        return new AbstractMap.SimpleImmutableEntry<>(c.courseCode(), c.name());
    }

    /** All components for one course. Convenience finder. */
    public List<AssessmentComponent> findByCourse(String courseCode) {
        return findAll().stream()
                .filter(c -> c.courseCode().equalsIgnoreCase(courseCode))
                .toList();
    }
}
