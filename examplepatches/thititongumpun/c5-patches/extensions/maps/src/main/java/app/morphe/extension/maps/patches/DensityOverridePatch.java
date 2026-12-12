package app.morphe.extension.maps.patches;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

/**
 * Forced density for the C5 head unit (160 dpi panel, Maps drawn at 240 like the car's JStore build).
 * Called from the Maps base Activity's attachBaseContext; only resources change.
 */
public final class DensityOverridePatch {
    private DensityOverridePatch() {
    }

    /** Body replaced by the patch with the chosen density. */
    private static int getDpi() {
        return 0;
    }

    public static Context wrap(Context base) {
        try {
            int dpi = getDpi();
            if (base == null || dpi <= 0) return base;
            Resources res = base.getResources();
            DisplayMetrics metrics = res.getDisplayMetrics();
            Configuration config = new Configuration(res.getConfiguration());
            config.densityDpi = dpi;
            // dp = px * 160 / dpi, at least 1 (as JStore)
            if (metrics.widthPixels > 0) config.screenWidthDp = Math.max(1, metrics.widthPixels * 160 / dpi);
            if (metrics.heightPixels > 0) config.screenHeightDp = Math.max(1, metrics.heightPixels * 160 / dpi);
            if (config.screenWidthDp > 0 && config.screenHeightDp > 0) {
                config.smallestScreenWidthDp = Math.min(config.screenWidthDp, config.screenHeightDp);
            }
            return base.createConfigurationContext(config);
        } catch (Throwable t) {
            return base; // never stop Maps from starting
        }
    }
}
