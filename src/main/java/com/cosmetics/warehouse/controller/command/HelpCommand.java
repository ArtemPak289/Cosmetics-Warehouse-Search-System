package com.cosmetics.warehouse.controller.command;

import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.CONSOLE_INNER_WIDTH;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleBottom;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleBoxLine;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleMiddle;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleTop;

/**
 * Command returning the list of available commands and their usage syntax.
 */
public final class HelpCommand implements Command {

    @Override
    public String execute(String request) {
        int w = CONSOLE_INNER_WIDTH;
        return String.join("\n",
                singleTop(w),
                singleBoxLine("Available commands:", w, true),
                singleMiddle(w),
                singleBoxLine(" HELP                         Display available commands", w, false),
                singleBoxLine(" INFO                         Display application and developer details", w, false),
                singleBoxLine(" LIST_ALL                     List all products in the warehouse inventory", w, false),
                singleBoxLine(" SORT <ORDER>                 Sort products by order (e.g., SORT PRICE_ASC)", w, false),
                singleBoxLine("                              Orders: ID_ASC/DESC, NAME_ASC/DESC, PRICE_ASC/DESC,", w, false),
                singleBoxLine("                                      QUANTITY_ASC/DESC, TOTAL_COST_DESC,", w, false),
                singleBoxLine("                                      CATEGORY_ASC, BRAND_ASC", w, false),
                singleBoxLine(" FIND_BY_ID <ID>              Find a product by its ID (e.g., FIND_BY_ID SK-001)", w, false),
                singleBoxLine(" FIND_BY_CATEGORY <CATEGORY>  Filter by: SKINCARE, MAKEUP, FRAGRANCE, HAIRCARE", w, false),
                singleBoxLine(" SEARCH <key=value ...>       Search by criteria (supports quoted values), e.g.:", w, false),
                singleBoxLine("                              SEARCH category=SKINCARE minPrice=10 maxPrice=30 skinType=DRY", w, false),
                singleBoxLine(" STATS                        Display inventory statistics (count, units, total value)", w, false),
                singleBoxLine(" EXIT                         Exit the application (alias: QUIT)", w, false),
                singleMiddle(w),
                singleBoxLine(" Aliases: FIND_ALL/ALL/LIST -> LIST_ALL | FIND_ID -> FIND_BY_ID | FIND_CATEGORY/CATEGORY", w, false),
                singleBoxLine("          Short sort orders: ID, NAME, PRICE, QUANTITY (QTY), TOTAL, CATEGORY, BRAND", w, false),
                singleBottom(w)
        );
    }
}
