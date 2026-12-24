package com.cosmetics.warehouse.service;

import com.cosmetics.warehouse.criteria.Criteria;
import com.cosmetics.warehouse.criteria.FragranceCriteria;
import com.cosmetics.warehouse.criteria.HaircareCriteria;
import com.cosmetics.warehouse.criteria.MakeupCriteria;
import com.cosmetics.warehouse.criteria.SkincareCriteria;
import com.cosmetics.warehouse.dao.CosmeticProductDao;
import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.dao.DaoFactory;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.HaircareProduct;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.SkincareProduct;

import java.util.List;
import java.util.Optional;

/**
 * Default implementation of {@link CosmeticService}.
 * Validates all parameters before delegating to the Data Access Layer through {@link CosmeticProductDao}
 * and {@link DaoFactory}, translating {@link DaoException} into {@link ServiceException}.
 */
public class CosmeticServiceImpl implements CosmeticService {
    private final CosmeticProductDao<CosmeticProduct> customDao;

    /**
     * Default constructor resolving DAO instances through {@link DaoFactory}.
     */
    public CosmeticServiceImpl() {
        this.customDao = null;
    }

    /**
     * Constructor allowing injection of a specific {@link CosmeticProductDao} interface instance (e.g., for testing).
     */
    public CosmeticServiceImpl(CosmeticProductDao<CosmeticProduct> customDao) {
        if (customDao == null) {
            throw new IllegalArgumentException("CosmeticProductDao must not be null");
        }
        this.customDao = customDao;
    }

    private CosmeticProductDao<CosmeticProduct> resolveMainDao() throws ServiceException {
        if (customDao != null) {
            return customDao;
        }
        if (!DaoFactory.isInitialized()) {
            DaoFactory.initDefault();
        }
        CosmeticProductDao<CosmeticProduct> dao = DaoFactory.getInstance(CosmeticProduct.class);
        if (dao == null) {
            throw new ServiceException("No DAO registered for CosmeticProduct.class in DaoFactory");
        }
        return dao;
    }

    @Override
    public List<CosmeticProduct> findAll() throws ServiceException {
        try {
            return resolveMainDao().findAll();
        } catch (DaoException e) {
            throw new ServiceException("Failed to retrieve warehouse products", e);
        }
    }

    @Override
    public List<CosmeticProduct> findAllSorted(SortOrder sortOrder) throws ServiceException {
        if (sortOrder == null) {
            throw new ServiceException("Sort order must not be null");
        }
        return findAll().stream()
                .sorted(sortOrder.getComparator())
                .toList();
    }

    @Override
    public Optional<CosmeticProduct> findById(String id) throws ServiceException {
        if (id == null || id.isBlank()) {
            throw new ServiceException("Product ID must not be null or blank");
        }
        try {
            return resolveMainDao().findById(id.trim());
        } catch (DaoException e) {
            throw new ServiceException("Failed to search product by ID: " + id, e);
        }
    }

    @Override
    public List<CosmeticProduct> findByCategory(ProductCategory category) throws ServiceException {
        if (category == null) {
            throw new ServiceException("Product category must not be null");
        }
        try {
            return resolveMainDao().findByCategory(category);
        } catch (DaoException e) {
            throw new ServiceException("Failed to search products by category: " + category, e);
        }
    }

    @Override
    public List<CosmeticProduct> findByCriteria(Criteria<CosmeticProduct> criteria) throws ServiceException {
        if (criteria == null) {
            throw new ServiceException("Search criteria must not be null");
        }
        try {
            return resolveMainDao().find(criteria);
        } catch (DaoException e) {
            throw new ServiceException("Failed to search products by criteria", e);
        }
    }

    @Override
    public <P extends CosmeticProduct> List<P> find(Class<P> type, Criteria<? super P> criteria) throws ServiceException {
        if (type == null) {
            throw new ServiceException("Product type must not be null");
        }
        if (criteria == null) {
            throw new ServiceException("Search criteria must not be null");
        }
        try {
            if (customDao == null) {
                if (!DaoFactory.isInitialized()) {
                    DaoFactory.initDefault();
                }
                CosmeticProductDao<P> typedDao = DaoFactory.getInstance(type);
                if (typedDao != null) {
                    return typedDao.find(criteria);
                }
            }
            return resolveMainDao().findAll().stream()
                    .filter(type::isInstance)
                    .map(type::cast)
                    .filter(criteria::matches)
                    .toList();
        } catch (DaoException e) {
            throw new ServiceException("Failed to search products for type: " + type.getSimpleName(), e);
        }
    }

    @Override
    public List<SkincareProduct> findSkincare(SkincareCriteria criteria) throws ServiceException {
        if (criteria == null) {
            throw new ServiceException("Skincare criteria must not be null");
        }
        return find(SkincareProduct.class, criteria);
    }

    @Override
    public List<MakeupProduct> findMakeup(MakeupCriteria criteria) throws ServiceException {
        if (criteria == null) {
            throw new ServiceException("Makeup criteria must not be null");
        }
        return find(MakeupProduct.class, criteria);
    }

    @Override
    public List<FragranceProduct> findFragrance(FragranceCriteria criteria) throws ServiceException {
        if (criteria == null) {
            throw new ServiceException("Fragrance criteria must not be null");
        }
        return find(FragranceProduct.class, criteria);
    }

    @Override
    public List<HaircareProduct> findHaircare(HaircareCriteria criteria) throws ServiceException {
        if (criteria == null) {
            throw new ServiceException("Haircare criteria must not be null");
        }
        return find(HaircareProduct.class, criteria);
    }

    @Override
    public double calculateTotalInventoryValue() throws ServiceException {
        return findAll().stream()
                .mapToDouble(CosmeticProduct::getTotalCost)
                .sum();
    }

    @Override
    public int calculateTotalStockQuantity() throws ServiceException {
        return findAll().stream()
                .mapToInt(CosmeticProduct::getQuantity)
                .sum();
    }
}
