/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCinemaFxEngine.java
// Java / Android API 26+ / Optical Film Physics Engine: CineStill 800T Red Halation, Light Leak & RGB Chromatic Aberration

package app.zaxor.extension.locket;

import android.graphics.Bitmap;

/**
 * Pure non-root optical film-physics shader operating on ARGB pixel arrays inside
 * {@link LocketPhotoProcessor} so outgoing Locket photos carry authentic analog quirks visible
 * on both iOS and Android receivers:
 * <ul>
 *   <li><b>CineStill 800T Red Halation</b>: glowing fiery-crimson halo around bright night highlights</li>
 *   <li><b>Vintage Warm Light Leak</b>: organic amber/crimson analog film-door edge bleed</li>
 *   <li><b>RGB Chromatic Aberration</b>: horizontal red/blue optical prism dispersion toward frame edges</li>
 *   <li><b>CineStill Full Pack</b>: combined halation + subtle light leak + prism fringe</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class LocketCinemaFxEngine {

    public static final String FX_OFF = "off";
    public static final String FX_HALATION_800T = "halation_800t";
    public static final String FX_LIGHT_LEAK_WARM = "light_leak_warm";
    public static final String FX_RGB_PRISM = "rgb_prism";
    public static final String FX_CINESTILL_PACK = "cinestill_pack";
    public static final String FX_SNOWFALL = "snowfall";

    private LocketCinemaFxEngine() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.CINEMA_FILM_FX)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CINEMA_FILM_FX);
    }

    public static Bitmap applyCinemaFxIfEnabled(Bitmap source) {
        if (source == null || source.isRecycled() || !isFeatureActive()) {
            return source;
        }
        String preset = normalizePreset(LocketPatchesSettings.getOptionString(LocketPatchOption.CINEMA_FX_PRESET));
        if (FX_OFF.equals(preset)) {
            return source;
        }
        int intensityPct = clampIntensity(LocketPatchesSettings.getOptionInt(LocketPatchOption.CINEMA_FX_INTENSITY_PCT));
        return applyEffect(source, preset, intensityPct);
    }

    public static Bitmap applyEffect(Bitmap src, String presetRaw, int intensityPct) {
        String preset = normalizePreset(presetRaw);
        if (src == null || src.isRecycled() || FX_OFF.equals(preset)) {
            return src;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= 8 || h <= 8) {
            return src;
        }
        float strength = clampIntensity(intensityPct) / 100.0f;
        boolean hardwareSrc = android.os.Build.VERSION.SDK_INT >= 26 && src.getConfig() == Bitmap.Config.HARDWARE;
        Bitmap out = (!hardwareSrc && src.isMutable()) ? src : src.copy(Bitmap.Config.ARGB_8888, true);
        if (out == null) {
            return src;
        }
        try {
            int[] px = new int[w * h];
            out.getPixels(px, 0, w, 0, 0, w, h);

            boolean doHalation = FX_HALATION_800T.equals(preset) || FX_CINESTILL_PACK.equals(preset);
            boolean doLeak = FX_LIGHT_LEAK_WARM.equals(preset) || FX_CINESTILL_PACK.equals(preset);
            boolean doPrism = FX_RGB_PRISM.equals(preset) || FX_CINESTILL_PACK.equals(preset);

            if (doPrism) {
                applyChromaticAberration(px, w, h, strength * (FX_CINESTILL_PACK.equals(preset) ? 0.55f : 1.0f));
            }
            if (doHalation) {
                applyRedHalation(px, w, h, strength);
            }
            if (doLeak) {
                applyWarmLightLeak(px, w, h, strength * (FX_CINESTILL_PACK.equals(preset) ? 0.65f : 1.0f));
            }
            if (FX_SNOWFALL.equals(preset)) {
                applyWinterSnowfall(px, w, h, strength);
            }

            out.setPixels(px, 0, w, 0, 0, w, h);
            return out;
        } catch (Throwable t) {
            if (out != src && !out.isRecycled()) {
                out.recycle();
            }
            LocketPatchesLogger.warn("CinemaFx", "Effect skipped on memory/pixel error: " + t.getMessage());
            return src;
        }
    }

    private static void applyRedHalation(int[] px, int w, int h, float strength) {
        // Downsample specular highlights 4x for fast O(N) crimson box-blur bloom.
        int ds = 4;
        int dw = Math.max(1, w / ds);
        int dh = Math.max(1, h / ds);
        float[] mask = new float[dw * dh];
        for (int dy = 0; dy < dh; dy++) {
            int sy = Math.min(h - 1, dy * ds);
            for (int dx = 0; dx < dw; dx++) {
                int sx = Math.min(w - 1, dx * ds);
                int c = px[sy * w + sx];
                int r = (c >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = c & 0xFF;
                int luma = (r * 77 + g * 150 + b * 29) >> 8;
                if (luma > 212) {
                    mask[dy * dw + dx] = (luma - 212) / 43.0f;
                }
            }
        }
        // Two-pass separable box blur radius=5 on downsampled grid (~20px full-res halo)
        float[] tmp = new float[dw * dh];
        int rad = Math.max(2, Math.min(6, dw / 48));
        for (int y = 0; y < dh; y++) {
            int row = y * dw;
            for (int x = 0; x < dw; x++) {
                float sum = 0f;
                int cnt = 0;
                for (int k = -rad; k <= rad; k++) {
                    int nx = x + k;
                    if (nx >= 0 && nx < dw) {
                        sum += mask[row + nx];
                        cnt++;
                    }
                }
                tmp[row + x] = sum / Math.max(1, cnt);
            }
        }
        for (int x = 0; x < dw; x++) {
            for (int y = 0; y < dh; y++) {
                float sum = 0f;
                int cnt = 0;
                for (int k = -rad; k <= rad; k++) {
                    int ny = y + k;
                    if (ny >= 0 && ny < dh) {
                        sum += tmp[ny * dw + x];
                        cnt++;
                    }
                }
                mask[y * dw + x] = sum / Math.max(1, cnt);
            }
        }
        float gainR = 135f * strength;
        float gainG = 28f * strength;
        float gainB = 10f * strength;
        for (int y = 0; y < h; y++) {
            int dy = Math.min(dh - 1, y / ds);
            int row = y * w;
            int dRow = dy * dw;
            for (int x = 0; x < w; x++) {
                float hVal = mask[dRow + Math.min(dw - 1, x / ds)];
                if (hVal > 0.01f) {
                    int c = px[row + x];
                    int r = Math.min(255, ((c >> 16) & 0xFF) + Math.round(hVal * gainR));
                    int g = Math.min(255, ((c >> 8) & 0xFF) + Math.round(hVal * gainG));
                    int b = Math.min(255, (c & 0xFF) + Math.round(hVal * gainB));
                    px[row + x] = (c & 0xFF000000) | (r << 16) | (g << 8) | b;
                }
            }
        }
    }

    private static void applyWarmLightLeak(int[] px, int w, int h, float strength) {
        // Soft analog film-door leak from left-top & bottom-right corners (screen blend)
        for (int y = 0; y < h; y++) {
            float ny = (float) y / (float) h;
            int row = y * w;
            for (int x = 0; x < w; x++) {
                float nx = (float) x / (float) w;
                float leftBeam = Math.max(0f, 1f - nx * 3.1f) * (0.45f + 0.55f * (float) Math.sin(ny * Math.PI));
                float rightGlow = Math.max(0f, 1f - (float) Math.hypot((1f - nx) * 2.1f, (1f - ny) * 1.9f));
                float leak = Math.min(1f, (leftBeam * 0.65f + rightGlow * 0.55f) * strength);
                if (leak > 0.01f) {
                    int c = px[row + x];
                    int r = (c >> 16) & 0xFF;
                    int g = (c >> 8) & 0xFF;
                    int b = c & 0xFF;
                    // Screen-blend fiery orange/amber leak (#FF5E1A)
                    int nr = Math.min(255, r + Math.round((255 - r) * leak * 0.88f));
                    int ng = Math.min(255, g + Math.round((210 - g * 0.7f) * leak * 0.36f));
                    int nb = Math.min(255, b + Math.round(28f * leak));
                    px[row + x] = (c & 0xFF000000) | (nr << 16) | (ng << 8) | nb;
                }
            }
        }
    }

    private static void applyChromaticAberration(int[] px, int w, int h, float strength) {
        int maxShift = Math.max(2, Math.round(w * 0.0055f * strength));
        int[] src = px.clone();
        float halfW = w * 0.5f;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            for (int x = 0; x < w; x++) {
                float edgeFactor = Math.abs(x - halfW) / Math.max(1f, halfW);
                int shift = Math.round(maxShift * edgeFactor);
                if (shift <= 0) continue;
                int rx = Math.min(w - 1, x + shift);
                int bx = Math.max(0, x - shift);
                int c = src[row + x];
                int r = (src[row + rx] >> 16) & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = src[row + bx] & 0xFF;
                px[row + x] = (c & 0xFF000000) | (r << 16) | (g << 8) | b;
            }
        }
    }

    // =========================================================================
    // Pure-JVM normalization helpers (unit-tested without Android runtime)
    // =========================================================================

    private static void applyWinterSnowfall(int[] px, int w, int h, float strength) {
        // Cool winter tint + deterministic soft radial snowflakes (zero allocations per flake)
        for (int i = 0; i < px.length; i++) {
            int c = px[i];
            int r = (c >> 16) & 0xFF;
            int g = (c >> 8) & 0xFF;
            int b = c & 0xFF;
            int nr = Math.max(0, Math.round(r * (1f - 0.06f * strength)));
            int ng = Math.min(255, Math.round(g * (1f + 0.02f * strength)));
            int nb = Math.min(255, Math.round(b + (255 - b) * (0.09f * strength)));
            px[i] = (c & 0xFF000000) | (nr << 16) | (ng << 8) | nb;
        }
        int flakeCount = Math.max(24, Math.min(90, Math.round(55 * strength)));
        int seed = 0x5A7831;
        for (int f = 0; f < flakeCount; f++) {
            seed = seed * 1664525 + 1013904223;
            int cx = Math.abs(seed) % w;
            seed = seed * 1664525 + 1013904223;
            int cy = Math.abs(seed) % h;
            seed = seed * 1664525 + 1013904223;
            int radius = Math.max(2, Math.round((w * 0.003f) + (Math.abs(seed) % Math.max(2, Math.round(w * 0.008f)))));
            int r2 = radius * radius;
            int y0 = Math.max(0, cy - radius);
            int y1 = Math.min(h - 1, cy + radius);
            int x0 = Math.max(0, cx - radius);
            int x1 = Math.min(w - 1, cx + radius);
            for (int y = y0; y <= y1; y++) {
                int dy = y - cy;
                int row = y * w;
                for (int x = x0; x <= x1; x++) {
                    int dx = x - cx;
                    int d2 = dx * dx + dy * dy;
                    if (d2 <= r2) {
                        float falloff = 1.0f - (d2 / (float) Math.max(1, r2));
                        float alpha = falloff * falloff * (0.75f * strength);
                        int c = px[row + x];
                        int r = (c >> 16) & 0xFF;
                        int g = (c >> 8) & 0xFF;
                        int b = c & 0xFF;
                        int nr = Math.min(255, r + Math.round((255 - r) * alpha));
                        int ng = Math.min(255, g + Math.round((255 - g) * alpha));
                        int nb = Math.min(255, b + Math.round((255 - b) * alpha));
                        px[row + x] = (c & 0xFF000000) | (nr << 16) | (ng << 8) | nb;
                    }
                }
            }
        }
    }

    public static String normalizePreset(String raw) {
        if (FX_HALATION_800T.equals(raw) || FX_LIGHT_LEAK_WARM.equals(raw)
                || FX_RGB_PRISM.equals(raw) || FX_CINESTILL_PACK.equals(raw)
                || FX_SNOWFALL.equals(raw)) {
            return raw;
        }
        return FX_OFF;
    }

    public static int clampIntensity(int pct) {
        return Math.max(20, Math.min(100, pct));
    }
}
