/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shopee;

import java.util.Locale;

/**
 * Pure Java colour policy for the Shopee dark / AMOLED runtime theme.
 *
 * <p>Kept free of Android imports so the mapping rules can be unit tested on the JVM.</p>
 */
public final class ShopeeThemeColors {
    public static final int MODE_OFF = 0;
    public static final int MODE_DARK = 1;
    public static final int MODE_AMOLED = 2;

    public static final String PREF_NAME = "morphe_shopee_theme";
    public static final String KEY_MODE = "mode";
    public static final String MODE_KEY_OFF = "off";
    public static final String MODE_KEY_DARK = "dark";
    public static final String MODE_KEY_AMOLED = "amoled";

    public static final int DARK_SURFACE = 0xFF121212;
    public static final int DARK_SURFACE_MID = 0xFF181818;
    public static final int DARK_SURFACE_RAISED = 0xFF1E1E1E;
    public static final int AMOLED_SURFACE = 0xFF000000;
    public static final int AMOLED_SURFACE_MID = 0xFF000000;
    public static final int AMOLED_SURFACE_RAISED = 0xFF000000;

    public static final int DARK_TEXT = 0xFFEBEBEB;
    public static final int MUTED_TEXT = 0xFFA9A9A9;

    private static final int MIN_ALPHA_BACKGROUND = 32;
    private static final int MIN_ALPHA_TEXT = 16;
    private static final int LIGHT_BACKGROUND_LUMINANCE = 160;
    private static final int NEUTRAL_CHROMA_BACKGROUND = 24;
    private static final int NEUTRAL_CHROMA_TEXT = 32;
    private static final int DARK_TEXT_LUMINANCE = 140;
    private static final int LOW_COLOR_TEXT_LUMINANCE = 110;

    private ShopeeThemeColors() {
    }

    public static int normalizeMode(int mode) {
        if (mode == MODE_OFF || mode == MODE_AMOLED) {
            return mode;
        }
        return MODE_DARK;
    }

    public static boolean isActive(int mode) {
        return mode == MODE_DARK || mode == MODE_AMOLED;
    }

