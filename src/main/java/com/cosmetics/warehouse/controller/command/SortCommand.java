package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.service.CosmeticService;
import com.cosmetics.warehouse.service.ServiceException;
import com.cosmetics.warehouse.service.ServiceFactory;
import com.cosmetics.warehouse.service.SortOrder;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Command retrieving all warehouse products sorted by the requested {@link SortOrder}.
 */
public final class SortCommand implements Command {

    @Override
    public String execute(String request) {
        String arg = CommandResponseFormatter.extractArguments(request);
        if (arg.isEmpty()) {
            return CommandResponseFormatter.formatError("Sort order parameter is required (e.g., SORT PRICE_ASC)");
        }
        SortOrder sortOrder;
        try {
            sortOrder = SortOrder.fromString(arg);
        } catch (IllegalArgumentException e) {
            String allowed = Arrays.stream(SortOrder.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            return CommandResponseFormatter.formatError(
                    "Invalid sort order: " + arg + " (allowed: " + allowed + ")"
            );
        }

        CosmeticService service = ServiceFactory.getInstance().getCosmeticService();
        try {
            List<CosmeticProduct> sorted = service.findAllSorted(sortOrder);
            return CommandResponseFormatter.formatProducts(sorted);
        } catch (ServiceException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }
    }
}
