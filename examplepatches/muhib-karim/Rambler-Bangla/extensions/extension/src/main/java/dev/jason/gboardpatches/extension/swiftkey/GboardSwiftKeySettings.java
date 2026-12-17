package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;

import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;

/**
 * Settings store for SwiftKey Mode. Every switch defaults to OFF so a fresh install behaves
 * exactly like stock Gboard. Only features Gboard lacks are offered here.
 */
public final class GboardSwiftKeySettings {
    public static final String PREF_KEY_ENABLED = "pref_rambler_swiftkey_mode_enabled";
    public static final String PREF_KEY_SHIFT_CASE_ENABLED =
            "pref_rambler_swiftkey_strip_case_enabled";
    public static final String PREF_KEY_PUNCT_TRIM_ENABLED =
            "pref_rambler_swiftkey_punct_trim_enabled";
    public static final String PREF_KEY_SHORTCUTS_ENABLED =
            "pref_rambler_swiftkey_shortcuts_enabled";
    public static final String PREF_KEY_TYPING_STATS_ENABLED =
            "pref_rambler_swiftkey_typing_stats_enabled";
    public static final String PREF_KEY_AUTO_SPACE =
            "pref_rambler_swiftkey_auto_space";
    public static final String PREF_KEY_QUICK_PREDICT_SPACE_ENABLED =
            "pref_rambler_swiftkey_quick_predict_space_enabled";
    public static final String PREF_KEY_BACKSPACE_UNDO_SUGGESTION_ENABLED =
            "pref_rambler_swiftkey_backspace_undo_enabled";
    public static final String PREF_KEY_AUTO_CAP_I_ENABLED =
            "pref_rambler_swiftkey_auto_cap_i_enabled";
    public static final String PREF_KEY_SHORTCUT_SPACE_EXPAND_ENABLED =
            "pref_rambler_swiftkey_shortcut_space_expand_enabled";

    public static final boolean DEFAULT_ENABLED = false;
    public static final boolean DEFAULT_SHIFT_CASE_ENABLED = false;
    public static final boolean DEFAULT_PUNCT_TRIM_ENABLED = false;
    public static final boolean DEFAULT_SHORTCUTS_ENABLED = false;
    public static final boolean DEFAULT_TYPING_STATS_ENABLED = false;
    /** On by default: matching Gboard's own spacing is the stock-identical behaviour. */
    public static final boolean DEFAULT_AUTO_SPACE = true;
    public static final boolean DEFAULT_QUICK_PREDICT_SPACE_ENABLED = false;
    public static final boolean DEFAULT_BACKSPACE_UNDO_SUGGESTION_ENABLED = false;
    public static final boolean DEFAULT_AUTO_CAP_I_ENABLED = false;
    public static final boolean DEFAULT_SHORTCUT_SPACE_EXPAND_ENABLED = false;

    private static final String SHORTCUTS_STORE_CLASS =
            "dev.abotmaker.ramblerenhancements.RamblerSwiftKeyShortcutsStore";

    private GboardSwiftKeySettings() {}

