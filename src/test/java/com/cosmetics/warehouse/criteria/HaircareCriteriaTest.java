package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.HairType;
import com.cosmetics.warehouse.model.HaircareProduct;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("HaircareCriteria Tests")
class HaircareCriteriaTest {

    private final Brand olaplex = new Brand("Olaplex", "USA");
    private final HaircareProduct shampoo = new HaircareProduct(
            "HC-001", "No. 4 Shampoo", olaplex, 30.00, 35,
            HairType.DAMAGED, 250, true
    );

    @Test
    @DisplayName("Should match haircare-specific criteria")
    void testHaircareMatching() {
        HaircareCriteria criteria = HaircareCriteria.builder()
                .hairType(HairType.DAMAGED)
                .volumeRange(new Range<>(200, 300))
                .sulfateFree(true)
                .build();

        assertTrue(criteria.matches(shampoo));
        assertEquals(HairType.DAMAGED, criteria.getHairType());
        assertEquals(200, criteria.getMinVolumeMl());
        assertEquals(300, criteria.getMaxVolumeMl());
        assertTrue(criteria.getSulfateFree());
    }

    @Test
    @DisplayName("Should reject non-matching haircare criteria and validate bounds")
    void testHaircareNonMatchingAndValidation() {
        assertFalse(HaircareCriteria.builder().hairType(HairType.OILY).build().matches(shampoo));
        assertFalse(HaircareCriteria.builder().minVolumeMl(300).build().matches(shampoo));
        assertFalse(HaircareCriteria.builder().maxVolumeMl(200).build().matches(shampoo));
        assertFalse(HaircareCriteria.builder().sulfateFree(false).build().matches(shampoo));

        assertThrows(IllegalArgumentException.class, () -> HaircareCriteria.builder().maxVolumeMl(0).build());
    }
}
