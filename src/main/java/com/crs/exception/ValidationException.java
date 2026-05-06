package com.crs.exception;

/** Thrown when user input fails business-rule validation. */
public class ValidationException extends CrsException {
    public ValidationException(String message) { super(message); }
}
