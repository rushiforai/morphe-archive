package app.template.extension.hevalcontrols.ui;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Colour tokens for the settings screen. Framework only: the .mpe carries no resources.
 *
 * <p>Text contrast (WCAG 2.x, on the row surface / the page background), 2026-11-11:
 * {@code secondary} (descriptions) light 9.33 / 8.65, dark 10.08 / 11.47, AMOLED 11.26 / 12.88;
 * {@code muted} (tertiary: "Off", footnotes) light 6.50, dark 7.63, AMOLED 8.52 on the surface;
 * {@code accent} ("On", the row marker) light 6.53, dark 8.83, AMOLED 9.86 on the surface.
 * Every pair stays above AA 4.5:1.
 *
 * <p>2026-12-19: {@code surfaceVariant} (search field), {@code accentContainer} (selected and
 * highlighted rows) and, on Android 12+, the system's Material You accent in place of the fixed blue
 * when it keeps AA contrast on the row surface ({@link #withDynamicAccent}).
 */
final class Palette {
    final boolean light;
    int surfaceVariant, accentContainer;
    /** Descriptions and other secondary text; {@code muted} is for tertiary text only. */
    final int secondary;
    int background, surface;
    final int text, muted, line, outline;
    int accent, onAccent, ripple;
    final int warning, warningSurface, error, errorSurface, success;

    private Palette(boolean light, boolean amoled) {
        this.light = light;
        if (light) {
            background = 0xfff6f6f9;
            surface = 0xffffffff;
            text = 0xff1b1b21;
            secondary = 0xff454652;
            muted = 0xff5c5d6a;
            accent = 0xff2f55c4;
            onAccent = 0xffffffff;
            line = 0xffdcdde5;
            outline = 0xff7d7f8c;
            ripple = 0x222f55c4;
            warning = 0xff6f4a00;
            warningSurface = 0xffffefc7;
            error = 0xffa8231b;
            errorSurface = 0xffffdad5;
            success = 0xff1d6b35;
            surfaceVariant = 0xffe9eaf1;
            accentContainer = 0xffdde3fb;
        } else {
            background = amoled ? 0xff000000 : 0xff121214;
            surface = amoled ? 0xff141419 : 0xff1e1f25;
            text = 0xffeeeef3;
            secondary = 0xffc8cad6;
            muted = 0xffaeb0bd;
            accent = 0xffa7bcff;
            onAccent = 0xff0e1b45;
            line = amoled ? 0xff2a2c34 : 0xff34363f;
            outline = 0xff8b8d9a;
            ripple = 0x33a7bcff;
            warning = 0xffffcf70;
            warningSurface = amoled ? 0xff2a1f00 : 0xff352a06;
            error = 0xffffb4aa;
            errorSurface = amoled ? 0xff3a0a06 : 0xff4a120c;
            success = 0xff8fd9a0;
            surfaceVariant = amoled ? 0xff1c1d23 : 0xff2a2b32;
            accentContainer = amoled ? 0xff1d2647 : 0xff27315a;
        }
    }

    /**
     * Uses the wallpaper-based system accent (Android 12+) when it reads at 4.5:1 on the row surface and
     * the on-accent text reads on it; otherwise keeps the fixed accent. Never throws.
     */
    Palette withDynamicAccent(Context context) {
        if (Build.VERSION.SDK_INT < 31) return this;
        tintSurfaces(context);
        try {
            int accentNew = context.getColor(light ? android.R.color.system_accent1_600 : android.R.color.system_accent1_200);
            int onAccentNew = context.getColor(light ? android.R.color.system_accent1_0 : android.R.color.system_accent1_900);
            int container = context.getColor(light ? android.R.color.system_accent1_100 : android.R.color.system_accent1_800);
            if (contrast(accentNew, surface) < 4.5 || contrast(accentNew, background) < 4.5
                    || contrast(onAccentNew, accentNew) < 4.5 || contrast(text, container) < 4.5) return this;
            accent = accentNew;
            onAccent = onAccentNew;
            accentContainer = container;
            ripple = (accentNew & 0x00ffffff) | (light ? 0x22000000 : 0x33000000);
        } catch (Throwable unavailable) {
            // Keeps the fixed colours.
        }
        return this;
    }

    /** The wallpaper's neutral tones behind and on the rows, when all text stays readable. Not on AMOLED black. */
    private void tintSurfaces(Context context) {
        if (background == 0xff000000) return;
        try {
            int back = context.getColor(light ? android.R.color.system_neutral2_100 : android.R.color.system_neutral1_900);
            if (light) back = soften(back);
            int front = context.getColor(light ? android.R.color.system_neutral1_10 : android.R.color.system_neutral1_800);
            int variant = light ? back : context.getColor(android.R.color.system_neutral2_700);
            for (int color : new int[] {text, secondary, muted}) {
                if (contrast(color, back) < 4.5 || contrast(color, front) < 4.5) return;
            }
            if (contrast(secondary, variant) < 4.5) return;
            background = back;
            surface = front;
            surfaceVariant = variant;
        } catch (Throwable unavailable) {
            // Keeps the fixed colours.
        }
    }

    /** Halfway to grey: a warm wallpaper would otherwise turn the whole light page peach. */
    static int soften(int color) {
        int r = (color >> 16) & 0xff, g = (color >> 8) & 0xff, b = color & 0xff;
        int grey = (299 * r + 587 * g + 114 * b) / 1000;
        return 0xff000000 | ((r + grey) / 2) << 16 | ((g + grey) / 2) << 8 | (b + grey) / 2;
    }

    /** The circle behind an icon of this hue, and the icon on it. */
    int badge(int hue) {
        return android.graphics.Color.HSVToColor(light ? new float[] {hue, 0.20f, 0.98f} : new float[] {hue, 0.55f, 0.36f});
    }

    int badgeIcon(int hue) {
        return android.graphics.Color.HSVToColor(light ? new float[] {hue, 0.80f, 0.42f} : new float[] {hue, 0.22f, 1f});
    }

    /** WCAG 2.x contrast ratio of two opaque colours. */
    static double contrast(int a, int b) {
        double la = luminance(a), lb = luminance(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    private static double luminance(int color) {
        return 0.2126 * channel((color >> 16) & 0xff) + 0.7152 * channel((color >> 8) & 0xff) + 0.0722 * channel(color & 0xff);
    }

    private static double channel(int value) {
        double c = value / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** The palette for the saved theme choice; "system" follows the night mode. */
    static Palette resolve(Context context, String theme) {
        if (HevalSettings.THEME_LIGHT.equals(theme)) return new Palette(true, false);
        if (HevalSettings.THEME_DARK.equals(theme)) return new Palette(false, false);
        if (HevalSettings.THEME_AMOLED.equals(theme)) return new Palette(false, true);
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return new Palette(night != Configuration.UI_MODE_NIGHT_YES, false);
    }
}
