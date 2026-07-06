package com.erasm.exception;

// Thrown for business-rule violations, e.g. an employee exceeding 100% total allocation.
public class AllocationException extends RuntimeException {
    public AllocationException(String message) {
        super(message);
    }
}
