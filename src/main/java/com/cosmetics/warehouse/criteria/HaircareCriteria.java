package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.HairType;
import com.cosmetics.warehouse.model.HaircareProduct;
import com.cosmetics.warehouse.model.ProductCategory;

/**
 * Search criteria specifically for haircare products.
 */
public final class HaircareCriteria extends AbstractCosmeticCriteria {
    private final HairType hairType;
    private final Integer minVolumeMl;
    private final Integer maxVolumeMl;
    private final Boolean sulfateFree;

    public HaircareCriteria(String id, String nameQuery, String brandName, String brandCountry,
                            Double minPrice, Double maxPrice,
                            Integer minQuantity, Integer maxQuantity,
                            HairType hairType, Integer minVolumeMl, Integer maxVolumeMl,
                            Boolean sulfateFree) {
        super(id, nameQuery, brandName, brandCountry, minPrice, maxPrice, minQuantity, maxQuantity, ProductCategory.HAIRCARE);
        VolumetricCriteria.validatePositiveRange(minVolumeMl, maxVolumeMl, "Volume");
        this.hairType = hairType;
        this.minVolumeMl = minVolumeMl;
        this.maxVolumeMl = maxVolumeMl;
        this.sulfateFree = sulfateFree;
    }

    public HaircareCriteria(String id, String nameQuery, String brandName,
                            Double minPrice, Double maxPrice,
                            HairType hairType, Integer minVolumeMl, Integer maxVolumeMl,
                            Boolean sulfateFree) {
        this(id, nameQuery, brandName, null, minPrice, maxPrice, null, null,
                hairType, minVolumeMl, maxVolumeMl, sulfateFree);
    }

    public static Builder builder() {
        return new Builder();
    }

    public HairType getHairType() {
        return hairType;
    }

    public Integer getMinVolumeMl() {
        return minVolumeMl;
    }

    public Integer getMaxVolumeMl() {
        return maxVolumeMl;
    }

    public Boolean getSulfateFree() {
        return sulfateFree;
    }

    @Override
    public boolean matches(CosmeticProduct product) {
        if (!super.matches(product)) {
            return false;
        }
        if (!(product instanceof HaircareProduct haircare)) {
            return false;
        }
        if (hairType != null && haircare.getHairType() != hairType && haircare.getHairType() != HairType.ALL) {
            return false;
        }
        if (minVolumeMl != null && haircare.getVolumeMl() < minVolumeMl) {
            return false;
        }
        if (maxVolumeMl != null && haircare.getVolumeMl() > maxVolumeMl) {
            return false;
        }
        if (sulfateFree != null && haircare.isSulfateFree() != sulfateFree) {
            return false;
        }
        return true;
    }

    public static final class Builder extends AbstractBuilder<HaircareCriteria, Builder> {
        private HairType hairType;
        private Integer minVolumeMl;
        private Integer maxVolumeMl;
        private Boolean sulfateFree;

        public Builder hairType(HairType hairType) {
            this.hairType = hairType;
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

        public Builder sulfateFree(Boolean sulfateFree) {
            this.sulfateFree = sulfateFree;
            return this;
        }

        @Override
        public HaircareCriteria build() {
            return new HaircareCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    hairType, minVolumeMl, maxVolumeMl, sulfateFree
            );
        }
    }
}
