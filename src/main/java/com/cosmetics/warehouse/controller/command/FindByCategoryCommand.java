package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.service.CosmeticService;
import com.cosmetics.warehouse.service.ServiceException;
import com.cosmetics.warehouse.service.ServiceFactory;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Command searching for all products in a given {@link ProductCategory}.
 */
public final class FindByCategoryCommand implements Command {

    @Override
    public String execute(String request) {
        String categoryArg = CommandResponseFormatter.extractArguments(request);
        if (categoryArg.isEmpty()) {
            return CommandResponseFormatter.formatError(
                    "Product category parameter is required (SKINCARE, MAKEUP, FRAGRANCE, HAIRCARE)"
            );
        }
        ProductCategory category;
        try {
            category = ProductCategory.valueOf(categoryArg.toUpperCase());
        } catch (IllegalArgumentException e) {
            String allowed = Arrays.stream(ProductCategory.values())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            return CommandResponseFormatter.formatError(
                    "Unknown product category: " + categoryArg + " (allowed: " + allowed + ")"
            );
        }

        CosmeticService service = ServiceFactory.getInstance().getCosmeticService();
        try {
            List<CosmeticProduct> products = service.findByCategory(category);
            return CommandResponseFormatter.formatProducts(products);
        } catch (ServiceException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }
    }
}
