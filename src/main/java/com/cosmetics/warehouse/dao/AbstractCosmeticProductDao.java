package com.cosmetics.warehouse.dao;

import com.cosmetics.warehouse.dao.source.Source;
import com.cosmetics.warehouse.model.CosmeticProduct;

/**
 * Abstract base DAO tying a {@link CosmeticProductDao} implementation to a typed {@link Source}.
 *
 * @param <P> the type of {@link CosmeticProduct} managed by this DAO
 */
public abstract class AbstractCosmeticProductDao<P extends CosmeticProduct> implements CosmeticProductDao<P> {
    protected final Source<P> source;

    protected AbstractCosmeticProductDao(Source<P> source) {
        if (source == null) {
            throw new IllegalArgumentException("Source must not be null");
        }
        this.source = source;
    }

    public final Source<P> getSource() {
        return source;
    }
}

