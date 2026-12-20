package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.ActionGroup;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.ExportedSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.JavaScriptRuntimeLimits;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.SlotText;

final class GboardTopRowSwipeSettingsImportExport {
    static final String EXPORT_FORMAT_VALUE = "gboardpatches.snippets-scripts";
    static final String LEGACY_EXPORT_FORMAT_VALUE = "gboardpatches.top-row-swipe.slots";
    static final int EXPORT_VERSION_VALUE = 1;
    static final int LEGACY_EXPORT_VERSION_VALUE = 3;

    private static final String K_FORMAT = "format", K_VERSION = "version", K_GLOBAL_JS = "globalJavaScript";
    private static final String K_COLS = "panelColumns", K_SWIPE_GROUP = "swipeGroupId", K_GROUPS = "groups";
    private static final String K_ID = "id", K_NAME = "name", K_LIMITS = "javaScriptRuntimeLimits";
    private static final String K_RESP = "responseBodyLimitBytes", K_TMAX = "timeoutMaxMs", K_MEM = "memoryLimitBytes";
    private static final String K_STACK = "maxStackBytes", K_STOR = "storageLimitBytes";
    private static final String K_ACTIONS = "actions", K_SLOTS = "slots", K_GROUP_ID = "groupId";
    private static final String K_DISPLAY = "displayText", K_COMMIT = "commitText", K_IS_JS = "isJavaScript";
    private static final String K_SCRIPT = "scriptText", K_TIMEOUT = "timeoutMs", K_AUTO_ALL = "autoUseAllInput";
    private static final String K_SHOW_TB = "showInToolbar", K_TB_ICON = "toolbarIcon", K_TB_LABEL = "toolbarLabel";

    private GboardTopRowSwipeSettingsImportExport() {}

