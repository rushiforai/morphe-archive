package dev.jason.gboardpatches.extension.customtheme;

import android.content.SharedPreferences;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Runtime settings for Custom Theme and System Day/Night theme switching. */
final class GboardCustomThemeSettings {
    static final String ENABLED_KEY = "pref_custom_theme_enabled";
    static final boolean DEFAULT_ENABLED = false;

    static final String DAY_NIGHT_ENABLED_KEY = "pref_custom_theme_day_night_enabled";
    static final boolean DEFAULT_DAY_NIGHT_ENABLED = false;

    static final String DAY_THEME_SPEC_KEY = "pref_custom_theme_day_spec";
    static final String DAY_THEME_LABEL_KEY = "pref_custom_theme_day_label";
    static final String DAY_THEME_KEY_BORDER_KEY = "pref_custom_theme_day_key_border";

    static final String NIGHT_THEME_SPEC_KEY = "pref_custom_theme_night_spec";
    static final String NIGHT_THEME_LABEL_KEY = "pref_custom_theme_night_label";
    static final String NIGHT_THEME_KEY_BORDER_KEY = "pref_custom_theme_night_key_border";

    static final String FORCE_DAY_APPS_KEY = "pref_custom_theme_force_day_apps";
    static final String FORCE_NIGHT_APPS_KEY = "pref_custom_theme_force_night_apps";

    static final String SPEC_UNSET = "";
    static final String SPEC_STOCK_DYNAMIC_LIGHT = "__stock_dynamic_light__";
    static final String SPEC_STOCK_DYNAMIC_DARK = "__stock_dynamic_dark__";
    static final String SPEC_STOCK_SYSTEM_LIGHT = "__stock_system_light__";
    static final String SPEC_STOCK_SYSTEM_DARK = "__stock_system_dark__";

    static final String KEY_BORDER_DEFAULT = "default";
    static final String KEY_BORDER_ON = "on";
    static final String KEY_BORDER_OFF = "off";

    private GboardCustomThemeSettings() {
    }

