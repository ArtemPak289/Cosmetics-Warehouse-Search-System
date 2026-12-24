package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.FragranceType;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FragranceCriteria Tests")
class FragranceCriteriaTest {

    private final Brand dior = new Brand("Dior", "France");
    private final FragranceProduct perfume = new FragranceProduct(
            "FR-001", "Sauvage", dior, 145.00, 15,
            FragranceType.EAU_DE_PARFUM, "Woody Aromatic", 100
    );

    @Test
    @DisplayName("Should match fragrance-specific criteria")
    void testFragranceMatching() {
        FragranceCriteria criteria = FragranceCriteria.builder()
                .fragranceType(FragranceType.EAU_DE_PARFUM)
                .scentFamily("Woody")
                .volumeRange(new Range<>(50, 150))
                .build();

        assertTrue(criteria.matches(perfume));
        assertEquals(FragranceType.EAU_DE_PARFUM, criteria.getFragranceType());
        assertEquals("Woody", criteria.getScentFamily());
        assertEquals(50, criteria.getMinVolumeMl());
        assertEquals(150, criteria.getMaxVolumeMl());
    }

    @Test
    @DisplayName("Should reject non-matching fragrance criteria and validate bounds")
    void testFragranceNonMatchingAndValidation() {
        assertFalse(FragranceCriteria.builder().fragranceType(FragranceType.PARFUM).build().matches(perfume));
        assertFalse(FragranceCriteria.builder().scentFamily("Floral").build().matches(perfume));
        assertFalse(FragranceCriteria.builder().minVolumeMl(120).build().matches(perfume));
        assertFalse(FragranceCriteria.builder().maxVolumeMl(50).build().matches(perfume));

        assertThrows(IllegalArgumentException.class, () -> FragranceCriteria.builder().minVolumeMl(-10).build());
    }
}
