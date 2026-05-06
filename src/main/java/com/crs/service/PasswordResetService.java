package com.crs.service;

import com.crs.exception.NotFoundException;
import com.crs.exception.ValidationException;
import com.crs.model.User;
import com.crs.repository.UserRepository;
import com.crs.util.PasswordHasher;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Self-service password reset using a one-time email token.
 *
 * <p>The flow:
 * <ol>
 *   <li>{@link #issueToken(String)} — user provides their email; a 6-digit code
 *       is generated, stored in-memory with a short expiry, and returned so
 *       callers can email it.</li>
 *   <li>{@link #consumeToken(String, String, String)} — user submits the code
 *       plus a new password. If the code is valid and unexpired, password is
 *       updated and the token is invalidated.</li>
 * </ol>
 *
 * <p>Tokens live in memory only — restarting the app invalidates outstanding
 * codes. For a coursework-grade demo that's fine; a production version would
 * persist tokens hashed in a table with a TTL.
 */
public class PasswordResetService {

    private static final Duration TOKEN_TTL = Duration.ofMinutes(15);
    private static final SecureRandom RNG = new SecureRandom();

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final Map<String, PendingToken> pending = new HashMap<>();

    public PasswordResetService(UserRepository users, PasswordHasher hasher) {
        this.users  = users;
        this.hasher = hasher;
    }

    /** Issue a fresh token for {@code email}. Returns the cleartext token to email. */
    public String issueToken(String email) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("No account for email: " + email));
        if (!user.isActive()) {
            throw new ValidationException("Account is deactivated; contact an administrator");
        }
        String token = String.format("%06d", RNG.nextInt(1_000_000));
        pending.put(email.toLowerCase(),
                new PendingToken(token, Instant.now().plus(TOKEN_TTL)));
        return token;
    }

    /** Consume a token and set a new password. Throws if invalid/expired. */
    public void consumeToken(String email, String token, String newPassword) {
        if (newPassword == null || newPassword.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters");
        }
        PendingToken record = pending.get(email.toLowerCase());
        if (record == null || !record.token().equals(token)) {
            throw new ValidationException("Invalid reset code");
        }
        if (Instant.now().isAfter(record.expiresAt())) {
            pending.remove(email.toLowerCase());
            throw new ValidationException("Reset code has expired; please request another");
        }
        User user = users.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Account vanished mid-reset"));
        user.changePassword(hasher.hash(newPassword));
        users.save(user);
        pending.remove(email.toLowerCase());
    }

    private record PendingToken(String token, Instant expiresAt) {}
}
