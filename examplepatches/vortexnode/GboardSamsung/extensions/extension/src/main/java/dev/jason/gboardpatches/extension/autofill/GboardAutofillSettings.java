package dev.jason.gboardpatches.extension.autofill;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Direct-Boot-safe settings for the Autofill Toolbar Button patch. */
public final class GboardAutofillSettings {
    public static final String KEY_ENABLED = "autofill_toolbar_enabled";
    public static final String KEY_OPEN_PROVIDER_FALLBACK = "autofill_toolbar_open_provider_fallback";

    private GboardAutofillSettings() {
    }

    public static boolean isEnabled(Context context) {
        return readBoolean(context, KEY_ENABLED, false);
    }

    public static void setEnabled(Context context, boolean enabled) {
        writeBoolean(context, KEY_ENABLED, enabled);
    }

    public static boolean isOpenProviderFallbackEnabled(Context context) {
        return readBoolean(context, KEY_OPEN_PROVIDER_FALLBACK, true);
    }

    public static void setOpenProviderFallbackEnabled(Context context, boolean enabled) {
        writeBoolean(context, KEY_OPEN_PROVIDER_FALLBACK, enabled);
    }

    private static boolean readBoolean(Context context, String key, boolean defaultValue) {
        if (context == null) {
            return defaultValue;
        }
        return GboardPatchesSettings.readRuntimeSetting(
                context, prefs -> prefs.getBoolean(key, defaultValue), defaultValue);
    }

    private static void writeBoolean(Context context, String key, boolean value) {
        if (context == null) {
            return;
        }
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs != null) {
                prefs.edit().putBoolean(key, value).apply();
            }
        } catch (Throwable ignored) {
        }
    }
}
