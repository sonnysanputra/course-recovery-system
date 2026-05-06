package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.model.Admin;
import com.crs.model.Officer;
import com.crs.model.User;
import com.crs.model.enums.Role;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * CSV-backed user store.
 *
 * <p>Row schema: {@code userId, role, name, email, active, passwordHash}
 *
 * <p>The {@code role} column is the discriminator that decides which concrete
 * {@link User} subclass to instantiate on load. Adding a new role? Add a case
 * to {@link #decode(List)}.
 */
public class UserRepository extends CsvRepository<User, String> {

    public UserRepository(Path dataDirectory) {
        super(dataDirectory, "users.csv");
    }

    @Override
    protected List<String> header() {
        return List.of("userId", "role", "name", "email", "active", "passwordHash");
    }

    @Override
    protected List<String> encode(User u) {
        return List.of(
                u.userId(),
                u.role().name(),
                u.name(),
                u.email(),
                Boolean.toString(u.isActive()),
                u.passwordHash()
        );
    }

    @Override
    protected User decode(List<String> f) {
        if (f.size() != 6) {
            throw new DataAccessException("Expected 6 columns for User, got " + f.size());
        }
        String userId      = f.get(0);
        Role role          = Role.fromName(f.get(1));
        String name        = f.get(2);
        String email       = f.get(3);
        boolean active     = Boolean.parseBoolean(f.get(4));
        String passwordHsh = f.get(5);

        return switch (role) {
            case ADMIN   -> new Admin(userId, name, email, active, passwordHsh);
            case OFFICER -> new Officer(userId, name, email, active, passwordHsh);
        };
    }

    @Override
    protected String keyOf(User user) {
        return user.userId();
    }

    /** Find by email. Useful for login. */
    public Optional<User> findByEmail(String email) {
        if (email == null) return Optional.empty();
        for (User u : findAll()) {
            if (u.email().equalsIgnoreCase(email)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }
}
