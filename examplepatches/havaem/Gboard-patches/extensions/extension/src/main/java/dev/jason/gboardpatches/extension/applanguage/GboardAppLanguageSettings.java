package dev.jason.gboardpatches.extension.applanguage;

import android.content.SharedPreferences;

import java.util.LinkedHashMap;
import java.util.Map;

/** Stored languages per app; the format code has no Android types so it can be unit tested. */
public final class GboardAppLanguageSettings {
    public static final String ENABLED = "pref_app_language_enabled";
    /** One app per line: package, subtype hash, app name, language name, tab separated. */
    public static final String APPS = "pref_app_language_apps";
    static final int MAX_APPS = 50;

    private GboardAppLanguageSettings() { }

    /** The keyboard language last used in one app. */
    public static final class Entry {
        public final int subtype;
        public final String appLabel;
        public final String languageLabel;

        public Entry(int subtype, String appLabel, String languageLabel) {
            this.subtype = subtype;
            this.appLabel = appLabel;
            this.languageLabel = languageLabel;
        }
    }

    public static boolean enabled(SharedPreferences preferences) {
        return preferences != null && preferences.getBoolean(ENABLED, true);
    }

    public static Map<String, Entry> apps(SharedPreferences preferences) {
        return decode(preferences == null ? null : preferences.getString(APPS, null));
    }

    public static boolean writeApps(SharedPreferences preferences, Map<String, Entry> apps) {
        return preferences != null && preferences.edit().putString(APPS, encode(apps)).commit();
    }

    /** {@code packageName} moves to the front; the oldest apps drop off past the limit. */
    static Map<String, Entry> with(Map<String, Entry> apps, String packageName, Entry entry) {
        Map<String, Entry> result = new LinkedHashMap<>();
        result.put(packageName, entry);
        for (Map.Entry<String, Entry> app : apps.entrySet()) {
            if (result.size() >= MAX_APPS) break;
            result.putIfAbsent(app.getKey(), app.getValue());
        }
        return result;
    }

    static String encode(Map<String, Entry> apps) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Entry> app : apps.entrySet()) {
            Entry entry = app.getValue();
            out.append(app.getKey()).append('\t').append(entry.subtype).append('\t')
                    .append(clean(entry.appLabel)).append('\t')
                    .append(clean(entry.languageLabel)).append('\n');
        }
        return out.toString();
    }

    /** Insertion-ordered; malformed lines are skipped. */
    static Map<String, Entry> decode(String value) {
        Map<String, Entry> result = new LinkedHashMap<>();
        if (value == null || value.isEmpty()) return result;
        for (String line : value.split("\n")) {
            String[] parts = line.split("\t", -1);
            if (parts.length < 4 || parts[0].isEmpty()) continue;
            try {
                result.put(parts[0], new Entry(Integer.parseInt(parts[1]),
                        parts[2].isEmpty() ? parts[0] : parts[2], parts[3]));
            } catch (NumberFormatException ignored) {
                // Skip the line.
            }
        }
        return result;
    }

    private static String clean(String value) {
        return value == null ? "" : value.replace('\t', ' ').replace('\n', ' ');
    }
}
