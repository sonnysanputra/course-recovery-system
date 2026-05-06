package com.crs.repository;

import com.crs.model.Admin;
import com.crs.model.Officer;
import com.crs.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryRoundTripTest {

    @Test
    void savedUsersCanBeReloadedWithCorrectSubclass(@TempDir Path tmp) {
        UserRepository repo = new UserRepository(tmp);
        repo.save(new Admin("U001", "Alex", "alex@x.com", true, "hash-1"));
        repo.save(new Officer("U002", "Sam, the Officer", "sam@x.com", true, "hash-2"));

        // Re-construct the repository to force a re-read from disk
        UserRepository repo2 = new UserRepository(tmp);
        List<User> users = repo2.findAll();
        assertEquals(2, users.size());

        User reloadedAdmin = repo2.findById("U001").orElseThrow();
        User reloadedOfficer = repo2.findById("U002").orElseThrow();

        assertTrue(reloadedAdmin instanceof Admin);
        assertTrue(reloadedOfficer instanceof Officer);
        // Comma in name is preserved by quoting
        assertEquals("Sam, the Officer", reloadedOfficer.name());
    }

    @Test
    void findByEmailIsCaseInsensitive(@TempDir Path tmp) {
        UserRepository repo = new UserRepository(tmp);
        repo.save(new Admin("U001", "Alex", "alex@example.com", true, "h"));
        assertNotNull(repo.findByEmail("ALEX@EXAMPLE.COM").orElse(null));
    }

    @Test
    void deleteByIdRemovesEntry(@TempDir Path tmp) {
        UserRepository repo = new UserRepository(tmp);
        repo.save(new Admin("U001", "Alex", "alex@x.com", true, "h"));
        assertTrue(repo.deleteById("U001"));
        assertEquals(0, repo.count());
    }
}
