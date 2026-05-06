package com.crs.repository;

import java.util.List;
import java.util.Optional;

/**
 * Generic CRUD interface — the abstraction every storage class implements.
 *
 * <p>Services depend on this interface, never on a concrete repository. That
 * means we can swap CSV for JSON, JDBC, or an in-memory test double without
 * touching service code. The repository owns persistence; the service owns
 * business logic; there's no leaking.
 *
 * @param <T>  the entity type
 * @param <K>  the key type (typically {@link String})
 */
public interface Repository<T, K> {

    /** Persist a new or existing entity. Implementations decide upsert semantics. */
    void save(T entity);

    /** Persist a batch — implementations may optimise (e.g. one file write). */
    void saveAll(List<T> entities);

    /** @return the entity with the given key, if present. */
    Optional<T> findById(K key);

    /** @return all entities. Order is not guaranteed unless an impl says otherwise. */
    List<T> findAll();

    /** Remove the entity with the given key. No-op if absent. Returns whether it existed. */
    boolean deleteById(K key);

    /** @return true if an entity with the given key exists. */
    default boolean existsById(K key) {
        return findById(key).isPresent();
    }

    /** @return the number of stored entities. */
    default long count() {
        return findAll().size();
    }
}
