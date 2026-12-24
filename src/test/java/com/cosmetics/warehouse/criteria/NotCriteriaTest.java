package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("NotCriteria Tests")
class NotCriteriaTest {

    @Test
    @DisplayName("Should evaluate logical NOT correctly")
    void testNotEvaluation() {
        Criteria<String> isEmpty = String::isEmpty;
        NotCriteria<String> isNotEmpty = new NotCriteria<>(isEmpty);

        assertTrue(isNotEmpty.matches("Hello"));
        assertFalse(isNotEmpty.matches(""));
    }

    @Test
    @DisplayName("Should reject null criteria in constructor")
    void testConstructorValidation() {
        assertThrows(NullPointerException.class, () -> new NotCriteria<>(null));
    }
}
