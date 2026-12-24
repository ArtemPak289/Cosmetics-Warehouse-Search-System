package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StockInfo Tests")
class StockInfoTest {

    @Test
    @DisplayName("Should store price and quantity and compute total cost")
    void testStockInfoCalculations() {
        StockInfo stock = new StockInfo(15.50, 4);
        assertEquals(15.50, stock.getPrice());
        assertEquals(4, stock.getQuantity());
        assertTrue(stock.isInStock());
        assertEquals(62.00, stock.getTotalCost(), 0.0001);
        assertTrue(stock.toString().contains("62.00") || stock.toString().contains("62,00"));

        StockInfo outOfStock = new StockInfo(10.0, 0);
        assertFalse(outOfStock.isInStock());
        assertEquals(0.0, outOfStock.getTotalCost(), 0.0001);
    }

    @Test
    @DisplayName("Should support equals, hashCode, and Java serialization")
    void testEqualityAndSerialization() throws IOException, ClassNotFoundException {
        StockInfo s1 = new StockInfo(25.0, 10);
        StockInfo s2 = new StockInfo(25.0, 10);
        StockInfo s3 = new StockInfo(25.0, 5);

        assertEquals(s1, s2);
        assertEquals(s1.hashCode(), s2.hashCode());
        assertNotEquals(s1, s3);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(s1);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            StockInfo deserialized = (StockInfo) ois.readObject();
            assertEquals(s1, deserialized);
        }
    }

    @Test
    @DisplayName("Should reject negative or invalid price and quantity")
    void testValidation() {
        assertThrows(IllegalArgumentException.class, () -> new StockInfo(-0.01, 5));
        assertThrows(IllegalArgumentException.class, () -> new StockInfo(Double.NaN, 5));
        assertThrows(IllegalArgumentException.class, () -> new StockInfo(Double.POSITIVE_INFINITY, 5));
        assertThrows(IllegalArgumentException.class, () -> new StockInfo(10.0, -1));
    }
}

