package com.cosmetics.warehouse.controller.command;

/**
 * Enumeration of all supported commands in the Cosmetics Warehouse Search System.
 */
public enum CommandName {
    HELP,
    INFO,
    LIST_ALL,
    SORT,
    FIND_BY_ID,
    FIND_BY_CATEGORY,
    SEARCH,
    STATS,
    EXIT,
    WRONG_REQUEST
}
