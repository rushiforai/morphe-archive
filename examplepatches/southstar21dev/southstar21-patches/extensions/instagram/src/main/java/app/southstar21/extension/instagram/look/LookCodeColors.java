package app.southstar21.extension.instagram.look;

import android.content.Context;
import android.os.Build;
import android.util.Log;

import app.southstar21.extension.instagram.settings.Settings;

import java.io.File;
import java.util.Arrays;

/**
 * Recolors the colors Instagram keeps as literals in code (Compose palettes, a few buttons) or
 * gets as text (a chat theme's colors), which the resource table can't reach. The patch routes
 * those through map once: in static initializers, in a method that builds a style, or right
 * after a chat theme's color is parsed. A call is a binary search in a
 * frozen int array: no allocation, no locks, no settings reads once frozen. The map itself is
 * worked out with the table and saved next to it (see LookEngine); until it is loaded, or when
 * Look is off, every call returns its input.
 */
public final class LookCodeColors {
    private static final String TAG = "southstar21/Look";

    private LookCodeColors() {
    }

    private static final int[] NONE = new int[0];
    /** Sorted RGB keys, and the RGB each becomes. NONE means identity; null means not decided yet. */
    private static volatile int[] keys;
    private static volatile int[] values = NONE;

    /** ARGB in, ARGB out: the same alpha, the recolored RGB if Look has one for it. */
    public static int map(int argb) {
        int[] k = keys;
        if (k == null) k = build();
        if (k.length == 0) return argb;
        int rgb = argb & 0xFFFFFF;
        int i = Arrays.binarySearch(k, rgb);
        return i < 0 ? argb : (argb & 0xFF000000) | values[i];
    }

    /**
     * For a Compose color already packed: ARGB in the high 32 bits (the literal shifted left by 32),
     * the low bits stay.
     */
    public static long mapPacked(long packed) {
        int argb = (int) (packed >>> 32);
        int mapped = map(argb);
        return mapped == argb ? packed : ((long) mapped << 32) | (packed & 0xFFFFFFFFL);
    }

    /** For a long literal holding ARGB in its low 32 bits; the high bits stay. */
    public static long mapLong(long argb) {
        int low = (int) argb;
        int mapped = map(low);
        return mapped == low ? argb : (argb & 0xFFFFFFFF00000000L) | (mapped & 0xFFFFFFFFL);
    }

    /**
     * From the engine once it has loaded a table, or found there is none to load: the map saved
     * with that table, or null. Kept unless an earlier call already loaded one.
     */
    static synchronized void installed(int[][] map) {
        if (keys != null) return;
        if (map == null || map[0].length == 0) freeze(NONE, NONE);
        else freeze(map[0], map[1]);
    }

    /**
     * Before the engine's install (a palette used that early): the saved map for the stored
     * settings, if there is one. Only a definite answer is frozen; while the preferences or the
     * map aren't there yet, this returns identity and a later call tries again.
     */
    private static synchronized int[] build() {
        int[] done = keys;
        if (done != null) return done;
        try {
            if (Build.VERSION.SDK_INT < 30) return freeze(NONE, NONE);
            Context app = Settings.applicationOrNull();
            if (app == null || Settings.preferencesOrNull() == null) return NONE;
            if (!LookPatch.SETTINGS.isActive()) return freeze(NONE, NONE);
            LookSettings.Values v = LookSettings.read(app);
            if (v.isStock()) return freeze(NONE, NONE);
            File file = LookEngine.codeColorsFile(app, v);
            if (file == null || !file.isFile()) {
                // Written with the table; once install is done without one, there is none.
                return LookEngine.installDone() ? freeze(NONE, NONE) : NONE;
            }
            int[][] map = LookEngine.readCodeColors(file);
            if (map == null) return freeze(NONE, NONE);
            Log.d(TAG, "code colors: " + map[0].length + " mapped");
            return freeze(map[0], map[1]);
        } catch (Throwable t) {
            Log.w(TAG, "code colors unavailable", t);
            return freeze(NONE, NONE);
        }
    }

    private static int[] freeze(int[] k, int[] val) {
        values = val;
        keys = k;
        return k;
    }
}
