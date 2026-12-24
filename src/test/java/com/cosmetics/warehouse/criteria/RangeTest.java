package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Range Tests")
class RangeTest {

    @Test
    @DisplayName("Should evaluate closed and open-ended ranges")
    void testRangeInclusion() {
        Range<Double> closed = new Range<>(10.0, 50.0);
        assertTrue(closed.isIn(10.0));
        assertTrue(closed.isIn(25.0));
        assertTrue(closed.isIn(50.0));
        assertFalse(closed.isIn(9.99));
        assertFalse(closed.isIn(50.01));

        Range<Integer> minOnly = new Range<>(30, null);
        assertTrue(minOnly.isIn(30));
        assertTrue(minOnly.isIn(500));
        assertFalse(minOnly.isIn(29));

        Range<Integer> maxOnly = new Range<>(null, 100);
        assertTrue(maxOnly.isIn(1));
        assertTrue(maxOnly.isIn(100));
        assertFalse(maxOnly.isIn(101));
    }

    @Test
    @DisplayName("Should reject inverted or empty bounds and null values")
    void testRangeValidation() {
        assertThrows(IllegalArgumentException.class, () -> new Range<Integer>(null, null));
        assertThrows(IllegalArgumentException.class, () -> new Range<>(50, 10));
        Range<Integer> valid = new Range<>(10, 20);
        assertThrows(NullPointerException.class, () -> valid.isIn(null));
    }
}

