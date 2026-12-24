package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.util.Objects;

/**
 * Immutable entity representing a makeup product (lipstick, foundation, mascara).
 */
public final class MakeupProduct extends CosmeticProduct {
    @Serial
    private static final long serialVersionUID = 1L;

    private final ApplicationArea applicationArea;
    private final String shade;
    private final boolean waterproof;

    public MakeupProduct(String id, String name, Brand brand, StockInfo stockInfo,
                         ApplicationArea applicationArea, String shade, boolean waterproof) {
        super(id, name, brand, stockInfo);
        if (applicationArea == null) {
            throw new IllegalArgumentException("ApplicationArea must not be null");
        }
        if (shade == null || shade.isBlank()) {
            throw new IllegalArgumentException("Shade must not be null or blank");
        }
        this.applicationArea = applicationArea;
        this.shade = shade.trim();
        this.waterproof = waterproof;
    }

    public MakeupProduct(String id, String name, Brand brand, double price, int quantity,
                         ApplicationArea applicationArea, String shade, boolean waterproof) {
        this(id, name, brand, new StockInfo(price, quantity), applicationArea, shade, waterproof);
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

    public boolean isWaterproof() {
        return waterproof;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.MAKEUP;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        MakeupProduct that = (MakeupProduct) o;
        return waterproof == that.waterproof &&
                applicationArea == that.applicationArea &&
                Objects.equals(shade, that.shade);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), applicationArea, shade, waterproof);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Area: %s | Shade: %s | Waterproof: %s",
                applicationArea, shade, waterproof ? "Yes" : "No");
    }

    public static final class Builder extends AbstractBuilder<MakeupProduct, Builder> {
        private ApplicationArea applicationArea;
        private String shade;
        private boolean waterproof;

        public Builder applicationArea(ApplicationArea applicationArea) {
            this.applicationArea = applicationArea;
            return this;
        }

        public Builder shade(String shade) {
            this.shade = shade;
            return this;
        }

        public Builder waterproof(boolean waterproof) {
            this.waterproof = waterproof;
            return this;
        }

        @Override
        public MakeupProduct build() {
            return new MakeupProduct(id, name, brand, price, quantity, applicationArea, shade, waterproof);
        }
    }
}
