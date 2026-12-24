package com.cosmetics.warehouse.model;

/**
 * Behavior generalization interface for cosmetic products measured by liquid volume in milliliters.
 */
public interface Volumetric {

    /**
     * Returns the product volume in milliliters.
     *
     * @return volume in ml
     */
    int getVolumeMl();
}

