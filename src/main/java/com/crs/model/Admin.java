package com.crs.model;

import com.crs.model.enums.Role;

/** Course Administrator. Full system access — see {@link Role#ADMIN}. */
public final class Admin extends User {

    public Admin(String userId, String name, String email, boolean active, String passwordHash) {
        super(userId, name, email, active, passwordHash);
    }

    @Override
    public Role role() {
        return Role.ADMIN;
    }
}
