package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.UserManager;

import java.util.function.Function;

public final class GboardPatchesSettings {
    public static final String PREF_FILE = "gboard_patches_settings";
    public static final String PREF_KEY_SETTINGS_UI_LANGUAGE =
            "pref_settings_ui_language";
    public static final String DEFAULT_SETTINGS_UI_LANGUAGE =
            GboardSettingsLocaleManager.LANGUAGE_SYSTEM;

    public static final String PREF_KEY_HIGHLIGHT_NEW_SETTINGS_DAYS =
            "pref_highlight_new_settings_days";
    public static final String PREF_KEY_NEW_SETTINGS_SEEN_IDS =
            "pref_new_settings_seen_ids";
    public static final String PREF_KEY_NEW_SETTINGS_VERSION_TIMESTAMPS =
            "pref_new_settings_version_timestamps";
    public static final String PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION =
            "pref_last_seen_whats_new_version";
    public static final int HIGHLIGHT_NEW_SETTINGS_MIN_DAYS = 0;
    public static final int HIGHLIGHT_NEW_SETTINGS_MAX_DAYS = 10;
    public static final int HIGHLIGHT_NEW_SETTINGS_DEFAULT_DAYS = 7;

    private GboardPatchesSettings() {
    }

    /** Strict legacy/settings-UI access. Runtime features should use readRuntimeSetting(). */
    public static SharedPreferences preferences(Context context) {
        Context applicationContext = context == null ? null : context.getApplicationContext();
        Context lookupContext = applicationContext != null ? applicationContext : context;
        if (lookupContext == null) {
            throw new IllegalStateException("Context required for Gboard patch settings.");
        }
        return lookupContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static Boolean readKeypressHapticsEnabled(Context context) {
        try {
            SharedPreferences preferences = preferencesOrNull(context);
            return preferences == null ? null : dev.jason.gboardpatches.extension.keypresshaptics
                    .GboardKeypressHapticsSettings.readEnabled(preferences);
        } catch (Throwable unavailable) { return null; }
    }

    public static boolean writeKeypressHapticsEnabled(Context context, boolean enabled) {
        try {
            SharedPreferences preferences = preferencesOrNull(context);
            return preferences != null && preferences.edit().putBoolean(
                    dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSettings
                            .PREF_KEY_ENABLED, enabled).commit();
        } catch (Throwable unavailable) { return false; }
    }

    public static int getHighlightNewSettingsDays(Context context) {
        int raw = readRuntimeSetting(
                context,
                prefs -> prefs.getInt(
                        PREF_KEY_HIGHLIGHT_NEW_SETTINGS_DAYS,
                        HIGHLIGHT_NEW_SETTINGS_DEFAULT_DAYS),
                HIGHLIGHT_NEW_SETTINGS_DEFAULT_DAYS);
        return clampHighlightNewSettingsDays(raw);
    }

    public static void setHighlightNewSettingsDays(Context context, int days) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return;
        }
        preferences.edit()
                .putInt(PREF_KEY_HIGHLIGHT_NEW_SETTINGS_DAYS, clampHighlightNewSettingsDays(days))
                .apply();
    }

    public static int clampHighlightNewSettingsDays(int days) {
        return Math.max(
                HIGHLIGHT_NEW_SETTINGS_MIN_DAYS,
                Math.min(HIGHLIGHT_NEW_SETTINGS_MAX_DAYS, days));
    }

    public static String getNewSettingsSeenIdsRaw(Context context) {
        return readRuntimeSetting(
                context,
                prefs -> prefs.getString(PREF_KEY_NEW_SETTINGS_SEEN_IDS, ""),
                "");
    }

    public static void setNewSettingsSeenIdsRaw(Context context, String raw) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return;
        }
        preferences.edit()
                .putString(PREF_KEY_NEW_SETTINGS_SEEN_IDS, raw == null ? "" : raw)
                .apply();
    }

    public static String getNewSettingsVersionTimestampsRaw(Context context) {
        return readRuntimeSetting(
                context,
                prefs -> prefs.getString(PREF_KEY_NEW_SETTINGS_VERSION_TIMESTAMPS, ""),
                "");
    }

    public static String getLastSeenWhatsNewVersion(Context context) {
        return readRuntimeSetting(
                context,
                prefs -> prefs.getString(PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, ""),
                "");
    }

    public static void setLastSeenWhatsNewVersion(Context context, String version) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return;
        }
        preferences.edit()
                .putString(PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, version == null ? "" : version)
                .apply();
    }

    public static void setNewSettingsVersionTimestampsRaw(Context context, String raw) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return;
        }
        preferences.edit()
                .putString(PREF_KEY_NEW_SETTINGS_VERSION_TIMESTAMPS, raw == null ? "" : raw)
                .apply();
    }

    public static void ensureDefaults(Context context) {
        if (context == null) {
            return;
        }
        GboardPatchesResetManager.ensureV428DefaultsMigrated(context);
        ensureDefaults(preferencesOrNull(context));
    }

    /** Runtime storage lookup: unavailable CE storage must preserve stock behavior. */
    public static SharedPreferences preferencesOrNull(Context context) {
        if (!isUserUnlocked(context)) return null;
        try {
            return preferences(context);
        } catch (Throwable unavailable) {
            return null;
        }
    }

    public static boolean isUserUnlocked(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true;
        try {
            UserManager userManager = null;
            Object service = context.getSystemService(Context.USER_SERVICE);
            if (service instanceof UserManager manager) userManager = manager;
            if (userManager == null) userManager = context.getSystemService(UserManager.class);
            return userManager == null || userManager.isUserUnlocked();
        } catch (Throwable unavailable) {
            return false;
        }
    }

    private static final java.util.WeakHashMap<Context, java.util.Map<String, SharedPreferences>>
            OPEN_PREFS_CACHE = new java.util.WeakHashMap<>();

    /** Use this for new runtime settings; neither lookup nor value reads escape the guard. */
    /** Opens a named SharedPreferences store with Direct Boot fallback for patch modules. */
    public static SharedPreferences openPreferences(Context context, String prefsName) {
        if (context == null || prefsName == null || prefsName.isEmpty()) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        boolean unlocked = isUserUnlocked(base);
        if (unlocked) {
            synchronized (OPEN_PREFS_CACHE) {
                java.util.Map<String, SharedPreferences> perContext = OPEN_PREFS_CACHE.get(base);
                if (perContext != null) {
                    SharedPreferences cached = perContext.get(prefsName);
                    if (cached != null) {
                        return cached;
                    }
                }
            }
        }
        SharedPreferences resolved = null;
        try {
            Context de = base.createDeviceProtectedStorageContext();
            if (de != null) {
                SharedPreferences prefs = de.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
                if (prefs != null && !prefs.getAll().isEmpty()) {
                    resolved = prefs;
                }
            }
        } catch (Throwable ignored) {
            // Fall back to credential-encrypted storage.
        }
        if (resolved == null) {
            try {
                resolved = base.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (unlocked && resolved != null) {
            synchronized (OPEN_PREFS_CACHE) {
                java.util.Map<String, SharedPreferences> perContext = OPEN_PREFS_CACHE.get(base);
                if (perContext == null) {
                    perContext = new java.util.HashMap<>();
                    OPEN_PREFS_CACHE.put(base, perContext);
                }
                perContext.put(prefsName, resolved);
            }
        }
        return resolved;
    }

    public static <T> T readRuntimeSetting(Context context,
            Function<SharedPreferences, T> reader, T fallback) {
        try {
            SharedPreferences preferences = preferencesOrNull(context);
            if (preferences == null) return fallback;
            T value = reader.apply(preferences);
            return value != null ? value : fallback;
        } catch (RuntimeException unavailable) {
            return fallback;
        }
    }


    /** Direct-Boot-safe read of Gboard's own default preferences (e.g. active theme spec). */
    public static String readGboardPreferenceString(Context context, String key, String fallback) {
        if (context == null || key == null) return fallback;
        String prefsName = context.getPackageName() + "_preferences";
        try {
            Context storage = context.createDeviceProtectedStorageContext();
            SharedPreferences prefs = storage.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
            String value = prefs.getString(key, null);
            if (value != null) return value;
        } catch (Throwable ignored) {
            // Fall through to credential-protected storage when user is unlocked.
        }
        if (!isUserUnlocked(context)) return fallback;
        try {
            SharedPreferences prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
            String value = prefs.getString(key, null);
            return value != null ? value : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static void ensureDefaults(SharedPreferences preferences) {
        if (preferences == null) {
            return;
        }
        if (!preferences.contains(PREF_KEY_SETTINGS_UI_LANGUAGE)) {
            preferences.edit()
                    .putString(
                            PREF_KEY_SETTINGS_UI_LANGUAGE,
                            DEFAULT_SETTINGS_UI_LANGUAGE)
                    .apply();
        }
    }

    /**
     * Resets all Gboard patch settings to their defaults without touching native Gboard
     * preferences or user personal data.
     */
    public static boolean resetAllPatchSettings(Context context) {
        if (context == null) {
            return false;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        boolean cleared = false;
        String savedLanguage = null;
        try {
            SharedPreferences ce = preferencesOrNull(base);
            if (ce != null) {
                savedLanguage = ce.getString(PREF_KEY_SETTINGS_UI_LANGUAGE, null);
                ce.edit().clear().commit();
                if (savedLanguage != null) {
                    ce.edit().putString(PREF_KEY_SETTINGS_UI_LANGUAGE, savedLanguage).commit();
                } else {
                    ensureDefaults(ce);
                }
                cleared = true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Context de = base.createDeviceProtectedStorageContext();
            if (de != null) {
                SharedPreferences dePrefs = de.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
                if (dePrefs != null) {
                    dePrefs.edit().clear().commit();
                    if (savedLanguage != null) {
                        dePrefs.edit().putString(PREF_KEY_SETTINGS_UI_LANGUAGE, savedLanguage).commit();
                    }
                    cleared = true;
                }
            }
        } catch (Throwable ignored) {
        }
        synchronized (OPEN_PREFS_CACHE) {
            OPEN_PREFS_CACHE.clear();
        }
        return cleared;
    }

    public static SharedPreferences openCeStore(Context context, String storeName) {
        if (context == null || storeName == null || storeName.isEmpty() || !isUserUnlocked(context)) {
            return null;
        }
        try {
            Context app = context.getApplicationContext();
            Context base = app != null ? app : context;
            return base.getSharedPreferences(storeName, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static SharedPreferences openDeStore(Context context, String storeName) {
        if (context == null || storeName == null || storeName.isEmpty()
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return null;
        }
        try {
            Context app = context.getApplicationContext();
            Context base = app != null ? app : context;
            Context de = base.createDeviceProtectedStorageContext();
            return de == null ? null : de.getSharedPreferences(storeName, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void clearDeStoreIfNonEmpty(Context context, String storeName) {
        SharedPreferences de = openDeStore(context, storeName);
        if (de == null) {
            return;
        }
        try {
            if (!de.getAll().isEmpty()) {
                de.edit().clear().commit();
            }
        } catch (Throwable ignored) {
            // Best-effort DE cleanup.
        }
    }
}
