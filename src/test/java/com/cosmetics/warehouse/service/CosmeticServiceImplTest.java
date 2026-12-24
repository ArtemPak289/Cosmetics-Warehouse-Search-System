package com.cosmetics.warehouse.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.criteria.*;
import com.cosmetics.warehouse.dao.CosmeticProductDao;
import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.dao.FileCosmeticProductDao;
import com.cosmetics.warehouse.model.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CosmeticServiceImpl Tests")
class CosmeticServiceImplTest {

    private CosmeticService service;

    @BeforeEach
    void setUp() {
        service = new CosmeticServiceImpl(FileCosmeticProductDao.fromResource("inventory.csv"));
    }

    @Test
    @DisplayName("Should retrieve all products and sort them in requested order")
    void testFindAllAndSort() throws ServiceException {
        List<CosmeticProduct> all = service.findAll();
        assertEquals(12, all.size());

        List<CosmeticProduct> cheapestFirst = service.findAllSorted(SortOrder.PRICE_ASC);
        assertEquals("SK-003", cheapestFirst.get(0).getId());
        assertEquals(6.50, cheapestFirst.get(0).getPrice());

        List<CosmeticProduct> expensiveFirst = service.findAllSorted(SortOrder.PRICE_DESC);
        assertEquals("FR-001", expensiveFirst.get(0).getId());
        assertEquals(145.00, expensiveFirst.get(0).getPrice());

        List<CosmeticProduct> mostStockFirst = service.findAllSorted(SortOrder.QUANTITY_DESC);
        assertEquals("MK-002", mostStockFirst.get(0).getId());
        assertEquals(100, mostStockFirst.get(0).getQuantity());
    }

    @Test
    @DisplayName("Should find products by ID, category, general criteria, and typed category criteria")
    void testSearchOperations() throws ServiceException {
        Optional<CosmeticProduct> found = service.findById("MK-001");
        assertTrue(found.isPresent());
        assertEquals("Retro Matte Lipstick", found.get().getName());
        assertTrue(service.findById("UNKNOWN-ID").isEmpty());

        assertEquals(3, service.findByCategory(ProductCategory.SKINCARE).size());
        assertEquals(3, service.findByCategory(ProductCategory.MAKEUP).size());
        assertEquals(3, service.findByCategory(ProductCategory.FRAGRANCE).size());
        assertEquals(3, service.findByCategory(ProductCategory.HAIRCARE).size());

        List<SkincareProduct> spfSkincare = service.findSkincare(
                SkincareCriteria.builder().minSpf(30).build()
        );
        assertEquals(1, spfSkincare.size());
        assertEquals("SK-002", spfSkincare.get(0).getId());

        List<MakeupProduct> lipMakeup = service.findMakeup(
                MakeupCriteria.builder().applicationArea(ApplicationArea.LIPS).build()
        );
        assertEquals(1, lipMakeup.size());
        assertEquals("MK-001", lipMakeup.get(0).getId());

        List<FragranceProduct> parfums = service.findFragrance(
                FragranceCriteria.builder().fragranceType(FragranceType.PARFUM).build()
        );
        assertEquals(1, parfums.size());
        assertEquals("FR-002", parfums.get(0).getId());

        List<HaircareProduct> sulfateFree = service.findHaircare(
                HaircareCriteria.builder().sulfateFree(true).build()
        );
        assertEquals(2, sulfateFree.size());
    }

    @Test
    @DisplayName("Should accurately calculate total warehouse stock quantity and monetary value")
    void testWarehouseCalculations() throws ServiceException {
        int totalUnits = service.calculateTotalStockQuantity();
        assertEquals(462, totalUnits);

        double totalValue = service.calculateTotalInventoryValue();
        assertTrue(totalValue > 13000.0);
    }

    @Test
    @DisplayName("Should validate input parameters and throw checked ServiceException")
    void testParameterValidation() {
        assertThrows(ServiceException.class, () -> service.findById(null));
        assertThrows(ServiceException.class, () -> service.findById("   "));
        assertThrows(ServiceException.class, () -> service.findByCategory(null));
        assertThrows(ServiceException.class, () -> service.findAllSorted(null));
        assertThrows(ServiceException.class, () -> service.findByCriteria(null));
        assertThrows(ServiceException.class, () -> service.find(null, Criteria.any()));
        assertThrows(ServiceException.class, () -> service.find(SkincareProduct.class, null));
        assertThrows(ServiceException.class, () -> service.findSkincare(null));
        assertThrows(ServiceException.class, () -> service.findMakeup(null));
        assertThrows(ServiceException.class, () -> service.findFragrance(null));
        assertThrows(ServiceException.class, () -> service.findHaircare(null));
        assertThrows(IllegalArgumentException.class, () -> new CosmeticServiceImpl(null));
    }

    @Test
    @DisplayName("Should wrap DaoException into checked ServiceException when DAL fails")
    void testDaoExceptionTranslation() {
        CosmeticProductDao<CosmeticProduct> failingDao = criteria -> {
            throw new DaoException("Simulated storage outage");
        };
        CosmeticService brokenService = new CosmeticServiceImpl(failingDao);

        ServiceException ex = assertThrows(ServiceException.class, brokenService::findAll);
        assertInstanceOf(DaoException.class, ex.getCause());
        assertThrows(ServiceException.class, () -> brokenService.findById("SK-001"));
        assertThrows(ServiceException.class, () -> brokenService.findByCategory(ProductCategory.SKINCARE));
        assertThrows(ServiceException.class, () -> brokenService.findByCriteria(Criteria.any()));
    }
}
