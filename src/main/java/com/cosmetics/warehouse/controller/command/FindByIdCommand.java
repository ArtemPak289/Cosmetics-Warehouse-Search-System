package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.service.CosmeticService;
import com.cosmetics.warehouse.service.ServiceException;
import com.cosmetics.warehouse.service.ServiceFactory;

import java.util.Optional;

/**
 * Command searching for a specific product by its ID.
 */
public final class FindByIdCommand implements Command {

    @Override
    public String execute(String request) {
        String id = CommandResponseFormatter.extractArguments(request);
        if (id.isEmpty()) {
            return CommandResponseFormatter.formatError("Product ID parameter is required (e.g., FIND_BY_ID SK-001)");
        }
        CosmeticService service = ServiceFactory.getInstance().getCosmeticService();
        try {
            Optional<CosmeticProduct> product = service.findById(id);
            return CommandResponseFormatter.formatSingleProduct(product);
        } catch (ServiceException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }
    }
}
