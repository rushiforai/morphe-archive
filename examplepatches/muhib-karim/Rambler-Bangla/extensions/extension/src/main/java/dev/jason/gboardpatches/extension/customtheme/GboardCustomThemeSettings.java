package dev.jason.gboardpatches.extension.customtheme;

import android.content.SharedPreferences;
import java.util.*;

/** Runtime settings for Custom Theme and System Day/Night theme switching. */
final class GboardCustomThemeSettings {
    static final String ENABLED_KEY = "pref_custom_theme_enabled", DAY_NIGHT_ENABLED_KEY = "pref_custom_theme_day_night_enabled",
            DAY_THEME_SPEC_KEY = "pref_custom_theme_day_spec", DAY_THEME_LABEL_KEY = "pref_custom_theme_day_label",
            DAY_THEME_KEY_BORDER_KEY = "pref_custom_theme_day_key_border", NIGHT_THEME_SPEC_KEY = "pref_custom_theme_night_spec",
            NIGHT_THEME_LABEL_KEY = "pref_custom_theme_night_label", NIGHT_THEME_KEY_BORDER_KEY = "pref_custom_theme_night_key_border",
            FORCE_DAY_APPS_KEY = "pref_custom_theme_force_day_apps", FORCE_NIGHT_APPS_KEY = "pref_custom_theme_force_night_apps",
            SPEC_UNSET = "", SPEC_STOCK_DYNAMIC_LIGHT = "__stock_dynamic_light__", SPEC_STOCK_DYNAMIC_DARK = "__stock_dynamic_dark__",
            SPEC_STOCK_SYSTEM_LIGHT = "__stock_system_light__", SPEC_STOCK_SYSTEM_DARK = "__stock_system_dark__",
            KEY_BORDER_DEFAULT = "default", KEY_BORDER_ON = "on", KEY_BORDER_OFF = "off";
    static final boolean DEFAULT_ENABLED = false, DEFAULT_DAY_NIGHT_ENABLED = false;

    private GboardCustomThemeSettings() {}

    static boolean readEnabled(SharedPreferences prefs) { return readBool(prefs, ENABLED_KEY, DEFAULT_ENABLED); }
    static boolean writeEnabled(SharedPreferences prefs, boolean v) { return commitBool(prefs, ENABLED_KEY, v); }
    static boolean readDayNightEnabled(SharedPreferences prefs) { return readBool(prefs, DAY_NIGHT_ENABLED_KEY, DEFAULT_DAY_NIGHT_ENABLED); }
    static boolean writeDayNightEnabled(SharedPreferences prefs, boolean v) { return commitBool(prefs, DAY_NIGHT_ENABLED_KEY, v); }

    static String readSlotSpec(SharedPreferences prefs, boolean night) { return readStr(prefs, night ? NIGHT_THEME_SPEC_KEY : DAY_THEME_SPEC_KEY, SPEC_UNSET); }
    static String readSlotLabel(SharedPreferences prefs, boolean night) { return readStr(prefs, night ? NIGHT_THEME_LABEL_KEY : DAY_THEME_LABEL_KEY, ""); }
    static String readSlotKeyBorder(SharedPreferences prefs, boolean night) { return sanitizeKeyBorder(readStr(prefs, night ? NIGHT_THEME_KEY_BORDER_KEY : DAY_THEME_KEY_BORDER_KEY, KEY_BORDER_DEFAULT)); }

    static boolean writeSlotTheme(SharedPreferences prefs, boolean night, String spec, String label, String keyBorder) {
        if (prefs == null) return false;
        SharedPreferences.Editor ed = prefs.edit()
                .putString(night ? NIGHT_THEME_SPEC_KEY : DAY_THEME_SPEC_KEY, spec == null ? SPEC_UNSET : spec.trim())
                .putString(night ? NIGHT_THEME_LABEL_KEY : DAY_THEME_LABEL_KEY, label == null ? "" : label.trim());
        if (keyBorder != null) ed.putString(night ? NIGHT_THEME_KEY_BORDER_KEY : DAY_THEME_KEY_BORDER_KEY, sanitizeKeyBorder(keyBorder));
        return commitAndNotify(prefs, ed);
    }

    static boolean writeSlotKeyBorder(SharedPreferences prefs, boolean night, String keyBorder) {
        return commitAndNotify(prefs, prefs == null ? null : prefs.edit().putString(night ? NIGHT_THEME_KEY_BORDER_KEY : DAY_THEME_KEY_BORDER_KEY, sanitizeKeyBorder(keyBorder)));
    }

