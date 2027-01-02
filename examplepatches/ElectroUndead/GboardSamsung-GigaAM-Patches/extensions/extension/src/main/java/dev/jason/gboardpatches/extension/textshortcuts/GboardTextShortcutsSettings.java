package dev.jason.gboardpatches.extension.textshortcuts;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Persistent storage for Samsung Keyboard-style case-sensitive Text Shortcuts (shortcut -> phrase).
 */
public final class GboardTextShortcutsSettings {
    public static final String PREF_FILE = "gboard_text_shortcuts";
    public static final String KEY_ENABLED = "pref_text_shortcuts_enabled";
    public static final String KEY_EXPANSION_MODE = "pref_text_shortcuts_mode";
    public static final String KEY_ENTRIES_JSON = "pref_text_shortcuts_entries";

    /** Show clickable Samsung-style chip in suggestion strip (default). */
    public static final int MODE_SUGGESTION = 0;
    /** Auto-expand shortcut when Space or punctuation is pressed. */
    public static final int MODE_AUTO_SPACE = 1;
    /** Both: show clickable suggestion chip AND auto-expand on Space/punctuation. */
    public static final int MODE_BOTH = 2;

    public static final boolean DEFAULT_ENABLED = false;
    public static final int DEFAULT_MODE = MODE_SUGGESTION;
    public static final int MAX_SHORTCUT_LENGTH = 64;
    public static final int MAX_PHRASE_LENGTH = 4000;

    private static volatile Snapshot cachedSnapshot;

    private GboardTextShortcutsSettings() {
    }

    public static final class Entry {
        public final String shortcut;
        public final String phrase;

        public Entry(String shortcut, String phrase) {
            this.shortcut = shortcut;
            this.phrase = phrase;
        }
    }

    public static final class Snapshot {
        public final boolean enabled;
        public final int expansionMode;
        public final Map<String, String> shortcutToPhrase;
        public final int maxShortcutLength;

        Snapshot(boolean enabled, int expansionMode,
                Map<String, String> shortcutToPhrase, int maxShortcutLength) {
            this.enabled = enabled;
            this.expansionMode = expansionMode;
            this.shortcutToPhrase = shortcutToPhrase;
            this.maxShortcutLength = maxShortcutLength;
        }

        public boolean showsSuggestionChip() {
            return expansionMode == MODE_SUGGESTION || expansionMode == MODE_BOTH;
        }

        public boolean autoExpandsOnSpace() {
            return expansionMode == MODE_AUTO_SPACE || expansionMode == MODE_BOTH;
        }
    }

    public static SharedPreferences prefs(Context context) {
        return GboardPatchesSettings.openPreferences(context, PREF_FILE);
    }

    public static boolean isEnabled(Context context) {
        SharedPreferences p = prefs(context);
        return p == null ? DEFAULT_ENABLED : p.getBoolean(KEY_ENABLED, DEFAULT_ENABLED);
    }

    public static void setEnabled(Context context, boolean enabled) {
        SharedPreferences p = prefs(context);
        if (p == null) {
            return;
        }
        p.edit().putBoolean(KEY_ENABLED, enabled).apply();
        invalidateCache();
    }

    public static int getExpansionMode(Context context) {
        SharedPreferences p = prefs(context);
        int raw = p == null ? DEFAULT_MODE : p.getInt(KEY_EXPANSION_MODE, DEFAULT_MODE);
        return clampMode(raw);
    }

    public static void setExpansionMode(Context context, int mode) {
        SharedPreferences p = prefs(context);
        if (p == null) {
            return;
        }
        p.edit().putInt(KEY_EXPANSION_MODE, clampMode(mode)).apply();
        invalidateCache();
    }

    public static int clampMode(int mode) {
        if (mode < MODE_SUGGESTION || mode > MODE_BOTH) {
            return DEFAULT_MODE;
        }
        return mode;
    }

