package dev.jason.gboardpatches.extension.toprowswipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.ActionGroup;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.JavaScriptRuntimeLimits;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings.SlotText;

final class GboardTopRowSwipeSettingsPreviewData {
    private static final List<String> DEFAULT_TEXTS = Collections.unmodifiableList(
            Arrays.asList("😀", "😁", "😂", "🤣", "😃", "😄", "😅", "😆", "😉", "😊"));

    private GboardTopRowSwipeSettingsPreviewData() {}

    static SlotText defaultSlot(int index) {
        List<SlotText> defaults = defaultSlots();
        return (index < 0 || index >= defaults.size()) ? defaults.get(0) : defaults.get(index);
    }

    static List<SlotText> defaultSlots() {
        List<SlotText> slots = new ArrayList<>(GboardTopRowSwipeSettings.SLOT_COUNT);
        for (int i = 0; i < DEFAULT_TEXTS.size(); i++) {
            String text = DEFAULT_TEXTS.get(i);
            slots.add(new SlotText(defaultActionId(i), GboardTopRowSwipeSettings.DEFAULT_GROUP_ID,
                    text, text, false, "", GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS));
        }
        return Collections.unmodifiableList(slots);
    }

    static List<ActionGroup> defaultGroups() {
        return Collections.singletonList(new ActionGroup(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, ""));
    }

    static int sanitizePanelColumns(int columns) {
        return clampInt(columns, GboardTopRowSwipeSettings.MIN_PANEL_COLUMNS, GboardTopRowSwipeSettings.MAX_PANEL_COLUMNS);
    }

    static String sanitizeSwipeGroupId(String rawGroupId, List<ActionGroup> groups) {
        String trimmed = safeTrim(rawGroupId);
        if (GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(trimmed)) return GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL;
        if (!trimmed.isEmpty()) {
            for (ActionGroup group : sanitizeGroups(groups)) {
                if (group != null && trimmed.equals(group.id)) return group.id;
            }
        }
        return GboardTopRowSwipeSettings.DEFAULT_SWIPE_GROUP_ID;
    }

    static List<SlotText> resolveSwipeSlots(List<SlotText> actions, List<ActionGroup> groups,
            String swipeGroupId, int timeoutMaxMs) {
        String effectiveGroupId = sanitizeSwipeGroupId(swipeGroupId, groups);
        if (GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(effectiveGroupId)) return sanitizeSlotTexts(actions, timeoutMaxMs);
        List<SlotText> filtered = new ArrayList<>();
        if (actions != null) {
            for (SlotText a : actions) if (a != null && effectiveGroupId.equals(a.groupId)) filtered.add(a);
        }
        return sanitizeSlotTexts(filtered, timeoutMaxMs);
    }

    static List<ActionGroup> sanitizeGroups(List<ActionGroup> rawGroups) {
        List<ActionGroup> out = new ArrayList<>();
        Set<String> seenIds = new LinkedHashSet<>();
        boolean hasDefault = false;
        if (rawGroups != null) {
            for (ActionGroup g : rawGroups) {
                if (g == null || isBlank(g.id)) continue;
                String id = g.id.trim(), name = safeTrim(g.name);
                if (GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL.equals(id) || !seenIds.add(id)) continue;
                if (GboardTopRowSwipeSettings.DEFAULT_GROUP_ID.equals(id)) hasDefault = true;
                else if (name.isEmpty()) continue;
                out.add(new ActionGroup(id, name));
                if (out.size() >= GboardTopRowSwipeSettings.MAX_GROUP_COUNT) break;
            }
        }
        if (!hasDefault) {
            if (out.size() >= GboardTopRowSwipeSettings.MAX_GROUP_COUNT) out.remove(out.size() - 1);
            out.add(0, new ActionGroup(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID, ""));
        }
        return Collections.unmodifiableList(out);
    }

    static String serializeGroupsJson(List<ActionGroup> groups) {
        List<ActionGroup> sanitized = sanitizeGroups(groups);
        StringBuilder b = new StringBuilder().append('[');
        for (int i = 0; i < sanitized.size(); i++) {
            ActionGroup g = sanitized.get(i);
            if (i > 0) b.append(',');
            b.append("{\"id\":"); appendJsonStr(b, g.id).append(",\"name\":"); appendJsonStr(b, g.name).append('}');
        }
        return b.append(']').toString();
    }

