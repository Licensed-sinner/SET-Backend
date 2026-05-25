package com.student_expense_tracker.exception;

/**
 * Exception thrown when invalid budget operation is performed.
 */
public class InvalidBudgetException extends RuntimeException {
    public InvalidBudgetException(String message) {
        super(message);
    }

    public InvalidBudgetException(String message, Throwable cause) {
        super(message, cause);
    }
}
