package com.hexaware.matcharena.exception;

/**
 * Exception thrown when invalid data or validation constraints are violated.
 */
public class InvalidDataException extends Exception {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
