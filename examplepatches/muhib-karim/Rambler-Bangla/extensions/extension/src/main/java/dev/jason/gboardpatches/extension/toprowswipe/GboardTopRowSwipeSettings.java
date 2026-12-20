package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class GboardTopRowSwipeSettings {
    public static final int SLOT_COUNT = 10, MAX_GROUP_COUNT = 12, MAX_ACTION_COUNT = 100;
    public static final int DEFAULT_PANEL_COLUMNS = 5, MIN_PANEL_COLUMNS = 1, MAX_PANEL_COLUMNS = 10;
    public static final String DEFAULT_GROUP_ID = "default", SWIPE_GROUP_ID_ALL = "__all__", DEFAULT_SWIPE_GROUP_ID = DEFAULT_GROUP_ID;
    public static final boolean DEFAULT_ENABLED = true, DEFAULT_SWIPE_GESTURE_ENABLED = false;
    public static final boolean DEFAULT_TOOLBAR_PANEL_ENABLED = true, DEFAULT_PANEL_AUTO_CLOSE = true;
    public static final boolean DEFAULT_ZHUYIN_ENABLED = true, DEFAULT_ENGLISH_QWERTY_ENABLED = true;
    public static final int DEFAULT_TIMEOUT_MS = 1000, MIN_TIMEOUT_MS = 1, MAX_TIMEOUT_MS = 30000;
    public static final int DEFAULT_RESPONSE_BODY_LIMIT_BYTES = 1024 * 1024, MIN_RESPONSE_BODY_LIMIT_BYTES = 4 * 1024, MAX_RESPONSE_BODY_LIMIT_BYTES = 16 * 1024 * 1024;
    public static final int DEFAULT_TIMEOUT_MAX_MS = 30000, MIN_TIMEOUT_MAX_MS = 1;
    public static final int DEFAULT_MEMORY_LIMIT_BYTES = 8 * 1024 * 1024, MIN_MEMORY_LIMIT_BYTES = 1024 * 1024, MAX_MEMORY_LIMIT_BYTES = 64 * 1024 * 1024;
    public static final int DEFAULT_MAX_STACK_BYTES = 512 * 1024, MIN_MAX_STACK_BYTES = 64 * 1024, MAX_MAX_STACK_BYTES = 4 * 1024 * 1024;
    public static final int DEFAULT_STORAGE_LIMIT_BYTES = GboardTopRowSwipeStorage.DEFAULT_LIMIT_BYTES;
    public static final int MIN_STORAGE_LIMIT_BYTES = GboardTopRowSwipeStorage.MIN_LIMIT_BYTES;
    public static final int MAX_STORAGE_LIMIT_BYTES = GboardTopRowSwipeStorage.MAX_LIMIT_BYTES;

    public static final String PREF_FILE = "gboard_top_row_swipe_settings";
    public static final String PREF_PREFIX = "pref_snippets_scripts_";
    public static final String LEGACY_PREF_PREFIX = "pref_top_row_swipe_";

    public static final String PREF_KEY_SNIPPETS_SCRIPTS_ENABLED = "pref_snippets_scripts_enabled";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_GESTURE_ENABLED = "pref_snippets_scripts_gesture_enabled";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_SWIPE_GROUP_ID = "pref_snippets_scripts_swipe_group_id";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_ZHUYIN_ENABLED = "pref_snippets_scripts_zhuyin_enabled";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_ENGLISH_QWERTY_ENABLED = "pref_snippets_scripts_english_qwerty_enabled";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_TOOLBAR_PANEL_ENABLED = "pref_snippets_scripts_toolbar_panel_enabled";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_PANEL_AUTO_CLOSE = "pref_snippets_scripts_panel_auto_close";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_PANEL_COLUMNS = "pref_snippets_scripts_panel_columns";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_GROUPS_JSON = "pref_snippets_scripts_groups_json";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON = "pref_snippets_scripts_actions_json";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_GLOBAL_JAVA_SCRIPT = "pref_snippets_scripts_global_java_script";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_JS_RESPONSE_BODY_LIMIT_BYTES = "pref_snippets_scripts_js_response_body_limit_bytes";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_JS_TIMEOUT_MAX_MS = "pref_snippets_scripts_js_timeout_max_ms";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_JS_MEMORY_LIMIT_BYTES = "pref_snippets_scripts_js_memory_limit_bytes";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_JS_MAX_STACK_BYTES = "pref_snippets_scripts_js_max_stack_bytes";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_JS_STORAGE_LIMIT_BYTES = "pref_snippets_scripts_js_storage_limit_bytes";
    public static final String PREF_KEY_SNIPPETS_SCRIPTS_JS_STORAGE_JSON = "pref_snippets_scripts_js_storage_json";

    public static final String PREF_KEY_TOP_ROW_SWIPE_ENABLED = PREF_KEY_SNIPPETS_SCRIPTS_ENABLED;
    public static final String PREF_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED = PREF_KEY_SNIPPETS_SCRIPTS_GESTURE_ENABLED;
    public static final String PREF_KEY_TOP_ROW_SWIPE_GROUP_ID = PREF_KEY_SNIPPETS_SCRIPTS_SWIPE_GROUP_ID;
    public static final String PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED = PREF_KEY_SNIPPETS_SCRIPTS_TOOLBAR_PANEL_ENABLED;
    public static final String PREF_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE = PREF_KEY_SNIPPETS_SCRIPTS_PANEL_AUTO_CLOSE;
    public static final String PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS = PREF_KEY_SNIPPETS_SCRIPTS_PANEL_COLUMNS;
    public static final String PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON = PREF_KEY_SNIPPETS_SCRIPTS_GROUPS_JSON;
    public static final String PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON = PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON;
    public static final String PREF_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED = PREF_KEY_SNIPPETS_SCRIPTS_ZHUYIN_ENABLED;
    public static final String PREF_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED = PREF_KEY_SNIPPETS_SCRIPTS_ENGLISH_QWERTY_ENABLED;
    public static final String PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT = PREF_KEY_SNIPPETS_SCRIPTS_GLOBAL_JAVA_SCRIPT;
    public static final String PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES = PREF_KEY_SNIPPETS_SCRIPTS_JS_RESPONSE_BODY_LIMIT_BYTES;
    public static final String PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS = PREF_KEY_SNIPPETS_SCRIPTS_JS_TIMEOUT_MAX_MS;
    public static final String PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES = PREF_KEY_SNIPPETS_SCRIPTS_JS_MEMORY_LIMIT_BYTES;
    public static final String PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES = PREF_KEY_SNIPPETS_SCRIPTS_JS_MAX_STACK_BYTES;
    public static final String PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES = PREF_KEY_SNIPPETS_SCRIPTS_JS_STORAGE_LIMIT_BYTES;
    public static final String PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_JSON = PREF_KEY_SNIPPETS_SCRIPTS_JS_STORAGE_JSON;

    public static final String METHOD_GET_TOP_ROW_SWIPE_SETTINGS = "get_top_row_swipe_settings";
    public static final String METHOD_SET_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE = "set_top_row_swipe_panel_auto_close";
    public static final String METHOD_GET_TOP_ROW_SWIPE_JS_STORAGE = "get_top_row_swipe_js_storage";
    public static final String METHOD_SET_TOP_ROW_SWIPE_JS_STORAGE = "set_top_row_swipe_js_storage";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_ENABLED = "top_row_swipe_enabled";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED = "top_row_swipe_gesture_enabled";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_GROUP_ID = "top_row_swipe_group_id";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED = "top_row_swipe_toolbar_panel_enabled";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_PANEL_AUTO_CLOSE = "top_row_swipe_panel_auto_close";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS = "top_row_swipe_panel_columns";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_GROUPS_JSON = "top_row_swipe_groups_json";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_ACTIONS_JSON = "top_row_swipe_actions_json";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED = "top_row_swipe_zhuyin_enabled";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED = "top_row_swipe_english_qwerty_enabled";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_DISPLAY_TEXTS = "top_row_swipe_display_texts";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_COMMIT_TEXTS = "top_row_swipe_commit_texts";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_IS_JAVA_SCRIPT = "top_row_swipe_is_java_script";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_SCRIPT_TEXTS = "top_row_swipe_script_texts";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_TIMEOUTS_MS = "top_row_swipe_timeouts_ms";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_AUTO_USE_ALL_INPUT = "top_row_swipe_auto_use_all_input";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT = "top_row_swipe_global_java_script";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES = "top_row_swipe_js_response_body_limit_bytes";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS = "top_row_swipe_js_timeout_max_ms";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES = "top_row_swipe_js_memory_limit_bytes";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES = "top_row_swipe_js_max_stack_bytes";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES = "top_row_swipe_js_storage_limit_bytes";
    public static final String BUNDLE_KEY_TOP_ROW_SWIPE_JS_STORAGE_JSON = "top_row_swipe_js_storage_json";

    protected GboardTopRowSwipeSettings() {}

    public static boolean isObsoleteSwipePreferenceKey(String key) { return false; }
    public static boolean isLegacySlotPreferenceKey(String key) { return key != null && key.startsWith("pref_top_row_swipe_slot_"); }

    public static String canonicalPreferenceKey(String key) {
        if (key == null || isObsoleteSwipePreferenceKey(key) || isLegacySlotPreferenceKey(key)) return null;
        return key.startsWith(LEGACY_PREF_PREFIX) ? PREF_PREFIX + key.substring(LEGACY_PREF_PREFIX.length()) : key;
    }

    public static String legacyPreferenceKey(String canonicalKey) {
        return (canonicalKey != null && canonicalKey.startsWith(PREF_PREFIX))
                ? LEGACY_PREF_PREFIX + canonicalKey.substring(PREF_PREFIX.length()) : null;
    }

    public static String reconstructActionsJsonFromLegacySlots(Map<String, ?> values) {
        return GboardTopRowSwipeSettingsStore.reconstructActionsJsonFromLegacySlots(values);
    }

    public static final class ActionGroup {
        public final String id, name;

        public ActionGroup(String id, String name) {
            this.id = id != null && !id.trim().isEmpty() ? id.trim() : DEFAULT_GROUP_ID;
            this.name = name != null ? name.trim() : "";
        }
    }

    public static final class SlotText {
        public final String id, groupId, displayText, commitText, scriptText, toolbarIcon, toolbarLabel;
        public final boolean isJavaScript, autoUseAllInput, showInToolbar;
        public final int timeoutMs;

        public SlotText(String d, String c) { this("", DEFAULT_GROUP_ID, d, c, false, "", DEFAULT_TIMEOUT_MS, false, false, GboardSnippetToolbarIcons.ICON_AUTO, ""); }
        public SlotText(String d, String c, boolean js, String s, int t) { this("", DEFAULT_GROUP_ID, d, c, js, s, t, false, false, GboardSnippetToolbarIcons.ICON_AUTO, ""); }
        public SlotText(String d, String c, boolean js, String s, int t, boolean a) { this("", DEFAULT_GROUP_ID, d, c, js, s, t, a, false, GboardSnippetToolbarIcons.ICON_AUTO, ""); }
        public SlotText(String id, String g, String d, String c, boolean js, String s, int t) { this(id, g, d, c, js, s, t, false, false, GboardSnippetToolbarIcons.ICON_AUTO, ""); }
        public SlotText(String id, String g, String d, String c, boolean js, String s, int t, boolean a) { this(id, g, d, c, js, s, t, a, false, GboardSnippetToolbarIcons.ICON_AUTO, ""); }

        public SlotText(String id, String groupId, String displayText, String commitText, boolean isJavaScript,
                String scriptText, int timeoutMs, boolean autoUseAllInput, boolean showInToolbar,
                String toolbarIcon, String toolbarLabel) {
            this.id = id != null ? id.trim() : "";
            this.groupId = groupId != null && !groupId.trim().isEmpty() ? groupId.trim() : DEFAULT_GROUP_ID;
            this.displayText = displayText;
            this.commitText = commitText;
            this.isJavaScript = isJavaScript;
            this.scriptText = scriptText;
            this.timeoutMs = timeoutMs;
            this.autoUseAllInput = isJavaScript && autoUseAllInput;
            this.showInToolbar = showInToolbar;
            this.toolbarIcon = GboardSnippetToolbarIcons.sanitizeIconPreset(toolbarIcon);
            this.toolbarLabel = GboardSnippetToolbarIcons.sanitizeCustomBadgeLabel(toolbarLabel);
        }

        public SlotText withGroupId(String g) {
            return new SlotText(id, g, displayText, commitText, isJavaScript, scriptText, timeoutMs, autoUseAllInput, showInToolbar, toolbarIcon, toolbarLabel);
        }

        public SlotText withId(String newId) {
            return new SlotText(newId, groupId, displayText, commitText, isJavaScript, scriptText, timeoutMs, autoUseAllInput, showInToolbar, toolbarIcon, toolbarLabel);
        }
    }

    public static final class RuntimeSettings {
        public final boolean available, enabled, swipeGestureEnabled, toolbarPanelEnabled, panelAutoClose, zhuyinEnabled, englishQwertyEnabled;
        public final String swipeGroupId, globalJavaScript;
        public final int panelColumns;
        public final JavaScriptRuntimeLimits javaScriptRuntimeLimits;
        public final List<ActionGroup> groups;
        public final List<SlotText> slots, actions;

        RuntimeSettings(boolean avail, boolean en, boolean zy, boolean eq, String gjs, JavaScriptRuntimeLimits lim, List<SlotText> slots) {
            this(avail, en, avail && DEFAULT_SWIPE_GESTURE_ENABLED, DEFAULT_SWIPE_GROUP_ID,
                    avail && DEFAULT_TOOLBAR_PANEL_ENABLED, avail && DEFAULT_PANEL_AUTO_CLOSE, DEFAULT_PANEL_COLUMNS,
                    zy, eq, gjs, lim, GboardTopRowSwipeSettingsPreviewData.defaultGroups(), slots, slots);
        }

        RuntimeSettings(boolean avail, boolean en, boolean sw, boolean tp, boolean ac, boolean zy, boolean eq,
                String gjs, JavaScriptRuntimeLimits lim, List<SlotText> slots) {
            this(avail, en, sw, DEFAULT_SWIPE_GROUP_ID, tp, ac, DEFAULT_PANEL_COLUMNS, zy, eq, gjs, lim,
                    GboardTopRowSwipeSettingsPreviewData.defaultGroups(), slots, slots);
        }

        RuntimeSettings(boolean avail, boolean en, boolean sw, boolean tp, boolean ac, int cols, boolean zy, boolean eq,
                String gjs, JavaScriptRuntimeLimits lim, List<ActionGroup> groups, List<SlotText> slots, List<SlotText> actions) {
            this(avail, en, sw, DEFAULT_SWIPE_GROUP_ID, tp, ac, cols, zy, eq, gjs, lim, groups, slots, actions);
        }

        RuntimeSettings(boolean avail, boolean en, boolean sw, String swipeGroupId, boolean tp, boolean ac, int cols,
                boolean zy, boolean eq, String gjs, JavaScriptRuntimeLimits lim,
                List<ActionGroup> groups, List<SlotText> slots, List<SlotText> actions) {
            this.available = avail; this.enabled = en; this.swipeGestureEnabled = sw;
            this.groups = groups != null ? groups : Collections.emptyList();
            this.swipeGroupId = GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(swipeGroupId, this.groups);
            this.toolbarPanelEnabled = tp; this.panelAutoClose = ac;
            this.panelColumns = GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(cols);
            this.zhuyinEnabled = zy; this.englishQwertyEnabled = eq;
            this.globalJavaScript = gjs; this.javaScriptRuntimeLimits = lim;
            this.slots = slots != null ? slots : Collections.emptyList();
            this.actions = actions != null ? actions : this.slots;
        }
    }

    public static final class JavaScriptRuntimeLimits {
        public final int responseBodyLimitBytes, timeoutMaxMs, memoryLimitBytes, maxStackBytes, storageLimitBytes;

        public JavaScriptRuntimeLimits(int r, int t, int m, int s) { this(r, t, m, s, DEFAULT_STORAGE_LIMIT_BYTES); }
        public JavaScriptRuntimeLimits(int r, int t, int m, int s, int st) {
            this.responseBodyLimitBytes = r; this.timeoutMaxMs = t; this.memoryLimitBytes = m; this.maxStackBytes = s; this.storageLimitBytes = st;
        }
    }

    public static final class ExportedSettings {
        public final String globalJavaScript, swipeGroupId;
        public final JavaScriptRuntimeLimits javaScriptRuntimeLimits;
        public final List<SlotText> slots;
        public final List<ActionGroup> groups;
        public final int panelColumns;

        ExportedSettings(String gjs, JavaScriptRuntimeLimits lim, List<SlotText> slots) {
            this(gjs, lim, slots, GboardTopRowSwipeSettingsPreviewData.defaultGroups(), DEFAULT_PANEL_COLUMNS, DEFAULT_SWIPE_GROUP_ID);
        }

        ExportedSettings(String gjs, JavaScriptRuntimeLimits lim, List<SlotText> slots, List<ActionGroup> groups, int cols) {
            this(gjs, lim, slots, groups, cols, DEFAULT_SWIPE_GROUP_ID);
        }

        ExportedSettings(String gjs, JavaScriptRuntimeLimits lim, List<SlotText> slots, List<ActionGroup> groups, int cols, String sg) {
            this.globalJavaScript = gjs != null ? gjs : "";
            this.javaScriptRuntimeLimits = lim != null ? lim : defaultJavaScriptRuntimeLimits();
            this.slots = slots != null ? slots : Collections.emptyList();
            this.groups = (groups != null && !groups.isEmpty()) ? groups : GboardTopRowSwipeSettingsPreviewData.defaultGroups();
            this.panelColumns = GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(cols);
            this.swipeGroupId = GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(sg, this.groups);
        }
    }

    public static SharedPreferences preferences(Context c) { return GboardTopRowSwipeSettingsStore.preferences(c); }
    public static void ensureDefaults(Context c) { GboardTopRowSwipeSettingsStore.ensureDefaults(c); }
    public static void ensureDefaults(SharedPreferences p) { GboardTopRowSwipeSettingsStore.ensureDefaults(p); }
    public static boolean readEnabled(Context c) { return GboardTopRowSwipeSettingsStore.readEnabled(c); }
    public static boolean readEnabled(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readEnabled(p); }
    public static boolean readSwipeGestureEnabled(Context c) { return GboardTopRowSwipeSettingsStore.readSwipeGestureEnabled(c); }
    public static boolean readSwipeGestureEnabled(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readSwipeGestureEnabled(p); }
    public static String readSwipeGroupId(Context c) { return GboardTopRowSwipeSettingsStore.readSwipeGroupId(c); }
    public static String readSwipeGroupId(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readSwipeGroupId(p); }
    public static boolean readToolbarPanelEnabled(Context c) { return GboardTopRowSwipeSettingsStore.readToolbarPanelEnabled(c); }
    public static boolean readToolbarPanelEnabled(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readToolbarPanelEnabled(p); }
    public static boolean readPanelAutoClose(Context c) { return GboardTopRowSwipeSettingsStore.readPanelAutoClose(c); }
    public static boolean readPanelAutoClose(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readPanelAutoClose(p); }
    public static int readPanelColumns(Context c) { return GboardTopRowSwipeSettingsStore.readPanelColumns(c); }
    public static int readPanelColumns(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readPanelColumns(p); }
    public static List<ActionGroup> readGroups(Context c) { return GboardTopRowSwipeSettingsStore.readGroups(c); }
    public static List<ActionGroup> readGroups(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readGroups(p); }
    public static List<SlotText> readActions(Context c) { return GboardTopRowSwipeSettingsStore.readActions(c); }
    public static List<SlotText> readActions(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readActions(p); }
    public static String readJavaScriptStorageJson(Context c) { return GboardTopRowSwipeSettingsStore.readJavaScriptStorageJson(c); }
    public static String readJavaScriptStorageJson(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readJavaScriptStorageJson(p); }
    public static boolean readZhuyinEnabled(Context c) { return GboardTopRowSwipeSettingsStore.readZhuyinEnabled(c); }
    public static boolean readZhuyinEnabled(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readZhuyinEnabled(p); }
    public static boolean readEnglishQwertyEnabled(Context c) { return GboardTopRowSwipeSettingsStore.readEnglishQwertyEnabled(c); }
    public static boolean readEnglishQwertyEnabled(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readEnglishQwertyEnabled(p); }
    public static String readGlobalJavaScript(Context c) { return GboardTopRowSwipeSettingsStore.readGlobalJavaScript(c); }
    public static String readGlobalJavaScript(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readGlobalJavaScript(p); }
    public static JavaScriptRuntimeLimits readJavaScriptRuntimeLimits(Context c) { return GboardTopRowSwipeSettingsStore.readJavaScriptRuntimeLimits(c); }
    public static JavaScriptRuntimeLimits readJavaScriptRuntimeLimits(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readJavaScriptRuntimeLimits(p); }
    public static void writeEnabled(Context c, boolean v) { GboardTopRowSwipeSettingsStore.writeEnabled(c, v); }
    public static void writeEnabled(SharedPreferences p, boolean v) { GboardTopRowSwipeSettingsStore.writeEnabled(p, v); }
    public static void writeSwipeGestureEnabled(Context c, boolean v) { GboardTopRowSwipeSettingsStore.writeSwipeGestureEnabled(c, v); }
    public static void writeSwipeGestureEnabled(SharedPreferences p, boolean v) { GboardTopRowSwipeSettingsStore.writeSwipeGestureEnabled(p, v); }
    public static void writeSwipeGroupId(Context c, String v) { GboardTopRowSwipeSettingsStore.writeSwipeGroupId(c, v); }
    public static void writeSwipeGroupId(SharedPreferences p, String v) { GboardTopRowSwipeSettingsStore.writeSwipeGroupId(p, v); }
    public static void writeToolbarPanelEnabled(Context c, boolean v) { GboardTopRowSwipeSettingsStore.writeToolbarPanelEnabled(c, v); }
    public static void writeToolbarPanelEnabled(SharedPreferences p, boolean v) { GboardTopRowSwipeSettingsStore.writeToolbarPanelEnabled(p, v); }
    public static void writePanelAutoClose(Context c, boolean v) { GboardTopRowSwipeSettingsStore.writePanelAutoClose(c, v); }
    public static void writePanelAutoClose(SharedPreferences p, boolean v) { GboardTopRowSwipeSettingsStore.writePanelAutoClose(p, v); }
    public static void writePanelColumns(Context c, int v) { GboardTopRowSwipeSettingsStore.writePanelColumns(c, v); }
    public static void writePanelColumns(SharedPreferences p, int v) { GboardTopRowSwipeSettingsStore.writePanelColumns(p, v); }
    public static void writeGroups(Context c, List<ActionGroup> v) { GboardTopRowSwipeSettingsStore.writeGroups(c, v); }
    public static void writeGroups(SharedPreferences p, List<ActionGroup> v) { GboardTopRowSwipeSettingsStore.writeGroups(p, v); }
    public static void writeActions(Context c, List<SlotText> v) { GboardTopRowSwipeSettingsStore.writeActions(c, v); }
    public static void writeActions(SharedPreferences p, List<SlotText> v) { GboardTopRowSwipeSettingsStore.writeActions(p, v); }
    public static void writeJavaScriptStorageJson(Context c, String v) { GboardTopRowSwipeSettingsStore.writeJavaScriptStorageJson(c, v); }
    public static void writeJavaScriptStorageJson(SharedPreferences p, String v) { GboardTopRowSwipeSettingsStore.writeJavaScriptStorageJson(p, v); }
    public static void clearJavaScriptStorage(Context c) { GboardTopRowSwipeSettingsStore.clearJavaScriptStorage(c); }
    public static void clearJavaScriptStorage(SharedPreferences p) { GboardTopRowSwipeSettingsStore.clearJavaScriptStorage(p); }
    public static void writeZhuyinEnabled(Context c, boolean v) { GboardTopRowSwipeSettingsStore.writeZhuyinEnabled(c, v); }
    public static void writeZhuyinEnabled(SharedPreferences p, boolean v) { GboardTopRowSwipeSettingsStore.writeZhuyinEnabled(p, v); }
    public static void writeEnglishQwertyEnabled(Context c, boolean v) { GboardTopRowSwipeSettingsStore.writeEnglishQwertyEnabled(c, v); }
    public static void writeEnglishQwertyEnabled(SharedPreferences p, boolean v) { GboardTopRowSwipeSettingsStore.writeEnglishQwertyEnabled(p, v); }
    public static void writeGlobalJavaScript(Context c, String v) { GboardTopRowSwipeSettingsStore.writeGlobalJavaScript(c, v); }
    public static void writeGlobalJavaScript(SharedPreferences p, String v) { GboardTopRowSwipeSettingsStore.writeGlobalJavaScript(p, v); }
    public static void writeJavaScriptRuntimeLimits(Context c, JavaScriptRuntimeLimits v) { GboardTopRowSwipeSettingsStore.writeJavaScriptRuntimeLimits(c, v); }
    public static void writeJavaScriptRuntimeLimits(SharedPreferences p, JavaScriptRuntimeLimits v) { GboardTopRowSwipeSettingsStore.writeJavaScriptRuntimeLimits(p, v); }
    public static List<SlotText> readSlots(Context c) { return GboardTopRowSwipeSettingsStore.readSlots(c); }
    public static List<SlotText> readSlots(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readSlots(p); }
    public static RuntimeSettings readStrictRuntimeSettings(Context c) { return GboardTopRowSwipeSettingsStore.readStrictRuntimeSettings(c); }
    public static RuntimeSettings readStrictRuntimeSettings(SharedPreferences p) { return GboardTopRowSwipeSettingsStore.readStrictRuntimeSettings(p); }
    public static RuntimeSettings strictRuntimeSettingsFromValues(Map<String, ?> v) { return GboardTopRowSwipeSettingsStore.strictRuntimeSettingsFromValues(v); }
    public static void writeSlot(Context c, int i, SlotText s) { GboardTopRowSwipeSettingsStore.writeSlot(c, i, s); }
    public static void writeSlot(SharedPreferences p, int i, SlotText s) { GboardTopRowSwipeSettingsStore.writeSlot(p, i, s); }
    public static void writeSlots(Context c, List<SlotText> s) { GboardTopRowSwipeSettingsStore.writeSlots(c, s); }
    public static void writeSlots(SharedPreferences p, List<SlotText> s) { GboardTopRowSwipeSettingsStore.writeSlots(p, s); }
    static void writeImportedSettings(SharedPreferences p, ExportedSettings imp) { GboardTopRowSwipeSettingsImportExport.writeImportedSettings(p, imp); }
    static void writeImportedSettings(Context c, ExportedSettings imp) { GboardTopRowSwipeSettingsImportExport.writeImportedSettings(c, imp); }
    public static void resetSlot(Context c, int i) { GboardTopRowSwipeSettingsStore.resetSlot(c, i); }
    public static void resetSlot(SharedPreferences p, int i) { GboardTopRowSwipeSettingsStore.resetSlot(p, i); }
    public static void resetGroupSlots(Context c, String g) { GboardTopRowSwipeSettingsStore.resetGroupSlots(c, g); }
    public static void resetGroupSlots(SharedPreferences p, String g) { GboardTopRowSwipeSettingsStore.resetGroupSlots(p, g); }
    public static void resetSlots(Context c) { GboardTopRowSwipeSettingsStore.resetSlots(c); }
    public static void resetSlots(SharedPreferences p) { GboardTopRowSwipeSettingsStore.resetSlots(p); }
    public static SlotText defaultSlot(int i) { return GboardTopRowSwipeSettingsPreviewData.defaultSlot(i); }
    public static List<SlotText> defaultSlots() { return GboardTopRowSwipeSettingsPreviewData.defaultSlots(); }
    public static void initializeRemoteSync(Context c) { GboardTopRowSwipeSettingsStore.initializeRemoteSync(c); }
    public static boolean syncLocalMirrorToRemote(Context c) { return GboardTopRowSwipeSettingsStore.syncLocalMirrorToRemote(c); }
    public static boolean copyToRemotePreferences(SharedPreferences l, SharedPreferences r) { return GboardTopRowSwipeSettingsStore.copyToRemotePreferences(l, r); }
    public static String exportSlots(List<SlotText> s) { return GboardTopRowSwipeSettingsImportExport.exportSlots(s); }
    public static String exportSettings(String gjs, List<SlotText> s) { return GboardTopRowSwipeSettingsImportExport.exportSettings(gjs, s); }
    public static String exportSettings(String gjs, JavaScriptRuntimeLimits l, List<SlotText> s) { return GboardTopRowSwipeSettingsImportExport.exportSettings(gjs, l, s); }
    public static String exportSettings(String gjs, JavaScriptRuntimeLimits l, List<ActionGroup> g, int cols, List<SlotText> a) { return GboardTopRowSwipeSettingsImportExport.exportSettings(gjs, l, g, cols, a); }
    public static String exportSettings(String gjs, JavaScriptRuntimeLimits l, List<ActionGroup> g, int cols, String sg, List<SlotText> a) { return GboardTopRowSwipeSettingsImportExport.exportSettings(gjs, l, g, cols, sg, a); }
    public static String sanitizeSwipeGroupId(String raw, List<ActionGroup> g) { return GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(raw, g); }
    public static List<SlotText> resolveSwipeSlots(List<SlotText> a, List<ActionGroup> g, String sg, int max) { return GboardTopRowSwipeSettingsPreviewData.resolveSwipeSlots(a, g, sg, max); }
    public static List<ActionGroup> defaultGroups() { return GboardTopRowSwipeSettingsPreviewData.defaultGroups(); }
    public static int sanitizePanelColumns(int cols) { return GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(cols); }
    public static String nextGroupId(List<ActionGroup> existing) { return GboardTopRowSwipeSettingsPreviewData.nextGroupId(existing); }
    public static String nextActionId(List<SlotText> existing) { return GboardTopRowSwipeSettingsPreviewData.nextActionId(existing); }
    public static List<SlotText> orderActionsByGroups(List<SlotText> a, List<ActionGroup> g) { return GboardTopRowSwipeSettingsPreviewData.orderActionsByGroups(a, g); }
    public static List<SlotText> reorderActionsByGroupOrders(List<SlotText> a, List<ActionGroup> g, Map<String, List<String>> o) { return GboardTopRowSwipeSettingsPreviewData.reorderActionsByGroupOrders(a, g, o); }
    public static List<SlotText> parseExportedSlots(String t) { return GboardTopRowSwipeSettingsImportExport.parseExportedSlots(t); }
    public static ExportedSettings parseExportedSettings(String t) { return GboardTopRowSwipeSettingsImportExport.parseExportedSettings(t); }
    public static List<SlotText> sanitizeSlots(List<String> d, List<String> c) { return GboardTopRowSwipeSettingsPreviewData.sanitizeSlots(d, c); }
    public static List<SlotText> sanitizeSlots(List<String> d, List<String> c, List<Boolean> js, List<String> s, List<Integer> t) { return GboardTopRowSwipeSettingsPreviewData.sanitizeSlots(d, c, js, s, t); }
    public static List<SlotText> sanitizeSlots(List<String> d, List<String> c, List<Boolean> js, List<String> s, List<Integer> t, int m) { return GboardTopRowSwipeSettingsPreviewData.sanitizeSlots(d, c, js, s, t, m); }
    public static List<SlotText> sanitizeSlots(List<String> d, List<String> c, List<Boolean> js, List<String> s, List<Integer> t, List<Boolean> a, int m) { return GboardTopRowSwipeSettingsPreviewData.sanitizeSlots(d, c, js, s, t, a, m); }
    public static List<SlotText> sanitizeSlotTexts(List<SlotText> s, int m) { return GboardTopRowSwipeSettingsPreviewData.sanitizeSlotTexts(s, m); }
    public static String displayPreferenceKey(int i) { return GboardTopRowSwipeSettingsPreviewData.displayPreferenceKey(i); }
    public static String commitPreferenceKey(int i) { return GboardTopRowSwipeSettingsPreviewData.commitPreferenceKey(i); }
    public static String isJavaScriptPreferenceKey(int i) { return GboardTopRowSwipeSettingsPreviewData.isJavaScriptPreferenceKey(i); }
    public static String scriptPreferenceKey(int i) { return GboardTopRowSwipeSettingsPreviewData.scriptPreferenceKey(i); }
    public static String timeoutPreferenceKey(int i) { return GboardTopRowSwipeSettingsPreviewData.timeoutPreferenceKey(i); }
    public static String autoUseAllInputPreferenceKey(int i) { return GboardTopRowSwipeSettingsPreviewData.autoUseAllInputPreferenceKey(i); }
    public static SlotText resolveEditedSlot(String od, String oc, String nd, String rc) { return GboardTopRowSwipeSettingsPreviewData.resolveEditedSlot(od, oc, nd, rc); }
    public static SlotText resolveEditedSlot(String od, String oc, String nd, String rc, boolean cm) { return GboardTopRowSwipeSettingsPreviewData.resolveEditedSlot(od, oc, nd, rc, cm); }
    public static JavaScriptRuntimeLimits defaultJavaScriptRuntimeLimits() { return GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits(); }
    public static boolean hasNonEmptyActionsJson(String raw) { return GboardTopRowSwipeSettingsStore.hasNonEmptyActionsJson(raw); }
    public static JavaScriptRuntimeLimits sanitizeJavaScriptRuntimeLimits(JavaScriptRuntimeLimits l) { return GboardTopRowSwipeSettingsPreviewData.sanitizeJavaScriptRuntimeLimits(l); }
}
