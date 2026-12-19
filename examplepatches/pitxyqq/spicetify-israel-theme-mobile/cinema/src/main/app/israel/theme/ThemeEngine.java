package app.israel.theme;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Lays an Israel palette over Spotify's colors each time it starts, and makes its pages see-through so
 * the star can turn behind them. It stays out of the way when Spicetify's own Theme colors patch is
 * installed too. Nothing here throws into Spotify: what can't be themed keeps Spotify's colors.
 */
public final class ThemeEngine {
    private static final String TAG = "IsraelCinema";
    private static final String FILE = "israel_theme";
    private static boolean started;
    private static boolean active;
    private static boolean seeThrough;

    private ThemeEngine() {}

    /** The patch makes this return true once every hook that see-through pages need is in place. */
    static boolean hooked() {
        return false;
    }

    /** Injection point: the start of Spotify's Application.onCreate. The main screen calls it too, in case. */
    public static synchronized void start(Context context) {
        if (started) return;
        started = true;
        try {
            if (spicetify()) {
                Log.i(TAG, "Colors are left to Spicetify's Theme colors patch");
                return;
            }
            Application application = (Application) context.getApplicationContext();
            Resources resources = application.getResources();
            Map<String, Integer> roles = new LinkedHashMap<>(theme(context).roles);
            seeThrough = hooked() && preferences(context).getBoolean("behind", true);
            if (seeThrough) {
                // An alpha of 1 rather than 0, so it's never Compose's Color.Transparent.
                roles.computeIfPresent("main", (role, color) -> color & 0xFFFFFF | ComposeTheme.SEE_THROUGH);
                roles.computeIfPresent("card", (role, color) -> color & 0xFFFFFF | 0x40000000);
            }
            // Spotify's own values are read before anything is laid over them.
            Map<String, Integer> stock = new HashMap<>();
            Map<String, Integer> values = new HashMap<>();
            Map<Integer, Integer> table = new TreeMap<>();
            for (String group : SpotifyColors.ROLES.split("\\|")) {
                int colon = group.indexOf(':');
                int color = roles.get(group.substring(0, colon));
                for (String name : group.substring(colon + 1).split(",")) {
                    int id = resources.getIdentifier(name, "color", application.getPackageName());
                    if (id == 0) continue;
                    int own = resources.getColor(id, null);
                    int alpha = ((own >>> 24) * (color >>> 24) + 127) / 255;
                    stock.put(name, own);
                    values.put(name, alpha << 24 | color & 0xFFFFFF);
                    table.put(id, alpha << 24 | color & 0xFFFFFF);
                }
            }
            if (table.isEmpty()) {
                seeThrough = false;
                Log.w(TAG, "None of Spotify's colors were found, so they stay as they are");
                return;
            }
            ThemeTable.load(application, table);
            ThemeTable.applyTo(resources);
            application.registerActivityLifecycleCallbacks(new Loader());
            ComposeTheme.follow(SpotifyColors.COMPOSE, stock);
            ComposeTheme.update(values, seeThrough);
            active = true;
            Log.i(TAG, "Colors: " + theme(context).key + ", " + table.size() + " laid over Spotify's, pages "
                    + (seeThrough ? "see-through" : "solid"));
        } catch (Throwable e) {
            seeThrough = active && seeThrough;
            Log.w(TAG, "The colors could not be loaded", e);
        }
    }

    /** For a screen that was already being created when the engine started. */
    public static void applyTo(Activity activity) {
        if (active) ThemeTable.applyTo(activity.getResources());
    }

    /** Whether this patch sets the colors, rather than Spicetify. */
    public static boolean active() {
        return active;
    }

    /** Whether the hooks for see-through pages are in place, so the star can go behind them. */
    public static boolean canSeeThrough() {
        return active && hooked();
    }

    /** Whether the pages are see-through now. */
    public static boolean seeThrough() {
        return active && seeThrough;
    }

    public static Theme theme(Context context) {
        return Theme.of(preferences(context).getString("theme", ""));
    }

    /** Saves the choice and restarts Spotify, since some of its colors are read only once. */
    public static void choose(Activity activity, Theme theme, boolean behind) {
        preferences(activity).edit().putString("theme", theme.key).putBoolean("behind", behind).commit();
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null || launch.getComponent() == null) return;
        activity.startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
        Runtime.getRuntime().exit(0);
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** Whether Spicetify's Theme colors patch is in this Spotify. */
    private static boolean spicetify() {
        try {
            return (Boolean) Class.forName("app.spicetify.extension.spotify.settings.InstalledPatches")
                    .getMethod("themeColors").invoke(null);
        } catch (ReflectiveOperationException | LinkageError absent) {
            return false;
        }
    }

    /** Lays the colors over each screen's resources before any of its views exist. */
    private static final class Loader implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityPreCreated(Activity activity, Bundle state) {
            try {
                ThemeTable.applyTo(activity.getResources());
            } catch (RuntimeException e) {
                Log.w(TAG, "The colors could not be loaded into " + activity.getClass().getName(), e);
            }
        }

        @Override public void onActivityCreated(Activity activity, Bundle state) {}
        @Override public void onActivityStarted(Activity activity) {}
        @Override public void onActivityResumed(Activity activity) {}
        @Override public void onActivityPaused(Activity activity) {}
        @Override public void onActivityStopped(Activity activity) {}
        @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
        @Override public void onActivityDestroyed(Activity activity) {}
    }
}