    static List<ActionGroup> parseGroupsJson(String json) {
        if (isBlank(json)) return defaultGroups();
        try {
            Object parsed = new GboardTopRowSwipeStorage.SimpleJsonParser(json).parse();
            if (!(parsed instanceof List<?> rawList)) return defaultGroups();
            List<ActionGroup> groups = new ArrayList<>();
            for (Object item : rawList) {
                if (item instanceof Map<?, ?> map && map.get("id") instanceof String id && !isBlank(id)) {
                    groups.add(new ActionGroup(id, strOr(map.get("name"), "")));
                }
            }
            return sanitizeGroups(groups);
        } catch (RuntimeException ignored) {
            return defaultGroups();
        }
    }

    static List<SlotText> sanitizeDynamicActions(List<SlotText> rawActions, List<ActionGroup> validGroups, int timeoutMaxMs) {
        int maxMs = sanitizeTimeoutMaxMs(timeoutMaxMs);
        List<ActionGroup> safeGroups = sanitizeGroups(validGroups);
        Set<String> allowedGroupIds = new HashSet<>();
        for (ActionGroup g : safeGroups) allowedGroupIds.add(g.id);
        if (rawActions == null || rawActions.isEmpty()) return defaultSlots();

        List<SlotText> sanitized = new ArrayList<>();
        Set<String> usedIds = new HashSet<>();
        int autoSeq = 1;
        for (int i = 0; i < rawActions.size() && sanitized.size() < GboardTopRowSwipeSettings.MAX_ACTION_COUNT; i++) {
            SlotText raw = rawActions.get(i);
            if (raw == null) continue;
            String display = safeTrim(raw.displayText);
            if (display.isEmpty()) continue;
            String commit = isBlank(raw.commitText) ? display : raw.commitText.trim();
            String groupId = (raw.groupId != null && allowedGroupIds.contains(raw.groupId.trim()))
                    ? raw.groupId.trim() : GboardTopRowSwipeSettings.DEFAULT_GROUP_ID;
            String id = safeTrim(raw.id);
            if (id.isEmpty() || !usedIds.add(id)) {
                do { id = "slot_" + (autoSeq < 10 ? "0" + autoSeq : autoSeq); autoSeq++; } while (!usedIds.add(id));
            }
            sanitized.add(!raw.isJavaScript
                    ? new SlotText(id, groupId, display, commit, false, "", GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS,
                            false, raw.showInToolbar, raw.toolbarIcon, raw.toolbarLabel)
                    : new SlotText(id, groupId, display, commit, true, safeTrim(raw.scriptText),
                            clamp(raw.timeoutMs, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS, GboardTopRowSwipeSettings.MIN_TIMEOUT_MS, maxMs),
                            raw.autoUseAllInput, raw.showInToolbar, raw.toolbarIcon, raw.toolbarLabel));
        }
        return sanitized.isEmpty() ? defaultSlots() : orderActionsByGroups(sanitized, safeGroups);
    }

    static List<SlotText> orderActionsByGroups(List<SlotText> actions, List<ActionGroup> groups) {
        if (actions == null || actions.isEmpty()) return Collections.emptyList();
        List<ActionGroup> orderedGroups = sanitizeGroups(groups);
        List<SlotText> ordered = new ArrayList<>(actions.size());
        Set<String> seenGroups = new LinkedHashSet<>();
        for (ActionGroup g : orderedGroups) {
            seenGroups.add(g.id);
            for (SlotText a : actions) if (a != null && g.id.equals(a.groupId)) ordered.add(a);
        }
        for (SlotText a : actions) {
            if (a != null && !seenGroups.contains(a.groupId)) ordered.add(a.withGroupId(GboardTopRowSwipeSettings.DEFAULT_GROUP_ID));
        }
        return Collections.unmodifiableList(ordered);
    }

