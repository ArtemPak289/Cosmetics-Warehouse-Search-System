package com.cosmetics.warehouse.criteria;

import java.util.Objects;

/**
 * Composite criteria implementing logical NOT.
 */
public final class NotCriteria<T> implements Criteria<T> {
    private final Criteria<T> criteria;

    public NotCriteria(Criteria<T> criteria) {
        this.criteria = Objects.requireNonNull(criteria, "Criteria must not be null");
    }

    @Override
    public boolean matches(T item) {
        return !criteria.matches(item);
    }
}
