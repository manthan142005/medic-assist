package com.mediassist.exception;

/**
 * Exception thrown when a requested medical record cannot be found.
 */
public class MedicalRecordNotFoundException extends RuntimeException {

    public MedicalRecordNotFoundException(String message) {
        super(message);
    }
}

