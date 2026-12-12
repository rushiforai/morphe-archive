/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketComposeThemeEngine.java
// Java / Android API 26+ / Zero-allocation Jetpack Compose Live Theme, Surface & Gold Accent Engine for Locket 2.2.3+

package app.zaxor.extension.locket;

import android.app.Activity;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.util.Locale;

/**
 * Clean-room Jetpack Compose live appearance engine for Locket Native 2.2.3+ (Kotlin/Compose).
 *
 * <p>Structurally hooked into Compose's {@code AndroidPaint.setColor-8_81llA(J)V} and
 * {@code AndroidTextPaint.setColor-8_81llA(J)V} (zero hardcoded R8 names) so users can customize:
 * <ul>
 *   <li>AMOLED Pure Black (#000000), 10 curated dark backdrops, or any custom {@code #RRGGBB} hex.</li>
 *   <li>Card / sheet / chat-bubble elevation style (Auto, Flat OLED, Accent Tinted, Frosted Glass, High Contrast).</li>
 *   <li>Locket Gold &amp; brand accent color (12 curated swatches or any custom {@code #RRGGBB} hex)
 *       across buttons, badges, rings, icons, and text with WCAG-safe text readability.</li>
 *   <li>Android 12+ (API 31+) window background blur when {@link LocketPatchFeature#BACKGROUND_BLUR} is active.</li>
 * </ul>
 *
 * <p>All hot-path reads use volatile primitives refreshed only on settings mutations (zero per-frame
 * allocations, zero SharedPreferences I/O on the UI draw thread).
 */
@SuppressWarnings("unused")
public final class LocketComposeThemeEngine {

    public static final String SURFACE_AUTO = "auto";
    public static final String SURFACE_FLAT_OLED = "flat_oled";
    public static final String SURFACE_ACCENT_TINTED = "accent_tinted";
    public static final String SURFACE_FROSTED_GLASS = "frosted_glass";
    public static final String SURFACE_HIGH_CONTRAST = "high_contrast";

    public static final String PREF_CUSTOM_BACKDROP_HEX = "lp_custom_backdrop_hex";
    private static final int DEFAULT_WINDOW_BG = 0xFF060505;

    private static volatile boolean cacheDirty = true;
    private static volatile boolean cachedPaused;
    private static volatile boolean cachedThemeActive;
    private static volatile int cachedBackdropArgb = 0xFF000000;
    private static volatile String cachedSurfaceStyle = SURFACE_AUTO;
    private static volatile boolean cachedAccentActive;
    private static volatile int cachedAccentArgb = LocketTheme.COLOR_GOLD;
    private static volatile int cachedAccentGlowArgb = LocketTheme.COLOR_GOLD;
    private static volatile boolean cachedBlurActive;

    private LocketComposeThemeEngine() {
    }

    /** Marks the hot-path style cache dirty so the next Compose draw picks up new preferences immediately. */
    public static void invalidateCache() {
        cacheDirty = true;
    }

