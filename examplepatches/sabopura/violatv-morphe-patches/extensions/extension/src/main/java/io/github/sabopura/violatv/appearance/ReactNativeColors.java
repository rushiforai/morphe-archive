package io.github.sabopura.violatv.appearance;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.os.Bundle;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * Feature interface.nocturne_react_native: Nocturne for the screens Twitch draws with React Native (on some accounts
 * Home, Browse, a category's or a channel's page). Their colours come from the design tokens in Twitch's React Native
 * bundle, the values its Compose palettes hold too, and reach Android at three places whose names React Native keeps:
 * a view's background colour, its border colours, and the colour spans of its text. While Nocturne is on when the app
 * starts, every colour through them is changed by value as ComposePalettes changes Twitch's palettes (its night or day
 * table, by the mode of the app's screens), keeping its own alpha. The purple fills Twitch puts white text on take
 * Nocturne's deeper accent instead of the light one (darker still hovered and pressed), so the white stays readable: the colours of a fill and of the text
 * on it reach Android apart. Every other colour (white, black, status, categories) stays. Nocturne off, nothing changes.
 * Type, corners, spacing and the icons (drawn as SVG) come by other ways and stay Twitch's.
 */
public final class ReactNativeColors {
    private static final int FEATURE = Features.INTERFACE_NOCTURNE_REACT_NATIVE;
    /** Twitch's purples its React Native screens put white text on (a button, hovered, pressed), by night. */
    static final int[] WHITE_ON = {0x9147FF, 0x772CE8, 0x5C16C5};
    /** Nocturne's deeper accents at the same places: a button, hovered, pressed, so pressing still shows. */
    static final int[] DEEPS = {Nocturne.DEEP, 0xFF6E5AB6, 0xFF5F4CA6};

    /**
     * Whether Nocturne was on when the app started: the app's screens keep the look they started with. Written last in
     * start(), so React Native's threads that read it true also see the tables.
     */
    static volatile boolean on;
    /** The app, whose mode stands for its screens until one is made. */
    static Application app;
    /** The latest of the app's screens (not ViolaTV's own) made or come back: React Native draws in its mode. */
    static volatile WeakReference<Activity> shown = new WeakReference<>(null);
    /** Each mode's table: Twitch's colours (RGB, ascending), and at the same places Nocturne's. */
    static int[][] nightTable;
    static int[][] dayTable;

    private ReactNativeColors() {
    }

    /** From the app's start (see AppStart): while Nocturne is on, sets up the tables and follows the screens' mode. */
    public static void start(Application app) {
        if (!Nocturne.on()) return;
        Map<Integer, Integer> nights = new TreeMap<>(ComposePalettes.NIGHT);
        for (int i = 0; i < WHITE_ON.length; i++) nights.put(WHITE_ON[i], DEEPS[i] & 0xFFFFFF);
        nightTable = pairs(nights);
        dayTable = pairs(new TreeMap<>(ComposePalettes.DAY));
        ReactNativeColors.app = app;
        app.registerActivityLifecycleCallbacks(new Screens());
        on = true;
    }

    /** [colours] (sorted by key) as two arrays: the keys, and their values at the same places. */
    static int[][] pairs(Map<Integer, Integer> colours) {
        int[] from = new int[colours.size()];
        int[] to = new int[colours.size()];
        int i = 0;
        for (Map.Entry<Integer, Integer> colour : colours.entrySet()) {
            from[i] = colour.getKey();
            to[i++] = colour.getValue();
        }
        return new int[][] {from, to};
    }

    /**
     * Whether the app's screens are in dark mode, read anew each time from the screen shown: Twitch's screens take a
     * change of the phone's dark mode without being made anew (their manifest says they handle it), so no callback
     * of a screen tells of it, and the screen's own mode, not the app's, is the one Twitch's own theme setting sets.
     */
    static boolean night() {
        Activity screen = shown.get();
        return dark((screen != null ? screen.getResources() : app.getResources()).getConfiguration());
    }

    static boolean dark(Configuration configuration) {
        return (configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Called in place of Number.intValue() where React Native reads a colour: a view's background (twice: whether it
     * is any, and which) and a text span's. The colour [number] holds, Nocturne's where it has one.
     */
    public static int color(Object number) {
        int[][] table = null;
        try {
            table = table();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        int color = ((Number) number).intValue();
        return table == null ? color : nocturne(color, table);
    }

    /** Called in place of React Native's border drawable's setBorderColor: sets [edge] of [drawable] to Nocturne's [color]. */
    public static void border(Object drawable, Object edge, Integer color) {
        Integer shown = color;
        try {
            int[][] table = table();
            if (table != null && color != null) {
                int nocturne = nocturne(color, table);
                if (nocturne != color) shown = nocturne;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        setBorder(drawable, edge, shown);
    }

    /** Bridge: the patch fills it with a call of React Native's BorderDrawable.setBorderColor(edge, color). */
    static void setBorder(Object drawable, Object edge, Integer color) {
    }

    /**
     * The table of the screens' mode (the mode read once, so a change of it never pairs one mode's colours with the
     * other's), or null while the feature is off or stopped. Throws when the tables are not whole or the mode can't be
     * read, which stops it.
     */
    static int[][] table() {
        if (!on || Guard.failed(FEATURE)) return null;
        int[][] table = night() ? nightTable : dayTable;
        if (table[0].length != table[1].length) throw new IllegalStateException("a colour table is not whole");
        return table;
    }

    /** Nocturne's [color] by [table]: a Twitch colour the table has takes its counterpart, with [color]'s alpha. */
    static int nocturne(int color, int[][] table) {
        // A transparent colour shows nothing, whatever its RGB.
        if (color >>> 24 == 0) return color;
        int at = Arrays.binarySearch(table[0], color & 0xFFFFFF);
        return at < 0 ? color : color & 0xFF000000 | table[1][at];
    }

    /** Keeps the app's screen shown (not ViolaTV's own, whose mode may differ), whose mode React Native draws in. */
    static final class Screens implements Application.ActivityLifecycleCallbacks {
        static void follow(Activity activity) {
            try {
                if (activity.getClass().getName().startsWith("io.github.sabopura.violatv.")) return;
                shown = new WeakReference<>(activity);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        @Override
        public void onActivityPreCreated(Activity activity, Bundle saved) {
            follow(activity);
        }

        @Override
        public void onActivityResumed(Activity activity) {
            follow(activity);
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle saved) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
