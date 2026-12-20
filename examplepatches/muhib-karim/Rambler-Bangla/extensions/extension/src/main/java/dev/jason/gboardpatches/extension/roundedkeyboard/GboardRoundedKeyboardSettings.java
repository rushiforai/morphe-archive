package dev.jason.gboardpatches.extension.roundedkeyboard;

import android.content.SharedPreferences;
import java.util.Map;

public final class GboardRoundedKeyboardSettings {
    public static final String PREF_KEY_ENABLED = "pref_rounded_keyboard_panel_enabled", PREF_KEY_MODE = "pref_rounded_keyboard_panel_mode";
    public static final String PREF_KEY_TOP_RADIUS_DP = "pref_rounded_keyboard_panel_top_radius_dp", PREF_KEY_BOTTOM_RADIUS_DP = "pref_rounded_keyboard_panel_bottom_radius_dp";
    private GboardRoundedKeyboardSettings() {}

    public static GboardRoundedKeyboardConfig readSnapshot(SharedPreferences p) {
        GboardRoundedKeyboardConfig s = readSnapshotOrNull(p); return s == null ? GboardRoundedKeyboardConfig.defaults() : s;
    }

    public static GboardRoundedKeyboardConfig readSnapshotOrNull(SharedPreferences p) {
        if (p == null) return null;
        try {
            Map<String, ?> v = p.getAll(); if (v == null) return null;
            Boolean enabled = readBoolean(v, p); GboardRoundedKeyboardConfig.Mode mode = readMode(v, p);
            Integer top = readRadius(v, p, PREF_KEY_TOP_RADIUS_DP), bottom = readRadius(v, p, PREF_KEY_BOTTOM_RADIUS_DP);
            return enabled == null || mode == null || top == null || bottom == null ? null : new GboardRoundedKeyboardConfig(enabled, mode, top, bottom);
        } catch (Throwable ignored) { return null; }
    }

    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return; GboardRoundedKeyboardConfig s = readSnapshot(p);
        commit(p, e -> e.putBoolean(PREF_KEY_ENABLED, s.isEnabled()).putString(PREF_KEY_MODE, s.getMode().storedValue())
                .putString(PREF_KEY_TOP_RADIUS_DP, Integer.toString(s.getTopRadiusDp())).putString(PREF_KEY_BOTTOM_RADIUS_DP, Integer.toString(s.getBottomRadiusDp())));
    }

    public static boolean writeEnabled(SharedPreferences p, boolean v) { return commit(p, e -> e.putBoolean(PREF_KEY_ENABLED, v)); }
    public static boolean writeMode(SharedPreferences p, GboardRoundedKeyboardConfig.Mode m) {
        String v = (m == null ? GboardRoundedKeyboardConfig.DEFAULT_MODE : m).storedValue(); return commit(p, e -> e.putString(PREF_KEY_MODE, v));
    }
    public static boolean writeTopRadiusDp(SharedPreferences p, int dp) { return writeRadius(p, PREF_KEY_TOP_RADIUS_DP, dp); }
    public static boolean writeBottomRadiusDp(SharedPreferences p, int dp) { return writeRadius(p, PREF_KEY_BOTTOM_RADIUS_DP, dp); }
    public static boolean restoreDefaultRadii(SharedPreferences p) {
        String def = Integer.toString(GboardRoundedKeyboardConfig.DEFAULT_RADIUS_DP);
        return commit(p, e -> e.putString(PREF_KEY_TOP_RADIUS_DP, def).putString(PREF_KEY_BOTTOM_RADIUS_DP, def));
    }

    private static boolean writeRadius(SharedPreferences p, String key, int dp) {
        String v = Integer.toString(GboardRoundedKeyboardConfig.sanitizeRadiusDp(dp)); return commit(p, e -> e.putString(key, v));
    }

    private static Boolean readBoolean(Map<String, ?> v, SharedPreferences p) {
        Object raw = v.get(PREF_KEY_ENABLED);
        if (raw == null && !p.contains(PREF_KEY_ENABLED)) return GboardRoundedKeyboardConfig.DEFAULT_ENABLED;
        if (raw instanceof Boolean b) return b;
        if (raw instanceof String s) { if ("true".equalsIgnoreCase(s)) return Boolean.TRUE; if ("false".equalsIgnoreCase(s)) return Boolean.FALSE; }
        return null;
    }

    private static GboardRoundedKeyboardConfig.Mode readMode(Map<String, ?> v, SharedPreferences p) {
        Object raw = v.get(PREF_KEY_MODE);
        if (raw == null && !p.contains(PREF_KEY_MODE)) return GboardRoundedKeyboardConfig.DEFAULT_MODE;
        return raw instanceof String s ? GboardRoundedKeyboardConfig.Mode.fromStoredValue(s) : null;
    }

    private static Integer readRadius(Map<String, ?> v, SharedPreferences p, String key) {
        Object raw = v.get(key);
        if (raw == null && !p.contains(key)) return GboardRoundedKeyboardConfig.DEFAULT_RADIUS_DP;
        try {
            int parsed = raw instanceof Integer i ? i : raw instanceof String s ? Integer.parseInt(s.trim()) : -1;
            return parsed >= GboardRoundedKeyboardConfig.MIN_RADIUS_DP && parsed <= GboardRoundedKeyboardConfig.MAX_RADIUS_DP ? parsed : null;
        } catch (NumberFormatException ignored) { return null; }
    }

    private static boolean commit(SharedPreferences p, java.util.function.Consumer<SharedPreferences.Editor> m) {
        if (p == null) return false;
        try { SharedPreferences.Editor e = p.edit(); m.accept(e); return e.commit(); } catch (Throwable ignored) { return false; }
    }
}
