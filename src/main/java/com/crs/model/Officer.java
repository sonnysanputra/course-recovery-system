package com.crs.model;

import com.crs.model.enums.Role;

/** Academic Officer. Student-facing operations — see {@link Role#OFFICER}. */
public final class Officer extends User {

    public Officer(String userId, String name, String email, boolean active, String passwordHash) {
        super(userId, name, email, active, passwordHash);
    }

    @Override
    public Role role() {
        return Role.OFFICER;
    }
}
