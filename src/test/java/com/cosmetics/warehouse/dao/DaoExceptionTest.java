package com.cosmetics.warehouse.dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DaoException Tests")
class DaoExceptionTest {

    @Test
    @DisplayName("Should be a checked Exception (not RuntimeException) and preserve message and cause")
    void testCheckedDaoException() {
        assertTrue(Exception.class.isAssignableFrom(DaoException.class));
        assertFalse(RuntimeException.class.isAssignableFrom(DaoException.class),
                "DaoException must be a checked Exception");

        DaoException ex1 = new DaoException("Data error");
        assertEquals("Data error", ex1.getMessage());

        Throwable cause = new IllegalArgumentException("Root cause");
        DaoException ex2 = new DaoException("Data error with cause", cause);
        assertEquals("Data error with cause", ex2.getMessage());
        assertEquals(cause, ex2.getCause());

        DaoException ex3 = new DaoException(cause);
        assertEquals(cause, ex3.getCause());
    }
}