    private static void ensureCache() {
        if (!cacheDirty) {
            return;
        }
        boolean paused = LocketPatchesSettings.isPaused();
        cachedPaused = paused;
        if (paused) {
            cachedThemeActive = false;
            cachedAccentActive = false;
            cachedBlurActive = false;
            cacheDirty = false;
            return;
        }
        boolean themeActive = LocketBackdropTheme.isThemeActive();
        cachedThemeActive = themeActive;
        if (themeActive) {
            String preset = LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_THEME_PRESET);
            cachedBackdropArgb = LocketBackdropTheme.resolveOpaqueColor(preset);
            cachedSurfaceStyle = normalizeSurfaceStyle(
                    LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_SURFACE_STYLE));
        }
        boolean accentActive = LocketAccentColorEngine.isCustomAccentActive();
        cachedAccentActive = accentActive;
        if (accentActive) {
            String hex = LocketAccentColorEngine.getActiveHex();
            int raw = LocketAccentColorEngine.parseHexArgb(hex, LocketTheme.COLOR_GOLD);
            cachedAccentArgb = raw;
            cachedAccentGlowArgb = LocketAccentColorEngine.getActiveAccentArgb();
        }
        cachedBlurActive = LocketPatchesSettings.isApplied(LocketPatchFeature.BACKGROUND_BLUR)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BACKGROUND_BLUR);
        cacheDirty = false;
    }

    public static String normalizeSurfaceStyle(String raw) {
        if (raw == null) {
            return SURFACE_AUTO;
        }
        String s = raw.trim().toLowerCase(Locale.US);
        if (SURFACE_FLAT_OLED.equals(s)) return SURFACE_FLAT_OLED;
        if (SURFACE_ACCENT_TINTED.equals(s)) return SURFACE_ACCENT_TINTED;
        if (SURFACE_FROSTED_GLASS.equals(s)) return SURFACE_FROSTED_GLASS;
        if (SURFACE_HIGH_CONTRAST.equals(s)) return SURFACE_HIGH_CONTRAST;
        return SURFACE_AUTO;
    }

    /**
     * Hooked directly in place of {@code Paint.setColor(int)} inside Jetpack Compose's
     * {@code AndroidPaint.setColor-8_81llA(J)V} and {@code AndroidTextPaint.setColor-8_81llA(J)V}.
     */
    public static void applyPaintColor(Paint paint, int stockArgb) {
        if (paint == null) {
            return;
        }
        ensureCache();
        if (cachedPaused || (!cachedThemeActive && !cachedAccentActive)) {
            paint.setColor(stockArgb);
            return;
        }
        boolean isText = paint instanceof TextPaint;
        int remapped = remapColor(
                stockArgb,
                isText,
                cachedThemeActive,
                cachedBackdropArgb,
                cachedSurfaceStyle,
                cachedAccentActive,
                cachedAccentArgb,
                cachedAccentGlowArgb
        );
        paint.setColor(remapped);
    }

    /**
     * Pure-JVM deterministic Compose color remapper. Preserves the original alpha channel and
     * never touches light body text or photographic content.
     */
    public static int remapColor(
            int stockArgb,
            boolean isTextPaint,
            boolean themeActive,
            int backdropArgb,
            String surfaceStyle,
            boolean accentActive,
            int accentArgb,
            int accentGlowArgb
    ) {
        int alpha = stockArgb & 0xFF000000;
        if (alpha == 0) {
            return stockArgb;
        }
        int rgb = stockArgb & 0x00FFFFFF;

        // 1. Custom Gold & Brand Accent remapping (surfaces, rings, buttons, icons & gold text).
        if (accentActive) {
            if (isLocketGoldPrimaryRgb(rgb)) {
                int target = isTextPaint ? accentGlowArgb : accentArgb;
                return alpha | (target & 0x00FFFFFF);
            }
            if (!isTextPaint && isLocketGoldDarkContainerRgb(rgb)) {
                int tinted = LocketAccentColorEngine.lerpColor(
                        themeActive ? backdropArgb : DEFAULT_WINDOW_BG,
                        accentGlowArgb,
                        0.22f
                );
                return alpha | (tinted & 0x00FFFFFF);
            }
        }

        // Never darken Compose text paints during dark backdrop remapping.
        if (isTextPaint || !themeActive) {
            return stockArgb;
        }

        // 2. Base near-black Locket surfaces (#060505, #0A0A0A, #111111..#191919, #1A1200).
        if (isBaseDarkSurfaceRgb(rgb)) {
            return alpha | (backdropArgb & 0x00FFFFFF);
        }

        // 3. Elevated dark cards, sheets, pills, navigation bars & chat bubbles (#1C1B1F..#454545).
        if (isElevatedDarkSurfaceRgb(rgb)) {
            int elevated = computeElevatedSurfaceRgb(
                    backdropArgb,
                    normalizeSurfaceStyle(surfaceStyle),
                    accentActive,
                    accentGlowArgb,
                    rgb
            );
            return alpha | (elevated & 0x00FFFFFF);
        }

        return stockArgb;
    }

    /** Matches Locket's signature Gold accent colors (#FFB703, #FFB800, #EAA900, #FFD25F, #FFD871, #FEC84B). */
    public static boolean isLocketGoldPrimaryRgb(int rgb) {
        switch (rgb) {
            case 0xFFB703:
            case 0xFFB800:
            case 0xEAA900:
            case 0xFFD25F:
            case 0xFFD871:
            case 0xFEC84B:
            case 0xFFC700:
            case 0xFFAA00:
            case 0xF5B800:
            case 0xFFBA00:
            case 0xFFE812:
            case 0xFFCC00:
                return true;
            default:
                break;
        }
        int r = (rgb >>> 16) & 0xFF;
        int g = (rgb >>> 8) & 0xFF;
        int b = rgb & 0xFF;
        return r >= 0xE6 && g >= 0xA0 && g <= 0xE0 && b <= 0x7A && (r - b) >= 0x78;
    }

    /** Matches Locket's dark gold tinted containers (#382904, #50421D). */
    public static boolean isLocketGoldDarkContainerRgb(int rgb) {
        return rgb == 0x382904 || rgb == 0x50421D;
    }

    /** Matches Locket's base canvas/background dark surfaces (#060505..#191919, #1A1200). */
    public static boolean isBaseDarkSurfaceRgb(int rgb) {
        switch (rgb) {
            case 0x060505:
            case 0x0A0A0A:
            case 0x0E0E0E:
            case 0x0F0F0F:
            case 0x111111:
            case 0x121212:
            case 0x141414:
            case 0x161616:
            case 0x181818:
            case 0x191919:
            case 0x1A1200:
                return true;
            default:
                break;
        }
        if (rgb == 0x000000) {
            return true;
        }
        int r = (rgb >>> 16) & 0xFF;
        int g = (rgb >>> 8) & 0xFF;
        int b = rgb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return max <= 0x19 && (max - min) <= 6;
    }

    /** Matches Locket's dark grey cards, buttons, sheets & chat bubbles (#1C1B1F..#454545). */
    public static boolean isElevatedDarkSurfaceRgb(int rgb) {
        switch (rgb) {
            case 0x1C1B1F:
            case 0x1C1C1E:
            case 0x1D1D1D:
            case 0x1F1E1E:
            case 0x1F1E24:
            case 0x242326:
            case 0x242424:
            case 0x28262E:
            case 0x2C2C2E:
            case 0x333333:
            case 0x3B3B3B:
            case 0x454545:
                return true;
            default:
                break;
        }
        int r = (rgb >>> 16) & 0xFF;
        int g = (rgb >>> 8) & 0xFF;
        int b = rgb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        return max >= 0x1A && max <= 0x3C && (max - min) <= 8;
    }

    /** Computes elevated card/bubble RGB from the chosen backdrop, surface style & optional accent tint. */
    public static int computeElevatedSurfaceRgb(
            int backdropArgb,
            String surfaceStyle,
            boolean accentActive,
            int accentGlowArgb,
            int stockRgb
    ) {
        int stockLum = ((stockRgb >>> 16) & 0xFF);
        boolean highTier = stockLum >= 0x2E;
        int base = backdropArgb | 0xFF000000;
        if (SURFACE_FLAT_OLED.equals(surfaceStyle)) {
            return LocketAccentColorEngine.lerpColor(base, 0xFFFFFFFF, highTier ? 0.08f : 0.04f) & 0x00FFFFFF;
        }
        if (SURFACE_ACCENT_TINTED.equals(surfaceStyle)) {
            int accent = accentActive ? accentGlowArgb : LocketTheme.COLOR_GOLD;
            return LocketAccentColorEngine.lerpColor(base, accent, highTier ? 0.22f : 0.14f) & 0x00FFFFFF;
        }
        if (SURFACE_FROSTED_GLASS.equals(surfaceStyle)) {
            return LocketAccentColorEngine.lerpColor(base, 0xFFD8E4FF, highTier ? 0.19f : 0.12f) & 0x00FFFFFF;
        }
        if (SURFACE_HIGH_CONTRAST.equals(surfaceStyle)) {
            return LocketAccentColorEngine.lerpColor(base, 0xFFFFFFFF, highTier ? 0.24f : 0.16f) & 0x00FFFFFF;
        }
        // SURFACE_AUTO: clean harmonious tonal elevation over the active backdrop.
        return LocketAccentColorEngine.lerpColor(base, 0xFFFFFFFF, highTier ? 0.16f : 0.09f) & 0x00FFFFFF;
    }

    /** Applies the active backdrop color & Android 12+ blur cleanly to the host Activity window. */
    public static void applyToActivityWindow(Activity activity) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        ensureCache();
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            int bgColor = cachedThemeActive ? cachedBackdropArgb : DEFAULT_WINDOW_BG;
            window.setBackgroundDrawable(new ColorDrawable(bgColor));
            window.setNavigationBarColor(bgColor);
            if (Build.VERSION.SDK_INT >= 31) {
                Api31BlurHelper.applyWindowBlur(window, cachedBlurActive && !cachedPaused);
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("ComposeTheme", "Window theme apply failed: " + t.getMessage());
        }
    }

    /** Immediately refreshes the host Activity window and forces Compose views to repaint live. */
    public static void refreshLiveHostUi(Activity activity) {
        invalidateCache();
        final Activity target = activity != null ? activity : LocketPatchesEntry.getCurrentActivity();
        if (target == null || target.isFinishing()) {
            return;
        }
        Runnable task = () -> {
            applyToActivityWindow(target);
            try {
                Window window = target.getWindow();
                if (window != null) {
                    invalidateTree(window.getDecorView());
                }
            } catch (Throwable ignored) {
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            new Handler(Looper.getMainLooper()).post(task);
        }
    }

    private static void invalidateTree(View view) {
        if (view == null) {
            return;
        }
        view.invalidate();
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                invalidateTree(vg.getChildAt(i));
            }
        }
    }

    /** Outlined API 31+ helper for AnimalSniffer API 26 verification. */
    private static final class Api31BlurHelper {
        private Api31BlurHelper() {
        }

        static void applyWindowBlur(Window window, boolean enable) {
            try {
                if (enable) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    window.setBackgroundBlurRadius(32);
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                    window.setBackgroundBlurRadius(0);
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
