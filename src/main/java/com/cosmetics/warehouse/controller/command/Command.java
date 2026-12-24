package com.cosmetics.warehouse.controller.command;

/**
 * Command pattern interface encapsulating a single controller action.
 */
public interface Command {

    /**
     * Executes the command using parameters extracted from the request and returns a formatted response.
     *
     * @param request full command request line
     * @return formatted response string
     */
    String execute(String request);
}
