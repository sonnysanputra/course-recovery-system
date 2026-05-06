package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.exception.ValidationException;
import com.crs.model.Admin;
import com.crs.model.Officer;
import com.crs.model.User;
import com.crs.model.enums.Permission;
import com.crs.model.enums.Role;
import com.crs.repository.UserRepository;
import com.crs.util.IdGenerator;
import com.crs.util.PasswordHasher;

import java.util.List;
import java.util.Optional;

/** Account-management operations: add / update / deactivate / reset password. */
public class UserService {

    private final UserRepository users;
    private final AuthService auth;
    private final PasswordHasher hasher;
    private final IdGenerator idGenerator;

    public UserService(UserRepository users, AuthService auth, PasswordHasher hasher) {
        this.users  = users;
        this.auth   = auth;
        this.hasher = hasher;
        // Seed counter from the highest existing numeric suffix on a "U…" id.
        int max = users.findAll().stream()
                .map(User::userId)
                .filter(id -> id.startsWith("U"))
                .mapToInt(id -> safeInt(id.substring(1)))
                .max().orElse(0);
        this.idGenerator = new IdGenerator("U", 3, max);
    }

    /** Create a new user. The {@code currentUser} must hold {@link Permission#MANAGE_USERS}. */
    public User addUser(User currentUser, Role role, String name, String email, String password) {
        auth.requirePermission(currentUser, Permission.MANAGE_USERS);
        users.findByEmail(email).ifPresent(existing -> {
            throw new ValidationException("Email already in use: " + email);
        });
        String id = idGenerator.next();
        String hash = hasher.hash(password);
        User user = switch (role) {
            case ADMIN   -> new Admin(id, name, email, true, hash);
            case OFFICER -> new Officer(id, name, email, true, hash);
        };
        users.save(user);
        return user;
    }

    public User updateUser(User currentUser, String userId, String name, String email) {
        auth.requirePermission(currentUser, Permission.MANAGE_USERS);
        User user = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        user.rename(name);
        user.changeEmail(email);
        users.save(user);
        return user;
    }

    public void deactivate(User currentUser, String userId) {
        auth.requirePermission(currentUser, Permission.MANAGE_USERS);
        if (currentUser.userId().equals(userId)) {
            throw new ValidationException("You cannot deactivate your own account");
        }
        User user = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        user.deactivate();
        users.save(user);
    }

    public void reactivate(User currentUser, String userId) {
        auth.requirePermission(currentUser, Permission.MANAGE_USERS);
        User user = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        user.activate();
        users.save(user);
    }

    /** Self-service password change: must supply old password. */
    public void changeOwnPassword(User self, String oldPassword, String newPassword) {
        if (!PasswordHasher.verify(oldPassword, self.passwordHash())) {
            throw new ValidationException("Current password is incorrect");
        }
        validatePasswordStrength(newPassword);
        self.changePassword(hasher.hash(newPassword));
        users.save(self);
    }

    /** Admin force-reset: bypasses the old-password check. */
    public void forceResetPassword(User currentUser, String userId, String newPassword) {
        auth.requirePermission(currentUser, Permission.MANAGE_USERS);
        validatePasswordStrength(newPassword);
        User target = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        target.changePassword(hasher.hash(newPassword));
        users.save(target);
    }

    public List<User> listAll() {
        return users.findAll();
    }

    public Optional<User> findByEmail(String email) {
        return users.findByEmail(email);
    }

    private void validatePasswordStrength(String pwd) {
        if (pwd == null || pwd.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
    }

    private static int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }
}
