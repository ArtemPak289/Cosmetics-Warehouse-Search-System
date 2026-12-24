package com.cosmetics.warehouse.criteria;

import com.cosmetics.warehouse.model.CosmeticProduct;
import com.cosmetics.warehouse.model.Volumetric;

/**
 * Cross-category search criterion matching heterogeneous entities implementing {@link Volumetric}.
 */
public final class VolumetricCriteria implements Criteria<CosmeticProduct> {
    private final Integer minVolumeMl;
    private final Integer maxVolumeMl;

    public VolumetricCriteria(Integer minVolumeMl, Integer maxVolumeMl) {
        validatePositiveRange(minVolumeMl, maxVolumeMl, "Volume");
        this.minVolumeMl = minVolumeMl;
        this.maxVolumeMl = maxVolumeMl;
    }

    public VolumetricCriteria(Range<Integer> volumeRange) {
        this(
                volumeRange == null ? null : volumeRange.from(),
                volumeRange == null ? null : volumeRange.to()
        );
    }

    static void validatePositiveRange(Integer min, Integer max, String fieldName) {
        if (min != null && min <= 0) {
            throw new IllegalArgumentException(fieldName + " minimum must be greater than 0, got: " + min);
        }
        if (max != null && max <= 0) {
            throw new IllegalArgumentException(fieldName + " maximum must be greater than 0, got: " + max);
        }
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(fieldName + " min (" + min + ") must not exceed max (" + max + ")");
        }
    }

    public Integer getMinVolumeMl() {
        return minVolumeMl;
    }

    public Integer getMaxVolumeMl() {
        return maxVolumeMl;
    }

    @Override
    public boolean matches(CosmeticProduct product) {
        if (!(product instanceof Volumetric volumetric)) {
            return false;
        }
        int volume = volumetric.getVolumeMl();
        if (minVolumeMl != null && volume < minVolumeMl) {
            return false;
        }
        if (maxVolumeMl != null && volume > maxVolumeMl) {
            return false;
        }
        return true;
    }
}

