package com.cosmetics.warehouse.controller.command;

import com.cosmetics.warehouse.criteria.CosmeticProductCriteria;
import com.cosmetics.warehouse.criteria.Criteria;
import com.cosmetics.warehouse.criteria.FragranceCriteria;
import com.cosmetics.warehouse.criteria.HaircareCriteria;
import com.cosmetics.warehouse.criteria.MakeupCriteria;
import com.cosmetics.warehouse.criteria.SkincareCriteria;
import com.cosmetics.warehouse.criteria.VolumetricCriteria;
import com.cosmetics.warehouse.model.ApplicationArea;
import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.FragranceType;
import com.cosmetics.warehouse.model.HairType;
import com.cosmetics.warehouse.model.ProductCategory;
import com.cosmetics.warehouse.model.SkinType;
import com.cosmetics.warehouse.service.CosmeticService;
import com.cosmetics.warehouse.service.ServiceException;
import com.cosmetics.warehouse.service.ServiceFactory;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Command searching for products using key=value criteria parameters.
 * Supports both general product parameters and category-specific parameters.
 */
public final class SearchCommand implements Command {
    private static final Pattern KEY_VALUE_PATTERN =
            Pattern.compile("([A-Za-z_][A-Za-z0-9_]*)=(\"[^\"]*\"|\\S+)");

    @Override
    public String execute(String request) {
        String argsText = CommandResponseFormatter.extractArguments(request);
        if (argsText.isEmpty()) {
            return CommandResponseFormatter.formatError(
                    "Search parameters are required (e.g., SEARCH category=SKINCARE minPrice=10 maxPrice=30)"
            );
        }

        Criteria<CosmeticProduct> criteria;
        try {
            Map<String, String> params = parseKeyValueParameters(argsText);
            criteria = buildCriteria(params);
        } catch (IllegalArgumentException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }

        CosmeticService service = ServiceFactory.getInstance().getCosmeticService();
        try {
            List<CosmeticProduct> results = service.findByCriteria(criteria);
            return CommandResponseFormatter.formatProducts(results);
        } catch (ServiceException e) {
            return CommandResponseFormatter.formatError(e.getMessage());
        }
    }

    static Map<String, String> parseKeyValueParameters(String argsText) {
        Map<String, String> params = new LinkedHashMap<>();
        Matcher matcher = KEY_VALUE_PATTERN.matcher(argsText);
        int lastEnd = 0;
        while (matcher.find()) {
            String between = argsText.substring(lastEnd, matcher.start()).trim();
            if (!between.isEmpty()) {
                throw new IllegalArgumentException("Malformed search parameter near: " + between);
            }
            String key = matcher.group(1).trim().toLowerCase();
            String rawValue = matcher.group(2).trim();
            if (rawValue.length() >= 2 && rawValue.startsWith("\"") && rawValue.endsWith("\"")) {
                rawValue = rawValue.substring(1, rawValue.length() - 1).trim();
            }
            if (rawValue.isEmpty()) {
                throw new IllegalArgumentException("Empty value for search parameter: " + key);
            }
            params.put(key, rawValue);
            lastEnd = matcher.end();
        }
        String trailing = argsText.substring(lastEnd).trim();
        if (params.isEmpty() || !trailing.isEmpty()) {
            throw new IllegalArgumentException("Invalid search syntax. Use key=value pairs: " + argsText);
        }
        return params;
    }

    static Criteria<CosmeticProduct> buildCriteria(Map<String, String> params) {
        String id = null;
        String nameQuery = null;
        String brandName = null;
        String brandCountry = null;
        Double minPrice = null;
        Double maxPrice = null;
        Integer minQuantity = null;
        Integer maxQuantity = null;
        ProductCategory category = null;

        SkinType skinType = null;
        Integer minSpf = null;
        Integer maxSpf = null;

        ApplicationArea applicationArea = null;
        String shade = null;
        Boolean waterproof = null;

        FragranceType fragranceType = null;
        String scentFamily = null;

        HairType hairType = null;
        Boolean sulfateFree = null;

        Integer minVolumeMl = null;
        Integer maxVolumeMl = null;

        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            String val = entry.getValue();
            switch (key) {
                case "id" -> id = val;
                case "name", "namequery" -> nameQuery = val;
                case "brand", "brandname" -> brandName = val;
                case "country", "brandcountry" -> brandCountry = val;
                case "category" -> category = parseEnum(ProductCategory.class, key, val);
                case "minprice" -> minPrice = parseDouble(key, val);
                case "maxprice" -> maxPrice = parseDouble(key, val);
                case "minquantity", "minqty" -> minQuantity = parseInt(key, val);
                case "maxquantity", "maxqty" -> maxQuantity = parseInt(key, val);
                case "minvolume", "minvolumeml" -> minVolumeMl = parseInt(key, val);
                case "maxvolume", "maxvolumeml" -> maxVolumeMl = parseInt(key, val);
                case "skintype" -> skinType = parseEnum(SkinType.class, key, val);
                case "minspf" -> minSpf = parseInt(key, val);
                case "maxspf" -> maxSpf = parseInt(key, val);
                case "area", "applicationarea" -> applicationArea = parseEnum(ApplicationArea.class, key, val);
                case "shade" -> shade = val;
                case "waterproof" -> waterproof = parseBoolean(key, val);
                case "fragrancetype" -> fragranceType = parseEnum(FragranceType.class, key, val);
                case "scent", "scentfamily" -> scentFamily = val;
                case "hairtype" -> hairType = parseEnum(HairType.class, key, val);
                case "sulfatefree" -> sulfateFree = parseBoolean(key, val);
                default -> throw new IllegalArgumentException("Unknown search parameter: " + key);
            }
        }

