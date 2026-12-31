/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package me.toidicakhia.extension.locket.theme;

import java.util.Locale;

/**
 * An immutable, opaque-ARGB native theme. All calculations here are Android-free so persisted
 * values, preview colors and native rendering can be checked by the JVM test suite.
 * This deliberately does not implement Locket's legacy technical/Wikimedia platform theme API.
 */
public final class LocketThemePalette {
    public static final int STOCK_BACKGROUND = (int) 0xff171717L;
    public static final int STOCK_SURFACE = (int) 0xff242326L;
    public static final int STOCK_TEXT = (int) 0xffffffffL;
    public static final int STOCK_ACCENT = (int) 0xffffb800L;
    public static final int STOCK_BUTTON = (int) 0xffffed87L;

    public static final int STOCK_BACKGROUND_ALT = (int) 0xff060505L;
    public static final int STOCK_SURFACE_ALT = (int) 0xff242424L;
    public static final int STOCK_SECONDARY_TEXT = (int) 0xffe0e0e0L;

    public static final int MIN_GRADIENT_ANGLE = 0;
    public static final int MAX_GRADIENT_ANGLE = 360;
    public static final float MIN_FADE_ALPHA = 0f;
    public static final float MAX_FADE_ALPHA = 1f;
    public static final float MAX_ACCENT_SURFACE_ALPHA = 1f;
    public static final float MAX_ACCENT_BORDER_ALPHA = 1f;

    private final int backgroundColor;
    private final int surfaceColor;
    private final int textColor;
    private final int accentColor;
    private final int buttonColor;
    private final boolean backgroundFadeEnabled;
    private final boolean surfaceFadeEnabled;
    private final float accentSurfaceAlpha;
    private final float accentBorderAlpha;
    private final boolean backgroundGradientEnabled;
    private final int gradientEndColor;
    private final int gradientAngle;

    public LocketThemePalette(int backgroundColor, int surfaceColor, int textColor,
            int accentColor, int buttonColor, boolean backgroundFadeEnabled,
            boolean surfaceFadeEnabled, float accentSurfaceAlpha, float accentBorderAlpha,
            boolean backgroundGradientEnabled, int gradientEndColor, int gradientAngle) {
        this.backgroundColor = opaque(backgroundColor, "background");
        this.surfaceColor = opaque(surfaceColor, "surface");
        this.textColor = opaque(textColor, "text");
        this.accentColor = opaque(accentColor, "accent");
        this.buttonColor = opaque(buttonColor, "button");
        this.backgroundFadeEnabled = backgroundFadeEnabled;
        this.accentSurfaceAlpha = boundedFraction(accentSurfaceAlpha, 0f,
                MAX_ACCENT_SURFACE_ALPHA, "accent surface fade");
        this.accentBorderAlpha = boundedFraction(accentBorderAlpha, 0f,
                MAX_ACCENT_BORDER_ALPHA, "accent border fade");
        this.surfaceFadeEnabled = surfaceFadeEnabled;
        this.backgroundGradientEnabled = backgroundGradientEnabled;
        this.gradientEndColor = opaque(gradientEndColor, "gradient end");
        this.gradientAngle = checkedAngle(gradientAngle);
    }

    /** Stock colors and native fades; not a server/platform-theme preset. */
    public static LocketThemePalette stock() {
        return new LocketThemePalette(STOCK_BACKGROUND, STOCK_SURFACE, STOCK_TEXT,
                STOCK_ACCENT, STOCK_BUTTON, true, true, 0.65f, 0.04f,
                false, STOCK_SURFACE, 90);
    }

    public static LocketThemePalette solid(int background, int surface, int text,
            int accent, int button) {
        return new LocketThemePalette(background, surface, text, accent, button,
                true, true, 0.20f, 0.20f, false, surface, 90);
    }

    private static int opaque(int color, String field) {
        if ((color >>> 24) != 0xff) {
            throw new IllegalArgumentException(field + " must be an opaque ARGB color");
        }
        return color;
    }

    public static boolean isValidFraction(float value, float min, float max) {
        return !Float.isNaN(value) && !Float.isInfinite(value) && value >= min && value <= max;
    }

    private static float boundedFraction(float value, float min, float max, String field) {
        if (!isValidFraction(value, min, max)) {
            throw new IllegalArgumentException(field + " is outside its supported range");
        }
        return value;
    }

    private static int checkedAngle(int angle) {
        if (angle < MIN_GRADIENT_ANGLE || angle > MAX_GRADIENT_ANGLE) {
            throw new IllegalArgumentException("Gradient angle must be between 0 and 360 degrees");
        }
        return angle;
    }

