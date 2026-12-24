package com.cosmetics.warehouse.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Entity Design & Architecture Tests")
class EntityDesignTest {

    private final Brand cerave = new Brand("CeraVe", "USA");
    private final Brand mac = new Brand("M.A.C", "Canada");
    private final Brand dior = new Brand("Dior", "France");
    private final Brand olaplex = new Brand("Olaplex", "USA");

    @Test
    @DisplayName("Entities should support polymorphic behavior generalization via Volumetric")
    void testVolumetricBehaviorGeneralization() {
        List<CosmeticProduct> products = List.of(
                new SkincareProduct("SK-001", "Cleanser", cerave, 15.0, 10, SkinType.DRY, 473, 0),
                new MakeupProduct("MK-001", "Lipstick", mac, 23.0, 20, ApplicationArea.LIPS, "Ruby Woo", true),
                new FragranceProduct("FR-001", "Sauvage", dior, 120.0, 5, FragranceType.EAU_DE_PARFUM, "Woody", 100),
                new HaircareProduct("HC-001", "Shampoo", olaplex, 30.0, 12, HairType.DAMAGED, 250, true)
        );

        List<Volumetric> volumetricProducts = products.stream()
                .filter(Volumetric.class::isInstance)
                .map(Volumetric.class::cast)
                .toList();

        assertEquals(3, volumetricProducts.size());
        assertEquals(823, volumetricProducts.stream().mapToInt(Volumetric::getVolumeMl).sum());
    }

    @Test
    @DisplayName("Entities should be Serializable across the entire hierarchy")
    void testEntitySerialization() throws IOException, ClassNotFoundException {
        SkincareProduct original = SkincareProduct.builder()
                .id("SK-001")
                .name("Hydrating Facial Cleanser")
                .brand(cerave)
                .stockInfo(new StockInfo(14.99, 45))
                .skinType(SkinType.DRY)
                .volumeMl(473)
                .spf(0)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(original);
        }
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            SkincareProduct restored = (SkincareProduct) ois.readObject();
            assertEquals(original, restored);
            assertEquals(original.getTotalCost(), restored.getTotalCost(), 0.0001);
        }
    }

    @Test
    @DisplayName("Entities should keep 2-4 instance fields, enforce immutability, and implement Serializable")
    void testArchitectureConstraints() {
        List<Class<?>> entityClasses = List.of(
                Brand.class,
                StockInfo.class,
                CosmeticProduct.class,
                SkincareProduct.class,
                MakeupProduct.class,
                FragranceProduct.class,
                HaircareProduct.class
        );

        for (Class<?> clazz : entityClasses) {
            assertTrue(Serializable.class.isAssignableFrom(clazz),
                    clazz.getSimpleName() + " must implement Serializable");

            List<Field> instanceFields = Arrays.stream(clazz.getDeclaredFields())
                    .filter(f -> !Modifier.isStatic(f.getModifiers()))
                    .toList();
            int fieldCount = instanceFields.size();

            // Constraint: 2-4 instance fields per class
            assertTrue(fieldCount >= 2 && fieldCount <= 4,
                    clazz.getSimpleName() + " must have between 2 and 4 instance fields, but has: " + fieldCount);

            // Immutability: every declared instance field must be private and final
            for (Field field : instanceFields) {
                int modifiers = field.getModifiers();
                assertTrue(Modifier.isPrivate(modifiers),
                        field.getName() + " in " + clazz.getSimpleName() + " must be private");
                assertTrue(Modifier.isFinal(modifiers),
                        field.getName() + " in " + clazz.getSimpleName() + " must be final");
            }

            // Concrete entity classes must be final (immutable hierarchy)
            if (!Modifier.isAbstract(clazz.getModifiers())) {
                assertTrue(Modifier.isFinal(clazz.getModifiers()),
                        clazz.getSimpleName() + " must be declared final for immutability");
            }
        }
    }
}
