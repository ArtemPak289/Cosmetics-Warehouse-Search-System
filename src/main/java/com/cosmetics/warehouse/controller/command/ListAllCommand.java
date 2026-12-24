package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.service.CosmeticService;
import com.cosmetics.warehouse.service.ServiceException;
import com.cosmetics.warehouse.service.ServiceFactory;

import java.util.List;

/**
 * Command retrieving all cosmetic products in the warehouse inventory.
 */
public final class ListAllCommand implements Command {

    @Override
    public String execute(String request) {
        CosmeticService service = ServiceFactory.getInstance().getCosmeticService();
        try {
            List<CosmeticProduct> products = service.findAll();
            return CommandResponseFormatter.formatProducts(products);
        } catch (ServiceException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }
    }
}
