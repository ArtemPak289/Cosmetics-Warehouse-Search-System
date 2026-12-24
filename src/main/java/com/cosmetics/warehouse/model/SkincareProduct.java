package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.util.Objects;

/**
 * Immutable entity representing a skincare product (creams, serums, cleansers).
 */
public final class SkincareProduct extends CosmeticProduct implements Volumetric {
    @Serial
    private static final long serialVersionUID = 1L;

    private final SkinType skinType;
    private final int volumeMl;
    private final int spf;

    public SkincareProduct(String id, String name, Brand brand, StockInfo stockInfo,
                           SkinType skinType, int volumeMl, int spf) {
        super(id, name, brand, stockInfo);
        if (skinType == null) {
            throw new IllegalArgumentException("SkinType must not be null");
        }
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be greater than zero: " + volumeMl);
        }
        if (spf < 0) {
            throw new IllegalArgumentException("SPF cannot be negative: " + spf);
        }
        this.skinType = skinType;
        this.volumeMl = volumeMl;
        this.spf = spf;
    }

    public SkincareProduct(String id, String name, Brand brand, double price, int quantity,
                           SkinType skinType, int volumeMl, int spf) {
        this(id, name, brand, new StockInfo(price, quantity), skinType, volumeMl, spf);
    }

    public static Builder builder() {
        return new Builder();
    }

    public SkinType getSkinType() {
        return skinType;
    }

    @Override
    public int getVolumeMl() {
        return volumeMl;
    }

    public int getSpf() {
        return spf;
    }

    @Override
    public ProductCategory getCategory() {
        return ProductCategory.SKINCARE;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        SkincareProduct that = (SkincareProduct) o;
        return volumeMl == that.volumeMl &&
                spf == that.spf &&
                skinType == that.skinType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), skinType, volumeMl, spf);
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Skin: %s | Volume: %d ml | SPF: %d",
                skinType, volumeMl, spf);
    }

    public static final class Builder extends AbstractBuilder<SkincareProduct, Builder> {
        private SkinType skinType;
        private int volumeMl;
        private int spf;

        public Builder skinType(SkinType skinType) {
            this.skinType = skinType;
            return this;
        }

        public Builder volumeMl(int volumeMl) {
            this.volumeMl = volumeMl;
            return this;
        }

        public Builder spf(int spf) {
            this.spf = spf;
            return this;
        }

        @Override
        public SkincareProduct build() {
            return new SkincareProduct(id, name, brand, price, quantity, skinType, volumeMl, spf);
        }
    }
}
