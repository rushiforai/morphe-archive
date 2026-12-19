package app.mapsvoice.extension.maps.display;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Point;
import android.hardware.display.DisplayManager;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import android.view.Display;

import java.util.ArrayList;
import java.util.List;

import app.mapsvoice.extension.settings.SettingsPage;

/**
 * "Display size" (Maps): Maps' own display density (dpi), for Maps only. Based on fangkampanat's UI density
 * (github.com/fangkampanat/google-maps-automotive-patches, GPL-3.0); thanks to him for it and for the values.
 * <p>
 * Maps' car layout expects a window of about 930 dp or more. A lower density for Maps only makes its screens smaller
 * and its window wider in dp (more room for the map, cards that fit in split screen), without changing other apps or
 * the system. The choice is kept in Maps' preferences and applied when Maps' Application and its activities attach
 * their base context, so a new choice applies after Maps restarts. With nothing chosen: 200 dpi on the screen it was
 * tried on (1920x1080 at 240 dpi, the BYD Dolphin's), the system's density elsewhere.
 * <p>
 * On another display (such as a launcher's virtual display) a density the display's owner set is kept; a display at
 * the system density gets the chosen one, as the main display does.
 */
@SuppressWarnings("unused")
public final class DisplaySize {
    public static final String TITLE = "Display size";
    private static final String TAG = "DisplaySize";
    private static final String PREFERENCES = "mapsvoice_display_size";
    private static final String KEY_DPI = "density_dpi";
    /** 0 keeps the system's density. */
    private static final int[] CHOICES = {0, 200, 180, 160};
    /** The default on the tried screen only. */
    private static final int DEFAULT_DPI = 200;
    private static final int TRIED_LONG_PX = 1920, TRIED_SHORT_PX = 1080, TRIED_SYSTEM_DPI = 240;
    private static volatile int defaultDpi = -1;
    private static boolean logged;

    private DisplaySize() {
    }

    /** Turned on by the patch (BYD Settings lists it). */
    public static boolean patched() {
        return false;
    }

    /** The chosen density, the default when nothing is chosen; 0 for the system's. */
    static int chosenDpi(Context context) {
        try {
            SharedPreferences preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            if (!preferences.contains(KEY_DPI)) return defaultDpi(context);
            int value = preferences.getInt(KEY_DPI, 0);
            for (int choice : CHOICES) if (choice == value) return value;
            Log.w(TAG, "unknown stored density " + value);
        } catch (Throwable t) {
            Log.w(TAG, "could not read the display size", t);
        }
        return defaultDpi(context);
    }

    /** Without a choice: 200 on the tried screen (1920x1080 at 240 dpi), else 0 (the system's). */
    static int defaultDpi(Context context) {
        int value = defaultDpi;
        if (value >= 0) return value;
        int system = Resources.getSystem().getConfiguration().densityDpi;
        Point size = new Point();
        try {
            DisplayManager displays = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
            Display display = displays == null ? null : displays.getDisplay(Display.DEFAULT_DISPLAY);
            if (display != null) display.getRealSize(size);
        } catch (Throwable t) {
            Log.w(TAG, "could not read the screen size", t);
        }
        value = Math.max(size.x, size.y) == TRIED_LONG_PX && Math.min(size.x, size.y) == TRIED_SHORT_PX
                && system == TRIED_SYSTEM_DPI ? DEFAULT_DPI : 0;
        defaultDpi = value;
        Log.i(TAG, "default display size " + (value > 0 ? value + " dpi" : "system") + " (screen " + size.x + "x"
                + size.y + " at " + system + " dpi)");
        return value;
    }

    /** Injection point: the start of Maps' Application attachBaseContext. */
    public static Context wrap(Context base) {
        return configured(base, true);
    }

    /**
     * Injection point: the first attachBaseContext in Maps' activities' hierarchy. The activity keeps its own context
     * as its base and takes only the resources, assets and theme of the configured one, so a move to another display
     * still reaches the context its windows use.
     */
    public static Context wrapActivity(Context base) {
        Context configured = configured(base, base == null || appliesHere(base));
        if (configured == base || configured == null) return configured;
        return new Configured(base, configured);
    }

