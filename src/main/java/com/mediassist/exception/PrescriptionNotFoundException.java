package com.mediassist.exception;

/**
 * Exception thrown when a requested prescription cannot be found.
 */
public class PrescriptionNotFoundException extends RuntimeException {

    public PrescriptionNotFoundException(String message) {
        super(message);
    }
}

