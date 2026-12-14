/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.SparseIntArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * 100% clean-room KazeXor AMOLED Black + Material 3 Dynamic Surface Engine,
 * forced light/mono OLED filter, sharp rectangle card corner styler, and Blue Pin reticle overlay.
 */
public final class MapsThemeAndShapeEngine {

    private static final String TAG_BLUE_PIN = "zaxor_maps_blue_pin";
    public static final String MODE_SYSTEM = "system";
    public static final String MODE_AMOLED_BLACK = "amoled";
    public static final String MODE_LIGHT_MAP = "light";
    public static final String MODE_MIN_POWER_SAVING = "min_power";
    public static final String MODE_HYBRID_DARK_UI_LIGHT_MAP = "hybrid";

    /** Material 3 AMOLED tier tokens (resolved dynamically by resource name — zero hardcoded hex IDs). */
    public static final int TIER_NONE = 0;
    public static final int TIER_PURE_BLACK = 1;
    public static final int TIER_CONTAINER = 2;
    public static final int TIER_CONTAINER_HIGH = 3;

    private static final int COLOR_AMOLED_PURE = 0xFF000000;
    private static final int COLOR_AMOLED_CONTAINER_BASE = 0xFF0A0D10;
    private static final int COLOR_AMOLED_CONTAINER_HIGH_BASE = 0xFF12161B;
    private static final int DEFAULT_M3_ACCENT = 0xFF14B8A6;

    private static final String[] PURE_BLACK_COLOR_NAMES = new String[]{
            "geo_sys_color_surface",
            "geo_sys_color_aqua_surface",
            "geo_sys_color_surface_dim",
            "geo_sys_color_aqua_surface_dim",
            "geo_sys_color_surface_container_lowest",
            "geo_sys_color_aqua_surface_container_lowest",
            "geo_sys_color_surface_container_low",
            "geo_sys_color_aqua_surface_container_low",
            "gm3_sys_color_dark_background",
            "gm3_sys_color_dark_surface",
            "gm3_sys_color_dark_surface_dim",
            "gm3_sys_color_dark_surface_container_lowest",
            "gm3_sys_color_dark_surface_container_low",
            "gm3_dark_default_color_background",
            "gm3_dark_default_color_surface",
            "gm3_dark_legacy_color_background",
            "m3_sys_color_dark_background",
            "m3_sys_color_dark_surface",
            "m3_sys_color_dark_surface_dim",
            "m3_sys_color_dark_surface_container_lowest",
            "m3_sys_color_dark_surface_container_low",
            "design_dark_default_color_background",
            "design_dark_default_color_surface",
            "background_material_dark",
            "background_floating_material_dark",
            "background_night_grey",
            "gm3_ref_palette_neutral4",
            "gm3_ref_palette_neutral6",
            "gm3_ref_palette_neutral10",
            "m3_ref_palette_neutral4",
            "m3_ref_palette_neutral6",
            "m3_ref_palette_neutral10",
            "google_grey900",
            "mod_google_grey900",
            "quantum_grey900",
            "gmm_night_white",
            "material_grey_white_1000",
            "daynight_grey900",
            "gm_ref_palette_grey900",
            "material_grey_900",
            "gearhead_sdk_grey_900",
            "car_card_night",
            "nav_turn_card_min_mode_background",
            "nav_turn_card_min_mode_next_step_background",
            "og_consent_color_gemini_surface_dim",
            "og_consent_color_gemini_surface_dim_container",
            "sud_glif_window_bg_dark_color",
            "sud_neutral10",
            "sud_system_background_dark",
            "sud_system_surface_dark",
            "sud_system_surface_dim_dark",
            "sud_system_surface_container_lowest_dark",
            "sud_system_surface_container_low_dark",
    };

    private static final String[] CONTAINER_COLOR_NAMES = new String[]{
            "geo_sys_color_surface_container",
            "geo_sys_color_aqua_surface_container",
            "geo_sys_color_surface1",
            "geo_sys_color_aqua_surface1",
            "geo_sys_color_tonal_surface",
            "geo_sys_color_aqua_tonal_surface",
            "geo_sys_color_neutral_container",
            "geo_sys_color_aqua_neutral_container",
            "geo_sys_color_info_container",
            "geo_sys_color_aqua_info_container",
            "geo_sys_color_constant_dark_surface1",
            "geo_sys_color_aqua_constant_dark_surface1",
            "gm3_sys_color_dark_surface_container",
            "gm3_dark_default_color_surface_container",
            "m3_sys_color_dark_surface_container",
            "gm3_ref_palette_neutral12",
            "m3_ref_palette_neutral12",
            "settingslib_materialColorSurfaceContainer",
            "sud_system_surface_container_dark",
            "maps_guide_surface_container_low",
    };

