package com.cosmetics.warehouse.dao;

import com.cosmetics.warehouse.criteria.Criteria;
import com.cosmetics.warehouse.dao.source.AbstractCsvSource;
import com.cosmetics.warehouse.dao.source.CompositeCosmeticCsvSource;
import com.cosmetics.warehouse.dao.source.Source;
import com.cosmetics.warehouse.model.CosmeticProduct;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * File/resource-backed DAO implementation reading inventory records via a pluggable {@link Source}.
 *
 * @param <P> the type of {@link CosmeticProduct} managed by this DAO
 */
public class FileCosmeticProductDao<P extends CosmeticProduct> extends AbstractCosmeticProductDao<P> {

    public FileCosmeticProductDao(Source<P> source) {
        super(source);
    }

    /**
     * Convenience factory creating a unified DAO backed by a classpath resource (e.g., {@code "inventory.csv"}).
     */
    public static FileCosmeticProductDao<CosmeticProduct> fromResource(String resourcePath) {
        return new FileCosmeticProductDao<>(new CompositeCosmeticCsvSource(resourcePath));
    }

    /**
     * Convenience factory creating a unified DAO backed by a filesystem {@link Path}.
     */
    public static FileCosmeticProductDao<CosmeticProduct> fromFile(Path filePath) {
        return new FileCosmeticProductDao<>(new CompositeCosmeticCsvSource(filePath));
    }

    @Override
    public List<P> find(Criteria<? super P> criteria) throws DaoException {
        Criteria<? super P> effectiveCriteria = (criteria != null) ? criteria : Criteria.any();
        List<P> matches = new ArrayList<>();

        try (BufferedReader reader = source.openReader()) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (AbstractCsvSource.isIgnorableLine(line)) {
                    continue;
                }
                try {
                    P product = source.parse(line.trim());
                    if (effectiveCriteria.matches(product)) {
                        matches.add(product);
                    }
                } catch (RuntimeException e) {
                    throw new DaoException(
                            "Error parsing " + source.csvName() + " at line " + lineNumber + ": \"" + line + "\"",
                            e
                    );
                }
            }
        } catch (IOException e) {
            throw new DaoException("Failed to read data source: " + source.csvName(), e);
        }

        return Collections.unmodifiableList(matches);
    }
}
