package com.crs.exception;

/**
 * Thrown when persistence operations fail (file IO error, malformed CSV row, etc.).
 *
 * <p>Wrap the original {@link java.io.IOException} or parse error as the cause.
 */
public class DataAccessException extends CrsException {
    public DataAccessException(String message)                       { super(message); }
    public DataAccessException(String message, Throwable cause)      { super(message, cause); }
}
