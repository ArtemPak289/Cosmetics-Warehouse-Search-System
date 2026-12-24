package com.cosmetics.warehouse.controller;

/**
 * Thread-safe singleton factory providing access to the application {@link Controller}.
 */
public final class ControllerFactory {
    private static final ControllerFactory INSTANCE = new ControllerFactory();
    private static volatile Controller customController;
    private final Controller defaultController = new CosmeticController();

    private ControllerFactory() {
        // Singleton
    }

    public static ControllerFactory getInstance() {
        return INSTANCE;
    }

    /**
     * Optionally registers a custom {@link Controller} instance once.
     * Subsequent calls are ignored until {@link #reset()} is called in tests.
     */
    public static synchronized void init(Controller controller) {
        if (controller == null) {
            throw new IllegalArgumentException("Controller must not be null");
        }
        if (customController == null) {
            customController = controller;
        }
    }

    public Controller getController() {
        Controller current = customController;
        return (current != null) ? current : defaultController;
    }

    /**
     * Package-private reset hook for isolating unit tests within the same JVM.
     */
    static synchronized void reset() {
        customController = null;
    }
}