    static List<SlotText> reorderActionsByGroupOrders(List<SlotText> allActions, List<ActionGroup> groups,
            Map<String, List<String>> perGroupOrders) {
        List<ActionGroup> orderedGroups = sanitizeGroups(groups);
        List<SlotText> current = allActions != null ? allActions : Collections.emptyList();
        if (perGroupOrders == null || perGroupOrders.isEmpty()) return orderActionsByGroups(current, orderedGroups);
        List<SlotText> result = new ArrayList<>(current.size());
        for (ActionGroup g : orderedGroups) {
            List<SlotText> groupActions = new ArrayList<>();
            for (SlotText a : current) if (a != null && g.id.equals(a.groupId)) groupActions.add(a);
            List<String> requested = perGroupOrders.get(g.id);
            if (requested == null || requested.isEmpty()) { result.addAll(groupActions); continue; }
            Set<String> added = new HashSet<>();
            for (String id : requested) {
                for (SlotText a : groupActions) {
                    if (a.id.equals(id) && added.add(a.id)) { result.add(a); break; }
                }
            }
            for (SlotText a : groupActions) if (added.add(a.id)) result.add(a);
        }
        return result.isEmpty() ? current : Collections.unmodifiableList(result);
    }

    static String serializeActionsJson(List<SlotText> actions, List<ActionGroup> groups, int timeoutMaxMs) {
        List<SlotText> sanitized = sanitizeDynamicActions(actions, groups, timeoutMaxMs);
        StringBuilder b = new StringBuilder().append('[');
        for (int i = 0; i < sanitized.size(); i++) {
            SlotText s = sanitized.get(i);
            if (i > 0) b.append(',');
            b.append("{\"id\":"); appendJsonStr(b, s.id);
            b.append(",\"groupId\":"); appendJsonStr(b, s.groupId);
            b.append(",\"displayText\":"); appendJsonStr(b, s.displayText);
            b.append(",\"commitText\":"); appendJsonStr(b, s.commitText);
            b.append(",\"isJavaScript\":").append(s.isJavaScript);
            b.append(",\"scriptText\":"); appendJsonStr(b, s.scriptText);
            b.append(",\"timeoutMs\":").append(s.timeoutMs);
            b.append(",\"autoUseAllInput\":").append(s.isJavaScript && s.autoUseAllInput);
            b.append(",\"showInToolbar\":").append(s.showInToolbar);
            b.append(",\"toolbarIcon\":"); appendJsonStr(b, s.toolbarIcon);
            b.append(",\"toolbarLabel\":"); appendJsonStr(b, s.toolbarLabel).append('}');
        }
        return b.append(']').toString();
    }

