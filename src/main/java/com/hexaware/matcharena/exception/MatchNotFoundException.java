package com.hexaware.matcharena.exception;

/**
 * Exception thrown when a requested match cannot be found in the system.
 */
public class MatchNotFoundException extends Exception {

    public MatchNotFoundException(String message) {
        super(message);
    }

    public MatchNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
