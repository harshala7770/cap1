package com.clinicqa.exception;

public class PatientAccessException extends RuntimeException {
    public PatientAccessException(String message) {
        super(message);
    }
}
