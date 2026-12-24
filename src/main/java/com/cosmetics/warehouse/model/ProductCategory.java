package com.cosmetics.warehouse.model;

public enum ProductCategory {
    SKINCARE("Skincare"),
    MAKEUP("Makeup"),
    FRAGRANCE("Fragrance"),
    HAIRCARE("Haircare");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
