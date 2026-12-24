package com.cosmetics.warehouse.startup;

import com.cosmetics.warehouse.controller.Controller;
import com.cosmetics.warehouse.controller.ControllerFactory;
import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.view.ConsoleView;
import com.cosmetics.warehouse.view.View;
import com.cosmetics.warehouse.view.ViewFactory;

import java.io.InputStream;
import java.io.PrintStream;

/**
 * Application entry point in the Startup layer for the Cosmetics Warehouse Search System.
 */
public final class Main {

    private Main() {
        // Entry point
    }

    public static void main(String[] args) {
        int exitCode = run(args, System.in, System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    /**
     * Bootstraps all layers via {@link ApplicationInitializer} and starts the {@link View}.
     *
     * @param args optional CLI arguments ({@code args[0]} may specify a custom inventory file path)
     * @param in   input stream for reading user commands
     * @param out  output stream for displaying results
     * @param err  error stream for startup failures
     * @return {@code 0} on normal completion, {@code 1} if initialization failed
     */
    public static int run(String[] args, InputStream in, PrintStream out, PrintStream err) {
        ApplicationInitializer initializer = new WarehouseInitializer();
        try {
            initializer.init(args);
        } catch (DaoException | IllegalArgumentException e) {
            err.println("ERROR: Failed to initialize warehouse inventory: " + e.getMessage());
            return 1;
        }

        if (in == System.in && out == System.out) {
            View view = ViewFactory.getInstance().getView();
            view.start();
        } else {
            Controller controller = ControllerFactory.getInstance().getController();
            View view = new ConsoleView(controller, in, out);
            view.start();
        }
        return 0;
    }
}
