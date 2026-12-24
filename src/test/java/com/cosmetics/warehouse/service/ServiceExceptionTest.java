package com.cosmetics.warehouse.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ServiceException Tests")
class ServiceExceptionTest {

    @Test
    @DisplayName("Should be a checked Exception (not RuntimeException) and preserve message and cause")
    void testCheckedServiceException() {
        assertTrue(Exception.class.isAssignableFrom(ServiceException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(ServiceException.class),
                "ServiceException must be a checked Exception");

        ServiceException ex1 = new ServiceException("Validation failed");
        assertEquals("Validation failed", ex1.getMessage());

        Throwable cause = new IllegalArgumentException("Bad input");
        ServiceException ex2 = new ServiceException("Service failure", cause);
        assertEquals("Service failure", ex2.getMessage());
        assertEquals(cause, ex2.getCause());

        ServiceException ex3 = new ServiceException(cause);
        assertEquals(cause, ex3.getCause());
    }
}
