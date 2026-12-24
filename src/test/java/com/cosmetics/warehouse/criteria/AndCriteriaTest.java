package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AndCriteria Tests")
class AndCriteriaTest {

    @Test
    @DisplayName("Should evaluate logical AND correctly")
    void testAndEvaluation() {
        Criteria<String> isLong = s -> s.length() > 3;
        Criteria<String> startsWithA = s -> s.startsWith("A");

        AndCriteria<String> and = new AndCriteria<>(isLong, startsWithA);

        assertTrue(and.matches("Apple"));
        assertFalse(and.matches("Art"));   // starts with A but length <= 3
        assertFalse(and.matches("Banana")); // length > 3 but does not start with A
        assertFalse(and.matches("Cat"));    // neither
    }

    @Test
    @DisplayName("Should reject null criteria in constructor")
    void testConstructorValidation() {
        assertThrows(NullPointerException.class, () -> new AndCriteria<>(null, s -> true));
        assertThrows(NullPointerException.class, () -> new AndCriteria<>(s -> true, null));
    }
}
