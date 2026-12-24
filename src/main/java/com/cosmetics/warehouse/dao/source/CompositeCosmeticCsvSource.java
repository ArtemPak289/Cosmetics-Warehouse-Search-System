package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.ProductCategory;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

/**
 * Composite polymorphic CSV/text source capable of parsing heterogeneous {@link CosmeticProduct}
 * entries from a unified warehouse inventory file by delegating to category-specific sources.
 */
public final class CompositeCosmeticCsvSource extends AbstractCsvSource<CosmeticProduct> {
    private final Map<ProductCategory, Source<? extends CosmeticProduct>> delegates;

    public CompositeCosmeticCsvSource(String csvName) {
        super(csvName);
        this.delegates = createDelegates(csvName);
    }

    public CompositeCosmeticCsvSource(Path filePath) {
        super(filePath);
        this.delegates = createDelegates(filePath.toString());
    }

    private static Map<ProductCategory, Source<? extends CosmeticProduct>> createDelegates(String label) {
        Map<ProductCategory, Source<? extends CosmeticProduct>> map = new EnumMap<>(ProductCategory.class);
        map.put(ProductCategory.SKINCARE, new SkincareCsvSource(label));
        map.put(ProductCategory.MAKEUP, new MakeupCsvSource(label));
        map.put(ProductCategory.FRAGRANCE, new FragranceCsvSource(label));
        map.put(ProductCategory.HAIRCARE, new HaircareCsvSource(label));
        return Map.copyOf(map);
    }

    @Override
    public CosmeticProduct parse(String line) {
        String[] tokens = splitTokens(line);
        if (tokens.length < 2) {
            throw new IllegalArgumentException("Unified inventory line must start with category, found: " + tokens.length);
        }
        ProductCategory category = parseCategory(tokens[0]);
        Source<? extends CosmeticProduct> delegate = delegates.get(category);
        return delegate.parse(line);
    }
}

