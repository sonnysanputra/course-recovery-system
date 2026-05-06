package com.crs.service;

import com.crs.exception.AuthenticationException;
import com.crs.exception.AuthorizationException;
import com.crs.exception.NotFoundException;
import com.crs.model.User;
import com.crs.model.enums.Permission;
import com.crs.repository.AuditLogRepository;
import com.crs.repository.UserRepository;
import com.crs.util.PasswordHasher;

/**
 * Authentication & authorisation.
 *
 * <p>This service is intentionally thin — it does three things and three things
 * only:
 * <ol>
 *   <li>Verify a (email, password) pair against the user store, hashing the
 *       supplied password and comparing in constant time.</li>
 *   <li>Record successful login / logout events in the binary audit log.</li>
 *   <li>Provide a one-line {@link #requirePermission(User, Permission)} guard
 *       used by other services to enforce role-based access.</li>
 * </ol>
 */
public class AuthService {

    private final UserRepository users;
    private final AuditLogRepository audit;

    public AuthService(UserRepository users, AuditLogRepository audit) {
        this.users = users;
        this.audit = audit;
    }

    /**
     * @return the authenticated user.
     * @throws AuthenticationException if the email is unknown, the account is
     *         deactivated, or the password doesn't match.
     */
    public User login(String email, String password) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        if (!user.isActive()) {
            throw new AuthenticationException("Account is deactivated");
        }
        if (!PasswordHasher.verify(password, user.passwordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }

        audit.recordLogin(user.userId());
        return user;
    }

    /** Record logout. Idempotent — safe to call even if login wasn't recorded. */
    public void logout(User user) {
        if (user == null) return;
        audit.recordLogout(user.userId());
    }

    /**
     * Permission guard. Call at the top of any service method that mutates state.
     *
     * @throws AuthorizationException if the user lacks the permission.
     */
    public void requirePermission(User user, Permission permission) {
        if (user == null) {
            throw new AuthorizationException("Not authenticated");
        }
        if (!user.hasPermission(permission)) {
            throw new AuthorizationException(
                    "Role " + user.role() + " is not allowed to: " + permission);
        }
    }

    /** Reload the latest user record from disk by id. Used after edits in the UI. */
    public User refresh(String userId) {
        return users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
    }
}
