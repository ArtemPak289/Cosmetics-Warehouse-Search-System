package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.ApplicationArea;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.ProductCategory;

/**
 * Search criteria specifically for makeup products.
 */
public final class MakeupCriteria extends AbstractCosmeticCriteria {
    private final ApplicationArea applicationArea;
    private final String shade;
    private final Boolean waterproof;

    public MakeupCriteria(String id, String nameQuery, String brandName, String brandCountry,
                          Double minPrice, Double maxPrice,
                          Integer minQuantity, Integer maxQuantity,
                          ApplicationArea applicationArea, String shade, Boolean waterproof) {
        super(id, nameQuery, brandName, brandCountry, minPrice, maxPrice, minQuantity, maxQuantity, ProductCategory.MAKEUP);
        this.applicationArea = applicationArea;
        this.shade = shade;
        this.waterproof = waterproof;
    }

    public MakeupCriteria(String id, String nameQuery, String brandName,
                          Double minPrice, Double maxPrice,
                          ApplicationArea applicationArea, String shade, Boolean waterproof) {
        this(id, nameQuery, brandName, null, minPrice, maxPrice, null, null,
                applicationArea, shade, waterproof);
    }

    public static Builder builder() {
        return new Builder();
    }

    public ApplicationArea getApplicationArea() {
        return applicationArea;
    }

    public String getShade() {
        return shade;
    }

    public Boolean getWaterproof() {
        return waterproof;
    }

    @Override
    public boolean matches(CosmeticProduct product) {
        if (!super.matches(product)) {
            return false;
        }
        if (!(product instanceof MakeupProduct makeup)) {
            return false;
        }
        if (applicationArea != null && makeup.getApplicationArea() != applicationArea) {
            return false;
        }
        if (shade != null && !shade.isBlank() &&
                !makeup.getShade().toLowerCase().contains(shade.trim().toLowerCase())) {
            return false;
        }
        if (waterproof != null && makeup.isWaterproof() != waterproof) {
            return false;
        }
        return true;
    }

    public static final class Builder extends AbstractBuilder<MakeupCriteria, Builder> {
        private ApplicationArea applicationArea;
        private String shade;
        private Boolean waterproof;

        public Builder applicationArea(ApplicationArea applicationArea) {
            this.applicationArea = applicationArea;
            return this;
        }

        public Builder shade(String shade) {
            this.shade = shade;
            return this;
        }

        public Builder waterproof(Boolean waterproof) {
            this.waterproof = waterproof;
            return this;
        }

        @Override
        public MakeupCriteria build() {
            return new MakeupCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    applicationArea, shade, waterproof
            );
        }
    }
}
