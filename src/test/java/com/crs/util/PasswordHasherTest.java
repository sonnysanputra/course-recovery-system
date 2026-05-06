package com.crs.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {

    /** Use a low iteration count for tests so the suite stays fast. */
    private final PasswordHasher hasher = new PasswordHasher(10_000);

    @Test
    void hashedPasswordVerifies() {
        String hash = hasher.hash("hunter2");
        assertTrue(PasswordHasher.verify("hunter2", hash));
        assertFalse(PasswordHasher.verify("hunter3", hash));
    }

    @Test
    void hashesAreSaltedSoSamePasswordHashesDiffer() {
        String h1 = hasher.hash("same-password");
        String h2 = hasher.hash("same-password");
        assertNotEquals(h1, h2, "different salts must produce different hashes");
        assertTrue(PasswordHasher.verify("same-password", h1));
        assertTrue(PasswordHasher.verify("same-password", h2));
    }

    @Test
    void verifyRejectsMalformedHash() {
        assertFalse(PasswordHasher.verify("anything", "not-a-real-hash"));
        assertFalse(PasswordHasher.verify("anything", "pbkdf2_sha256$abc"));
        assertFalse(PasswordHasher.verify("anything", null));
    }

    @Test
    void rejectsTooFewIterations() {
        // Anything below 10k is forbidden — too fast to be safe in production.
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher(100));
    }

    @Test
    void emptyPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(null));
    }
}
