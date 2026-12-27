package app.darkbyte.samsungcapture;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Adds a "Disable share one app" toggle to Samsung Capture settings.
 * <p>
 * When enabled (default): {@link ConsentActivity} uses
 * {@code createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())}
 * on Android 14+, which skips the system picker and records the entire screen directly.
 * <p>
 * When disabled: {@code createScreenCaptureIntent()} is used, showing Android's picker
 * where the user can choose "Share one app" or "Share entire screen".
 * <p>
 * The toggle takes effect immediately without needing an app restart.
 */
public final class EntireScreenOnly {
    static final String KEY = "key_entire_screen_only";

    private static final String TAG = "EntireScreenOnly";

    private EntireScreenOnly() {
    }

    /**
     * Directly inspects the preference XML on disk to bypass multi-process
     * SharedPreferences in-memory caching. Takes effect immediately.
     */
    public static boolean isEntireScreenOnly(Context context) {
        if (context == null) return true;

        try {
            File prefFile = new File(context.getFilesDir().getParentFile(), "shared_prefs/darkbyte.xml");
            if (prefFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(prefFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.contains("name=\"" + ConsentActivity.PREF_ENTIRE_SCREEN_ONLY + "\"")) {
                            return line.contains("value=\"true\"");
                        }
                    }
                }
            }
        } catch (Throwable e) {
            Log.w(TAG, "isEntireScreenOnly direct file read failed: " + e.getMessage());
        }

        return context.getSharedPreferences("darkbyte", Context.MODE_PRIVATE)
                .getBoolean(ConsentActivity.PREF_ENTIRE_SCREEN_ONLY, true);
    }

    /**
     * Called from SettingsFragment.onCreate right after addPreferencesFromResource.
     * Wires up the preference state and a change listener.
     */
    public static void setup(Object fragment) {
        try {
            Context context = (Context) fragment.getClass().getMethod("getContext").invoke(fragment);
            if (context == null) return;

            Method findPref = fragment.getClass().getMethod("findPreference", CharSequence.class);
            Object pref = findPref.invoke(fragment, KEY);
            if (pref == null) return;

            final SharedPreferences prefs = context.getSharedPreferences("darkbyte", Context.MODE_PRIVATE);
            boolean enabled = isEntireScreenOnly(context);

            // Set the initial switch state
            pref.getClass().getMethod("setChecked", boolean.class).invoke(pref, enabled);

            // Listen for external changes to the preference
            prefs.registerOnSharedPreferenceChangeListener(
                    (SharedPreferences sp, String key) -> {
                        if (!ConsentActivity.PREF_ENTIRE_SCREEN_ONLY.equals(key)) return;
                        try {
                            boolean value = sp.getBoolean(key, true);
                            pref.getClass().getMethod("setChecked", boolean.class).invoke(pref, value);
                        } catch (ReflectiveOperationException e) {
                            Log.w(TAG, "sync preference state failed", e);
                        }
                    }
            );

            Class<?> listenerClass = Class.forName(
                    "androidx.preference.Preference$OnPreferenceChangeListener",
                    false,
                    pref.getClass().getClassLoader()
            );

            Object listener = Proxy.newProxyInstance(
                    listenerClass.getClassLoader(),
                    new Class<?>[]{listenerClass},
                    new PreferenceChangeHandler(prefs)
            );

            pref.getClass().getMethod("setOnPreferenceChangeListener", listenerClass).invoke(pref, listener);

        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "entire screen only toggle setup failed", e);
        }
    }

    /**
     * InvocationHandler for {@code Preference.OnPreferenceChangeListener}.
     * Persists the toggle state synchronously via {@code commit()} for immediate disk write.
     */
    private static final class PreferenceChangeHandler implements InvocationHandler {
        private final SharedPreferences prefs;

        PreferenceChangeHandler(SharedPreferences prefs) {
            this.prefs = prefs;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();

            switch (name) {
                case "onPreferenceChange":
                    if (args != null && args.length == 2) {
                        boolean value = args[1] instanceof Boolean && (Boolean) args[1];
                        // Commit immediately to disk for instant cross-process visibility
                        prefs.edit().putBoolean(ConsentActivity.PREF_ENTIRE_SCREEN_ONLY, value).commit();
                        return Boolean.TRUE;
                    }
                    return Boolean.FALSE;

                case "equals":
                    return proxy == args[0];

                case "hashCode":
                    return System.identityHashCode(proxy);

                case "toString":
                    return "EntireScreenOnlyListener";

                default:
                    Class<?> returnType = method.getReturnType();
                    if (returnType == boolean.class) return Boolean.FALSE;
                    if (returnType == int.class) return 0;
                    if (returnType == long.class) return 0L;
                    if (returnType == float.class) return 0f;
                    if (returnType == double.class) return 0.0;
                    return null;
            }
        }
    }
}
