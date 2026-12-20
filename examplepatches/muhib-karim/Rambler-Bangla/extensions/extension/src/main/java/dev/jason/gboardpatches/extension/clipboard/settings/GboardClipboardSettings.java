package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import java.util.Map;

public final class GboardClipboardSettings {
    public static final long MINUTE_MS = 60_000L, TTL_ONE_MINUTE_MS = MINUTE_MS, TTL_ONE_HOUR_MS = 60L * MINUTE_MS, INFINITE_TTL_MS = -1L;
    public static final int MAX_COUNT_TEN = 10, MAX_COUNT_ONE_HUNDRED = 100, INFINITE_MAX_COUNT = -1,
            CLIPBOARD_COLUMN_COUNT_MIN = 1, CLIPBOARD_COLUMN_COUNT_MAX = 10, CLIPBOARD_COLUMN_COUNT_ONE = 1, CLIPBOARD_COLUMN_COUNT_TWO = 2, CLIPBOARD_COLUMN_COUNT_THREE = 3,
            CLIPBOARD_CONTENT_MAX_LINES_STOCK = 5, CLIPBOARD_CONTENT_MAX_LINES_EXTENDED = 10;
    public static final String CLIPBOARD_ORDER_INDEX_MODE_NEWEST_FIRST = "newest_first", CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST = "oldest_first", PREF_VALUE_CUSTOM = "custom",
            PREF_FILE = GboardClipboardRuntime.SETTINGS_PREF_FILE, LEGACY_PREF_FILE = GboardClipboardRuntime.LEGACY_SETTINGS_PREF_FILE;
    static final String PREF_KEY_SELECT_ALL = "pref_clipboard_select_unpinned_enabled", PREF_KEY_EXCLUDE_PINNED = "pref_clipboard_exclude_pinned";

    public static final String PREF_KEY_CLIPBOARD_ENABLED = "pref_clipboard_enabled", PREF_KEY_CLIPBOARD_SHOW_COUNTDOWN = "pref_clipboard_show_countdown",
            PREF_KEY_CLIPBOARD_SHOW_CREATION_TIME = "pref_clipboard_show_creation_time", PREF_KEY_CLIPBOARD_SHOW_ORDER_INDEX = "pref_clipboard_show_order_index",
            PREF_KEY_CLIPBOARD_SHOW_SENSITIVE_CONTENT = "pref_clipboard_show_sensitive_content", PREF_KEY_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED = "pref_clipboard_card_preview_limit_enabled",
            PREF_KEY_CLIPBOARD_ORDER_INDEX_MODE = "pref_clipboard_order_index_mode", PREF_KEY_CLIPBOARD_COLUMN_COUNT = "pref_clipboard_column_count",
            PREF_KEY_CLIPBOARD_TTL_MS = "pref_clipboard_ttl_ms", PREF_KEY_CLIPBOARD_MAX_COUNT = "pref_clipboard_max_count",
            PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES = "pref_clipboard_content_max_lines", PREF_KEY_CLIPBOARD_TTL_CUSTOM_MINUTES = "pref_clipboard_ttl_custom_minutes",
            PREF_KEY_CLIPBOARD_MAX_COUNT_CUSTOM = "pref_clipboard_max_count_custom", PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM = "pref_clipboard_content_max_lines_custom";

    public static final boolean DEFAULT_CLIPBOARD_ENABLED = true, DEFAULT_CLIPBOARD_SHOW_COUNTDOWN = true,
            DEFAULT_CLIPBOARD_SHOW_CREATION_TIME = false, DEFAULT_CLIPBOARD_SHOW_ORDER_INDEX = true,
            DEFAULT_CLIPBOARD_SHOW_SENSITIVE_CONTENT = false, DEFAULT_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED = false;
    public static final String DEFAULT_CLIPBOARD_ORDER_INDEX_MODE = CLIPBOARD_ORDER_INDEX_MODE_NEWEST_FIRST;
    public static final int DEFAULT_CLIPBOARD_COLUMN_COUNT = CLIPBOARD_COLUMN_COUNT_TWO, DEFAULT_CLIPBOARD_MAX_COUNT = MAX_COUNT_ONE_HUNDRED,
            DEFAULT_CLIPBOARD_CONTENT_MAX_LINES = CLIPBOARD_CONTENT_MAX_LINES_STOCK, DEFAULT_CLIPBOARD_TTL_CUSTOM_MINUTES = 60,
            DEFAULT_CLIPBOARD_MAX_COUNT_CUSTOM = MAX_COUNT_ONE_HUNDRED, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM = CLIPBOARD_CONTENT_MAX_LINES_EXTENDED;
    public static final long DEFAULT_CLIPBOARD_TTL_MS = TTL_ONE_HOUR_MS;

