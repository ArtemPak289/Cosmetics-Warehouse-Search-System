package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.FragranceType;
import com.cosmetics.warehouse.model.ProductCategory;

/**
 * Search criteria specifically for fragrance products.
 */
public final class FragranceCriteria extends AbstractCosmeticCriteria {
    private final FragranceType fragranceType;
    private final String scentFamily;
    private final Integer minVolumeMl;
    private final Integer maxVolumeMl;

    public FragranceCriteria(String id, String nameQuery, String brandName, String brandCountry,
                             Double minPrice, Double maxPrice,
                             Integer minQuantity, Integer maxQuantity,
                             FragranceType fragranceType, String scentFamily,
                             Integer minVolumeMl, Integer maxVolumeMl) {
        super(id, nameQuery, brandName, brandCountry, minPrice, maxPrice, minQuantity, maxQuantity, ProductCategory.FRAGRANCE);
        VolumetricCriteria.validatePositiveRange(minVolumeMl, maxVolumeMl, "Volume");
        this.fragranceType = fragranceType;
        this.scentFamily = scentFamily;
        this.minVolumeMl = minVolumeMl;
        this.maxVolumeMl = maxVolumeMl;
    }

    public FragranceCriteria(String id, String nameQuery, String brandName,
                             Double minPrice, Double maxPrice,
                             FragranceType fragranceType, String scentFamily,
                             Integer minVolumeMl, Integer maxVolumeMl) {
        this(id, nameQuery, brandName, null, minPrice, maxPrice, null, null,
                fragranceType, scentFamily, minVolumeMl, maxVolumeMl);
    }

    public static Builder builder() {
        return new Builder();
    }

    public FragranceType getFragranceType() {
        return fragranceType;
    }

    public String getScentFamily() {
        return scentFamily;
    }

    public Integer getMinVolumeMl() {
        return minVolumeMl;
    }

    public Integer getMaxVolumeMl() {
        return maxVolumeMl;
    }

    @Override
    public boolean matches(CosmeticProduct product) {
        if (!super.matches(product)) {
            return false;
        }
        if (!(product instanceof FragranceProduct fragrance)) {
            return false;
        }
        if (fragranceType != null && fragrance.getFragranceType() != fragranceType) {
            return false;
        }
        if (scentFamily != null && !scentFamily.isBlank() &&
                !fragrance.getScentFamily().toLowerCase().contains(scentFamily.trim().toLowerCase())) {
            return false;
        }
        if (minVolumeMl != null && fragrance.getVolumeMl() < minVolumeMl) {
            return false;
        }
        if (maxVolumeMl != null && fragrance.getVolumeMl() > maxVolumeMl) {
            return false;
        }
        return true;
    }

    public static final class Builder extends AbstractBuilder<FragranceCriteria, Builder> {
        private FragranceType fragranceType;
        private String scentFamily;
        private Integer minVolumeMl;
        private Integer maxVolumeMl;

        public Builder fragranceType(FragranceType fragranceType) {
            this.fragranceType = fragranceType;
            return this;
        }

        public Builder scentFamily(String scentFamily) {
            this.scentFamily = scentFamily;
            return this;
        }

        public Builder minVolumeMl(Integer minVolumeMl) {
            this.minVolumeMl = minVolumeMl;
            return this;
        }

        public Builder maxVolumeMl(Integer maxVolumeMl) {
            this.maxVolumeMl = maxVolumeMl;
            return this;
        }

        public Builder volumeRange(Range<Integer> range) {
            if (range == null) {
                throw new IllegalArgumentException("Volume range must not be null");
            }
            this.minVolumeMl = range.from();
            this.maxVolumeMl = range.to();
            return this;
        }

        @Override
        public FragranceCriteria build() {
            return new FragranceCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    fragranceType, scentFamily, minVolumeMl, maxVolumeMl
            );
        }
    }
}
