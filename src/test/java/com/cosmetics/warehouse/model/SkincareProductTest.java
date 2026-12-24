package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SkincareProduct Tests")
class SkincareProductTest {

    private final Brand cerave = new Brand("CeraVe", "USA");

    @Test
    @DisplayName("Should create SkincareProduct via constructor and Builder")
    void testSkincareProductProperties() {
        SkincareProduct product = SkincareProduct.builder()
                .id("SK-001")
                .name("Hydrating Facial Cleanser")
                .brand(cerave)
                .price(15.00)
                .quantity(10)
                .skinType(SkinType.DRY)
                .volumeMl(473)
                .spf(0)
                .build();

        assertEquals("SK-001", product.getId());
        assertEquals("Hydrating Facial Cleanser", product.getName());
        assertEquals(cerave, product.getBrand());
        assertEquals(15.00, product.getPrice());
        assertEquals(10, product.getQuantity());
        assertEquals(150.00, product.getTotalCost(), 0.0001);
        assertEquals(ProductCategory.SKINCARE, product.getCategory());
        assertEquals(SkinType.DRY, product.getSkinType());
        assertEquals(473, product.getVolumeMl());
        assertEquals(0, product.getSpf());
        assertInstanceOf(Volumetric.class, product);
        assertTrue(product.toString().contains("SK-001"));
        assertTrue(product.toString().contains("473 ml"));
    }

    @Test
    @DisplayName("Should enforce equals and hashCode contracts")
    void testSkincareEquality() {
        SkincareProduct p1 = new SkincareProduct("SK-001", "Cleanser", cerave, 10.0, 5, SkinType.DRY, 200, 0);
        SkincareProduct p2 = new SkincareProduct("SK-001", "Cleanser", cerave, 10.0, 5, SkinType.DRY, 200, 0);
        SkincareProduct p3 = new SkincareProduct("SK-002", "Cleanser", cerave, 10.0, 5, SkinType.OILY, 200, 0);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
    }

    @Test
    @DisplayName("Should validate parameters and throw IllegalArgumentException on invalid input")
    void testSkincareValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct(null, "Name", cerave, 10.0, 5, SkinType.ALL, 100, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "", cerave, 10.0, 5, SkinType.ALL, 100, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "Name", null, 10.0, 5, SkinType.ALL, 100, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "Name", cerave, -5.0, 5, SkinType.ALL, 100, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "Name", cerave, 10.0, -1, SkinType.ALL, 100, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "Name", cerave, 10.0, 5, null, 100, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "Name", cerave, 10.0, 5, SkinType.ALL, 0, 0));
        assertThrows(IllegalArgumentException.class, () ->
                new SkincareProduct("SK-01", "Name", cerave, 10.0, 5, SkinType.ALL, 100, -1));
    }
}
