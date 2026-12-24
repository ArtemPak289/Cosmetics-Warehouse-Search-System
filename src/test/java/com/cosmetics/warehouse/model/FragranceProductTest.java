package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FragranceProduct Tests")
class FragranceProductTest {

    private final Brand dior = new Brand("Dior", "France");

    @Test
    @DisplayName("Should create FragranceProduct via Builder and implement Volumetric")
    void testFragranceProductProperties() {
        FragranceProduct product = FragranceProduct.builder()
                .id("FR-001")
                .name("Sauvage")
                .brand(dior)
                .price(120.00)
                .quantity(8)
                .fragranceType(FragranceType.EAU_DE_PARFUM)
                .scentFamily("Woody Citrus")
                .volumeMl(100)
                .build();

        assertEquals("FR-001", product.getId());
        assertEquals("Sauvage", product.getName());
        assertEquals(dior, product.getBrand());
        assertEquals(120.00, product.getPrice());
        assertEquals(8, product.getQuantity());
        assertEquals(960.00, product.getTotalCost(), 0.0001);
        assertEquals(ProductCategory.FRAGRANCE, product.getCategory());
        assertEquals(FragranceType.EAU_DE_PARFUM, product.getFragranceType());
        assertEquals("Woody Citrus", product.getScentFamily());
        assertEquals(100, product.getVolumeMl());
        assertInstanceOf(Volumetric.class, product);
        assertTrue(product.toString().contains("Woody Citrus"));
    }

    @Test
    @DisplayName("Should enforce equals and hashCode contracts")
    void testFragranceEquality() {
        FragranceProduct p1 = new FragranceProduct("FR-01", "Perfume", dior, 100.0, 5, FragranceType.PARFUM, "Floral", 50);
        FragranceProduct p2 = new FragranceProduct("FR-01", "Perfume", dior, 100.0, 5, FragranceType.PARFUM, "Floral", 50);
        FragranceProduct p3 = new FragranceProduct("FR-02", "Perfume", dior, 100.0, 5, FragranceType.PARFUM, "Woody", 50);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
    }

    @Test
    @DisplayName("Should validate parameters and throw IllegalArgumentException on invalid input")
    void testFragranceValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                new FragranceProduct("FR-01", "Perfume", dior, 100.0, 5, null, "Floral", 50));
        assertThrows(IllegalArgumentException.class, () ->
                new FragranceProduct("FR-01", "Perfume", dior, 100.0, 5, FragranceType.PARFUM, "", 50));
        assertThrows(IllegalArgumentException.class, () ->
                new FragranceProduct("FR-01", "Perfume", dior, 100.0, 5, FragranceType.PARFUM, "Floral", -10));
    }
}