        boolean hasSkincareSpecific = (skinType != null || minSpf != null || maxSpf != null);
        boolean hasMakeupSpecific = (applicationArea != null || shade != null || waterproof != null);
        boolean hasFragranceSpecific = (fragranceType != null || scentFamily != null);
        boolean hasHaircareSpecific = (hairType != null || sulfateFree != null);

        validateCategorySpecificCompatibility(
                category, hasSkincareSpecific, hasMakeupSpecific, hasFragranceSpecific, hasHaircareSpecific
        );

        if (category == ProductCategory.SKINCARE || (category == null && hasSkincareSpecific)) {
            return new SkincareCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    skinType, minVolumeMl, maxVolumeMl, minSpf, maxSpf
            );
        }
        if (category == ProductCategory.MAKEUP || (category == null && hasMakeupSpecific)) {
            Criteria<CosmeticProduct> makeupCriteria = new MakeupCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    applicationArea, shade, waterproof
            );
            if (minVolumeMl != null || maxVolumeMl != null) {
                return makeupCriteria.and(new VolumetricCriteria(minVolumeMl, maxVolumeMl));
            }
            return makeupCriteria;
        }
        if (category == ProductCategory.FRAGRANCE || (category == null && hasFragranceSpecific)) {
            return new FragranceCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    fragranceType, scentFamily, minVolumeMl, maxVolumeMl
            );
        }
        if (category == ProductCategory.HAIRCARE || (category == null && hasHaircareSpecific)) {
            return new HaircareCriteria(
                    id, nameQuery, brandName, brandCountry,
                    minPrice, maxPrice, minQuantity, maxQuantity,
                    hairType, minVolumeMl, maxVolumeMl, sulfateFree
            );
        }

        Criteria<CosmeticProduct> base = new CosmeticProductCriteria(
                id, nameQuery, brandName, brandCountry,
                minPrice, maxPrice, minQuantity, maxQuantity, category
        );
        if (minVolumeMl != null || maxVolumeMl != null) {
            return base.and(new VolumetricCriteria(minVolumeMl, maxVolumeMl));
        }
        return base;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> enumType, String key, String value) {
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            String allowed = Arrays.stream(enumType.getEnumConstants())
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException(
                    "Invalid value for " + key + ": " + value + " (allowed: " + allowed + ")", e
            );
        }
    }

    private static void validateCategorySpecificCompatibility(
            ProductCategory category,
            boolean hasSkincare,
            boolean hasMakeup,
            boolean hasFragrance,
            boolean hasHaircare
    ) {
        int specificGroups = (hasSkincare ? 1 : 0)
                + (hasMakeup ? 1 : 0)
                + (hasFragrance ? 1 : 0)
                + (hasHaircare ? 1 : 0);
        if (specificGroups > 1) {
            throw new IllegalArgumentException(
                    "Cannot combine search parameters from multiple product categories in one query."
            );
        }
        if (category != null) {
            boolean mismatch = (category != ProductCategory.SKINCARE && hasSkincare)
                    || (category != ProductCategory.MAKEUP && hasMakeup)
                    || (category != ProductCategory.FRAGRANCE && hasFragrance)
                    || (category != ProductCategory.HAIRCARE && hasHaircare);
            if (mismatch) {
                throw new IllegalArgumentException(
                        "Search parameters do not match category " + category.name() + "."
                );
            }
        }
    }

    private static double parseDouble(String key, String value) {
        try {
            double parsed = Double.parseDouble(value);
            if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                throw new IllegalArgumentException("Invalid numeric value for " + key + ": " + value);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid numeric value for " + key + ": " + value, e);
        }
    }

    private static int parseInt(String key, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer value for " + key + ": " + value, e);
        }
    }

    private static boolean parseBoolean(String key, String value) {
        String lower = value.trim().toLowerCase();
        return switch (lower) {
            case "true", "yes", "1" -> true;
            case "false", "no", "0" -> false;
            default -> throw new IllegalArgumentException("Invalid boolean value for " + key + ": " + value);
        };
    }
}
