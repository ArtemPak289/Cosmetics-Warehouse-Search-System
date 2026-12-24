package com.cosmetics.warehouse.service;

import com.cosmetics.warehouse.criteria.Criteria;
import com.cosmetics.warehouse.criteria.FragranceCriteria;
import com.cosmetics.warehouse.criteria.HaircareCriteria;
import com.cosmetics.warehouse.criteria.MakeupCriteria;
import com.cosmetics.warehouse.criteria.SkincareCriteria;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.HaircareProduct;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.SkincareProduct;

import java.util.List;
import java.util.Optional;

/**
 * Service layer interface defining business operations for the Cosmetics Warehouse Search System.
 */
public interface CosmeticService {

    /**
     * Retrieves all cosmetic products in the warehouse inventory.
     */
    List<CosmeticProduct> findAll() throws ServiceException;

    /**
     * Retrieves all cosmetic products sorted according to the specified {@link SortOrder}.
     */
    List<CosmeticProduct> findAllSorted(SortOrder sortOrder) throws ServiceException;

    /**
     * Finds a product by its unique ID.
     */
    Optional<CosmeticProduct> findById(String id) throws ServiceException;

    /**
     * Finds all products belonging to a specific {@link ProductCategory}.
     */
    List<CosmeticProduct> findByCategory(ProductCategory category) throws ServiceException;

    /**
     * Searches across all warehouse products using a general or composite {@link Criteria}.
     */
    List<CosmeticProduct> findByCriteria(Criteria<CosmeticProduct> criteria) throws ServiceException;

    /**
     * Searches for products of a specific entity type using a typed DAO or filtered warehouse query.
     */
    <P extends CosmeticProduct> List<P> find(Class<P> type, Criteria<? super P> criteria) throws ServiceException;

    /**
     * Searches for skincare products matching the given {@link SkincareCriteria}.
     */
    List<SkincareProduct> findSkincare(SkincareCriteria criteria) throws ServiceException;

    /**
     * Searches for makeup products matching the given {@link MakeupCriteria}.
     */
    List<MakeupProduct> findMakeup(MakeupCriteria criteria) throws ServiceException;

    /**
     * Searches for fragrance products matching the given {@link FragranceCriteria}.
     */
    List<FragranceProduct> findFragrance(FragranceCriteria criteria) throws ServiceException;

    /**
     * Searches for haircare products matching the given {@link HaircareCriteria}.
     */
    List<HaircareProduct> findHaircare(HaircareCriteria criteria) throws ServiceException;

    /**
     * Calculates the total monetary value of all products currently in the warehouse.
     */
    double calculateTotalInventoryValue() throws ServiceException;

    /**
     * Calculates the total number of physical units in stock across all products.
     */
    int calculateTotalStockQuantity() throws ServiceException;
}
