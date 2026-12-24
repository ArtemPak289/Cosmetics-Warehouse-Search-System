package com.cosmetics.warehouse.service;

import com.cosmetics.warehouse.model.CosmeticProduct;

import java.util.Comparator;

/**
 * Supported sort orders for listing warehouse inventory products.
 */
public enum SortOrder {
    ID_ASC(Comparator.comparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    ID_DESC(Comparator.comparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER).reversed()),
    NAME_ASC(Comparator.comparing(CosmeticProduct::getName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    NAME_DESC(Comparator.comparing(CosmeticProduct::getName, String.CASE_INSENSITIVE_ORDER).reversed()
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    PRICE_ASC(Comparator.comparingDouble(CosmeticProduct::getPrice)
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    PRICE_DESC(Comparator.comparingDouble(CosmeticProduct::getPrice).reversed()
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    QUANTITY_ASC(Comparator.comparingInt(CosmeticProduct::getQuantity)
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    QUANTITY_DESC(Comparator.comparingInt(CosmeticProduct::getQuantity).reversed()
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    TOTAL_COST_DESC(Comparator.comparingDouble(CosmeticProduct::getTotalCost).reversed()
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    CATEGORY_ASC(Comparator.comparing((CosmeticProduct p) -> p.getCategory().name())
            .thenComparing(CosmeticProduct::getId, String.CASE_INSENSITIVE_ORDER)),
    BRAND_ASC(Comparator.comparing((CosmeticProduct p) -> p.getBrand().getName(), String.CASE_INSENSITIVE_ORDER)
            .thenComparing(CosmeticProduct::getName, String.CASE_INSENSITIVE_ORDER));

    private final Comparator<CosmeticProduct> comparator;

    SortOrder(Comparator<CosmeticProduct> comparator) {
        this.comparator = comparator;
    }

    public Comparator<CosmeticProduct> getComparator() {
        return comparator;
    }

    /**
     * Parses a user-supplied sort order token (supports both exact enum names and shorthand aliases).
     */
    public static SortOrder fromString(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Sort order must not be null or blank");
        }
        String normalized = value.trim().toUpperCase().replace('-', '_');
        return switch (normalized) {
            case "ID" -> ID_ASC;
            case "NAME" -> NAME_ASC;
            case "PRICE" -> PRICE_ASC;
            case "QUANTITY", "QTY" -> QUANTITY_ASC;
            case "TOTAL", "TOTAL_COST" -> TOTAL_COST_DESC;
            case "CATEGORY" -> CATEGORY_ASC;
            case "BRAND" -> BRAND_ASC;
            default -> SortOrder.valueOf(normalized);
        };
    }
}
