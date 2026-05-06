package com.crs.repository;

import com.crs.exception.DataAccessException;
import com.crs.util.CsvUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Base class for CSV-backed repositories.
 *
 * <p>Subclasses provide:
 * <ul>
 *   <li>The file name (relative to the data directory).</li>
 *   <li>How to encode an entity as a list of CSV fields.</li>
 *   <li>How to decode a list of CSV fields back into an entity.</li>
 *   <li>How to extract the key from an entity.</li>
 * </ul>
 *
 * <p>The whole-file rewrite strategy is fine for a student-scale dataset; if this
 * ever grew into thousands of records we'd switch to append-only with periodic
 * compaction or, more sensibly, a real database.
 */
public abstract class CsvRepository<T, K> implements Repository<T, K> {

    private final Path file;

    protected CsvRepository(Path dataDirectory, String fileName) {
        this.file = dataDirectory.resolve(fileName);
        ensureFileExists();
    }

    /** Subclass: serialise one entity to its CSV column list. Called per row when saving. */
    protected abstract List<String> encode(T entity);

    /** Subclass: deserialise one CSV column list back to an entity. Called per row when loading. */
    protected abstract T decode(List<String> fields);

    /** Subclass: extract the natural key from an entity (used for upsert + delete). */
    protected abstract K keyOf(T entity);

    /**
     * Subclass hook: optional CSV header row. Default is none.
     *
     * <p>If you return a non-empty list, that line is written first on save and
     * skipped on load. Headers are nice for humans reading the data files but
     * aren't strictly necessary.
     */
    protected List<String> header() {
        return List.of();
    }

    // ── Repository contract ──────────────────────────────────────────

    @Override
    public synchronized void save(T entity) {
        List<T> all = findAll();
        K key = keyOf(entity);
        boolean replaced = false;
        for (int i = 0; i < all.size(); i++) {
            if (keyOf(all.get(i)).equals(key)) {
                all.set(i, entity);
                replaced = true;
                break;
            }
        }
        if (!replaced) all.add(entity);
        writeAll(all);
    }

    @Override
    public synchronized void saveAll(List<T> entities) {
        writeAll(new ArrayList<>(entities));
    }

    @Override
    public synchronized Optional<T> findById(K key) {
        for (T entity : findAll()) {
            if (keyOf(entity).equals(key)) {
                return Optional.of(entity);
            }
        }
        return Optional.empty();
    }

    @Override
    public synchronized List<T> findAll() {
        try {
            List<String> lines = Files.readAllLines(file);
            List<T> out = new ArrayList<>();
            boolean skipHeader = !header().isEmpty();
            for (String line : lines) {
                if (line == null || line.isBlank()) continue;
                if (skipHeader) { skipHeader = false; continue; }
                try {
                    out.add(decode(CsvUtil.decode(line)));
                } catch (RuntimeException malformed) {
                    throw new DataAccessException(
                            "Malformed CSV row in " + file.getFileName() + ": " + line, malformed);
                }
            }
            return out;
        } catch (IOException e) {
            throw new DataAccessException("Failed to read " + file, e);
        }
    }

    @Override
    public synchronized boolean deleteById(K key) {
        List<T> all = findAll();
        boolean removed = all.removeIf(entity -> keyOf(entity).equals(key));
        if (removed) writeAll(all);
        return removed;
    }

    // ── internals ───────────────────────────────────────────────────

    private void writeAll(List<T> entities) {
        List<String> lines = new ArrayList<>(entities.size() + 1);
        if (!header().isEmpty()) lines.add(CsvUtil.encode(header()));
        for (T entity : entities) {
            lines.add(CsvUtil.encode(encode(entity)));
        }
        try {
            Files.write(file, lines,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException e) {
            throw new DataAccessException("Failed to write " + file, e);
        }
    }

    private void ensureFileExists() {
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) {
                Files.createFile(file);
            }
        } catch (IOException e) {
            throw new DataAccessException("Failed to initialise data file " + file, e);
        }
    }

    /** For tests / subclasses that need it. */
    protected Path file() {
        return file;
    }
}
