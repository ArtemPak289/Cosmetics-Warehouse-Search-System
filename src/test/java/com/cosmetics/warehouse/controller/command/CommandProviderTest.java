package com.cosmetics.warehouse.controller.command;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CommandProvider Tests")
class CommandProviderTest {

    private final CommandProvider provider = new CommandProvider();

    @Test
    @DisplayName("Should resolve all registered commands and aliases case-insensitively")
    void testCommandResolution() {
        assertInstanceOf(HelpCommand.class, provider.getCommand("help"));
        assertInstanceOf(InfoCommand.class, provider.getCommand("INFO"));
        assertInstanceOf(ListAllCommand.class, provider.getCommand("LIST_ALL"));
        assertInstanceOf(ListAllCommand.class, provider.getCommand("find_all"));
        assertInstanceOf(SortCommand.class, provider.getCommand("SORT"));
        assertInstanceOf(FindByIdCommand.class, provider.getCommand("FIND_BY_ID"));
        assertInstanceOf(FindByCategoryCommand.class, provider.getCommand("FIND_BY_CATEGORY"));
        assertInstanceOf(SearchCommand.class, provider.getCommand("search"));
        assertInstanceOf(StatsCommand.class, provider.getCommand("STATS"));
        assertInstanceOf(ExitCommand.class, provider.getCommand("EXIT"));
        assertInstanceOf(ExitCommand.class, provider.getCommand("quit"));
    }

    @Test
    @DisplayName("Should return WrongRequestCommand for unknown, blank, or null command names")
    void testFallbackToWrongRequest() {
        assertInstanceOf(WrongRequestCommand.class, provider.getCommand("UNKNOWN_COMMAND"));
        assertInstanceOf(WrongRequestCommand.class, provider.getCommand(""));
        assertInstanceOf(WrongRequestCommand.class, provider.getCommand("   "));
        assertInstanceOf(WrongRequestCommand.class, provider.getCommand(null));
    }
}
