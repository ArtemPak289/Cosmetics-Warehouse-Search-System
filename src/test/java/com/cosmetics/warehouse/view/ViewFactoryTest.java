package com.cosmetics.warehouse.view;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ViewFactory Tests")
class ViewFactoryTest {

    @BeforeEach
    void setUp() {
        ViewFactory.reset();
    }

    @AfterEach
    void tearDown() {
        ViewFactory.reset();
    }

    @Test
    @DisplayName("Should return default View and enforce single custom initialization")
    void testViewFactorySingleInit() {
        assertNotNull(ViewFactory.getInstance().getView());

        AtomicBoolean started = new AtomicBoolean(false);
        View custom1 = () -> started.set(true);
        View custom2 = () -> {
        };

        ViewFactory.init(custom1);
        ViewFactory.init(custom2);

        assertSame(custom1, ViewFactory.getInstance().getView());
        ViewFactory.getInstance().getView().start();
        assertTrue(started.get());
    }

    @Test
    @DisplayName("Should reject null view in init")
    void testViewFactoryValidation() {
        assertThrows(IllegalArgumentException.class, () -> ViewFactory.init(null));
    }
}
