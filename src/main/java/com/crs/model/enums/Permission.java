package com.crs.model.enums;

/**
 * A discrete capability that can be assigned to a {@link Role}.
 *
 * <p>Adding a new feature?
 * <ol>
 *   <li>Add a permission here.</li>
 *   <li>Grant it to the appropriate role(s) in {@link Role}.</li>
 *   <li>In the service that performs the action, gate it with
 *       {@code requirePermission(user, Permission.X)} from
 *       {@link com.crs.service.AuthService}.</li>
 * </ol>
 */
public enum Permission {
    MANAGE_USERS,
    MANAGE_COURSES,
    MANAGE_COMPONENT_MARKS,
    CHECK_ELIGIBILITY,
    MANAGE_ENROLMENTS,
    MANAGE_RECOVERY_PLAN,
    GENERATE_REPORTS,
    VIEW_AUDIT_LOGS
}
