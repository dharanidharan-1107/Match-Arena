package com.hexaware.matcharena.exception;

/**
 * Exception thrown when an attempt is made to insert a duplicate record (e.g., username or email).
 */
public class DuplicateEntryException extends Exception {

    public DuplicateEntryException(String message) {
        super(message);
    }

    public DuplicateEntryException(String message, Throwable cause) {
        super(message, cause);
    }
}
