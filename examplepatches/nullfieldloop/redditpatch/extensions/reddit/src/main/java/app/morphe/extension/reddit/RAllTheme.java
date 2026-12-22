/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.util.TypedValue;

import java.lang.reflect.Method;

/**
 * Colors of the r/all screens. The theme is chosen once when an r/all screen opens: light, dark or pitch black,
 * either as set in redditpatch settings or following Reddit. When MorpheApp's Theme patch is in the app and the user
 * picked their own colors there, r/all uses those background, secondary and accent colors.
 */
public final class RAllTheme {
    public enum Mode {
        FOLLOW("follow", "Follow Reddit"),
        LIGHT("light", "Light"),
        DARK("dark", "Dark"),
        BLACK("black", "Pitch black (AMOLED)");

        public final String key;
        public final String label;

        Mode(String key, String label) {
            this.key = key;
            this.label = label;
        }

        public static Mode fromKey(String key) {
            for (Mode m : values()) if (m.key.equals(key)) return m;
            return FOLLOW;
        }
    }

    /** One theme's colors. */
    public static final class Palette {
        public final boolean dark;
        public final int bg, surface, divider, text, text2, pill, pillActive, accent, upvote, downvote, link;
        public final int nsfw, spoiler, mediaBg, ripple, incognitoBanner, signInBanner;

        Palette(boolean dark, int bg, int surface, int divider, int text, int text2, int pill, int pillActive,
                int accent, int upvote, int downvote, int link, int nsfw, int spoiler, int mediaBg, int ripple,
                int incognitoBanner, int signInBanner) {
            this.dark = dark;
            this.bg = bg;
            this.surface = surface;
            this.divider = divider;
            this.text = text;
            this.text2 = text2;
            this.pill = pill;
            this.pillActive = pillActive;
            this.accent = accent;
            this.upvote = upvote;
            this.downvote = downvote;
            this.link = link;
            this.nsfw = nsfw;
            this.spoiler = spoiler;
            this.mediaBg = mediaBg;
            this.ripple = ripple;
            this.incognitoBanner = incognitoBanner;
            this.signInBanner = signInBanner;
        }

        /**
         * This palette with MorpheApp's colors. Each argument is null when the user kept Reddit's default there.
         * Fills derive from the new background the way MorpheApp tints its own.
         */
        Palette withColors(Integer background, Integer secondary, Integer accentColor) {
            if (background == null && secondary == null && accentColor == null) return this;
            int fg = dark ? 0xFFFFFFFF : 0xFF000000;
            int b = background != null ? background : bg;
            int sf = background != null ? blend(b, fg, 0.04f) : surface;
            int dv = background != null ? blend(b, fg, 0.10f) : divider;
            int md = background != null ? blend(b, fg, 0.06f) : mediaBg;
            int pl = secondary != null ? secondary : background != null ? blend(b, fg, dark ? 0.08f : 0.06f) : pill;
            int pa = secondary != null || background != null ? blend(pl, fg, 0.08f) : pillActive;
            // MorpheApp tunes its accent to Reddit's theme, which may not be r/all's: keep it readable here.
            int ac = accentColor != null ? readable(accentColor, b, dark) : accent;
            int up = accentColor != null ? ac : upvote;
            return new Palette(dark, b, sf, dv, text, text2, pl, pa, ac, up, downvote, link, nsfw, spoiler, md,
                ripple, incognitoBanner, signInBanner);
        }
    }

    /** Minimum contrast of an accent color against the page background. The accent also colors text and thin bars. */
    static final double MIN_ACCENT_CONTRAST = 4.5;

    /** {@code color}, darkened on a light page or lightened on a dark one until it stands out from {@code bg}. */
    static int readable(int color, int bg, boolean dark) {
        int c = color | 0xFF000000;
        int toward = dark ? 0xFFFFFFFF : 0xFF000000;
        for (int i = 0; i < 20 && contrast(c, bg) < MIN_ACCENT_CONTRAST; i++) c = blend(c, toward, 0.1f);
        return c;
    }

    /** Reddit's dark theme, the colors r/all always used. */
    static final Palette DARK = new Palette(true,
        0xFF0E1113, 0xFF161B1E, 0xFF1F2629, 0xFFF2F4F5, 0xFF8BA2AD, 0xFF1D2529, 0xFF2A3236,
        0xFFFF4500, 0xFFFF4500, 0xFF6A5CFF, 0xFF4FBCFF, 0xFFE00055, 0xFF3C4A52, 0xFF181C1F, 0x33FFFFFF,
        0xFF2B1F3D, 0xFF13262E);

