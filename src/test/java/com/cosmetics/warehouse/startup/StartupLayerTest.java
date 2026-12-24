package com.cosmetics.warehouse.startup;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.cosmetics.warehouse.dao.DaoFactoryTestHelper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Startup Layer & Main Entry Point Tests")
class StartupLayerTest {

    @BeforeEach
    void setUp() {
        DaoFactoryTestHelper.resetDaoFactory();
    }

    @AfterEach
    void tearDown() {
        DaoFactoryTestHelper.resetDaoFactory();
    }

    @Test
    @DisplayName("Main.run should initialize default inventory and execute user session cleanly")
    void testDefaultStartupRun() {
        String input = "FIND_BY_ID FR-001\nSEARCH minPrice=500\nEXIT\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        int exitCode = Main.run(
                new String[0],
                in,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8)
        );

        assertEquals(0, exitCode);
        String out = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("Sauvage Eau de Parfum"));
        assertTrue(out.contains("No matching products found."));
        assertEquals("", errBytes.toString(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Main.run should initialize from custom pre-formatted text file passed via CLI args")
    void testCustomTextInventoryStartup() {
        String input = "LIST_ALL\nSORT TOTAL_COST_DESC\nEXIT\n";
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        int exitCode = Main.run(
                new String[]{"src/test/resources/inventory.txt"},
                in,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8)
        );

        assertEquals(0, exitCode);
        String out = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(out.contains("Found 12 product(s):"));
        assertEquals("", errBytes.toString(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("Main.run should return exit code 1 with graceful ERROR message on missing or malformed file")
    void testInvalidInventoryStartup() {
        ByteArrayInputStream in = new ByteArrayInputStream("EXIT\n".getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

        int missingCode = Main.run(
                new String[]{"non_existent_inventory.txt"},
                in,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8)
        );
        assertEquals(1, missingCode);
        assertTrue(errBytes.toString(StandardCharsets.UTF_8).startsWith("ERROR:"));

        DaoFactoryTestHelper.resetDaoFactory();
        errBytes.reset();

        int malformedCode = Main.run(
                new String[]{"src/test/resources/malformed_inventory.csv"},
                in,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8)
        );
        assertEquals(1, malformedCode);
        assertTrue(errBytes.toString(StandardCharsets.UTF_8).startsWith("ERROR:"));
    }
}
