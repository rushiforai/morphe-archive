package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.*;

final class GboardTopRowSwipeSettingsStore {
    private static final String[] BOOL_KEYS = {
            GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED,
            GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED,
            GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE
    };
    private static final boolean[] BOOL_DEFAULTS = {
            GboardTopRowSwipeSettings.DEFAULT_ENABLED, GboardTopRowSwipeSettings.DEFAULT_TOOLBAR_PANEL_ENABLED,
            GboardTopRowSwipeSettings.DEFAULT_SWIPE_GESTURE_ENABLED, GboardTopRowSwipeSettings.DEFAULT_ZHUYIN_ENABLED,
            GboardTopRowSwipeSettings.DEFAULT_ENGLISH_QWERTY_ENABLED, GboardTopRowSwipeSettings.DEFAULT_PANEL_AUTO_CLOSE
    };
    private static final String[] INT_KEYS = {
            GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES,
            GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES,
            GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES
    };
    private static final int[] INT_DEFAULTS = {
            GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS, GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES,
            GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS, GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES,
            GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES, GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES
    };

    private GboardTopRowSwipeSettingsStore() {}

    /** Credential-protected storage is unreadable before first unlock (Direct Boot). */
    static SharedPreferences preferences(Context context) {
        Context lookup = resolveLookupContext(context);
        if (lookup == null || !GboardPatchesSettings.isUserUnlocked(lookup)) return null;
        return lookup.getSharedPreferences(GboardTopRowSwipeSettings.PREF_FILE, Context.MODE_PRIVATE);
    }

    static void ensureDefaults(Context c) {
        if (ensureDefaultsReturningModified(preferences(c))) scheduleLocalMirrorSync(c);
        else initializeRemoteSync(resolveLookupContext(c));
    }

    static void ensureDefaults(SharedPreferences p) { ensureDefaultsReturningModified(p); }

