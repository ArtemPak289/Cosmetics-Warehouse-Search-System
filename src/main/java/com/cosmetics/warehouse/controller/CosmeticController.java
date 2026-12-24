package com.cosmetics.warehouse.controller;

import com.cosmetics.warehouse.controller.command.Command;
import com.cosmetics.warehouse.controller.command.CommandProvider;
import com.cosmetics.warehouse.controller.command.CommandResponseFormatter;

/**
 * Front Controller implementation dispatching incoming requests to the appropriate {@link Command}
 * via {@link CommandProvider}.
 */
public final class CosmeticController implements Controller {
    private final CommandProvider provider;

    public CosmeticController() {
        this(new CommandProvider());
    }

    public CosmeticController(CommandProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("CommandProvider must not be null");
        }
        this.provider = provider;
    }

    @Override
    public String executeTask(String request) {
        if (request == null || request.isBlank()) {
            return provider.getCommand(null).execute(request);
        }
        String trimmed = request.trim();
        int delimiterIndex = CommandResponseFormatter.indexOfWhitespace(trimmed);
        String commandName = (delimiterIndex >= 0)
                ? trimmed.substring(0, delimiterIndex)
                : trimmed;
        Command executionCommand = provider.getCommand(commandName);
        return executionCommand.execute(trimmed);
    }
}
