package app.nexyr.extension.gboard;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;

/**
 * The settings of these patches, changed on their page in Gboard's settings. The values picked in
 * the patches' options are the defaults. Kept in device protected storage: the keyboard runs before
 * the phone is unlocked.
 */
public final class NexyrSettings {
    static final String FILE = "nexyr_patches";

    static final String SPEED = "speed";
    static final String START = "start";
    static final String LINEAR = "linear";
    static final String ACTIVATION = "activation";
    static final String ANY_KEY = "any_key";
    static final String HOLD_SYMBOLS = "hold_symbols";
    static final String EDGE_LINES = "edge_lines";
    static final String SHIFT_SELECT = "shift_select";
    static final String SHIFT_DELETE = "shift_delete";

    private static volatile Context context;
    private static volatile SharedPreferences prefs;
    private static WeakReference<InputMethodService> ime = new WeakReference<>(null);

    private NexyrSettings() {
    }

    /** Gives a context, and the keyboard service when it is one, from any view of the keyboard. */
    static void from(View view) {
        if (view == null) return;
        Context c = view.getContext();
        if (context == null && c != null) context = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        if (ime.get() == null) {
            for (Context w = c; w instanceof ContextWrapper; w = ((ContextWrapper) w).getBaseContext()) {
                if (w instanceof InputMethodService) {
                    ime = new WeakReference<>((InputMethodService) w);
                    break;
                }
            }
        }
    }

    /** The editor the keyboard types in, or null. */
    static InputConnection connection() {
        InputMethodService service = ime.get();
        return service == null ? null : service.getCurrentInputConnection();
    }

    static SharedPreferences prefs() {
        SharedPreferences p = prefs;
        if (p != null) return p;
        Context c = context;
        if (c == null) c = currentApplication();
        if (c == null) return null;
        try {
            p = c.createDeviceProtectedStorageContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
            prefs = p;
            return p;
        } catch (Throwable t) {
            return null;
        }
    }

    static int getInt(String key, int defaultValue) {
        SharedPreferences p = prefs();
        try {
            return p == null ? defaultValue : p.getInt(key, defaultValue);
        } catch (Throwable t) {
            return defaultValue;
        }
    }

    static boolean getBool(String key, boolean defaultValue) {
        SharedPreferences p = prefs();
        try {
            return p == null ? defaultValue : p.getBoolean(key, defaultValue);
        } catch (Throwable t) {
            return defaultValue;
        }
    }

    static void putInt(String key, int value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putInt(key, value).apply();
    }

    static void putBool(String key, boolean value) {
        SharedPreferences p = prefs();
        if (p != null) p.edit().putBoolean(key, value).apply();
    }

    static void use(Context c) {
        if (context == null && c != null) context = c.getApplicationContext() != null ? c.getApplicationContext() : c;
    }

    private static Context currentApplication() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
