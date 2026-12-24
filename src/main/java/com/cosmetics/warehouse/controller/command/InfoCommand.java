package com.cosmetics.warehouse.controller.command;

import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.CONSOLE_INNER_WIDTH;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.doubleBottom;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.doubleBoxLine;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.doubleTop;

/**
 * Command displaying application title, version, creation date, and developer information.
 */
public final class InfoCommand implements Command {

    @Override
    public String execute(String request) {
        int w = CONSOLE_INNER_WIDTH;
        return String.join("\n",
                doubleTop(w),
                doubleBoxLine("", w, true),
                doubleBoxLine("COSMETICS WAREHOUSE SEARCH SYSTEM", w, true),
                doubleBoxLine("", w, true),
                doubleBoxLine("Application: Cosmetics Warehouse Search System", w, true),
                doubleBoxLine("Version: 1.0.0", w, true),
                doubleBoxLine("Created: 2026-10-01", w, true),
                doubleBoxLine("Developer: Artyom Pak", w, true),
                doubleBoxLine("", w, true),
                doubleBottom(w)
        );
    }
}