    public static List<Entry> readEntries(Context context) {
        SharedPreferences p = prefs(context);
        if (p == null) {
            return Collections.emptyList();
        }
        return parseEntriesJson(p.getString(KEY_ENTRIES_JSON, ""));
    }

    public static Snapshot readSnapshot(Context context) {
        SharedPreferences p = prefs(context);
        if (p == null) {
            return new Snapshot(DEFAULT_ENABLED, DEFAULT_MODE, Collections.emptyMap(), 0);
        }
        boolean enabled = p.getBoolean(KEY_ENABLED, DEFAULT_ENABLED);
        int mode = clampMode(p.getInt(KEY_EXPANSION_MODE, DEFAULT_MODE));
        List<Entry> entries = parseEntriesJson(p.getString(KEY_ENTRIES_JSON, ""));
        LinkedHashMap<String, String> map = new LinkedHashMap<>(entries.size());
        int maxLen = 0;
        for (Entry e : entries) {
            map.put(e.shortcut, e.phrase);
            if (e.shortcut.length() > maxLen) {
                maxLen = e.shortcut.length();
            }
        }
        Snapshot built = new Snapshot(enabled, mode, Collections.unmodifiableMap(map), maxLen);
        cachedSnapshot = built;
        return built;
    }

    public static void invalidateCache() {
        cachedSnapshot = null;
    }

    public static boolean isValidShortcut(String shortcut) {
        if (shortcut == null || shortcut.isEmpty() || shortcut.length() > MAX_SHORTCUT_LENGTH) {
            return false;
        }
        for (int i = 0; i < shortcut.length(); i++) {
            if (Character.isWhitespace(shortcut.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isValidPhrase(String phrase) {
        return phrase != null && !phrase.trim().isEmpty() && phrase.length() <= MAX_PHRASE_LENGTH;
    }

    public static boolean upsertEntry(Context context, String previousShortcut,
            String newShortcut, String phrase) {
        SharedPreferences p = prefs(context);
        if (p == null || !isValidShortcut(newShortcut) || !isValidPhrase(phrase)) {
            return false;
        }
        List<Entry> current = readEntries(context);
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        for (Entry e : current) {
            map.put(e.shortcut, e.phrase);
        }
        if (previousShortcut != null && !previousShortcut.equals(newShortcut)) {
            map.remove(previousShortcut);
        }
        map.put(newShortcut, phrase);
        List<Entry> updated = new ArrayList<>(map.size());
        for (Map.Entry<String, String> e : map.entrySet()) {
            updated.add(new Entry(e.getKey(), e.getValue()));
        }
        p.edit().putString(KEY_ENTRIES_JSON, encodeEntriesJson(updated)).apply();
        invalidateCache();
        return true;
    }

    public static boolean deleteEntry(Context context, String shortcut) {
        SharedPreferences p = prefs(context);
        if (p == null || shortcut == null) {
            return false;
        }
        List<Entry> current = readEntries(context);
        List<Entry> updated = new ArrayList<>(current.size());
        boolean removed = false;
        for (Entry e : current) {
            if (shortcut.equals(e.shortcut)) {
                removed = true;
            } else {
                updated.add(e);
            }
        }
        if (!removed) {
            return false;
        }
        p.edit().putString(KEY_ENTRIES_JSON, encodeEntriesJson(updated)).apply();
        invalidateCache();
        return true;
    }

    public static List<Entry> parseEntriesJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Entry> out = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String s = obj.optString("s", "");
                String p = obj.optString("p", "");
                if (isValidShortcut(s) && isValidPhrase(p)) {
                    out.add(new Entry(s, p));
                }
            }
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
        return out;
    }

    public static String encodeEntriesJson(List<Entry> entries) {
        JSONArray array = new JSONArray();
        if (entries != null) {
            for (Entry e : entries) {
                if (e == null || !isValidShortcut(e.shortcut) || !isValidPhrase(e.phrase)) {
                    continue;
                }
                try {
                    array.put(new JSONObject()
                            .put("s", e.shortcut)
                            .put("p", e.phrase));
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }
}
