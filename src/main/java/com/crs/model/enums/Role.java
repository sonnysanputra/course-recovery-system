package com.crs.model.enums;

import java.util.Set;

/**
 * The role assigned to a {@link com.crs.model.User}.
 *
 * <p>Roles are the source of truth for authorisation — each role carries the set of
 * {@link Permission}s its holders are allowed to perform. Services check permissions
 * via {@link com.crs.model.User#hasPermission(Permission)} rather than role-name
 * string comparisons, which keeps the policy in one place and avoids stringly-typed bugs.
 */
public enum Role {

    /** Course Administrator — manages users, courses, and component marks. */
    ADMIN(Set.of(
            Permission.MANAGE_USERS,
            Permission.MANAGE_COURSES,
            Permission.MANAGE_COMPONENT_MARKS,
            Permission.VIEW_AUDIT_LOGS,
            Permission.MANAGE_RECOVERY_PLAN,
            Permission.GENERATE_REPORTS
    )),

    /** Academic Officer — handles enrolments, eligibility, and academic reports. */
    OFFICER(Set.of(
            Permission.CHECK_ELIGIBILITY,
            Permission.MANAGE_ENROLMENTS,
            Permission.MANAGE_RECOVERY_PLAN,
            Permission.GENERATE_REPORTS
    ));

    private final Set<Permission> permissions;

    Role(Set<Permission> permissions) {
        this.permissions = permissions;
    }

    /** @return an immutable view of the permissions granted to this role. */
    public Set<Permission> permissions() {
        return permissions;
    }

    /** Parse a role from its name, case-insensitive. Throws if unknown. */
    public static Role fromName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("role name must not be null");
        }
        return Role.valueOf(name.trim().toUpperCase());
    }
}
