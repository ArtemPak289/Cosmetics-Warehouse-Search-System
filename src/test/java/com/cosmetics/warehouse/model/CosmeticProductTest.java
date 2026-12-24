package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CosmeticProduct Base Class Tests")
class CosmeticProductTest {

    private final Brand testBrand = new Brand("TestBrand", "France");

    private static class ConcreteProduct extends CosmeticProduct {
        public ConcreteProduct(String id, String name, Brand brand, double price, int quantity) {
            super(id, name, brand, price, quantity);
        }

        public ConcreteProduct(String id, String name, Brand brand, StockInfo stockInfo) {
            super(id, name, brand, stockInfo);
        }

        @Override
        public ProductCategory getCategory() {
            return ProductCategory.SKINCARE;
        }
    }

    @Test
    @DisplayName("Should initialize base product properties and calculate total stock cost")
    void testBaseProperties() {
        CosmeticProduct product = new ConcreteProduct("CP-01", "Product Name", testBrand, 20.00, 5);
        assertEquals("CP-01", product.getId());
        assertEquals("Product Name", product.getName());
        assertEquals(testBrand, product.getBrand());
        assertEquals(20.00, product.getPrice());
        assertEquals(5, product.getQuantity());
        assertTrue(product.isInStock());
        assertEquals(100.00, product.getTotalCost(), 0.0001);
        assertEquals(ProductCategory.SKINCARE, product.getCategory());
        assertTrue(product.toString().contains("CP-01"));
        assertTrue(product.toString().contains("Qty: 5"));
    }

    @Test
    @DisplayName("Should validate base product constructor parameters")
    void testBaseValidation() {
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct(null, "Name", testBrand, 10.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("  ", "Name", testBrand, 10.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("ID", null, testBrand, 10.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("ID", "   ", testBrand, 10.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("ID", "Name", null, 10.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("ID", "Name", testBrand, null));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("ID", "Name", testBrand, -1.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new ConcreteProduct("ID", "Name", testBrand, 10.0, -2));
    }
}
