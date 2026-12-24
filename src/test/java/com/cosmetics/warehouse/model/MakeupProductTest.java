package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MakeupProduct Tests")
class MakeupProductTest {

    private final Brand mac = new Brand("M.A.C", "Canada");

    @Test
    @DisplayName("Should create MakeupProduct via Builder and getters")
    void testMakeupProductProperties() {
        MakeupProduct product = MakeupProduct.builder()
                .id("MK-001")
                .name("Matte Lipstick")
                .brand(mac)
                .price(23.00)
                .quantity(20)
                .applicationArea(ApplicationArea.LIPS)
                .shade("Ruby Woo")
                .waterproof(true)
                .build();

        assertEquals("MK-001", product.getId());
        assertEquals("Matte Lipstick", product.getName());
        assertEquals(mac, product.getBrand());
        assertEquals(23.00, product.getPrice());
        assertEquals(20, product.getQuantity());
        assertEquals(460.00, product.getTotalCost(), 0.0001);
        assertEquals(ProductCategory.MAKEUP, product.getCategory());
        assertEquals(ApplicationArea.LIPS, product.getApplicationArea());
        assertEquals("Ruby Woo", product.getShade());
        assertTrue(product.isWaterproof());
        assertTrue(product.toString().contains("Ruby Woo"));
    }

    @Test
    @DisplayName("Should enforce equals and hashCode contracts")
    void testMakeupEquality() {
        MakeupProduct p1 = new MakeupProduct("MK-01", "Lipstick", mac, 20.0, 10, ApplicationArea.LIPS, "Red", true);
        MakeupProduct p2 = new MakeupProduct("MK-01", "Lipstick", mac, 20.0, 10, ApplicationArea.LIPS, "Red", true);
        MakeupProduct p3 = new MakeupProduct("MK-02", "Lipstick", mac, 20.0, 10, ApplicationArea.LIPS, "Pink", false);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
    }

    @Test
    @DisplayName("Should validate parameters and throw IllegalArgumentException on invalid input")
    void testMakeupValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                new MakeupProduct("MK-01", "Lipstick", mac, 20.0, 10, null, "Red", true));
        assertThrows(IllegalArgumentException.class, () ->
                new MakeupProduct("MK-01", "Lipstick", mac, 20.0, 10, ApplicationArea.LIPS, "  ", true));
    }
}
