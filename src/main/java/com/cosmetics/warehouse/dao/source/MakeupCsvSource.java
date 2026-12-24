package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.model.ApplicationArea;
import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.MakeupProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.StockInfo;

import java.nio.file.Path;

/**
 * CSV source and line parser for {@link MakeupProduct} entities.
 * Expected columns: {@code [MAKEUP,] ID, Name, Brand, Country, Price, Quantity, ApplicationArea, Shade, Waterproof}.
 */
public final class MakeupCsvSource extends AbstractCsvSource<MakeupProduct> {
    private static final int EXPECTED_COLUMNS = 9;

    public MakeupCsvSource(String csvName) {
        super(csvName);
    }

    public MakeupCsvSource(Path filePath) {
        super(filePath);
    }

    @Override
    public MakeupProduct parse(String line) {
        return parseTokens(splitTokens(line));
    }

    MakeupProduct parseTokens(String[] rawTokens) {
        String[] tokens = normalizeCategoryTokens(rawTokens, ProductCategory.MAKEUP, EXPECTED_COLUMNS);
        String id = tokens[0];
        String name = tokens[1];
        Brand brand = parseBrand(tokens[2], tokens[3]);
        StockInfo stockInfo = parseStockInfo(tokens[4], tokens[5]);
        ApplicationArea area = ApplicationArea.valueOf(tokens[6].toUpperCase());
        String shade = tokens[7];
        boolean waterproof = parseBooleanStrict(tokens[8]);
        return new MakeupProduct(id, name, brand, stockInfo, area, shade, waterproof);
    }
}

