package com.uep.sors.exception;

/** A rule checked in a service (passwords match, email not taken) that belongs to one form field. */
public class FieldValidationException extends RuntimeException {
    private final String field;

    public FieldValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() { return field; }
}
