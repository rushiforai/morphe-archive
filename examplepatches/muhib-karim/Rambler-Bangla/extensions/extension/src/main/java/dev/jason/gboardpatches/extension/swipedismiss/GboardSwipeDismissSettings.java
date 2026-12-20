package dev.jason.gboardpatches.extension.swipedismiss;

import android.content.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardSwipeDismissSettings {
    public static final String PREF_KEY_ENABLED = "pref_swipe_down_dismiss_keyboard_enabled";
    public static final boolean DEFAULT_ENABLED = false;
    private GboardSwipeDismissSettings() {}

    public static boolean readEnabled(Context c) { return GboardPatchesSettings.readRuntimeSetting(c, GboardSwipeDismissSettings::readEnabled, DEFAULT_ENABLED); }

    public static Boolean readEnabledOrNull(SharedPreferences p) {
        if (p == null) return null;
        Object raw = p.getAll().get(PREF_KEY_ENABLED);
        if (raw == null && !p.contains(PREF_KEY_ENABLED)) return DEFAULT_ENABLED;
        if (raw instanceof Boolean b) return b;
        if (raw instanceof String s) { if ("true".equalsIgnoreCase(s)) return Boolean.TRUE; if ("false".equalsIgnoreCase(s)) return Boolean.FALSE; }
        return null;
    }

    public static boolean readEnabled(SharedPreferences p) { Boolean v = readEnabledOrNull(p); return v != null ? v : DEFAULT_ENABLED; }
    public static void ensureDefault(SharedPreferences p) { if (p != null && !p.contains(PREF_KEY_ENABLED)) p.edit().putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED).commit(); }

    public static boolean writeEnabled(Context c, boolean enabled) {
        SharedPreferences p = c == null ? null : GboardPatchesSettings.preferencesOrNull(c); if (p == null) return false;
        try { return p.edit().putBoolean(PREF_KEY_ENABLED, enabled).commit(); } catch (RuntimeException ignored) { return false; }
    }
}
