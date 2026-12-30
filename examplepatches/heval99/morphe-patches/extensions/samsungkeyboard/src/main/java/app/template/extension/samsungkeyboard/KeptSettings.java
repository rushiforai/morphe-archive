package app.template.extension.samsungkeyboard;

import android.app.Application;
import android.content.ContentResolver;
import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

import java.util.Arrays;
import java.util.List;

/**
 * The key-press sound and vibration switches. The keyboard stores both in system settings and plays sound and
 * vibrates from what it reads back, but Android refuses that write to an ordinary app, so switching them did nothing.
 * A refused value is kept here (in storage readable before the first unlock) and answers the later reads; once the
 * system takes a write, it is the only answer again.
 */
final class KeptSettings {
    private static final List<String> KEPT = Arrays.asList("sip_key_feedback_sound", "sip_key_feedback_vibration");
    private static final String FILE = "heval_kept_settings";
    private static volatile SharedPreferences store;

    private KeptSettings() {
    }

    private static SharedPreferences store() {
        SharedPreferences prefs = store;
        if (prefs != null) return prefs;
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (app == null) return null;
            store = prefs = app.createDeviceProtectedStorageContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
            return prefs;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /** The kept value, or null when the system's own answer counts. */
    static Integer get(String name) {
        if (!KEPT.contains(name)) return null;
        SharedPreferences prefs = store();
        return prefs != null && prefs.contains(name) ? (Integer) prefs.getInt(name, 0) : null;
    }

    /** The system refused the write: keeps the value and tells the keyboard's observers. False when not kept. */
    static boolean keep(ContentResolver r, String name, int value) {
        if (!KEPT.contains(name)) return false;
        SharedPreferences prefs = store();
        if (prefs == null) return false;
        prefs.edit().putInt(name, value).apply();
        try {
            r.notifyChange(Settings.System.getUriFor(name), null);
        } catch (RuntimeException e) {
            // The value is kept; the keyboard reads it again when it next starts.
        }
        return true;
    }

    /** The system took the write. */
    static void drop(String name) {
        if (get(name) != null) store().edit().remove(name).apply();
    }
}
