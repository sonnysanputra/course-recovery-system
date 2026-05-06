package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.exception.ValidationException;
import com.crs.model.ComponentMark;
import com.crs.model.Milestone;
import com.crs.model.Recommendation;
import com.crs.model.User;
import com.crs.model.enums.Permission;
import com.crs.repository.ComponentMarkRepository;
import com.crs.repository.MilestoneRepository;
import com.crs.repository.RecommendationRepository;
import com.crs.util.IdGenerator;

import java.util.List;

/**
 * Course Recovery Plan: failed components, recommendations, and milestones.
 *
 * <p>Implements the "Course Recovery Plan" module from the assignment:
 * <ul>
 *   <li>Listing failed components for a (student, course).</li>
 *   <li>Add / update / remove recovery recommendations.</li>
 *   <li>Add / update / remove study milestones (week + task action).</li>
 *   <li>Tracking milestone completion as recovery progress.</li>
 * </ul>
 */
public class RecoveryPlanService {

    private final ComponentMarkRepository marks;
    private final RecommendationRepository recommendations;
    private final MilestoneRepository milestones;
    private final AuthService auth;
    private final IdGenerator recIdGen;
    private final IdGenerator msIdGen;

    public RecoveryPlanService(ComponentMarkRepository marks,
                               RecommendationRepository recommendations,
                               MilestoneRepository milestones,
                               AuthService auth) {
        this.marks           = marks;
        this.recommendations = recommendations;
        this.milestones      = milestones;
        this.auth            = auth;

        int maxRec = recommendations.findAll().stream()
                .map(Recommendation::recommendationId)
                .filter(id -> id.startsWith("R"))
                .mapToInt(id -> safeInt(id.substring(1))).max().orElse(0);
        this.recIdGen = new IdGenerator("R", 4, maxRec);

        int maxMs = milestones.findAll().stream()
                .map(Milestone::milestoneId)
                .filter(id -> id.startsWith("M"))
                .mapToInt(id -> safeInt(id.substring(1))).max().orElse(0);
        this.msIdGen = new IdGenerator("M", 4, maxMs);
    }

    // ── Failed components ─────────────────────────────────────────────

    public List<ComponentMark> failedComponents(String studentId, String courseCode) {
        return marks.findFailedFor(studentId, courseCode);
    }

    // ── Recommendations ───────────────────────────────────────────────

    public Recommendation addRecommendation(User actor, String studentId, String courseCode,
                                            String focusArea, String description) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        Recommendation r = new Recommendation(
                recIdGen.next(), studentId, courseCode, focusArea, description);
        recommendations.save(r);
        return r;
    }

    public Recommendation updateRecommendation(User actor, String recommendationId,
                                               String focusArea, String description) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        Recommendation r = recommendations.findById(recommendationId)
                .orElseThrow(() -> new NotFoundException("Recommendation not found: " + recommendationId));
        r.retarget(focusArea, description);
        recommendations.save(r);
        return r;
    }

    public void removeRecommendation(User actor, String recommendationId) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        if (!recommendations.deleteById(recommendationId)) {
            throw new NotFoundException("Recommendation not found: " + recommendationId);
        }
    }

    public List<Recommendation> listRecommendations(String studentId, String courseCode) {
        return recommendations.findFor(studentId, courseCode);
    }

    // ── Milestones ────────────────────────────────────────────────────

    public Milestone addMilestone(User actor, String studentId, String courseCode,
                                  int studyWeek, String description, String taskAction) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        Milestone m = new Milestone(
                msIdGen.next(), studentId, courseCode,
                studyWeek, description, taskAction, false);
        milestones.save(m);
        return m;
    }

    public Milestone updateMilestone(User actor, String milestoneId,
                                     int studyWeek, String description, String taskAction) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        Milestone m = milestones.findById(milestoneId)
                .orElseThrow(() -> new NotFoundException("Milestone not found: " + milestoneId));
        m.reschedule(studyWeek);
        m.describe(description);
        m.retask(taskAction);
        milestones.save(m);
        return m;
    }

    public void removeMilestone(User actor, String milestoneId) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        if (!milestones.deleteById(milestoneId)) {
            throw new NotFoundException("Milestone not found: " + milestoneId);
        }
    }

    public Milestone setMilestoneCompletion(User actor, String milestoneId, boolean completed) {
        auth.requirePermission(actor, Permission.MANAGE_RECOVERY_PLAN);
        Milestone m = milestones.findById(milestoneId)
                .orElseThrow(() -> new NotFoundException("Milestone not found: " + milestoneId));
        if (completed) m.markComplete(); else m.markIncomplete();
        milestones.save(m);
        return m;
    }

    public List<Milestone> listMilestones(String studentId, String courseCode) {
        return milestones.findFor(studentId, courseCode);
    }

    // ── Progress ──────────────────────────────────────────────────────

    /** Snapshot of recovery-plan progress for one (student, course). */
    public record ProgressSnapshot(int total, int completed, double percentage) {}

    public ProgressSnapshot progress(String studentId, String courseCode) {
        List<Milestone> all = milestones.findFor(studentId, courseCode);
        if (all.isEmpty()) return new ProgressSnapshot(0, 0, 0.0);
        long completed = all.stream().filter(Milestone::isCompleted).count();
        double pct = 100.0 * completed / all.size();
        return new ProgressSnapshot(all.size(), (int) completed,
                Math.round(pct * 10.0) / 10.0);
    }

    private static int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }
}
