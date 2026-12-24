package com.cosmetics.warehouse.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.controller.Controller;
import com.cosmetics.warehouse.controller.ControllerFactory;
import com.cosmetics.warehouse.dao.DaoFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConsoleView Tests")
class ConsoleViewTest {

    private Controller controller;

    @BeforeEach
    void setUp() {
        DaoFactory.initDefault();
        controller = ControllerFactory.getInstance().getController();
    }

    @Test
    @DisplayName("Should display app info, developer info, and menu on startup, then process inline commands")
    void testStartupHeaderAndInlineCommands() {
        String userScript = """
                LIST_ALL
                FIND_BY_ID SK-001
                SORT PRICE_ASC
                SEARCH category=SKINCARE country=France minSpf=30
                STATS
                UNKNOWN_CMD
                EXIT
                """;
        String output = runSession(userScript);

        assertTrue(output.contains("Application: Cosmetics Warehouse Search System"));
        assertTrue(output.contains("Version: 1.0.0"));
        assertTrue(output.contains("Developer: Artyom Pak"));
        assertTrue(output.contains("Available commands:"));

        assertTrue(output.contains("Found 12 product(s):"));
        assertTrue(output.contains("Hydrating Facial Cleanser"));
        assertTrue(output.contains("Anthelios Mineral Sunscreen"));
        assertTrue(output.contains("Distinct Products: 12"));
        assertTrue(output.contains("ERROR: Unknown or invalid command."));
        assertTrue(output.contains("Exiting Cosmetics Warehouse Search System. Goodbye!"));
    }

    @Test
    @DisplayName("Should interactively prompt for missing parameters when bare command names are entered")
    void testInteractiveParameterPrompts() {
        String userScript = """
                SORT
                PRICE_DESC
                FIND_BY_ID
                MK-001
                FIND_BY_CATEGORY
                FRAGRANCE
                SEARCH
                area=LIPS shade="Ruby Woo"
                QUIT
                """;
        String output = runSession(userScript);

        assertTrue(output.contains("Enter sort order"));
        assertTrue(output.contains("Enter product ID"));
        assertTrue(output.contains("Enter category"));
        assertTrue(output.contains("Enter search parameters"));
        assertTrue(output.contains("Retro Matte Lipstick"));
        assertTrue(output.contains("Sauvage Eau de Parfum"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    @DisplayName("Should handle blank lines and unexpected EOF gracefully")
    void testBlankLinesAndEofHandling() {
        String output = runSession("\n   \nFIND_BY_ID\n");
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    @DisplayName("Should validate constructor arguments")
    void testConstructorValidation() {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        PrintStream out = new PrintStream(new ByteArrayOutputStream());

        assertThrows(NullPointerException.class, () -> new ConsoleView(null, in, out));
        assertThrows(NullPointerException.class, () -> new ConsoleView(controller, null, out));
        assertThrows(NullPointerException.class, () -> new ConsoleView(controller, in, null));
    }

    private String runSession(String input) {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        ConsoleView view = new ConsoleView(controller, in, out);
        view.start();
        return outBytes.toString(StandardCharsets.UTF_8);
    }
}
