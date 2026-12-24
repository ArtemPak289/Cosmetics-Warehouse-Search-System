package com.cosmetics.warehouse.controller.command;

import java.util.EnumMap;
import java.util.Map;

/**
 * Central repository mapping {@link CommandName} keys to singleton {@link Command} instances.
 */
public final class CommandProvider {
    private final Map<CommandName, Command> repository = new EnumMap<>(CommandName.class);

    public CommandProvider() {
        repository.put(CommandName.HELP, new HelpCommand());
        repository.put(CommandName.INFO, new InfoCommand());
        repository.put(CommandName.LIST_ALL, new ListAllCommand());
        repository.put(CommandName.SORT, new SortCommand());
        repository.put(CommandName.FIND_BY_ID, new FindByIdCommand());
        repository.put(CommandName.FIND_BY_CATEGORY, new FindByCategoryCommand());
        repository.put(CommandName.SEARCH, new SearchCommand());
        repository.put(CommandName.STATS, new StatsCommand());
        repository.put(CommandName.EXIT, new ExitCommand());
        repository.put(CommandName.WRONG_REQUEST, new WrongRequestCommand());
    }

    public Command getCommand(String name) {
        if (name == null || name.isBlank()) {
            return repository.get(CommandName.WRONG_REQUEST);
        }
        try {
            CommandName commandName = resolveCommandName(name.trim().toUpperCase());
            Command command = repository.get(commandName);
            return (command != null) ? command : repository.get(CommandName.WRONG_REQUEST);
        } catch (IllegalArgumentException | NullPointerException e) {
            return repository.get(CommandName.WRONG_REQUEST);
        }
    }

    private static CommandName resolveCommandName(String upperName) {
        return switch (upperName) {
            case "FIND_ALL", "ALL", "LIST" -> CommandName.LIST_ALL;
            case "FIND_ID" -> CommandName.FIND_BY_ID;
            case "FIND_CATEGORY", "CATEGORY" -> CommandName.FIND_BY_CATEGORY;
            case "QUIT" -> CommandName.EXIT;
            default -> CommandName.valueOf(upperName);
        };
    }
}
