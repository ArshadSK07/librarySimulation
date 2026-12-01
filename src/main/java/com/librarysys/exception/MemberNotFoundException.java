package com.librarysys.exception;

/**
 * Thrown when an operation references a member ID that does not exist.
 */
public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(String message) {
        super(message);
    }
}
