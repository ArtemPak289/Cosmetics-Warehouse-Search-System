package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.dao.DaoException;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.StockInfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Abstract base class for CSV / delimited text data sources.
 * Supports reading from either classpath resources or filesystem {@link Path}s,
 * and provides shared parsing utilities for concrete product sources.
 *
 * @param <P> the concrete or base {@link CosmeticProduct} type
 */
public abstract class AbstractCsvSource<P extends CosmeticProduct> implements Source<P> {
    private final String csvName;
    private final Path filePath;

    protected AbstractCsvSource(String csvName) {
        if (csvName == null || csvName.isBlank()) {
            throw new IllegalArgumentException("CSV resource name must not be null or blank");
        }
        this.csvName = csvName.trim();
        this.filePath = null;
    }

    protected AbstractCsvSource(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("File path must not be null");
        }
        this.filePath = filePath;
        this.csvName = filePath.toString();
    }

    @Override
    public final String csvName() {
        return csvName;
    }

    @Override
    public BufferedReader openReader() throws DaoException {
        if (filePath != null) {
            if (!Files.exists(filePath)) {
                throw new DaoException("Inventory file does not exist: " + filePath);
            }
            try {
                return Files.newBufferedReader(filePath, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new DaoException("Failed to open inventory file: " + filePath, e);
            }
        }

        String cleanResource = csvName.startsWith("/") ? csvName.substring(1) : csvName;
        InputStream in = getClass().getClassLoader().getResourceAsStream(cleanResource);
        if (in == null) {
            throw new DaoException("Resource not found in classpath: " + csvName);
        }
        return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    public static boolean isIgnorableLine(String line) {
        if (line == null) {
            return true;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
            return true;
        }
        int delimIdx = findFirstDelimiter(trimmed);
        String firstToken = (delimIdx >= 0 ? trimmed.substring(0, delimIdx) : trimmed).trim();
        return firstToken.equalsIgnoreCase("id")
                || firstToken.equalsIgnoreCase("category")
                || firstToken.equalsIgnoreCase("product_category")
                || firstToken.equalsIgnoreCase("productcategory");
    }

    private static int findFirstDelimiter(String line) {
        int comma = line.indexOf(',');
        int semi = line.indexOf(';');
        if (comma < 0) return semi;
        if (semi < 0) return comma;
        return Math.min(comma, semi);
    }

    protected static String[] splitTokens(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Product line must not be null or blank");
        }
        String[] tokens = line.split("[,;]", -1);
        for (int i = 0; i < tokens.length; i++) {
            tokens[i] = tokens[i].trim();
        }
        return tokens;
    }

    /**
     * Normalizes tokens for category-specific parsers: accepts either 9 category-specific tokens
     * ({@code ID, Name, Brand, Country, Price, Quantity, ...}) or 10 unified tokens starting with
     * the matching {@link ProductCategory}.
     */
    protected static String[] normalizeCategoryTokens(String[] rawTokens, ProductCategory expectedCategory, int expectedCount) {
        if (rawTokens.length == expectedCount + 1) {
            ProductCategory parsedCategory = parseCategory(rawTokens[0]);
            if (parsedCategory != expectedCategory) {
                throw new IllegalArgumentException(
                        "Expected category " + expectedCategory.name() + " but found " + parsedCategory.name()
                );
            }
            return Arrays.copyOfRange(rawTokens, 1, rawTokens.length);
        }
        if (rawTokens.length != expectedCount) {
            throw new IllegalArgumentException(
                    expectedCategory.getDisplayName() + " line requires " + expectedCount
                            + " fields, found: " + rawTokens.length
            );
        }
        return rawTokens;
    }

    protected static ProductCategory parseCategory(String token) {
        try {
            return ProductCategory.valueOf(token.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown product category: " + token, e);
        }
    }

    protected static Brand parseBrand(String brandName, String brandCountry) {
        return new Brand(brandName, brandCountry);
    }

    protected static StockInfo parseStockInfo(String priceToken, String quantityToken) {
        double price = Double.parseDouble(priceToken);
        int quantity = Integer.parseInt(quantityToken);
        return new StockInfo(price, quantity);
    }

    protected static boolean parseBooleanStrict(String token) {
        String lower = token.trim().toLowerCase();
        return switch (lower) {
            case "true", "yes", "1" -> true;
            case "false", "no", "0" -> false;
            default -> throw new IllegalArgumentException("Invalid boolean value: " + token);
        };
    }
}

