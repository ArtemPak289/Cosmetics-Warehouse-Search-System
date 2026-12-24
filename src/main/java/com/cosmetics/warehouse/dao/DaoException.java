package com.cosmetics.warehouse.dao;

import java.io.Serial;

/**
 * Checked exception thrown when a Data Access Layer operation or data parsing fails.
 * Must be handled or translated by higher architectural layers (e.g., Service layer).
 */
public class DaoException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public DaoException(String message) {
        super(message);
    }

    public DaoException(Throwable cause) {
        super(cause);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
