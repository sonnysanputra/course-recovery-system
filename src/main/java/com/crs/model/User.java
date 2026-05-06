package com.crs.model;

import com.crs.model.enums.Permission;
import com.crs.model.enums.Role;

import java.util.Objects;

/**
 * Abstract base for system users.
 *
 * <p>Two concrete subclasses exist — {@link Admin} (Course Administrator) and
 * {@link Officer} (Academic Officer). The role-specific behaviour is currently
 * limited to {@link #role()}; carrying the role as a polymorphic property lets
 * us add per-role behaviour later (custom dashboards, role-specific defaults)
 * without touching every call site.
 *
 * <p><b>Password handling.</b> The {@code passwordHash} field stores a
 * PBKDF2-encoded hash, never the cleartext password. Construction is the only
 * place a hash is set; updates go through {@link #changePassword(String)}.
 *
 * <p>Equality is by {@code userId}; two {@code User}s with the same id are the
 * same entity, regardless of role or other field changes.
 */
public abstract class User {

    private final String userId;
    private String name;
    private String email;
    private boolean active;
    private String passwordHash;

    protected User(String userId, String name, String email, boolean active, String passwordHash) {
        this.userId = requireNonBlank(userId, "userId");
        this.name = requireNonBlank(name, "name");
        this.email = requireValidEmail(email);
        this.active = active;
        this.passwordHash = requireNonBlank(passwordHash, "passwordHash");
    }

    /** @return the role-specific identity of this user (Admin, Officer, …). */
    public abstract Role role();

    public String userId()       { return userId; }
    public String name()         { return name; }
    public String email()        { return email; }
    public boolean isActive()    { return active; }
    public String passwordHash() { return passwordHash; }

    public void rename(String newName)   { this.name = requireNonBlank(newName, "name"); }
    public void changeEmail(String email) { this.email = requireValidEmail(email); }
    public void activate()                { this.active = true; }
    public void deactivate()              { this.active = false; }

    /** Replace the password hash. Callers MUST pass a hash, never a cleartext password. */
    public void changePassword(String newHash) {
        this.passwordHash = requireNonBlank(newHash, "passwordHash");
    }

    /** True if this user's role grants the given permission. */
    public boolean hasPermission(Permission permission) {
        return role().permissions().contains(permission);
    }

    // ── equality / display ────────────────────────────────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User other)) return false;
        return userId.equals(other.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return "%s[id=%s, name=%s, email=%s, active=%s]"
                .formatted(role(), userId, name, email, active);
    }

    // ── validation helpers ────────────────────────────────────────────

    static String requireNonBlank(String s, String field) {
        if (s == null || s.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return s.trim();
    }

    static String requireValidEmail(String email) {
        String e = requireNonBlank(email, "email");
        if (!e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("invalid email: " + email);
        }
        return e;
    }
}
