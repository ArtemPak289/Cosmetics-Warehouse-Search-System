package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.ApplicationArea;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.MakeupProduct;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MakeupCriteria Tests")
class MakeupCriteriaTest {

    private final Brand mac = new Brand("M.A.C", "Canada");
    private final MakeupProduct lipstick = new MakeupProduct(
            "MK-001", "Retro Matte Lipstick", mac, 23.00, 60,
            ApplicationArea.LIPS, "Ruby Woo", true
    );

    @Test
    @DisplayName("Should match makeup-specific criteria")
    void testMakeupMatching() {
        MakeupCriteria criteria = MakeupCriteria.builder()
                .brandCountry("Canada")
                .applicationArea(ApplicationArea.LIPS)
                .shade("Ruby")
                .waterproof(true)
                .build();

        assertTrue(criteria.matches(lipstick));
        assertEquals(ApplicationArea.LIPS, criteria.getApplicationArea());
        assertEquals("Ruby", criteria.getShade());
        assertTrue(criteria.getWaterproof());
    }

    @Test
    @DisplayName("Should reject non-matching makeup criteria")
    void testMakeupNonMatching() {
        assertFalse(MakeupCriteria.builder().applicationArea(ApplicationArea.EYES).build().matches(lipstick));
        assertFalse(MakeupCriteria.builder().shade("Nude").build().matches(lipstick));
        assertFalse(MakeupCriteria.builder().waterproof(false).build().matches(lipstick));
    }
}
