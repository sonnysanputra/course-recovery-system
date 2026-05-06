package com.crs.model.enums;

/**
 * Lifecycle state of an {@link com.crs.model.Enrolment} record.
 */
public enum EnrolmentStatus {
    /** Active enrolment — student is currently taking the course. */
    IN_PROGRESS,
    /** Completed and passed (final grade ≥ C / 2.0). */
    PASSED,
    /** Completed but failed — eligible for recovery. */
    FAILED,
    /** Withdrawn from the course. */
    WITHDRAWN
}