    private static final String[] BOOL_KEYS = { PREF_KEY_CLIPBOARD_ENABLED, PREF_KEY_CLIPBOARD_SHOW_COUNTDOWN, PREF_KEY_CLIPBOARD_SHOW_CREATION_TIME,
            PREF_KEY_CLIPBOARD_SHOW_ORDER_INDEX, PREF_KEY_CLIPBOARD_SHOW_SENSITIVE_CONTENT, PREF_KEY_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED };
    private static final boolean[] BOOL_DEFAULTS = { DEFAULT_CLIPBOARD_ENABLED, DEFAULT_CLIPBOARD_SHOW_COUNTDOWN, DEFAULT_CLIPBOARD_SHOW_CREATION_TIME,
            DEFAULT_CLIPBOARD_SHOW_ORDER_INDEX, DEFAULT_CLIPBOARD_SHOW_SENSITIVE_CONTENT, DEFAULT_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED };

    private GboardClipboardSettings() { }

    public static SharedPreferences preferences(Context context) { migrateLegacyPreferences(context); return context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE); }
    public static void ensureDefaults(Context context) { if (context != null) ensureDefaults(preferences(context)); }

    public static void ensureDefaults(SharedPreferences preferences) {
        SharedPreferences.Editor editor = null;
        for (int i = 0; i < BOOL_KEYS.length; i++) if (!preferences.contains(BOOL_KEYS[i])) { editor = ensureEditor(editor, preferences); editor.putBoolean(BOOL_KEYS[i], BOOL_DEFAULTS[i]); }
        String[][] strDefaults = {
                { PREF_KEY_CLIPBOARD_ORDER_INDEX_MODE, DEFAULT_CLIPBOARD_ORDER_INDEX_MODE },
                { PREF_KEY_CLIPBOARD_COLUMN_COUNT, Integer.toString(DEFAULT_CLIPBOARD_COLUMN_COUNT) },
                { PREF_KEY_CLIPBOARD_TTL_MS, Long.toString(DEFAULT_CLIPBOARD_TTL_MS) },
                { PREF_KEY_CLIPBOARD_MAX_COUNT, Integer.toString(DEFAULT_CLIPBOARD_MAX_COUNT) },
                { PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES, Integer.toString(DEFAULT_CLIPBOARD_CONTENT_MAX_LINES) } };
        for (String[] pair : strDefaults) if (!preferences.contains(pair[0])) { editor = ensureEditor(editor, preferences); editor.putString(pair[0], pair[1]); }
        String[] intKeys = { PREF_KEY_CLIPBOARD_TTL_CUSTOM_MINUTES, PREF_KEY_CLIPBOARD_MAX_COUNT_CUSTOM, PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM };
        int[] intDefs = { DEFAULT_CLIPBOARD_TTL_CUSTOM_MINUTES, DEFAULT_CLIPBOARD_MAX_COUNT_CUSTOM, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM };
        for (int i = 0; i < intKeys.length; i++) if (!preferences.contains(intKeys[i])) { editor = ensureEditor(editor, preferences); editor.putInt(intKeys[i], intDefs[i]); }
        editor = normalizeStoredValues(preferences, editor);
        if (editor != null) editor.apply();
    }

    private static SharedPreferences ensureAndPrefs(Context c) { SharedPreferences p = preferences(c); ensureDefaults(p); return p; }
    static boolean readSelectAll(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_SELECT_ALL, false); }
    static boolean readExcludePinned(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_EXCLUDE_PINNED, false); }
    public static boolean readClipboardEnabled(Context c) { return readClipboardEnabled(ensureAndPrefs(c)); }
    public static boolean readClipboardEnabled(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_CLIPBOARD_ENABLED, DEFAULT_CLIPBOARD_ENABLED); }
    public static boolean readClipboardShowCountdown(Context c) { return readClipboardShowCountdown(ensureAndPrefs(c)); }
    public static boolean readClipboardShowCountdown(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_CLIPBOARD_SHOW_COUNTDOWN, DEFAULT_CLIPBOARD_SHOW_COUNTDOWN); }
    public static boolean readClipboardShowCreationTime(Context c) { return readClipboardShowCreationTime(ensureAndPrefs(c)); }
    public static boolean readClipboardShowCreationTime(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_CLIPBOARD_SHOW_CREATION_TIME, DEFAULT_CLIPBOARD_SHOW_CREATION_TIME); }
    public static boolean readClipboardShowOrderIndex(Context c) { return readClipboardShowOrderIndex(ensureAndPrefs(c)); }
    public static boolean readClipboardShowOrderIndex(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_CLIPBOARD_SHOW_ORDER_INDEX, DEFAULT_CLIPBOARD_SHOW_ORDER_INDEX); }
    public static boolean readClipboardShowSensitiveContent(Context c) { return readClipboardShowSensitiveContent(ensureAndPrefs(c)); }
    public static boolean readClipboardShowSensitiveContent(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_CLIPBOARD_SHOW_SENSITIVE_CONTENT, DEFAULT_CLIPBOARD_SHOW_SENSITIVE_CONTENT); }
    public static boolean readClipboardCardPreviewLimitEnabled(Context c) { return readClipboardCardPreviewLimitEnabled(ensureAndPrefs(c)); }
    public static boolean readClipboardCardPreviewLimitEnabled(SharedPreferences p) { return readBooleanPreference(p, PREF_KEY_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED, DEFAULT_CLIPBOARD_CARD_PREVIEW_LIMIT_ENABLED); }
    public static String readClipboardOrderIndexMode(Context c) { return readClipboardOrderIndexMode(ensureAndPrefs(c)); }
    public static String readClipboardOrderIndexMode(SharedPreferences p) { return sanitizeClipboardOrderIndexMode(readStringPreference(p, PREF_KEY_CLIPBOARD_ORDER_INDEX_MODE, DEFAULT_CLIPBOARD_ORDER_INDEX_MODE)); }
    public static int readClipboardColumnCount(Context c) { return readClipboardColumnCount(ensureAndPrefs(c)); }
    public static int readClipboardColumnCount(SharedPreferences p) { return sanitizeClipboardColumnCount(readIntPreference(p, PREF_KEY_CLIPBOARD_COLUMN_COUNT, DEFAULT_CLIPBOARD_COLUMN_COUNT)); }
    public static long readClipboardTtlMs(Context c) { return readClipboardTtlMs(ensureAndPrefs(c)); }
    public static int readClipboardMaxCount(Context c) { return readClipboardMaxCount(ensureAndPrefs(c)); }
    public static int readClipboardContentMaxLines(Context c) { return readClipboardContentMaxLines(ensureAndPrefs(c)); }

    public static long readClipboardTtlMs(SharedPreferences preferences) {
        if (PREF_VALUE_CUSTOM.equals(readStringPreference(preferences, PREF_KEY_CLIPBOARD_TTL_MS, Long.toString(DEFAULT_CLIPBOARD_TTL_MS)))) {
            return ((long) readClipboardTtlCustomMinutes(preferences)) * MINUTE_MS;
        }
        long ttlMs = readLongPreference(preferences, PREF_KEY_CLIPBOARD_TTL_MS, DEFAULT_CLIPBOARD_TTL_MS);
        return ttlMs == INFINITE_TTL_MS || (ttlMs > 0L && ttlMs % MINUTE_MS == 0L) ? ttlMs : DEFAULT_CLIPBOARD_TTL_MS;
    }

    public static int readClipboardMaxCount(SharedPreferences preferences) {
        if (PREF_VALUE_CUSTOM.equals(readStringPreference(preferences, PREF_KEY_CLIPBOARD_MAX_COUNT, Integer.toString(DEFAULT_CLIPBOARD_MAX_COUNT)))) {
            return readClipboardMaxCountCustomValue(preferences);
        }
        int maxCount = readIntPreference(preferences, PREF_KEY_CLIPBOARD_MAX_COUNT, DEFAULT_CLIPBOARD_MAX_COUNT);
        return maxCount == INFINITE_MAX_COUNT || maxCount > 0 ? maxCount : DEFAULT_CLIPBOARD_MAX_COUNT;
    }

    public static int readClipboardContentMaxLines(SharedPreferences preferences) {
        if (PREF_VALUE_CUSTOM.equals(readStringPreference(preferences, PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES, Integer.toString(DEFAULT_CLIPBOARD_CONTENT_MAX_LINES)))) {
            return readClipboardContentMaxLinesCustomValue(preferences);
        }
        return sanitizePositiveInt(readIntPreference(preferences, PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES), DEFAULT_CLIPBOARD_CONTENT_MAX_LINES);
    }

    public static int readClipboardTtlCustomMinutes(SharedPreferences preferences) {
        return sanitizePositiveInt(readIntPreference(preferences, PREF_KEY_CLIPBOARD_TTL_CUSTOM_MINUTES, DEFAULT_CLIPBOARD_TTL_CUSTOM_MINUTES), DEFAULT_CLIPBOARD_TTL_CUSTOM_MINUTES);
    }

    public static int readClipboardMaxCountCustomValue(SharedPreferences preferences) {
        return sanitizePositiveInt(readIntPreference(preferences, PREF_KEY_CLIPBOARD_MAX_COUNT_CUSTOM, DEFAULT_CLIPBOARD_MAX_COUNT_CUSTOM), DEFAULT_CLIPBOARD_MAX_COUNT_CUSTOM);
    }

    public static int readClipboardContentMaxLinesCustomValue(SharedPreferences preferences) {
        return sanitizePositiveInt(readIntPreference(preferences, PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM), DEFAULT_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM);
    }

    private static SharedPreferences.Editor normalizeStoredValues(SharedPreferences prefs, SharedPreferences.Editor editor) {
        Map<String, ?> all = prefs.getAll();
        Object rawMode = all.get(PREF_KEY_CLIPBOARD_ORDER_INDEX_MODE);
        String normMode = sanitizeClipboardOrderIndexMode(readStringFromObject(rawMode, DEFAULT_CLIPBOARD_ORDER_INDEX_MODE));
        if (!(rawMode instanceof String) || !normMode.equals(rawMode)) { editor = ensureEditor(editor, prefs); editor.putString(PREF_KEY_CLIPBOARD_ORDER_INDEX_MODE, normMode); }
        Object rawCols = all.get(PREF_KEY_CLIPBOARD_COLUMN_COUNT);
        String normCols = Integer.toString(sanitizeClipboardColumnCount(parseIntPreferenceValue(rawCols, DEFAULT_CLIPBOARD_COLUMN_COUNT)));
        if (!(rawCols instanceof String) || !normCols.equals(rawCols)) { editor = ensureEditor(editor, prefs); editor.putString(PREF_KEY_CLIPBOARD_COLUMN_COUNT, normCols); }
        editor = normalizePreset(all, prefs, editor, PREF_KEY_CLIPBOARD_TTL_MS, PREF_KEY_CLIPBOARD_TTL_CUSTOM_MINUTES,
                MINUTE_MS, DEFAULT_CLIPBOARD_TTL_MS, TTL_ONE_MINUTE_MS, DEFAULT_CLIPBOARD_TTL_MS, INFINITE_TTL_MS, DEFAULT_CLIPBOARD_TTL_CUSTOM_MINUTES);
        editor = normalizePreset(all, prefs, editor, PREF_KEY_CLIPBOARD_MAX_COUNT, PREF_KEY_CLIPBOARD_MAX_COUNT_CUSTOM,
                1L, DEFAULT_CLIPBOARD_MAX_COUNT, MAX_COUNT_TEN, DEFAULT_CLIPBOARD_MAX_COUNT, INFINITE_MAX_COUNT, DEFAULT_CLIPBOARD_MAX_COUNT_CUSTOM);
        return normalizePreset(all, prefs, editor, PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES, PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM,
                1L, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES, CLIPBOARD_CONTENT_MAX_LINES_EXTENDED,
                DEFAULT_CLIPBOARD_CONTENT_MAX_LINES, DEFAULT_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM);
    }

    private static SharedPreferences.Editor normalizePreset(Map<String, ?> all, SharedPreferences prefs, SharedPreferences.Editor editor,
            String key, String customKey, long scale, long defPreset, long opt1, long opt2, long sentinel, int defCustom) {
        Object raw = all.get(key); String rawSel = readStringFromObject(raw, Long.toString(defPreset));
        int custom = parseIntPreferenceValue(all.get(customKey), defCustom), sanCustom = sanitizePositiveInt(custom, defCustom);
        if (PREF_VALUE_CUSTOM.equals(rawSel)) {
            if (!(raw instanceof String) || !PREF_VALUE_CUSTOM.equals(raw)) { editor = ensureEditor(editor, prefs); editor.putString(key, PREF_VALUE_CUSTOM); }
            if (custom != sanCustom) { editor = ensureEditor(editor, prefs); editor.putInt(customKey, sanCustom); }
            return editor;
        }
        long val = parseLongPreferenceValue(raw, defPreset);
        if (val > 0L && val % scale == 0L && val != opt1 && val != opt2) {
            editor = ensureEditor(editor, prefs); editor.putString(key, PREF_VALUE_CUSTOM); editor.putInt(customKey, (int) (val / scale)); return editor;
        }
        String normSel = Long.toString((val == sentinel || val == opt1 || val == opt2) ? val : defPreset);
        if (!(raw instanceof String) || !normSel.equals(rawSel)) { editor = ensureEditor(editor, prefs); editor.putString(key, normSel); }
        return editor;
    }

    private static SharedPreferences.Editor ensureEditor(SharedPreferences.Editor editor, SharedPreferences prefs) { return editor != null ? editor : prefs.edit(); }

    private static boolean readBooleanPreference(SharedPreferences p, String k, boolean def) {
        try { return p.contains(k) ? p.getBoolean(k, def) : def; } catch (ClassCastException e) { Object v = p.getAll().get(k); return v instanceof String s ? Boolean.parseBoolean(s) : def; }
    }
    private static long readLongPreference(SharedPreferences p, String k, long def) {
        try { return p.contains(k) ? p.getLong(k, def) : def; } catch (ClassCastException e) { return parseLongPreferenceValue(p.getAll().get(k), def); }
    }
    private static int readIntPreference(SharedPreferences p, String k, int def) {
        try { return p.contains(k) ? p.getInt(k, def) : def; } catch (ClassCastException e) { return parseIntPreferenceValue(p.getAll().get(k), def); }
    }
    static String readStringPreference(SharedPreferences p, String k, String def) {
        try { if (!p.contains(k)) return def; String v = p.getString(k, null); return v != null ? v : def; } catch (ClassCastException e) { return readStringFromObject(p.getAll().get(k), def); }
    }

    private static String readStringFromObject(Object v, String def) {
        return v instanceof String s ? s : v instanceof Number n ? Long.toString(n.longValue()) : v instanceof Boolean b ? Boolean.toString(b) : def;
    }
    private static long parseLongPreferenceValue(Object v, long def) {
        if (v instanceof Number n) return n.longValue(); if (v instanceof String s) try { return Long.parseLong(s); } catch (NumberFormatException ignored) { } return def;
    }
    private static int parseIntPreferenceValue(Object v, int def) {
        if (v instanceof Number n) return n.intValue(); if (v instanceof String s) try { return Integer.parseInt(s); } catch (NumberFormatException ignored) { } return def;
    }

    private static int sanitizePositiveInt(int v, int def) { return v > 0 ? v : def; }
    private static String sanitizeClipboardOrderIndexMode(String v) { return CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST.equals(v) ? CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST : CLIPBOARD_ORDER_INDEX_MODE_NEWEST_FIRST; }
    private static int sanitizeClipboardColumnCount(int v) { return v >= CLIPBOARD_COLUMN_COUNT_MIN && v <= CLIPBOARD_COLUMN_COUNT_MAX ? v : DEFAULT_CLIPBOARD_COLUMN_COUNT; }

    private static void migrateLegacyPreferences(Context context) {
        if (context == null) return;
        SharedPreferences current = context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE), legacy = context.getSharedPreferences(LEGACY_PREF_FILE, Context.MODE_PRIVATE);
        Map<String, ?> legacyAll = legacy.getAll(); if (legacyAll.isEmpty()) return;
        SharedPreferences.Editor editor = null;
        for (Map.Entry<String, ?> e : legacyAll.entrySet()) {
            String key = e.getKey(); if (current.contains(key)) continue;
            Object v = e.getValue(); if (editor == null) editor = current.edit();
            if (v instanceof String s) editor.putString(key, s); else if (v instanceof Boolean b) editor.putBoolean(key, b);
            else if (v instanceof Integer i) editor.putInt(key, i); else if (v instanceof Long l) editor.putLong(key, l);
            else if (v instanceof Float f) editor.putFloat(key, f);
        }
        if (editor != null) editor.apply();
    }
}
