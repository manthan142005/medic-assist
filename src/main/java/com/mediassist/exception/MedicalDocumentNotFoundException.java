package com.mediassist.exception;

/**
 * Exception thrown when a requested medical document is not found.
 */
public class MedicalDocumentNotFoundException extends RuntimeException {

    public MedicalDocumentNotFoundException(String message) {
        super(message);
    }
}

