package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.service.CosmeticService;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.service.ServiceException;
import com.cosmetics.warehouse.service.ServiceFactory;

import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.CONSOLE_INNER_WIDTH;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.formatCurrency;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleBottom;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleBoxLine;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleMiddle;
import static com.cosmetics.warehouse.controller.command.CommandResponseFormatter.singleTop;

/**
 * Command calculating and displaying warehouse inventory statistics.
 */
public final class StatsCommand implements Command {

    @Override
    public String execute(String request) {
        CosmeticService service = ServiceFactory.getInstance().getCosmeticService();
        try {
            var products = service.findAll();
            int distinctProducts = products.size();
            long totalUnits = products.stream().mapToLong(CosmeticProduct::getQuantity).sum();
            double totalValue = products.stream().mapToDouble(CosmeticProduct::getTotalCost).sum();

            String productsLine = "Distinct Products: " + distinctProducts;
            String unitsLine = "Total Units in Stock: " + totalUnits;
            String valueLine = "Total Inventory Value: " + formatCurrency(totalValue);

            int maxLen = Math.max(productsLine.length(), Math.max(unitsLine.length(), valueLine.length()));
            int w = CONSOLE_INNER_WIDTH;
            String indent = " ".repeat(Math.max(0, (w - maxLen) / 2));

            return String.join("\n",
                    singleTop(w),
                    singleBoxLine("Warehouse Statistics:", w, true),
                    singleMiddle(w),
                    singleBoxLine(indent + productsLine, w, false),
                    singleBoxLine(indent + unitsLine, w, false),
                    singleBoxLine(indent + valueLine, w, false),
                    singleBottom(w)
            );
        } catch (ServiceException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }
    }
}