    private static final String[] CONTAINER_HIGH_COLOR_NAMES = new String[]{
            "geo_sys_color_surface_container_high",
            "geo_sys_color_aqua_surface_container_high",
            "geo_sys_color_surface_container_highest",
            "geo_sys_color_aqua_surface_container_highest",
            "geo_sys_color_surface_bright",
            "geo_sys_color_aqua_surface_bright",
            "geo_sys_color_surface2",
            "geo_sys_color_aqua_surface2",
            "geo_sys_color_surface3",
            "geo_sys_color_aqua_surface3",
            "geo_sys_color_surface4",
            "geo_sys_color_aqua_surface4",
            "geo_sys_color_surface5",
            "geo_sys_color_aqua_surface5",
            "geo_sys_color_neutral_container_high",
            "geo_sys_color_aqua_neutral_container_high",
            "geo_sys_color_neutral_container_highest",
            "geo_sys_color_aqua_neutral_container_highest",
            "geo_sys_color_neutral_container_variant",
            "geo_sys_color_aqua_neutral_container_variant",
            "geo_sys_color_disabled_surface",
            "geo_sys_color_aqua_disabled_surface",
            "gm3_sys_color_dark_surface_container_high",
            "gm3_sys_color_dark_surface_container_highest",
            "gm3_sys_color_dark_surface_bright",
            "gm3_dark_default_color_surface_container_high",
            "gm3_dark_default_color_surface_container_highest",
            "m3_sys_color_dark_surface_container_high",
            "m3_sys_color_dark_surface_container_highest",
            "gm3_ref_palette_neutral17",
            "gm3_ref_palette_neutral20",
            "gm3_ref_palette_neutral22",
            "gm3_ref_palette_neutral24",
            "m3_ref_palette_neutral17",
            "m3_ref_palette_neutral20",
            "m3_ref_palette_neutral22",
            "m3_ref_palette_neutral24",
            "google_grey800",
            "quantum_grey800",
            "settingslib_materialColorSurfaceContainerHigh",
            "settingslib_materialColorSurfaceContainerHighest",
            "color_surface_elevation_plus_two_dark",
            "mod_grey900_with_elevation_1",
            "mod_grey900_with_elevation_2",
            "og_elevation_dark_2",
            "og_material3_elevation_dark_2",
            "survey_surface_color_elevation_2",
            "sud_color_background_dark",
            "sud_system_surface_container_high_dark",
            "sud_system_surface_container_highest_dark",
    };

    private static final String[] ANDROID_SYSTEM_PURE_BLACK_NAMES = new String[]{
            "system_background_dark",
            "system_surface_dark",
            "system_surface_dim_dark",
            "system_surface_container_lowest_dark",
            "system_surface_container_low_dark",
    };

    private static final String[] ANDROID_SYSTEM_CONTAINER_NAMES = new String[]{
            "system_surface_container_dark",
    };

    private static final String[] ANDROID_SYSTEM_CONTAINER_HIGH_NAMES = new String[]{
            "system_surface_container_high_dark",
            "system_surface_container_highest_dark",
            "system_surface_bright_dark",
    };

    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> AMOLED_LISTENERS =
            new WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener>();
    private static final WeakHashMap<Class<?>, Method[]> CARD_COLOR_METHODS =
            new WeakHashMap<Class<?>, Method[]>();
    private static final WeakHashMap<Class<?>, Method[]> SHAPE_FILL_METHODS =
            new WeakHashMap<Class<?>, Method[]>();
    private static final WeakHashMap<Class<?>, Field[]> FILL_PAINT_FIELDS =
            new WeakHashMap<Class<?>, Field[]>();
    private static final WeakHashMap<Class<?>, Field[]> STATE_CSL_FIELDS =
            new WeakHashMap<Class<?>, Field[]>();
    private static final Method[] NO_SHAPE_METHODS = new Method[0];
    private static final Field[] NO_FIELDS = new Field[0];
    private static volatile SparseIntArray m3AmoledColorMap = null;
    private static volatile int cachedContainerColor = COLOR_AMOLED_CONTAINER_BASE;
    private static volatile int cachedContainerHighColor = COLOR_AMOLED_CONTAINER_HIGH_BASE;

    private MapsThemeAndShapeEngine() {}

    public static void apply(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()) {
            removeAmoledListener(activity);
            clearThemeFilter(activity);
            removeBluePin(activity);
            return;
        }
        if (ZaxorMapsPrefs.amoledThemePatched()) {
            String mode = normalizeThemeMode(ZaxorMapsPrefs.MAP_THEME_MODE);
            applyUiModeHint(activity, mode);
            applyWindowFilter(activity, mode);
            if (MODE_AMOLED_BLACK.equals(mode) || MODE_HYBRID_DARK_UI_LIGHT_MAP.equals(mode)) {
                ensureMaterial3TokenCache(activity.getResources(), activity.getPackageName());
                installAmoledSurfaceObserver(activity);
                applyAmoledMaterial3Surfaces(activity.getWindow().getDecorView(), 0);
            } else {
                removeAmoledListener(activity);
            }
        } else {
            removeAmoledListener(activity);
            clearThemeFilter(activity);
        }

