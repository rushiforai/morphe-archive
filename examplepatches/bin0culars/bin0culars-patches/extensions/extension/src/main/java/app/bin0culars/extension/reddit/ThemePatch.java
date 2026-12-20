/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5578
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.extension.reddit;

import android.R;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.bin0culars.extension.reddit.settings.BinocularsMods;

@SuppressWarnings("unused")
public final class ThemePatch {

    private static final String TAG = "bin0culars";

    static final String KEY_DARK = "theme_dark";
    static final String KEY_DARK_CANVAS = "theme_dark_canvas";
    static final String KEY_DARK_SECONDARY = "theme_dark_secondary";
    static final String KEY_LIGHT = "theme_light";
    static final String KEY_LIGHT_CANVAS = "theme_light_canvas";
    static final String KEY_LIGHT_SECONDARY = "theme_light_secondary";
    static final String KEY_ACCENT = "theme_accent";
    static final String KEY_STRENGTH = "theme_material_you_strength";
    static final String KEY_LOGO = "theme_logo";
    private static final String KEY_MIGRATED = "theme_migrated";

    private static final String DEFAULT_ACCENT_HEX = "#6750A4";
    private static final String DEFAULT_DARK_HEX = "#263756";
    private static final String DEFAULT_DARK_CANVAS_HEX = "#1E2C45";
    private static final String DEFAULT_DARK_SECONDARY_HEX = "#2F3A4F";
    private static final String DEFAULT_LIGHT_HEX = "#F3EBDD";
    private static final String DEFAULT_LIGHT_CANVAS_HEX = "#E8DFCF";
    private static final String DEFAULT_LIGHT_SECONDARY_HEX = "#E4DCCB";

    // Stock colors of the Reddit palettes, as packed Compose sRGB colors.
    private static final long LIGHT_BACKGROUND = toComposeColor(0xFFFFFFFF);
    private static final long DARK_BACKGROUND = toComposeColor(0xFF0E1113);
    private static final long DARK_STRONG_BACKGROUND = toComposeColor(0xFF181C1F);
    private static final long LIGHT_STRONG_CONTAINER_BACKGROUND = toComposeColor(0xFFEEF1F3);
    private static final long DARK_STRONG_CONTAINER_BACKGROUND = toComposeColor(0xFF21272A);
    private static final long LIGHT_WEAK_BACKGROUND = toComposeColor(0xFFF6F8F9);
    private static final long DARK_WEAK_BACKGROUND = toComposeColor(0xFF000000);
    private static final long BLACK = toComposeColor(Color.BLACK);
    private static final long WHITE = toComposeColor(Color.WHITE);
    private static final long TRANSPARENT = toComposeColor(Color.TRANSPARENT);

    private static final int LIGHT_SECONDARY = 0xFFE5EBEE;
    private static final int LIGHT_SECONDARY_HOVERED = 0xFFDBE4E9;
    private static final int LIGHT_SECONDARY_SELECTED = 0xFFC9D7DE;
    private static final int DARK_SECONDARY = 0xFF2A3236;
    private static final int DARK_SECONDARY_HOVERED = 0xFF333D42;
    private static final int DARK_SECONDARY_SELECTED = 0xFF3D494E;
    private static final int LIGHT_CANVAS = 0xFFEEF1F3;
    private static final int DARK_CANVAS = 0xFF181C1F;

    private static final float CANVAS_TINT = 0.04f;
    private static final float LIGHT_STRONG_CONTAINER_TINT = 0.06f;
    private static final float DARK_STRONG_CONTAINER_TINT = 0.08f;
    private static final float LIGHT_SECONDARY_TINT = 0.08f;
    private static final float DARK_SECONDARY_TINT = 0.12f;
    private static final float LIGHT_SECONDARY_HOVERED_TINT = 0.12f;
    private static final float DARK_SECONDARY_HOVERED_TINT = 0.16f;
    private static final float LIGHT_SECONDARY_SELECTED_TINT = 0.18f;
    private static final float DARK_SECONDARY_SELECTED_TINT = 0.22f;

    private static final double MIN_TEXT_CONTRAST = 4.5;
    private static final double DARK_LUMINANCE = 0.5;

    private static final String LEGACY_STYLE_PREFIX = "Bin0cularsThemeLegacy";
    static final String ACCENT_LOGO_PREFIX = "bin0culars_theme_accent";

    private static final Map<Integer, Integer> accentLogos = new HashMap<>();

    private static final int[] ACCENT_RAMP = {
            0xFFF7F8FD, 0xFFEEF0FB, 0xFFE6E9FB, 0xFFDCE2FB,
            0xFFB8C5FC, 0xFF90A9FD, 0xFF648EFC, 0xFF1870F4,
            0xFF115BCA, 0xFF0A449B, 0xFF0A2F6C, 0xFF0A1A3F,
            0xFF07102B
    };

    private static final int[] BRAND_ORANGE = {
            0xFFD93900, 0xFFFF4500, 0xFFAE2C00, 0xFF842100,
            0xFFFF895D, 0xFFFF8864
    };

    private static final double[] CUSTOM_ACCENT_LIGHTNESS = {
            100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0
    };
    private static final double CUSTOM_ACCENT_CHROMA_FADE = 40.0;

