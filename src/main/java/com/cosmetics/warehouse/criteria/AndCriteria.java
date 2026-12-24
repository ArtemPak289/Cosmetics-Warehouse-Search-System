package com.cosmetics.warehouse.criteria;

import java.util.Objects;

/**
 * Composite criteria implementing logical AND between two criteria.
 */
public final class AndCriteria<T> implements Criteria<T> {
    private final Criteria<? super T> first;
    private final Criteria<? super T> second;

    public AndCriteria(Criteria<? super T> first, Criteria<? super T> second) {
        this.first = Objects.requireNonNull(first, "First criteria must not be null");
        this.second = Objects.requireNonNull(second, "Second criteria must not be null");
    }

    @Override
    public boolean matches(T item) {
        return first.matches(item) && second.matches(item);
    }
}