    static void writeImportedSettings(SharedPreferences prefs, ExportedSettings imp) {
        if (prefs == null || imp == null) return;
        JavaScriptRuntimeLimits lim = GboardTopRowSwipeSettingsPreviewData.sanitizeJavaScriptRuntimeLimits(imp.javaScriptRuntimeLimits);
        List<ActionGroup> groups = GboardTopRowSwipeSettingsPreviewData.sanitizeGroups(imp.groups);
        List<SlotText> actions = GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(imp.slots, groups, lim.timeoutMaxMs);
        SharedPreferences.Editor ed = prefs.edit()
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, imp.globalJavaScript)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_PANEL_COLUMNS,
                        GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(imp.panelColumns))
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUP_ID,
                        GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(imp.swipeGroupId, groups))
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_GROUPS_JSON,
                        GboardTopRowSwipeSettingsPreviewData.serializeGroupsJson(groups))
                .putString(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_ACTIONS_JSON,
                        GboardTopRowSwipeSettingsPreviewData.serializeActionsJson(actions, groups, lim.timeoutMaxMs))
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, lim.responseBodyLimitBytes)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, lim.timeoutMaxMs)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, lim.memoryLimitBytes)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, lim.maxStackBytes)
                .putInt(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_JS_STORAGE_LIMIT_BYTES, lim.storageLimitBytes);
        GboardTopRowSwipeSettingsStore.removeLegacyKeys(prefs, ed);
        ed.apply();
        GboardTopRowSwipeRuntime.clearSettingsSnapshotCache();
    }

    static void writeImportedSettings(Context c, ExportedSettings imp) {
        if (c == null) return;
        writeImportedSettings(GboardTopRowSwipeSettingsStore.preferences(c), imp);
        GboardTopRowSwipeSettingsStore.scheduleLocalMirrorSync(c);
    }

    static String exportSlots(List<SlotText> slots) {
        return exportSettings("", GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits(), slots);
    }

    static String exportSettings(String globalJavaScript, List<SlotText> slots) {
        return exportSettings(globalJavaScript, GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits(), slots);
    }

    static String exportSettings(String globalJavaScript, JavaScriptRuntimeLimits limits, List<SlotText> slots) {
        return exportSettings(globalJavaScript, limits, GboardTopRowSwipeSettingsPreviewData.defaultGroups(),
                GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS, slots);
    }

    static String exportSettings(String globalJavaScript, JavaScriptRuntimeLimits limits,
            List<ActionGroup> groups, int panelColumns, List<SlotText> slots) {
        return exportSettings(globalJavaScript, limits, groups, panelColumns, GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID, slots);
    }

    static String exportSettings(String globalJavaScript, JavaScriptRuntimeLimits limits,
            List<ActionGroup> groups, int panelColumns, String swipeGroupId, List<SlotText> slots) {
        JavaScriptRuntimeLimits lim = GboardTopRowSwipeSettingsPreviewData.sanitizeJavaScriptRuntimeLimits(limits);
        List<ActionGroup> safeGroups = GboardTopRowSwipeSettingsPreviewData.sanitizeGroups(groups);
        int safeCols = GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(panelColumns);
        String safeSwipeGroup = GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(swipeGroupId, safeGroups);
        List<SlotText> safeSlots = GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(slots, safeGroups, lim.timeoutMaxMs);

        StringBuilder b = new StringBuilder().append("{\n");
        jStr(b, "  ", K_FORMAT, EXPORT_FORMAT_VALUE).append(",\n");
        jInt(b, "  ", K_VERSION, EXPORT_VERSION_VALUE).append(",\n");
        jInt(b, "  ", K_COLS, safeCols).append(",\n");
        jStr(b, "  ", K_SWIPE_GROUP, safeSwipeGroup).append(",\n");
        jStr(b, "  ", K_GLOBAL_JS, globalJavaScript != null ? globalJavaScript : "").append(",\n");
        b.append("  \"").append(K_LIMITS).append("\": {\n");
        jInt(b, "    ", K_RESP, lim.responseBodyLimitBytes).append(",\n");
        jInt(b, "    ", K_TMAX, lim.timeoutMaxMs).append(",\n");
        jInt(b, "    ", K_MEM, lim.memoryLimitBytes).append(",\n");
        jInt(b, "    ", K_STACK, lim.maxStackBytes).append(",\n");
        jInt(b, "    ", K_STOR, lim.storageLimitBytes).append('\n');
        b.append("  },\n  \"").append(K_GROUPS).append("\": [\n");
        for (int i = 0; i < safeGroups.size(); i++) {
            ActionGroup g = safeGroups.get(i);
            b.append("    {"); jStr(b, "", K_ID, g.id).append(", "); jStr(b, "", K_NAME, g.name).append('}');
            if (i < safeGroups.size() - 1) b.append(',');
            b.append('\n');
        }
        b.append("  ],\n  \"").append(K_ACTIONS).append("\": [\n");
        for (int i = 0; i < safeSlots.size(); i++) {
            SlotText s = safeSlots.get(i);
            b.append("    {");
            jStr(b, "", K_ID, s.id).append(", "); jStr(b, "", K_GROUP_ID, s.groupId).append(", ");
            jStr(b, "", K_DISPLAY, s.displayText).append(", "); jStr(b, "", K_COMMIT, s.commitText).append(", ");
            jBool(b, K_IS_JS, s.isJavaScript).append(", "); jStr(b, "", K_SCRIPT, s.scriptText).append(", ");
            jInt(b, "", K_TIMEOUT, s.timeoutMs).append(", ");
            jBool(b, K_AUTO_ALL, s.isJavaScript && s.autoUseAllInput).append(", ");
            jBool(b, K_SHOW_TB, s.showInToolbar).append(", ");
            jStr(b, "", K_TB_ICON, s.toolbarIcon).append(", "); jStr(b, "", K_TB_LABEL, s.toolbarLabel).append('}');
            if (i < safeSlots.size() - 1) b.append(',');
            b.append('\n');
        }
        return b.append("  ]\n}\n").toString();
    }

    private static StringBuilder jStr(StringBuilder b, String indent, String k, String v) {
        b.append(indent).append('"').append(k).append("\": \"");
        GboardTopRowSwipeStorage.appendEscapedJson(b, v != null ? v : "");
        return b.append('"');
    }

    private static StringBuilder jInt(StringBuilder b, String indent, String k, int v) { return b.append(indent).append('"').append(k).append("\": ").append(v); }
    private static StringBuilder jBool(StringBuilder b, String k, boolean v) { return b.append('"').append(k).append("\": ").append(v); }

    static List<SlotText> parseExportedSlots(String text) { return parseExportedSettings(text).slots; }

    static ExportedSettings parseExportedSettings(String text) {
        if (text == null || text.trim().isEmpty()) throw new IllegalArgumentException("Import text cannot be blank.");
        Object parsed = new GboardTopRowSwipeStorage.SimpleJsonParser(text, true).parse();
        if (!(parsed instanceof Map<?, ?> rawObject)) throw new IllegalArgumentException("Import JSON root must be an object.");

        String format = requiredStr(rawObject, K_FORMAT, "Import format");
        boolean isNew = EXPORT_FORMAT_VALUE.equals(format), isLegacy = LEGACY_EXPORT_FORMAT_VALUE.equals(format);
        if (!isNew && !isLegacy) throw new IllegalArgumentException("Unsupported Snippets & Scripts export format.");
        Integer version = optionalInt(rawObject, K_VERSION, "Import version");
        if (version == null) throw new IllegalArgumentException("Import version must be a JSON integer.");
        if (version != (isNew ? EXPORT_VERSION_VALUE : LEGACY_EXPORT_VERSION_VALUE)) {
            throw new IllegalArgumentException("Unsupported Snippets & Scripts export version.");
        }
        String globalJs = optStr(rawObject, K_GLOBAL_JS, "Field '" + K_GLOBAL_JS + "'");
        Integer rawCols = optionalInt(rawObject, K_COLS, "Field '" + K_COLS + "'");
        int panelCols = GboardTopRowSwipeSettingsPreviewData.sanitizePanelColumns(
                rawCols != null ? rawCols : GboardTopRowSwipeSettings.DEFAULT_PANEL_COLUMNS);
        Map<String, String> remappedGroupIds = new HashMap<>();
        List<ActionGroup> groups = parseExportedGroups(rawObject, remappedGroupIds);
        String swipeGroupId = GboardTopRowSwipeSettingsPreviewData.sanitizeSwipeGroupId(
                optStr(rawObject, K_SWIPE_GROUP, "Field '" + K_SWIPE_GROUP + "'"), groups);
        JavaScriptRuntimeLimits limits = parseExportedJavaScriptRuntimeLimits(rawObject);
        Object rawSlots = isNew ? (rawObject.containsKey(K_ACTIONS) ? rawObject.get(K_ACTIONS) : rawObject.get(K_SLOTS)) : rawObject.get(K_SLOTS);
        if (!(rawSlots instanceof List<?> slotObjects) || slotObjects.isEmpty() || slotObjects.size() > GboardTopRowSwipeSettings.MAX_ACTION_COUNT) {
            throw new IllegalArgumentException("Import JSON must contain between 1 and " + GboardTopRowSwipeSettings.MAX_ACTION_COUNT + " actions.");
        }

        List<SlotText> parsedSlots = new ArrayList<>(slotObjects.size());
        for (int i = 0; i < slotObjects.size(); i++) {
            if (!(slotObjects.get(i) instanceof Map<?, ?> o)) throw new IllegalArgumentException("Slot " + (i + 1) + " must be a JSON object.");
            String id = optStr(o, K_ID, sf(i, K_ID)), groupId = optStr(o, K_GROUP_ID, sf(i, K_GROUP_ID));
            String display = optStr(o, K_DISPLAY, sf(i, K_DISPLAY)), commit = optStr(o, K_COMMIT, sf(i, K_COMMIT));
            Boolean isJs = optBool(o, K_IS_JS, sf(i, K_IS_JS));
            String script = optStr(o, K_SCRIPT, sf(i, K_SCRIPT));
            Integer timeout = optionalInt(o, K_TIMEOUT, sf(i, K_TIMEOUT));
            Boolean autoAll = optBool(o, K_AUTO_ALL, sf(i, K_AUTO_ALL)), showTb = optBool(o, K_SHOW_TB, sf(i, K_SHOW_TB));
            String icon = optStr(o, K_TB_ICON, sf(i, K_TB_ICON)), label = optStr(o, K_TB_LABEL, sf(i, K_TB_LABEL));

            String safeDisplay = (display != null && !display.trim().isEmpty())
                    ? display.trim() : GboardTopRowSwipeSettingsPreviewData.defaultSlot(i).displayText;
            String safeCommit = (commit != null && !commit.trim().isEmpty()) ? commit.trim() : safeDisplay;
            boolean jsFlag = Boolean.TRUE.equals(isJs);
            String effGroup = groupId != null ? groupId.trim() : "";
            if (remappedGroupIds.containsKey(effGroup)) effGroup = remappedGroupIds.get(effGroup);
            parsedSlots.add(new SlotText(
                    id != null ? id : "", !effGroup.isEmpty() ? effGroup : GboardTopRowSwipeSettings.DEFAULT_GROUP_ID,
                    safeDisplay, safeCommit, jsFlag, jsFlag && script != null ? script.trim() : "",
                    jsFlag && timeout != null ? Math.max(GboardTopRowSwipeSettings.MIN_TIMEOUT_MS, Math.min(timeout, limits.timeoutMaxMs))
                            : GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS,
                    jsFlag && Boolean.TRUE.equals(autoAll), Boolean.TRUE.equals(showTb),
                    icon != null ? icon : GboardSnippetToolbarIcons.ICON_AUTO, label != null ? label : ""));
        }
        return new ExportedSettings(globalJs != null ? globalJs : "", limits,
                GboardTopRowSwipeSettingsPreviewData.sanitizeDynamicActions(parsedSlots, groups, limits.timeoutMaxMs),
                groups, panelCols, swipeGroupId);
    }

    private static List<ActionGroup> parseExportedGroups(Map<?, ?> rawObject, Map<String, String> remapped) {
        if (rawObject == null || !rawObject.containsKey(K_GROUPS)) return GboardTopRowSwipeSettingsPreviewData.defaultGroups();
        if (!(rawObject.get(K_GROUPS) instanceof List<?> groupObjects)) {
            throw new IllegalArgumentException("Field '" + K_GROUPS + "' must be a JSON array when present.");
        }
        List<ActionGroup> raw = new ArrayList<>(groupObjects.size());
        for (int i = 0; i < groupObjects.size(); i++) {
            if (!(groupObjects.get(i) instanceof Map<?, ?> go)) throw new IllegalArgumentException("Group " + (i + 1) + " must be a JSON object.");
            String id = requiredStr(go, K_ID, "Group " + (i + 1) + " field '" + K_ID + "'");
            String name = optStr(go, K_NAME, "Group " + (i + 1) + " field '" + K_NAME + "'");
            raw.add(new ActionGroup(id, name != null ? name : ""));
        }
        List<ActionGroup> groups = new ArrayList<>(raw.size());
        for (ActionGroup g : raw) {
            if (GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(g.id)) {
                if (!g.name.isEmpty()) {
                    List<ActionGroup> occupied = new ArrayList<>(raw.size() + groups.size());
                    occupied.addAll(raw); occupied.addAll(groups);
                    String migratedId = GboardTopRowSwipeSettingsPreviewData.nextGroupId(occupied);
                    if (remapped != null && !remapped.containsKey(g.id)) remapped.put(g.id, migratedId);
                    groups.add(new ActionGroup(migratedId, g.name));
                }
            } else groups.add(g);
        }
        return GboardTopRowSwipeSettingsPreviewData.sanitizeGroups(groups);
    }

    private static JavaScriptRuntimeLimits parseExportedJavaScriptRuntimeLimits(Map<?, ?> rawObject) {
        if (!(rawObject.get(K_LIMITS) instanceof Map<?, ?> obj)) {
            return GboardTopRowSwipeSettingsPreviewData.defaultJavaScriptRuntimeLimits();
        }
        Integer resp = optionalInt(obj, K_RESP, "Field '" + K_RESP + "'"), timeout = optionalInt(obj, K_TMAX, "Field '" + K_TMAX + "'");
        Integer mem = optionalInt(obj, K_MEM, "Field '" + K_MEM + "'"), stack = optionalInt(obj, K_STACK, "Field '" + K_STACK + "'");
        Integer stor = optionalInt(obj, K_STOR, "Field '" + K_STOR + "'");
        return GboardTopRowSwipeSettingsPreviewData.sanitizeJavaScriptRuntimeLimits(new JavaScriptRuntimeLimits(
                resp != null ? resp : GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES,
                timeout != null ? timeout : GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS,
                mem != null ? mem : GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES,
                stack != null ? stack : GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES,
                stor != null ? stor : GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES));
    }

    private static String requiredStr(Map<?, ?> o, String k, String l) {
        String v = optStr(o, k, l);
        if (v == null) throw new IllegalArgumentException(l + " must be a JSON string.");
        return v;
    }

    private static String optStr(Map<?, ?> o, String k, String l) { return optField(o, k, String.class, l + " must be a JSON string when present."); }
    private static Boolean optBool(Map<?, ?> o, String k, String l) { return optField(o, k, Boolean.class, l + " must be a JSON boolean when present."); }

    private static <T> T optField(Map<?, ?> o, String k, Class<T> type, String err) {
        if (o == null || !o.containsKey(k)) return null;
        Object v = o.get(k);
        if (type.isInstance(v)) return type.cast(v);
        throw new IllegalArgumentException(err);
    }

    private static Integer optionalInt(Map<?, ?> o, String k, String l) {
        if (o == null || !o.containsKey(k)) return null;
        Object v = o.get(k);
        if (v instanceof Long ln && ln >= Integer.MIN_VALUE && ln <= Integer.MAX_VALUE) return (int) ln.longValue();
        if (v instanceof Integer i) return i;
        throw new IllegalArgumentException(l + " must be a JSON integer when present.");
    }

    private static String sf(int i, String k) { return "Slot " + (i + 1) + " field '" + k + "'"; }
}
