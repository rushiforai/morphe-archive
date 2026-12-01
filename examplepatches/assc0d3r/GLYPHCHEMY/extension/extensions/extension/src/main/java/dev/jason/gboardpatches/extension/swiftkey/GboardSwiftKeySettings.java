package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;

/**
 * Settings store for SwiftKey Mode. Every switch defaults to OFF so a fresh install behaves
 * exactly like stock Gboard. Only behaviours Gboard lacks are offered here.
 *
 * <p>Port of the Rambler Bangla SwiftKey settings, trimmed to the switches this suite ships: the
 * text-expansion shortcuts already have their own store in the Rambler Enhancements module.</p>
 *
 * <p>The switches live in that module's own preferences file, not in this extension's, because
 * {@code RamblerSwiftKeyShortcutsStore} reads {@code pref_rambler_swiftkey_mode_enabled} and
 * {@code pref_rambler_swiftkey_shortcuts_enabled} from there. Writing them anywhere else would
 * leave the strip pipeline looking at a different value than the screen shows, so the class is
 * resolved reflectively (the two runtimes are separate Gradle modules) and an absent module fails
 * closed to the defaults instead of silently creating a second store.</p>
 */
public final class GboardSwiftKeySettings {
    public static final String PREF_KEY_ENABLED = "pref_rambler_swiftkey_mode_enabled";
    public static final String PREF_KEY_SHIFT_CASE_ENABLED =
            "pref_rambler_swiftkey_strip_case_enabled";
    public static final String PREF_KEY_PUNCT_TRIM_ENABLED =
            "pref_rambler_swiftkey_punct_trim_enabled";
    public static final String PREF_KEY_TYPING_STATS_ENABLED =
            "pref_rambler_swiftkey_typing_stats_enabled";

    public static final boolean DEFAULT_ENABLED = false;
    public static final boolean DEFAULT_SHIFT_CASE_ENABLED = false;
    public static final boolean DEFAULT_PUNCT_TRIM_ENABLED = false;
    public static final boolean DEFAULT_TYPING_STATS_ENABLED = false;

    private static final String RAMBLER_SETTINGS_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings";

    private static volatile Method cachedPreferencesOrNull;

    private GboardSwiftKeySettings() {}

    public static boolean readEnabled(Context c) { return readBool(c, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean writeEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_ENABLED, v); }
    public static boolean readShiftCaseEnabled(Context c) { return readBool(c, PREF_KEY_SHIFT_CASE_ENABLED, DEFAULT_SHIFT_CASE_ENABLED); }
    public static boolean writeShiftCaseEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_SHIFT_CASE_ENABLED, v); }
    public static boolean readPunctTrimEnabled(Context c) { return readBool(c, PREF_KEY_PUNCT_TRIM_ENABLED, DEFAULT_PUNCT_TRIM_ENABLED); }
    public static boolean writePunctTrimEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_PUNCT_TRIM_ENABLED, v); }
    public static boolean readTypingStatsEnabled(Context c) { return readBool(c, PREF_KEY_TYPING_STATS_ENABLED, DEFAULT_TYPING_STATS_ENABLED); }
    public static boolean writeTypingStatsEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_TYPING_STATS_ENABLED, v); }

    /** The Rambler Enhancements preferences file, or null when that runtime is not installed. */
    private static SharedPreferences ramblerPreferencesOrNull(Context context) {
        if (context == null) return null;
        try {
            Method method = cachedPreferencesOrNull;
            if (method == null) {
                method = Class.forName(RAMBLER_SETTINGS_CLASS)
                        .getMethod("preferencesOrNull", Context.class);
                cachedPreferencesOrNull = method;
            }
            Object preferences = method.invoke(null, context);
            return preferences instanceof SharedPreferences ? (SharedPreferences) preferences : null;
        } catch (Throwable missing) {
            return null;
        }
    }

    private static boolean readBool(Context c, String key, boolean fallback) {
        SharedPreferences p = ramblerPreferencesOrNull(c);
        if (p == null) return fallback;
        try { return p.getBoolean(key, fallback); } catch (Throwable t) { return fallback; }
    }

    private static boolean writeBool(Context c, String key, boolean value) {
        SharedPreferences p = ramblerPreferencesOrNull(c);
        if (p == null) return false;
        try {
            boolean ok = p.edit().putBoolean(key, value).commit();
            GboardSwiftKeyRuntime.invalidateCache();
            return ok;
        } catch (Throwable t) { return false; }
    }
}
