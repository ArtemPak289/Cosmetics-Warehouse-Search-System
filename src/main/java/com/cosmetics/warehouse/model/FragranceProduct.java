package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.util.Objects;

/**
 * Immutable entity representing a fragrance product (perfumes, colognes).
 */
public final class FragranceProduct extends CosmeticProduct implements Volumetric {
    @Serial
    private static final long serialVersionUID = 1L;

    private final FragranceType fragranceType;
    private final String scentFamily;
    private final int volumeMl;

    public FragranceProduct(String id, String name, Brand brand, StockInfo stockInfo,
                            FragranceType fragranceType, String scentFamily, int volumeMl) {
        super(id, name, brand, stockInfo);
        if (fragranceType == null) {
            throw new IllegalArgumentException("FragranceType must not be null");
        }
        if (scentFamily == null || scentFamily.isBlank()) {
            throw new IllegalArgumentException("ScentFamily must not be null or blank");
        }
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be greater than zero: " + volumeMl);
        }
        this.fragranceType = fragranceType;
        this.scentFamily = scentFamily.trim();
        this.volumeMl = volumeMl;
    }

    public FragranceProduct(String id, String name, Brand brand, double price, int quantity,
                            FragranceType fragranceType, String scentFamily, int volumeMl) {
        this(id, name, brand, new StockInfo(price, quantity), fragranceType, scentFamily, volumeMl);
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

    @Override
    public int getVolumeMl() {
        return volumeMl;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.FRAGRANCE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        FragranceProduct that = (FragranceProduct) o;
        return volumeMl == that.volumeMl &&
                fragranceType == that.fragranceType &&
                Objects.equals(scentFamily, that.scentFamily);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fragranceType, scentFamily, volumeMl);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Type: %s | Scent: %s | Volume: %d ml",
                fragranceType, scentFamily, volumeMl);
    }

    public static final class Builder extends AbstractBuilder<FragranceProduct, Builder> {
        private FragranceType fragranceType;
        private String scentFamily;
        private int volumeMl;

        public Builder fragranceType(FragranceType fragranceType) {
            this.fragranceType = fragranceType;
            return this;
        }

        public Builder scentFamily(String scentFamily) {
            this.scentFamily = scentFamily;
            return this;
        }

        public Builder volumeMl(int volumeMl) {
            this.volumeMl = volumeMl;
            return this;
        }

        @Override
        public FragranceProduct build() {
            return new FragranceProduct(id, name, brand, price, quantity, fragranceType, scentFamily, volumeMl);
        }
    }
}
