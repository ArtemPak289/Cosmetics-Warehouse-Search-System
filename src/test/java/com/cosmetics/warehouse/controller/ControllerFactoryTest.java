package com.cosmetics.warehouse.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ControllerFactory Tests")
class ControllerFactoryTest {

    @BeforeEach
    void setUp() {
        ControllerFactory.reset();
    }

    @AfterEach
    void tearDown() {
        ControllerFactory.reset();
    }

    @Test
    @DisplayName("Should provide default Controller and enforce single custom init")
    void testControllerFactorySingleInit() {
        Controller defaultController = ControllerFactory.getInstance().getController();
        assertNotNull(defaultController);

        Controller custom1 = request -> "CUSTOM_1";
        Controller custom2 = request -> "CUSTOM_2";

        ControllerFactory.init(custom1);
        ControllerFactory.init(custom2); // Should be ignored

        assertSame(custom1, ControllerFactory.getInstance().getController());
        assertEquals("CUSTOM_1", ControllerFactory.getInstance().getController().executeTask("ANY"));
    }

    @Test
    @DisplayName("Should reject null controller in init")
    void testControllerFactoryValidation() {
        assertThrows(IllegalArgumentException.class, () -> ControllerFactory.init(null));
    }
}
