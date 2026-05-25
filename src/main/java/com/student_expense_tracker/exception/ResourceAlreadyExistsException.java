package com.student_expense_tracker.exception;

/**
 * Exception thrown when a resource already exists (e.g., duplicate email).
 */
public class ResourceAlreadyExistsException extends RuntimeException {
    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
