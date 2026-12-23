/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.os.Build;
import android.util.SparseArray;
import android.util.SparseIntArray;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.Arrays;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram's built-in themes in the colors Android 12 and up take from the phone's wallpaper.
 *
 * <p>Telegram works out the colors in use once, when a theme or its accent is applied, and answers
 * every later question from that set. The set comes here just before it's put to use, and
 * {@link PaletteColors} moves it into the phone's palette, each color as light as it was. Nothing is
 * installed or saved: with the switch off the set is Telegram's own.
 *
 * <p>A key a theme leaves out isn't in the set. Telegram answers it from another key or from its
 * classic theme, whatever the set says, so the whole list is worked out here too and
 * {@link #color} answers from it.
 *
 * <p>A theme installed from a file keeps its own colors, the way AMOLED black leaves it alone.
 * Avatars, chart lines, calls and what's drawn straight on a chat's wallpaper stay as they are.
 */
public final class DynamicColors {
    private DynamicColors() {}

    /** One finished set of Telegram's, and the palette's color for every key, 0 where Telegram's stays. */
    private static final class Painted {
        final SparseIntArray set;
        final int[] colors;
        final PaletteColors palette;

        Painted(SparseIntArray set, int[] colors, PaletteColors palette) {
            this.set = set;
            this.colors = colors;
            this.palette = palette;
        }
    }

    /** What {@link #color} answers from, or null while Telegram's own colors are in use. */
    @Nullable private static volatile Painted painted;

    /** The palette the colors in use were last worked out from, or 0 before the switch did anything. */
    private static volatile int lastPalette;

    /** Telegram's name for each color id, looked up once. */
    @Nullable private static volatile String[] names;

    /** Fewer named colors than this means Telegram was asked before it numbered them. */
    private static final int ENOUGH = 300;

    /** The phone's palette and Telegram's own colors, apart from the hooks so a test can stand in for both. */
    static class Source {
        boolean supported() {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        }

        /** The phone's accent, then its gray, each from lightest to darkest. */
        int[][] palette(Context context) {
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? DynamicColors.palette(context) : new int[2][0];
        }

        @Nullable
        SparseArray<?> names() {
            return colorNames();
        }

        int telegram(SparseIntArray set, int key) {
            return telegramColor(set, key);
        }

        void workOutAgain() {
            refresh();
        }
    }

    static Source source = new Source();

    /** Whether this phone takes colors from its wallpaper. */
    public static boolean supported() {
        return source.supported();
    }

    /**
     * Called with each set of colors Telegram finished, before it's put to use.
     *
     * @param set Telegram's color ids mapped to colors, changed in place
     * @param asset the built-in theme's asset, such as day.attheme, or null for a theme file
     */
    public static void recolor(SparseIntArray set, String asset) {
        HookStatus.invoked(FamilyNames.DYNAMIC_COLORS);
        Painted next = null;
        try {
            if (set != null && supported() && active()) {
                int[][] palette = source.palette(Utils.getContext());
                lastPalette = Arrays.deepHashCode(palette) | 1;
                if (asset != null) next = paint(set, palette);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DYNAMIC_COLORS, "theme colors", failure);
        }
        painted = next;
        if (next != null) HookStatus.counted(FamilyNames.DYNAMIC_COLORS, "theme in the phone's colors");
    }

    /**
     * Asked first for every color Telegram looks up, with the set it's looking in. It runs for each
     * color on each draw, so it reads one field and an array.
     *
     * @return the color, or 0 to let Telegram answer
     */
    public static int color(SparseIntArray set, int key) {
        Painted now = painted;
        return now == null || now.set != set || key < 0 || key >= now.colors.length ? 0 : now.colors[key];
    }

    /** Called with each of the four greens Telegram draws the classic chat background from. */
    public static int wallpaper(int color) {
        Painted now = painted;
        return now == null ? color : now.palette.color("chat_wallpaper", color);
    }

    /**
     * Called as each Telegram screen is created. Android creates them again when the wallpaper gives
     * the phone new colors, but Telegram keeps the ones it worked out, so it works them out again.
     */
    public static void screenCreated() {
        if (lastPalette == 0 || !supported()) return;
        try {
            if (!PatchFamily.DYNAMIC_COLORS.inBuild() || !active()) return;
            if ((Arrays.deepHashCode(source.palette(Utils.getContext())) | 1) == lastPalette) return;
            source.workOutAgain();
            HookStatus.counted(FamilyNames.DYNAMIC_COLORS, "new phone colors taken");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DYNAMIC_COLORS, "new phone colors", failure);
        }
    }

    private static boolean active() {
        return Utils.settingsReady() && Settings.DYNAMIC_COLORS.get();
    }

    /** Works out every color, then changes the ones the set holds. Nothing in the set changes unless all of it worked. */
    @Nullable
    private static Painted paint(SparseIntArray set, int[][] palette) {
        String[] keys = names();
        if (keys == null) return null;
        int accent = 0, bubble = 0;
        int[] stock = new int[keys.length];
        for (int id = 0; id < keys.length; id++) {
            if (PaletteColors.kept(keys[id])) continue;
            stock[id] = source.telegram(set, id);
            if (PaletteColors.ACCENT.equals(keys[id])) accent = stock[id];
            else if ("chat_outBubble".equals(keys[id])) bubble = stock[id];
        }
        PaletteColors colors = new PaletteColors(palette[0], palette[1], accent, bubble);
        int[] all = colors.all(keys, stock);
        for (int id = 0; id < all.length; id++) if (all[id] != 0 && set.indexOfKey(id) >= 0) set.put(id, all[id]);
        return new Painted(set, all, colors);
    }

    @Nullable
    private static String[] names() {
        String[] known = names;
        if (known != null) return known;
        SparseArray<?> map = source.names();
        if (map == null || map.size() < ENOUGH) {
            HookStatus.missingMember(FamilyNames.DYNAMIC_COLORS, "theme keys", "Theme", "names");
            return null;
        }
        String[] found = new String[map.keyAt(map.size() - 1) + 1];
        for (int i = 0; i < map.size(); i++) found[map.keyAt(i)] = String.valueOf(map.valueAt(i));
        names = found;
        return found;
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private static int[][] palette(Context context) {
        int[][] ids = {{
                android.R.color.system_accent1_0, android.R.color.system_accent1_10, android.R.color.system_accent1_50,
                android.R.color.system_accent1_100, android.R.color.system_accent1_200, android.R.color.system_accent1_300,
                android.R.color.system_accent1_400, android.R.color.system_accent1_500, android.R.color.system_accent1_600,
                android.R.color.system_accent1_700, android.R.color.system_accent1_800, android.R.color.system_accent1_900,
                android.R.color.system_accent1_1000,
        }, {
                android.R.color.system_neutral1_0, android.R.color.system_neutral1_10, android.R.color.system_neutral1_50,
                android.R.color.system_neutral1_100, android.R.color.system_neutral1_200, android.R.color.system_neutral1_300,
                android.R.color.system_neutral1_400, android.R.color.system_neutral1_500, android.R.color.system_neutral1_600,
                android.R.color.system_neutral1_700, android.R.color.system_neutral1_800, android.R.color.system_neutral1_900,
                android.R.color.system_neutral1_1000,
        }};
        for (int[] ramp : ids) for (int i = 0; i < ramp.length; i++) ramp[i] = context.getColor(ramp[i]);
        return ids;
    }

    /** Forgets what was worked out, for a test. */
    static void forget() {
        painted = null;
        lastPalette = 0;
        names = null;
    }

    /** Telegram's color ids mapped to their names. Replaced with Telegram's own list when patching. */
    public static SparseArray<?> colorNames() { return null; }

    /** What Telegram answers for a color in a set. Replaced with Telegram's own lookup when patching. */
    public static int telegramColor(SparseIntArray set, int key) { return 0; }

    /** Has Telegram work out the colors in use again. Replaced with Telegram's own refresh when patching. */
    public static void refresh() { }
}
