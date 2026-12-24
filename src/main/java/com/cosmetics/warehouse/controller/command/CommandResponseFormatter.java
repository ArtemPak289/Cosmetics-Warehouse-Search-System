package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.HaircareProduct;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.SkincareProduct;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Utility class for formatting command responses into clean, aligned console output.
 */
public final class CommandResponseFormatter {
    public static final String NO_PRODUCTS_FOUND = "No matching products found.";
    public static final int CONSOLE_INNER_WIDTH = 96; // 100 columns total with "| " and " |"

    private CommandResponseFormatter() {
    }

    public static String formatProducts(List<? extends CosmeticProduct> products) {
        if (products == null || products.isEmpty()) {
            return NO_PRODUCTS_FOUND;
        }

        List<String> prices = new ArrayList<>(products.size());
        List<String> quantities = new ArrayList<>(products.size());
        List<String> totals = new ArrayList<>(products.size());
        List<String> details = new ArrayList<>(products.size());

        int idxWidth = Math.max(2, String.valueOf(products.size()).length());
        int catWidth = "Category".length();
        int idWidth = "ID".length();
        int nameWidth = "Product".length();
        int priceWidth = "Price".length();
        int qtyWidth = "Qty".length();
        int totalWidth = "Total".length();
        int maxDetailWidth = 0;

        for (CosmeticProduct p : products) {
            String price = formatCurrency(p.getPrice());
            String qty = String.valueOf(p.getQuantity());
            String total = formatCurrency(p.getTotalCost());
            String detail = "└─ " + formatProductDetails(p);

            prices.add(price);
            quantities.add(qty);
            totals.add(total);
            details.add(detail);

            catWidth = Math.max(catWidth, p.getCategory().getDisplayName().length());
            idWidth = Math.max(idWidth, p.getId().length());
            nameWidth = Math.max(nameWidth, p.getName().length());
            priceWidth = Math.max(priceWidth, price.length());
            qtyWidth = Math.max(qtyWidth, qty.length());
            totalWidth = Math.max(totalWidth, total.length());
            maxDetailWidth = Math.max(maxDetailWidth, detail.length());
        }

        // Ensure the merged detail row (spanning columns 4..7) always fits every product detail line
        int minRightSpanForDetails = maxDetailWidth;
        int currentRightSpan = nameWidth + priceWidth + qtyWidth + totalWidth + 9;
        if (currentRightSpan < minRightSpanForDetails) {
            nameWidth += (minRightSpanForDetails - currentRightSpan);
        }

        // Pad the Product column so the table matches the 100-column console layout whenever possible
        int totalWidthWithBorders = idxWidth + catWidth + idWidth + nameWidth + priceWidth + qtyWidth + totalWidth + 22;
        int targetTotalWidth = CONSOLE_INNER_WIDTH + 4;
        if (totalWidthWithBorders < targetTotalWidth) {
            nameWidth += (targetTotalWidth - totalWidthWithBorders);
        }
        int rightSpanWidth = nameWidth + priceWidth + qtyWidth + totalWidth + 9;

        String topBorder = buildRowBorder('┌', '┬', '┐',
                idxWidth, catWidth, idWidth, nameWidth, priceWidth, qtyWidth, totalWidth);
        String headerSeparator = buildRowBorder('├', '┼', '┤',
                idxWidth, catWidth, idWidth, nameWidth, priceWidth, qtyWidth, totalWidth);
        String itemSeparator = buildItemSeparator(
                idxWidth, catWidth, idWidth, nameWidth, priceWidth, qtyWidth, totalWidth);
        String bottomBorder = "└" + "─".repeat(idxWidth + 2)
                + "┴" + "─".repeat(catWidth + 2)
                + "┴" + "─".repeat(idWidth + 2)
                + "┴" + "─".repeat(rightSpanWidth + 2) + "┘";

        StringBuilder sb = new StringBuilder();
        sb.append("Found ").append(products.size()).append(" product(s):\n");
        sb.append(topBorder).append('\n');
        sb.append("│ ").append(padLeft("#", idxWidth))
                .append(" │ ").append(padRight("Category", catWidth))
                .append(" │ ").append(padRight("ID", idWidth))
                .append(" │ ").append(padRight("Product", nameWidth))
                .append(" │ ").append(padLeft("Price", priceWidth))
                .append(" │ ").append(padLeft("Qty", qtyWidth))
                .append(" │ ").append(padLeft("Total", totalWidth))
                .append(" │\n");
        sb.append(headerSeparator).append('\n');

        for (int i = 0; i < products.size(); i++) {
            CosmeticProduct p = products.get(i);
            sb.append("│ ").append(padLeft(String.valueOf(i + 1), idxWidth))
                    .append(" │ ").append(padRight(p.getCategory().getDisplayName(), catWidth))
                    .append(" │ ").append(padRight(p.getId(), idWidth))
                    .append(" │ ").append(padRight(p.getName(), nameWidth))
                    .append(" │ ").append(padLeft(prices.get(i), priceWidth))
                    .append(" │ ").append(padLeft(quantities.get(i), qtyWidth))
                    .append(" │ ").append(padLeft(totals.get(i), totalWidth))
                    .append(" │\n");
            sb.append("│ ").append(" ".repeat(idxWidth))
                    .append(" │ ").append(" ".repeat(catWidth))
                    .append(" │ ").append(" ".repeat(idWidth))
                    .append(" │ ").append(padRight(details.get(i), rightSpanWidth))
                    .append(" │\n");
            if (i < products.size() - 1) {
                sb.append(itemSeparator).append('\n');
            }
        }
        sb.append(bottomBorder);
        return sb.toString();
    }

