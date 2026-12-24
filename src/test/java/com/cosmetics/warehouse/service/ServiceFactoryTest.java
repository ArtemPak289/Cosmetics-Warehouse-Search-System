package com.cosmetics.warehouse.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.dao.FileCosmeticProductDao;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ServiceFactory Tests")
class ServiceFactoryTest {

    @BeforeEach
    void setUp() {
        ServiceFactory.reset();
    }

    @AfterEach
    void tearDown() {
        ServiceFactory.reset();
    }

    @Test
    @DisplayName("Should provide default CosmeticService and enforce single custom init")
    void testServiceFactorySingleInit() {
        CosmeticService defaultService = ServiceFactory.getInstance().getCosmeticService();
        assertNotNull(defaultService);

        CosmeticService custom1 = new CosmeticServiceImpl(FileCosmeticProductDao.fromResource("inventory.csv"));
        CosmeticService custom2 = new CosmeticServiceImpl(FileCosmeticProductDao.fromResource("empty_inventory.csv"));

        ServiceFactory.init(custom1);
        ServiceFactory.init(custom2); // Should be ignored

        assertSame(custom1, ServiceFactory.getInstance().getCosmeticService());
    }

    @Test
    @DisplayName("Should reject null service in init")
    void testServiceFactoryValidation() {
        assertThrows(IllegalArgumentException.class, () -> ServiceFactory.init(null));
    }
}
