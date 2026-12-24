package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.util.Objects;

/**
 * Immutable entity representing a haircare product (shampoos, conditioners, hair masks).
 */
public final class HaircareProduct extends CosmeticProduct implements Volumetric {
    @Serial
    private static final long serialVersionUID = 1L;

    private final HairType hairType;
    private final int volumeMl;
    private final boolean sulfateFree;

    public HaircareProduct(String id, String name, Brand brand, StockInfo stockInfo,
                           HairType hairType, int volumeMl, boolean sulfateFree) {
        super(id, name, brand, stockInfo);
        if (hairType == null) {
            throw new IllegalArgumentException("HairType must not be null");
        }
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be greater than zero: " + volumeMl);
        }
        this.hairType = hairType;
        this.volumeMl = volumeMl;
        this.sulfateFree = sulfateFree;
    }

    public HaircareProduct(String id, String name, Brand brand, double price, int quantity,
                           HairType hairType, int volumeMl, boolean sulfateFree) {
        this(id, name, brand, new StockInfo(price, quantity), hairType, volumeMl, sulfateFree);
    }

    public static Builder builder() {
        return new Builder();
    }

    public HairType getHairType() {
        return hairType;
    }

    @Override
    public int getVolumeMl() {
        return volumeMl;
    }

    public boolean isSulfateFree() {
        return sulfateFree;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.HAIRCARE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        HaircareProduct that = (HaircareProduct) o;
        return volumeMl == that.volumeMl &&
                sulfateFree == that.sulfateFree &&
                hairType == that.hairType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), hairType, volumeMl, sulfateFree);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Hair: %s | Volume: %d ml | Sulfate-Free: %s",
                hairType, volumeMl, sulfateFree ? "Yes" : "No");
    }

    public static final class Builder extends AbstractBuilder<HaircareProduct, Builder> {
        private HairType hairType;
        private int volumeMl;
        private boolean sulfateFree;

        public Builder hairType(HairType hairType) {
            this.hairType = hairType;
            return this;
        }

        public Builder volumeMl(int volumeMl) {
            this.volumeMl = volumeMl;
            return this;
        }

        public Builder sulfateFree(boolean sulfateFree) {
            this.sulfateFree = sulfateFree;
            return this;
        }

        @Override
        public HaircareProduct build() {
            return new HaircareProduct(id, name, brand, price, quantity, hairType, volumeMl, sulfateFree);
        }
    }
}
