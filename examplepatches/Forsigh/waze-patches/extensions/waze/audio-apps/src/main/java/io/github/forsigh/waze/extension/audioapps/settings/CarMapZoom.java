package io.github.forsigh.waze.extension.audioapps.settings;

/**
 * Car map zoom on Android Auto.
 *
 * <p>Waze's own scale setting ({@code AAOS_MAP_SCALE_FACTOR_TIMES_TEN}) belongs to Android Automotive.
 * On Android Auto the map engine sizes the car map from the density the car reports for its surface,
 * so scaling that density zooms the whole car map: roads, labels and icons together.
 *
 * <p>The factor is the one the row forces (or the panel's pick), read through {@link ConfigGate}, so
 * the row's switch turns this off along with the native write.
 */
public final class CarMapZoom {

    static final String KEY = "CONFIG_VALUE_AAOS_MAP_SCALE_FACTOR_TIMES_TEN";

    private CarMapZoom() {
    }

    /** Called from injected smali with the car surface's density; must never throw. */
    public static int dpi(int dpi) {
        try {
            return scaled(dpi, ConfigGate.longOrNull(KEY));
        } catch (Throwable ignored) {
            return dpi;
        }
    }

    /** dpi times tenths/10; anything missing or outside 1.0x-3.0x keeps the car's own density. */
    static int scaled(int dpi, Long tenths) {
        if (dpi <= 0 || tenths == null || tenths <= 10 || tenths > 30) {
            return dpi;
        }
        return Math.round(dpi * tenths / 10f);
    }
}
