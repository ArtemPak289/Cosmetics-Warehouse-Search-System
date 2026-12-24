package com.cosmetics.warehouse.dao;

import com.cosmetics.warehouse.criteria.Criteria;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.ProductCategory;

import java.util.List;
import java.util.Optional;

/**
 * Generic Data Access Object (DAO) contract for searching cosmetic products in the warehouse.
 * Follows YAGNI: exposes read/search operations only and declares checked {@link DaoException}.
 *
 * @param <P> the type of {@link CosmeticProduct} managed by this DAO
 */
public interface CosmeticProductDao<P extends CosmeticProduct> {

    /**
     * Searches for products matching the given search criteria.
     *
     * @param criteria the search criteria to evaluate (if {@code null}, matches all products)
     * @return unmodifiable list of matching products
     * @throws DaoException if the data source is unavailable or contains malformed records
     */
    List<P> find(Criteria<? super P> criteria) throws DaoException;

    /**
     * Alias for {@link #find(Criteria)} for readability.
     */
    default List<P> findByCriteria(Criteria<? super P> criteria) throws DaoException {
        return find(criteria);
    }

    /**
     * Retrieves all products from the data source.
     */
    default List<P> findAll() throws DaoException {
        return find(Criteria.any());
    }

    /**
     * Finds a product by its unique identifier (case-insensitive).
     */
    default Optional<P> findById(String id) throws DaoException {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        String cleanId = id.trim();
        return find(p -> p.getId().equalsIgnoreCase(cleanId)).stream().findFirst();
    }

    /**
     * Retrieves all products belonging to a specific category.
     */
    default List<P> findByCategory(ProductCategory category) throws DaoException {
        if (category == null) {
            return List.of();
        }
        return find(p -> p.getCategory() == category);
    }
}
