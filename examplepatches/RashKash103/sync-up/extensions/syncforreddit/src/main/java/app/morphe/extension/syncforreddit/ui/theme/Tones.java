package app.morphe.extension.syncforreddit.ui.theme;

import android.content.Context;
import android.graphics.Color;

import app.morphe.extension.shared.Utils;

/**
 * Material 3's color roles, read off the tonal palettes Android works out from the wallpaper
 * (Android 12 and later).
 *
 * <p>Android names each palette's colors by a step, and each step is a tone: {@code _10} is tone
 * 99, {@code _500} tone 50, {@code _1000} black. The surface roles sit between those steps (the
 * surface is tone 98, its lowest container 96), so a tone is worked out between the two steps
 * either side of it, which is how Android 14's own surface colors are made.
 *
 * <p>Below Android 12 there are no palettes, and every answer is 0, so Sync works the color out.
 */
public final class Tones {
    private Tones() {}

    public static final int NEUTRAL = 0;
    public static final int NEUTRAL_VARIANT = 1;
    public static final int PRIMARY = 2;
    public static final int SECONDARY = 3;
    public static final int TERTIARY = 4;

    /** Each step's tone, in the order the ids below are listed. */
    private static final int[] TONES = {100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0};

    private static int[][] ids;

    private static int[][] ids() {
        int[][] known = ids;
        if (known != null) return known;
        known = new int[][] {
                {android.R.color.system_neutral1_0, android.R.color.system_neutral1_10,
                        android.R.color.system_neutral1_50, android.R.color.system_neutral1_100,
                        android.R.color.system_neutral1_200, android.R.color.system_neutral1_300,
                        android.R.color.system_neutral1_400, android.R.color.system_neutral1_500,
                        android.R.color.system_neutral1_600, android.R.color.system_neutral1_700,
                        android.R.color.system_neutral1_800, android.R.color.system_neutral1_900,
                        android.R.color.system_neutral1_1000},
                {android.R.color.system_neutral2_0, android.R.color.system_neutral2_10,
                        android.R.color.system_neutral2_50, android.R.color.system_neutral2_100,
                        android.R.color.system_neutral2_200, android.R.color.system_neutral2_300,
                        android.R.color.system_neutral2_400, android.R.color.system_neutral2_500,
                        android.R.color.system_neutral2_600, android.R.color.system_neutral2_700,
                        android.R.color.system_neutral2_800, android.R.color.system_neutral2_900,
                        android.R.color.system_neutral2_1000},
                {android.R.color.system_accent1_0, android.R.color.system_accent1_10,
                        android.R.color.system_accent1_50, android.R.color.system_accent1_100,
                        android.R.color.system_accent1_200, android.R.color.system_accent1_300,
                        android.R.color.system_accent1_400, android.R.color.system_accent1_500,
                        android.R.color.system_accent1_600, android.R.color.system_accent1_700,
                        android.R.color.system_accent1_800, android.R.color.system_accent1_900,
                        android.R.color.system_accent1_1000},
                {android.R.color.system_accent2_0, android.R.color.system_accent2_10,
                        android.R.color.system_accent2_50, android.R.color.system_accent2_100,
                        android.R.color.system_accent2_200, android.R.color.system_accent2_300,
                        android.R.color.system_accent2_400, android.R.color.system_accent2_500,
                        android.R.color.system_accent2_600, android.R.color.system_accent2_700,
                        android.R.color.system_accent2_800, android.R.color.system_accent2_900,
                        android.R.color.system_accent2_1000},
                {android.R.color.system_accent3_0, android.R.color.system_accent3_10,
                        android.R.color.system_accent3_50, android.R.color.system_accent3_100,
                        android.R.color.system_accent3_200, android.R.color.system_accent3_300,
                        android.R.color.system_accent3_400, android.R.color.system_accent3_500,
                        android.R.color.system_accent3_600, android.R.color.system_accent3_700,
                        android.R.color.system_accent3_800, android.R.color.system_accent3_900,
                        android.R.color.system_accent3_1000},
        };
        ids = known;
        return known;
    }

    /** @return A palette's color at a tone, from 0 (black) to 100 (white), or 0 below Android 12. */
    public static int tone(int palette, float tone) {
        if (android.os.Build.VERSION.SDK_INT < 31) return 0;
        Context context = Utils.getContext();
        if (context == null) return 0;
        // The styles ask for these on every frame, and each is two colors read and mixed.
        freshen(context);
        int key = palette * 1000 + Math.round(tone * 2);
        Integer known;
        synchronized (tones) {
            known = tones.get(key);
        }
        if (known != null) return known;
        int color = mixed(context, palette, tone);
        synchronized (tones) {
            tones.put(key, color);
        }
        return color;
    }

    /** Every tone worked out so far, by palette and tone. */
    private static final java.util.Map<Integer, Integer> tones = new java.util.HashMap<>();

    /** Two of the wallpaper's colors as last read, and when, to notice another wallpaper. */
    private static volatile long readAt;
    private static volatile int accentWas, neutralWas;

    /** Forgets every tone where the wallpaper's colors have changed, asked twice a second. */
    private static void freshen(Context context) {
        long now = android.os.SystemClock.uptimeMillis();
        if (now - readAt < 500) return;
        readAt = now;
        try {
            int accent = context.getColor(android.R.color.system_accent1_500);
            int neutral = context.getColor(android.R.color.system_neutral1_500);
            if (accent == accentWas && neutral == neutralWas) return;
            accentWas = accent;
            neutralWas = neutral;
        } catch (Throwable ignored) {
            // No palette to read.
        }
        synchronized (tones) {
            tones.clear();
        }
    }

