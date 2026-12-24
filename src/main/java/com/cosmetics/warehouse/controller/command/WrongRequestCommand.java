package com.cosmetics.warehouse.controller.command;

/**
 * Fallback command executed when an unknown or blank request is received.
 */
public final class WrongRequestCommand implements Command {

    @Override
    public String execute(String request) {
        return CommandResponseFormatter.formatError(
                "Unknown or invalid command. Type HELP to see the list of available commands."
        );
    }
}
