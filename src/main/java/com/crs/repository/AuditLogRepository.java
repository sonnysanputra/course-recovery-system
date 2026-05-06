package com.crs.repository;

import com.crs.exception.DataAccessException;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Binary login/logout audit log.
 *
 * <p>Why binary? — the assignment brief explicitly requires login/logout
 * timestamps to be persisted in binary form. Each event is written as:
 *
 * <pre>
 *   long  epochMillis     (8 bytes)
 *   byte  eventType       (1 = LOGIN, 2 = LOGOUT)
 *   short userIdLength    (2 bytes)
 *   utf8  userId          (userIdLength bytes)
 * </pre>
 *
 * <p>The original project stored these in {@code log_&lt;userId&gt;.bin} which is fine
 * but means listing audit history requires globbing the data directory. This
 * version uses a single {@code audit.bin}; readers iterate the entire file.
 */
public class AuditLogRepository {

    public enum EventType {
        LOGIN((byte) 1),
        LOGOUT((byte) 2);

        public final byte code;
        EventType(byte code) { this.code = code; }

        static EventType fromCode(byte code) {
            return switch (code) {
                case 1 -> LOGIN;
                case 2 -> LOGOUT;
                default -> throw new IllegalArgumentException("unknown event code " + code);
            };
        }
    }

    /** Immutable audit record returned to callers. */
    public record Entry(Instant timestamp, EventType event, String userId) {
        @Override public String toString() {
            return "%s — %s — %s".formatted(timestamp, event, userId);
        }
    }

    private final Path file;

    public AuditLogRepository(Path dataDirectory) {
        this.file = dataDirectory.resolve("audit.bin");
        try {
            Files.createDirectories(dataDirectory);
            if (!Files.exists(file)) Files.createFile(file);
        } catch (IOException e) {
            throw new DataAccessException("Failed to initialise audit log " + file, e);
        }
    }

    public synchronized void recordLogin(String userId)  { append(userId, EventType.LOGIN); }
    public synchronized void recordLogout(String userId) { append(userId, EventType.LOGOUT); }

    private void append(String userId, EventType type) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId required for audit log");
        }
        byte[] userIdBytes = userId.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (userIdBytes.length > Short.MAX_VALUE) {
            throw new IllegalArgumentException("userId too long for audit log (>32k bytes)");
        }
        try (DataOutputStream dos = new DataOutputStream(
                Files.newOutputStream(file, StandardOpenOption.APPEND))) {
            dos.writeLong(System.currentTimeMillis());
            dos.writeByte(type.code);
            dos.writeShort(userIdBytes.length);
            dos.write(userIdBytes);
        } catch (IOException e) {
            throw new DataAccessException("Failed to append to audit log " + file, e);
        }
    }

    /** Read every audit entry in chronological order. */
    public synchronized List<Entry> readAll() {
        List<Entry> out = new ArrayList<>();
        try (DataInputStream dis = new DataInputStream(Files.newInputStream(file))) {
            while (true) {
                long epochMillis;
                try {
                    epochMillis = dis.readLong();
                } catch (EOFException eof) {
                    break; // clean end of file
                }
                byte eventCode = dis.readByte();
                short userIdLen = dis.readShort();
                byte[] userIdBytes = new byte[userIdLen];
                dis.readFully(userIdBytes);

                out.add(new Entry(
                        Instant.ofEpochMilli(epochMillis),
                        EventType.fromCode(eventCode),
                        new String(userIdBytes, java.nio.charset.StandardCharsets.UTF_8)));
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to read audit log " + file, e);
        }
        return out;
    }

    /** Read entries for a specific user. */
    public List<Entry> readForUser(String userId) {
        return readAll().stream()
                .filter(e -> e.userId().equalsIgnoreCase(userId))
                .toList();
    }
}
