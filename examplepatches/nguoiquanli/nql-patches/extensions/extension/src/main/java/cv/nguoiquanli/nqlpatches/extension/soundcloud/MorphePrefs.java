package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collection;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Shared preferences store for all Morphe SoundCloud patches.
 */
@SuppressWarnings("unused")
public final class MorphePrefs {

    public static final String PREFS_NAME = "morphe_patches_prefs";

    public interface Listener {
        void onMorphePrefChanged(String key);
    }

    private static final CopyOnWriteArrayList<Listener> LISTENERS = new CopyOnWriteArrayList<>();
    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private MorphePrefs() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        appContext = app;
        if (prefs == null) {
            synchronized (MorphePrefs.class) {
                if (prefs == null) {
                    SharedPreferences state = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
                    SharedPreferences legacy = app.getSharedPreferences("nql_soundcloud", Context.MODE_PRIVATE);
                    if (!state.contains("lg_enabled") && legacy.contains("glass"))
                        state.edit().putBoolean("lg_enabled",legacy.getBoolean("glass",true)).apply();
                    if (!state.contains("viz_enabled") && legacy.contains("visualizer"))
                        state.edit().putBoolean("viz_enabled",legacy.getBoolean("visualizer",true)).apply();
                    prefs = state;
                }
            }
        }
    }

    public static SharedPreferences raw() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        Context ctx = appContext;
        if (ctx != null) {
            init(ctx);
            return prefs;
        }
        return null;
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static void addListener(Listener listener) {
        if (listener != null) LISTENERS.addIfAbsent(listener);
    }

    public static void removeListener(Listener listener) {
        if (listener != null) LISTENERS.remove(listener);
    }

    public static boolean getBoolean(String key, boolean def) {
        SharedPreferences p = raw();
        return p != null ? p.getBoolean(key, def) : def;
    }

    public static int getInt(String key, int def) {
        SharedPreferences p = raw();
        return p != null ? p.getInt(key, def) : def;
    }

    public static float getFloat(String key, float def) {
        SharedPreferences p = raw();
        return p != null ? p.getFloat(key, def) : def;
    }

    public static String getString(String key, String def) {
        SharedPreferences p = raw();
        if (p == null) return def;
        String v = p.getString(key, def);
        return v != null ? v : def;
    }

    public static void putBoolean(String key, boolean value) {
        SharedPreferences p = raw();
        if (p == null) return;
        p.edit().putBoolean(key, value).apply();
        notifyChanged(key);
    }

    public static void putInt(String key, int value) {
        SharedPreferences p = raw();
        if (p == null) return;
        p.edit().putInt(key, value).apply();
        notifyChanged(key);
    }

    public static void putFloat(String key, float value) {
        SharedPreferences p = raw();
        if (p == null) return;
        p.edit().putFloat(key, value).apply();
        notifyChanged(key);
    }

    public static void putString(String key, String value) {
        SharedPreferences p = raw();
        if (p == null) return;
        p.edit().putString(key, value).apply();
        notifyChanged(key);
    }

    public static void notifyChanged(String key) {
        for (Listener l : LISTENERS) {
            try {
                l.onMorphePrefChanged(key);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void notifyBatchChanged(Collection<String> keys) {
        if (keys == null) return;
        for (String key : keys) {
            notifyChanged(key);
        }
    }
}