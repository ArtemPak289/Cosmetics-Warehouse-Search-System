package com.cosmetics.warehouse.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.criteria.Criteria;
import com.cosmetics.warehouse.dao.source.*;
import com.cosmetics.warehouse.model.*;

import java.io.BufferedReader;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FileCosmeticProductDao & DAL Integration Tests")
class FileCosmeticProductDaoTest {

    private CosmeticProductDao<CosmeticProduct> dao;

    @BeforeEach
    void setUp() {
        DaoFactory.reset();
        DaoFactory.init(Map.of(
                CosmeticProduct.class, FileCosmeticProductDao.fromResource("inventory.csv"),
                SkincareProduct.class, new FileCosmeticProductDao<>(new SkincareCsvSource("skincare-test.csv")),
                MakeupProduct.class, new FileCosmeticProductDao<>(new MakeupCsvSource("makeup-test.csv")),
                FragranceProduct.class, new FileCosmeticProductDao<>(new FragranceCsvSource("fragrance-test.csv")),
                HaircareProduct.class, new FileCosmeticProductDao<>(new HaircareCsvSource("haircare-test.csv"))
        ));
        dao = DaoFactory.getInstance(CosmeticProduct.class);
    }

    @AfterEach
    void tearDown() {
        DaoFactory.reset();
    }

    @Test
    @DisplayName("Should load all 12 products from inventory.csv via DaoFactory and CosmeticProductDao interface")
    void testLoadAllProducts() throws DaoException {
        List<CosmeticProduct> products = dao.findAll();
        assertEquals(12, products.size(), "Should load exactly 12 products");
    }

    @Test
    @DisplayName("Should also load all 12 products from semicolon-delimited inventory.txt resource")
    void testLoadFromPreformattedTextResource() throws DaoException {
        CosmeticProductDao<CosmeticProduct> txtDao = FileCosmeticProductDao.fromResource("inventory.txt");
        List<CosmeticProduct> products = txtDao.findAll();
        assertEquals(12, products.size());
        assertTrue(txtDao.findById("FR-001").isPresent());
    }

    @Test
    @DisplayName("Should load typed category DAOs from dedicated category CSV resources")
    void testCategorySpecificDaosViaFactory() throws DaoException {
        CosmeticProductDao<SkincareProduct> skincareDao = DaoFactory.getInstance(SkincareProduct.class);
        List<SkincareProduct> allSkincare = skincareDao.find(Criteria.any());
        assertEquals(3, allSkincare.size());

        List<SkincareProduct> sunscreen = skincareDao.find(p -> p.getSpf() >= 30);
        assertEquals(1, sunscreen.size());
        assertEquals("SK-002", sunscreen.get(0).getId());

        assertEquals(3, DaoFactory.getInstance(MakeupProduct.class).findAll().size());
        assertEquals(3, DaoFactory.getInstance(FragranceProduct.class).findAll().size());
        assertEquals(3, DaoFactory.getInstance(HaircareProduct.class).findAll().size());
    }

    @Test
    @DisplayName("Should find product by ID with correct fields, quantity, total cost, and subclass instantiation")
    void testFindById() throws DaoException {
        Optional<CosmeticProduct> found = dao.findById("SK-001");
        assertTrue(found.isPresent());

        CosmeticProduct product = found.get();
        assertEquals("SK-001", product.getId());
        assertEquals("Hydrating Facial Cleanser", product.getName());
        assertEquals("CeraVe", product.getBrand().getName());
        assertEquals("USA", product.getBrand().getCountry());
        assertEquals(14.99, product.getPrice());
        assertEquals(45, product.getQuantity());
        assertEquals(14.99 * 45, product.getTotalCost(), 0.0001);
        assertEquals(ProductCategory.SKINCARE, product.getCategory());

        assertInstanceOf(SkincareProduct.class, product);
        SkincareProduct skincare = (SkincareProduct) product;
        assertEquals(SkinType.DRY, skincare.getSkinType());
        assertEquals(473, skincare.getVolumeMl());
        assertEquals(0, skincare.getSpf());
    }