    static Set<String> readForceDayApps(SharedPreferences prefs) { return readPackageSet(prefs, FORCE_DAY_APPS_KEY); }
    static Set<String> readForceNightApps(SharedPreferences prefs) { return readPackageSet(prefs, FORCE_NIGHT_APPS_KEY); }
    static boolean writeForceDayApps(SharedPreferences prefs, Set<String> pkgs) { return writeExclusivePackageSet(prefs, FORCE_DAY_APPS_KEY, FORCE_NIGHT_APPS_KEY, pkgs); }
    static boolean writeForceNightApps(SharedPreferences prefs, Set<String> pkgs) { return writeExclusivePackageSet(prefs, FORCE_NIGHT_APPS_KEY, FORCE_DAY_APPS_KEY, pkgs); }

    static String sanitizeKeyBorder(String value) {
        return KEY_BORDER_ON.equals(value) ? KEY_BORDER_ON : KEY_BORDER_OFF.equals(value) ? KEY_BORDER_OFF : KEY_BORDER_DEFAULT;
    }

    static boolean isStockSentinel(String spec) {
        return SPEC_STOCK_DYNAMIC_LIGHT.equals(spec) || SPEC_STOCK_DYNAMIC_DARK.equals(spec)
                || SPEC_STOCK_SYSTEM_LIGHT.equals(spec) || SPEC_STOCK_SYSTEM_DARK.equals(spec);
    }

    static Set<String> parsePackageNames(String raw) {
        if (raw == null || raw.trim().isEmpty()) return Collections.emptySet();
        LinkedHashSet<String> out = new LinkedHashSet<>();
        for (String part : raw.split("[,;\\s]+")) {
            String trimmed = part == null ? "" : part.trim();
            if (isValidPackageName(trimmed)) out.add(trimmed);
        }
        return Collections.unmodifiableSet(out);
    }

    static boolean isValidPackageName(String pkg) {
        if (pkg == null || pkg.isEmpty() || pkg.indexOf('.') <= 0 || pkg.endsWith(".")) return false;
        for (int i = 0; i < pkg.length(); i++) {
            char c = pkg.charAt(i);
            if (!((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '.')) return false;
        }
        return true;
    }

    private static boolean commitBool(SharedPreferences prefs, String key, boolean v) {
        return commitAndNotify(prefs, prefs == null ? null : prefs.edit().putBoolean(key, v));
    }

    private static boolean commitAndNotify(SharedPreferences prefs, SharedPreferences.Editor editor) {
        if (prefs == null || editor == null) return false;
        boolean ok = editor.commit();
        if (ok) GboardCustomThemeDayNightRuntime.onThemePreferenceUpdated();
        return ok;
    }

    private static boolean readBool(SharedPreferences prefs, String key, boolean fallback) {
        if (prefs == null) return fallback;
        try { return prefs.getBoolean(key, fallback); }
        catch (ClassCastException wrongType) {
            try {
                String raw = prefs.getString(key, null);
                if (raw != null) { String t = raw.trim(); if ("true".equalsIgnoreCase(t)) return true; if ("false".equalsIgnoreCase(t)) return false; }
            } catch (Throwable ignored) {}
        } catch (Throwable ignored) {}
        return fallback;
    }

    private static String readStr(SharedPreferences prefs, String key, String fallback) {
        if (prefs == null) return fallback;
        try { String v = prefs.getString(key, fallback); return v != null ? v : fallback; } catch (Throwable ignored) { return fallback; }
    }

    private static Set<String> readPackageSet(SharedPreferences prefs, String key) {
        if (prefs == null) return Collections.emptySet();
        try {
            Set<String> set = prefs.getStringSet(key, null);
            if (set == null || set.isEmpty()) return Collections.emptySet();
            LinkedHashSet<String> out = new LinkedHashSet<>();
            for (Object entry : set) if (entry instanceof String pkg && !pkg.trim().isEmpty()) out.add(pkg.trim());
            return Collections.unmodifiableSet(out);
        } catch (Throwable ignored) { return Collections.emptySet(); }
    }

    private static boolean writeExclusivePackageSet(SharedPreferences prefs, String targetKey, String oppositeKey, Set<String> packages) {
        if (prefs == null) return false;
        LinkedHashSet<String> sanitized = new LinkedHashSet<>();
        if (packages != null) for (String pkg : packages) if (pkg != null && !pkg.trim().isEmpty()) sanitized.add(pkg.trim());
        Set<String> opposite = readPackageSet(prefs, oppositeKey);
        SharedPreferences.Editor editor = prefs.edit().putStringSet(targetKey, sanitized);
        if (!sanitized.isEmpty() && !opposite.isEmpty()) {
            LinkedHashSet<String> filtered = new LinkedHashSet<>();
            for (String pkg : opposite) if (!sanitized.contains(pkg)) filtered.add(pkg);
            if (filtered.size() != opposite.size()) editor.putStringSet(oppositeKey, filtered);
        }
        return commitAndNotify(prefs, editor);
    }
}
