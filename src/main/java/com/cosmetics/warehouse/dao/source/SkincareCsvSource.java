package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.SkinType;
import com.cosmetics.warehouse.model.SkincareProduct;
import com.cosmetics.warehouse.model.StockInfo;

import java.nio.file.Path;

/**
 * CSV source and line parser for {@link SkincareProduct} entities.
 * Expected columns: {@code [SKINCARE,] ID, Name, Brand, Country, Price, Quantity, SkinType, VolumeMl, SPF}.
 */
public final class SkincareCsvSource extends AbstractCsvSource<SkincareProduct> {
    private static final int EXPECTED_COLUMNS = 9;

    public SkincareCsvSource(String csvName) {
        super(csvName);
    }

    public SkincareCsvSource(Path filePath) {
        super(filePath);
    }

    @Override
    public SkincareProduct parse(String line) {
        return parseTokens(splitTokens(line));
    }

    SkincareProduct parseTokens(String[] rawTokens) {
        String[] tokens = normalizeCategoryTokens(rawTokens, ProductCategory.SKINCARE, EXPECTED_COLUMNS);
        String id = tokens[0];
        String name = tokens[1];
        Brand brand = parseBrand(tokens[2], tokens[3]);
        StockInfo stockInfo = parseStockInfo(tokens[4], tokens[5]);
        SkinType skinType = SkinType.valueOf(tokens[6].toUpperCase());
        int volumeMl = Integer.parseInt(tokens[7]);
        int spf = Integer.parseInt(tokens[8]);
        return new SkincareProduct(id, name, brand, stockInfo, skinType, volumeMl, spf);
    }
}

