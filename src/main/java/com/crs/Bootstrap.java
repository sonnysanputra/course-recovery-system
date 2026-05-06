package com.crs;

import com.crs.config.AppConfig;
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
import com.crs.service.AuthService;
import com.crs.service.CourseService;
import com.crs.service.EligibilityService;
import com.crs.service.EmailService;
import com.crs.service.EnrolmentService;
import com.crs.service.PasswordResetService;
import com.crs.service.PdfReportService;
import com.crs.service.RecoveryPlanService;
import com.crs.service.ReportService;
import com.crs.service.StudentService;
import com.crs.service.UserService;
import com.crs.util.PasswordHasher;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Manual dependency injection container.
 *
 * <p>Why no Spring? — for a coursework project, hand-wired DI is faster, easier
 * to debug, and demonstrates the actual dependency graph. Service classes
 * don't know they're being injected; they just take their collaborators as
 * constructor parameters. Tests construct the same way with fakes.
 *
 * <p>Built once at startup by {@link App}; passed to UI frames so they can
 * pull whichever services they need.
 */
public final class Bootstrap {

    public final AppConfig config;
    public final Path dataDir;

    // Repositories
    public final UserRepository userRepo;
    public final StudentRepository studentRepo;
    public final CourseRepository courseRepo;
    public final AssessmentComponentRepository componentRepo;
    public final EnrolmentRepository enrolmentRepo;
    public final ComponentMarkRepository markRepo;
    public final RecommendationRepository recommendationRepo;
    public final MilestoneRepository milestoneRepo;
    public final AuditLogRepository auditRepo;

    // Util / infra
    public final PasswordHasher passwordHasher;

    // Services
    public final AuthService auth;
    public final UserService userService;
    public final StudentService studentService;
    public final CourseService courseService;
    public final EligibilityService eligibility;
    public final EnrolmentService enrolment;
    public final RecoveryPlanService recovery;
    public final ReportService reports;
    public final PdfReportService pdfReports;
    public final EmailService email;
    public final PasswordResetService passwordReset;

    public Bootstrap() {
        this.config  = AppConfig.load();
        this.dataDir = Path.of(config.dataDirectory()).toAbsolutePath();
        try {
            Files.createDirectories(dataDir);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create data directory: " + dataDir, e);
        }

        // Repos
        this.userRepo            = new UserRepository(dataDir);
        this.studentRepo         = new StudentRepository(dataDir);
        this.courseRepo          = new CourseRepository(dataDir);
        this.componentRepo       = new AssessmentComponentRepository(dataDir);
        this.enrolmentRepo       = new EnrolmentRepository(dataDir);
        this.markRepo            = new ComponentMarkRepository(dataDir);
        this.recommendationRepo  = new RecommendationRepository(dataDir);
        this.milestoneRepo       = new MilestoneRepository(dataDir);
        this.auditRepo           = new AuditLogRepository(dataDir);

        // Util
        this.passwordHasher = new PasswordHasher(config.pbkdf2Iterations());

        // Services
        this.auth          = new AuthService(userRepo, auditRepo);
        this.userService   = new UserService(userRepo, auth, passwordHasher);
        this.studentService= new StudentService(studentRepo, auth);
        this.courseService = new CourseService(courseRepo, componentRepo, auth);
        this.eligibility   = new EligibilityService(studentRepo, courseRepo, enrolmentRepo);
        this.enrolment     = new EnrolmentService(studentRepo, courseRepo, enrolmentRepo, auth);
        this.recovery      = new RecoveryPlanService(markRepo, recommendationRepo, milestoneRepo, auth);
        this.reports       = new ReportService(studentRepo, courseRepo, enrolmentRepo);
        this.pdfReports    = new PdfReportService();
        this.email         = new EmailService(config, dataDir);
        this.passwordReset = new PasswordResetService(userRepo, passwordHasher);

        seedIfEmpty();
    }

    /** First-run seed — create default admin/officer accounts so the app is usable out of the box. */
    private void seedIfEmpty() {
        if (!userRepo.findAll().isEmpty()) return;

        User admin = new Admin(
                "U001", "Default Admin", "admin@crs.local", true,
                passwordHasher.hash("admin123"));
        User officer = new Officer(
                "U002", "Default Officer", "officer@crs.local", true,
                passwordHasher.hash("officer123"));
        userRepo.save(admin);
        userRepo.save(officer);
    }
}
