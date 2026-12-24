package com.cosmetics.warehouse.service;

/**
 * Thread-safe singleton factory providing access to {@link CosmeticService}.
 * Supports custom initialization once via {@link #init(CosmeticService)} or falls back
 * to a default {@link CosmeticServiceImpl} instance.
 */
public final class ServiceFactory {
    private static final ServiceFactory INSTANCE = new ServiceFactory();
    private static volatile CosmeticService customService;
    private final CosmeticService defaultService = new CosmeticServiceImpl();

    private ServiceFactory() {
        // Singleton
    }

    public static ServiceFactory getInstance() {
        return INSTANCE;
    }

    /**
     * Optionally registers a custom {@link CosmeticService} implementation once.
     * Subsequent calls are ignored until {@link #reset()} is invoked in tests.
     */
    public static synchronized void init(CosmeticService service) {
        if (service == null) {
            throw new IllegalArgumentException("CosmeticService must not be null");
        }
        if (customService == null) {
            customService = service;
        }
    }

    public CosmeticService getCosmeticService() {
        CosmeticService current = customService;
        return (current != null) ? current : defaultService;
    }

    /**
     * Package-private reset hook for isolating unit tests within the same JVM.
     */
    static synchronized void reset() {
        customService = null;
    }
}
