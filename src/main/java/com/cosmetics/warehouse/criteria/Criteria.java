package com.cosmetics.warehouse.criteria;

/**
 * Functional interface representing a search criterion (Specification pattern).
 *
 * @param <T> the type of entity to be tested
 */
@FunctionalInterface
public interface Criteria<T> {

    /**
     * Evaluates if the given entity satisfies the search criterion.
     *
     * @param item the entity to test
     * @return true if the entity matches, false otherwise
     */
    boolean matches(T item);

    /**
     * Returns a criterion that matches every entity.
     */
    static <T> Criteria<T> any() {
        return AlwaysTrueCriteria.instance();
    }

    /**
     * Returns a criterion that matches no entity.
     */
    static <T> Criteria<T> none() {
        return item -> false;
    }

    /**
     * Combines this criterion with another using logical AND.
     */
    default Criteria<T> and(Criteria<? super T> other) {
        return new AndCriteria<>(this, other);
    }

    /**
     * Combines this criterion with another using logical OR.
     */
    default Criteria<T> or(Criteria<? super T> other) {
        return new OrCriteria<>(this, other);
    }

    /**
     * Negates this criterion using logical NOT.
     */
    default Criteria<T> not() {
        return new NotCriteria<>(this);
    }
}
