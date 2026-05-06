package com.crs.model;

import com.crs.model.enums.Permission;
import com.crs.model.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    @Test
    void adminAndOfficerHaveDifferentRoles() {
        User a = new Admin("U1", "Alex", "a@x.com", true, "hash");
        User o = new Officer("U2", "Sam", "s@x.com", true, "hash");
        assertEquals(Role.ADMIN, a.role());
        assertEquals(Role.OFFICER, o.role());
    }

    @Test
    void permissionsAreRoleBased() {
        User admin = new Admin("U1", "Alex", "a@x.com", true, "hash");
        User officer = new Officer("U2", "Sam", "s@x.com", true, "hash");

        assertTrue(admin.hasPermission(Permission.MANAGE_USERS));
        assertTrue(admin.hasPermission(Permission.VIEW_AUDIT_LOGS));
        assertFalse(officer.hasPermission(Permission.MANAGE_USERS));
        assertTrue(officer.hasPermission(Permission.MANAGE_ENROLMENTS));
    }

    @Test
    void rejectsBadEmailOnConstruction() {
        assertThrows(IllegalArgumentException.class,
                () -> new Admin("U1", "Alex", "not-an-email", true, "hash"));
    }

    @Test
    void rejectsBlankFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Admin("", "Alex", "a@x.com", true, "hash"));
        assertThrows(IllegalArgumentException.class,
                () -> new Admin("U1", " ", "a@x.com", true, "hash"));
    }

    @Test
    void equalityIsByUserId() {
        User a = new Admin("U1", "Alex", "a@x.com", true, "h1");
        User b = new Officer("U1", "Sam", "s@x.com", false, "h2");
        // Same id even across different roles → "same user identity"
        assertEquals(a, b);

        User c = new Admin("U2", "Alex", "a@x.com", true, "h1");
        assertNotEquals(a, c);
    }
}
