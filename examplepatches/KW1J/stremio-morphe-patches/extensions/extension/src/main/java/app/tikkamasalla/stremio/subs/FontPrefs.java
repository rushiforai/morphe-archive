package app.tikkamasalla.stremio.subs;

import android.content.Context;
import android.content.SharedPreferences;

/** Subtitle font folder settings, stored in a dedicated file so Stremio keys are never touched. */
public final class FontPrefs {
    public static final String FILE = "subfont_prefs";
    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_FOLDER = "folder";

    private FontPrefs() {
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        try {
            return prefs(context).getBoolean(KEY_ENABLED, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Chosen folder (absolute path) or null. */
    public static String folder(Context context) {
        try {
            String f = prefs(context).getString(KEY_FOLDER, null);
            return f == null || f.isEmpty() ? null : f;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void setFolder(Context context, String path) {
        prefs(context).edit().putString(KEY_FOLDER, path).putBoolean(KEY_ENABLED, true).commit();
    }

    public static void setEnabled(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_ENABLED, on).commit();
    }

    public static void reset(Context context) {
        prefs(context).edit().clear().commit();
    }
}