    private static boolean ensureDefaultsReturningModified(SharedPreferences p) {
        if (p == null) return false;
        boolean migrated = migrateLegacyKeys(p);
        SharedPreferences.Editor ed = null;
        for (int i = 0; i < BOOL_KEYS.length; i++) if (!p.contains(BOOL_KEYS[i])) ed = ed(ed, p).putBoolean(BOOL_KEYS[i], BOOL_DEFAULTS[i]);
        for (int i = 0; i < INT_KEYS.length; i++) if (!p.contains(INT_KEYS[i])) ed = ed(ed, p).putInt(INT_KEYS[i], INT_DEFAULTS[i]);
        if (!p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID)) {
            ed = ed(ed, p).putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID, GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID);
        }
        if (!p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON)) {
            ed = ed(ed, p).putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON,
                    GboardTopRowSwipeSettingsPreviewData.serializeGroupsJson(GboardTopRowSwipeSettingsPreviewData.defaultGroups()));
        }
        if (!p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON)) {
            ed = ed(ed, p).putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON,
                    GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(GboardTopRowSwipeSettingsPreviewData.defaultSlots(),
                            readGroups(p), readJavaScriptRuntimeLimits(p).timeoutMaxMs));
        }
        if (!p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT)) {
            ed = ed(ed, p).putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, "");
        }
        if (!p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_JSON)) {
            ed = ed(ed, p).putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_JSON, "{}");
        }
        if (ed != null) { ed.apply(); return true; }
        return migrated;
    }

    static boolean migrateLegacyKeys(SharedPreferences prefs) {
        Map<String, ?> all = prefs != null ? prefs.getAll() : null;
        if (all == null || all.isEmpty()) return false;
        boolean hasLegacy = false;
        for (String key : all.keySet()) if (isLegacyOrObsoleteKey(key)) { hasLegacy = true; break; }
        if (!hasLegacy) return false;
        SharedPreferences.Editor editor = prefs.edit();
        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String key = entry.getKey();
            if (isLegacyOrObsoleteKey(key)) {
                String canonical = GboardTopRowSwipeSettings.canonicalPreferenceKey(key);
                if (canonical != null && !all.containsKey(canonical)) putAnyValue(editor, canonical, entry.getValue());
                editor.remove(key);
            }
        }
        Object rawActions = all.containsKey(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON)
                ? all.get(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON) : all.get("pref_top_row_swipe_actions_json");
        if (!(rawActions instanceof String actionsStr && hasNonEmptyActionsJson(actionsStr))) {
            String reconstructed = reconstructActionsJsonFromLegacySlots(all);
            if (reconstructed != null) editor.putString(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON, reconstructed);
        }
        editor.apply();
        return true;
    }

    private static boolean isLegacyOrObsoleteKey(String key) {
        return key != null && (key.startsWith(GboardTopRowSwipeSettings.LEGACY_PREF_PREFIX) || GboardTopRowSwipeSettings.isObsoleteSwipePreferenceKey(key));
    }

    static boolean hasNonEmptyActionsJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        List<SlotText> parsed = GboardTopRowSwipeSettingsPreviewData.parseActionsJson(
                raw, GboardTopRowSwipeSettingsPreviewData.defaultGroups(), GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS);
        return parsed != null && !parsed.isEmpty();
    }

    static void removeLegacyKeys(SharedPreferences prefs, SharedPreferences.Editor editor) {
        Map<String, ?> all = (prefs != null && editor != null) ? prefs.getAll() : null;
        if (all != null) for (String key : all.keySet()) if (isLegacyOrObsoleteKey(key)) editor.remove(key);
    }

    static String reconstructActionsJsonFromLegacySlots(Map<String, ?> values) {
        if (values == null || values.isEmpty() || !hasAnyLegacySlotKey(values)) return null;
        JavaScriptRuntimeLimits limits = runtimeLimitsFromValues(values, false);
        Object rawGroups = lookupValue(values, GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_GROUPS_JSON);
        List<ActionGroup> groups = GboardTopRowSwipeSettingsPreviewData.parseGroupsJson(rawGroups instanceof String s ? s : null);
        return GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(
                GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(readLegacySlotsFromMap(values, limits.timeoutMaxMs), groups, limits.timeoutMaxMs),
                groups, limits.timeoutMaxMs);
    }

    private static boolean hasAnyLegacySlotKey(Map<String, ?> values) {
        for (String key : values.keySet()) if (GboardTopRowSwipeSettings.isLegacySlotPreferenceKey(key)) return true;
        return false;
    }

    private static void putAnyValue(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof Boolean b) editor.putBoolean(key, b);
        else if (value instanceof Integer i) editor.putInt(key, i);
        else if (value instanceof Long l) editor.putLong(key, l);
        else if (value instanceof Float f) editor.putFloat(key, f);
        else if (value instanceof String s) editor.putString(key, s);
        else if (value instanceof Set<?> set) {
            Set<String> copy = new HashSet<>();
            for (Object item : set) if (item instanceof String s) copy.add(s);
            editor.putStringSet(key, copy);
        }
    }

    private static SharedPreferences readPrefsEnsuringDefaults(Context c) { SharedPreferences p = preferences(c); ensureDefaults(p); return p; }
    static boolean readEnabled(Context c) { return readEnabled(readPrefsEnsuringDefaults(c)); }
    static boolean readEnabled(SharedPreferences p) { return readBool(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED, GboardTopRowSwipeSettings.DEFAULT_ENABLED); }
    static boolean readSwipeGestureEnabled(Context c) { return readSwipeGestureEnabled(readPrefsEnsuringDefaults(c)); }
    static boolean readSwipeGestureEnabled(SharedPreferences p) { return readBool(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, GboardTopRowSwipeSettings.DEFAULT_SWIPE_GESTURE_ENABLED); }
    static boolean readZhuyinEnabled(Context c) { return readZhuyinEnabled(readPrefsEnsuringDefaults(c)); }
    static boolean readZhuyinEnabled(SharedPreferences p) { return readBool(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, GboardTopRowSwipeSettings.DEFAULT_ZHUYIN_ENABLED); }
    static boolean readEnglishQwertyEnabled(Context c) { return readEnglishQwertyEnabled(readPrefsEnsuringDefaults(c)); }
    static boolean readEnglishQwertyEnabled(SharedPreferences p) { return readBool(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, GboardTopRowSwipeSettings.DEFAULT_ENGLISH_QWERTY_ENABLED); }
    static boolean readToolbarPanelEnabled(Context c) { return readToolbarPanelEnabled(readPrefsEnsuringDefaults(c)); }
    static boolean readToolbarPanelEnabled(SharedPreferences p) { return readBool(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED, GboardTopRowSwipeSettings.DEFAULT_TOOLBAR_PANEL_ENABLED); }
    static boolean readPanelAutoClose(Context c) { return readPanelAutoClose(readPrefsEnsuringDefaults(c)); }
    static boolean readPanelAutoClose(SharedPreferences p) { return readBool(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE, GboardTopRowSwipeSettings.DEFAULT_PANEL_AUTO_CLOSE); }

    static String readSwipeGroupId(Context c) { return readSwipeGroupId(readPrefsEnsuringDefaults(c)); }
    static String readSwipeGroupId(SharedPreferences p) {
        return p == null ? GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID : GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(
                readString(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID, GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID), readGroups(p));
    }

    static int readPanelColumns(Context c) { return readPanelColumns(readPrefsEnsuringDefaults(c)); }
    static int readPanelColumns(SharedPreferences p) {
        if (p == null) return GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS;
        Integer raw = integerValue(lookupValue(p.getAll(), GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS));
        return GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(raw != null ? raw : GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS);
    }

    static List<ActionGroup> readGroups(Context c) { return readGroups(readPrefsEnsuringDefaults(c)); }
    static List<ActionGroup> readGroups(SharedPreferences p) {
        return p == null ? GboardTopRowSwipeSettingsPreviewData.defaultGroups()
                : GboardTopRowSwipeSettingsPreviewData.parseGroupsJson(readString(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON, null));
    }

    static List<SlotText> readActions(Context c) { return readActions(readPrefsEnsuringDefaults(c)); }
    static List<SlotText> readActions(SharedPreferences p) {
        if (p == null) return GboardTopRowSwipeSettingsPreviewData.defaultSlots();
        int max = readJavaScriptRuntimeLimits(p).timeoutMaxMs;
        List<ActionGroup> groups = readGroups(p);
        List<SlotText> parsed = GboardTopRowSwipeSettingsPreviewData.parseActionsJson(
                readString(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON, null), groups, max);
        return (parsed != null && !parsed.isEmpty()) ? parsed
                : GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(readLegacySlotsFromMap(p.getAll(), max), groups, max);
    }

    static String readJavaScriptStorageJson(Context c) { return readJavaScriptStorageJson(readPrefsEnsuringDefaults(c)); }
    static String readJavaScriptStorageJson(SharedPreferences p) {
        return p == null ? "{}" : GboardTopRowSwipeStorage.serializeJson(GboardTopRowSwipeStorage.parseJson(
                readString(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_JSON, "{}")));
    }

    static String readGlobalJavaScript(Context c) { return c == null ? "" : readGlobalJavaScript(readPrefsEnsuringDefaults(c)); }
    static String readGlobalJavaScript(SharedPreferences p) {
        String v = p != null ? readString(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, "") : "";
        return v != null ? v : "";
    }

    static JavaScriptRuntimeLimits readJavaScriptRuntimeLimits(Context c) { return readJavaScriptRuntimeLimits(readPrefsEnsuringDefaults(c)); }
    static JavaScriptRuntimeLimits readJavaScriptRuntimeLimits(SharedPreferences p) {
        return p == null ? GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits() : runtimeLimitsFromValues(p.getAll(), false);
    }

    static void writeEnabled(Context c, boolean v) { if (c != null) { writeEnabled(preferences(c), v); scheduleLocalMirrorSync(c); } }
    static void writeEnabled(SharedPreferences p, boolean v) { writeBoolAndClearCache(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED, v); }
    static void writeSwipeGestureEnabled(Context c, boolean v) { if (c != null) { writeSwipeGestureEnabled(preferences(c), v); scheduleLocalMirrorSync(c); } }
    static void writeSwipeGestureEnabled(SharedPreferences p, boolean v) { writeBoolAndClearCache(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, v); }
    static void writeZhuyinEnabled(Context c, boolean v) { if (c != null) { writeZhuyinEnabled(preferences(c), v); scheduleLocalMirrorSync(c); } }
    static void writeZhuyinEnabled(SharedPreferences p, boolean v) { writeBoolAndClearCache(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, v); }
    static void writeEnglishQwertyEnabled(Context c, boolean v) { if (c != null) { writeEnglishQwertyEnabled(preferences(c), v); scheduleLocalMirrorSync(c); } }
    static void writeEnglishQwertyEnabled(SharedPreferences p, boolean v) { writeBoolAndClearCache(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, v); }
    static void writeToolbarPanelEnabled(Context c, boolean v) { if (c != null) { writeToolbarPanelEnabled(preferences(c), v); scheduleLocalMirrorSync(c); } }
    static void writeToolbarPanelEnabled(SharedPreferences p, boolean v) { writeBoolean(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED, v); }
    static void writePanelAutoClose(Context c, boolean v) { if (c != null) { writePanelAutoClose(preferences(c), v); scheduleLocalMirrorSync(c); } }
    static void writePanelAutoClose(SharedPreferences p, boolean v) { writeBoolean(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE, v); }
    static void writePanelColumns(Context c, int cols) { if (c != null) { writePanelColumns(preferences(c), cols); scheduleLocalMirrorSync(c); } }
    static void writePanelColumns(SharedPreferences p, int cols) {
        if (p != null) p.edit().putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS, GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(cols)).apply();
    }

    static void writeSwipeGroupId(Context c, String id) { if (c != null) { writeSwipeGroupId(preferences(c), id); scheduleLocalMirrorSync(c); } }
    static void writeSwipeGroupId(SharedPreferences p, String id) {
        if (p == null) return;
        p.edit().putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID, GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(id, readGroups(p))).apply();
        GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static void writeGroups(Context c, List<ActionGroup> g) { if (c != null) { writeGroups(preferences(c), g); scheduleLocalMirrorSync(c); } }
    static void writeGroups(SharedPreferences p, List<ActionGroup> groups) {
        if (p == null) return;
        List<ActionGroup> sg = GboardTopRowSwipeSettingsPreviewData.sanitizeGroups(groups);
        int max = readJavaScriptRuntimeLimits(p).timeoutMaxMs;
        List<SlotText> actions = GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(readActions(p), sg, max);
        String swipeGrp = GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(
                readString(p, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID, GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID), sg);
        SharedPreferences.Editor editor = p.edit()
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON, GboardTopRowSwipeSettingsPreviewData.serializeGroupsJson(sg))
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON, GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(actions, sg, max))
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID, swipeGrp);
        removeLegacyKeys(p, editor); editor.apply(); GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static void writeActions(Context c, List<SlotText> a) { if (c != null) { writeActions(preferences(c), a); scheduleLocalMirrorSync(c); } }
    static void writeActions(SharedPreferences p, List<SlotText> actions) {
        if (p == null) return;
        List<ActionGroup> g = readGroups(p); int max = readJavaScriptRuntimeLimits(p).timeoutMaxMs;
        SharedPreferences.Editor editor = p.edit().putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON,
                GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(actions, g, max), g, max));
        removeLegacyKeys(p, editor); editor.apply(); GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static void writeJavaScriptStorageJson(Context c, String j) { if (c != null) writeJavaScriptStorageJson(preferences(c), j); }
    static void writeJavaScriptStorageJson(SharedPreferences p, String j) {
        if (p != null) p.edit().putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_JSON,
                GboardTopRowSwipeStorage.serializeJson(GboardTopRowSwipeStorage.parseJson(j))).apply();
    }
    static void clearJavaScriptStorage(Context c) { writeJavaScriptStorageJson(c, "{}"); }
    static void clearJavaScriptStorage(SharedPreferences p) { writeJavaScriptStorageJson(p, "{}"); }

    static void writeGlobalJavaScript(Context c, String js) { if (c != null) { writeGlobalJavaScript(preferences(c), js); scheduleLocalMirrorSync(c); } }
    static void writeGlobalJavaScript(SharedPreferences p, String js) {
        if (p == null) return;
        p.edit().putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, js != null ? js : "").apply();
        GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static void writeJavaScriptRuntimeLimits(Context c, JavaScriptRuntimeLimits l) { if (c != null) { writeJavaScriptRuntimeLimits(preferences(c), l); scheduleLocalMirrorSync(c); } }
    static void writeJavaScriptRuntimeLimits(SharedPreferences p, JavaScriptRuntimeLimits limits) {
        if (p == null || limits == null) return;
        JavaScriptRuntimeLimits s = GboardTopRowSwipeSettingsPreviewData.sanitizeJavaScriptRuntimeLimits(limits);
        p.edit()
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, s.responseBodyLimitBytes)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, s.timeoutMaxMs)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, s.memoryLimitBytes)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, s.maxStackBytes)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES, s.storageLimitBytes).apply();
        GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static List<SlotText> readSlots(Context c) { return readSlots(readPrefsEnsuringDefaults(c)); }
    static List<SlotText> readSlots(SharedPreferences p) {
        return p == null ? GboardTopRowSwipeSettingsPreviewData.defaultSlots()
                : GboardTopRowSwipeSettingsPreviewData.resolveSwipeSlots(readActions(p), readGroups(p), readSwipeGroupId(p), readJavaScriptRuntimeLimits(p).timeoutMaxMs);
    }

    private static List<SlotText> readLegacySlotsFromMap(Map<String, ?> values, int max) {
        int n = GboardTopRowSwipeSettings.SLOT_COUNT;
        List<String> d = new ArrayList<>(n), c = new ArrayList<>(n), s = new ArrayList<>(n);
        List<Boolean> js = new ArrayList<>(n), aa = new ArrayList<>(n);
        List<Integer> to = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            d.add(stringFromMap(values, GboardTopRowSwipeSettingsPreviewData.displayPreferenceKey(i), null));
            c.add(stringFromMap(values, GboardTopRowSwipeSettingsPreviewData.commitPreferenceKey(i), null));
            js.add(booleanValue(values.get(GboardTopRowSwipeSettingsPreviewData.isJavaScriptPreferenceKey(i))));
            s.add(stringFromMap(values, GboardTopRowSwipeSettingsPreviewData.scriptPreferenceKey(i), null));
            to.add(integerValue(values.get(GboardTopRowSwipeSettingsPreviewData.timeoutPreferenceKey(i))));
            aa.add(booleanValue(values.get(GboardTopRowSwipeSettingsPreviewData.autoUseAllInputPreferenceKey(i))));
        }
        return GboardTopRowSwipeSettingsPreviewData.sanitizeSlots(d, c, js, s, to, aa, max);
    }

    static RuntimeSettings readStrictRuntimeSettings(Context c) { return c == null ? unavailableRuntimeSettings() : readStrictRuntimeSettings(preferences(c)); }
    static RuntimeSettings readStrictRuntimeSettings(SharedPreferences p) { return p == null ? unavailableRuntimeSettings() : strictRuntimeSettingsFromValues(p.getAll()); }

    static RuntimeSettings strictRuntimeSettingsFromValues(Map<String, ?> values) {
        if (values == null) return unavailableRuntimeSettings();
        Boolean en = booleanValue(lookupValue(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED));
        if (en == null) return unavailableRuntimeSettings();
        Boolean sw = strictOptBool(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, GboardTopRowSwipeSettings.DEFAULT_SWIPE_GESTURE_ENABLED);
        Boolean zy = strictOptBool(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, GboardTopRowSwipeSettings.DEFAULT_ZHUYIN_ENABLED);
        Boolean eq = strictOptBool(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, GboardTopRowSwipeSettings.DEFAULT_ENGLISH_QWERTY_ENABLED);
        Boolean tp = strictOptBool(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED, GboardTopRowSwipeSettings.DEFAULT_TOOLBAR_PANEL_ENABLED);
        Boolean ac = strictOptBool(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE, GboardTopRowSwipeSettings.DEFAULT_PANEL_AUTO_CLOSE);
        Integer cols = strictOptInt(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS, GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS);
        Object rawGjs = lookupValue(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT);
        String gjs = rawGjs == null ? "" : (rawGjs instanceof String s ? s : null);
        JavaScriptRuntimeLimits lim = runtimeLimitsFromValues(values, true);
        Object rawGrps = lookupValue(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON);
        Object rawSg = lookupValue(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID);
        Object rawActs = lookupValue(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON);
        if (sw == null || zy == null || eq == null || tp == null || ac == null || cols == null || gjs == null || lim == null
                || (rawGrps != null && !(rawGrps instanceof String)) || (rawSg != null && !(rawSg instanceof String))
                || (rawActs != null && !(rawActs instanceof String))) {
            return unavailableRuntimeSettings();
        }
        List<ActionGroup> groups = GboardTopRowSwipeSettingsPreviewData.parseGroupsJson((String) rawGrps);
        String swipeGroupId = GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId((String) rawSg, groups);
        List<SlotText> parsed = GboardTopRowSwipeSettingsPreviewData.parseActionsJson((String) rawActs, groups, lim.timeoutMaxMs);
        List<SlotText> actions = (parsed != null && !parsed.isEmpty()) ? parsed : GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(
                hasAnyLegacySlotKey(values) ? readLegacySlotsFromMap(values, lim.timeoutMaxMs) : GboardTopRowSwipeSettingsPreviewData.defaultSlots(),
                groups, lim.timeoutMaxMs);
        return new RuntimeSettings(true, en, sw, swipeGroupId, tp, ac, GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(cols), zy, eq,
                gjs, lim, groups, Collections.unmodifiableList(GboardTopRowSwipeSettingsPreviewData.resolveSwipeSlots(actions, groups, swipeGroupId, lim.timeoutMaxMs)),
                Collections.unmodifiableList(actions));
    }

    static void writeSlot(Context c, int i, SlotText s) { if (c != null) { writeSlot(preferences(c), i, s); scheduleLocalMirrorSync(c); } }
    static void writeSlot(SharedPreferences p, int idx, SlotText slot) {
        if (p == null || idx < 0 || idx >= GboardTopRowSwipeSettings.SLOT_COUNT || slot == null) return;
        int n = GboardTopRowSwipeSettings.SLOT_COUNT;
        List<String> d = new ArrayList<>(Collections.nCopies(n, null)), c = new ArrayList<>(Collections.nCopies(n, null)), sc = new ArrayList<>(Collections.nCopies(n, null));
        List<Boolean> js = new ArrayList<>(Collections.nCopies(n, null)), aa = new ArrayList<>(Collections.nCopies(n, null));
        List<Integer> to = new ArrayList<>(Collections.nCopies(n, null));
        d.set(idx, slot.displayText); c.set(idx, slot.commitText); js.set(idx, slot.isJavaScript); sc.set(idx, slot.scriptText); to.set(idx, slot.timeoutMs); aa.set(idx, slot.autoUseAllInput);
        int max = readJavaScriptRuntimeLimits(p).timeoutMaxMs;
        SlotText san = GboardTopRowSwipeSettingsPreviewData.sanitizeSlots(d, c, js, sc, to, aa, max).get(idx);
        SharedPreferences.Editor editor = p.edit();
        putLegacySlot(editor, idx, san);
        if (p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON)) {
            List<ActionGroup> groups = readGroups(p); List<SlotText> actions = new ArrayList<>(readActions(p));
            if (idx < actions.size()) {
                SlotText ex = actions.get(idx);
                actions.set(idx, new SlotText(ex.id, slot.groupId != null && !slot.groupId.isEmpty() ? slot.groupId : ex.groupId,
                        san.displayText, san.commitText, san.isJavaScript, san.scriptText, san.timeoutMs, san.autoUseAllInput,
                        slot.showInToolbar, GboardSnippetToolbarIcons.sanitizeIconPreset(slot.toolbarIcon), GboardSnippetToolbarIcons.sanitizeCustomBadgeLabel(slot.toolbarLabel)));
                editor.putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON,
                        GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(actions, groups, max));
            }
        }
        editor.apply(); GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static void writeSlots(Context c, List<SlotText> s) { if (c != null) { writeSlots(preferences(c), s); scheduleLocalMirrorSync(c); } }
    static void writeSlots(SharedPreferences p, List<SlotText> slots) {
        if (p == null) return;
        int max = readJavaScriptRuntimeLimits(p).timeoutMaxMs;
        List<SlotText> san = GboardTopRowSwipeSettingsPreviewData.sanitizeSlotTexts(slots, max);
        SharedPreferences.Editor editor = p.edit();
        for (int i = 0; i < GboardTopRowSwipeSettings.SLOT_COUNT; i++) putLegacySlot(editor, i, san.get(i));
        if (p.contains(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON)) {
            editor.putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON,
                    GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(san, readGroups(p), max));
        }
        editor.apply(); GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    private static void putLegacySlot(SharedPreferences.Editor ed, int i, SlotText s) {
        ed.putString(GboardTopRowSwipeSettingsPreviewData.displayPreferenceKey(i), s.displayText)
                .putString(GboardTopRowSwipeSettingsPreviewData.commitPreferenceKey(i), s.commitText)
                .putBoolean(GboardTopRowSwipeSettingsPreviewData.isJavaScriptPreferenceKey(i), s.isJavaScript)
                .putString(GboardTopRowSwipeSettingsPreviewData.scriptPreferenceKey(i), s.scriptText)
                .putInt(GboardTopRowSwipeSettingsPreviewData.timeoutPreferenceKey(i), s.timeoutMs)
                .putBoolean(GboardTopRowSwipeSettingsPreviewData.autoUseAllInputPreferenceKey(i), s.isJavaScript && s.autoUseAllInput);
    }

    static void resetSlot(Context c, int i) { if (c != null) { resetSlot(preferences(c), i); scheduleLocalMirrorSync(c); } }
    static void resetSlot(SharedPreferences p, int i) {
        if (p != null && i >= 0 && i < GboardTopRowSwipeSettings.SLOT_COUNT) writeSlot(p, i, GboardTopRowSwipeSettingsPreviewData.defaultSlot(i));
    }

    static void resetGroupSlots(Context c, String g) { if (c != null) { resetGroupSlots(preferences(c), g); scheduleLocalMirrorSync(c); } }
    static void resetGroupSlots(SharedPreferences p, String groupId) {
        if (p == null || groupId == null || groupId.trim().isEmpty()) return;
        String target = groupId.trim();
        boolean exists = false;
        for (ActionGroup g : readGroups(p)) if (g != null && target.equals(g.id)) { exists = true; break; }
        if (!exists) return;
        List<SlotText> updated = new ArrayList<>(); Set<String> used = new HashSet<>();
        for (SlotText a : readActions(p)) if (a != null && !target.equals(a.groupId)) {
            updated.add(a); if (a.id != null && !a.id.isEmpty()) used.add(a.id);
        }
        if (GboardTopRowSwipeSettings.DEFAULT_GROUP_ID.equals(target)) {
            int seq = 1;
            for (SlotText def : GboardTopRowSwipeSettingsPreviewData.defaultSlots()) {
                String id = def.id;
                while (id == null || id.isEmpty() || !used.add(id)) { id = "slot_" + (seq < 10 ? "0" + seq : seq); seq++; }
                updated.add(def.withId(id));
            }
        }
        writeActions(p, updated);
    }

    static void resetSlots(Context c) { resetGroupSlots(c, GboardTopRowSwipeSettings.DEFAULT_GROUP_ID); }
    static void resetSlots(SharedPreferences p) { resetGroupSlots(p, GboardTopRowSwipeSettings.DEFAULT_GROUP_ID); }
    static void initializeRemoteSync(Context c) {}
    static void scheduleLocalMirrorSync(Context c) {}
    static boolean syncLocalMirrorToRemote(Context c) { return true; }

    static boolean copyToRemotePreferences(SharedPreferences localPreferences, SharedPreferences remotePreferences) {
        if (localPreferences == null || remotePreferences == null) return false;
        RuntimeSettings s = readStrictRuntimeSettings(localPreferences);
        if (!s.available) return false;
        Map<String, String> desired = new LinkedHashMap<>(16);
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENABLED, Boolean.toString(s.enabled));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, Boolean.toString(s.swipeGestureEnabled));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID, s.swipeGroupId);
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, Boolean.toString(s.zhuyinEnabled));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, Boolean.toString(s.englishQwertyEnabled));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED, Boolean.toString(s.toolbarPanelEnabled));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE, Boolean.toString(s.panelAutoClose));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS, Integer.toString(s.panelColumns));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON, GboardTopRowSwipeSettingsPreviewData.serializeGroupsJson(s.groups));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON,
                GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(s.actions, s.groups, s.javaScriptRuntimeLimits.timeoutMaxMs));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, s.globalJavaScript);
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, Integer.toString(s.javaScriptRuntimeLimits.responseBodyLimitBytes));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, Integer.toString(s.javaScriptRuntimeLimits.timeoutMaxMs));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, Integer.toString(s.javaScriptRuntimeLimits.memoryLimitBytes));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, Integer.toString(s.javaScriptRuntimeLimits.maxStackBytes));
        desired.put(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES, Integer.toString(s.javaScriptRuntimeLimits.storageLimitBytes));
        try { Map<String, ?> existing = remotePreferences.getAll(); if (existing != null && existing.equals(desired)) return true; } catch (Throwable ignored) {}
        SharedPreferences.Editor editor = remotePreferences.edit().clear();
        for (Map.Entry<String, String> e : desired.entrySet()) editor.putString(e.getKey(), e.getValue());
        return editor.commit();
    }

    private static RuntimeSettings unavailableRuntimeSettings() {
        return new RuntimeSettings(false, false, false, false, "", GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits(), Collections.emptyList());
    }

    private static Object lookupValue(Map<String, ?> v, String k) {
        if (v == null || k == null) return null;
        if (v.containsKey(k)) return v.get(k);
        String leg = GboardTopRowSwipeSettings.legacyPreferenceKey(k);
        return (leg != null && v.containsKey(leg)) ? v.get(leg) : null;
    }

    private static boolean hasKey(Map<String, ?> v, String k) {
        if (v == null || k == null) return false;
        if (v.containsKey(k)) return true;
        String leg = GboardTopRowSwipeSettings.legacyPreferenceKey(k);
        return leg != null && v.containsKey(leg);
    }

    private static boolean readBool(SharedPreferences p, String k, boolean def) {
        if (p == null) return def;
        Object v = lookupValue(p.getAll(), k);
        return v instanceof Boolean b ? b : (v instanceof String s ? Boolean.parseBoolean(s) : def);
    }

    private static void writeBoolean(SharedPreferences p, String k, boolean v) { if (p != null) p.edit().putBoolean(k, v).apply(); }
    private static void writeBoolAndClearCache(SharedPreferences p, String k, boolean v) {
        if (p != null) { writeBoolean(p, k, v); GboardTopRowSwipeRuntime.clearSettingsSnapshotCache(); }
    }
    private static Boolean strictOptBool(Map<String, ?> v, String k, boolean def) { return hasKey(v, k) ? booleanValue(lookupValue(v, k)) : Boolean.valueOf(def); }

    private static Boolean booleanValue(Object val) {
        if (val instanceof Boolean b) return b;
        if (val instanceof String s) {
            String n = s.trim();
            if ("true".equalsIgnoreCase(n)) return Boolean.TRUE;
            if ("false".equalsIgnoreCase(n)) return Boolean.FALSE;
        }
        return null;
    }

    private static JavaScriptRuntimeLimits runtimeLimitsFromValues(Map<String, ?> values, boolean strict) {
        if (values == null) return strict ? null : GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits();
        Integer r = readIntField(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES, strict);
        Integer t = readIntField(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS, strict);
        Integer m = readIntField(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES, strict);
        Integer s = readIntField(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES, strict);
        Integer st = readIntField(values, GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES, strict);
        if (strict && (r == null || t == null || m == null || s == null || st == null)) return null;
        return GboardTopRowSwipeSettingsPreviewData.sanitizeJavaScriptRuntimeLimits(new JavaScriptRuntimeLimits(
                r != null ? r : GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES, t != null ? t : GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS,
                m != null ? m : GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES, s != null ? s : GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES,
                st != null ? st : GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES));
    }

    private static Integer readIntField(Map<String, ?> v, String k, int def, boolean strict) { return strict ? strictOptInt(v, k, def) : integerValue(lookupValue(v, k)); }
    private static SharedPreferences.Editor ed(SharedPreferences.Editor cur, SharedPreferences p) { return cur != null ? cur : p.edit(); }
    private static Integer strictOptInt(Map<String, ?> v, String k, int def) { return hasKey(v, k) ? integerValue(lookupValue(v, k)) : Integer.valueOf(def); }

    private static Integer integerValue(Object val) {
        if (val instanceof Long l) return (l < Integer.MIN_VALUE || l > Integer.MAX_VALUE) ? null : Integer.valueOf((int) l.longValue());
        if (val instanceof Number n) {
            double d = n.doubleValue();
            return (!Double.isFinite(d) || d != Math.rint(d) || d < Integer.MIN_VALUE || d > Integer.MAX_VALUE) ? null : Integer.valueOf((int) d);
        }
        if (val instanceof String s) try { return Integer.valueOf(Integer.parseInt(s.trim())); } catch (NumberFormatException ignored) { return null; }
        return null;
    }

    private static String readString(SharedPreferences p, String k, String def) { return p == null ? def : stringFromMap(p.getAll(), k, def); }
    private static String stringFromMap(Map<String, ?> v, String k, String def) {
        Object val = lookupValue(v, k);
        if (val instanceof String s) return s;
        if (val instanceof Number n) return Long.toString(n.longValue());
        if (val instanceof Boolean b) return Boolean.toString(b);
        return def;
    }

    private static Context resolveLookupContext(Context context) {
        if (context == null) return null;
        try { Context app = context.getApplicationContext(); return app != null ? app : context; }
        catch (Throwable ignored) { return context; }
    }
}
