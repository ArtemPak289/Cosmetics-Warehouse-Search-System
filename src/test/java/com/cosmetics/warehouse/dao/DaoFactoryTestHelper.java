package com.cosmetics.warehouse.dao;

/**
 * Test helper exposing package-private {@link DaoFactory#reset()} for Startup layer integration tests.
 */
public final class DaoFactoryTestHelper {
    private DaoFactoryTestHelper() {
    }

    public static void resetDaoFactory() {
        DaoFactory.reset();
    }
}
