package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.ProductCategory;

/**
 * General search criteria for cosmetic products across any category.
 */
public final class CosmeticProductCriteria extends AbstractCosmeticCriteria {

    public CosmeticProductCriteria(String id, String nameQuery, String brandName, String brandCountry,
                                   Double minPrice, Double maxPrice,
                                   Integer minQuantity, Integer maxQuantity,
                                   ProductCategory category) {
        super(id, nameQuery, brandName, brandCountry, minPrice, maxPrice, minQuantity, maxQuantity, category);
    }

    public CosmeticProductCriteria(String id, String nameQuery, String brandName,
                                   Double minPrice, Double maxPrice, ProductCategory category) {
        this(id, nameQuery, brandName, null, minPrice, maxPrice, null, null, category);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder extends AbstractBuilder<CosmeticProductCriteria, Builder> {
        private ProductCategory category;

        public Builder category(ProductCategory category) {
            this.category = category;
            return this;
        }

        @Override
        public CosmeticProductCriteria build() {
            return new CosmeticProductCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity, category
            );
        }
    }
}
