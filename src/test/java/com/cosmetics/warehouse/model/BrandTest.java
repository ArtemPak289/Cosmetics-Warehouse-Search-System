package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Brand Tests")
class BrandTest {

    @Test
    @DisplayName("Should create brand with valid fields and getters")
    void testBrandCreation() {
        Brand brand = new Brand("CeraVe", "USA");
        assertEquals("CeraVe", brand.getName());
        assertEquals("USA", brand.getCountry());
        assertEquals("CeraVe (USA)", brand.toString());
    }

    @Test
    @DisplayName("Should enforce equals, hashCode, and Serializable contracts")
    void testBrandEqualityAndSerialization() throws IOException, ClassNotFoundException {
        Brand b1 = new Brand("Dior", "France");
        Brand b2 = new Brand("Dior", "France");
        Brand b3 = new Brand("Chanel", "France");

        assertEquals(b1, b2);
        assertEquals(b1.hashCode(), b2.hashCode());
        assertNotEquals(b1, b3);
        assertNotEquals(b1, null);
        assertNotEquals(b1, "some string");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(b1);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            Brand copy = (Brand) ois.readObject();
            assertEquals(b1, copy);
        }
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException on null or blank arguments")
    void testBrandValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Brand(null, "USA"));
        assertThrows(IllegalArgumentException.class, () -> new Brand("   ", "USA"));
        assertThrows(IllegalArgumentException.class, () -> new Brand("Brand", null));
        assertThrows(IllegalArgumentException.class, () -> new Brand("Brand", ""));
    }
}
