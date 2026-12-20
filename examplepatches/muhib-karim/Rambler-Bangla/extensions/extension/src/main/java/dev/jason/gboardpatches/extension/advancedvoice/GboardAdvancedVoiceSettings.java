package dev.jason.gboardpatches.extension.advancedvoice;

import android.content.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardAdvancedVoiceSettings {
    public static final String PREF_KEY_ENABLED = "pref_advanced_voice_typing_enabled",
            PREF_KEY_BACKEND = "pref_advanced_voice_backend",
            PREF_KEY_ZH_TW_PUNCTUATION_ENABLED = "pref_advanced_voice_zh_tw_punctuation_enabled",
            BACKEND_ADVANCED = "advanced", BACKEND_RAMBLER = "rambler", DEFAULT_BACKEND = BACKEND_ADVANCED;
    public static final boolean DEFAULT_ENABLED = true, DEFAULT_ZH_TW_PUNCTUATION_ENABLED = false;

    private GboardAdvancedVoiceSettings() {}
    public static SharedPreferences preferences(Context context) { return GboardPatchesSettings.preferences(context); }

    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return;
        SharedPreferences.Editor ed = p.edit();
        boolean ch = false;
        if (!p.contains(PREF_KEY_ENABLED)) { ed.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); ch = true; }
        if (!p.contains(PREF_KEY_BACKEND)) { ed.putString(PREF_KEY_BACKEND, DEFAULT_BACKEND); ch = true; }
        if (!p.contains(PREF_KEY_ZH_TW_PUNCTUATION_ENABLED)) { ed.putBoolean(PREF_KEY_ZH_TW_PUNCTUATION_ENABLED, DEFAULT_ZH_TW_PUNCTUATION_ENABLED); ch = true; }
        if (ch && ed.commit()) GboardAdvancedVoiceRuntimeSettings.invalidateCachedSnapshot();
    }

    public static boolean readEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean readZhTwPunctuationEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_ZH_TW_PUNCTUATION_ENABLED, DEFAULT_ZH_TW_PUNCTUATION_ENABLED); }
    public static String readBackend(SharedPreferences p) {
        return p != null && BACKEND_RAMBLER.equals(p.getAll().get(PREF_KEY_BACKEND)) ? BACKEND_RAMBLER : BACKEND_ADVANCED;
    }

    public static boolean writeEnabled(Context c, boolean v) { return c != null && writeEnabled(preferences(c), v); }
    public static boolean writeEnabled(SharedPreferences p, boolean v) { return writeBool(p, PREF_KEY_ENABLED, v); }
    public static boolean writeBackend(Context c, String b) { return c != null && writeBackend(preferences(c), b); }
    public static boolean writeBackend(SharedPreferences p, String b) {
        if (p == null) return false;
        boolean ok = p.edit().putString(PREF_KEY_BACKEND, BACKEND_RAMBLER.equals(b) ? BACKEND_RAMBLER : BACKEND_ADVANCED).commit();
        if (ok) GboardAdvancedVoiceRuntimeSettings.invalidateCachedSnapshot();
        return ok;
    }
    public static boolean writeZhTwPunctuationEnabled(Context c, boolean v) { return c != null && writeZhTwPunctuationEnabled(preferences(c), v); }
    public static boolean writeZhTwPunctuationEnabled(SharedPreferences p, boolean v) { return writeBool(p, PREF_KEY_ZH_TW_PUNCTUATION_ENABLED, v); }

    private static boolean readBool(SharedPreferences p, String k, boolean def) {
        if (p == null) return def;
        Object r = p.getAll().get(k);
        if (r instanceof Boolean b) return b;
        return r instanceof String s ? ("true".equalsIgnoreCase(s) || (!"false".equalsIgnoreCase(s) && def)) : def;
    }

    private static boolean writeBool(SharedPreferences p, String k, boolean v) {
        if (p == null) return false;
        boolean ok = p.edit().putBoolean(k, v).commit();
        if (ok) GboardAdvancedVoiceRuntimeSettings.invalidateCachedSnapshot();
        return ok;
    }
}
