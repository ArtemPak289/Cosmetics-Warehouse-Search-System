package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.dao.CosmeticProductDao;
import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.dao.FileCosmeticProductDao;
import com.cosmetics.warehouse.model.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Search Criteria Hierarchy Tests")
class SearchCriteriaHierarchyTest {

    private CosmeticProductDao<CosmeticProduct> dao;

    @BeforeEach
    void setUp() {
        dao = FileCosmeticProductDao.fromResource("inventory.csv");
    }

    @Test
    @DisplayName("CosmeticProductCriteria should filter by name, price, brand, country, and quantity")
    void testBaseCriteria() throws DaoException {
        CosmeticProductCriteria nameCriteria = CosmeticProductCriteria.builder()
                .nameQuery("cleanser")
                .build();
        List<CosmeticProduct> byName = dao.find(nameCriteria);
        assertEquals(1, byName.size());
        assertEquals("SK-001", byName.get(0).getId());

        CosmeticProductCriteria priceCriteria = CosmeticProductCriteria.builder()
                .priceRange(new Range<>(20.00, 50.00))
                .build();
        List<CosmeticProduct> byPrice = dao.find(priceCriteria);
        assertFalse(byPrice.isEmpty());
        assertTrue(byPrice.stream().allMatch(p -> p.getPrice() >= 20.00 && p.getPrice() <= 50.00));

        CosmeticProductCriteria frenchHighStock = CosmeticProductCriteria.builder()
                .brandCountry("France")
                .minQuantity(20)
                .build();
        List<CosmeticProduct> frenchProducts = dao.find(frenchHighStock);
        assertEquals(3, frenchProducts.size()); // SK-002 (30), FR-003 (20), HC-003 (22)
    }

    @Test
    @DisplayName("SkincareCriteria should filter by skin type, SPF and volume")
    void testSkincareCriteria() throws DaoException {
        SkincareCriteria spfCriteria = SkincareCriteria.builder()
                .minSpf(30)
                .build();
        List<CosmeticProduct> highSpf = dao.find(spfCriteria);
        assertEquals(1, highSpf.size());
        assertEquals("SK-002", highSpf.get(0).getId());

        SkincareCriteria drySkinCriteria = SkincareCriteria.builder()
                .skinType(SkinType.DRY)
                .build();
        List<CosmeticProduct> drySkin = dao.find(drySkinCriteria);
        assertEquals(1, drySkin.size());
        assertEquals("SK-001", drySkin.get(0).getId());
    }

    @Test
    @DisplayName("MakeupCriteria should filter by area, shade, and waterproof flag")
    void testMakeupCriteria() throws DaoException {
        MakeupCriteria waterproofLips = MakeupCriteria.builder()
                .applicationArea(ApplicationArea.LIPS)
                .waterproof(true)
                .build();
        List<CosmeticProduct> results = dao.find(waterproofLips);
        assertEquals(1, results.size());
        assertEquals("MK-001", results.get(0).getId());
    }

    @Test
    @DisplayName("FragranceCriteria should filter by fragrance type and scent family")
    void testFragranceCriteria() throws DaoException {
        FragranceCriteria citrusCriteria = FragranceCriteria.builder()
                .scentFamily("Citrus")
                .build();
        List<CosmeticProduct> citrus = dao.find(citrusCriteria);
        assertEquals(1, citrus.size());
        assertEquals("FR-003", citrus.get(0).getId());
    }

    @Test
    @DisplayName("HaircareCriteria should filter by hair type and sulfate-free flag")
    void testHaircareCriteria() throws DaoException {
        HaircareCriteria sulfateFreeCriteria = HaircareCriteria.builder()
                .sulfateFree(true)
                .build();
        List<CosmeticProduct> sulfateFree = dao.find(sulfateFreeCriteria);
        assertEquals(2, sulfateFree.size());
    }

    @Test
    @DisplayName("VolumetricCriteria and composite logical operations (and, or, not, any, none)")
    void testVolumetricAndCompositeCriteria() throws DaoException {
        // VolumetricCriteria >= 250 ml matches SK-001 (473), HC-001 (250), HC-003 (250)
        List<CosmeticProduct> largeBottles = dao.find(new VolumetricCriteria(250, null));
        assertEquals(3, largeBottles.size());

        Criteria<CosmeticProduct> affordable = CosmeticProductCriteria.builder().maxPrice(20.00).build();
        Criteria<CosmeticProduct> expensive = CosmeticProductCriteria.builder().minPrice(100.00).build();

        List<CosmeticProduct> extremeResults = dao.find(affordable.or(expensive));
        assertFalse(extremeResults.isEmpty());
        assertTrue(extremeResults.stream().allMatch(p -> p.getPrice() <= 20.00 || p.getPrice() >= 100.00));

        Criteria<CosmeticProduct> skincare = CosmeticProductCriteria.builder().category(ProductCategory.SKINCARE).build();
        assertEquals(9, dao.find(skincare.not()).size());
        assertEquals(12, dao.find(Criteria.any()).size());
        assertTrue(dao.find(Criteria.none()).isEmpty());
    }
}
