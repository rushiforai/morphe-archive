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
    public static final String PREF_KEY_HIGHLIGHT_NEW_SETTINGS_DAYS =
            "pref_highlight_new_settings_days";
    public static final String PREF_KEY_NEW_SETTINGS_SEEN_IDS =
            "pref_new_settings_seen_ids";
    public static final String PREF_KEY_NEW_SETTINGS_VERSION_TIMESTAMPS =
            "pref_new_settings_version_timestamps";
    public static final int HIGHLIGHT_NEW_SETTINGS_MIN_DAYS = 0;
    public static final int HIGHLIGHT_NEW_SETTINGS_MAX_DAYS = 10;
    public static final int HIGHLIGHT_NEW_SETTINGS_DEFAULT_DAYS = 7;
    private static final String PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION =
            "pref_last_seen_whats_new_version";
    public static final String DEFAULT_SETTINGS_UI_LANGUAGE =
            GboardSettingsLocaleManager.LANGUAGE_SYSTEM;

    /** Opens the settings store. The default is this app's own private preferences. */
    public interface Storage {
        SharedPreferences preferences(Context context);
    }

    private static volatile Storage storage = GboardPatchesSettings::appPreferences;

    private GboardPatchesSettings() {
    }

    /** Replaces where settings are read from and written to; {@code null} restores the default. */
    public static void setStorage(Storage replacement) {
        storage = replacement != null ? replacement : GboardPatchesSettings::appPreferences;
    }

    /** Strict legacy/settings-UI access. Runtime features should use readRuntimeSetting(). */
    public static SharedPreferences preferences(Context context) {
        SharedPreferences preferences = storage.preferences(context);
        if (preferences == null) {
            throw new IllegalStateException("Gboard patch settings are unavailable.");
        }
        return preferences;
    }

    private static SharedPreferences appPreferences(Context context) {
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

    public static void ensureDefaults(Context context) {
        if (context == null) {
            return;
        }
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

    /** Opens a named store, preferring populated device-protected values before unlock. */
    public static SharedPreferences openPreferences(Context context, String prefsName) {
        if (context == null || prefsName == null || prefsName.isEmpty()) {
            return null;
        }
        Context applicationContext = context.getApplicationContext();
        Context base = applicationContext != null ? applicationContext : context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                Context deviceProtected = base.createDeviceProtectedStorageContext();
                if (deviceProtected != null) {
                    SharedPreferences preferences =
                            deviceProtected.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
                    if (preferences != null && !preferences.getAll().isEmpty()) {
                        return preferences;
                    }
                }
            } catch (RuntimeException unavailable) {
                // Fall back to credential-protected storage.
            }
        }
        try {
            return base.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    /** Opens the credential-protected copy only after the user is unlocked. */
    public static SharedPreferences openCredentialProtectedPreferences(
            Context context, String prefsName) {
        if (context == null || prefsName == null || prefsName.isEmpty()
                || !isUserUnlocked(context)) {
            return null;
        }
        Context applicationContext = context.getApplicationContext();
        Context base = applicationContext != null ? applicationContext : context;
        try {
            return base.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    /** Use this for new runtime settings; neither lookup nor value reads escape the guard. */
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

    /**
     * Reads one of Gboard's own preferences, which live in {@code <package>_preferences}.
     *
     * Device-protected storage answers before the first unlock, so a runtime that runs while the
     * keyboard is being built during boot still sees the value; the credential-protected copy is
     * the fallback once the user is unlocked. Nothing here escapes the guard: a missing value or a
     * failing store returns the fallback.
     */
    public static String readGboardPreferenceString(Context context, String key, String fallback) {
        if (context == null || key == null) {
            return fallback;
        }
        String prefsName = context.getPackageName() + "_preferences";
        try {
            Context deviceContext = context.createDeviceProtectedStorageContext();
            SharedPreferences preferences =
                    deviceContext.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
            String value = preferences.getString(key, null);
            if (value != null) {
                return value;
            }
        } catch (Throwable ignored) {
            // Fall through to credential-protected storage when the user is unlocked.
        }
        if (!isUserUnlocked(context)) {
            return fallback;
        }
        try {
            SharedPreferences preferences =
                    context.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
            String value = preferences.getString(key, null);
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

    public static void setNewSettingsVersionTimestampsRaw(Context context, String raw) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return;
        }
        preferences.edit()
                .putString(PREF_KEY_NEW_SETTINGS_VERSION_TIMESTAMPS, raw == null ? "" : raw)
                .apply();
    }

    public static String getLastSeenWhatsNewVersion(Context context) {
        return readRuntimeSetting(
                context,
                preferences -> preferences.getString(PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, null),
                null);
    }

    public static boolean setLastSeenWhatsNewVersion(Context context, String version) {
        if (version == null || version.trim().isEmpty()) {
            return false;
        }
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        try {
            return preferences.edit()
                    .putString(PREF_KEY_LAST_SEEN_WHATS_NEW_VERSION, version.trim())
                    .commit();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
