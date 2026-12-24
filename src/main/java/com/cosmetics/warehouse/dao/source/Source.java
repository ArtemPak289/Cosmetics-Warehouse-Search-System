package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.model.CosmeticProduct;

import java.io.BufferedReader;

/**
 * Generic interface defining the contract for product data sources and line parsers.
 *
 * @param <P> the type of {@link CosmeticProduct} produced by this source
 */
public interface Source<P extends CosmeticProduct> {

    /**
     * Returns the name or path of the underlying CSV/text data source.
     */
    String csvName();

    /**
     * Opens a UTF-8 {@link BufferedReader} for reading lines from this source.
     *
     * @throws DaoException if the underlying resource or file cannot be opened
     */
    BufferedReader openReader() throws DaoException;

    /**
     * Parses a single formatted CSV/text line into an entity instance.
     *
     * @param line non-empty data line
     * @return parsed entity instance
     */
    P parse(String line);
}

