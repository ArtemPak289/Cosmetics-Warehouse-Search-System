package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.FragranceProduct;
import com.cosmetics.warehouse.model.FragranceType;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.StockInfo;

import java.nio.file.Path;

/**
 * CSV source and line parser for {@link FragranceProduct} entities.
 * Expected columns: {@code [FRAGRANCE,] ID, Name, Brand, Country, Price, Quantity, FragranceType, ScentFamily, VolumeMl}.
 */
public final class FragranceCsvSource extends AbstractCsvSource<FragranceProduct> {
    private static final int EXPECTED_COLUMNS = 9;

    public FragranceCsvSource(String csvName) {
        super(csvName);
    }

    public FragranceCsvSource(Path filePath) {
        super(filePath);
    }

    @Override
    public FragranceProduct parse(String line) {
        return parseTokens(splitTokens(line));
    }

    FragranceProduct parseTokens(String[] rawTokens) {
        String[] tokens = normalizeCategoryTokens(rawTokens, ProductCategory.FRAGRANCE, EXPECTED_COLUMNS);
        String id = tokens[0];
        String name = tokens[1];
        Brand brand = parseBrand(tokens[2], tokens[3]);
        StockInfo stockInfo = parseStockInfo(tokens[4], tokens[5]);
        FragranceType fragranceType = FragranceType.valueOf(tokens[6].toUpperCase());
        String scentFamily = tokens[7];
        int volumeMl = Integer.parseInt(tokens[8]);
        return new FragranceProduct(id, name, brand, stockInfo, fragranceType, scentFamily, volumeMl);
    }
}

