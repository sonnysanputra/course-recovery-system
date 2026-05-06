package com.crs.service;

import com.crs.exception.AuthenticationException;
import com.crs.exception.AuthorizationException;
import com.crs.model.User;
import com.crs.model.enums.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthServiceTest {

    private TestSupport ctx;

    @BeforeEach
    void setUp() throws IOException {
        ctx = new TestSupport();
    }

    @Test
    void successfulLoginReturnsUserAndWritesAuditEntry() {
        User u = ctx.auth.login("admin@test.local", "admin-password");
        assertEquals(ctx.admin, u);

        var audit = ctx.auditRepo.readAll();
        assertEquals(1, audit.size());
        assertEquals("U001", audit.get(0).userId());
    }

    @Test
    void wrongPasswordIsRejected() {
        assertThrows(AuthenticationException.class,
                () -> ctx.auth.login("admin@test.local", "nope"));
    }

    @Test
    void unknownEmailIsRejected() {
        assertThrows(AuthenticationException.class,
                () -> ctx.auth.login("ghost@test.local", "anything"));
    }

    @Test
    void deactivatedAccountCannotLogIn() {
        ctx.admin.deactivate();
        ctx.userRepo.save(ctx.admin);
        assertThrows(AuthenticationException.class,
                () -> ctx.auth.login("admin@test.local", "admin-password"));
    }

    @Test
    void permissionGuardEnforcesRoles() {
        // Officer doesn't have MANAGE_USERS
        assertThrows(AuthorizationException.class,
                () -> ctx.auth.requirePermission(ctx.officer, Permission.MANAGE_USERS));
        // Admin does
        ctx.auth.requirePermission(ctx.admin, Permission.MANAGE_USERS);
    }

    @Test
    void logoutWritesAuditEvenWithoutPriorLogin() {
        ctx.auth.logout(ctx.officer);   // Doesn't throw
        assertNotNull(ctx.auditRepo.readForUser("U002"));
    }
}
