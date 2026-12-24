package com.cosmetics.warehouse.criteria;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.SkinType;
import com.cosmetics.warehouse.model.SkincareProduct;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CosmeticProductCriteria Tests")
class CosmeticProductCriteriaTest {

    private final Brand cerave = new Brand("CeraVe", "USA");
    private final SkincareProduct product = new SkincareProduct(
            "SK-001", "Hydrating Facial Cleanser", cerave, 15.00, 45,
            SkinType.DRY, 473, 0
    );

    @Test
    @DisplayName("Should match when all criteria fields including country and quantity match")
    void testMatchingProduct() {
        CosmeticProductCriteria criteria = CosmeticProductCriteria.builder()
                .id("SK-001")
                .nameQuery("cleanser")
                .brandName("CeraVe")
                .brandCountry("USA")
                .priceRange(new Range<>(10.00, 20.00))
                .quantityRange(new Range<>(20, 60))
                .category(ProductCategory.SKINCARE)
                .build();

        assertTrue(criteria.matches(product));
        assertEquals("SK-001", criteria.getId());
        assertEquals("cleanser", criteria.getNameQuery());
        assertEquals("CeraVe", criteria.getBrandName());
        assertEquals("USA", criteria.getBrandCountry());
        assertEquals(10.00, criteria.getMinPrice());
        assertEquals(20.00, criteria.getMaxPrice());
        assertEquals(20, criteria.getMinQuantity());
        assertEquals(60, criteria.getMaxQuantity());
        assertEquals(ProductCategory.SKINCARE, criteria.getCategory());
    }

    @Test
    @DisplayName("Should fail when any field does not match")
    void testNonMatchingProduct() {
        assertFalse(CosmeticProductCriteria.builder().id("SK-999").build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().nameQuery("Lipstick").build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().brandName("Dior").build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().brandCountry("France").build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().minPrice(20.00).build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().maxPrice(10.00).build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().minQuantity(50).build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().maxQuantity(10).build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().category(ProductCategory.MAKEUP).build().matches(product));
        assertFalse(CosmeticProductCriteria.builder().build().matches(null));
    }

    @Test
    @DisplayName("Should reject negative or inverted price and quantity ranges")
    void testInvalidRangeValidation() {
        assertThrows(IllegalArgumentException.class, () ->
                CosmeticProductCriteria.builder().minPrice(-1.0).build());
        assertThrows(IllegalArgumentException.class, () ->
                CosmeticProductCriteria.builder().minPrice(50.0).maxPrice(10.0).build());
        assertThrows(IllegalArgumentException.class, () ->
                CosmeticProductCriteria.builder().minQuantity(-5).build());
        assertThrows(IllegalArgumentException.class, () ->
                CosmeticProductCriteria.builder().minQuantity(30).maxQuantity(10).build());
        assertThrows(IllegalArgumentException.class, () ->
                CosmeticProductCriteria.builder().minPrice(Double.POSITIVE_INFINITY).build());
        assertThrows(IllegalArgumentException.class, () ->
                CosmeticProductCriteria.builder().maxPrice(Double.NaN).build());
    }
}
