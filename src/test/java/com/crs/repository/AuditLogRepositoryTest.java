package com.crs.repository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuditLogRepositoryTest {

    @Test
    void roundTripBinaryLog(@TempDir Path tmp) {
        AuditLogRepository repo = new AuditLogRepository(tmp);
        repo.recordLogin("U001");
        repo.recordLogin("U002");
        repo.recordLogout("U001");

        List<AuditLogRepository.Entry> all = repo.readAll();
        assertEquals(3, all.size());
        assertEquals(AuditLogRepository.EventType.LOGIN,  all.get(0).event());
        assertEquals("U001", all.get(0).userId());
        assertEquals(AuditLogRepository.EventType.LOGOUT, all.get(2).event());
    }

    @Test
    void filterByUser(@TempDir Path tmp) {
        AuditLogRepository repo = new AuditLogRepository(tmp);
        repo.recordLogin("U001");
        repo.recordLogin("U002");
        repo.recordLogin("U001");
        assertEquals(2, repo.readForUser("U001").size());
        assertEquals(1, repo.readForUser("U002").size());
    }
}