    @Test
    @DisplayName("Should return empty Optional when ID does not exist or is blank")
    void testFindByIdNotFound() throws DaoException {
        assertTrue(dao.findById("NON-EXISTENT").isEmpty());
        assertTrue(dao.findById(null).isEmpty());
        assertTrue(dao.findById("   ").isEmpty());
    }

    @Test
    @DisplayName("Should filter products by category")
    void testFindByCategory() throws DaoException {
        List<CosmeticProduct> skincare = dao.findByCategory(ProductCategory.SKINCARE);
        assertEquals(3, skincare.size());
        assertTrue(skincare.stream().allMatch(SkincareProduct.class::isInstance));

        List<CosmeticProduct> makeup = dao.findByCategory(ProductCategory.MAKEUP);
        assertEquals(3, makeup.size());
        assertTrue(makeup.stream().allMatch(MakeupProduct.class::isInstance));

        List<CosmeticProduct> fragrance = dao.findByCategory(ProductCategory.FRAGRANCE);
        assertEquals(3, fragrance.size());
        assertTrue(fragrance.stream().allMatch(FragranceProduct.class::isInstance));

        List<CosmeticProduct> haircare = dao.findByCategory(ProductCategory.HAIRCARE);
        assertEquals(3, haircare.size());
        assertTrue(haircare.stream().allMatch(HaircareProduct.class::isInstance));

        assertTrue(dao.findByCategory(null).isEmpty());
    }

    @Test
    @DisplayName("Should handle empty inventory file")
    void testEmptyInventoryFile() throws DaoException {
        CosmeticProductDao<CosmeticProduct> emptyDao = FileCosmeticProductDao.fromResource("empty_inventory.csv");
        assertTrue(emptyDao.findAll().isEmpty());
    }

    @Test
    @DisplayName("Should throw checked DaoException on malformed inventory line")
    void testMalformedInventoryFile() {
        CosmeticProductDao<CosmeticProduct> brokenDao = FileCosmeticProductDao.fromResource("malformed_inventory.csv");
        assertThrows(DaoException.class, brokenDao::findAll);
    }

    @Test
    @DisplayName("Should throw checked DaoException when file or resource does not exist")
    void testNonExistentFile() {
        CosmeticProductDao<CosmeticProduct> missingResourceDao = FileCosmeticProductDao.fromResource("missing_file.csv");
        CosmeticProductDao<CosmeticProduct> missingFileDao = FileCosmeticProductDao.fromFile(Path.of("invalid_path_to_file.txt"));

        assertThrows(DaoException.class, missingResourceDao::findAll);
        assertThrows(DaoException.class, missingFileDao::findAll);
    }

    @Test
    @DisplayName("Should support custom pluggable Source implementation with semicolon delimiters and comments")
    void testCustomPluggableSource() throws DaoException {
        String data = """
                # Custom Semicolon Separated Data
                Category; ID; Name; Brand; Country; Price; Quantity; Spec1; Spec2; Spec3
                SKINCARE; SK-100; Serum; Ordinary; Canada; 9.99; 15; ALL; 30; 0
                MAKEUP; MK-100; Eyeliner; NYX; USA; 8.50; 40; EYES; Black; true
                """;
        CompositeCosmeticCsvSource delegateParser = new CompositeCosmeticCsvSource("in-memory");
        Source<CosmeticProduct> inMemorySource = new Source<>() {
            @Override
            public String csvName() {
                return "in-memory-stream";
            }

            @Override
            public BufferedReader openReader() {
                return new BufferedReader(new StringReader(data));
            }

            @Override
            public CosmeticProduct parse(String line) {
                return delegateParser.parse(line);
            }
        };

        CosmeticProductDao<CosmeticProduct> customDao = new FileCosmeticProductDao<>(inMemorySource);
        assertEquals(2, customDao.findAll().size());
        assertTrue(customDao.findById("SK-100").isPresent());
        assertTrue(customDao.findById("MK-100").isPresent());
    }
}
