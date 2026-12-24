package com.cosmetics.warehouse.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable entity representing a cosmetic brand / manufacturer.
 * Used to demonstrate composition relationship with {@link CosmeticProduct}.
 */
public final class Brand implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String country;

    public Brand(String name, String country) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Brand name must not be null or blank");
        }
        if (country == null || country.isBlank()) {
            throw new IllegalArgumentException("Country must not be null or blank");
        }
        this.name = name.trim();
        this.country = country.trim();
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Brand brand = (Brand) o;
        return Objects.equals(name, brand.name) && Objects.equals(country, brand.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, country);
    }

    @Override
    public String toString() {
        return name + " (" + country + ")";
    }
}
