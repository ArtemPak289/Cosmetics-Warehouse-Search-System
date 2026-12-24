package com.cosmetics.warehouse.dao.source;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.model.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CSV Source Hierarchy & Parser Tests")
class CsvSourceHierarchyTest {

    @Test
    @DisplayName("Category sources should parse category CSV rows and validate wrong formats")
    void testCategorySourcesParsing() {
        SkincareCsvSource skincareSource = new SkincareCsvSource("skincare-test.csv");
        assertEquals("skincare-test.csv", skincareSource.csvName());

        SkincareProduct skincare = skincareSource.parse("SK-001;Hydrating Facial Cleanser;CeraVe;USA;14.99;45;DRY;473;0");
        assertEquals("SK-001", skincare.getId());
        assertEquals(45, skincare.getQuantity());
        assertEquals(SkinType.DRY, skincare.getSkinType());

        MakeupCsvSource makeupSource = new MakeupCsvSource("makeup-test.csv");
        MakeupProduct makeup = makeupSource.parse("MK-001;Retro Matte Lipstick;M.A.C;Canada;23.00;60;LIPS;Ruby Woo;true");
        assertEquals(ApplicationArea.LIPS, makeup.getApplicationArea());
        assertTrue(makeup.isWaterproof());

        FragranceCsvSource fragranceSource = new FragranceCsvSource("fragrance-test.csv");
        FragranceProduct fragrance = fragranceSource.parse("FR-001;Sauvage;Dior;France;145.00;15;EAU_DE_PARFUM;Woody Aromatic;100");
        assertEquals(FragranceType.EAU_DE_PARFUM, fragrance.getFragranceType());
        assertEquals(100, fragrance.getVolumeMl());

        HaircareCsvSource haircareSource = new HaircareCsvSource("haircare-test.csv");
        HaircareProduct haircare = haircareSource.parse("HC-001;No. 4 Shampoo;Olaplex;USA;30.00;35;DAMAGED;250;true");
        assertEquals(HairType.DAMAGED, haircare.getHairType());
        assertTrue(haircare.isSulfateFree());
    }

    @Test
    @DisplayName("Sources should throw exceptions on invalid enum, negative values, wrong column count, or bad price")
    void testMalformedRowsThrowExceptions() {
        SkincareCsvSource source = new SkincareCsvSource("skincare-test.csv");

        // Wrong skin type enum
        assertThrows(IllegalArgumentException.class, () ->
                source.parse("SK-01;Cream;CeraVe;USA;10.0;5;INVALID_SKIN;100;0"));
        // Zero volume
        assertThrows(IllegalArgumentException.class, () ->
                source.parse("SK-01;Cream;CeraVe;USA;10.0;5;DRY;0;0"));
        // Bad price format
        assertThrows(NumberFormatException.class, () ->
                source.parse("SK-01;Cream;CeraVe;USA;not_a_number;5;DRY;100;0"));
        // Too few columns
        assertThrows(IllegalArgumentException.class, () ->
                source.parse("SK-01;Cream;CeraVe;USA;10.0"));
        // Category mismatch on unified line
        assertThrows(IllegalArgumentException.class, () ->
                source.parse("MAKEUP,MK-01,Lipstick,MAC,Canada,23.0,10,LIPS,Red,true"));

        CompositeCosmeticCsvSource composite = new CompositeCosmeticCsvSource("inventory.csv");
        assertThrows(IllegalArgumentException.class, () ->
                composite.parse("UNKNOWN_CATEGORY,ID-1,Name,Brand,USA,10.0,5,A,B,C"));
    }
}

