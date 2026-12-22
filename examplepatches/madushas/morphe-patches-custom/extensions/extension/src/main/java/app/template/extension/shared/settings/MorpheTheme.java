package app.template.extension.shared.settings;

import android.content.Context;
import android.content.res.TypedArray;

/**
 * Per-app visual identity for the native Morphe settings surface.
 *
 * <p>Every patched app overrides {@code MorpheSettingsActivity#theme()} with the
 * palette it actually uses, so the screen reads as part of that app instead of
 * a generic Morphe page. The values are taken from the app's own design tokens
 * (JS theme modules for React Native apps, resources for native apps).</p>
 */
public final class MorpheTheme {
    /** Page background behind the cards. */
    public final int background;
    /** Card / row surface. */
    public final int surface;
    /** Accent used by switches, links and primary buttons. */
    public final int accent;
    /** Text/icon colour drawn on top of the accent colour. */
    public final int onAccent;
    /** Primary text colour. */
    public final int textPrimary;
    /** Secondary text colour (summaries, section labels). */
    public final int textSecondary;

    public MorpheTheme(int background, int surface, int accent, int onAccent,
                       int textPrimary, int textSecondary) {
        this.background = background;
        this.surface = surface;
        this.accent = accent;
        this.onAccent = onAccent;
        this.textPrimary = textPrimary;
        this.textSecondary = textSecondary;
    }

    /**
     * Neutral fallback for apps that have not declared a palette yet. Apps that
     * care about their own identity override {@code theme()}.
     */
    public static MorpheTheme neutral() {
        return new MorpheTheme(
                0xFF15171C, // background
                0xFF23272F, // surface
                0xFF6E8BFF, // accent
                0xFF10131A, // on accent
                0xFFF2F4F8, // primary text
                0xFF9AA3AF); // secondary text
    }

    /**
     * Palette taken from the host activity/application theme so a shared Morphe screen
     * reads as part of the target app instead of using a neutral fallback. Missing attrs
     * fall back to {@link #neutral()} values or a contrast-safe choice.
     */
    public static MorpheTheme fromHostTheme(Context context) {
        MorpheTheme fallback = neutral();
        if (context == null) return fallback;
        int background = resolveColor(context, android.R.attr.colorBackground, 0);
        int accent = resolveColor(context, android.R.attr.colorAccent, 0);
        if (accent == 0) accent = resolveColor(context, android.R.attr.colorPrimary, 0);
        int primary = resolveColor(context, android.R.attr.textColorPrimary, 0);
        int secondary = resolveColor(context, android.R.attr.textColorSecondary, 0);
        if (background == 0) background = fallback.background;
        if (accent == 0) accent = fallback.accent;
        boolean light = luminance(background) > 0.55f;
        if (primary == 0) primary = light ? 0xFF1B1B1B : 0xFFF2F4F8;
        if (secondary == 0) secondary = light ? 0xFF5F6368 : 0xFF9AA3AF;
        int surface = blend(background, light ? 0xFF000000 : 0xFFFFFFFF, light ? 0.045f : 0.075f);
        // Host themes sometimes expose a muted brand colour that is nearly invisible
        // on their own page background. Keep legibility with a contrast floor.
        accent = ensureContrast(accent, background, 3.0f);
        primary = ensureContrast(primary, background, 4.5f);
        secondary = ensureContrast(secondary, background, 4.5f);
        return new MorpheTheme(background, surface, accent, onAccentColor(accent), primary, secondary);
    }

    /** WCAG contrast ratio between two opaque colours, from 1.0 to 21.0. */
    public static double contrast(int first, int second) {
        double one = relativeLuminance(first);
        double two = relativeLuminance(second);
        double lighter = Math.max(one, two);
        double darker = Math.min(one, two);
        return (lighter + 0.05) / (darker + 0.05);
    }

    /**
     * Keeps [color] when it clears [minimumRatio] against [background]; otherwise
     * blends it toward whichever of black or white is more readable until it does.
     * Used by the settings surface so host-provided text and accent colours stay
     * legible on both light and dark pages.
     */
    public static int ensureContrast(int color, int background, float minimumRatio) {
        if (minimumRatio <= 1f || contrast(color, background) >= minimumRatio) {
            return color;
        }
        int target = contrast(0xFFFFFFFF, background) >= contrast(0xFF000000, background)
                ? 0xFFFFFFFF
                : 0xFF000000;
        for (int step = 1; step <= 20; step++) {
            int candidate = blend(color, target, step / 20f);
            if (contrast(candidate, background) >= minimumRatio) {
                return candidate;
            }
        }
        return target;
    }

    private static double relativeLuminance(int color) {
        double red = linearChannel((color >> 16) & 0xFF);
        double green = linearChannel((color >> 8) & 0xFF);
        double blue = linearChannel(color & 0xFF);
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue;
    }

    private static double linearChannel(int value) {
        double channel = value / 255.0;
        return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    /** Text/icon colour that stays readable on top of [accent]. */
    public static int onAccentColor(int accent) {
        return luminance(accent) > 0.62f ? 0xFF10131A : 0xFFFFFFFF;
    }

    public static float luminance(int color) {
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }

    public static int blend(int base, int overlay, float ratio) {
        float r = ratio < 0f ? 0f : Math.min(ratio, 1f);
        int red = Math.round(((base >> 16) & 0xFF) * (1f - r) + ((overlay >> 16) & 0xFF) * r);
        int green = Math.round(((base >> 8) & 0xFF) * (1f - r) + ((overlay >> 8) & 0xFF) * r);
        int blue = Math.round((base & 0xFF) * (1f - r) + (overlay & 0xFF) * r);
        return (0xFF << 24) | (red << 16) | (green << 8) | blue;
    }

    private static int resolveColor(Context context, int attr, int fallback) {
        TypedArray array = null;
        try {
            array = context.getTheme().obtainStyledAttributes(new int[] { attr });
            return array.getColor(0, fallback);
        } catch (Throwable ignored) {
            return fallback;
        } finally {
            if (array != null) {
                try {
                    array.recycle();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
