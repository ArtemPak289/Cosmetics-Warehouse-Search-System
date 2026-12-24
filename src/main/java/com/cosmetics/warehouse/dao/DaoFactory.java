package com.cosmetics.warehouse.dao;

import com.cosmetics.warehouse.dao.source.FragranceCsvSource;
import com.cosmetics.warehouse.dao.source.HaircareCsvSource;
import com.cosmetics.warehouse.dao.source.MakeupCsvSource;
import com.cosmetics.warehouse.dao.source.SkincareCsvSource;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.HaircareProduct;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.SkincareProduct;

import java.util.Map;

/**
 * Thread-safe singleton factory/registry providing type-safe access to {@link CosmeticProductDao} instances.
 * Can be initialized only once via {@link #init(Map)} during application startup.
 */
public final class DaoFactory {
    private static volatile Map<Class<? extends CosmeticProduct>, CosmeticProductDao<? extends CosmeticProduct>> map;

    private DaoFactory() {
        // Prevent instantiation
    }

    /**
     * Initializes the factory registry once. Subsequent calls are ignored to prevent accidental reinitialization.
     */
    public static synchronized void init(
            Map<Class<? extends CosmeticProduct>, CosmeticProductDao<? extends CosmeticProduct>> daoMap
    ) {
        if (daoMap == null) {
            throw new IllegalArgumentException("DAO map must not be null");
        }
        if (map == null) {
            for (Map.Entry<Class<? extends CosmeticProduct>, CosmeticProductDao<? extends CosmeticProduct>> entry : daoMap.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    throw new IllegalArgumentException("DAO map keys and values must not be null");
                }
                if (!entry.getKey().equals(CosmeticProduct.class) && !CosmeticProduct.class.isAssignableFrom(entry.getKey())) {
                    throw new IllegalArgumentException("Unsupported entity class: " + entry.getKey());
                }
            }
            map = Map.copyOf(daoMap);
        }
    }

    /**
     * Initializes the factory with default classpath CSV resources if it has not been initialized yet.
     */
    public static synchronized void initDefault() {
        if (map == null) {
            init(Map.of(
                    CosmeticProduct.class, FileCosmeticProductDao.fromResource("inventory.csv"),
                    SkincareProduct.class, new FileCosmeticProductDao<>(new SkincareCsvSource("skincare.csv")),
                    MakeupProduct.class, new FileCosmeticProductDao<>(new MakeupCsvSource("makeup.csv")),
                    FragranceProduct.class, new FileCosmeticProductDao<>(new FragranceCsvSource("fragrance.csv")),
                    HaircareProduct.class, new FileCosmeticProductDao<>(new HaircareCsvSource("haircare.csv"))
            ));
        }
    }

    /**
     * Returns whether the factory has already been initialized.
     */
    public static boolean isInitialized() {
        return map != null;
    }

    /**
     * Returns the registered {@link CosmeticProductDao} for the requested product class,
     * or {@code null} if no DAO was registered for that type.
     */
    @SuppressWarnings("unchecked")
    public static <P extends CosmeticProduct> CosmeticProductDao<P> getInstance(Class<P> type) {
        if (type == null) {
            throw new IllegalArgumentException("Entity type must not be null");
        }
        Map<Class<? extends CosmeticProduct>, CosmeticProductDao<? extends CosmeticProduct>> current = map;
        if (current == null) {
            throw new IllegalStateException("DaoFactory has not been initialized. Call DaoFactory.init(...) first.");
        }
        return (CosmeticProductDao<P>) current.get(type);
    }

    /**
     * Package-private reset hook solely for isolating unit tests within the same JVM.
     */
    static synchronized void reset() {
        map = null;
    }
}
