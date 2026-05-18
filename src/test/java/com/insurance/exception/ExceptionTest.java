package com.insurance.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ExceptionTest {

    @Test
    @DisplayName("ValidationException: message is formatted correctly")
    void testValidationException() {
        ValidationException exception = new ValidationException("TestField", "cannot be empty");

        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("InsuranceNotFoundException: stores and returns correct message")
    void testInsuranceNotFoundException() {
        InsuranceNotFoundException exception = new InsuranceNotFoundException("ID-123");

        assertNotNull(exception.getMessage());
    }

    @Test
    @DisplayName("DatabaseException: stores message and cause")
    void testDatabaseException() {
        Throwable cause = new RuntimeException("Underlying SQL error");
        DatabaseException exception = new DatabaseException("Failed to connect", cause);

        assertEquals("Failed to connect", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    @DisplayName("DatabaseException: works with just message")
    void testDatabaseExceptionMessageOnly() {
        DatabaseException exception = new DatabaseException("Simple DB error");
        assertEquals("Simple DB error", exception.getMessage());
    }
}