    static List<SlotText> parseActionsJson(String json, List<ActionGroup> validGroups, int timeoutMaxMs) {
        if (isBlank(json)) return null;
        try {
            Object parsed = new GboardTopRowSwipeStorage.SimpleJsonParser(json).parse();
            if (!(parsed instanceof List<?> rawList) || rawList.isEmpty()) return null;
            List<SlotText> actions = new ArrayList<>();
            for (Object item : rawList) {
                if (!(item instanceof Map<?, ?> map)) continue;
                boolean isJs = map.get("isJavaScript") instanceof Boolean b && b;
                int timeout = map.get("timeoutMs") instanceof Number n ? n.intValue() : GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS;
                actions.add(new SlotText(
                        strOr(map.get("id"), ""), strOr(map.get("groupId"), GboardTopRowSwipeSettings.DEFAULT_GROUP_ID),
                        strOr(map.get("displayText"), ""), strOr(map.get("commitText"), ""), isJs, strOr(map.get("scriptText"), ""),
                        timeout, isJs && map.get("autoUseAllInput") instanceof Boolean ab && ab,
                        map.get("showInToolbar") instanceof Boolean sb && sb,
                        strOr(map.get("toolbarIcon"), GboardSnippetToolbarIcons.ICON_AUTO), strOr(map.get("toolbarLabel"), "")));
            }
            return actions.isEmpty() ? null : sanitizeDynamicActions(actions, validGroups, timeoutMaxMs);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    static String nextGroupId(List<ActionGroup> existing) {
        Set<String> used = collectGroupIds(existing);
        for (int i = 1; i < 10_000; i++) {
            String candidate = "group_" + i;
            if (!used.contains(candidate)) return candidate;
        }
        return "group_" + System.currentTimeMillis();
    }

    static String nextActionId(List<SlotText> existing) {
        Set<String> used = collectActionIds(existing);
        for (int attempt = 0; attempt < 32; attempt++) {
            String candidate = "act_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            if (!used.contains(candidate)) return candidate;
        }
        return "act_" + Long.toHexString(System.nanoTime());
    }

    static List<SlotText> sanitizeSlots(List<String> displays, List<String> commits) {
        return sanitizeSlots(displays, commits, null, null, null, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS);
    }

    static List<SlotText> sanitizeSlots(List<String> displays, List<String> commits,
            List<Boolean> isJavaScripts, List<String> scripts, List<Integer> timeouts) {
        return sanitizeSlots(displays, commits, isJavaScripts, scripts, timeouts, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS);
    }

    static List<SlotText> sanitizeSlots(List<String> displays, List<String> commits,
            List<Boolean> isJavaScripts, List<String> scripts, List<Integer> timeouts, int timeoutMaxMs) {
        return sanitizeSlots(displays, commits, isJavaScripts, scripts, timeouts, null, timeoutMaxMs);
    }

    static List<SlotText> sanitizeSlots(List<String> displays, List<String> commits,
            List<Boolean> isJavaScripts, List<String> scripts, List<Integer> timeouts,
            List<Boolean> autoUseAllInputs, int timeoutMaxMs) {
        List<SlotText> defaults = defaultSlots();
        List<SlotText> sanitized = new ArrayList<>(GboardTopRowSwipeSettings.SLOT_COUNT);
        int maxMs = sanitizeTimeoutMaxMs(timeoutMaxMs);
        for (int i = 0; i < GboardTopRowSwipeSettings.SLOT_COUNT; i++) {
            String rawDisplay = listGet(displays, i);
            String display = isBlank(rawDisplay) ? defaults.get(i).displayText : rawDisplay.trim();
            String rawCommit = listGet(commits, i);
            String commit = isBlank(rawCommit) ? display : rawCommit.trim();
            boolean isJs = booleanAt(isJavaScripts, i, false);
            if (!isJs) {
                sanitized.add(new SlotText(display, commit, false, "", GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS, false));
            } else {
                int timeout = clamp(listGet(timeouts, i), GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS,
                        GboardTopRowSwipeSettings.MIN_TIMEOUT_MS, maxMs);
                sanitized.add(new SlotText(display, commit, true, safeTrim(listGet(scripts, i)), timeout, booleanAt(autoUseAllInputs, i, false)));
            }
        }
        return Collections.unmodifiableList(sanitized);
    }

    static String displayPreferenceKey(int index) { return slotPrefKey(index, "_display"); }
    static String commitPreferenceKey(int index) { return slotPrefKey(index, "_commit"); }
    static String isJavaScriptPreferenceKey(int index) { return slotPrefKey(index, "_is_js"); }
    static String scriptPreferenceKey(int index) { return slotPrefKey(index, "_script"); }
    static String timeoutPreferenceKey(int index) { return slotPrefKey(index, "_timeout"); }
    static String autoUseAllInputPreferenceKey(int index) { return slotPrefKey(index, "_auto_all_input"); }

    static List<SlotText> sanitizeSlotTexts(List<SlotText> slots, int timeoutMaxMs) {
        int n = GboardTopRowSwipeSettings.SLOT_COUNT;
        List<String> displays = new ArrayList<>(n), commits = new ArrayList<>(n), scripts = new ArrayList<>(n);
        List<Boolean> isJs = new ArrayList<>(n), autoAll = new ArrayList<>(n);
        List<Integer> timeouts = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            SlotText s = listGet(slots, i);
            displays.add(s != null ? s.displayText : null);
            commits.add(s != null ? s.commitText : null);
            isJs.add(s != null ? Boolean.valueOf(s.isJavaScript) : null);
            scripts.add(s != null ? s.scriptText : null);
            timeouts.add(s != null ? Integer.valueOf(s.timeoutMs) : null);
            autoAll.add(s != null ? Boolean.valueOf(s.autoUseAllInput) : null);
        }
        return sanitizeSlots(displays, commits, isJs, scripts, timeouts, autoAll, timeoutMaxMs);
    }

    static SlotText resolveEditedSlot(String oldDisplay, String oldCommit, String newDisplay, String requestedCommit) {
        return resolveEditedSlot(oldDisplay, oldCommit, newDisplay, requestedCommit, !safeTrim(oldCommit).equals(safeTrim(oldDisplay)));
    }

    static SlotText resolveEditedSlot(String oldDisplay, String oldCommit, String newDisplay,
            String requestedCommit, boolean commitManuallyEdited) {
        String display = isBlank(newDisplay) ? safeTrim(oldDisplay) : newDisplay.trim();
        if (isBlank(display)) display = defaultSlots().get(0).displayText;
        String commit = isBlank(requestedCommit)
                || (!commitManuallyEdited && safeTrim(oldCommit).equals(safeTrim(oldDisplay)) && safeTrim(requestedCommit).equals(safeTrim(oldCommit)))
                ? display : requestedCommit.trim();
        return new SlotText(display, commit);
    }

    static JavaScriptRuntimeLimits defaultJavaScriptRuntimeLimits() {
        return new JavaScriptRuntimeLimits(
                GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS,
                GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES, GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES,
                GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES);
    }

    static JavaScriptRuntimeLimits sanitizeJavaScriptRuntimeLimits(JavaScriptRuntimeLimits limits) {
        if (limits == null) return defaultJavaScriptRuntimeLimits();
        return new JavaScriptRuntimeLimits(
                clamp(limits.responseBodyLimitBytes, GboardTopRowSwipeSettings.DEFAULT_RESPONSE_BODY_LIMIT_BYTES,
                        GboardTopRowSwipeSettings.MIN_RESPONSE_BODY_LIMIT_BYTES, GboardTopRowSwipeSettings.MAX_RESPONSE_BODY_LIMIT_BYTES),
                sanitizeTimeoutMaxMs(limits.timeoutMaxMs),
                clamp(limits.memoryLimitBytes, GboardTopRowSwipeSettings.DEFAULT_MEMORY_LIMIT_BYTES,
                        GboardTopRowSwipeSettings.MIN_MEMORY_LIMIT_BYTES, GboardTopRowSwipeSettings.MAX_MEMORY_LIMIT_BYTES),
                clamp(limits.maxStackBytes, GboardTopRowSwipeSettings.DEFAULT_MAX_STACK_BYTES,
                        GboardTopRowSwipeSettings.MIN_MAX_STACK_BYTES, GboardTopRowSwipeSettings.MAX_MAX_STACK_BYTES),
                sanitizeStorageLimitBytes(limits.storageLimitBytes));
    }

    static int sanitizeStorageLimitBytes(Integer storageLimitBytes) {
        return storageLimitBytes == null ? GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES
                : GboardTopRowSwipeStorage.sanitizeLimitBytes(storageLimitBytes);
    }

    private static StringBuilder appendJsonStr(StringBuilder b, String v) {
        b.append('"'); GboardTopRowSwipeStorage.appendEscapedJson(b, v); return b.append('"');
    }

    private static Set<String> collectGroupIds(List<ActionGroup> list) {
        Set<String> used = new HashSet<>();
        if (list != null) for (ActionGroup g : list) if (g != null && g.id != null) used.add(g.id);
        return used;
    }

    private static Set<String> collectActionIds(List<SlotText> list) {
        Set<String> used = new HashSet<>();
        if (list != null) for (SlotText s : list) if (s != null && s.id != null) used.add(s.id);
        return used;
    }

    private static String defaultActionId(int index) { return "slot_" + paddedOneBasedIndex(index); }
    private static String slotPrefKey(int index, String suffix) { return "pref_top_row_swipe_slot_" + paddedOneBasedIndex(index) + suffix; }
    private static int sanitizeTimeoutMaxMs(Integer v) {
        return clamp(v, GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MAX_MS, GboardTopRowSwipeSettings.MIN_TIMEOUT_MAX_MS, GboardTopRowSwipeSettings.MAX_TIMEOUT_MS);
    }
    private static int clamp(Integer v, int defVal, int minVal, int maxVal) { return v == null ? defVal : clampInt(v, minVal, maxVal); }
    private static int clampInt(int v, int minVal, int maxVal) { return Math.max(minVal, Math.min(v, maxVal)); }
    private static <T> T listGet(List<T> values, int i) { return (values == null || i < 0 || i >= values.size()) ? null : values.get(i); }
    private static boolean booleanAt(List<Boolean> values, int i, boolean defVal) { Boolean v = listGet(values, i); return v != null ? v : defVal; }
    private static String paddedOneBasedIndex(int i) { int n = i + 1; return n < 10 ? "0" + n : Integer.toString(n); }
    private static String strOr(Object raw, String fallback) { return raw instanceof String s ? s : fallback; }
    private static boolean isBlank(String v) { return v == null || v.trim().isEmpty(); }
    private static String safeTrim(String v) { return v == null ? "" : v.trim(); }
}
