package com.insurance.exception;

public class InsuranceNotFoundException extends RuntimeException {

    public InsuranceNotFoundException(String id) {
        super("Insurance not found with id: " + id);
    }

    public InsuranceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
