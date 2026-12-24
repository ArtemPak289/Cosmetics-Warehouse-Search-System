package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class for all cosmetic products in the warehouse.
 * Follows the immutable class design pattern and implements {@link Serializable}.
 */
public abstract class CosmeticProduct implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final Brand brand;
    private final StockInfo stockInfo;

    protected CosmeticProduct(String id, String name, Brand brand, StockInfo stockInfo) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Product ID must not be null or blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be null or blank");
        }
        if (brand == null) {
            throw new IllegalArgumentException("Brand must not be null");
        }
        if (stockInfo == null) {
            throw new IllegalArgumentException("StockInfo must not be null");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.brand = brand;
        this.stockInfo = stockInfo;
    }

    protected CosmeticProduct(String id, String name, Brand brand, double price, int quantity) {
        this(id, name, brand, new StockInfo(price, quantity));
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final Brand getBrand() {
        return brand;
    }

    public final StockInfo getStockInfo() {
        return stockInfo;
    }

    public final double getPrice() {
        return stockInfo.getPrice();
    }

    public final int getQuantity() {
        return stockInfo.getQuantity();
    }

    public final boolean isInStock() {
        return stockInfo.isInStock();
    }

    /**
     * Calculates the total cost of the stock on hand (price * quantity).
     */
    public final double getTotalCost() {
        return stockInfo.getTotalCost();
    }

    /**
     * Polymorphic method to get the product category.
     */
    public abstract ProductCategory getCategory();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CosmeticProduct that = (CosmeticProduct) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                Objects.equals(brand, that.brand) &&
                Objects.equals(stockInfo, that.stockInfo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, brand, stockInfo);
    }

    @Override
    public String toString() {
        return String.format("[%s] ID: %s | %s | Brand: %s | %s",
                getCategory(), id, name, brand, stockInfo);
    }

    /**
     * Generic self-typed base builder for immutable {@link CosmeticProduct} subclasses.
     */
    @SuppressWarnings("unchecked")
    public abstract static class AbstractBuilder<P extends CosmeticProduct, B extends AbstractBuilder<P, B>> {
        protected String id;
        protected String name;
        protected Brand brand;
        protected double price;
        protected int quantity;

        public B id(String id) {
            this.id = id;
            return (B) this;
        }

        public B name(String name) {
            this.name = name;
            return (B) this;
        }

        public B brand(Brand brand) {
            this.brand = brand;
            return (B) this;
        }

        public B price(double price) {
            this.price = price;
            return (B) this;
        }

        public B quantity(int quantity) {
            this.quantity = quantity;
            return (B) this;
        }

        public B stockInfo(StockInfo stockInfo) {
            if (stockInfo == null) {
                throw new IllegalArgumentException("StockInfo must not be null");
            }
            this.price = stockInfo.getPrice();
            this.quantity = stockInfo.getQuantity();
            return (B) this;
        }

        public abstract P build();
    }
}