    /** Dark with black backgrounds for OLED screens. */
    static final Palette BLACK = new Palette(true,
        0xFF000000, 0xFF0B0B0B, 0xFF1A1A1A, 0xFFF2F4F5, 0xFF8BA2AD, 0xFF161616, 0xFF242424,
        0xFFFF4500, 0xFFFF4500, 0xFF6A5CFF, 0xFF4FBCFF, 0xFFE00055, 0xFF3C4A52, 0xFF0B0B0B, 0x33FFFFFF,
        0xFF1E1530, 0xFF0B1C22);

    /** Reddit's light theme. */
    static final Palette LIGHT = new Palette(false,
        0xFFFFFFFF, 0xFFF6F8F9, 0xFFE5EBEE, 0xFF1C1C1C, 0xFF576F76, 0xFFEEF1F3, 0xFFDBE4E9,
        0xFFD93900, 0xFFD93900, 0xFF5A4BFF, 0xFF0079D3, 0xFFE00055, 0xFF5C6C74, 0xFFEEF1F3, 0x1F000000,
        0xFFEDE4F7, 0xFFE3F1F7);

    private static volatile Palette current = DARK;

    /** Whether Reddit was showing its dark theme the last time one of its screens was resumed; null if unknown. */
    private static volatile Boolean redditDark;

    private RAllTheme() {}

    public static Palette current() {
        return current;
    }

    /** True for a dark palette. "Follow Reddit" uses Reddit's theme, or the system dark mode if it isn't known. */
    static boolean resolveDark(Mode mode, Boolean redditIsDark, boolean systemNight) {
        switch (mode) {
            case LIGHT: return false;
            case DARK:
            case BLACK: return true;
            default: return redditIsDark != null ? redditIsDark : systemNight;
        }
    }

    static Palette basePalette(Mode mode, boolean dark) {
        if (!dark) return LIGHT;
        return mode == Mode.BLACK ? BLACK : DARK;
    }

    /** Picks the palette for an r/all screen and makes it current. Call before building any view. */
    static Palette apply(Context ctx) {
        Palette p = choose(ctx);
        current = p;
        RAllUi.setPalette(p);
        return p;
    }

    /** True when the palette that would be chosen now differs from {@code shown}. */
    static boolean changedSince(Context ctx, Palette shown) {
        Palette p = choose(ctx);
        return shown == null || p.dark != shown.dark || p.bg != shown.bg || p.pill != shown.pill
            || p.accent != shown.accent;
    }