    static final double BRAND_DARK_L = 80.0;
    static final double BRAND_LIGHT_L = 40.0;
    private static final double PRIMARY_DARK_THRESHOLD_L = 25.0;
    private static final double PRIMARY_LIGHT_THRESHOLD_L = 85.0;
    static final double PRIMARY_DARK_TARGET_L = 40.0;
    static final double PRIMARY_LIGHT_TARGET_L = 80.0;
    static final float PREVIEW_OUTLINE_BLEND = 0.2f;

    private static final int PILL_ALPHA_LIGHT = 0x33;
    private static final int PILL_ALPHA_DARK = 0x47;
    private static final int MENU_ICON_TINT_DEFAULT_BIT = 1 << 3;

    private enum SystemPalette {
        NEUTRAL("Neutral"),
        PRIMARY("Primary"),
        SECONDARY("Secondary"),
        TERTIARY("Tertiary");

        // Same order as SHADE_LADDER in LegacyThemeColors.kt.
        private static final int[] SHADES = {0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};

        private final String legacyStyleName;

        SystemPalette(String legacyStyleName) {
            this.legacyStyleName = legacyStyleName;
        }

        private int getColor(Context context, int shade) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                return 0;
            }
            return context.getColor(getColorIds()[Arrays.binarySearch(SHADES, shade)]);
        }

        private int[] getColorIds() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                return new int[0];
            }
            switch (this) {
                case NEUTRAL:
                    return new int[]{
                            R.color.system_neutral1_0, R.color.system_neutral1_10, R.color.system_neutral1_50,
                            R.color.system_neutral1_100, R.color.system_neutral1_200, R.color.system_neutral1_300,
                            R.color.system_neutral1_400, R.color.system_neutral1_500, R.color.system_neutral1_600,
                            R.color.system_neutral1_700, R.color.system_neutral1_800, R.color.system_neutral1_900,
                            R.color.system_neutral1_1000
                    };
                case PRIMARY:
                    return new int[]{
                            R.color.system_accent1_0, R.color.system_accent1_10, R.color.system_accent1_50,
                            R.color.system_accent1_100, R.color.system_accent1_200, R.color.system_accent1_300,
                            R.color.system_accent1_400, R.color.system_accent1_500, R.color.system_accent1_600,
                            R.color.system_accent1_700, R.color.system_accent1_800, R.color.system_accent1_900,
                            R.color.system_accent1_1000
                    };
                case SECONDARY:
                    return new int[]{
                            R.color.system_accent2_0, R.color.system_accent2_10, R.color.system_accent2_50,
                            R.color.system_accent2_100, R.color.system_accent2_200, R.color.system_accent2_300,
                            R.color.system_accent2_400, R.color.system_accent2_500, R.color.system_accent2_600,
                            R.color.system_accent2_700, R.color.system_accent2_800, R.color.system_accent2_900,
                            R.color.system_accent2_1000
                    };
                case TERTIARY:
                    return new int[]{
                            R.color.system_accent3_0, R.color.system_accent3_10, R.color.system_accent3_50,
                            R.color.system_accent3_100, R.color.system_accent3_200, R.color.system_accent3_300,
                            R.color.system_accent3_400, R.color.system_accent3_500, R.color.system_accent3_600,
                            R.color.system_accent3_700, R.color.system_accent3_800, R.color.system_accent3_900,
                            R.color.system_accent3_1000
                    };
                default:
                    throw new IllegalStateException("Unknown palette: " + this);
            }
        }
    }

    public enum ThemeBackground {
        APP_DEFAULT(0xFFFFFFFF, 0xFF0E1113),
        PURE_BLACK(Color.WHITE, Color.BLACK),
        MATERIAL_YOU_NEUTRAL(SystemPalette.NEUTRAL),
        MATERIAL_YOU_PRIMARY(SystemPalette.PRIMARY),
        MATERIAL_YOU_SECONDARY(SystemPalette.SECONDARY),
        MATERIAL_YOU_TERTIARY(SystemPalette.TERTIARY),
        CATPPUCCIN(0xFFE6E9EF, 0xFF181825),
        PINK(0xFFFCCFF3, 0xFF290025),
        BLUE(0xFFD1E0FF, 0xFF001029),
        GREEN(0xFFCCFFCC, 0xFF002905),
        YELLOW(0xFFFDFFCC, 0xFF282900),
        ORANGE(0xFFFFE6CC, 0xFF291800),
        RED(0xFFFFD6D6, 0xFF290000),
        CUSTOM(0, 0);

        private final int light;
        private final int dark;
        private final SystemPalette systemPalette;

        ThemeBackground(SystemPalette systemPalette) {
            this.light = 0;
            this.dark = 0;
            this.systemPalette = systemPalette;
        }

        ThemeBackground(int light, int dark) {
            this.light = light;
            this.dark = dark;
            this.systemPalette = null;
        }

        public boolean isMaterialYou() {
            return systemPalette != null;
        }

        public boolean isAvailable(boolean darkTheme) {
            return (this != PURE_BLACK || darkTheme)
                    && (systemPalette == null || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
        }

        public int getColor(Context context, boolean darkTheme, String customColorKey) {
            if (this == PURE_BLACK && !darkTheme) {
                return APP_DEFAULT.getColor(context, false, customColorKey);
            }
            if (this == CUSTOM) {
                return parseCustomColor(customColorKey);
            }
            if (systemPalette != null) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    return APP_DEFAULT.getColor(context, darkTheme, customColorKey);
                }
                int shade = getStrength().getShade(systemPalette == SystemPalette.NEUTRAL, darkTheme);
                return systemPalette.getColor(context, shade);
            }
            return darkTheme ? dark : light;
        }

        private String getLegacyStyleName() {
            return systemPalette == null ? null : systemPalette.legacyStyleName;
        }
    }

    // Same shades as LegacyStrength in LegacyThemeColors.kt.
    public enum ThemeStrength {
        LIGHT("Light", 900, 50, 900, 100),
        MEDIUM("Medium", 900, 100, 800, 200),
        VIVID("Vivid", 800, 200, 700, 300);

        private final String legacyStyleName;
        private final int neutralDarkShade;
        private final int neutralLightShade;
        private final int accentDarkShade;
        private final int accentLightShade;

        ThemeStrength(String legacyStyleName, int neutralDarkShade, int neutralLightShade,
                      int accentDarkShade, int accentLightShade) {
            this.legacyStyleName = legacyStyleName;
            this.neutralDarkShade = neutralDarkShade;
            this.neutralLightShade = neutralLightShade;
            this.accentDarkShade = accentDarkShade;
            this.accentLightShade = accentLightShade;
        }

        private int getShade(boolean neutral, boolean darkTheme) {
            if (neutral) {
                return darkTheme ? neutralDarkShade : neutralLightShade;
            }
            return darkTheme ? accentDarkShade : accentLightShade;
        }
    }

    public enum ThemeAccent {
        APP_DEFAULT(0xFF1870F4, 1),
        MATERIAL_YOU_PRIMARY(SystemPalette.PRIMARY, 1),
        MATERIAL_YOU_SECONDARY(SystemPalette.SECONDARY, 2),
        MATERIAL_YOU_TERTIARY(SystemPalette.TERTIARY, 3),
        CUSTOM(0, 1);

        private static final int SWATCH_SHADE = 500;

        private final int color;
        private final SystemPalette systemPalette;
        private final int logoPalette;

        ThemeAccent(SystemPalette systemPalette, int logoPalette) {
            this.color = 0;
            this.systemPalette = systemPalette;
            this.logoPalette = logoPalette;
        }

        ThemeAccent(int color, int logoPalette) {
            this.color = color;
            this.systemPalette = null;
            this.logoPalette = logoPalette;
        }

        int getLogoPalette() {
            return logoPalette;
        }

        public boolean isAvailable() {
            return systemPalette == null || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        }

        public boolean isMaterialYou() {
            return systemPalette != null;
        }

        public int getColor(Context context) {
            if (this == CUSTOM) {
                return parseCustomColor(KEY_ACCENT);
            }
            if (systemPalette != null) {
                return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                        ? systemPalette.getColor(context, SWATCH_SHADE)
                        : APP_DEFAULT.color;
            }
            return color;
        }
    }

    private static final class Palette {
        private final int background;
        private final int canvas;
        private final int weakBackground;

        private Palette(int background, boolean dark) {
            this.background = background;
            this.canvas = ThemeColorMath.blendARGB(background, dark ? Color.WHITE : Color.BLACK, CANVAS_TINT);
            this.weakBackground = ThemeColorMath.blendARGB(background, Color.BLACK, CANVAS_TINT);
        }

        private int background() {
            return background;
        }

        private int canvas() {
            return canvas;
        }

        private int weakBackground() {
            return weakBackground;
        }
    }

    private static volatile boolean initialized;
    private static volatile Boolean upstreamThemeIncluded;
    private static volatile Palette lightPalette;
    private static volatile Palette darkPalette;
    private static volatile Integer lightCanvasColor;
    private static volatile Integer darkCanvasColor;
    private static volatile Integer lightSecondaryColor;
    private static volatile Integer darkSecondaryColor;
    private static volatile double[][] accentLab;
    private static volatile boolean isDarkTheme;
    private static volatile int canvasAttrId;
    private static volatile int brandOfficialLabelId;
    private static volatile int trophiesTitleId;
    private static volatile boolean profileAboutIdsLoaded;

    private ThemePatch() {
    }

    // region Settings reads.

    static ThemeBackground getBackgroundSetting(String key) {
        String raw = BinocularsMods.getChoice(key);
        if (raw != null && !raw.isEmpty()) {
            try {
                return ThemeBackground.valueOf(raw.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return ThemeBackground.APP_DEFAULT;
    }

    static ThemeAccent getAccent() {
        String raw = BinocularsMods.getChoice(KEY_ACCENT);
        if (raw != null && !raw.isEmpty()) {
            try {
                return ThemeAccent.valueOf(raw.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return ThemeAccent.APP_DEFAULT;
    }

    private static ThemeStrength getStrength() {
        String raw = BinocularsMods.getChoice(KEY_STRENGTH);
        if (raw != null && !raw.isEmpty()) {
            try {
                return ThemeStrength.valueOf(raw.toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return ThemeStrength.MEDIUM;
    }

    private static boolean isLogoEnabled() {
        return BinocularsMods.isEnabled(KEY_LOGO);
    }

    private static String defaultCustomHex(String key) {
        switch (key) {
            case KEY_ACCENT:
                return DEFAULT_ACCENT_HEX;
            case KEY_DARK:
                return DEFAULT_DARK_HEX;
            case KEY_DARK_CANVAS:
                return DEFAULT_DARK_CANVAS_HEX;
            case KEY_DARK_SECONDARY:
                return DEFAULT_DARK_SECONDARY_HEX;
            case KEY_LIGHT:
                return DEFAULT_LIGHT_HEX;
            case KEY_LIGHT_CANVAS:
                return DEFAULT_LIGHT_CANVAS_HEX;
            case KEY_LIGHT_SECONDARY:
                return DEFAULT_LIGHT_SECONDARY_HEX;
            default:
                return DEFAULT_DARK_HEX;
        }
    }

    private static int parseCustomColor(String key) {
        String defaultHex = defaultCustomHex(key);
        String raw = BinocularsMods.getStoredString(key + "_text", defaultHex);
        String trimmed = raw == null ? "" : raw.trim();
        if (trimmed.isEmpty()) {
            return Color.parseColor(defaultHex) | Color.BLACK;
        }
        try {
            return Color.parseColor(trimmed) | Color.BLACK;
        } catch (IllegalArgumentException ex) {
            Log.e(TAG, "Invalid theme color: " + key, ex);
            return Color.parseColor(defaultHex) | Color.BLACK;
        }
    }

    // endregion

    @SuppressWarnings("SameReturnValue")
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    @SuppressWarnings("SameReturnValue")
    public static boolean isAccentSupported() {
        return false; // Modified during patching.
    }

    public static boolean isUpstreamThemeIncluded() {
        Boolean cached = upstreamThemeIncluded;
        if (cached != null) {
            return cached;
        }
        boolean included;
        try {
            Object result = Class.forName("app.morphe.extension.reddit.patches.ThemePatch")
                    .getMethod("isPatchIncluded")
                    .invoke(null);
            included = Boolean.TRUE.equals(result);
        } catch (Throwable ignored) {
            included = false;
        }
        upstreamThemeIncluded = included;
        return included;
    }

    private static boolean ensureInitialized() {
        return initialized || initialize();
    }

    private static synchronized boolean initialize() {
        if (initialized) {
            return true;
        }
        if (isUpstreamThemeIncluded()) {
            initialized = true;
            return true;
        }
        Context context = BinocularsMods.getApplicationContext();
        if (context == null) {
            return false;
        }
        try {
            migrateFromWallpaperColors();
            Integer light = readColor(context, KEY_LIGHT, false);
            lightPalette = light == null ? null : new Palette(light, false);
            Integer dark = readColor(context, KEY_DARK, true);
            darkPalette = dark == null ? null : new Palette(dark, true);
            lightCanvasColor = readColor(context, KEY_LIGHT_CANVAS, false);
            darkCanvasColor = readColor(context, KEY_DARK_CANVAS, true);
            lightSecondaryColor = readColor(context, KEY_LIGHT_SECONDARY, false);
            darkSecondaryColor = readColor(context, KEY_DARK_SECONDARY, true);
            accentLab = readAccentLab(getAccent(), null);
        } catch (Exception ex) {
            Log.e(TAG, "initialize failure", ex);
        }
        initialized = true;
        return true;
    }

    private static void migrateFromWallpaperColors() {
        if (!BinocularsMods.getStoredString(KEY_MIGRATED, "").isEmpty()) {
            return;
        }
        if (BinocularsMods.getStoredBoolean("dynamic_colors", false)) {
            BinocularsMods.putStoredString(KEY_DARK, "material_you_neutral");
            BinocularsMods.putStoredString(KEY_LIGHT, "material_you_neutral");
            BinocularsMods.putStoredString(KEY_DARK_SECONDARY, "material_you_secondary");
            BinocularsMods.putStoredString(KEY_LIGHT_SECONDARY, "material_you_secondary");
            BinocularsMods.putStoredString(KEY_ACCENT, "material_you_primary");
            String oldStrength = BinocularsMods.getStoredString("dynamic_colors_strength", "vivid");
            BinocularsMods.putStoredString(KEY_STRENGTH, "vivid".equals(oldStrength) ? "vivid" : "light");
            BinocularsMods.setEnabled(KEY_LOGO, BinocularsMods.getStoredBoolean("dynamic_colors_logo", true));
        }
        BinocularsMods.putStoredString(KEY_MIGRATED, "1");
    }

    private static Integer readColor(Context context, String key, boolean dark) {
        return readColor(context, getBackgroundSetting(key), key, null, dark);
    }

    private static Integer readColor(Context context, ThemeBackground background,
                                     String customColorKey, String customHex, boolean dark) {
        if (background == ThemeBackground.APP_DEFAULT || !background.isAvailable(dark)) {
            return null;
        }
        if (background == ThemeBackground.CUSTOM && customHex != null) {
            return Color.parseColor(customHex) | Color.BLACK;
        }
        if (background.isMaterialYou() && context == null) {
            return null;
        }
        return background.getColor(context, dark, customColorKey);
    }

    static double[][] readAccentLab() {
        return readAccentLab(getAccent(), null);
    }

    static double[][] readAccentLab(ThemeAccent accent, String customColor) {
        if (!isAccentSupported() || accent == ThemeAccent.APP_DEFAULT) {
            return null;
        }

        if (accent.systemPalette == null) {
            int parsed = customColor != null
                    ? Color.parseColor(customColor) | Color.BLACK
                    : parseCustomColor(KEY_ACCENT);
            double[] base = toLab(parsed);
            double[][] ramp = new double[CUSTOM_ACCENT_LIGHTNESS.length][];
            for (int i = 0; i < ramp.length; i++) {
                double l = CUSTOM_ACCENT_LIGHTNESS[i];
                double chroma = Math.min(1, Math.min(l, 100 - l) / CUSTOM_ACCENT_CHROMA_FADE);
                ramp[i] = new double[]{l, base[1] * chroma, base[2] * chroma};
            }
            return ramp;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return null;
        }
        Context context = BinocularsMods.getApplicationContext();
        if (context == null) {
            return null;
        }
        int[] colorIds = accent.systemPalette.getColorIds();
        double[][] ramp = new double[colorIds.length][];
        for (int i = 0; i < ramp.length; i++) {
            ramp[i] = toLab(context.getColor(colorIds[i]));
        }
        return ramp;
    }

    private static Palette getPalette(boolean dark) {
        return dark ? darkPalette : lightPalette;
    }

    private static Palette getPalette(long color, long stockLight, long stockDark) {
        if (color == stockLight) return lightPalette;
        if (color == stockDark) return darkPalette;
        return null;
    }

    private static Integer getCanvas(boolean dark) {
        Integer canvas = dark ? darkCanvasColor : lightCanvasColor;
        if (canvas != null) {
            return canvas;
        }
        Palette palette = getPalette(dark);
        return palette == null ? null : palette.canvas();
    }

    public static long getBackgroundColor(long original) {
        if (!ensureInitialized()) return original;
        Palette palette = getPalette(original, LIGHT_BACKGROUND, DARK_BACKGROUND);
        return palette == null ? original : toComposeColor(palette.background());
    }

    public static long getCanvasColor(long originalBackground, long originalCanvas) {
        if (!ensureInitialized()) return originalCanvas;
        boolean dark;
        if (originalBackground == DARK_BACKGROUND) {
            dark = true;
        } else if (originalBackground == LIGHT_BACKGROUND) {
            dark = false;
        } else {
            return originalCanvas;
        }
        Integer canvas = getCanvas(dark);
        return canvas == null ? originalCanvas : toComposeColor(canvas);
    }

    public static long getStrongContainerBackgroundColor(long original) {
        if (!ensureInitialized()) return original;
        boolean dark;
        if (original == DARK_STRONG_CONTAINER_BACKGROUND) {
            dark = true;
        } else if (original == LIGHT_STRONG_CONTAINER_BACKGROUND) {
            dark = false;
        } else {
            return original;
        }

        return toComposeColor(tintBackground(toColor(original), dark,
                dark ? DARK_STRONG_CONTAINER_TINT : LIGHT_STRONG_CONTAINER_TINT));
    }

    public static long getHoveredBackgroundColor(long original) {
        if (!ensureInitialized()) return original;
        boolean dark;
        if (original == DARK_STRONG_BACKGROUND) {
            dark = true;
        } else if (original == LIGHT_WEAK_BACKGROUND) {
            dark = false;
        } else {
            return original;
        }
        Integer canvas = getCanvas(dark);
        return canvas == null ? original : toComposeColor(canvas);
    }

    public static long getStrongBackgroundColor(long original) {
        if (!ensureInitialized()) return original;
        Palette palette = getPalette(original, LIGHT_BACKGROUND, DARK_STRONG_BACKGROUND);
        return palette == null ? original : toComposeColor(palette.background());
    }

    public static long getWeakBackgroundColor(long original) {
        if (!ensureInitialized()) return original;
        Palette palette = getPalette(original, LIGHT_WEAK_BACKGROUND, DARK_WEAK_BACKGROUND);
        return palette == null ? original : toComposeColor(palette.weakBackground());
    }

    public static long getSecondaryBackgroundColor(long original) {
        if ((int) original != 0 || !ensureInitialized()) return original;

        int color = toColor(original);
        switch (color) {
            case LIGHT_SECONDARY:
                return toComposeColor(tintBackground(color, false, LIGHT_SECONDARY_TINT));
            case LIGHT_SECONDARY_HOVERED:
                return toComposeColor(tintBackground(color, false, LIGHT_SECONDARY_HOVERED_TINT));
            case LIGHT_SECONDARY_SELECTED:
                return toComposeColor(tintBackground(color, false, LIGHT_SECONDARY_SELECTED_TINT));
            case DARK_SECONDARY:
                return toComposeColor(tintBackground(color, true, DARK_SECONDARY_TINT));
            case DARK_SECONDARY_HOVERED:
                return toComposeColor(tintBackground(color, true, DARK_SECONDARY_HOVERED_TINT));
            case DARK_SECONDARY_SELECTED:
                return toComposeColor(tintBackground(color, true, DARK_SECONDARY_SELECTED_TINT));
            default:
                return original;
        }
    }

    public static int getSecondaryBackgroundColor(int original, boolean dark) {
        if (!ensureInitialized()) return original;
        return tintBackground(original, dark, dark ? DARK_SECONDARY_TINT : LIGHT_SECONDARY_TINT);
    }

    static ThemeColorPreset.PreviewColors getPreviewColors(ThemeColorPreset preset, boolean dark) {
        Context context = BinocularsMods.getApplicationContext();
        ThemeColorPreset.ModeColors mode = dark ? preset.dark : preset.light;
        String bgKey = dark ? KEY_DARK : KEY_LIGHT;
        String canvasKey = dark ? KEY_DARK_CANVAS : KEY_LIGHT_CANVAS;
        String boxesKey = dark ? KEY_DARK_SECONDARY : KEY_LIGHT_SECONDARY;
        Integer bgOverride = readColor(context, mode.background, bgKey, null, dark);
        Integer canvasOverride = readColor(context, mode.canvas, canvasKey, mode.canvasColor, dark);
        Integer boxesOverride = readColor(context, mode.boxes, boxesKey, null, dark);
        int background = getPreviewBackgroundColor(bgOverride, dark);
        int canvas = getPreviewCanvasColor(canvasOverride, bgOverride, dark);
        int boxes = getPreviewSecondaryColor(boxesOverride, bgOverride, dark);
        int foreground = getPreviewForeground(background);
        int outline = getPreviewOutline(background, foreground);
        double[][] ramp = readAccentLab(preset.accent, preset.accentColor);
        int upvote = getPreviewAccent(BRAND_ORANGE[1], dark ? BRAND_DARK_L : BRAND_LIGHT_L, ramp);
        return new ThemeColorPreset.PreviewColors(background, canvas, boxes, foreground, upvote, outline);
    }

    static int getPreviewForeground(int background) {
        return ThemeColorMath.calculateLuminance(background) < DARK_LUMINANCE
                ? Color.WHITE
                : Color.BLACK;
    }

    static int getPreviewOutline(int background, int foreground) {
        return ThemeColorMath.setAlphaComponent(
                ThemeColorMath.blendARGB(background, foreground, PREVIEW_OUTLINE_BLEND), 255);
    }

    static int getPreviewBackgroundColor(boolean dark) {
        Context context = BinocularsMods.getApplicationContext();
        Integer color = context == null
                ? null
                : readColor(context, dark ? KEY_DARK : KEY_LIGHT, dark);
        return getPreviewBackgroundColor(color, dark);
    }

    static int getPreviewBackgroundColor(Integer background, boolean dark) {
        return background != null ? background : (dark ? toColor(DARK_BACKGROUND) : toColor(LIGHT_BACKGROUND));
    }

    static int getPreviewCanvasColor(boolean dark) {
        Context context = BinocularsMods.getApplicationContext();
        Integer canvas = context == null
                ? null
                : readColor(context, dark ? KEY_DARK_CANVAS : KEY_LIGHT_CANVAS, dark);
        Integer background = context == null
                ? null
                : readColor(context, dark ? KEY_DARK : KEY_LIGHT, dark);
        return getPreviewCanvasColor(canvas, background, dark);
    }

    static int getPreviewCanvasColor(Integer canvas, Integer background, boolean dark) {
        if (canvas != null) {
            return canvas;
        }
        if (background != null) {
            return ThemeColorMath.blendARGB(background, dark ? Color.WHITE : Color.BLACK, CANVAS_TINT);
        }
        return dark ? DARK_CANVAS : LIGHT_CANVAS;
    }

    static int getPreviewSecondaryColor(boolean dark) {
        Context context = BinocularsMods.getApplicationContext();
        Integer secondary = context == null
                ? null
                : readColor(context, dark ? KEY_DARK_SECONDARY : KEY_LIGHT_SECONDARY, dark);
        Integer background = context == null
                ? null
                : readColor(context, dark ? KEY_DARK : KEY_LIGHT, dark);
        return getPreviewSecondaryColor(secondary, background, dark);
    }

    static int getPreviewSecondaryColor(Integer secondary, Integer background, boolean dark) {
        return tintBackground(
                dark ? DARK_SECONDARY : LIGHT_SECONDARY,
                dark,
                dark ? DARK_SECONDARY_TINT : LIGHT_SECONDARY_TINT,
                secondary,
                background);
    }

    static int getPreviewAccent(int stockColor, double lightness, double[][] ramp) {
        return ramp == null ? stockColor : getAccentColor(stockColor, lightness, ramp);
    }

    private static int tintBackground(int original, boolean dark, float tint) {
        Palette palette = getPalette(dark);
        return tintBackground(original, dark, tint,
                dark ? darkSecondaryColor : lightSecondaryColor,
                palette == null ? null : palette.background());
    }

    static int tintBackground(int original, boolean dark, float tint,
                              Integer secondary, Integer background) {
        int foreground = dark ? Color.WHITE : Color.BLACK;
        int blended;
        if (secondary != null) {
            float baseTint = dark ? DARK_SECONDARY_TINT : LIGHT_SECONDARY_TINT;
            blended = ThemeColorMath.blendARGB(secondary, foreground, Math.max(0f, tint - baseTint));
        } else if (background != null) {
            blended = ThemeColorMath.blendARGB(background, foreground, tint);
        } else {
            return original;
        }
        int tinted = ThemeColorMath.setAlphaComponent(blended, 255);
        // Keep the stock fill if icons and text on it would be hard to read.
        return ThemeColorMath.calculateContrast(foreground, tinted) >= MIN_TEXT_CONTRAST ? tinted : original;
    }

    public static int getGlassColor(int original, boolean dark) {
        if (!ensureInitialized()) return original;
        Palette palette = getPalette(dark);
        return palette == null ? original : palette.canvas();
    }

    public static int getThemeBackgroundColor(int original, boolean dark) {
        if (!ensureInitialized()) return original;
        Palette palette = getPalette(dark);
        return palette == null ? original : palette.background();
    }

    public static void setLegacyBackground(View view) {
        setLegacyViewBackground(view, false);
    }

    public static void setProfileAboutBackground(View root) {
        if (root == null || !ensureInitialized()) return;
        loadProfileAboutIds(root.getContext());
        setLegacyViewBackground(root, false);
        setLegacyViewBackground(root.findViewById(brandOfficialLabelId), true);
        setLegacyViewBackground(root.findViewById(trophiesTitleId), true);
    }

    private static void loadProfileAboutIds(Context context) {
        if (profileAboutIdsLoaded || context == null) {
            return;
        }
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        brandOfficialLabelId = res.getIdentifier("brand_official_label", "id", pkg);
        trophiesTitleId = res.getIdentifier("trophies_title", "id", pkg);
        profileAboutIdsLoaded = true;
    }

    private static void setLegacyViewBackground(View view, boolean canvas) {
        if (view == null || !ensureInitialized() || !(view.getBackground() instanceof ColorDrawable)) {
            return;
        }
        ColorDrawable background = (ColorDrawable) view.getBackground();
        int original = background.getColor();
        int color = getLegacyBackgroundColor(original, canvas);
        if (color != original) {
            view.setBackgroundColor(color);
        }
    }

    public static void setLegacyOptionSheetBackground(View frame) {
        if (frame != null) {
            setSheetBackground(frame.getBackground());
        }
    }

    public static void setSheetBackground(Drawable drawable) {
        setDrawableBackground(drawable, false);
    }

    public static void setCommunityAboutDivider(Drawable drawable) {
        setDrawableBackground(drawable, true);
    }

    private static void setDrawableBackground(Drawable drawable, boolean canvas) {
        if (!ensureInitialized() || !(drawable instanceof GradientDrawable)) {
            return;
        }
        GradientDrawable background = (GradientDrawable) drawable;
        ColorStateList fill = background.getColor();
        if (fill == null) {
            return;
        }
        int original = fill.getDefaultColor();
        int color = getLegacyBackgroundColor(original, canvas);
        if (color != original) {
            background.mutate();
            background.setColor(color);
        }
    }

    private static int getLegacyBackgroundColor(int original, boolean canvas) {
        boolean dark = isDark(original);
        if (canvas) {
            Integer color = getCanvas(dark);
            return color == null ? original : color;
        }
        Palette palette = getPalette(dark);
        return palette == null ? original : palette.background();
    }

    public static int getSheetIndicatorColor(int original) {
        return getSecondaryBackgroundColor(original, isDark(original));
    }

    public static long getProfileBannerBackgroundColor(long original) {
        if (!ensureInitialized()) return original;
        if (original != BLACK && original != TRANSPARENT) return original;

        Palette palette = darkPalette;
        if (palette == null) return original;

        int background = palette.background();
        if (ThemeColorMath.calculateContrast(Color.WHITE, background) < MIN_TEXT_CONTRAST) return original;

        return toComposeColor(ThemeColorMath.setAlphaComponent(background, Color.alpha(toColor(original))));
    }

    public static int getLogoResource(int original) {
        try {
            if (!ensureInitialized() || isUpstreamThemeIncluded()
                    || !isLogoEnabled() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                return original;
            }
            Context context = BinocularsMods.getApplicationContext();
            if (context == null) {
                return original;
            }

            synchronized (accentLogos) {
                Integer accentLogo = accentLogos.get(original);
                if (accentLogo == null) {
                    Resources res = context.getResources();
                    String name = res.getResourceEntryName(original);
                    int mapped = res.getIdentifier(
                            ACCENT_LOGO_PREFIX + getAccent().getLogoPalette() + "_" + name,
                            "drawable",
                            res.getResourcePackageName(original));
                    accentLogo = mapped != 0 ? mapped : original;
                    accentLogos.put(original, accentLogo);
                }
                return accentLogo;
            }
        } catch (Exception ex) {
            Log.e(TAG, "getLogoResource failure", ex);
            return original;
        }
    }

    public static long color(long argb) {
        int color = (int) argb;
        try {
            if (!ensureInitialized()) {
                return toComposeColor(color);
            }
            double[][] ramp = accentLab;
            if (ramp != null && contains(ACCENT_RAMP, color)) {
                return toComposeColor(getAccentColor(color, toLab(color)[0], ramp));
            }
        } catch (Exception ex) {
            Log.e(TAG, "color failure", ex);
        }
        return toComposeColor(color);
    }

    public static long brandColor(long original) {
        try {
            if (!ensureInitialized()) {
                return original;
            }
            double[][] ramp = accentLab;
            if (ramp == null || isNotSrgb(original)) {
                return original;
            }

            int color = toColor(original);
            if (contains(BRAND_ORANGE, color)) {
                return toComposeColor(getAccentColor(color,
                        isDarkTheme ? BRAND_DARK_L : BRAND_LIGHT_L, ramp));
            }
        } catch (Exception ex) {
            Log.e(TAG, "brandColor failure", ex);
        }
        return original;
    }

    public static long primaryColor(long original) {
        try {
            if (!ensureInitialized()) {
                return original;
            }
            double[][] ramp = accentLab;
            if (ramp == null || isNotSrgb(original)) {
                return original;
            }

            int color = toColor(original);
            double l = toLab(color)[0];
            if (l < PRIMARY_DARK_THRESHOLD_L) {
                return toComposeColor(getAccentColor(color, PRIMARY_DARK_TARGET_L, ramp));
            }
            if (l > PRIMARY_LIGHT_THRESHOLD_L) {
                return toComposeColor(getAccentColor(color, PRIMARY_LIGHT_TARGET_L, ramp));
            }
        } catch (Exception ex) {
            Log.e(TAG, "primaryColor failure", ex);
        }
        return original;
    }

    private static Long getAccentContentColor() {
        if (accentLab == null) {
            return null;
        }
        return primaryColor(isDarkTheme ? WHITE : BLACK);
    }

    public static long getMenuIconTint(long original) {
        try {
            if (!ensureInitialized()) {
                return original;
            }
            Long accent = getAccentContentColor();
            if (accent != null) {
                return accent;
            }
        } catch (Exception ex) {
            Log.e(TAG, "getMenuIconTint failure", ex);
        }
        return original;
    }

    public static int getMenuIconDefaults(int mask) {
        if (!ensureInitialized()) {
            return mask;
        }
        return accentLab == null ? mask : mask & ~MENU_ICON_TINT_DEFAULT_BIT;
    }

    public static long getPillColor(long original) {
        try {
            if (!ensureInitialized()) {
                return original;
            }
            Long accent = getAccentContentColor();
            if (accent != null) {
                return toComposeColor(ThemeColorMath.setAlphaComponent(toColor(accent),
                        isDarkTheme ? PILL_ALPHA_DARK : PILL_ALPHA_LIGHT));
            }
        } catch (Exception ex) {
            Log.e(TAG, "getPillColor failure", ex);
        }
        return original;
    }

    public static void setLegacyThemeColors(Context context) {
        try {
            if (context == null || isUpstreamThemeIncluded() || !ensureInitialized()) {
                return;
            }
            String lightStyle = null;
            String darkStyle = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                lightStyle = getBackgroundSetting(KEY_LIGHT).getLegacyStyleName();
                darkStyle = getBackgroundSetting(KEY_DARK).getLegacyStyleName();
            }
            // Accent colors still need isDarkTheme even without Material You XML styles.
            if (lightStyle == null && darkStyle == null && accentLab == null) {
                return;
            }

            Resources res = context.getResources();
            String pkg = context.getPackageName();
            if (canvasAttrId == 0) {
                canvasAttrId = res.getIdentifier("rdt_ds_color_canvas", "attr", pkg);
            }
            if (canvasAttrId == 0) {
                Log.d(TAG, "Theme has no canvas color");
                return;
            }

            Resources.Theme theme = context.getTheme();
            TypedValue canvas = new TypedValue();
            if (!theme.resolveAttribute(canvasAttrId, canvas, true)) {
                Log.d(TAG, "Theme has no canvas color");
                return;
            }

            boolean dark = isDark(canvas.resourceId != 0
                    ? context.getColor(canvas.resourceId)
                    : canvas.data);
            isDarkTheme = dark;
            String style = dark ? darkStyle : lightStyle;
            if (style != null) {
                String strengthName = getStrength().legacyStyleName;
                int styleId = res.getIdentifier(
                        LEGACY_STYLE_PREFIX + (dark ? "Dark" : "Light") + strengthName + style,
                        "style",
                        pkg);
                if (styleId != 0) {
                    theme.applyStyle(styleId, true);
                }
            }
        } catch (Exception ex) {
            Log.e(TAG, "setLegacyThemeColors failure", ex);
        }
    }

    private static boolean isDark(int color) {
        return ThemeColorMath.calculateLuminance(color) < DARK_LUMINANCE;
    }

    private static boolean contains(int[] colors, int color) {
        for (int value : colors) {
            if (value == color) {
                return true;
            }
        }
        return false;
    }

    private static int getAccentColor(int original, double lightness, double[][] ramp) {
        double[] lab = interpolateLab(lightness, ramp);
        return ThemeColorMath.setAlphaComponent(
                ThemeColorMath.fromLab(lab[0], lab[1], lab[2]),
                Color.alpha(original));
    }

    private static double[] interpolateLab(double lightness, double[][] ramp) {
        for (int i = 0; i < ramp.length - 1; i++) {
            double[] light = ramp[i];
            double[] dark = ramp[i + 1];
            if (lightness >= dark[0]) {
                double span = light[0] - dark[0];
                if (lightness >= light[0] || span <= 0) {
                    return light;
                }
                double fraction = (light[0] - lightness) / span;
                return new double[]{
                        lightness,
                        light[1] + fraction * (dark[1] - light[1]),
                        light[2] + fraction * (dark[2] - light[2])
                };
            }
        }
        return ramp[ramp.length - 1];
    }

    static double[] toLab(int color) {
        return ThemeColorMath.toLab(color);
    }

    private static boolean isNotSrgb(long composeColor) {
        return (int) composeColor != 0;
    }

    private static int toColor(long composeColor) {
        return (int) (composeColor >>> 32);
    }

    private static long toComposeColor(int color) {
        return (long) color << 32;
    }
}
