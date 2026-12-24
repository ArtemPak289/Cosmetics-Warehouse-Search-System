package com.cosmetics.warehouse.service;

import java.io.Serial;

/**
 * Checked exception thrown by the Service layer when input validation fails
 * or an underlying Data Access Layer operation throws {@link com.cosmetics.warehouse.dao.DaoException}.
 */
public class ServiceException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(Throwable cause) {
        super(cause);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
