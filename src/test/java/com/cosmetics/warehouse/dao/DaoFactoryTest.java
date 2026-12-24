package com.cosmetics.warehouse.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.dao.source.MakeupCsvSource;
import com.cosmetics.warehouse.dao.source.SkincareCsvSource;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.SkincareProduct;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DaoFactory Tests")
class DaoFactoryTest {

    @BeforeEach
    void setUp() {
        DaoFactory.reset();
    }

    @AfterEach
    void tearDown() {
        DaoFactory.reset();
    }

    @Test
    @DisplayName("Should initialize once and ignore subsequent reinitialization attempts")
    void testToInitFactoryOneMoreTime() throws DaoException {
        DaoFactory.init(Map.of(
                SkincareProduct.class, new FileCosmeticProductDao<>(new SkincareCsvSource("skincare-test.csv"))
        ));

        // Attempt to reinitialize with MakeupProduct.class
        DaoFactory.init(Map.of(
                MakeupProduct.class, new FileCosmeticProductDao<>(new MakeupCsvSource("makeup-test.csv"))
        ));

        CosmeticProductDao<SkincareProduct> skincareDao = DaoFactory.getInstance(SkincareProduct.class);
        assertNotNull(skincareDao);
        assertEquals(3, skincareDao.findAll().size());

        CosmeticProductDao<MakeupProduct> makeupDao = DaoFactory.getInstance(MakeupProduct.class);
        assertNull(makeupDao, "Second init call must not overwrite initial registry");
    }

    @Test
    @DisplayName("Should throw IllegalStateException when accessed before init and reject null arguments")
    void testFactoryValidation() {
        assertThrows(IllegalStateException.class, () -> DaoFactory.getInstance(SkincareProduct.class));
        assertThrows(IllegalArgumentException.class, () -> DaoFactory.init(null));
        assertThrows(IllegalArgumentException.class, () -> DaoFactory.getInstance(null));
    }
}

