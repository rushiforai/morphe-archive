package app.southstar21.extension.youtubemusic.liquidglass;

import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * The adjustable parts of the glass, by key: their ranges and defaults, and what is stored. A look
 * is a map with a value for every key. Only values away from their default are stored, so a patch
 * option chosen later still counts for anything left alone.
 */
public final class GlassLook {
    static final String DROP = "southstar21_style", BLUR = "blur", REFRACTION = "refraction", OPACITY = "opacity",
            VIBRANCY = "vibrancy", EDGE_CLARITY = "edge_clarity", EDGE_COLORS = "edge_colors", SHADOW = "shadow",
            BOTTOM_BLUR = "bottom_blur", EDGE_ONLY = "edge_only",
            HEIGHT = "height", SIDE_MARGIN = "side_margin", BOTTOM_GAP = "bottom_gap",
            ROUNDNESS = "roundness", TAB_INSET = "tab_inset", SELECTION_SHADE = "selection_shade",
            SELECTION_WIDTH = "selection_width", SELECTION_INSET = "selection_inset", DROP_SIZE = "drop_size",
            HAPTICS = "haptics", SONG_OPACITY = "song_opacity", SONG_HEIGHT = "song_height", RING = "ring";

    /** In a garage's maps beside the look's keys: which glass draws it, 1 for Lightweight. */
    static final String LIGHTWEIGHT = "lightweight";

    /** The choices of {@link #RING}. */
    static final int RING_RED = 0, RING_WHITE = 1, RING_OFF = 2;

    /** Before a key in the preferences. */
    static final String PREFIX = "glass_look_";

    /** A value's range and, where no patch option decides it, its default. */
    static final class Range {
        final int min, max, base;

        Range(int min, int max, int base) {
            this.min = min;
            this.max = max;
            this.base = base;
        }

        int clamp(int v) {
            return Math.max(min, Math.min(max, v));
        }
    }

    static final Map<String, Range> RANGES;

    static {
        Map<String, Range> r = new LinkedHashMap<>();
        r.put(DROP, new Range(0, 1, 1));
        r.put(BLUR, new Range(0, 40, 4));
        r.put(REFRACTION, new Range(0, 100, 60));
        r.put(OPACITY, new Range(0, 100, 55));
        r.put(VIBRANCY, new Range(50, 200, 125));
        r.put(EDGE_CLARITY, new Range(0, 100, 55));
        r.put(EDGE_COLORS, new Range(0, 100, 50));
        r.put(SHADOW, new Range(0, 100, 50));
        r.put(BOTTOM_BLUR, new Range(0, 1, 1));
        r.put(EDGE_ONLY, new Range(0, 1, 0));
        // The tabs themselves are 48dp: under 56 their labels would sit on the pill's edge.
        r.put(HEIGHT, new Range(56, 80, 64));
        r.put(SIDE_MARGIN, new Range(0, 24, 8));
        // At least 4dp, so the shadow under the pill has room.
        r.put(BOTTOM_GAP, new Range(4, 24, 8));
        r.put(ROUNDNESS, new Range(10, 100, 100));
        // From 9dp up, a selection of any width here stays inside the pill's ends.
        r.put(TAB_INSET, new Range(9, 24, 9));
        r.put(SELECTION_SHADE, new Range(0, 300, 100));
        r.put(SELECTION_WIDTH, new Range(0, 18, 10));
        r.put(SELECTION_INSET, new Range(0, 10, 4));
        r.put(DROP_SIZE, new Range(100, 150, 130));
        r.put(HAPTICS, new Range(0, 1, 1));
        r.put(SONG_OPACITY, new Range(0, 100, 55));
        // Its buttons are 48dp to the finger.
        r.put(SONG_HEIGHT, new Range(48, 64, 48));
        r.put(RING, new Range(RING_RED, RING_OFF, RING_RED));
        RANGES = Collections.unmodifiableMap(r);
    }

    private GlassLook() {
    }

    /** The default for {@code key}: the patch option's value where there is one. */
    static int defaultOf(String key) {
        Range range = RANGES.get(key);
        switch (key) {
            case DROP:
                return LiquidGlassNavBarPatch.southstar21Style() ? 1 : 0;
            case BLUR:
                return range.clamp(LiquidGlassNavBarPatch.blurRadiusDp());
            case REFRACTION:
                return range.clamp(LiquidGlassNavBarPatch.refractionPercent());
            default:
                return range.base;
        }
    }

    static Map<String, Integer> defaults() {
        Map<String, Integer> look = new HashMap<>();
        for (String key : RANGES.keySet()) look.put(key, defaultOf(key));
        return look;
    }

    /** The look in use: the stored values over the defaults. */
    static Map<String, Integer> stored() {
        Map<String, Integer> look = defaults();
        SharedPreferences prefs = Settings.preferences();
        if (prefs == null) return look;
        for (Map.Entry<String, Range> e : RANGES.entrySet()) {
            int v = prefs.getInt(PREFIX + e.getKey(), look.get(e.getKey()));
            look.put(e.getKey(), e.getValue().clamp(v));
        }
        return look;
    }

    /** Stores {@code look} (keys it leaves out go back to their default) and has the glass read it again. */
    static void store(Map<String, Integer> look) {
        SharedPreferences prefs = Settings.preferences();
        if (prefs == null) return;
        SharedPreferences.Editor edit = prefs.edit();
        for (Map.Entry<String, Range> e : RANGES.entrySet()) {
            Integer v = look.get(e.getKey());
            if (v == null || e.getValue().clamp(v) == defaultOf(e.getKey())) edit.remove(PREFIX + e.getKey());
            else edit.putInt(PREFIX + e.getKey(), e.getValue().clamp(v));
        }
        edit.apply();
        NavbarStyle.reload();
    }

    /** Whether the switch {@code key} is on. */
    static boolean isOn(String key) {
        return stored().get(key) != 0;
    }

    private static void turn(String key, boolean on) {
        Map<String, Integer> look = stored();
        look.put(key, on ? 1 : 0);
        store(look);
    }

    /** The settings menu's switches for the blur along the bottom. */
    public static boolean bottomBlur() {
        return isOn(BOTTOM_BLUR);
    }

    public static void setBottomBlur(boolean on) {
        turn(BOTTOM_BLUR, on);
    }

    public static boolean edgeOnly() {
        return isOn(EDGE_ONLY);
    }

    public static void setEdgeOnly(boolean on) {
        turn(EDGE_ONLY, on);
    }

    /** What's away from the defaults, as "key=value;..."; empty for the default look. For the menu's reset and undo. */
    public static String state() {
        Map<String, Integer> look = stored();
        StringBuilder out = new StringBuilder();
        for (String key : RANGES.keySet()) {
            int v = look.get(key);
            if (v != defaultOf(key)) out.append(key).append('=').append(v).append(';');
        }
        return out.toString();
    }

    /** Puts back what {@link #state} returned; empty (or null) is the default look. */
    public static void restore(String state) {
        Map<String, Integer> look = defaults();
        if (state != null) {
            for (String part : state.split(";")) {
                int eq = part.indexOf('=');
                if (eq <= 0 || !RANGES.containsKey(part.substring(0, eq))) continue;
                try {
                    look.put(part.substring(0, eq), Integer.parseInt(part.substring(eq + 1)));
                } catch (NumberFormatException ignored) {
                    // Not a number: the default stands.
                }
            }
        }
        store(look);
    }
}
