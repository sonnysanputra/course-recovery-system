package com.crs.exception;

/**
 * Root of the application's checked-exception-by-convention hierarchy.
 *
 * <p>All domain-level failures (validation, auth, persistence, etc.) extend this so
 * the UI layer can {@code catch (CrsException e)} once and present a friendly
 * message, rather than catching {@link Exception} and accidentally swallowing
 * unrelated runtime issues.
 *
 * <p>This is a {@code RuntimeException} so callers aren't forced to declare
 * {@code throws} on every method — but the convention is that anything calling
 * a service method should expect a {@code CrsException} and handle it.
 */
public class CrsException extends RuntimeException {

    public CrsException(String message) {
        super(message);
    }

    public CrsException(String message, Throwable cause) {
        super(message, cause);
    }
}
