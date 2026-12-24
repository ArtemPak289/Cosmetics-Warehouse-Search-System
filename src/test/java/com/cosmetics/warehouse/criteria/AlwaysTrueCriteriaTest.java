package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AlwaysTrueCriteria Tests")
class AlwaysTrueCriteriaTest {

    @Test
    @DisplayName("Should always return true regardless of input")
    void testAlwaysTrue() {
        AlwaysTrueCriteria<Object> criteria = AlwaysTrueCriteria.instance();
        assertTrue(criteria.matches("Any String"));
        assertTrue(criteria.matches(12345));
        assertTrue(criteria.matches(null));
    }
}