    private static Palette choose(Context ctx) {
        Mode mode = RAllFeedHelper.getRAllThemeMode();
        boolean systemNight = (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
            == Configuration.UI_MODE_NIGHT_YES;
        boolean dark = resolveDark(mode, redditDark, systemNight);
        Palette p = basePalette(mode, dark);
        // Pitch black is a choice of its own, so MorpheApp's background doesn't replace it.
        if (RAllFeedHelper.isUseMorpheThemeEnabled()) {
            p = p.withColors(mode == Mode.BLACK ? null : MorpheTheme.background(dark),
                mode == Mode.BLACK ? null : MorpheTheme.secondary(dark), MorpheTheme.accent(ctx));
        }
        return p;
    }

    /** Records whether a Reddit screen shows the dark theme, from the canvas color Reddit's theme sets. */
    static void recordRedditTheme(Activity activity) {
        try {
            if (activity == null) return;
            Integer color = themeColor(activity, activity.getResources().getIdentifier(
                "rdt_ds_color_canvas", "attr", activity.getPackageName()));
            if (color == null) color = themeColor(activity, android.R.attr.colorBackground);
            if (color != null) redditDark = luminance(color) < 0.5;
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllTheme", t);
        }
    }

    private static Integer themeColor(Activity activity, int attr) {
        if (attr == 0) return null;
        TypedValue v = new TypedValue();
        if (!activity.getTheme().resolveAttribute(attr, v, true)) return null;
        if (v.resourceId != 0) {
            try {
                return activity.getColor(v.resourceId);
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (v.type >= TypedValue.TYPE_FIRST_COLOR_INT && v.type <= TypedValue.TYPE_LAST_COLOR_INT) return v.data;
        return null;
    }

    /** Relative luminance (WCAG) of an opaque color, 0 for black and 1 for white. */
    static double luminance(int color) {
        return 0.2126 * channel((color >> 16) & 0xFF) + 0.7152 * channel((color >> 8) & 0xFF)
            + 0.0722 * channel(color & 0xFF);
    }

    private static double channel(int c) {
        double s = c / 255.0;
        return s <= 0.03928 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
    }

    /** WCAG contrast ratio of two opaque colors. */
    static double contrast(int a, int b) {
        double la = luminance(a), lb = luminance(b);
        return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
    }

    /** Mixes {@code amount} of {@code to} into {@code from}. The result is opaque. */
    static int blend(int from, int to, float amount) {
        int r = Math.round(((from >> 16) & 0xFF) * (1 - amount) + ((to >> 16) & 0xFF) * amount);
        int g = Math.round(((from >> 8) & 0xFF) * (1 - amount) + ((to >> 8) & 0xFF) * amount);
        int bl = Math.round((from & 0xFF) * (1 - amount) + (to & 0xFF) * amount);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /**
     * MorpheApp's Theme patch, reached by reflection so r/all works with or without it. Each method returns the
     * stock color it is given when the user kept Reddit's default, which is how r/all tells a custom color apart.
     */
    static final class MorpheTheme {
        static final String CLASS = "app.morphe.extension.reddit.patches.ThemePatch";
        private static final int STOCK_LIGHT_BG = 0xFFFFFFFF;
        private static final int STOCK_DARK_BG = 0xFF0E1113;
        private static final int STOCK_LIGHT_SECONDARY = 0xFFE5EBEE;
        private static final int STOCK_DARK_SECONDARY = 0xFF2A3236;

        private MorpheTheme() {}

        private static Class<?> themeClass() {
            try {
                Class<?> c = Class.forName(CLASS, true, RAllTheme.class.getClassLoader());
                Object included = c.getMethod("isPatchIncluded").invoke(null);
                return Boolean.TRUE.equals(included) ? c : null;
            } catch (Throwable t) {
                return null;
            }
        }

        static boolean isAvailable() {
            return themeClass() != null;
        }

        static Integer background(boolean dark) {
            int stock = dark ? STOCK_DARK_BG : STOCK_LIGHT_BG;
            return changed(callInt("getThemeBackgroundColor", stock, dark), stock);
        }

        static Integer secondary(boolean dark) {
            int stock = dark ? STOCK_DARK_SECONDARY : STOCK_LIGHT_SECONDARY;
            return changed(callInt("getSecondaryBackgroundColor", stock, dark), stock);
        }

        /**
         * The accent color picked in MorpheApp's Theme settings, as picked. MorpheApp's own brand color is tuned to
         * Reddit's theme, which may not match r/all's, so r/all reads the choice and adjusts it itself.
         */
        static Integer accent(Context ctx) {
            Class<?> c = themeClass();
            if (c == null) return null;
            try {
                Object supported = c.getMethod("isAccentSupported").invoke(null);
                if (!Boolean.TRUE.equals(supported)) return null;
                Class<?> settings = Class.forName(MorpheDefaults.MORPHE_SETTINGS_CLASS, true, c.getClassLoader());
                Object setting = settings.getField("THEME_ACCENT").get(null);
                Object choice = setting.getClass().getMethod("get").invoke(setting);
                if (!(choice instanceof Enum) || "APP_DEFAULT".equals(((Enum<?>) choice).name())) return null;
                Object color = choice.getClass().getMethod("getColor", Context.class).invoke(choice, ctx);
                return color instanceof Integer ? (Integer) color | 0xFF000000 : null;
            } catch (Throwable t) {
                return null;
            }
        }

        private static Integer callInt(String name, int stock, boolean dark) {
            Class<?> c = themeClass();
            if (c == null) return null;
            try {
                Method m = c.getMethod(name, int.class, boolean.class);
                return (Integer) m.invoke(null, stock, dark);
            } catch (Throwable t) {
                return null;
            }
        }

        private static Integer changed(Integer value, int stock) {
            return value == null || value == stock ? null : value | 0xFF000000;
        }
    }
}