    /** Accepts RRGGBB or AARRGGBB with an optional #; missing alpha is made opaque. */
    public static Integer parseColor(String value) {
        if (value == null) return null;
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() != 6 && hex.length() != 8) return null;
        int parsed = 0;
        for (int i = 0; i < hex.length(); i++) {
            char c = hex.charAt(i);
            int digit;
            if (c >= '0' && c <= '9') digit = c - '0';
            else if (c >= 'a' && c <= 'f') digit = c - 'a' + 10;
            else if (c >= 'A' && c <= 'F') digit = c - 'A' + 10;
            else return null;
            parsed = (parsed << 4) | digit;
        }
        return hex.length() == 6 ? 0xff000000 | parsed : parsed;
    }

    public static String colorString(int color) {
        return String.format(Locale.US, "#%08x", color);
    }

    public static int blend(int foreground, int background, float alpha) {
        boundedFraction(alpha, 0f, 1f, "blend alpha");
        return (int) (0xff000000L | (channel(foreground, 16, background, alpha) << 16)
                | (channel(foreground, 8, background, alpha) << 8)
                | channel(foreground, 0, background, alpha));
    }

    private static int channel(int foreground, int shift, int background, float alpha) {
        int first = (foreground >>> shift) & 0xff;
        int second = (background >>> shift) & 0xff;
        return Math.max(0, Math.min(255, Math.round(second + (first - second) * alpha)));
    }

    public static int readableText(int background) {
        return contrastRatio(STOCK_TEXT, background) >= contrastRatio(0xff000000, background)
                ? STOCK_TEXT : 0xff000000;
    }

    public static float contrastRatio(int first, int second) {
        float a = luminance(first);
        float b = luminance(second);
        return (Math.max(a, b) + 0.05f) / (Math.min(a, b) + 0.05f);
    }

    private static float luminance(int color) {
        return linearChannel((color >>> 16) & 0xff) * 0.2126f
                + linearChannel((color >>> 8) & 0xff) * 0.7152f
                + linearChannel(color & 0xff) * 0.0722f;
    }

    private static float linearChannel(int value) {
        float channel = value / 255f;
        return channel <= 0.04045f ? channel / 12.92f
                : (float) Math.pow((channel + 0.055f) / 1.055f, 2.4f);
    }

    public int getBackgroundColor() { return backgroundColor; }
    public int getSurfaceColor() { return surfaceColor; }
    public int getTextColor() { return textColor; }
    public int getAccentColor() { return accentColor; }
    public int getButtonColor() { return buttonColor; }
    public boolean isBackgroundFadeEnabled() { return backgroundFadeEnabled; }
    public boolean isSurfaceFadeEnabled() { return surfaceFadeEnabled; }
    public float getAccentSurfaceAlpha() { return accentSurfaceAlpha; }
    public float getAccentBorderAlpha() { return accentBorderAlpha; }
    public boolean isBackgroundGradientEnabled() { return backgroundGradientEnabled; }
    public int getGradientEndColor() { return gradientEndColor; }
    public int getGradientAngle() { return gradientAngle; }

    public int fadeBackground() {
        return fadeBackground(backgroundColor);
    }

    public int fadeBackground(int color) {
        opaque(color, "background fade");
        if (!backgroundFadeEnabled) return color;
        int r = (color >>> 16) & 0xff;
        int g = (color >>> 8) & 0xff;
        int b = color & 0xff;
        int max = Math.max(r, Math.max(g, b));
        int chroma = max - Math.min(r, Math.min(g, b));
        float hue = 0f;
        if (chroma != 0) {
            if (max == r) hue = (g - b) / (float) chroma;
            else if (max == g) hue = 2f + (b - r) / (float) chroma;
            else hue = 4f + (r - g) / (float) chroma;
            if (hue < 0f) hue += 6f;
        }
        float saturation = max == 0 ? 0f : chroma / (float) max;
        int faded = hsv(hue, .24f * saturation, .8f * (max / 255f));
        return blend(faded, color, .6f);
    }

    /** Matches the existing patch OLED fade's deep-surface integer calculations. */
    public int deepSurface() {
        int surface = surfaceColor;
        int r = (surface >> 16) & 0xff;
        int g = (surface >> 8) & 0xff;
        int b = surface & 0xff;
        return (int) 0xff000000L | (Math.round(r * .62f) << 16)
                | (Math.round(g * .62f) << 8) | Math.round(b * .62f);
    }

    public int accentSurface() {
        return surfaceFadeEnabled ? blend(accentColor, deepSurface(), accentSurfaceAlpha)
                : surfaceColor;
    }

    public int accentBorder() {
        return surfaceFadeEnabled ? blend(accentColor, backgroundColor, accentBorderAlpha)
                : blend(STOCK_SURFACE, backgroundColor, .8f);
    }

    public int buttonTextColor() { return readableText(buttonColor); }

    // Half the rectangle's projection on the gradient axis, expressed along one axis.
    static float gradientOffset(double axis, double otherAxis, int size, int otherSize) {
        return (float) (axis * (Math.abs(axis) * size + Math.abs(otherAxis) * otherSize) / 2);
    }

    /** HSV conversion with hue expressed in turns of one 60° sector. */
    private static int hsv(float hue, float s, float v) {
        int sector = (int) hue;
        float fraction = hue - sector;
        float p = v * (1f - s);
        float q = v * (1f - s * fraction);
        float t = v * (1f - s * (1f - fraction));
        float r, g, b;
        switch (sector) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            default: r = v; g = p; b = q; break;
        }
        return 0xff000000 | ((int) (r * 255f) << 16) | ((int) (g * 255f) << 8)
                | (int) (b * 255f);
    }

    public LocketThemePalette withColors(int background, int surface, int text, int accent,
            int button, int gradientEnd) {
        return new LocketThemePalette(background, surface, text, accent, button,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEnd, gradientAngle);
    }

    public LocketThemePalette withBackgroundColor(int color) {
        return copy(color, surfaceColor, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withSurfaceColor(int color) {
        return copy(backgroundColor, color, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withTextColor(int color) {
        return copy(backgroundColor, surfaceColor, color, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withAccentColor(int color) {
        return copy(backgroundColor, surfaceColor, textColor, color, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withButtonColor(int color) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, color,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withGradientEndColor(int color) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, color, gradientAngle);
    }

    public LocketThemePalette withBackgroundFade(boolean enabled) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, buttonColor,
                enabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withSurfaceFade(boolean enabled) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, enabled, accentSurfaceAlpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withAccentSurfaceAlpha(float alpha) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, alpha, accentBorderAlpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withAccentBorderAlpha(float alpha) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, alpha,
                backgroundGradientEnabled, gradientEndColor, gradientAngle);
    }

    public LocketThemePalette withGradient(boolean enabled, int endColor, int angle) {
        return copy(backgroundColor, surfaceColor, textColor, accentColor, buttonColor,
                backgroundFadeEnabled, surfaceFadeEnabled, accentSurfaceAlpha, accentBorderAlpha,
                enabled, endColor, angle);
    }

    private LocketThemePalette copy(int background, int surface, int text, int accent, int button,
            boolean backgroundFade, boolean surfaceFade, float surfaceAlpha, float borderAlpha,
            boolean gradient, int gradientEnd, int angle) {
        return new LocketThemePalette(background, surface, text, accent, button,
                backgroundFade, surfaceFade, surfaceAlpha, borderAlpha, gradient,
                gradientEnd, angle);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof LocketThemePalette)) return false;
        LocketThemePalette that = (LocketThemePalette) other;
        return backgroundColor == that.backgroundColor && surfaceColor == that.surfaceColor
                && textColor == that.textColor && accentColor == that.accentColor
                && buttonColor == that.buttonColor && gradientEndColor == that.gradientEndColor
                && backgroundFadeEnabled == that.backgroundFadeEnabled
                && surfaceFadeEnabled == that.surfaceFadeEnabled
                && backgroundGradientEnabled == that.backgroundGradientEnabled
                && Float.compare(accentSurfaceAlpha, that.accentSurfaceAlpha) == 0
                && Float.compare(accentBorderAlpha, that.accentBorderAlpha) == 0
                && gradientAngle == that.gradientAngle;
    }

    @Override
    public int hashCode() {
        int result = backgroundColor;
        result = 31 * result + surfaceColor;
        result = 31 * result + textColor;
        result = 31 * result + accentColor;
        result = 31 * result + buttonColor;
        result = 31 * result + gradientEndColor;
        result = 31 * result + gradientAngle;
        result = 31 * result + (backgroundFadeEnabled ? 1 : 0);
        result = 31 * result + (surfaceFadeEnabled ? 1 : 0);
        result = 31 * result + (backgroundGradientEnabled ? 1 : 0);
        result = 31 * result + Float.floatToIntBits(accentSurfaceAlpha);
        return 31 * result + Float.floatToIntBits(accentBorderAlpha);
    }
}
