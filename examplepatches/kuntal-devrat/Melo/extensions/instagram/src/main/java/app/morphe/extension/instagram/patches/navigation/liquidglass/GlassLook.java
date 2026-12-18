/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.content.SharedPreferences;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;

/**
 * Look parameters for Liquid Glass effects beyond the tab bar (header, Reels, share menu,
 * comments), wired to Melo's settings.
 */
public final class GlassLook {
    private GlassLook() {
    }

    public static final int HEADER = 0, REELS = 1, SHARE = 2, COMMENTS = 3, SHEET = 4;

    public static final int FROST_DEFAULT = 4, MILK_DEFAULT = 5, RIM_DEFAULT = 6;

    private static int version;
    private static boolean listening;
    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (prefs, key) -> version++;

    public static int version() {
        if (!listening) listening = SharedPref.registerOnSharedPreferenceChangeListener(LISTENER);
        return version;
    }

    public static void changed() {
        version++;
    }

    public static float frost(int part) {
        return frostScale(FROST_DEFAULT);
    }

    public static float frostScale(int step) {
        if (step <= FROST_DEFAULT) return 0.25f + 0.75f * step / FROST_DEFAULT;
        return 1f + 0.5f * (step - FROST_DEFAULT) / (10f - FROST_DEFAULT);
    }

    public static float milk(int part) {
        return 1f;
    }

    public static float rim(int part) {
        return 1f;
    }

    public static float headerReach() {
        return 1f;
    }

    public static float reelsStrip() {
        return 1f;
    }

    public static float shareCornerDp() {
        return 30f;
    }

    public static float commentsCornerDp() {
        return 30f;
    }

    public static boolean shareButtons() {
        return SharedPref.getBooleanPref(Settings.GLASS_SHARE_BUTTONS);
    }

    public static boolean commentsField() {
        return SharedPref.getBooleanPref(Settings.GLASS_COMMENTS_FIELD);
    }

    /** Clamps a scaled alpha to 0..255. */
    public static int alpha(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }
}
