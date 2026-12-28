// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.UiScale.java
package app.morphe.extension.pixelcamera;

import android.app.Activity;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

/**
 * Rimpicciolisce l'interfaccia della fotocamera cambiando la densità delle risorse dell'activity
 * prima che il layout venga creato. Non tocca le altre app né le impostazioni di sistema.
 */
@SuppressWarnings("unused")
public final class UiScale {
    private UiScale() {}

    @SuppressWarnings("deprecation")
    public static void apply(Activity activity, int percent) {
        if (percent <= 0 || percent >= 100) return;
        try {
            Resources res = activity.getResources();
            DisplayMetrics dm = res.getDisplayMetrics();
            Configuration config = new Configuration(res.getConfiguration());
            int systemDpi = DisplayMetrics.DENSITY_DEVICE_STABLE;
            int dpi = Math.max(120, systemDpi * percent / 100);
            if (config.densityDpi == dpi) return;

            float scale = dpi / (float) config.densityDpi;
            config.densityDpi = dpi;
            config.screenWidthDp = Math.round(config.screenWidthDp / scale);
            config.screenHeightDp = Math.round(config.screenHeightDp / scale);
            config.smallestScreenWidthDp = Math.round(config.smallestScreenWidthDp / scale);

            dm.densityDpi = dpi;
            dm.density = dpi / (float) DisplayMetrics.DENSITY_DEFAULT;
            dm.scaledDensity = dm.density * config.fontScale;
            res.updateConfiguration(config, dm);
        } catch (Throwable ignored) {
            // In caso di problemi l'interfaccia resta com'è.
        }
    }
}
