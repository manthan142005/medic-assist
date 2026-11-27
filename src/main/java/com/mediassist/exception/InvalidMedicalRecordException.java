package com.mediassist.exception;

/**
 * Exception thrown when medical record or prescription input or transitions are invalid.
 */
public class InvalidMedicalRecordException extends RuntimeException {

    public InvalidMedicalRecordException(String message) {
        super(message);
    }
}

