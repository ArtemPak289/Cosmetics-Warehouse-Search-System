package com.cosmetics.warehouse.criteria;

import java.util.Objects;

/**
 * Immutable generic range record for bounded search comparisons.
 * Either {@code from} or {@code to} may be {@code null} for open-ended bounds,
 * but at least one bound must be specified and {@code from <= to} when both are non-null.
 *
 * @param <T> comparable value type
 */
public record Range<T extends Comparable<T>>(T from, T to) {

    public Range {
        if (from == null && to == null) {
            throw new IllegalArgumentException("At least one range bound (from or to) must not be null");
        }
        if (from != null && to != null && from.compareTo(to) > 0) {
            throw new IllegalArgumentException(from + " must be less than or equal to " + to);
        }
    }

    public boolean isIn(T value) {
        Objects.requireNonNull(value, "Value must not be null");
        boolean within = true;
        if (from != null) {
            within = from.compareTo(value) <= 0;
        }
        if (to != null) {
            within &= value.compareTo(to) <= 0;
        }
        return within;
    }
}