        if (ZaxorMapsPrefs.rectangleShapesPatched() && ZaxorMapsPrefs.RECTANGLE_SHAPES) {
            applyRectangleCorners(activity.getWindow().getDecorView(), 0);
        }
        if (ZaxorMapsPrefs.bluePinPatched() && ZaxorMapsPrefs.BLUE_PIN_RETICLE) {
            attachBluePin(activity);
        } else {
            removeBluePin(activity);
        }
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeAmoledListener(activity);
    }

    public static String normalizeThemeMode(String raw) {
        if (MODE_AMOLED_BLACK.equalsIgnoreCase(raw)) return MODE_AMOLED_BLACK;
        if (MODE_LIGHT_MAP.equalsIgnoreCase(raw)) return MODE_LIGHT_MAP;
        if (MODE_MIN_POWER_SAVING.equalsIgnoreCase(raw)) return MODE_MIN_POWER_SAVING;
        if (MODE_HYBRID_DARK_UI_LIGHT_MAP.equalsIgnoreCase(raw)) return MODE_HYBRID_DARK_UI_LIGHT_MAP;
        return MODE_SYSTEM;
    }

    /** Pure-Java classifier mapping Material 3 / Geo dark color resource names to AMOLED tiers. */
    public static int classifyMaterial3ColorToken(String name) {
        if (name == null || name.isEmpty()) return TIER_NONE;
        for (String s : PURE_BLACK_COLOR_NAMES) {
            if (s.equals(name)) return TIER_PURE_BLACK;
        }
        for (String s : CONTAINER_COLOR_NAMES) {
            if (s.equals(name)) return TIER_CONTAINER;
        }
        for (String s : CONTAINER_HIGH_COLOR_NAMES) {
            if (s.equals(name)) return TIER_CONTAINER_HIGH;
        }
        return TIER_NONE;
    }

    /** Blends a subtle Material You dynamic accent tint into an elevated OLED container color. */
    public static int blendDynamicTonalSurface(int baseColor, int accentColor, float fraction) {
        if (fraction <= 0f) return baseColor;
        float clamped = Math.min(0.18f, Math.max(0f, fraction));
        int br = (baseColor >> 16) & 0xFF;
        int bg = (baseColor >> 8) & 0xFF;
        int bb = baseColor & 0xFF;
        int ar = (accentColor >> 16) & 0xFF;
        int ag = (accentColor >> 8) & 0xFF;
        int ab = accentColor & 0xFF;
        int r = Math.min(255, Math.round(br + (ar - br) * clamped));
        int g = Math.min(255, Math.round(bg + (ag - bg) * clamped));
        int b = Math.min(255, Math.round(bb + (ab - bb) * clamped));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /**
     * Classifies a runtime ARGB dark-grey surface color into an AMOLED Material 3 override, or
     * returns {@code 0} to leave colorful/light/text elements untouched.
     */
    public static int remapDarkGreySurfaceColor(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 0xD0) return 0;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        if (max - min > 22) return 0; // preserve accented/colored pills, buttons & map controls
        if (max >= 0x0C && max <= 0x24) {
            return (alpha << 24) | (COLOR_AMOLED_PURE & 0x00FFFFFF);
        }
        if (max >= 0x25 && max <= 0x44) {
            return (alpha << 24) | (cachedContainerColor & 0x00FFFFFF);
        }
        return 0;
    }

    private static boolean isAmoledActive(Resources res) {
        if (!ZaxorMapsPrefs.amoledThemePatched() || ZaxorMapsPrefs.isMasterPaused()) return false;
        if (!MODE_AMOLED_BLACK.equals(normalizeThemeMode(ZaxorMapsPrefs.MAP_THEME_MODE))) return false;
        if (res == null) return true;
        try {
            int nightMask = res.getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return nightMask != Configuration.UI_MODE_NIGHT_NO;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static SparseIntArray ensureMaterial3TokenCache(Resources res, String pkg) {
        SparseIntArray cached = m3AmoledColorMap;
        if (cached != null) return cached;
        if (res == null) return null;
        String resolvedPkg = (pkg != null && !pkg.isEmpty()) ? pkg : "com.google.android.apps.maps";
        int accent = DEFAULT_M3_ACCENT;
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                int sysAccent = DynamicColorApi31.readSystemAccent(res);
                if (sysAccent != 0) accent = sysAccent;
            } catch (Throwable ignored) {}
        }
        int containerCol = blendDynamicTonalSurface(COLOR_AMOLED_CONTAINER_BASE, accent, 0.05f);
        int containerHighCol = blendDynamicTonalSurface(COLOR_AMOLED_CONTAINER_HIGH_BASE, accent, 0.07f);
        cachedContainerColor = containerCol;
        cachedContainerHighColor = containerHighCol;

        SparseIntArray map = new SparseIntArray(128);
        try {
            registerColorTier(res, resolvedPkg, map, PURE_BLACK_COLOR_NAMES, COLOR_AMOLED_PURE);
            registerColorTier(res, resolvedPkg, map, CONTAINER_COLOR_NAMES, containerCol);
            registerColorTier(res, resolvedPkg, map, CONTAINER_HIGH_COLOR_NAMES, containerHighCol);
            registerColorTier(res, "android", map, ANDROID_SYSTEM_PURE_BLACK_NAMES, COLOR_AMOLED_PURE);
            registerColorTier(res, "android", map, ANDROID_SYSTEM_CONTAINER_NAMES, containerCol);
            registerColorTier(res, "android", map, ANDROID_SYSTEM_CONTAINER_HIGH_NAMES, containerHighCol);
        } catch (Throwable ignored) {}
        m3AmoledColorMap = map;
        return map;
    }

    private static void ensureDynamicTonalColorsInitialized() {
        if (m3AmoledColorMap != null) return;
        Context app = ZaxorMapsPrefs.getAppContext();
        if (app != null) {
            try {
                ensureMaterial3TokenCache(app.getResources(), app.getPackageName());
            } catch (Throwable ignored) {}
        }
    }

    /**
     * Static DEX bridge for Jetpack Compose Material 3 {@code ColorScheme} dark surface slots
     * ({@code background}, {@code surface}, {@code surfaceDim}, {@code surfaceContainerLow/Lowest}; #85).
     */
    public static long remapComposeSurfacePureBlack(long composeColor) {
        return remapComposeDarkSurfaceColor(composeColor, TIER_PURE_BLACK);
    }

    /** Static DEX bridge for Jetpack Compose Material 3 {@code surfaceContainer} slot (#85). */
    public static long remapComposeSurfaceContainer(long composeColor) {
        return remapComposeDarkSurfaceColor(composeColor, TIER_CONTAINER);
    }

    /**
     * Static DEX bridge for Jetpack Compose Material 3 elevated container slots
     * ({@code surfaceBright}, {@code surfaceContainerHigh}, {@code surfaceContainerHighest}; #85).
     */
    public static long remapComposeSurfaceContainerHigh(long composeColor) {
        return remapComposeDarkSurfaceColor(composeColor, TIER_CONTAINER_HIGH);
    }

    private static long remapComposeDarkSurfaceColor(long composeColor, int tier) {
        if (!ZaxorMapsPrefs.amoledThemePatched() || ZaxorMapsPrefs.isMasterPaused()) return composeColor;
        if (!MODE_AMOLED_BLACK.equals(normalizeThemeMode(ZaxorMapsPrefs.MAP_THEME_MODE))) return composeColor;
        ensureDynamicTonalColorsInitialized();
        long remapped = resolveComposeDarkSurfaceColor(
                composeColor, tier, true, cachedContainerColor, cachedContainerHighColor);
        if (remapped != composeColor) {
            ZaxorMapsPrefs.recordHit("theme.amoled_compose_m3");
        }
        return remapped;
    }

    /**
     * Pure-Java helper for Compose {@code Color} (64-bit sRGB packed in top 32 bits) AMOLED
     * remapping. Never alters light-theme surfaces (max RGB &gt; 0x48), colored accents, or non-sRGB
     * color spaces (#85).
     */
    public static long resolveComposeDarkSurfaceColor(
            long composeColor, int tier, boolean amoledEnabled, int containerColor, int containerHighColor) {
        if (!amoledEnabled) return composeColor;
        // Jetpack Compose sRGB colors have 0 in the low 32 bits (ColorSpace ID 0).
        if ((composeColor & 0xFFFFFFFFL) != 0L) return composeColor;
        int argb = (int) (composeColor >>> 32);
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 0xD0) return composeColor;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        // Strictly guard light-theme white/cream surfaces and saturated accent tones.
        if (max > 0x48 || (max - min) > 26) return composeColor;
        int targetRgb;
        if (tier == TIER_PURE_BLACK) {
            targetRgb = COLOR_AMOLED_PURE;
        } else if (tier == TIER_CONTAINER) {
            targetRgb = containerColor;
        } else if (tier == TIER_CONTAINER_HIGH) {
            targetRgb = containerHighColor;
        } else {
            return composeColor;
        }
        int outArgb = (alpha << 24) | (targetRgb & 0x00FFFFFF);
        return ((long) outArgb & 0xFFFFFFFFL) << 32;
    }

    private static void registerColorTier(
            Resources res, String pkg, SparseIntArray dest, String[] names, int targetColor) {
        boolean isClone = !"com.google.android.apps.maps".equals(pkg);
        for (String n : names) {
            int id = res.getIdentifier(n, "color", pkg);
            if (id == 0 && isClone) {
                id = res.getIdentifier(n, "color", "com.google.android.apps.maps");
            }
            if (id != 0) {
                dest.put(id, targetColor);
            }
        }
    }

    @TargetApi(31)
    private static final class DynamicColorApi31 {
        private DynamicColorApi31() {}

        static int readSystemAccent(Resources res) {
            return res.getColor(android.R.color.system_accent1_200, null);
        }
    }

    /** Static DEX bridge for {@link Resources#getColor(int)} (Material 3 AMOLED live remapping). */
    @SuppressWarnings("deprecation")
    public static int interceptGetColor(Resources res, int id) {
        if (res == null) return 0;
        if (isAmoledActive(res)) {
            Context app = ZaxorMapsPrefs.getAppContext();
            SparseIntArray map = ensureMaterial3TokenCache(res, app != null ? app.getPackageName() : null);
            if (map != null) {
                int idx = map.indexOfKey(id);
                if (idx >= 0) {
                    ZaxorMapsPrefs.recordHit("theme.amoled_m3_res");
                    return map.valueAt(idx);
                }
            }
        }
        return res.getColor(id);
    }

    /** Static DEX bridge for {@link Resources#getColor(int, Resources.Theme)}. */
    public static int interceptGetColorTheme(Resources res, int id, Resources.Theme theme) {
        if (res == null) return 0;
        if (isAmoledActive(res)) {
            Context app = ZaxorMapsPrefs.getAppContext();
            SparseIntArray map = ensureMaterial3TokenCache(res, app != null ? app.getPackageName() : null);
            if (map != null) {
                int idx = map.indexOfKey(id);
                if (idx >= 0) {
                    ZaxorMapsPrefs.recordHit("theme.amoled_m3_res");
                    return map.valueAt(idx);
                }
            }
        }
        return res.getColor(id, theme);
    }

    /** Static DEX bridge for {@link Context#getColor(int)}. */
    public static int interceptContextGetColor(Context ctx, int id) {
        if (ctx == null) return 0;
        Resources res = ctx.getResources();
        if (isAmoledActive(res)) {
            SparseIntArray map = ensureMaterial3TokenCache(res, ctx.getPackageName());
            if (map != null) {
                int idx = map.indexOfKey(id);
                if (idx >= 0) {
                    ZaxorMapsPrefs.recordHit("theme.amoled_m3_res");
                    return map.valueAt(idx);
                }
            }
        }
        return ctx.getColor(id);
    }

    /** Static DEX bridge for {@link Resources#getColorStateList(int)}. */
    @SuppressWarnings("deprecation")
    public static ColorStateList interceptGetColorStateList(Resources res, int id) {
        if (res == null) return null;
        if (isAmoledActive(res)) {
            Context app = ZaxorMapsPrefs.getAppContext();
            SparseIntArray map = ensureMaterial3TokenCache(res, app != null ? app.getPackageName() : null);
            if (map != null) {
                int idx = map.indexOfKey(id);
                if (idx >= 0) {
                    ZaxorMapsPrefs.recordHit("theme.amoled_m3_csl");
                    return ColorStateList.valueOf(map.valueAt(idx));
                }
            }
        }
        return res.getColorStateList(id);
    }

    /** Static DEX bridge for {@link Resources#getColorStateList(int, Resources.Theme)}. */
    public static ColorStateList interceptGetColorStateListTheme(Resources res, int id, Resources.Theme theme) {
        if (res == null) return null;
        if (isAmoledActive(res)) {
            Context app = ZaxorMapsPrefs.getAppContext();
            SparseIntArray map = ensureMaterial3TokenCache(res, app != null ? app.getPackageName() : null);
            if (map != null) {
                int idx = map.indexOfKey(id);
                if (idx >= 0) {
                    ZaxorMapsPrefs.recordHit("theme.amoled_m3_csl");
                    return ColorStateList.valueOf(map.valueAt(idx));
                }
            }
        }
        return res.getColorStateList(id, theme);
    }

    /** Static DEX bridge for {@link Context#getColorStateList(int)}. */
    public static ColorStateList interceptContextGetColorStateList(Context ctx, int id) {
        if (ctx == null) return null;
        Resources res = ctx.getResources();
        if (isAmoledActive(res)) {
            SparseIntArray map = ensureMaterial3TokenCache(res, ctx.getPackageName());
            if (map != null) {
                int idx = map.indexOfKey(id);
                if (idx >= 0) {
                    ZaxorMapsPrefs.recordHit("theme.amoled_m3_csl");
                    return ColorStateList.valueOf(map.valueAt(idx));
                }
            }
        }
        return ctx.getColorStateList(id);
    }

    /**
     * Static DEX bridge for {@link TypedArray#getColor(int, int)} (#85).
     * Remaps XML {@code ?attr/colorSurface*} attributes cleanly by matching the resolved color
     * resource ID against our dark-surface-only token cache (never alters {@code *_on_*} text).
     */
    public static int interceptTypedArrayGetColor(TypedArray ta, int index, int defValue) {
        if (ta == null) return defValue;
        try {
            Resources res = ta.getResources();
            if (isAmoledActive(res)) {
                int resId = ta.getResourceId(index, 0);
                if (resId != 0) {
                    Context app = ZaxorMapsPrefs.getAppContext();
                    SparseIntArray map = ensureMaterial3TokenCache(res, app != null ? app.getPackageName() : null);
                    if (map != null) {
                        int idx = map.indexOfKey(resId);
                        if (idx >= 0) {
                            ZaxorMapsPrefs.recordHit("theme.amoled_m3_ta");
                            return map.valueAt(idx);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return ta.getColor(index, defValue);
    }

    /** Static DEX bridge for {@link TypedArray#getColorStateList(int)} (#85). */
    public static ColorStateList interceptTypedArrayGetColorStateList(TypedArray ta, int index) {
        if (ta == null) return null;
        try {
            Resources res = ta.getResources();
            if (isAmoledActive(res)) {
                int resId = ta.getResourceId(index, 0);
                if (resId != 0) {
                    Context app = ZaxorMapsPrefs.getAppContext();
                    SparseIntArray map = ensureMaterial3TokenCache(res, app != null ? app.getPackageName() : null);
                    if (map != null) {
                        int idx = map.indexOfKey(resId);
                        if (idx >= 0) {
                            ZaxorMapsPrefs.recordHit("theme.amoled_m3_ta_csl");
                            return ColorStateList.valueOf(map.valueAt(idx));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return ta.getColorStateList(index);
    }

    /** Static DEX bridge for {@link Dialog#show()} so BottomSheetDialog / AlertDialog windows also get AMOLED surfaces (#85). */
    public static void interceptDialogShow(Dialog dialog) {
        if (dialog == null) return;
        dialog.show();
        try {
            if (!isAmoledActive(dialog.getContext() != null ? dialog.getContext().getResources() : null)) {
                return;
            }
            Window win = dialog.getWindow();
            if (win == null) return;
            final View decor = win.getDecorView();
            if (decor == null) return;
            applyAmoledMaterial3Surfaces(decor, 0);
            decor.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        applyAmoledMaterial3Surfaces(decor, 0);
                    } catch (Throwable ignored) {}
                }
            });
            ZaxorMapsPrefs.recordHit("theme.amoled_dialog");
        } catch (Throwable ignored) {}
    }

    private static void applyUiModeHint(Activity activity, String mode) {
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                UiModeManager umm = (UiModeManager) activity.getSystemService(Context.UI_MODE_SERVICE);
                if (umm != null) {
                    if (MODE_AMOLED_BLACK.equals(mode) || MODE_MIN_POWER_SAVING.equals(mode)) {
                        UiModeApi31.setNightMode(umm, UiModeManager.MODE_NIGHT_YES);
                    } else if (MODE_LIGHT_MAP.equals(mode)) {
                        UiModeApi31.setNightMode(umm, UiModeManager.MODE_NIGHT_NO);
                    } else {
                        UiModeApi31.setNightMode(umm, UiModeManager.MODE_NIGHT_AUTO);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    @TargetApi(31)
    private static final class UiModeApi31 {
        private UiModeApi31() {}

        static void setNightMode(UiModeManager umm, int mode) {
            umm.setApplicationNightMode(mode);
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyAmoledSystemBars(Window window) {
        if (window == null) return;
        try {
            window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            window.setStatusBarColor(Color.BLACK);
            window.setNavigationBarColor(Color.BLACK);
            if (Build.VERSION.SDK_INT >= 30) {
                SystemBarsApi30.clearLightBars(window);
            }
        } catch (Throwable ignored) {}
    }

    @TargetApi(30)
    private static final class SystemBarsApi30 {
        private SystemBarsApi30() {}

        static void clearLightBars(Window window) {
            WindowInsetsController ctrl = window.getInsetsController();
            if (ctrl != null) {
                ctrl.setSystemBarsAppearance(
                        0,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
            }
        }
    }

    private static void applyWindowFilter(Activity activity, String mode) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (MODE_MIN_POWER_SAVING.equals(mode)) {
                applyAmoledSystemBars(activity.getWindow());
                ColorMatrix mono = new ColorMatrix();
                mono.setSaturation(0f);
                ColorMatrix dim = new ColorMatrix(new float[]{
                        0.72f, 0f, 0f, 0f, -20f,
                        0f, 0.72f, 0f, 0f, -20f,
                        0f, 0f, 0.72f, 0f, -20f,
                        0f, 0f, 0f, 1f, 0f
                });
                mono.postConcat(dim);
                Paint p = new Paint();
                p.setColorFilter(new ColorMatrixColorFilter(mono));
                decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                ZaxorMapsPrefs.recordHit("theme.min_power");
            } else if (MODE_AMOLED_BLACK.equals(mode)) {
                // Clean native Material 3 AMOLED without hardware ColorMatrix distortion on OpenGL map SurfaceView
                decor.setLayerType(View.LAYER_TYPE_NONE, null);
                applyAmoledSystemBars(activity.getWindow());
                ZaxorMapsPrefs.recordHit("theme.amoled_m3");
            } else if (MODE_LIGHT_MAP.equals(mode)) {
                int nightMask = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
                if (nightMask == Configuration.UI_MODE_NIGHT_YES) {
                    ColorMatrix cm = new ColorMatrix(new float[]{
                            1.10f, 0f, 0f, 0f, 16f,
                            0f, 1.10f, 0f, 0f, 16f,
                            0f, 0f, 1.10f, 0f, 16f,
                            0f, 0f, 0f, 1f, 0f
                    });
                    Paint p = new Paint();
                    p.setColorFilter(new ColorMatrixColorFilter(cm));
                    decor.setLayerType(View.LAYER_TYPE_HARDWARE, p);
                } else {
                    decor.setLayerType(View.LAYER_TYPE_NONE, null);
                }
                ZaxorMapsPrefs.recordHit("theme.light");
            } else {
                clearThemeFilter(activity);
            }
        } catch (Throwable ignored) {}
    }

    private static void installAmoledSurfaceObserver(final Activity activity) {
        try {
            if (AMOLED_LISTENERS.containsKey(activity)) return;
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;
            ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
                private long lastPassMs = 0L;

                @Override
                public void onGlobalLayout() {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastPassMs < 120L) return;
                    lastPassMs = now;
                    if (!ZaxorMapsPrefs.isMasterPaused()
                            && MODE_AMOLED_BLACK.equals(normalizeThemeMode(ZaxorMapsPrefs.MAP_THEME_MODE))) {
                        applyAmoledMaterial3Surfaces(decor, 0);
                    }
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(listener);
            AMOLED_LISTENERS.put(activity, listener);
        } catch (Throwable ignored) {}
    }

    private static void removeAmoledListener(Activity activity) {
        try {
            ViewTreeObserver.OnGlobalLayoutListener listener = AMOLED_LISTENERS.remove(activity);
            if (listener == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (decor != null && decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().removeOnGlobalLayoutListener(listener);
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Remaps Material 3 dark charcoal/grey surfaces (#131314..#444444) across deep Settings,
     * Offline Maps, AppBar, BottomSheet, and RecyclerView hierarchies (up to depth 40) to pure
     * #000000 OLED black & Material You dynamic tonal containers — covering ColorDrawable,
     * GradientDrawable, MaterialShapeDrawable, LayerDrawable, DrawableWrapper, and background tints
     * while never touching OpenGL map SurfaceView/TextureView canvases or KazeXor overlays (#85).
     */
    private static void applyAmoledMaterial3Surfaces(View view, int depth) {
        if (view == null || depth > 40 || view instanceof SurfaceView || view instanceof TextureView) {
            return;
        }
        Object tag = view.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return;

        try {
            remapCardViewSurface(view);
            Drawable bg = view.getBackground();
            if (bg instanceof ColorDrawable) {
                int cur = ((ColorDrawable) bg).getColor();
                int remapped = remapDarkGreySurfaceColor(cur);
                if (remapped != 0 && remapped != cur) {
                    view.setBackgroundColor(remapped);
                }
            } else if (bg != null) {
                remapDrawableSurface(bg, 0);
                ColorStateList tint = view.getBackgroundTintList();
                if (tint != null) {
                    int remapped = remapDarkGreySurfaceColor(tint.getDefaultColor());
                    if (remapped != 0 && remapped != tint.getDefaultColor()) {
                        view.setBackgroundTintList(ColorStateList.valueOf(remapped));
                    }
                }
            }
        } catch (Throwable ignored) {}

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyAmoledMaterial3Surfaces(vg.getChildAt(i), depth + 1);
            }
        }
    }

    private static void remapCardViewSurface(View view) {
        Class<?> cls = view.getClass();
        Method[] pair;
        synchronized (CARD_COLOR_METHODS) {
            pair = CARD_COLOR_METHODS.get(cls);
            if (pair == null) {
                try {
                    Method getter = cls.getMethod("getCardBackgroundColor");
                    Method setter = cls.getMethod("setCardBackgroundColor", int.class);
                    pair = getter.getReturnType() == ColorStateList.class
                            ? new Method[]{getter, setter}
                            : NO_SHAPE_METHODS;
                } catch (Throwable ignored) {
                    pair = NO_SHAPE_METHODS;
                }
                CARD_COLOR_METHODS.put(cls, pair);
            }
        }
        if (pair.length != 2) return;
        try {
            Object raw = pair[0].invoke(view);
            if (raw instanceof ColorStateList) {
                int def = ((ColorStateList) raw).getDefaultColor();
                int remapped = remapDarkGreySurfaceColor(def);
                if (remapped != 0 && remapped != def) {
                    pair[1].invoke(view, remapped);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void remapDrawableSurface(Drawable drawable, int depth) {
        if (drawable == null || depth > 4) return;
        if (drawable instanceof ColorDrawable) {
            ColorDrawable cd = (ColorDrawable) drawable;
            int remapped = remapDarkGreySurfaceColor(cd.getColor());
            if (remapped != 0 && remapped != cd.getColor()) {
                cd.setColor(remapped);
            }
            return;
        }
        if (drawable instanceof GradientDrawable) {
            GradientDrawable gd = (GradientDrawable) drawable;
            ColorStateList csl = gd.getColor();
            if (csl != null) {
                int def = csl.getDefaultColor();
                int remapped = remapDarkGreySurfaceColor(def);
                if (remapped != 0 && remapped != def) {
                    gd.setColor(remapped);
                }
            }
            return;
        }
        if (drawable instanceof LayerDrawable) {
            LayerDrawable ld = (LayerDrawable) drawable;
            int n = ld.getNumberOfLayers();
            for (int i = 0; i < n; i++) {
                remapDrawableSurface(ld.getDrawable(i), depth + 1);
            }
            return;
        }
        if (drawable instanceof DrawableWrapper) {
            remapDrawableSurface(((DrawableWrapper) drawable).getDrawable(), depth + 1);
            return;
        }
        if (drawable instanceof DrawableContainer) {
            Drawable cur = drawable.getCurrent();
            if (cur != null && cur != drawable) {
                remapDrawableSurface(cur, depth + 1);
            }
            return;
        }
        remapMaterialShapeDrawable(drawable);
    }

    /**
     * Remaps both unobfuscated and R8-obfuscated MaterialShapeDrawable / RoundRectDrawable fill
     * surfaces safely (cached per class, zero hardcoded R8 names, verified via Paint.Style.FILL).
     */
    private static void remapMaterialShapeDrawable(Drawable drawable) {
        Class<?> cls = drawable.getClass();
        Method[] pair;
        synchronized (SHAPE_FILL_METHODS) {
            pair = SHAPE_FILL_METHODS.get(cls);
            if (pair == null) {
                pair = resolveShapeFillMethods(cls);
                SHAPE_FILL_METHODS.put(cls, pair);
            }
        }
        if (pair.length == 2) {
            try {
                Object raw = pair[0].invoke(drawable);
                if (raw instanceof ColorStateList) {
                    int def = ((ColorStateList) raw).getDefaultColor();
                    int remapped = remapDarkGreySurfaceColor(def);
                    if (remapped != 0 && remapped != def) {
                        pair[1].invoke(drawable, ColorStateList.valueOf(remapped));
                        return;
                    }
                }
            } catch (Throwable ignored) {}
        }
        // Fallback for R8-obfuscated MaterialShapeDrawable / RoundRectDrawable: match only
        // FILL-style Paint fields (never STROKE outlines) whose current ARGB is a dark-grey surface.
        Field[] paints;
        synchronized (FILL_PAINT_FIELDS) {
            paints = FILL_PAINT_FIELDS.get(cls);
            if (paints == null) {
                paints = resolveDrawablePaintFields(cls);
                FILL_PAINT_FIELDS.put(cls, paints);
            }
        }
        if (paints.length == 0) return;
        boolean changed = false;
        int matchedSourceColor = 0;
        int matchedTargetColor = 0;
        for (Field pf : paints) {
            try {
                Object obj = pf.get(drawable);
                if (obj instanceof Paint) {
                    Paint p = (Paint) obj;
                    if (p.getStyle() == Paint.Style.STROKE) continue;
                    int cur = p.getColor();
                    int remapped = remapDarkGreySurfaceColor(cur);
                    if (remapped != 0 && remapped != cur) {
                        p.setColor(remapped);
                        matchedSourceColor = cur;
                        matchedTargetColor = remapped;
                        changed = true;
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (changed) {
            // Also sync matching fill ColorStateList on the ConstantState so onStateChange() does
            // not revert an R8-obfuscated MaterialShapeDrawable back to dark grey (#85).
            syncObfuscatedDrawableStateFill(drawable, matchedSourceColor, matchedTargetColor);
            drawable.invalidateSelf();
        }
    }

    private static void syncObfuscatedDrawableStateFill(Drawable drawable, int fromColor, int toColor) {
        try {
            Drawable.ConstantState state = drawable.getConstantState();
            if (state == null) return;
            Class<?> sCls = state.getClass();
            if (sCls.getName().startsWith("android.")) return;
            Field[] cslFields;
            synchronized (STATE_CSL_FIELDS) {
                cslFields = STATE_CSL_FIELDS.get(sCls);
                if (cslFields == null) {
                    cslFields = resolveFieldsOfType(sCls, ColorStateList.class);
                    STATE_CSL_FIELDS.put(sCls, cslFields);
                }
            }
            for (Field f : cslFields) {
                Object raw = f.get(state);
                if (raw instanceof ColorStateList && ((ColorStateList) raw).getDefaultColor() == fromColor) {
                    f.set(state, ColorStateList.valueOf(toColor));
                }
            }
        } catch (Throwable ignored) {}
    }

    private static Field[] resolveFieldsOfType(Class<?> cls, Class<?> targetType) {
        List<Field> found = new ArrayList<Field>();
        Class<?> c = cls;
        int depth = 0;
        while (c != null && c != Object.class && depth < 4) {
            try {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType() == targetType) {
                        f.setAccessible(true);
                        found.add(f);
                    }
                }
            } catch (Throwable ignored) {}
            c = c.getSuperclass();
            depth++;
        }
        return found.isEmpty() ? NO_FIELDS : found.toArray(new Field[0]);
    }

    private static Method[] resolveShapeFillMethods(Class<?> cls) {
        try {
            Method getter = cls.getMethod("getFillColor");
            Method setter = cls.getMethod("setFillColor", ColorStateList.class);
            if (getter.getReturnType() == ColorStateList.class) {
                return new Method[]{getter, setter};
            }
        } catch (Throwable ignored) {}
        return NO_SHAPE_METHODS;
    }

    private static Field[] resolveDrawablePaintFields(Class<?> cls) {
        // Only inspect custom app/support Drawable subclasses (never android.graphics.drawable.*).
        String name = cls.getName();
        if (name.startsWith("android.")) return NO_FIELDS;
        List<Field> found = new ArrayList<Field>();
        Class<?> c = cls;
        int depth = 0;
        while (c != null && c != Drawable.class && c != Object.class && depth < 4) {
            try {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType() == Paint.class) {
                        f.setAccessible(true);
                        found.add(f);
                    }
                }
            } catch (Throwable ignored) {}
            c = c.getSuperclass();
            depth++;
        }
        return found.isEmpty() ? NO_FIELDS : found.toArray(new Field[0]);
    }

    private static void clearThemeFilter(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            decor.setLayerType(View.LAYER_TYPE_NONE, null);
        } catch (Throwable ignored) {}
    }

    /**
     * Converts overly rounded card drawables into crisp 3dp rectangular surfaces.
     */
    private static void applyRectangleCorners(View view, int depth) {
        if (view == null || depth > 14) return;
        Object tag = view.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return;

        try {
            Drawable bg = view.getBackground();
            if (bg instanceof GradientDrawable) {
                ((GradientDrawable) bg).setCornerRadius(dp(view.getContext(), 3));
            }
            if (view instanceof ViewGroup && view.getClipToOutline()) {
                final float radius = dp(view.getContext(), 3);
                view.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View v, Outline outline) {
                        outline.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
                    }
                });
            }
        } catch (Throwable ignored) {}

        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyRectangleCorners(vg.getChildAt(i), depth + 1);
            }
        }
    }

    private static void attachBluePin(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            if (root.findViewWithTag(TAG_BLUE_PIN) != null) return;

            View pin = new BluePinView(activity);
            pin.setTag(TAG_BLUE_PIN);
            int size = dp(activity, 26);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.gravity = Gravity.CENTER;
            root.addView(pin, lp);
        } catch (Throwable ignored) {}
    }

    private static void removeBluePin(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            View v = root.findViewWithTag(TAG_BLUE_PIN);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    private static final class BluePinView extends View {
        private final Paint outerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        BluePinView(Context ctx) {
            super(ctx);
            outerPaint.setColor(0xFF1D4ED8);
            outerPaint.setStyle(Paint.Style.STROKE);
            outerPaint.setStrokeWidth(dp(ctx, 2));
            innerPaint.setColor(0xFF38BDF8);
            innerPaint.setStyle(Paint.Style.FILL);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float r = Math.min(cx, cy) - 3f;
            canvas.drawCircle(cx, cy, r, outerPaint);
            canvas.drawCircle(cx, cy, r * 0.42f, innerPaint);
        }
    }

    private static int dp(Context ctx, int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics()));
    }
}
