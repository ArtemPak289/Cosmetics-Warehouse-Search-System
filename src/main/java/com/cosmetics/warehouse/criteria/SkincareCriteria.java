package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.SkinType;
import com.cosmetics.warehouse.model.SkincareProduct;

/**
 * Search criteria specifically for skincare products.
 */
public final class SkincareCriteria extends AbstractCosmeticCriteria {
    private final SkinType skinType;
    private final Integer minVolumeMl;
    private final Integer maxVolumeMl;
    private final Integer minSpf;
    private final Integer maxSpf;

    public SkincareCriteria(String id, String nameQuery, String brandName, String brandCountry,
                            Double minPrice, Double maxPrice,
                            Integer minQuantity, Integer maxQuantity,
                            SkinType skinType, Integer minVolumeMl, Integer maxVolumeMl,
                            Integer minSpf, Integer maxSpf) {
        super(id, nameQuery, brandName, brandCountry, minPrice, maxPrice, minQuantity, maxQuantity, ProductCategory.SKINCARE);
        VolumetricCriteria.validatePositiveRange(minVolumeMl, maxVolumeMl, "Volume");
        validateNonNegativeRange(minSpf, maxSpf, "SPF");
        this.skinType = skinType;
        this.minVolumeMl = minVolumeMl;
        this.maxVolumeMl = maxVolumeMl;
        this.minSpf = minSpf;
        this.maxSpf = maxSpf;
    }

    public SkincareCriteria(String id, String nameQuery, String brandName,
                            Double minPrice, Double maxPrice,
                            SkinType skinType, Integer minVolumeMl, Integer maxVolumeMl,
                            Integer minSpf, Integer maxSpf) {
        this(id, nameQuery, brandName, null, minPrice, maxPrice, null, null,
                skinType, minVolumeMl, maxVolumeMl, minSpf, maxSpf);
    }

    public static Builder builder() {
        return new Builder();
    }

    public SkinType getSkinType() {
        return skinType;
    }

    public Integer getMinVolumeMl() {
        return minVolumeMl;
    }

    public Integer getMaxVolumeMl() {
        return maxVolumeMl;
    }

    public Integer getMinSpf() {
        return minSpf;
    }

    public Integer getMaxSpf() {
        return maxSpf;
    }

    @Override
    public boolean matches(CosmeticProduct product) {
        if (!super.matches(product)) {
            return false;
        }
        if (!(product instanceof SkincareProduct skincare)) {
            return false;
        }
        if (skinType != null && skincare.getSkinType() != skinType && skincare.getSkinType() != SkinType.ALL) {
            return false;
        }
        if (minVolumeMl != null && skincare.getVolumeMl() < minVolumeMl) {
            return false;
        }
        if (maxVolumeMl != null && skincare.getVolumeMl() > maxVolumeMl) {
            return false;
        }
        if (minSpf != null && skincare.getSpf() < minSpf) {
            return false;
        }
        if (maxSpf != null && skincare.getSpf() > maxSpf) {
            return false;
        }
        return true;
    }

    public static final class Builder extends AbstractBuilder<SkincareCriteria, Builder> {
        private SkinType skinType;
        private Integer minVolumeMl;
        private Integer maxVolumeMl;
        private Integer minSpf;
        private Integer maxSpf;

        public Builder skinType(SkinType skinType) {
            this.skinType = skinType;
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

        public Builder minSpf(Integer minSpf) {
            this.minSpf = minSpf;
            return this;
        }

        public Builder maxSpf(Integer maxSpf) {
            this.maxSpf = maxSpf;
            return this;
        }

        public Builder spfRange(Range<Integer> range) {
            if (range == null) {
                throw new IllegalArgumentException("SPF range must not be null");
            }
            this.minSpf = range.from();
            this.maxSpf = range.to();
            return this;
        }

        @Override
        public SkincareCriteria build() {
            return new SkincareCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    skinType, minVolumeMl, maxVolumeMl, minSpf, maxSpf
            );
        }
    }
}
