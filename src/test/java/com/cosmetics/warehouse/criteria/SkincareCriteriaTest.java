package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.SkinType;
import com.cosmetics.warehouse.model.SkincareProduct;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SkincareCriteria Tests")
class SkincareCriteriaTest {

    private final Brand brand = new Brand("La Roche-Posay", "France");
    private final SkincareProduct sunscreen = new SkincareProduct(
            "SK-002", "Anthelios Sunscreen", brand, 25.00, 30,
            SkinType.SENSITIVE, 50, 50
    );

    @Test
    @DisplayName("Should match skincare-specific criteria")
    void testSkincareMatching() {
        SkincareCriteria criteria = SkincareCriteria.builder()
                .brandCountry("France")
                .skinType(SkinType.SENSITIVE)
                .volumeRange(new Range<>(30, 100))
                .spfRange(new Range<>(30, 60))
                .build();

        assertTrue(criteria.matches(sunscreen));
        assertEquals(SkinType.SENSITIVE, criteria.getSkinType());
        assertEquals(30, criteria.getMinVolumeMl());
        assertEquals(100, criteria.getMaxVolumeMl());
        assertEquals(30, criteria.getMinSpf());
        assertEquals(60, criteria.getMaxSpf());
    }

    @Test
    @DisplayName("Should reject non-matching skincare criteria and validate bounds")
    void testSkincareNonMatchingAndValidation() {
        assertFalse(SkincareCriteria.builder().skinType(SkinType.OILY).build().matches(sunscreen));
        assertFalse(SkincareCriteria.builder().minVolumeMl(100).build().matches(sunscreen));
        assertFalse(SkincareCriteria.builder().maxVolumeMl(40).build().matches(sunscreen));
        assertFalse(SkincareCriteria.builder().minSpf(60).build().matches(sunscreen));
        assertFalse(SkincareCriteria.builder().maxSpf(30).build().matches(sunscreen));

        assertThrows(IllegalArgumentException.class, () -> SkincareCriteria.builder().minVolumeMl(0).build());
        assertThrows(IllegalArgumentException.class, () -> SkincareCriteria.builder().minSpf(-1).build());
        assertThrows(IllegalArgumentException.class, () -> SkincareCriteria.builder().minSpf(50).maxSpf(15).build());
    }
}
