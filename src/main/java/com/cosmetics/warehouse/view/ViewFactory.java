package com.cosmetics.warehouse.view;

/**
 * Thread-safe singleton factory providing access to the application {@link View}.
 */
public final class ViewFactory {
    private static final ViewFactory INSTANCE = new ViewFactory();
    private static volatile View customView;
    private final View defaultView = new ConsoleView();

    private ViewFactory() {
        // Singleton
    }

    public static ViewFactory getInstance() {
        return INSTANCE;
    }

    /**
     * Optionally registers a custom {@link View} instance once.
     * Subsequent calls are ignored until {@link #reset()} is called in tests.
     */
    public static synchronized void init(View view) {
        if (view == null) {
            throw new IllegalArgumentException("View must not be null");
        }
        if (customView == null) {
            customView = view;
        }
    }

    public View getView() {
        View current = customView;
        return (current != null) ? current : defaultView;
    }

    /**
     * Package-private reset hook for isolating unit tests within the same JVM.
     */
    static synchronized void reset() {
        customView = null;
    }
}