    /** @return One of the wallpaper's own colors, by Android's id for it, from Android 12. */
    static int wallpaper(int id) {
        Context context = Utils.getContext();
        freshen(context);
        synchronized (tones) {
            // An id of Android's is far past any palette's key.
            Integer known = tones.get(id);
            if (known != null) return known;
        }
        int color = context.getColor(id);
        synchronized (tones) {
            tones.put(id, color);
        }
        return color;
    }

    private static int mixed(Context context, int palette, float tone) {
        try {
            int[] steps = ids()[palette];
            for (int at = 0; at < TONES.length - 1; at++) {
                int high = TONES[at];
                int low = TONES[at + 1];
                if (tone <= high && tone >= low) {
                    int top = context.getColor(steps[at]);
                    int bottom = context.getColor(steps[at + 1]);
                    float share = high == low ? 0 : (high - tone) / (high - low);
                    return blend(top, bottom, share);
                }
            }
        } catch (Throwable ignored) {
            // No palette to read.
        }
        return 0;
    }

    /** @return A color's relative luminance, from 0 to 1. */
    public static double luminance(int color) {
        return (0.2126 * Color.red(color) + 0.7152 * Color.green(color)
                + 0.0722 * Color.blue(color)) / 255.0;
    }

    private static int blend(int from, int to, float share) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * share),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * share),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * share));
    }

    /** Material's surface, the screen behind everything. */
    public static int surface(boolean dark) {
        return tone(NEUTRAL, dark ? 6 : 98);
    }

    public static int surfaceContainerLow(boolean dark) {
        return tone(NEUTRAL, dark ? 10 : 96);
    }

    public static int surfaceContainer(boolean dark) {
        return tone(NEUTRAL, dark ? 12 : 94);
    }

    public static int surfaceContainerHigh(boolean dark) {
        return tone(NEUTRAL, dark ? 17 : 92);
    }

    public static int surfaceContainerHighest(boolean dark) {
        return tone(NEUTRAL, dark ? 22 : 90);
    }

    public static int onSurface(boolean dark) {
        return tone(NEUTRAL, dark ? 90 : 10);
    }

    public static int onSurfaceVariant(boolean dark) {
        return tone(NEUTRAL_VARIANT, dark ? 80 : 30);
    }

    public static int outline(boolean dark) {
        return tone(NEUTRAL_VARIANT, dark ? 60 : 50);
    }

    public static int outlineVariant(boolean dark) {
        return tone(NEUTRAL_VARIANT, dark ? 30 : 80);
    }

    public static int primary(boolean dark) {
        return tone(PRIMARY, dark ? 80 : 40);
    }

    public static int onPrimary(boolean dark) {
        return tone(PRIMARY, dark ? 20 : 100);
    }

    public static int primaryContainer(boolean dark) {
        return tone(PRIMARY, dark ? 30 : 90);
    }

    public static int onPrimaryContainer(boolean dark) {
        return tone(PRIMARY, dark ? 90 : 10);
    }

    public static int secondary(boolean dark) {
        return tone(SECONDARY, dark ? 80 : 40);
    }

    public static int secondaryContainer(boolean dark) {
        return tone(SECONDARY, dark ? 30 : 90);
    }

    public static int onSecondaryContainer(boolean dark) {
        return tone(SECONDARY, dark ? 90 : 10);
    }

    public static int tertiaryContainer(boolean dark) {
        return tone(TERTIARY, dark ? 30 : 90);
    }

    public static int onTertiaryContainer(boolean dark) {
        return tone(TERTIARY, dark ? 90 : 10);
    }

    /**
     * The Expressive style's color for one of {@link ThemeColours#ROLES}, or 0 where Sync's own
     * stands.
     */
    static int role(int role, boolean dark) {
        int[][] known = held;
        if (known == null) {
            known = new int[2][ThemeColours.ROLES.length];
            for (int[] mode : known) java.util.Arrays.fill(mode, -1);
            held = known;
        }
        int[] mode = known[dark ? 0 : 1];
        if (role < 0 || role >= mode.length) return 0;
        if (mode[role] == -1) mode[role] = work(role, dark);
        return mode[role];
    }

    /** Each role's answer once worked out, dark then light; -1 is not yet. */
    private static volatile int[][] held;

    /** Forgets every answer, as the wallpaper's colors or the mode may have changed. */
    public static void forget() {
        held = null;
        synchronized (tones) {
            tones.clear();
        }
    }

    private static int work(int role, boolean dark) {
        switch (role) {
            case 0: return surface(dark);
            case 1: return surfaceContainerLow(dark);
            case 2: return surfaceContainerHigh(dark);
            case 3: return onSurfaceVariant(dark);
            case 4: case ThemeColours.RAIL: return surfaceContainer(dark);
            case 5: case ThemeColours.PILL: return secondaryContainer(dark);
            case 6: return primary(dark);
            case ThemeColours.DIVIDER: return outlineVariant(dark);
            case ThemeColours.PILL_ICONS: return onSecondaryContainer(dark);
            default: return 0;
        }
    }
}
