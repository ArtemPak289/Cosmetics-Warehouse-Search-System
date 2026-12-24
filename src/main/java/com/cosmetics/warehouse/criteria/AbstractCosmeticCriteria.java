package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.ProductCategory;

/**
 * Abstract base search criteria matching common attributes of {@link CosmeticProduct}.
 */
public abstract class AbstractCosmeticCriteria implements Criteria<CosmeticProduct> {
    private final String id;
    private final String nameQuery;
    private final String brandName;
    private final String brandCountry;
    private final Double minPrice;
    private final Double maxPrice;
    private final Integer minQuantity;
    private final Integer maxQuantity;
    private final ProductCategory category;

    protected AbstractCosmeticCriteria(String id, String nameQuery, String brandName, String brandCountry,
                                       Double minPrice, Double maxPrice,
                                       Integer minQuantity, Integer maxQuantity,
                                       ProductCategory category) {
        validateDoubleRange(minPrice, maxPrice, "Price");
        validateNonNegativeRange(minQuantity, maxQuantity, "Quantity");
        this.id = id;
        this.nameQuery = nameQuery;
        this.brandName = brandName;
        this.brandCountry = brandCountry;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.minQuantity = minQuantity;
        this.maxQuantity = maxQuantity;
        this.category = category;
    }

    protected static void validateDoubleRange(Double min, Double max, String fieldName) {
        if (min != null && (Double.isNaN(min) || Double.isInfinite(min) || min < 0.0)) {
            throw new IllegalArgumentException(fieldName + " minimum cannot be negative or invalid: " + min);
        }
        if (max != null && (Double.isNaN(max) || Double.isInfinite(max) || max < 0.0)) {
            throw new IllegalArgumentException(fieldName + " maximum cannot be negative or invalid: " + max);
        }
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(fieldName + " min (" + min + ") must not exceed max (" + max + ")");
        }
    }

    protected static void validateNonNegativeRange(Integer min, Integer max, String fieldName) {
        if (min != null && min < 0) {
            throw new IllegalArgumentException(fieldName + " minimum cannot be negative: " + min);
        }
        if (max != null && max < 0) {
            throw new IllegalArgumentException(fieldName + " maximum cannot be negative: " + max);
        }
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(fieldName + " min (" + min + ") must not exceed max (" + max + ")");
        }
    }

    public final String getId() {
        return id;
    }

    public final String getNameQuery() {
        return nameQuery;
    }

    public final String getBrandName() {
        return brandName;
    }

    public final String getBrandCountry() {
        return brandCountry;
    }

    public final Double getMinPrice() {
        return minPrice;
    }

    public final Double getMaxPrice() {
        return maxPrice;
    }

    public final Integer getMinQuantity() {
        return minQuantity;
    }

    public final Integer getMaxQuantity() {
        return maxQuantity;
    }

    public final ProductCategory getCategory() {
        return category;
    }

    @Override
    public boolean matches(CosmeticProduct product) {
        if (product == null) {
            return false;
        }
        if (id != null && !id.isBlank() && !product.getId().equalsIgnoreCase(id.trim())) {
            return false;
        }
        if (nameQuery != null && !nameQuery.isBlank() &&
                !product.getName().toLowerCase().contains(nameQuery.trim().toLowerCase())) {
            return false;
        }
        if (brandName != null && !brandName.isBlank() &&
                !product.getBrand().getName().toLowerCase().contains(brandName.trim().toLowerCase())) {
            return false;
        }
        if (brandCountry != null && !brandCountry.isBlank() &&
                !product.getBrand().getCountry().equalsIgnoreCase(brandCountry.trim())) {
            return false;
        }
        if (minPrice != null && product.getPrice() < minPrice) {
            return false;
        }
        if (maxPrice != null && product.getPrice() > maxPrice) {
            return false;
        }
        if (minQuantity != null && product.getQuantity() < minQuantity) {
            return false;
        }
        if (maxQuantity != null && product.getQuantity() > maxQuantity) {
            return false;
        }
        if (category != null && product.getCategory() != category) {
            return false;
        }
        return true;
    }

    /**
     * Generic self-typed base builder inherited by concrete criteria builders.
     */
    @SuppressWarnings("unchecked")
    public abstract static class AbstractBuilder<C extends AbstractCosmeticCriteria, B extends AbstractBuilder<C, B>> {
        protected String id;
        protected String nameQuery;
        protected String brandName;
        protected String brandCountry;
        protected Double minPrice;
        protected Double maxPrice;
        protected Integer minQuantity;
        protected Integer maxQuantity;

        public B id(String id) {
            this.id = id;
            return (B) this;
        }

        public B nameQuery(String nameQuery) {
            this.nameQuery = nameQuery;
            return (B) this;
        }

        public B brandName(String brandName) {
            this.brandName = brandName;
            return (B) this;
        }

        public B brandCountry(String brandCountry) {
            this.brandCountry = brandCountry;
            return (B) this;
        }

        public B minPrice(Double minPrice) {
            this.minPrice = minPrice;
            return (B) this;
        }

        public B maxPrice(Double maxPrice) {
            this.maxPrice = maxPrice;
            return (B) this;
        }

        public B priceRange(Range<Double> range) {
            if (range == null) {
                throw new IllegalArgumentException("Price range must not be null");
            }
            this.minPrice = range.from();
            this.maxPrice = range.to();
            return (B) this;
        }

        public B minQuantity(Integer minQuantity) {
            this.minQuantity = minQuantity;
            return (B) this;
        }

        public B maxQuantity(Integer maxQuantity) {
            this.maxQuantity = maxQuantity;
            return (B) this;
        }

        public B quantityRange(Range<Integer> range) {
            if (range == null) {
                throw new IllegalArgumentException("Quantity range must not be null");
            }
            this.minQuantity = range.from();
            this.maxQuantity = range.to();
            return (B) this;
        }

        public abstract C build();
    }
}

