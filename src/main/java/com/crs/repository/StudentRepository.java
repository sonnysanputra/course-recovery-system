package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.Student;

import java.nio.file.Path;
import java.util.List;

/** CSV row schema: {@code studentId, firstName, lastName, programme, year, email}. */
public class StudentRepository extends CsvRepository<Student, String> {

    public StudentRepository(Path dataDirectory) {
        super(dataDirectory, "students.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("studentId", "firstName", "lastName", "programme", "year", "email");
    }

    @Override
    protected List<String> encode(Student s) {
        return List.of(
                s.studentId(), s.firstName(), s.lastName(),
                s.programme(), Integer.toString(s.yearOfStudy()), s.email());
    }

    @Override
    protected Student decode(List<String> f) {
        if (f.size() != 6) {
            throw new DataAccessException("Expected 6 columns for Student, got " + f.size());
        }
        return new Student(
                f.get(0), f.get(1), f.get(2), f.get(3),
                Integer.parseInt(f.get(4)), f.get(5));
    }

    @Override
    protected String keyOf(Student student) {
        return student.studentId();
    }
}
