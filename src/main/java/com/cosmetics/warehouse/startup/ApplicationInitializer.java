package com.cosmetics.warehouse.startup;

import com.cosmetics.warehouse.dao.DaoException;

/**
 * Startup layer contract responsible for initializing application layers and data sources before launch.
 */
public interface ApplicationInitializer {

    /**
     * Initializes DAO, Service, Controller, and View factories.
     *
     * @param args command-line arguments (optional custom inventory file path at {@code args[0]})
     * @throws DaoException if the inventory data source cannot be opened or parsed
     */
    void init(String[] args) throws DaoException;
}
