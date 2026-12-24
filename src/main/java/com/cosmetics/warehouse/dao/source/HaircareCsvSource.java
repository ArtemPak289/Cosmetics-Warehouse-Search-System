package com.cosmetics.warehouse.dao.source;

import com.cosmetics.warehouse.model.Brand;
import com.cosmetics.warehouse.model.HairType;
import com.cosmetics.warehouse.model.HaircareProduct;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.StockInfo;

import java.nio.file.Path;

/**
 * CSV source and line parser for {@link HaircareProduct} entities.
 * Expected columns: {@code [HAIRCARE,] ID, Name, Brand, Country, Price, Quantity, HairType, VolumeMl, SulfateFree}.
 */
public final class HaircareCsvSource extends AbstractCsvSource<HaircareProduct> {
    private static final int EXPECTED_COLUMNS = 9;

    public HaircareCsvSource(String csvName) {
        super(csvName);
    }

    public HaircareCsvSource(Path filePath) {
        super(filePath);
    }

    @Override
    public HaircareProduct parse(String line) {
        return parseTokens(splitTokens(line));
    }

    HaircareProduct parseTokens(String[] rawTokens) {
        String[] tokens = normalizeCategoryTokens(rawTokens, ProductCategory.HAIRCARE, EXPECTED_COLUMNS);
        String id = tokens[0];
        String name = tokens[1];
        Brand brand = parseBrand(tokens[2], tokens[3]);
        StockInfo stockInfo = parseStockInfo(tokens[4], tokens[5]);
        HairType hairType = HairType.valueOf(tokens[6].toUpperCase());
        int volumeMl = Integer.parseInt(tokens[7]);
        boolean sulfateFree = parseBooleanStrict(tokens[8]);
        return new HaircareProduct(id, name, brand, stockInfo, hairType, volumeMl, sulfateFree);
    }
}

