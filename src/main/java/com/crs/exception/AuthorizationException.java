package com.crs.exception;

/** Thrown when an authenticated user attempts an action they don't have permission for. */
public class AuthorizationException extends CrsException {
    public AuthorizationException(String message) { super(message); }
}