    static boolean readEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, ENABLED_KEY, DEFAULT_ENABLED);
    }

    static boolean writeEnabled(SharedPreferences preferences, boolean enabled) {
        if (preferences == null) return false;
        boolean ok = preferences.edit().putBoolean(ENABLED_KEY, enabled).commit();
        if (ok) GboardCustomThemeDayNightRuntime.onThemePreferenceUpdated();
        return ok;
    }

    static boolean readDayNightEnabled(SharedPreferences preferences) {
        return readBoolean(preferences, DAY_NIGHT_ENABLED_KEY, DEFAULT_DAY_NIGHT_ENABLED);
    }

    static boolean writeDayNightEnabled(SharedPreferences preferences, boolean enabled) {
        if (preferences == null) return false;
        boolean ok = preferences.edit().putBoolean(DAY_NIGHT_ENABLED_KEY, enabled).commit();
        if (ok) GboardCustomThemeDayNightRuntime.onThemePreferenceUpdated();
        return ok;
    }

    static String readSlotSpec(SharedPreferences preferences, boolean night) {
        return readString(preferences, night ? NIGHT_THEME_SPEC_KEY : DAY_THEME_SPEC_KEY, SPEC_UNSET);
    }

    static String readSlotLabel(SharedPreferences preferences, boolean night) {
        return readString(preferences, night ? NIGHT_THEME_LABEL_KEY : DAY_THEME_LABEL_KEY, "");
    }

    static String readSlotKeyBorder(SharedPreferences preferences, boolean night) {
        String raw = readString(
                preferences,
                night ? NIGHT_THEME_KEY_BORDER_KEY : DAY_THEME_KEY_BORDER_KEY,
                KEY_BORDER_DEFAULT);
        return sanitizeKeyBorder(raw);
    }

    static boolean writeSlotTheme(
            SharedPreferences preferences,
            boolean night,
            String spec,
            String label,
            String keyBorder) {
        if (preferences == null) return false;
        String safeSpec = spec == null ? SPEC_UNSET : spec.trim();
        String safeLabel = label == null ? "" : label.trim();
        String specKey = night ? NIGHT_THEME_SPEC_KEY : DAY_THEME_SPEC_KEY;
        String labelKey = night ? NIGHT_THEME_LABEL_KEY : DAY_THEME_LABEL_KEY;
        String borderKey = night ? NIGHT_THEME_KEY_BORDER_KEY : DAY_THEME_KEY_BORDER_KEY;
        SharedPreferences.Editor editor = preferences.edit()
                .putString(specKey, safeSpec)
                .putString(labelKey, safeLabel);
        if (keyBorder != null) {
            editor.putString(borderKey, sanitizeKeyBorder(keyBorder));
        }
        boolean ok = editor.commit();
        if (ok) GboardCustomThemeDayNightRuntime.onThemePreferenceUpdated();
        return ok;
    }

    static boolean writeSlotKeyBorder(
            SharedPreferences preferences, boolean night, String keyBorder) {
        if (preferences == null) return false;
        String borderKey = night ? NIGHT_THEME_KEY_BORDER_KEY : DAY_THEME_KEY_BORDER_KEY;
        boolean ok = preferences.edit()
                .putString(borderKey, sanitizeKeyBorder(keyBorder))
                .commit();
        if (ok) GboardCustomThemeDayNightRuntime.onThemePreferenceUpdated();
        return ok;
    }

    static Set<String> readForceDayApps(SharedPreferences preferences) {
        return readPackageSet(preferences, FORCE_DAY_APPS_KEY);
    }

    static Set<String> readForceNightApps(SharedPreferences preferences) {
        return readPackageSet(preferences, FORCE_NIGHT_APPS_KEY);
    }

    static boolean writeForceDayApps(SharedPreferences preferences, Set<String> packages) {
        return writeExclusivePackageSet(preferences, FORCE_DAY_APPS_KEY, FORCE_NIGHT_APPS_KEY, packages);
    }

    static boolean writeForceNightApps(SharedPreferences preferences, Set<String> packages) {
        return writeExclusivePackageSet(preferences, FORCE_NIGHT_APPS_KEY, FORCE_DAY_APPS_KEY, packages);
    }

    static String sanitizeKeyBorder(String value) {
        if (KEY_BORDER_ON.equals(value)) return KEY_BORDER_ON;
        if (KEY_BORDER_OFF.equals(value)) return KEY_BORDER_OFF;
        return KEY_BORDER_DEFAULT;
    }

    static boolean isStockSentinel(String spec) {
        return SPEC_STOCK_DYNAMIC_LIGHT.equals(spec)
                || SPEC_STOCK_DYNAMIC_DARK.equals(spec)
                || SPEC_STOCK_SYSTEM_LIGHT.equals(spec)
                || SPEC_STOCK_SYSTEM_DARK.equals(spec);
    }

    static Set<String> parsePackageNames(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptySet();
        }
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        for (String part : raw.split("[,;\\s]+")) {
            String trimmed = part == null ? "" : part.trim();
            if (isValidPackageName(trimmed)) {
                out.add(trimmed);
            }
        }
        return Collections.unmodifiableSet(out);
    }

    static boolean isValidPackageName(String pkg) {
        if (pkg == null || pkg.isEmpty() || pkg.indexOf('.') <= 0 || pkg.endsWith(".")) {
            return false;
        }
        for (int index = 0; index < pkg.length(); index++) {
            char c = pkg.charAt(index);
            boolean ok = (c >= 'a' && c <= 'z')
                    || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9')
                    || c == '_' || c == '.';
            if (!ok) return false;
        }
        return true;
    }

    private static boolean readBoolean(
            SharedPreferences preferences, String key, boolean fallback) {
        if (preferences == null) return fallback;
        try {
            Object raw = preferences.getAll().get(key);
            if (raw instanceof Boolean value) {
                return value;
            }
            if (raw instanceof String value) {
                String trimmed = value.trim();
                if ("true".equalsIgnoreCase(trimmed)) return true;
                if ("false".equalsIgnoreCase(trimmed)) return false;
            }
        } catch (Throwable ignored) {
            // Invalid or unavailable preferences fail closed.
        }
        return fallback;
    }

    private static String readString(
            SharedPreferences preferences, String key, String fallback) {
        if (preferences == null) return fallback;
        try {
            Object raw = preferences.getAll().get(key);
            if (raw instanceof String value) {
                return value;
            }
        } catch (Throwable ignored) {
            // Invalid or unavailable preferences fail closed.
        }
        return fallback;
    }

    private static Set<String> readPackageSet(SharedPreferences preferences, String key) {
        if (preferences == null) return Collections.emptySet();
        try {
            Object raw = preferences.getAll().get(key);
            if (!(raw instanceof Set<?> set) || set.isEmpty()) {
                return Collections.emptySet();
            }
            LinkedHashSet<String> sanitized = new LinkedHashSet<String>();
            for (Object entry : set) {
                if (entry instanceof String pkg) {
                    String trimmed = pkg.trim();
                    if (!trimmed.isEmpty()) {
                        sanitized.add(trimmed);
                    }
                }
            }
            return Collections.unmodifiableSet(sanitized);
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    private static boolean writeExclusivePackageSet(
            SharedPreferences preferences,
            String targetKey,
            String oppositeKey,
            Set<String> packages) {
        if (preferences == null) return false;
        LinkedHashSet<String> sanitized = new LinkedHashSet<String>();
        if (packages != null) {
            for (String pkg : packages) {
                if (pkg == null) continue;
                String trimmed = pkg.trim();
                if (!trimmed.isEmpty()) {
                    sanitized.add(trimmed);
                }
            }
        }
        Set<String> opposite = readPackageSet(preferences, oppositeKey);
        SharedPreferences.Editor editor = preferences.edit().putStringSet(targetKey, sanitized);
        if (!sanitized.isEmpty() && !opposite.isEmpty()) {
            LinkedHashSet<String> filteredOpposite = new LinkedHashSet<String>();
            for (String pkg : opposite) {
                if (!sanitized.contains(pkg)) {
                    filteredOpposite.add(pkg);
                }
            }
            if (filteredOpposite.size() != opposite.size()) {
                editor.putStringSet(oppositeKey, filteredOpposite);
            }
        }
        boolean ok = editor.commit();
        if (ok) GboardCustomThemeDayNightRuntime.onThemePreferenceUpdated();
        return ok;
    }
}
