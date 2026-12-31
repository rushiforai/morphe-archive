package app.mapsvoice.extension.maps.display;

import static app.mapsvoice.words.Words.t;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.hardware.display.DisplayManager;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.Display;

import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.settings.RestartPrompt;
import app.mapsvoice.extension.settings.SettingsPage;

/**
 * "Display size" (Maps): Maps' own display density (dpi), for Maps only.
 * <p>
 * Maps lays out its car screens for a window at least 930 dp wide, and a BYD's is narrower at Android's own density. With a
 * lower one, only for Maps, everything on them is drawn smaller and there is more room for the map, also beside another
 * app. Android gives Maps' Application and each of its screens a context to work with; {@link #fit} puts one in front of it
 * that has the chosen density, once for each: a new choice needs a restart of Maps.
 * With nothing chosen: 200 dpi on a 1920x1080 screen at 240 dpi, otherwise Android's.
 * <p>
 * A launcher can show Maps on a display it made itself. If it gave that one a density of its own, Maps keeps to it.
 */
@SuppressWarnings("unused")
public final class DisplaySize {
    public static final String TITLE = "Display size";
    private static final String TAG = "DisplaySize";
    private static final String PREFERENCES = "mapsvoice_display_size";
    private static final String KEY_DPI = "density_dpi";
    /** What can be chosen; 0 keeps the system's density. */
    private static final int[] CHOICES = {0, 200, 180, 160};
    private static final int DEFAULT_DPI = 200;
    /** What was read last, for the log. */
    private static String logged;

    private DisplaySize() {
    }

    /** Turned on by the patch (BYD Settings lists it). */
    public static boolean patched() {
        return false;
    }

    /** Injection point: [given] is what Android gives Maps' Application, or one of its screens, to work with. */
    public static Context fit(Context given) {
        if (given == null) return null;
        try {
            int dpi = inUse(given);
            int now = dpiOf(given.getResources());
            if (dpi == 0 || dpi == now || hasOwnDensity(given, now)) return given;
            Configuration change = new Configuration();
            change.densityDpi = dpi;
            // Android's own way to change something for one part of an app: everything else still comes from [given].
            ContextThemeWrapper fitted = new ContextThemeWrapper(given, 0);
            fitted.applyOverrideConfiguration(change);
            note(dpi + " dpi instead of " + now);
            return fitted;
        } catch (Throwable t) {
            Log.w(TAG, "display size not changed", t);
            return given;
        }
    }

    /** Whether [given] is for a display beside the main one, whose owner gave it another density than the system's. */
    private static boolean hasOwnDensity(Context given, int density) {
        if (density == systemDpi()) return false;
        try {
            return given.getDisplay().getDisplayId() != Display.DEFAULT_DISPLAY;
        } catch (Throwable none) {
            return false;   // no display of its own: Maps' Application
        }
    }

    /** The density to use: the one chosen, or the default for this screen. 0: the system's. */
    static int inUse(Context context) {
        int chosen = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY_DPI, -1);
        return indexOf(chosen) >= 0 ? chosen : byDefault(context);
    }

    private static int byDefault(Context context) {
        // One of Maps' screens can't be asked for a display yet while Android makes it; Maps' Application, there before it, can.
        Context maps = context.getApplicationContext();
        DisplayMetrics screen = new DisplayMetrics();
        (maps == null ? context : maps).getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY).getRealMetrics(screen);
        boolean fullHd = screen.widthPixels == 1920 ? screen.heightPixels == 1080 : screen.widthPixels == 1080 && screen.heightPixels == 1920;
        return fullHd && systemDpi() == DisplayMetrics.DENSITY_HIGH ? DEFAULT_DPI : 0;
    }

    private static int systemDpi() {
        return dpiOf(Resources.getSystem());
    }

    private static int dpiOf(Resources resources) {
        return resources.getConfiguration().densityDpi;
    }

    private static int indexOf(int dpi) {
        for (int i = CHOICES.length - 1; i >= 0; i--) if (CHOICES[i] == dpi) return i;
        return -1;
    }

    private static void note(String text) {
        if (text.equals(logged)) return;
        logged = text;
        Log.i(TAG, "Maps' display size: " + text);
    }

    // BYD Settings.

    public static String summary(Context context) {
        return label(inUse(context), context);
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, "Display", () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            addRows(host, rows);
            return rows;
        });
    }

    /** Its row, on the main page's Display group. */
    public static void addRows(Activity host, List<SettingsPage.Row> rows) {
        int current = inUse(host);
        String[] names = new String[CHOICES.length];
        for (int i = 0; i < names.length; i++) names[i] = CHOICES[i] == 0 ? "Android" : CHOICES[i] + " dpi";
        rows.add(SettingsPage.Row.segmented("Density", t("{0}. Lower: smaller text and buttons, more map. Maps restarts",
                label(current, host)), names, indexOf(current),
                which -> choose(host, CHOICES[which])));
    }

    private static void choose(Activity host, int dpi) {
        // Written to the file before Maps closes (commit): apply() could come too late.
        RestartPrompt.before(host, TITLE, name(dpi), () ->
                host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_DPI, dpi).commit());
    }

    private static String name(int dpi) {
        return dpi == 0 ? t("Android's own, {0} dpi", systemDpi()) : dpi + " dpi";
    }

    /** The choice, and what it is like. */
    private static String label(int dpi, Context context) {
        int shown = dpi == 0 ? systemDpi() : dpi;
        if (dpi == byDefault(context)) return t("{0} (recommended)", name(dpi));
        if (shown > DEFAULT_DPI) return t("{0} (larger: less room for cards in split screen)", name(dpi));
        if (shown == DEFAULT_DPI) return name(dpi);
        return t(shown == CHOICES[CHOICES.length - 1] ? "{0} (smallest)" : "{0} (smaller)", name(dpi));
    }
}
