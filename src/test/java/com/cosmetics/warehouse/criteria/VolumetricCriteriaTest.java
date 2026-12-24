package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("VolumetricCriteria Tests")
class VolumetricCriteriaTest {

    private final Brand brand = new Brand("Test", "France");
    private final SkincareProduct skincare100 = new SkincareProduct("SK-1", "Cream", brand, 20.0, 10, SkinType.ALL, 100, 15);
    private final FragranceProduct fragrance50 = new FragranceProduct("FR-1", "Perfume", brand, 90.0, 5, FragranceType.PARFUM, "Woody", 50);
    private final MakeupProduct makeupNoVolume = new MakeupProduct("MK-1", "Lipstick", brand, 22.0, 15, ApplicationArea.LIPS, "Red", true);

    @Test
    @DisplayName("Should match Volumetric products within volume bounds and reject non-Volumetric products")
    void testVolumetricMatching() {
        VolumetricCriteria criteria = new VolumetricCriteria(new Range<>(60, 200));
        assertTrue(criteria.matches(skincare100));
        assertFalse(criteria.matches(fragrance50));
        assertFalse(criteria.matches(makeupNoVolume));
        assertFalse(criteria.matches(null));
        assertEquals(60, criteria.getMinVolumeMl());
        assertEquals(200, criteria.getMaxVolumeMl());
    }

    @Test
    @DisplayName("Should validate positive range bounds")
    void testVolumetricValidation() {
        assertThrows(IllegalArgumentException.class, () -> new VolumetricCriteria(0, 100));
        assertThrows(IllegalArgumentException.class, () -> new VolumetricCriteria(10, -5));
        assertThrows(IllegalArgumentException.class, () -> new VolumetricCriteria(200, 100));
    }
}

