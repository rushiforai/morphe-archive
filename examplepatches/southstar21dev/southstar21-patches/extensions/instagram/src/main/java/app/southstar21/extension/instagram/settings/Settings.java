package app.southstar21.extension.instagram.settings;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Where every patch's settings are stored (the patches themselves are listed in PatchRegistry). */
public final class Settings {
    /** The settings, and only those: what reset puts back and reports describe. */
    private static final String PREFERENCES = "southstar21_patches";
    /** Bookkeeping that isn't a setting (what was seen, the mascot's state): reset leaves it alone. */
    private static final String STATE = "southstar21_patches_state";
    /** The Community sign-in, kept apart from everything else. */
    private static final String ACCOUNT = "southstar21_patches_account";
    /** The garage's own file before the state file took its welcome flag. */
    private static final String OLD_GARAGE = "southstar21_garage";
    // Set last by init(), once the other two are in place.
    private static volatile SharedPreferences preferences;
    private static SharedPreferences state, account;
    private static Context appContext;

    private Settings() {
    }

    public static synchronized void init(Context context) {
        if (preferences == null) {
            Context application = context.getApplicationContext();
            SharedPreferences settings = application.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            state = application.getSharedPreferences(STATE, Context.MODE_PRIVATE);
            account = application.getSharedPreferences(ACCOUNT, Context.MODE_PRIVATE);
            try {
                StorageMigration.migrate(settings, state, account,
                        application.getSharedPreferences(OLD_GARAGE, Context.MODE_PRIVATE));
            } catch (Throwable t) {
                // Tried again on the next start; until then what wasn't moved reads as not there.
                android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Storage migration failed", t);
            }
            appContext = application;
            app.southstar21.extension.shared.community.CommunityApp.init(new app.southstar21.extension.instagram.community.InstagramCommunity());
            preferences = settings;
            MenuLanguage.apply(application);
        }
    }

    static SharedPreferences preferences() {
        if (preferences == null) throw new IllegalStateException("Settings.init() not called");
        return preferences;
    }

    /** The bookkeeping file (see {@link #STATE}), or null while the preferences aren't there. */
    public static SharedPreferences stateOrNull() {
        return preferencesOrNull() != null ? state : null;
    }

    /** The Community sign-in's file (see {@link #ACCOUNT}), or null while the preferences aren't there. */
    public static SharedPreferences accountOrNull() {
        return preferencesOrNull() != null ? account : null;
    }

    /** Like {@link #addChangeListener} for the bookkeeping file. */
    public static boolean addStateChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        SharedPreferences prefs = stateOrNull();
        if (prefs == null) return false;
        prefs.registerOnSharedPreferenceChangeListener(listener);
        return true;
    }

    /**
     * Calls {@code listener} whenever a stored setting changes. The preferences hold
     * listeners weakly, so keep a reference. Returns false if the preferences aren't
     * available yet.
     */
    public static boolean addChangeListener(SharedPreferences.OnSharedPreferenceChangeListener listener) {
        SharedPreferences prefs = preferencesOrNull();
        if (prefs == null) return false;
        prefs.registerOnSharedPreferenceChangeListener(listener);
        return true;
    }

    /**
     * A stored flag that isn't a setting (reset leaves it alone), or {@code compute}'s answer,
     * stored the first time so it never changes after. Null while the preferences aren't there.
     */
    public static Boolean decideOnce(String key, java.util.concurrent.Callable<Boolean> compute) {
        SharedPreferences prefs = stateOrNull();
        if (prefs == null) return null;
        if (prefs.contains(key)) return prefs.getBoolean(key, false);
        boolean value;
        try {
            value = compute.call();
        } catch (Exception e) {
            return null;
        }
        prefs.edit().putBoolean(key, value).apply();
        return value;
    }

    /**
     * Whether Instagram was never updated since it was installed: somebody new, for defaults that
     * only change for them (with {@link #decideOnce}). Throws while that can't be known yet.
     */
    public static boolean freshInstall() throws Exception {
        Context context = applicationOrNull();
        if (context == null) throw new IllegalStateException("No application yet");
        return neverUpdated(context.getPackageManager().getPackageInfo(context.getPackageName(), 0));
    }

    static boolean neverUpdated(android.content.pm.PackageInfo info) {
        return info.lastUpdateTime - info.firstInstallTime < 1000;
    }

    /** A stored set of strings that isn't a setting (reset leaves it alone). Empty if there are no preferences yet. */
    public static java.util.Set<String> storedSet(String key) {
        SharedPreferences prefs = stateOrNull();
        if (prefs == null) return new java.util.HashSet<>();
        java.util.Set<String> stored = prefs.getStringSet(key, null);
        return stored == null ? new java.util.HashSet<>() : new java.util.HashSet<>(stored);
    }

    public static void storeSet(String key, java.util.Set<String> values) {
        SharedPreferences prefs = stateOrNull();
        if (prefs != null) prefs.edit().putStringSet(key, new java.util.HashSet<>(values)).apply();
    }

    /** The application (also for formatting that follows the phone's settings), or null this early. */
    public static Context applicationOrNull() {
        preferencesOrNull();
        return appContext;
    }

    /**
     * Some hooks run before the main activity has focus (e.g. while Instagram builds its tab
     * list), so this loads the preferences from the application if init() hasn't run yet.
     */
    public static SharedPreferences preferencesOrNull() {
        if (preferences == null) {
            try {
                Context app = (Context) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
                if (app != null) init(app);
            } catch (Throwable ignored) {
                // Falls back to the defaults.
            }
        }
        return preferences;
    }

    /** The stored values of some settings, to put them back after a reset. */
    public static final class Snapshot {
        private final Map<String, Object> values = new HashMap<>();

        public Snapshot(List<Setting> settings) {
            Map<String, ?> all = Settings.preferences().getAll();
            for (Setting setting : settings) values.put(setting.key, all.get(setting.key));
        }

        @SuppressWarnings("unchecked")
        public void restore() {
            SharedPreferences.Editor editor = Settings.preferences().edit();
            for (Map.Entry<String, Object> entry : values.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value == null) editor.remove(key);
                else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
                else if (value instanceof Integer) editor.putInt(key, (Integer) value);
                else if (value instanceof Long) editor.putLong(key, (Long) value);
                else if (value instanceof Float) editor.putFloat(key, (Float) value);
                else if (value instanceof String) editor.putString(key, (String) value);
                else if (value instanceof Set) editor.putStringSet(key, (Set<String>) value);
            }
            editor.apply();
        }
    }
}
