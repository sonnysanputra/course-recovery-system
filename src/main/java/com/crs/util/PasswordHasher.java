package com.crs.util;

import com.crs.exception.CrsException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * PBKDF2-HMAC-SHA256 password hashing.
 *
 * <p>The original project stored cleartext passwords in {@code users.txt}, which
 * is the kind of thing that ends in a security incident the moment the file is
 * shared. This class produces self-describing hashes of the form:
 *
 * <pre>pbkdf2_sha256${iterations}${base64(salt)}${base64(hash)}</pre>
 *
 * <p>The format is parseable by {@link #verify(String, String)} without needing
 * a separate "iterations" or "salt" column in the user file.
 *
 * <p>Why PBKDF2 and not BCrypt? — PBKDF2 ships in the JDK, no extra dependency
 * needed. For a portfolio repo that's a fair trade-off; in production at scale
 * I'd reach for Argon2 or BCrypt.
 */
public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final String PREFIX = "pbkdf2_sha256$";
    private static final SecureRandom RNG = new SecureRandom();

    private final int iterations;

    public PasswordHasher(int iterations) {
        if (iterations < 10_000) {
            throw new IllegalArgumentException(
                    "iterations must be ≥ 10,000 to be slow enough; got " + iterations);
        }
        this.iterations = iterations;
    }

    /** Hash a cleartext password with a fresh random salt. */
    public String hash(String cleartext) {
        if (cleartext == null || cleartext.isEmpty()) {
            throw new IllegalArgumentException("password must not be empty");
        }
        byte[] salt = new byte[SALT_BYTES];
        RNG.nextBytes(salt);
        byte[] hash = pbkdf2(cleartext.toCharArray(), salt, iterations);
        return PREFIX + iterations + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /** Verify a cleartext password against a stored hash. Constant-time compare. */
    public static boolean verify(String cleartext, String storedHash) {
        if (cleartext == null || storedHash == null) return false;
        if (!storedHash.startsWith(PREFIX)) return false;

        String[] parts = storedHash.substring(PREFIX.length()).split("\\$");
        if (parts.length != 3) return false;

        int iters;
        byte[] salt;
        byte[] expected;
        try {
            iters    = Integer.parseInt(parts[0]);
            salt     = Base64.getDecoder().decode(parts[1]);
            expected = Base64.getDecoder().decode(parts[2]);
        } catch (Exception e) {
            return false;
        }

        byte[] actual = pbkdf2(cleartext.toCharArray(), salt, iters);
        return constantTimeEquals(expected, actual);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            return skf.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new CrsException("PBKDF2 hashing failed", e);
        }
    }

    /** Constant-time byte-array comparison — avoids timing-attack leaks. */
    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff |= a[i] ^ b[i];
        }
        return diff == 0;
    }
}
