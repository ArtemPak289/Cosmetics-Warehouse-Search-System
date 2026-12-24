package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HaircareProduct Tests")
class HaircareProductTest {

    private final Brand olaplex = new Brand("Olaplex", "USA");

    @Test
    @DisplayName("Should create HaircareProduct via Builder and implement Volumetric")
    void testHaircareProductProperties() {
        HaircareProduct product = HaircareProduct.builder()
                .id("HC-001")
                .name("No. 4 Bond Maintenance Shampoo")
                .brand(olaplex)
                .price(30.00)
                .quantity(12)
                .hairType(HairType.DAMAGED)
                .volumeMl(250)
                .sulfateFree(true)
                .build();

        assertEquals("HC-001", product.getId());
        assertEquals("No. 4 Bond Maintenance Shampoo", product.getName());
        assertEquals(olaplex, product.getBrand());
        assertEquals(30.00, product.getPrice());
        assertEquals(12, product.getQuantity());
        assertEquals(360.00, product.getTotalCost(), 0.0001);
        assertEquals(ProductCategory.HAIRCARE, product.getCategory());
        assertEquals(HairType.DAMAGED, product.getHairType());
        assertEquals(250, product.getVolumeMl());
        assertTrue(product.isSulfateFree());
        assertInstanceOf(Volumetric.class, product);
        assertTrue(product.toString().contains("Sulfate-Free: Yes"));
    }

    @Test
    @DisplayName("Should enforce equals and hashCode contracts")
    void testHaircareEquality() {
        HaircareProduct p1 = new HaircareProduct("HC-01", "Shampoo", olaplex, 25.0, 4, HairType.ALL, 250, true);
        HaircareProduct p2 = new HaircareProduct("HC-01", "Shampoo", olaplex, 25.0, 4, HairType.ALL, 250, true);
        HaircareProduct p3 = new HaircareProduct("HC-02", "Shampoo", olaplex, 25.0, 4, HairType.OILY, 250, false);

        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, p3);
    }

    @Test
    @DisplayName("Should validate parameters and throw IllegalArgumentException on invalid input")
    void testHaircareValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                new HaircareProduct("HC-01", "Shampoo", olaplex, 25.0, 4, null, 250, true));
        assertThrows(IllegalArgumentException.class, () ->
                new HaircareProduct("HC-01", "Shampoo", olaplex, 25.0, 4, HairType.ALL, 0, true));
    }
}