    public static int parseMode(String raw) {
        if (raw == null) {
            return MODE_DARK;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (MODE_KEY_OFF.equals(value)) {
            return MODE_OFF;
        }
        if (MODE_KEY_AMOLED.equals(value)) {
            return MODE_AMOLED;
        }
        if (MODE_KEY_DARK.equals(value)) {
            return MODE_DARK;
        }
        return MODE_DARK;
    }

    public static String modeKey(int mode) {
        if (mode == MODE_OFF) {
            return MODE_KEY_OFF;
        }
        if (mode == MODE_AMOLED) {
            return MODE_KEY_AMOLED;
        }
        return MODE_KEY_DARK;
    }

    public static int surfaceColor(int mode) {
        return mode == MODE_AMOLED ? AMOLED_SURFACE : DARK_SURFACE;
    }

    public static int raisedSurfaceColor(int mode) {
        return mode == MODE_AMOLED ? AMOLED_SURFACE_RAISED : DARK_SURFACE_RAISED;
    }

    /**
     * Maps a view background colour to the active dark palette.
     *
     * <p>Transparent and coloured accent backgrounds are preserved; light neutral surfaces become
     * dark surfaces while light tinted surfaces keep their hue at a dark value.</p>
     */
    public static int mapBackgroundColor(int argb, int mode) {
        if (!isActive(mode)) {
            return argb;
        }
        int alpha = argb >>> 24;
        if (alpha < MIN_ALPHA_BACKGROUND) {
            return argb;
        }

        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int lum = luminance(r, g, b);

        if (lum < LIGHT_BACKGROUND_LUMINANCE) {
            if (mode == MODE_AMOLED && max <= 40) {
                return alpha << 24;
            }
            return argb;
        }

        int chroma = max - min;
        if (chroma <= NEUTRAL_CHROMA_BACKGROUND) {
            int mapped;
            if (lum >= 250) {
                mapped = mode == MODE_AMOLED ? AMOLED_SURFACE_RAISED : DARK_SURFACE_RAISED;
            } else if (lum >= 235) {
                mapped = mode == MODE_AMOLED ? AMOLED_SURFACE_MID : DARK_SURFACE_MID;
            } else {
                mapped = mode == MODE_AMOLED ? AMOLED_SURFACE : DARK_SURFACE;
            }
            return (alpha << 24) | (mapped & 0x00FFFFFF);
        }

        float[] hsv = rgbToHsv(r, g, b);
        // Stay above the AMOLED true-black cutoff (max channel <= 40) so repeated passes keep the tint.
        float value = mode == MODE_AMOLED ? 0.17f : 0.16f;
        float saturation = Math.max(0.25f, Math.min(0.55f, hsv[1]));
        int[] rgb = hsvToRgb(hsv[0], saturation, value);
        return (alpha << 24) | (rgb[0] << 16) | (rgb[1] << 8) | rgb[2];
    }

    /**
     * Maps a text colour so it stays legible on the themed dark surface.
     *
     * <p>Dark neutral text becomes light grey, already-light text is kept, and very dark accent
     * colours are brightened while preserving their hue.</p>
     */
    public static int mapTextColor(int argb, int mode) {
        if (!isActive(mode)) {
            return argb;
        }
        int alpha = argb >>> 24;
        if (alpha < MIN_ALPHA_TEXT) {
            return argb;
        }

        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int chroma = max - min;
        int lum = luminance(r, g, b);

        if (chroma <= NEUTRAL_CHROMA_TEXT) {
            if (lum <= DARK_TEXT_LUMINANCE) {
                int target = 150 + ((DARK_TEXT_LUMINANCE - lum) * 85) / DARK_TEXT_LUMINANCE;
                if (mode == MODE_AMOLED) {
                    target = Math.min(255, target + 8);
                }
                return (alpha << 24) | (target * 0x010101);
            }
            return argb;
        }

        if (lum < LOW_COLOR_TEXT_LUMINANCE) {
            float[] hsv = rgbToHsv(r, g, b);
            hsv[1] = Math.min(hsv[1], 0.70f);
            hsv[2] = Math.max(hsv[2], 0.85f);
            int[] rgb = hsvToRgb(hsv[0], hsv[1], hsv[2]);
            return (alpha << 24) | (rgb[0] << 16) | (rgb[1] << 8) | rgb[2];
        }
        return argb;
    }

    private static int luminance(int r, int g, int b) {
        return (r * 299 + g * 587 + b * 114) / 1000;
    }

    private static float[] rgbToHsv(int r, int g, int b) {
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int delta = max - min;

        float hue;
        if (delta == 0) {
            hue = 0f;
        } else if (max == r) {
            hue = 60f * (((float) (g - b) / delta) % 6f);
            if (hue < 0f) {
                hue += 360f;
            }
        } else if (max == g) {
            hue = 60f * (((float) (b - r) / delta) + 2f);
        } else {
            hue = 60f * (((float) (r - g) / delta) + 4f);
        }

        float saturation = max == 0 ? 0f : (float) delta / (float) max;
        return new float[]{hue, saturation, max / 255f};
    }

    private static int[] hsvToRgb(float hue, float saturation, float value) {
        float h = ((hue % 360f) + 360f) % 360f;
        float c = value * saturation;
        float x = c * (1f - Math.abs((h / 60f) % 2f - 1f));
        float m = value - c;

        float r;
        float g;
        float b;
        if (h < 60f) {
            r = c;
            g = x;
            b = 0f;
        } else if (h < 120f) {
            r = x;
            g = c;
            b = 0f;
        } else if (h < 180f) {
            r = 0f;
            g = c;
            b = x;
        } else if (h < 240f) {
            r = 0f;
            g = x;
            b = c;
        } else if (h < 300f) {
            r = x;
            g = 0f;
            b = c;
        } else {
            r = c;
            g = 0f;
            b = x;
        }

        return new int[]{
                clampChannel(Math.round((r + m) * 255f)),
                clampChannel(Math.round((g + m) * 255f)),
                clampChannel(Math.round((b + m) * 255f)),
        };
    }

    private static int clampChannel(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
