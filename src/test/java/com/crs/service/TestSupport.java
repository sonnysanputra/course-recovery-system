package com.crs.service;

import com.crs.model.Admin;
import com.crs.model.Officer;
import com.crs.model.User;
import com.crs.repository.AssessmentComponentRepository;
import com.crs.repository.AuditLogRepository;
import com.crs.repository.ComponentMarkRepository;
import com.crs.repository.CourseRepository;
import com.crs.repository.EnrolmentRepository;
import com.crs.repository.MilestoneRepository;
import com.crs.repository.RecommendationRepository;
import com.crs.repository.StudentRepository;
import com.crs.repository.UserRepository;
import com.crs.util.PasswordHasher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tiny test-only DI container backed by a temporary directory.
 *
 * <p>Each test gets a clean working directory under {@code java.io.tmpdir}, so
 * tests never see one another's data and can run in parallel safely.
 */
public final class TestSupport {

    public final Path dataDir;
    public final UserRepository userRepo;
    public final StudentRepository studentRepo;
    public final CourseRepository courseRepo;
    public final AssessmentComponentRepository componentRepo;
    public final EnrolmentRepository enrolmentRepo;
    public final ComponentMarkRepository markRepo;
    public final RecommendationRepository recRepo;
    public final MilestoneRepository milestoneRepo;
    public final AuditLogRepository auditRepo;
    public final PasswordHasher hasher;

    public final AuthService auth;
    public final UserService userService;
    public final EligibilityService eligibility;
    public final EnrolmentService enrolment;
    public final RecoveryPlanService recovery;
    public final ReportService reports;

    public final User admin;
    public final User officer;

    public TestSupport() throws IOException {
        this.dataDir = Files.createTempDirectory("crs-test-");
        this.userRepo       = new UserRepository(dataDir);
        this.studentRepo    = new StudentRepository(dataDir);
        this.courseRepo     = new CourseRepository(dataDir);
        this.componentRepo  = new AssessmentComponentRepository(dataDir);
        this.enrolmentRepo  = new EnrolmentRepository(dataDir);
        this.markRepo       = new ComponentMarkRepository(dataDir);
        this.recRepo        = new RecommendationRepository(dataDir);
        this.milestoneRepo  = new MilestoneRepository(dataDir);
        this.auditRepo      = new AuditLogRepository(dataDir);
        this.hasher         = new PasswordHasher(10_000);

        this.auth        = new AuthService(userRepo, auditRepo);
        this.userService = new UserService(userRepo, auth, hasher);
        this.eligibility = new EligibilityService(studentRepo, courseRepo, enrolmentRepo);
        this.enrolment   = new EnrolmentService(studentRepo, courseRepo, enrolmentRepo, auth);
        this.recovery    = new RecoveryPlanService(markRepo, recRepo, milestoneRepo, auth);
        this.reports     = new ReportService(studentRepo, courseRepo, enrolmentRepo);

        // Seed a privileged admin and a regular officer for tests
        this.admin = new Admin("U001", "Test Admin", "admin@test.local", true,
                hasher.hash("admin-password"));
        this.officer = new Officer("U002", "Test Officer", "officer@test.local", true,
                hasher.hash("officer-password"));
        userRepo.save(admin);
        userRepo.save(officer);
    }
}
