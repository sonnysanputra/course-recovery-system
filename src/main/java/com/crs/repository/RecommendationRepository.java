package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.Recommendation;

import java.nio.file.Path;
import java.util.List;

/** CSV row schema: {@code recommendationId, studentId, courseCode, focusArea, description, active}. */
public class RecommendationRepository extends CsvRepository<Recommendation, String> {

    public RecommendationRepository(Path dataDirectory) {
        super(dataDirectory, "recommendations.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("recommendationId", "studentId", "courseCode", "focusArea", "description", "active");
    }

    @Override
    protected List<String> encode(Recommendation r) {
        return List.of(
                r.recommendationId(), r.studentId(), r.courseCode(),
                r.focusArea(), r.description(),
                Boolean.toString(r.isActive()));
    }

    @Override
    protected Recommendation decode(List<String> f) {
        if (f.size() != 6) {
            throw new DataAccessException(
                    "Expected 6 columns for Recommendation, got " + f.size());
        }
        Recommendation r = new Recommendation(
                f.get(0), f.get(1), f.get(2), f.get(3), f.get(4));
        if (!Boolean.parseBoolean(f.get(5))) r.retire();
        return r;
    }

    @Override
    protected String keyOf(Recommendation r) {
        return r.recommendationId();
    }

    public List<Recommendation> findFor(String studentId, String courseCode) {
        return findAll().stream()
                .filter(r -> r.studentId().equalsIgnoreCase(studentId)
                          && r.courseCode().equalsIgnoreCase(courseCode))
                .toList();
    }
}
