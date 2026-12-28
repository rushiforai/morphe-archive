/*
 * Ported from southstar21-patches (https://github.com/southstar21dev/southstar21-patches)
 * for Melo. See the included NOTICE and LICENSES/AndroidLiquidGlass-Apache-2.0.txt files.
 */
package app.morphe.extension.instagram.patches.navigation.liquidglass;

import android.content.SharedPreferences;
import android.graphics.Color;

import app.morphe.extension.crimera.settings.StringSetting;
import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;

/**
 * Everything about the bar's look that can be customized, read every frame by the bar.
 * {@link #get()} returns a cached snapshot, rebuilt only when a stored setting changes,
 * so reading it per frame costs nothing. Defaults match iOS Instagram.
 */
public final class NavbarStyle {

    /** Where a bar gets its values. */
    interface Source {
        NavbarStyle get();
    }

    // Choice swatches stored by string index in Settings.GLASS_TINT.
    private static final int[] TINT_COLORS = {
            0, 0xFF0A84FF, 0xFFBF5AF2, 0xFFFF375F, 0xFFFF9F0A, 0xFF30D158, 0xFF40C8E0, 0xFFFFFFFF
    };

    final float blurDp;
    /** 0..1 */
    final float refraction;
    final float opacity;
    final float vibrancy;
    final float edgeClarity;
    final float rim;
    final float glare;
    final float shadow;
    /** The tint color, or 0 for none. */
    final int tint;
    final int heightDp;
    final int sideMarginDp;
    final int bottomGapDp;
    /** 0..1, 1 = a full pill. */
    final float roundness;
    final int tabInsetDp;
    final float selectionShade;
    final int selectionWidthDp;
    final int selectionInsetDp;
    final float dropScale;
    final float shrunkScale;
    final boolean southstar21;
    final boolean glassyPill;
    /** iOS style: the capsule turns into clear glass while pressed. */
    final boolean glassWhileDragging;
    /** 0..1, 0.5 by default. */
    final float edgeColors;
    final boolean haptics;
    /** A tap on another tab opens it once the selection has glided there. */
    final boolean switchAfterGlide;
    /** A plain opaque pill: nothing behind the bar is recorded, blurred or bent. */
    final boolean solid;
    /** Used only for previews in southstar21; always false in Melo runtime. */
    final boolean demoVideoHole = false;
    /** The glass highlight moves as the phone tilts. */
    final boolean tiltLight;
    final boolean shrinkOnScroll;
    /** Changes whenever any value does. */
    final int version;

    private static NavbarStyle current;
    private static int changes;
    private static boolean listening;
    private static final SharedPreferences.OnSharedPreferenceChangeListener LISTENER = (prefs, key) -> changes++;

    private NavbarStyle(int version) {
        this.version = version;
        blurDp = intPref(Settings.GLASS_BLUR_RADIUS, 0, 40, 2);
        refraction = intPref(Settings.GLASS_REFRACTION, 0, 100, 60) / 100f;
        opacity = intPref(Settings.GLASS_OPACITY, 0, 100, 55) / 100f;
        vibrancy = 1.25f;
        edgeClarity = 0.55f;
        rim = 1.0f;
        glare = 0.20f;
        shadow = 0.42f;
        int tintIndex = intPref(Settings.GLASS_TINT, 0, TINT_COLORS.length - 1, 0);
        tint = TINT_COLORS[tintIndex];
        heightDp = intPref(Settings.GLASS_PILL_HEIGHT, 48, 84, 54);
        sideMarginDp = intPref(Settings.GLASS_SIDE_MARGIN, 0, 60, 19);
        // Matches the 458 bar's position on 459, measured side by side on the device (459 gives the
        // bar a larger gesture-area clearance). That clearance is added on top of this gap.
        bottomGapDp = 9;
        roundness = intPref(Settings.GLASS_ROUNDNESS, 10, 100, 100) / 100f;
        tabInsetDp = 6;
        selectionShade = 1.0f;
        // Wide sleek iOS 26 active capsule hugging the pill with a 4dp inner margin.
        selectionWidthDp = 4;
        selectionInsetDp = 4;
        dropScale = 1.30f;
        shrunkScale = 0.83f;

        solid = SharedPref.getBooleanPref(Settings.GLASS_SOLID);
        southstar21 = !solid && SharedPref.getBooleanPref(Settings.GLASS_SOUTHSTAR21_STYLE);
        glassyPill = false;
        glassWhileDragging = !solid;
        edgeColors = 0.50f;
        haptics = SharedPref.getBooleanPref(Settings.GLASS_HAPTICS);
        switchAfterGlide = SharedPref.getBooleanPref(Settings.GLASS_SWITCH_AFTER_GLIDE);
        tiltLight = !solid && SharedPref.getBooleanPref(Settings.GLASS_TILT_LIGHT);
        shrinkOnScroll = SharedPref.getBooleanPref(Settings.GLASS_SHRINK_ON_SCROLL);
    }

    float tilt() {
        return TiltLight.angle();
    }

    /** The current values. Cheap: rebuilt only after a setting changed. */
    static NavbarStyle get() {
        if (!listening) listening = SharedPref.registerOnSharedPreferenceChangeListener(LISTENER);
        if (current == null || current.version != changes || !listening) {
            current = new NavbarStyle(changes);
        }
        return current;
    }

    /** Forces a rebuild, used by unit tests. */
    static void invalidateCache() {
        changes++;
        current = null;
    }

    /**
     * The glass material's color at {@code alpha}: luminous smoked charcoal glass in dark mode
     * (so the pill stays visibly glassy even over pitch-black Reels frames, matching iOS 26),
     * deep charcoal when solid, or crisp white in light mode, with the Tint setting mixed in.
     */
    int material(boolean dark, int alpha) {
        int r, g, b;
        if (dark) {
            // Deep rich iOS 26 dark smoked glass (#141619): visibly sleek charcoal over pitch-black
            // Reels while keeping bright feeds dark and legible without turning beige.
            r = solid ? 0x14 : 0x14;
            g = solid ? 0x16 : 0x16;
            b = solid ? 0x19 : 0x19;
        } else {
            // iOS light glass tint: pure white.
            r = 0xFF;
            g = 0xFF;
            b = 0xFF;
        }
        if (tint != 0) {
            float k = dark ? 0.32f : 0.16f;
            r = Math.round(r + (Color.red(tint) - r) * k);
            g = Math.round(g + (Color.green(tint) - g) * k);
            b = Math.round(b + (Color.blue(tint) - b) * k);
        }
        return Color.argb(alpha, r, g, b);
    }

    private static int intPref(StringSetting setting, int min, int max, int fallback) {
        int val;
        try {
            val = Integer.parseInt(SharedPref.getStringPref(setting).trim());
        } catch (RuntimeException e) {
            val = fallback;
        }
        return Math.max(min, Math.min(max, val));
    }
}
