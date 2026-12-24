package com.cosmetics.warehouse.criteria;

/**
 * Criterion that always evaluates to true (matches any entity).
 */
public final class AlwaysTrueCriteria<T> implements Criteria<T> {

    private static final AlwaysTrueCriteria<?> INSTANCE = new AlwaysTrueCriteria<>();

    @SuppressWarnings("unchecked")
    public static <T> AlwaysTrueCriteria<T> instance() {
        return (AlwaysTrueCriteria<T>) INSTANCE;
    }

    @Override
    public boolean matches(T item) {
        return true;
    }
}
