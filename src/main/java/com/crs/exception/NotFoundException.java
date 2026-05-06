package com.crs.exception;

/** Thrown when a lookup by id/key returns no result. */
public class NotFoundException extends CrsException {
    public NotFoundException(String message) { super(message); }
}
