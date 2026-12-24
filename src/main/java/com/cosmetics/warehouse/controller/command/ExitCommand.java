package com.cosmetics.warehouse.controller.command;

import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.CONSOLE_INNER_WIDTH;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.doubleBottom;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.doubleBoxLine;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.doubleTop;

/**
 * Command signaling graceful application termination.
 */
public final class ExitCommand implements Command {

    @Override
    public String execute(String request) {
        int w = CONSOLE_INNER_WIDTH;
        return String.join("\n",
                doubleTop(w),
                doubleBoxLine("Exiting Cosmetics Warehouse Search System. Goodbye!", w, true),
                doubleBottom(w)
        );
    }
}
