/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBackdropTheme.java
// Java / Android API 26+ / AMOLED Pure Black & Custom Backdrop Theme controller

package app.zaxor.extension.locket;

import app.zaxor.aurora.AuroraReflectCache;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime controller for {@link LocketPatchFeature#AMOLED_BACKDROP_THEME}.
 *
 * <p>Hooked into {@code BackdropColorModule.getBackdropColor(String, Promise)},
 * {@code ChromeRampViewManager.setColor(View, Integer)}, and
 * {@code ColorFillViewManager.setColor(View, Integer)} so Locket's dynamic feed/history
 * background switches live to AMOLED Pure Black or curated dark palettes with zero restart
 * (and skips Glide 48x48 thumbnail decoding when overridden).
 */
@SuppressWarnings("unused")
public final class LocketBackdropTheme {

    public static final String PRESET_AMOLED_BLACK = "amoled_black";
    public static final String PRESET_MIDNIGHT_NAVY = "midnight_navy";
    public static final String PRESET_OBSIDIAN_GRAY = "obsidian_gray";
    public static final String PRESET_ROSE_NOIR = "rose_noir";
    public static final String PRESET_EMERALD_NIGHT = "emerald_night";
    public static final String PRESET_WARM_ESPRESSO = "warm_espresso";
    public static final String PRESET_ROYAL_INDIGO = "royal_indigo";
    public static final String PRESET_CYBER_VIOLET = "cyber_violet";
    public static final String PRESET_CHERRY_VELVET = "cherry_velvet";
    public static final String PRESET_DEEP_TEAL = "deep_teal";
    public static final String PRESET_CUSTOM_HEX = "custom_hex";

    private static volatile Method resolveMethod;
    private static final WeakHashMap<View, Integer> TRACKED_VIEWS = new WeakHashMap<>();
    private static final ConcurrentHashMap<Class<?>, ColorSetterEntry> COLOR_SETTER_CACHE =
            new ConcurrentHashMap<>();

    private static final class ColorSetterEntry {
        static final ColorSetterEntry FALLBACK = new ColorSetterEntry(null, false);
        final Method method;
        final boolean primitiveInt;

        ColorSetterEntry(Method method, boolean primitiveInt) {
            this.method = method;
            this.primitiveInt = primitiveInt;
        }
    }

    private LocketBackdropTheme() {
    }

    /** Returns {@code true} when AMOLED / Custom Backdrop Theme is applied and active live. */
    public static boolean isThemeActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.AMOLED_BACKDROP_THEME)
                && LocketPatchesSettings.isActive(LocketPatchFeature.AMOLED_BACKDROP_THEME);
    }

    /** Normalizes any preset string to a supported backdrop theme ID. */
    public static String normalizePreset(String raw) {
        if (raw == null) {
            return PRESET_AMOLED_BLACK;
        }
        String s = raw.trim().toLowerCase(Locale.US);
        if (PRESET_MIDNIGHT_NAVY.equals(s)) return PRESET_MIDNIGHT_NAVY;
        if (PRESET_OBSIDIAN_GRAY.equals(s)) return PRESET_OBSIDIAN_GRAY;
        if (PRESET_ROSE_NOIR.equals(s)) return PRESET_ROSE_NOIR;
        if (PRESET_EMERALD_NIGHT.equals(s)) return PRESET_EMERALD_NIGHT;
        if (PRESET_WARM_ESPRESSO.equals(s)) return PRESET_WARM_ESPRESSO;
        if (PRESET_ROYAL_INDIGO.equals(s)) return PRESET_ROYAL_INDIGO;
        if (PRESET_CYBER_VIOLET.equals(s)) return PRESET_CYBER_VIOLET;
        if (PRESET_CHERRY_VELVET.equals(s)) return PRESET_CHERRY_VELVET;
        if (PRESET_DEEP_TEAL.equals(s)) return PRESET_DEEP_TEAL;
        if (PRESET_CUSTOM_HEX.equals(s)) return PRESET_CUSTOM_HEX;
        return PRESET_AMOLED_BLACK;
    }

    /** Returns stored custom backdrop hex (defaults to {@code #000000}). */
    public static String getCustomBackdropHex() {
        String raw = LocketPatchesSettings.getExtraString(LocketComposeThemeEngine.PREF_CUSTOM_BACKDROP_HEX, "#000000");
        String valid = LocketAccentColorEngine.normalizeValidHexOrNull(raw);
        return valid != null ? valid : "#000000";
    }

    /** Persists a validated custom {@code #RRGGBB} backdrop color and refreshes the live theme cache. */
    public static void setCustomBackdropHex(android.content.Context context, String rawHex) {
        String valid = LocketAccentColorEngine.normalizeValidHexOrNull(rawHex);
        if (valid == null) {
            valid = "#000000";
        }
        LocketPatchesSettings.setExtraString(context, LocketComposeThemeEngine.PREF_CUSTOM_BACKDROP_HEX, valid);
        LocketComposeThemeEngine.invalidateCache();
    }

    /** Returns the opaque RGB color int (0xFFRRGGBB) for [presetId] or a direct {@code #RRGGBB} hex. */
    public static int resolveOpaqueColor(String presetId) {
        String directHex = LocketAccentColorEngine.normalizeValidHexOrNull(presetId);
        if (directHex != null) {
            return LocketAccentColorEngine.parseHexArgb(directHex, 0xFF000000);
        }
        String id = normalizePreset(presetId);
        if (PRESET_MIDNIGHT_NAVY.equals(id)) return 0xFF070D19;
        if (PRESET_OBSIDIAN_GRAY.equals(id)) return 0xFF111216;
        if (PRESET_ROSE_NOIR.equals(id)) return 0xFF170910;
        if (PRESET_EMERALD_NIGHT.equals(id)) return 0xFF07140E;
        if (PRESET_WARM_ESPRESSO.equals(id)) return 0xFF160F0A;
        if (PRESET_ROYAL_INDIGO.equals(id)) return 0xFF0E0A1D;
        if (PRESET_CYBER_VIOLET.equals(id)) return 0xFF120822;
        if (PRESET_CHERRY_VELVET.equals(id)) return 0xFF1A080D;
        if (PRESET_DEEP_TEAL.equals(id)) return 0xFF061518;
        if (PRESET_CUSTOM_HEX.equals(id)) {
            return LocketAccentColorEngine.parseHexArgb(getCustomBackdropHex(), 0xFF000000);
        }
        return 0xFF000000;
    }

    /** Returns lowercase {@code #rrggbb} matching {@code BackdropColorModule.toHex(int)}. */
    public static String formatHexRgb(int argb) {
        return String.format(Locale.US, "#%06x", argb & 0x00FFFFFF);
    }

    /** Returns the currently configured hex color string. */
    public static String getActiveHexColor() {
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_THEME_PRESET);
        return formatHexRgb(resolveOpaqueColor(preset));
    }

    /**
     * Hooked at instruction 0 of {@code BackdropColorModule.getBackdropColor(String, Promise)}.
     * Resolves {@code promise} immediately with the active theme hex and returns {@code true}
     * to short-circuit Glide decoding; returns {@code false} to run stock extraction.
     */
    public static boolean tryResolveOverrideBackdrop(Object promise) {
        if (promise == null || !isThemeActive()) {
            return false;
        }
        try {
            Method resolve = resolveMethod;
            if (resolve == null) {
                Class<?> promiseClass = AuroraReflectCache.findClass(
                        promise.getClass().getClassLoader(),
                        "com.facebook.react.bridge.Promise"
                );
                if (promiseClass == null) {
                    return false;
                }
                resolve = AuroraReflectCache.findPublicMethod(promiseClass, "resolve", Object.class);
                if (resolve == null) {
                    return false;
                }
                resolveMethod = resolve;
            }
            String hex = getActiveHexColor();
            resolve.invoke(promise, hex);
            if (LocketPatchesLogger.isDetailed()) {
                LocketPatchesLogger.debug("BackdropTheme", "Resolved backdrop override -> " + hex);
            }
            return true;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("BackdropTheme", "Backdrop override failed: " + t.getMessage());
            return false;
        }
    }

    /**
     * Hooked at instruction 0 of {@code ChromeRampViewManager.setColor} and
     * {@code ColorFillViewManager.setColor}. Tracks the attached view with its stock color so
     * toggling AMOLED Backdrop or switching presets live immediately repaints visible surfaces.
     */
    public static Integer overrideColorInt(View view, Integer stockColor) {
        if (view != null && stockColor != null) {
            synchronized (TRACKED_VIEWS) {
                TRACKED_VIEWS.put(view, stockColor);
            }
        }
        return overrideColorInt(stockColor);
    }

    /**
     * Preserves the incoming alpha channel while replacing RGB channels with the active dark theme.
     */
    public static Integer overrideColorInt(Integer stockColor) {
        if (stockColor == null || !isThemeActive()) {
            return stockColor;
        }
        int original = stockColor.intValue();
        int alpha = original & 0xFF000000;
        String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_THEME_PRESET);
        int themeRgb = resolveOpaqueColor(preset) & 0x00FFFFFF;
        return Integer.valueOf(alpha | themeRgb);
    }

    /** Repaints all live tracked {@code ChromeRamp} / {@code ColorFill} views and Native Compose surfaces. */
    public static void refreshAttachedViews() {
        LocketComposeThemeEngine.invalidateCache();
        final List<Map.Entry<View, Integer>> snapshot;
        synchronized (TRACKED_VIEWS) {
            if (TRACKED_VIEWS.isEmpty()) {
                LocketComposeThemeEngine.refreshLiveHostUi(null);
                return;
            }
            snapshot = new ArrayList<>(TRACKED_VIEWS.entrySet());
        }
        Runnable task = () -> {
            for (Map.Entry<View, Integer> entry : snapshot) {
                View view = entry.getKey();
                Integer stockColor = entry.getValue();
                if (view == null || stockColor == null) {
                    continue;
                }
                Integer effective = overrideColorInt(stockColor);
                if (effective == null) {
                    continue;
                }
                applyColorToView(view, effective);
                view.invalidate();
            }
        };
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                task.run();
            } else {
                new Handler(Looper.getMainLooper()).post(task);
            }
        } catch (Throwable ignored) {
            // Pure-JVM unit tests without Android Looper.
        }
    }

    private static ColorSetterEntry resolveColorSetter(Class<?> cls) {
        ColorSetterEntry cached = COLOR_SETTER_CACHE.get(cls);
        if (cached != null) {
            return cached;
        }
        ColorSetterEntry resolved = ColorSetterEntry.FALLBACK;
        try {
            resolved = new ColorSetterEntry(cls.getMethod("setColor", Integer.class), false);
        } catch (Throwable ignored) {
            try {
                resolved = new ColorSetterEntry(cls.getMethod("setColor", int.class), true);
            } catch (Throwable ignored2) {
            }
        }
        ColorSetterEntry prev = COLOR_SETTER_CACHE.putIfAbsent(cls, resolved);
        return prev != null ? prev : resolved;
    }

    private static void applyColorToView(View view, Integer color) {
        ColorSetterEntry entry = resolveColorSetter(view.getClass());
        if (entry.method != null) {
            try {
                entry.method.invoke(view, entry.primitiveInt ? (Object) color.intValue() : color);
                return;
            } catch (Throwable ignored) {
            }
        }
        try {
            view.setBackgroundColor(color.intValue());
        } catch (Throwable ignored) {
        }
    }
}
