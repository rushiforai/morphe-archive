package app.fontism.extension.brave;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.os.Build;

import java.util.HashMap;
import java.util.Map;

/**
 * Dark theme colors. The patch lists Brave's dark surface and accent colour resource ids in
 * two arrays. Brave's own colour resources loader creator (the one Material You uses) turns the
 * overrides into one ResourcesLoader, which every Brave activity adds to its resources.
 */
public final class BravePureBlack {
    static final int DEFAULT_BACKGROUND = 0xff000000;

    private static final String PREFS = "brave_pure_black";
    private static final String ENABLED = "enabled";
    private static final String BACKGROUND = "background";
    private static final String ACCENT = "accent";
    private static final String SURFACES = "fontism_pure_black_surfaces";
    private static final String ACCENTS = "fontism_pure_black_accents";

    // Settings changes restart Brave, so one loader serves the whole process.
    private static Object loader;
    private static volatile boolean flat;

    private BravePureBlack() {}

    /**
     * The loader built earlier in this process, or null when the theme does not apply to this
     * activity or no loader exists yet.
     */
    public static Object cachedLoader(Activity activity) {
        if (!active(activity)) {
            flat = false;
            return null;
        }
        return loader;
    }

    /** Colour overrides to build the loader from, or null when the theme does not apply. */
    public static Map<Integer, Integer> colors(Activity activity) {
        try {
            if (!active(activity)) return null;
            Map<Integer, Integer> colors = new HashMap<>();
            put(activity, SURFACES, background(activity), colors);
            Integer accent = accent(activity);
            if (accent != null) put(activity, ACCENTS, accent, colors);
            return colors.isEmpty() ? null : colors;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void remember(Object created) {
        loader = created;
    }

    /** Adds the loader to this activity's resources. */
    public static void attach(Activity activity, Object created) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return;
        try {
            activity.getResources().addLoaders((ResourcesLoader) created);
            flat = true;
        } catch (Throwable ignored) {
            // Brave keeps its own colours.
        }
    }

    /** True while pure black is applied: surfaces stay flat instead of greying with elevation. */
    public static boolean flatSurfaces() {
        return flat;
    }

    /** Brave's wallpaper colours would repaint the surfaces, so they stay off while active. */
    public static boolean allowDynamicColors(Activity activity, boolean enabled) {
        return enabled && !active(activity);
    }

    private static boolean active(Activity activity) {
        try {
            if (!supported() || !enabled(activity)) return false;
            return (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Summary under Settings > Appearance > Dark theme colors. */
    public static String summary() {
        Context context = BraveStrings.application();
        boolean on = context != null && supported() && enabled(context);
        return on ? BraveStrings.get(context, "fontism_on", "On")
                : BraveStrings.get(context, "fontism_off", "Off");
    }

    static boolean supported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
    }

    static boolean enabled(Context context) {
        return preferences(context).getBoolean(ENABLED, false);
    }

    static int background(Context context) {
        return preferences(context).getInt(BACKGROUND, DEFAULT_BACKGROUND) | 0xff000000;
    }

    /** Null keeps Brave's own accent. */
    static Integer accent(Context context) {
        SharedPreferences preferences = preferences(context);
        return preferences.contains(ACCENT) ? preferences.getInt(ACCENT, 0) | 0xff000000 : null;
    }

    static void setEnabled(Context context, boolean enabled) {
        preferences(context).edit().putBoolean(ENABLED, enabled).commit();
    }

    static void setBackground(Context context, int color) {
        preferences(context).edit().putInt(BACKGROUND, color | 0xff000000).commit();
    }

    static void setAccent(Context context, Integer color) {
        SharedPreferences.Editor editor = preferences(context).edit();
        if (color == null) editor.remove(ACCENT);
        else editor.putInt(ACCENT, color | 0xff000000);
        editor.commit();
    }

    private static void put(Context context, String array, int color, Map<Integer, Integer> colors) {
        Resources resources = context.getResources();
        int id = resources.getIdentifier(array, "array", context.getPackageName());
        if (id == 0) return;
        // Resource ids, not @color references: a reference would resolve to its final target,
        // which can be a framework colour that the loader cannot override.
        for (int resource : resources.getIntArray(id)) {
            if ((resource >>> 24) == 0x7f) colors.put(resource, color);
        }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
