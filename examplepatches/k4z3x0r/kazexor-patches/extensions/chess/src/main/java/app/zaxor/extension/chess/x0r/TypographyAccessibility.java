package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

import app.zaxor.extension.chess.Features;

/**
 * Independent UI font scale (85%–135%) across Compose (via attachBaseContext) & XML views,
 * plus high-contrast all-square coordinate styling.
 */
public final class TypographyAccessibility {
    public static final String PREF_FONT_SCALE_PCT = "x0r_font_scale_pct";
    public static final String PREF_HIGH_CONTRAST_COORDS = "x0r_high_contrast_coords";

    private TypographyAccessibility() {}

    public static boolean enabled() {
        return Features.typographyPatched() && Features.isEnabled(Features.TYPOGRAPHY);
    }

    public static int clampPercent(int pct) {
        return clamp(pct, 85, 135);
    }

    public static float scaleFactorForPercent(int pct) {
        return clampPercent(pct) / 100f;
    }

    public static int fontScalePercent() {
        SharedPreferences p = Features.preferences();
        return clampPercent(p == null ? 100 : p.getInt(PREF_FONT_SCALE_PCT, 100));
    }

    public static void setFontScalePercent(int pct) {
        int clamped = clampPercent(pct);
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_FONT_SCALE_PCT, clamped).apply();
        if (clamped != 100) Features.setEnabled(Features.TYPOGRAPHY, true);
    }

    public static boolean rawHighContrastCoordinates() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(PREF_HIGH_CONTRAST_COORDS, true);
    }

    public static boolean highContrastCoordinates() {
        return enabled() && rawHighContrastCoordinates();
    }

    public static void setHighContrastCoordinates(boolean on) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_HIGH_CONTRAST_COORDS, on).apply();
        if (on) Features.setEnabled(Features.TYPOGRAPHY, true);
        app.zaxor.extension.chess.arrows.Arrows.invalidateAll();
    }

    /**
     * Hooked into AppCompatActivity.attachBaseContext(Context) so Jetpack Compose LocalDensity
     * and inflated XML views receive the scaled Configuration before super.onCreate().
     */
    public static Context wrapBaseContext(Context base) {
        if (base == null || !enabled()) return base;
        int pct = fontScalePercent();
        if (pct == 100) return base;
        try {
            // Delta-only Configuration so orientation, screenWidthDp/HeightDp, and uiMode stay dynamic.
            Configuration current = base.getResources().getConfiguration();
            Configuration cfg = new Configuration();
            cfg.setLocales(current.getLocales());
            cfg.fontScale = scaleFactorForPercent(pct);
            return base.createConfigurationContext(cfg);
        } catch (Throwable ignored) {
            return base;
        }
    }

    @SuppressWarnings("deprecation")
    public static void applyOnCreate(Activity activity) {
        if (activity == null || !enabled()) return;
        int pct = fontScalePercent();
        if (pct == 100) return;
        try {
            float target = scaleFactorForPercent(pct);
            Resources res = activity.getResources();
            Configuration cfg = new Configuration(res.getConfiguration());
            if (Math.abs(cfg.fontScale - target) > 0.005f) {
                DisplayMetrics dm = res.getDisplayMetrics();
                cfg.fontScale = target;
                dm.scaledDensity = dm.density * target;
                res.updateConfiguration(cfg, dm);
            }
        } catch (Throwable ignored) {}
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