    public static String formatSingleProduct(Optional<? extends CosmeticProduct> productOpt) {
        if (productOpt == null || productOpt.isEmpty()) {
            return NO_PRODUCTS_FOUND;
        }
        return formatProducts(List.of(productOpt.get()));
    }

    public static String formatError(String message) {
        return "ERROR: " + message;
    }

    public static String formatCurrency(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    public static int indexOfWhitespace(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isWhitespace(text.charAt(i))) {
                return i;
            }
        }
        return -1;
    }

    public static String extractArguments(String request) {
        if (request == null) {
            return "";
        }
        String trimmed = request.trim();
        int spaceIndex = indexOfWhitespace(trimmed);
        if (spaceIndex < 0) {
            return "";
        }
        return trimmed.substring(spaceIndex + 1).trim();
    }

    static String doubleTop(int innerWidth) {
        return "╔" + "═".repeat(innerWidth + 2) + "╗";
    }

    static String doubleBottom(int innerWidth) {
        return "╚" + "═".repeat(innerWidth + 2) + "╝";
    }

    static String doubleBoxLine(String text, int innerWidth, boolean centered) {
        return "║ " + (centered ? center(text, innerWidth) : padRight(text, innerWidth)) + " ║";
    }

    static String singleTop(int innerWidth) {
        return "┌" + "─".repeat(innerWidth + 2) + "┐";
    }

    static String singleMiddle(int innerWidth) {
        return "├" + "─".repeat(innerWidth + 2) + "┤";
    }

    static String singleBottom(int innerWidth) {
        return "└" + "─".repeat(innerWidth + 2) + "┘";
    }

    static String singleBoxLine(String text, int innerWidth, boolean centered) {
        return "│ " + (centered ? center(text, innerWidth) : padRight(text, innerWidth)) + " │";
    }

    static String center(String text, int width) {
        String safe = (text == null) ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        int totalPadding = width - safe.length();
        int leftPadding = totalPadding / 2;
        int rightPadding = totalPadding - leftPadding;
        return " ".repeat(leftPadding) + safe + " ".repeat(rightPadding);
    }

    static String padRight(String text, int width) {
        String safe = (text == null) ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        return safe + " ".repeat(width - safe.length());
    }

    static String padLeft(String text, int width) {
        String safe = (text == null) ? "" : text;
        if (safe.length() >= width) {
            return safe;
        }
        return " ".repeat(width - safe.length()) + safe;
    }

    private static String formatProductDetails(CosmeticProduct product) {
        String brandText = product.getBrand().toString();
        if (product instanceof SkincareProduct s) {
            return String.format(Locale.US, "%s · Skin: %s · %d ml · SPF: %d",
                    brandText, s.getSkinType(), s.getVolumeMl(), s.getSpf());
        }
        if (product instanceof MakeupProduct m) {
            return String.format(Locale.US, "%s · Area: %s · Shade: %s · Waterproof: %s",
                    brandText, m.getApplicationArea(), m.getShade(), m.isWaterproof() ? "Yes" : "No");
        }
        if (product instanceof FragranceProduct f) {
            return String.format(Locale.US, "%s · Type: %s · %s · %d ml",
                    brandText, f.getFragranceType(), f.getScentFamily(), f.getVolumeMl());
        }
        if (product instanceof HaircareProduct h) {
            return String.format(Locale.US, "%s · Hair: %s · %d ml · Sulfate-Free: %s",
                    brandText, h.getHairType(), h.getVolumeMl(), h.isSulfateFree() ? "Yes" : "No");
        }
        return brandText;
    }

    private static String buildRowBorder(char left, char mid, char right, int... widths) {
        StringBuilder sb = new StringBuilder();
        sb.append(left);
        for (int i = 0; i < widths.length; i++) {
            sb.append("─".repeat(widths[i] + 2));
            sb.append(i < widths.length - 1 ? mid : right);
        }
        return sb.toString();
    }

    private static String buildItemSeparator(int idxW, int catW, int idW, int nameW, int priceW, int qtyW, int totalW) {
        return "├" + "─".repeat(idxW + 2)
                + "┼" + "─".repeat(catW + 2)
                + "┼" + "─".repeat(idW + 2)
                + "┼" + "─".repeat(nameW + 2)
                + "┬" + "─".repeat(priceW + 2)
                + "┬" + "─".repeat(qtyW + 2)
                + "┬" + "─".repeat(totalW + 2)
                + "┤";
    }
}
