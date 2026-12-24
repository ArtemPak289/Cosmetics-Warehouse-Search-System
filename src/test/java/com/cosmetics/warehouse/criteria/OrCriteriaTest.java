package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrCriteria Tests")
class OrCriteriaTest {

    @Test
    @DisplayName("Should evaluate logical OR correctly")
    void testOrEvaluation() {
        Criteria<Integer> isNegative = n -> n < 0;
        Criteria<Integer> isGreaterThanTen = n -> n > 10;

        OrCriteria<Integer> or = new OrCriteria<>(isNegative, isGreaterThanTen);

        assertTrue(or.matches(-5));
        assertTrue(or.matches(15));
        assertFalse(or.matches(5));
    }

    @Test
    @DisplayName("Should reject null criteria in constructor")
    void testConstructorValidation() {
        assertThrows(NullPointerException.class, () -> new OrCriteria<>(null, n -> true));
        assertThrows(NullPointerException.class, () -> new OrCriteria<>(n -> true, null));
    }
}
