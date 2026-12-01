package com.librarysys.exception;

/**
 * Thrown when a requested book does not exist or has zero available copies.
 */
public class BookNotAvailableException extends RuntimeException {
    public BookNotAvailableException(String message) {
        super(message);
    }
}
