package com.crs.service;

import com.crs.model.ComponentMark;
import com.crs.model.Milestone;
import com.crs.model.Recommendation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecoveryPlanServiceTest {

    private TestSupport ctx;

    @BeforeEach
    void setUp() throws IOException {
        ctx = new TestSupport();
    }

    @Test
    void failedComponentsListsOnlyFailedOnes() {
        ctx.markRepo.save(new ComponentMark("S001", "OOP", "Midterm", 30, 100));     // FAIL
        ctx.markRepo.save(new ComponentMark("S001", "OOP", "Assignment", 70, 100));  // PASS
        ctx.markRepo.save(new ComponentMark("S001", "OOP", "Final",      45, 100));  // FAIL
        ctx.markRepo.save(new ComponentMark("S002", "OOP", "Midterm",    20, 100));  // FAIL — different student

        List<ComponentMark> failed = ctx.recovery.failedComponents("S001", "OOP");
        assertEquals(2, failed.size());
        assertTrue(failed.stream().allMatch(m -> m.studentId().equals("S001")));
        assertTrue(failed.stream().allMatch(ComponentMark::isFailed));
    }

    @Test
    void recommendationsCanBeAddedUpdatedRemoved() {
        Recommendation r = ctx.recovery.addRecommendation(
                ctx.officer, "S001", "OOP", "Inheritance", "Practise weekly past papers");
        assertEquals("Inheritance", r.focusArea());

        ctx.recovery.updateRecommendation(ctx.officer, r.recommendationId(),
                "Polymorphism", "Re-read Chapter 4");
        Recommendation updated = ctx.recRepo.findById(r.recommendationId()).orElseThrow();
        assertEquals("Polymorphism", updated.focusArea());

        ctx.recovery.removeRecommendation(ctx.officer, r.recommendationId());
        assertFalse(ctx.recRepo.findById(r.recommendationId()).isPresent());
    }

    @Test
    void milestoneProgressIsComputedFromCompletion() {
        Milestone m1 = ctx.recovery.addMilestone(ctx.officer, "S001", "OOP",
                1, "Review lectures", "Watch recordings");
        ctx.recovery.addMilestone(ctx.officer, "S001", "OOP",
                3, "Meet lecturer", "Schedule consultation");
        ctx.recovery.addMilestone(ctx.officer, "S001", "OOP",
                4, "Recovery exam", "Sit the resit");

        ctx.recovery.setMilestoneCompletion(ctx.officer, m1.milestoneId(), true);

        var snap = ctx.recovery.progress("S001", "OOP");
        assertEquals(3, snap.total());
        assertEquals(1, snap.completed());
        assertEquals(33.3, snap.percentage(), 0.5);
    }

    @Test
    void progressIsZeroWhenNoMilestonesExist() {
        var snap = ctx.recovery.progress("S001", "OOP");
        assertEquals(0, snap.total());
        assertEquals(0, snap.completed());
        assertEquals(0.0, snap.percentage());
    }
}
