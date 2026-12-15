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
    public static final String PREF_KEY_AUTO_PUNCTUATION_ENABLED = "pref_rambler_auto_punctuation_enabled";
    public static final String PREF_KEY_AUTO_PUNCTUATION_MODE = "pref_rambler_auto_punctuation_mode";
    public static final String PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED = "pref_rambler_spoken_edit_commands_enabled";
    public static final String PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES = "pref_rambler_spoken_edit_bangla_aliases";
    public static final String AUTO_PUNCT_MODE_SMART = "smart";
    public static final String AUTO_PUNCT_MODE_DARI_ONLY = "dari_only";
    public static final String AUTO_PUNCT_MODE_OFF = "off";

    private static final class CachedMethod {
        final Method method;
        CachedMethod(Method method) { this.method = method; }
    }

    private static volatile Boolean jvmBanglaDigitsOverride;
    private static volatile Boolean jvmBanglaItnOverride;
    private static volatile Boolean jvmAutoPunctOverride;
    private static volatile String jvmAutoPunctModeOverride;
    private static volatile CachedMethod currentApplicationMethodCache;
    private static final ThreadLocal<Boolean> SUPPRESS_SIDE_EFFECTS = new ThreadLocal<>();

    private GboardRamblerScriptFixSettings() {}

    public static Context currentApplication() {
        try {
            CachedMethod cached = currentApplicationMethodCache;
            if (cached == null) {
                Method resolved = null;
                try {
                    resolved = Class.forName("android.app.ActivityThread").getMethod("currentApplication");
                } finally {
                    cached = new CachedMethod(resolved);
                    currentApplicationMethodCache = cached;
                }
            }
            if (cached.method == null) return null;
            Object invoke = cached.method.invoke(null);
            return invoke instanceof Context ? (Context) invoke : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static SharedPreferences prefsOrNull(Context context) {
        if (context == null) return null;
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

    private static boolean getBool(SharedPreferences prefs, String key, Boolean override) {
        if (override != null) return override;
        if (prefs == null) return true;
        try {
            return prefs.getBoolean(key, true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static boolean getBoolApp(String key, Boolean override) {
        if (override != null) return override;
        Context app = currentApplication();
        return app == null || getBool(prefsOrNull(app), key, null);
    }

    private static void putBool(SharedPreferences prefs, String key, boolean enabled) {
        if (prefs == null) return;
        try {
            prefs.edit().putBoolean(key, enabled).apply();
        } catch (Throwable ignored) {}
    }

    public static boolean isEnabled() { return getBoolApp(PREF_KEY_ENABLED, null); }
    public static boolean isEnabled(Context context) { return isEnabled(prefsOrNull(context)); }
    public static boolean isEnabled(SharedPreferences prefs) { return getBool(prefs, PREF_KEY_ENABLED, null); }
    public static void setEnabled(Context context, boolean enabled) { setEnabled(prefsOrNull(context), enabled); }
    public static void setEnabled(SharedPreferences prefs, boolean enabled) { putBool(prefs, PREF_KEY_ENABLED, enabled); }

    public static void setBanglaDigitsOverrideForTesting(Boolean enabled) { jvmBanglaDigitsOverride = enabled; }
    public static boolean isBanglaDigitsEnabled() { return getBoolApp(PREF_KEY_BANGLA_DIGITS, jvmBanglaDigitsOverride); }
    public static boolean isBanglaDigitsEnabled(Context context) { return isBanglaDigitsEnabled(prefsOrNull(context)); }
    public static boolean isBanglaDigitsEnabled(SharedPreferences prefs) { return getBool(prefs, PREF_KEY_BANGLA_DIGITS, jvmBanglaDigitsOverride); }
    public static void setBanglaDigitsEnabled(Context context, boolean enabled) { setBanglaDigitsEnabled(prefsOrNull(context), enabled); }
    public static void setBanglaDigitsEnabled(SharedPreferences prefs, boolean enabled) { putBool(prefs, PREF_KEY_BANGLA_DIGITS, enabled); }

    public static void setSuppressSideEffectsForCurrentThread(boolean suppress) {
        if (suppress) SUPPRESS_SIDE_EFFECTS.set(Boolean.TRUE);
        else SUPPRESS_SIDE_EFFECTS.remove();
    }

    public static boolean isSuppressingSideEffects() {
        return Boolean.TRUE.equals(SUPPRESS_SIDE_EFFECTS.get());
    }

    public static void setBanglaItnOverrideForTesting(Boolean enabled) { jvmBanglaItnOverride = enabled; }
    public static boolean isBanglaItnEnabled() { return getBoolApp(PREF_KEY_BANGLA_ITN, jvmBanglaItnOverride); }
    public static boolean isBanglaItnEnabled(Context context) { return isBanglaItnEnabled(prefsOrNull(context)); }
    public static boolean isBanglaItnEnabled(SharedPreferences prefs) { return getBool(prefs, PREF_KEY_BANGLA_ITN, jvmBanglaItnOverride); }
    public static void setBanglaItnEnabled(Context context, boolean enabled) { setBanglaItnEnabled(prefsOrNull(context), enabled); }
    public static void setBanglaItnEnabled(SharedPreferences prefs, boolean enabled) { putBool(prefs, PREF_KEY_BANGLA_ITN, enabled); }

    public static void setAutoPunctuationOverrideForTesting(Boolean enabled) { jvmAutoPunctOverride = enabled; }
    public static void setAutoPunctuationModeOverrideForTesting(String mode) { jvmAutoPunctModeOverride = mode; }
    public static boolean isAutoPunctuationEnabled() { return getBoolApp(PREF_KEY_AUTO_PUNCTUATION_ENABLED, jvmAutoPunctOverride); }
    public static boolean isAutoPunctuationEnabled(Context context) { return isAutoPunctuationEnabled(prefsOrNull(context)); }
    public static boolean isAutoPunctuationEnabled(SharedPreferences prefs) { return getBool(prefs, PREF_KEY_AUTO_PUNCTUATION_ENABLED, jvmAutoPunctOverride); }
    public static void setAutoPunctuationEnabled(Context context, boolean enabled) { putBool(prefsOrNull(context), PREF_KEY_AUTO_PUNCTUATION_ENABLED, enabled); }

    public static String normalizeAutoPunctuationMode(String mode) {
        if (AUTO_PUNCT_MODE_DARI_ONLY.equalsIgnoreCase(mode)) return AUTO_PUNCT_MODE_DARI_ONLY;
        if (AUTO_PUNCT_MODE_OFF.equalsIgnoreCase(mode)) return AUTO_PUNCT_MODE_OFF;
        return AUTO_PUNCT_MODE_SMART;
    }

    public static String getAutoPunctuationMode() {
        String override = jvmAutoPunctModeOverride;
        if (override != null) return normalizeAutoPunctuationMode(override);
        Context app = currentApplication();
        return app == null ? AUTO_PUNCT_MODE_SMART : getAutoPunctuationMode(prefsOrNull(app));
    }

    public static String getAutoPunctuationMode(Context context) {
        return getAutoPunctuationMode(prefsOrNull(context));
    }

    public static String getAutoPunctuationMode(SharedPreferences prefs) {
        String override = jvmAutoPunctModeOverride;
        if (override != null) return normalizeAutoPunctuationMode(override);
        if (prefs == null) return AUTO_PUNCT_MODE_SMART;
        try {
            return normalizeAutoPunctuationMode(prefs.getString(PREF_KEY_AUTO_PUNCTUATION_MODE, AUTO_PUNCT_MODE_SMART));
        } catch (Throwable ignored) {
            return AUTO_PUNCT_MODE_SMART;
        }
    }

    public static void setAutoPunctuationMode(Context context, String mode) {
        SharedPreferences prefs = prefsOrNull(context);
        if (prefs == null) return;
        try {
            prefs.edit().putString(PREF_KEY_AUTO_PUNCTUATION_MODE, normalizeAutoPunctuationMode(mode)).apply();
        } catch (Throwable ignored) {}
    }

    public static boolean isSpokenEditCommandsEnabled(Context context) {
        return getBool(prefsOrNull(context), PREF_KEY_SPOKEN_EDIT_COMMANDS_ENABLED, null);
    }

    public static boolean isSpokenEditBanglaAliasesEnabled(Context context) {
        return getBool(prefsOrNull(context), PREF_KEY_SPOKEN_EDIT_BANGLA_ALIASES, null);
    }

    public static int getConvertedCount(Context context) { return getConvertedCount(prefsOrNull(context)); }

    public static int getConvertedCount(SharedPreferences prefs) {
        if (prefs == null) return 0;
        try {
            return prefs.getInt(PREF_KEY_CONVERTED_COUNT, 0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static void incrementConverted() {
        if (Boolean.TRUE.equals(SUPPRESS_SIDE_EFFECTS.get())) return;
        SharedPreferences prefs = prefsOrNull(currentApplication());
        if (prefs == null) return;
        try {
            prefs.edit().putInt(PREF_KEY_CONVERTED_COUNT, prefs.getInt(PREF_KEY_CONVERTED_COUNT, 0) + 1).apply();
        } catch (Throwable ignored) {}
    }
}
