package com.cosmetics.warehouse.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SortOrder Tests")
class SortOrderTest {

    @Test
    @DisplayName("Should parse exact enum names and shorthand aliases")
    void testFromString() {
        assertEquals(SortOrder.ID_ASC, SortOrder.fromString("id"));
        assertEquals(SortOrder.ID_DESC, SortOrder.fromString("ID_DESC"));
        assertEquals(SortOrder.NAME_ASC, SortOrder.fromString("NAME"));
        assertEquals(SortOrder.PRICE_ASC, SortOrder.fromString("price"));
        assertEquals(SortOrder.PRICE_DESC, SortOrder.fromString("price-desc"));
        assertEquals(SortOrder.QUANTITY_ASC, SortOrder.fromString("qty"));
        assertEquals(SortOrder.TOTAL_COST_DESC, SortOrder.fromString("total"));
        assertEquals(SortOrder.CATEGORY_ASC, SortOrder.fromString("category"));
        assertEquals(SortOrder.BRAND_ASC, SortOrder.fromString("brand"));
        assertNotNull(SortOrder.PRICE_ASC.getComparator());
    }

    @Test
    @DisplayName("Should reject null, blank, or unknown sort order strings")
    void testInvalidSortOrder() {
        assertThrows(IllegalArgumentException.class, () -> SortOrder.fromString(null));
        assertThrows(IllegalArgumentException.class, () -> SortOrder.fromString("   "));
        assertThrows(IllegalArgumentException.class, () -> SortOrder.fromString("UNKNOWN_ORDER"));
    }
}