    public static boolean readEnabled(Context c) { return readBool(c, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean writeEnabled(Context c, boolean v) {
        boolean ok = writeBool(c, PREF_KEY_ENABLED, v);
        GboardSwiftKeyRuntime.onSettingsChanged(c);
        return ok;
    }
    public static boolean readShiftCaseEnabled(Context c) { return readBool(c, PREF_KEY_SHIFT_CASE_ENABLED, DEFAULT_SHIFT_CASE_ENABLED); }
    public static boolean writeShiftCaseEnabled(Context c, boolean v) {
        boolean ok = writeBool(c, PREF_KEY_SHIFT_CASE_ENABLED, v);
        GboardSwiftKeyRuntime.onSettingsChanged(c);
        return ok;
    }
    public static boolean readPunctTrimEnabled(Context c) { return readBool(c, PREF_KEY_PUNCT_TRIM_ENABLED, DEFAULT_PUNCT_TRIM_ENABLED); }
    public static boolean writePunctTrimEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_PUNCT_TRIM_ENABLED, v); }
    public static boolean readShortcutsEnabled(Context c) { return readBool(c, PREF_KEY_SHORTCUTS_ENABLED, DEFAULT_SHORTCUTS_ENABLED); }
    public static boolean writeShortcutsEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_SHORTCUTS_ENABLED, v); }
    public static boolean readAutoSpaceEnabled(Context c) { return readBool(c, PREF_KEY_AUTO_SPACE, DEFAULT_AUTO_SPACE); }
    public static boolean writeAutoSpaceEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_AUTO_SPACE, v); }
    public static boolean readTypingStatsEnabled(Context c) { return readBool(c, PREF_KEY_TYPING_STATS_ENABLED, DEFAULT_TYPING_STATS_ENABLED); }
    public static boolean writeTypingStatsEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_TYPING_STATS_ENABLED, v); }
    public static boolean readQuickPredictSpaceEnabled(Context c) { return readBool(c, PREF_KEY_QUICK_PREDICT_SPACE_ENABLED, DEFAULT_QUICK_PREDICT_SPACE_ENABLED); }
    public static boolean writeQuickPredictSpaceEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_QUICK_PREDICT_SPACE_ENABLED, v); }
    public static boolean readBackspaceUndoSuggestionEnabled(Context c) { return readBool(c, PREF_KEY_BACKSPACE_UNDO_SUGGESTION_ENABLED, DEFAULT_BACKSPACE_UNDO_SUGGESTION_ENABLED); }
    public static boolean writeBackspaceUndoSuggestionEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_BACKSPACE_UNDO_SUGGESTION_ENABLED, v); }
    public static boolean readAutoCapIEnabled(Context c) { return readBool(c, PREF_KEY_AUTO_CAP_I_ENABLED, DEFAULT_AUTO_CAP_I_ENABLED); }
    public static boolean writeAutoCapIEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_AUTO_CAP_I_ENABLED, v); }
    public static boolean readShortcutSpaceExpandEnabled(Context c) { return readBool(c, PREF_KEY_SHORTCUT_SPACE_EXPAND_ENABLED, DEFAULT_SHORTCUT_SPACE_EXPAND_ENABLED); }
    public static boolean writeShortcutSpaceExpandEnabled(Context c, boolean v) { return writeBool(c, PREF_KEY_SHORTCUT_SPACE_EXPAND_ENABLED, v); }

    public static int readShortcutsCount(Context c) {
        Object r = invoke(c, "countShortcuts", new Class<?>[] {Context.class});
        return r instanceof Integer ? (Integer) r : 0;
    }

    public static String readShortcutsPreview(Context c, int max) {
        Object r = invoke(c, "readShortcutsPreview",
                new Class<?>[] {Context.class, int.class}, Integer.valueOf(max));
        return r instanceof String ? (String) r : "";
    }

    public static int addShortcutsFromInput(Context c, String raw) {
        Object r = invoke(c, "addFromFormattedInput",
                new Class<?>[] {Context.class, String.class}, raw);
        return r instanceof Integer ? (Integer) r : 0;
    }

    public static boolean removeShortcut(Context c, String rawTrigger) {
        Object r = invoke(c, "removeShortcut",
                new Class<?>[] {Context.class, String.class}, rawTrigger);
        return Boolean.TRUE.equals(r);
    }

    public static void clearShortcuts(Context c) {
        invoke(c, "clearAll", new Class<?>[] {Context.class});
    }

    private static Object invoke(Context c, String name, Class<?>[] types, Object... args) {
        if (c == null) return null;
        try {
            Method m = Class.forName(SHORTCUTS_STORE_CLASS).getMethod(name, types);
            Object[] call = new Object[args.length + 1];
            call[0] = c;
            System.arraycopy(args, 0, call, 1, args.length);
            return m.invoke(null, call);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean readBool(Context c, String key, boolean fallback) {
        SharedPreferences p = GboardRamblerKeyboardPrefs.preferencesOrNull(c);
        if (p == null) return fallback;
        try { return p.getBoolean(key, fallback); } catch (Throwable t) { return fallback; }
    }

    private static boolean writeBool(Context c, String key, boolean value) {
        SharedPreferences p = GboardRamblerKeyboardPrefs.preferencesOrNull(c);
        if (p == null) return false;
        try {
            boolean ok = p.edit().putBoolean(key, value).commit();
            GboardSwiftKeyRuntime.invalidateCache();
            return ok;
        } catch (Throwable t) { return false; }
    }
}
