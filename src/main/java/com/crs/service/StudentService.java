package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.exception.ValidationException;
import com.crs.model.Student;
import com.crs.model.User;
import com.crs.model.enums.Permission;
import com.crs.repository.StudentRepository;
import com.crs.util.IdGenerator;

import java.util.List;

/** Student-record management. */
public class StudentService {

    private final StudentRepository students;
    private final AuthService auth;
    private final IdGenerator ids;

    public StudentService(StudentRepository students, AuthService auth) {
        this.students = students;
        this.auth     = auth;
        int max = students.findAll().stream()
                .map(Student::studentId)
                .filter(id -> id.startsWith("S"))
                .mapToInt(id -> safeInt(id.substring(1))).max().orElse(0);
        this.ids = new IdGenerator("S", 4, max);
    }

    public Student add(User actor, String firstName, String lastName,
                       String programme, int year, String email) {
        auth.requirePermission(actor, Permission.MANAGE_USERS);
        if (students.findAll().stream().anyMatch(s -> s.email().equalsIgnoreCase(email))) {
            throw new ValidationException("Student with email already exists: " + email);
        }
        Student s = new Student(ids.next(), firstName, lastName, programme, year, email);
        students.save(s);
        return s;
    }

    public Student update(User actor, String studentId, String firstName, String lastName,
                          String programme, int year, String email) {
        auth.requirePermission(actor, Permission.MANAGE_USERS);
        Student s = students.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));
        s.rename(firstName, lastName);
        s.changeProgramme(programme);
        s.promoteToYear(year);
        s.changeEmail(email);
        students.save(s);
        return s;
    }

    public List<Student> listAll() {
        return students.findAll();
    }

    public Student get(String studentId) {
        return students.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));
    }

    private static int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }
}