    private static Context configured(Context base, boolean apply) {
        if (base == null || !apply) return base;
        try {
            int target = chosenDpi(base);
            if (target <= 0) return base;
            int now = base.getResources().getConfiguration().densityDpi;
            if (now == target) return base;
            Configuration override = new Configuration();
            override.densityDpi = target;
            Context wrapped = base.createConfigurationContext(override);
            if (!logged) {
                logged = true;
                Log.i(TAG, "display size " + target + " dpi (system " + now + " dpi)");
            }
            return wrapped;
        } catch (Throwable t) {
            Log.w(TAG, "could not apply the display size", t);
            return base;
        }
    }

    /** Always on the main display; on another only while it is at the system density (else its owner set one). */
    private static boolean appliesHere(Context base) {
        try {
            Display display = base.getDisplay();
            if (display == null || display.getDisplayId() == Display.DEFAULT_DISPLAY) return true;
            return base.getResources().getConfiguration().densityDpi
                    == Resources.getSystem().getConfiguration().densityDpi;
        } catch (Throwable t) {
            return true;   // no display yet (older Android): as the main display
        }
    }

    /** An activity's own context with the resources of the configured one. */
    private static final class Configured extends ContextWrapper {
        private final Context configured;

        Configured(Context base, Context configured) {
            super(base);
            this.configured = configured;
        }

        @Override
        public Resources getResources() {
            return configured.getResources();
        }

        @Override
        public AssetManager getAssets() {
            return configured.getAssets();
        }

        @Override
        public Resources.Theme getTheme() {
            return configured.getTheme();
        }
    }

    // BYD Settings.

    public static String summary(Context context) {
        return label(chosenDpi(context), context);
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
        int current = chosenDpi(host), chosen = 0;
        String[] labels = new String[CHOICES.length];
        for (int i = 0; i < CHOICES.length; i++) {
            labels[i] = CHOICES[i] > 0 ? CHOICES[i] + " dpi" : "System";
            if (CHOICES[i] == current) chosen = i;
        }
        rows.add(SettingsPage.Row.segmented("Density", label(current, host)
                + ". Lower: smaller text and buttons, more map. Maps restarts", labels, chosen,
                which -> confirmRestart(host, CHOICES[which])));
    }

    private static void choose(Activity host) {
        int current = chosenDpi(host);
        String[] labels = new String[CHOICES.length];
        int checked = 0;
        for (int i = 0; i < CHOICES.length; i++) {
            labels[i] = label(CHOICES[i], host).replace(" · ", ": ");
            if (CHOICES[i] == current) checked = i;
        }
        SettingsPage.choose(host, null, "Density", labels, checked, which -> {
            if (CHOICES[which] != current) confirmRestart(host, CHOICES[which]);
        });
    }

    private static void confirmRestart(Activity host, int dpi) {
        new AlertDialog.Builder(host, SettingsPage.alertTheme(host))
                .setTitle(TITLE)
                .setMessage("Maps restarts to use " + label(dpi, host).split(" · ")[0] + ". Active navigation stops.")
                .setPositiveButton("Restart", (dialog, which) -> {
                    // commit, not apply: the process ends right after.
                    host.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putInt(KEY_DPI, dpi).commit();
                    restart(host);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static String label(int dpi, Context context) {
        int system = Resources.getSystem().getConfiguration().densityDpi;
        String name = dpi > 0 ? dpi + " dpi" : "System (" + system + " dpi)";
        int shown = dpi > 0 ? dpi : system;
        String hint = dpi == defaultDpi(context) ? "default"
                : shown > DEFAULT_DPI ? "larger, cards may not fit in split screen"
                : shown == CHOICES[CHOICES.length - 1] ? "smallest"
                : shown < DEFAULT_DPI ? "smaller" : null;
        return hint == null ? name : name + " · " + hint;
    }

    private static void restart(Activity host) {
        try {
            Intent launch = host.getPackageManager().getLaunchIntentForPackage(host.getPackageName());
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                PendingIntent pending = PendingIntent.getActivity(host, 0, launch,
                        PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                AlarmManager alarms = (AlarmManager) host.getSystemService(Context.ALARM_SERVICE);
                if (alarms != null) alarms.set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 500, pending);
            }
        } catch (Throwable t) {
            Log.w(TAG, "restart scheduling failed", t);
        }
        host.finishAffinity();
        Process.killProcess(Process.myPid());
    }
}
