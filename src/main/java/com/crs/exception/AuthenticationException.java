package com.crs.exception;

/** Thrown when login fails — bad credentials, deactivated account, missing user, etc. */
public class AuthenticationException extends CrsException {
    public AuthenticationException(String message) { super(message); }
}
