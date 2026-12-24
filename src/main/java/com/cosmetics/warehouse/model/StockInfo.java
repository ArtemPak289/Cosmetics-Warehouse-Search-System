package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable value object representing warehouse pricing and stock quantity.
 * Value object extracted from {@link CosmeticProduct} to keep entities cohesive.
 */
public final class StockInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final double price;
    private final int quantity;

    public StockInfo(double price, int quantity) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0.0) {
            throw new IllegalArgumentException("Price cannot be negative or invalid: " + price);
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative: " + quantity);
        }
        this.price = price;
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isInStock() {
        return quantity > 0;
    }

    /**
     * Calculates total inventory cost for this product entry (unit price * stock quantity).
     */
    public double getTotalCost() {
        return price * quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StockInfo stockInfo = (StockInfo) o;
        return Double.compare(stockInfo.price, price) == 0 && quantity == stockInfo.quantity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(price, quantity);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Price: $%.2f | Qty: %d | Total: $%.2f", price, quantity, getTotalCost());
    }
}

