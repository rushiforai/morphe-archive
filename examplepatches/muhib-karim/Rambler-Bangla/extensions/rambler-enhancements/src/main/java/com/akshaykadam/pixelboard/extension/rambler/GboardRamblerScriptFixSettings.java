/*
 * Rambler Bangla settings bridge (Direct-Boot safe via RamblerEnhancementsSettings).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package com.akshaykadam.pixelboard.extension.rambler;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;

import dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings;

public final class GboardRamblerScriptFixSettings {
    public static final String PREF_KEY_CONVERTED_COUNT = "pref_rambler_script_fix_converted_count";
    public static final String PREF_KEY_ENABLED = "pref_rambler_script_fix_enabled";
    public static final String PREF_KEY_BANGLA_DIGITS = "pref_rambler_bangla_digits_enabled";
    public static final String PREF_KEY_BANGLA_ITN = "pref_rambler_bangla_itn_enabled";
    public static final String PREF_KEY_AUTO_PUNCTUATION_ENABLED =
            "pref_rambler_auto_punctuation_enabled";
    public static final String PREF_KEY_AUTO_PUNCTUATION_MODE =
            "pref_rambler_auto_punctuation_mode";
    public static final String PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED =
            "pref_rambler_spoken_edit_commands_enabled";
    public static final String PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES =
            "pref_rambler_spoken_edit_bangla_aliases";
    public static final String AUTO_PUNCT_MODE_SMART = "smart";
    public static final String AUTO_PUNCT_MODE_DARI_ONLY = "dari_only";
    public static final String AUTO_PUNCT_MODE_OFF = "off";

    private static volatile Boolean jvmBanglaDigitsOverride;
    private static volatile Boolean jvmBanglaItnOverride;
    private static volatile Boolean jvmAutoPunctOverride;
    private static volatile String jvmAutoPunctModeOverride;
    private static volatile Method cachedCurrentApplicationMethod;
    private static volatile boolean currentApplicationChecked;
    private static final ThreadLocal<Boolean> SUPPRESS_SIDE_EFFECTS = new ThreadLocal<>();

    private GboardRamblerScriptFixSettings() {
    }

    public static Context currentApplication() {
        try {
            Method method = cachedCurrentApplicationMethod;
            if (method == null && !currentApplicationChecked) {
                try {
                    method = Class.forName("android.app.ActivityThread")
                            .getMethod("currentApplication");
                    cachedCurrentApplicationMethod = method;
                } finally {
                    currentApplicationChecked = true;
                }
            }
            if (method == null) {
                return null;
            }
            Object invoke = method.invoke(null);
            if (invoke instanceof Context) {
                return (Context) invoke;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static SharedPreferences prefsOrNull(Context context) {
        if (context == null) {
            return null;
        }
        try {
            return RamblerEnhancementsSettings.preferencesOrNull(context);
        } catch (Throwable ignored) {
            try {
                return context.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored2) {
                return null;
            }
        }
    }

    public static boolean isEnabled() {
        Context app = currentApplication();
        if (app == null) {
            return true;
        }
        return isEnabled(prefsOrNull(app));
    }

    public static boolean isEnabled(Context context) {
        return isEnabled(prefsOrNull(context));
    }

    public static boolean isEnabled(SharedPreferences sharedPreferences) {
        if (sharedPreferences == null) {
            return true;
        }
        try {
            return sharedPreferences.getBoolean(PREF_KEY_ENABLED, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setEnabled(Context context, boolean enabled) {
        setEnabled(prefsOrNull(context), enabled);
    }

    public static void setEnabled(SharedPreferences sharedPreferences, boolean enabled) {
        if (sharedPreferences == null) {
            return;
        }
        try {
            sharedPreferences.edit().putBoolean(PREF_KEY_ENABLED, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void setBanglaDigitsOverrideForTesting(Boolean enabled) {
        jvmBanglaDigitsOverride = enabled;
    }

    public static boolean isBanglaDigitsEnabled() {
        Boolean override = jvmBanglaDigitsOverride;
        if (override != null) {
            return override;
        }
        Context app = currentApplication();
        if (app == null) {
            return true;
        }
        return isBanglaDigitsEnabled(prefsOrNull(app));
    }

    public static boolean isBanglaDigitsEnabled(Context context) {
        Boolean override = jvmBanglaDigitsOverride;
        if (override != null) {
            return override;
        }
        return isBanglaDigitsEnabled(prefsOrNull(context));
    }

    public static boolean isBanglaDigitsEnabled(SharedPreferences sharedPreferences) {
        Boolean override = jvmBanglaDigitsOverride;
        if (override != null) {
            return override;
        }
        if (sharedPreferences == null) {
            return true;
        }
        try {
            return sharedPreferences.getBoolean(PREF_KEY_BANGLA_DIGITS, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setBanglaDigitsEnabled(Context context, boolean enabled) {
        setBanglaDigitsEnabled(prefsOrNull(context), enabled);
    }

    public static void setBanglaDigitsEnabled(SharedPreferences sharedPreferences, boolean enabled) {
        if (sharedPreferences == null) {
            return;
        }
        try {
            sharedPreferences.edit().putBoolean(PREF_KEY_BANGLA_DIGITS, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void setSuppressSideEffectsForCurrentThread(boolean suppress) {
        if (suppress) {
            SUPPRESS_SIDE_EFFECTS.set(Boolean.TRUE);
        } else {
            SUPPRESS_SIDE_EFFECTS.remove();
        }
    }

    public static boolean isSuppressingSideEffects() {
        return Boolean.TRUE.equals(SUPPRESS_SIDE_EFFECTS.get());
    }

    public static void setBanglaItnOverrideForTesting(Boolean enabled) {
        jvmBanglaItnOverride = enabled;
    }

    public static boolean isBanglaItnEnabled() {
        Boolean override = jvmBanglaItnOverride;
        if (override != null) {
            return override;
        }
        Context app = currentApplication();
        if (app == null) {
            return true;
        }
        return isBanglaItnEnabled(prefsOrNull(app));
    }

    public static boolean isBanglaItnEnabled(Context context) {
        Boolean override = jvmBanglaItnOverride;
        if (override != null) {
            return override;
        }
        return isBanglaItnEnabled(prefsOrNull(context));
    }

    public static boolean isBanglaItnEnabled(SharedPreferences sharedPreferences) {
        Boolean override = jvmBanglaItnOverride;
        if (override != null) {
            return override;
        }
        if (sharedPreferences == null) {
            return true;
        }
        try {
            return sharedPreferences.getBoolean(PREF_KEY_BANGLA_ITN, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setBanglaItnEnabled(Context context, boolean enabled) {
        setBanglaItnEnabled(prefsOrNull(context), enabled);
    }

    public static void setBanglaItnEnabled(SharedPreferences sharedPreferences, boolean enabled) {
        if (sharedPreferences == null) {
            return;
        }
        try {
            sharedPreferences.edit().putBoolean(PREF_KEY_BANGLA_ITN, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void setAutoPunctuationOverrideForTesting(Boolean enabled) {
        jvmAutoPunctOverride = enabled;
    }

    public static void setAutoPunctuationModeOverrideForTesting(String mode) {
        jvmAutoPunctModeOverride = mode;
    }

    public static boolean isAutoPunctuationEnabled() {
        Boolean override = jvmAutoPunctOverride;
        if (override != null) {
            return override;
        }
        Context app = currentApplication();
        if (app == null) {
            return true;
        }
        return isAutoPunctuationEnabled(prefsOrNull(app));
    }

    public static boolean isAutoPunctuationEnabled(Context context) {
        Boolean override = jvmAutoPunctOverride;
        if (override != null) {
            return override;
        }
        return isAutoPunctuationEnabled(prefsOrNull(context));
    }

    public static boolean isAutoPunctuationEnabled(SharedPreferences sharedPreferences) {
        Boolean override = jvmAutoPunctOverride;
        if (override != null) {
            return override;
        }
        if (sharedPreferences == null) {
            return true;
        }
        try {
            return sharedPreferences.getBoolean(PREF_KEY_AUTO_PUNCTUATION_ENABLED, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void setAutoPunctuationEnabled(Context context, boolean enabled) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().putBoolean(PREF_KEY_AUTO_PUNCTUATION_ENABLED, enabled).apply();
        } catch (Throwable ignored) {
        }
    }

    public static String normalizeAutoPunctuationMode(String mode) {
        if (AUTO_PUNCT_MODE_DARI_ONLY.equalsIgnoreCase(mode)) {
            return AUTO_PUNCT_MODE_DARI_ONLY;
        }
        if (AUTO_PUNCT_MODE_OFF.equalsIgnoreCase(mode)) {
            return AUTO_PUNCT_MODE_OFF;
        }
        return AUTO_PUNCT_MODE_SMART;
    }

    public static String getAutoPunctuationMode() {
        String override = jvmAutoPunctModeOverride;
        if (override != null) {
            return normalizeAutoPunctuationMode(override);
        }
        Context app = currentApplication();
        if (app == null) {
            return AUTO_PUNCT_MODE_SMART;
        }
        return getAutoPunctuationMode(prefsOrNull(app));
    }

    public static String getAutoPunctuationMode(Context context) {
        String override = jvmAutoPunctModeOverride;
        if (override != null) {
            return normalizeAutoPunctuationMode(override);
        }
        return getAutoPunctuationMode(prefsOrNull(context));
    }

    public static String getAutoPunctuationMode(SharedPreferences sharedPreferences) {
        String override = jvmAutoPunctModeOverride;
        if (override != null) {
            return normalizeAutoPunctuationMode(override);
        }
        if (sharedPreferences == null) {
            return AUTO_PUNCT_MODE_SMART;
        }
        try {
            return normalizeAutoPunctuationMode(
                    sharedPreferences.getString(PREF_KEY_AUTO_PUNCTUATION_MODE, AUTO_PUNCT_MODE_SMART));
        } catch (Throwable ignored) {
            return AUTO_PUNCT_MODE_SMART;
        }
    }

    public static void setAutoPunctuationMode(Context context, String mode) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().putString(PREF_KEY_AUTO_PUNCTUATION_MODE, normalizeAutoPunctuationMode(mode)).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isSpokenEditCommandsEnabled(Context context) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) {
            return true;
        }
        try {
            return prefs.getBoolean(PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean isSpokenEditBanglaAliasesEnabled(Context context) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) {
            return true;
        }
        try {
            return prefs.getBoolean(PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static int getConvertedCount(Context context) {
        return getConvertedCount(prefsOrNull(context));
    }

    public static int getConvertedCount(SharedPreferences sharedPreferences) {
        if (sharedPreferences == null) {
            return 0;
        }
        try {
            return sharedPreferences.getInt(PREF_KEY_CONVERTED_COUNT, 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static void incrementConverted() {
        if (Boolean.TRUE.equals(SUPPRESS_SIDE_EFFECTS.get())) {
            return;
        }
        Context app = currentApplication();
        SharedPreferences prefs = prefsOrNull(app);
        if (prefs == null) {
            return;
        }
        try {
            int next = prefs.getInt(PREF_KEY_CONVERTED_COUNT, 0) + 1;
            prefs.edit().putInt(PREF_KEY_CONVERTED_COUNT, next).apply();
        } catch (Throwable ignored) {
        }
    }
}
