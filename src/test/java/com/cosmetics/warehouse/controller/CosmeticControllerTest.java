package com.cosmetics.warehouse.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.controller.command.CommandResponseFormatter;
import com.cosmetics.warehouse.dao.DaoFactory;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CosmeticController & Commands Integration Tests")
class CosmeticControllerTest {

    private Controller controller;

    @BeforeEach
    void setUp() {
        DaoFactory.initDefault();
        controller = ControllerFactory.getInstance().getController();
    }

    @Test
    @DisplayName("HELP, INFO, STATS, and EXIT commands should return formatted output")
    void testGeneralCommands() {
        String help = controller.executeTask("HELP");
        assertTrue(help.contains("Available commands:"));
        assertTrue(help.contains("SEARCH"));

        String info = controller.executeTask("INFO");
        assertTrue(info.contains("Cosmetics Warehouse Search System"));
        assertTrue(info.contains("Artyom Pak"));

        String stats = controller.executeTask("STATS");
        assertTrue(stats.contains("Distinct Products: 12"));
        assertTrue(stats.contains("Total Units in Stock: 462"));

        String exit = controller.executeTask("EXIT");
        assertTrue(exit.contains("Goodbye"));
    }

    @Test
    @DisplayName("LIST_ALL and SORT commands should format inventory products")
    void testListAllAndSortCommands() {
        String all = controller.executeTask("LIST_ALL");
        assertTrue(all.contains("Found 12 product(s):"));
        assertTrue(all.contains("SK-001"));
        assertTrue(all.contains("HC-003"));

        String sortedByPriceAsc = controller.executeTask("SORT PRICE_ASC");
        assertTrue(sortedByPriceAsc.contains("Found 12 product(s):"));
        int indexCheap = sortedByPriceAsc.indexOf("SK-003");
        int indexExpensive = sortedByPriceAsc.indexOf("FR-001");
        assertTrue(indexCheap < indexExpensive, "Cheapest product SK-003 should appear before FR-001");

        assertTrue(controller.executeTask("SORT").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SORT INVALID_ORDER").startsWith("ERROR:"));
    }

    @Test
    @DisplayName("FIND_BY_ID and FIND_BY_CATEGORY commands should return matches or no-match message")
    void testFindByIdAndCategoryCommands() {
        String byId = controller.executeTask("FIND_BY_ID SK-002");
        assertTrue(byId.contains("Found 1 product(s):"));
        assertTrue(byId.contains("Anthelios Mineral Sunscreen"));

        assertEquals(CommandResponseFormatter.NO_PRODUCTS_FOUND, controller.executeTask("FIND_BY_ID NON-EXISTENT"));
        assertTrue(controller.executeTask("FIND_BY_ID").startsWith("ERROR:"));

        String byCategory = controller.executeTask("FIND_BY_CATEGORY MAKEUP");
        assertTrue(byCategory.contains("Found 3 product(s):"));
        assertTrue(byCategory.contains("MK-001"));

        assertTrue(controller.executeTask("FIND_BY_CATEGORY").startsWith("ERROR:"));
        assertTrue(controller.executeTask("FIND_BY_CATEGORY ELECTRONICS").startsWith("ERROR:"));
    }

    @Test
    @DisplayName("SEARCH command should filter by multi-parameter criteria including quoted strings and categories")
    void testSearchCommand() {
        // Skincare search with SPF and country
        String skincareResp = controller.executeTask("SEARCH category=SKINCARE country=France minSpf=30");
        assertTrue(skincareResp.contains("Found 1 product(s):"));
        assertTrue(skincareResp.contains("SK-002"));

        // Makeup search with quoted shade
        String makeupResp = controller.executeTask("SEARCH category=MAKEUP area=LIPS shade=\"Ruby Woo\" waterproof=true");
        assertTrue(makeupResp.contains("Found 1 product(s):"));
        assertTrue(makeupResp.contains("MK-001"));

        // Fragrance search by scent family and volume
        String fragranceResp = controller.executeTask("SEARCH fragranceType=EAU_DE_PARFUM scent=\"Woody Aromatic\" minVolume=50");
        assertTrue(fragranceResp.contains("Found 1 product(s):"));
        assertTrue(fragranceResp.contains("FR-001"));

        // Haircare search by hairType and sulfateFree
        String haircareResp = controller.executeTask("SEARCH hairType=DAMAGED sulfateFree=true");
        assertTrue(haircareResp.contains("Found 1 product(s):"));
        assertTrue(haircareResp.contains("HC-001"));

        // Cross-category volumetric & price search
        String volumetricResp = controller.executeTask("SEARCH minVolume=250 maxPrice=40");
        assertTrue(volumetricResp.contains("Found 3 product(s):"));

        // No matches
        String noMatches = controller.executeTask("SEARCH minPrice=500 maxPrice=1000");
        assertEquals(CommandResponseFormatter.NO_PRODUCTS_FOUND, noMatches);
    }

    @Test
    @DisplayName("Should return graceful ERROR messages on unknown commands or malformed search parameters")
    void testErrorHandling() {
        assertTrue(controller.executeTask(null).startsWith("ERROR:"));
        assertTrue(controller.executeTask("   ").startsWith("ERROR:"));
        assertTrue(controller.executeTask("UNKNOWN_CMD arg1").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH invalid_syntax_without_equals").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH unknownKey=123").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH minPrice=not_a_number").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH minPrice=100 maxPrice=10").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH minPrice=Infinity").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH category=MAKEUP skinType=DRY").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH skinType=DRY hairType=DAMAGED").startsWith("ERROR:"));
        assertTrue(controller.executeTask("SEARCH category=TOYS").contains("allowed:"));
        assertTrue(controller.executeTask("FIND_BY_ID\tSK-001").contains("Hydrating Facial Cleanser"));
    }
}
