package dev.jason.gboardpatches.extension.toprowswipe;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.*;
import android.text.method.KeyListener;
import android.util.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

final class GboardTopRowSwipeSlotActions {
    private static final String TAG = "GboardPatches";
    static final String QUICK_JS_NG_DOCS_URL = "https://quickjs-ng.github.io/quickjs/";
    private static final String EXPORT_FILE_NAME = "gboard-snippets-scripts.json", EXPORT_MIME_TYPE = "application/json";
    private static final int EXAMPLE_CODE_COLLAPSED_MAX_LINES = 3;
    private static final String[] IMPORT_MIME_TYPES = { "application/json", "text/json", "text/plain" };
    private GboardTopRowSwipeSlotActions() {}

    static String globalJavaScriptSummary(String globalJavaScript) {
        return GboardTopRowSwipeStrings.from(null).globalJavaScriptSummary(globalJavaScript);
    }

    static final class OpenQuickJsDocsAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host;
        OpenQuickJsDocsAction(GboardPatchesSettingsContract.FeatureHost host) { this.host = host; }
        @Override public void run() {
            if (host != null) try { GboardPatchesSettingsContract.openExternalUrl(host, QUICK_JS_NG_DOCS_URL); }
            catch (Throwable t) { Log.w(TAG, "Failed to open QuickJS-NG documentation URL", t); }
        }
    }

    static final class ShowPanelColumnsSelectorAction implements Runnable {
        private static final String CUSTOM_VALUE = "custom";
        private static final int[] PRESETS = { 1, 5 };
        private final GboardPatchesSettingsContract.FeatureHost host;
        private final int currentColumns;
        private final GboardTopRowSwipeStrings strings;
        ShowPanelColumnsSelectorAction(GboardPatchesSettingsContract.FeatureHost host, int currentColumns, GboardTopRowSwipeStrings strings) {
            this.host = host; this.currentColumns = currentColumns; this.strings = strings;
        }
        @Override public void run() {
            if (host == null || host.getContext() == null) return;
            Context context = host.getContext();
            boolean custom = currentColumns != PRESETS[0] && currentColumns != PRESETS[1];
            String[] labels = new String[PRESETS.length + 1], values = new String[PRESETS.length + 1];
            for (int i = 0; i < PRESETS.length; i++) { labels[i] = strings.panelColumnsOption(PRESETS[i]); values[i] = Integer.toString(PRESETS[i]); }
            labels[PRESETS.length] = custom ? strings.panelColumnsCustom + " (" + strings.panelColumnsOption(currentColumns) + ")" : strings.panelColumnsCustom;
            values[PRESETS.length] = CUSTOM_VALUE;
            try {
                GboardPatchesSettingsContract.showChoiceDialog(host, strings.panelColumnsTitle, labels, values,
                        custom ? CUSTOM_VALUE : Integer.toString(currentColumns), CUSTOM_VALUE, () -> showCustomColumnsDialog(context),
                        selected -> {
                            if (CUSTOM_VALUE.equals(selected)) return;
                            try { GboardTopRowSwipeSettings.writePanelColumns(context, Integer.parseInt(selected)); safeRefresh(host); }
                            catch (NumberFormatException ignored) {}
                        });
            } catch (Throwable t) { Log.w(TAG, "Failed to show panel columns selector", t); }
        }
        private void showCustomColumnsDialog(Context context) {
            GboardPatchesSettingsContract.showPositiveIntegerDialog(host, strings.panelColumnsTitle, strings.panelColumnsCustomHint, currentColumns, value -> {
                if (value < GboardTopRowSwipeSettings.MIN_PANEL_COLUMNS || value > GboardTopRowSwipeSettings.MAX_PANEL_COLUMNS) {
                    throw new IllegalArgumentException(strings.panelColumnsCustomError);
                }
                GboardTopRowSwipeSettings.writePanelColumns(context, value); safeRefresh(host);
            });
        }
    }

    static final class ShowSwipeGroupSelectorAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host;
        private final List<GboardTopRowSwipeSettings.ActionGroup> groups;
        private final List<GboardTopRowSwipeSettings.SlotText> actions;
        private final String currentSwipeGroupId;
        private final GboardTopRowSwipeStrings strings;
        ShowSwipeGroupSelectorAction(GboardPatchesSettingsContract.FeatureHost host, List<GboardTopRowSwipeSettings.ActionGroup> groups,
                List<GboardTopRowSwipeSettings.SlotText> actions, String currentSwipeGroupId, GboardTopRowSwipeStrings strings) {
            this.host = host; this.strings = strings;
            this.groups = (groups != null && !groups.isEmpty()) ? groups : GboardTopRowSwipeSettings.defaultGroups();
            this.actions = actions != null ? actions : Collections.emptyList();
            this.currentSwipeGroupId = GboardTopRowSwipeSettings.sanitizeSwipeGroupId(currentSwipeGroupId, this.groups);
        }
        @Override public void run() {
            if (host == null || host.getContext() == null) return;
            Context context = host.getContext();
            List<GboardTopRowSwipeSettings.ActionGroup> liveGroups = GboardTopRowSwipeSettings.readGroups(context);
            List<GboardTopRowSwipeSettings.SlotText> liveActions = GboardTopRowSwipeSettings.readActions(context);
            List<GboardTopRowSwipeSettings.ActionGroup> effGroups = (liveGroups != null && !liveGroups.isEmpty()) ? liveGroups : groups;
            List<GboardTopRowSwipeSettings.SlotText> effActions = liveActions != null ? liveActions : actions;
            String selected = GboardTopRowSwipeSettings.sanitizeSwipeGroupId(GboardTopRowSwipeSettings.readSwipeGroupId(context), effGroups);
            String[] labels = new String[effGroups.size() + 1], values = new String[effGroups.size() + 1];
            System.arraycopy(groupLabels(effGroups, effActions, strings), 0, labels, 0, effGroups.size());
            for (int i = 0; i < effGroups.size(); i++) values[i] = effGroups.get(i).id;
            labels[effGroups.size()] = strings.swipeGroupAllOption; values[effGroups.size()] = GboardTopRowSwipeSettings.SWIPE_GROUP_ID_ALL;
            try {
                GboardPatchesSettingsContract.showChoiceDialog(host, strings.swipeGroupTitle, labels, values,
                        selected != null ? selected : currentSwipeGroupId, null, null,
                        sel -> { GboardTopRowSwipeSettings.writeSwipeGroupId(context, sel); safeRefresh(host); });
            } catch (Throwable t) { Log.w(TAG, "Failed to show top-row swipe group selector", t); }
        }
    }

    static final class ShowManageGroupsAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings;
        ShowManageGroupsAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this.host = host; this.strings = strings; }
        @Override public void run() { Activity a = activeActivity(host); if (a != null) showManageGroupsDialog(a, host.getContext(), host, strings); }
    }

    static final class ShowAddActionDialogAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings; private final String initialGroupId;
        ShowAddActionDialogAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this(host, strings, GboardTopRowSwipeSettings.DEFAULT_GROUP_ID); }
        ShowAddActionDialogAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings, String initialGroupId) {
            this.host = host; this.strings = strings;
            this.initialGroupId = (initialGroupId != null && !initialGroupId.trim().isEmpty()) ? initialGroupId.trim() : GboardTopRowSwipeSettings.DEFAULT_GROUP_ID;
        }
        @Override public void run() {
            Activity activity = activeActivity(host);
            if (activity == null) return;
            Context context = host.getContext();
            try {
                List<GboardTopRowSwipeSettings.SlotText> current = new ArrayList<>(GboardTopRowSwipeSettings.readActions(context));
                if (current.size() >= GboardTopRowSwipeSettings.MAX_ACTION_COUNT) return;
                GboardTopRowSwipeSettings.SlotText draft = new GboardTopRowSwipeSettings.SlotText(
                        GboardTopRowSwipeSettings.nextActionId(current), initialGroupId, "", "", false, "", GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS);
                GboardTopRowSwipeSlotEditorDialog.show(activity, current.size(), draft, GboardTopRowSwipeSettings.readGroups(context), true, editedSlot -> {
                    List<GboardTopRowSwipeSettings.SlotText> updated = new ArrayList<>(GboardTopRowSwipeSettings.readActions(context));
                    updated.add(editedSlot); GboardTopRowSwipeSettings.writeActions(context, updated); safeRefresh(host);
                }, null);
            } catch (Throwable t) { Log.w(TAG, "Failed to show add action dialog", t); }
        }
    }

    static final class ShowReorderActionsDialogAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings; private final String initialGroupId;
        ShowReorderActionsDialogAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this(host, strings, null); }
        ShowReorderActionsDialogAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings, String initialGroupId) {
            this.host = host; this.strings = strings; this.initialGroupId = initialGroupId;
        }
        @Override public void run() {
            Activity activity = activeActivity(host);
            if (activity == null) return;
            Context context = host.getContext();
            try {
                List<GboardTopRowSwipeSettings.SlotText> actions = GboardTopRowSwipeSettings.readActions(context);
                List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(context);
                List<GboardTopRowSwipeReorderDialog.GroupSection> sections = new ArrayList<>(groups.size());
                for (GboardTopRowSwipeSettings.ActionGroup g : groups) {
                    List<GboardTopRowSwipeReorderDialog.Item> items = new ArrayList<>();
                    for (GboardTopRowSwipeSettings.SlotText a : actions) if (a != null && g.id.equals(a.groupId)) {
                        String sub = a.isJavaScript ? "JavaScript" : (a.commitText != null && !a.commitText.equals(a.displayText) ? a.commitText : "");
                        items.add(new GboardTopRowSwipeReorderDialog.Item(a.id, a.displayText, sub));
                    }
                    sections.add(new GboardTopRowSwipeReorderDialog.GroupSection(g.id, strings.groupDisplayName(g), items));
                }
                GboardTopRowSwipeReorderDialog.showGrouped(activity, strings.reorderActionsTitle, strings.reorderActionsMessage,
                        strings.groupEmptyMessage, strings.saveButton, strings.cancelButton, sections, initialGroupId, reorderedByGroup -> {
                            List<GboardTopRowSwipeSettings.SlotText> reordered = GboardTopRowSwipeSettings.reorderActionsByGroupOrders(actions, groups, reorderedByGroup);
                            if (!reordered.isEmpty()) { GboardTopRowSwipeSettings.writeActions(context, reordered); safeRefresh(host); }
                        });
            } catch (Throwable t) { Log.w(TAG, "Failed to show reorder actions dialog", t); }
        }
    }

    static final class ShowJavaScriptStorageDialogAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings;
        ShowJavaScriptStorageDialogAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this.host = host; this.strings = strings; }
        @Override public void run() { Activity a = activeActivity(host); if (a != null) showJavaScriptStorageDialog(a, host.getContext(), host, strings); }
    }

    static final class ShowSlotEditorAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final int index; private final GboardTopRowSwipeSettings.SlotText slot;
        ShowSlotEditorAction(GboardPatchesSettingsContract.FeatureHost host, int index, GboardTopRowSwipeSettings.SlotText slot) {
            this.host = host; this.index = index; this.slot = slot;
        }
        @Override public void run() {
            if (host == null || !(host.getContext() instanceof Activity activity)) return;
            Context context = host.getContext();
            try {
                List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(context);
                boolean canDelete = GboardTopRowSwipeSettings.readActions(context).size() > 1;
                GboardTopRowSwipeSlotEditorDialog.show(activity, index, slot, groups, false, editedSlot -> {
                    List<GboardTopRowSwipeSettings.SlotText> updated = new ArrayList<>(GboardTopRowSwipeSettings.readActions(context));
                    int target = findActionIndex(updated, slot.id, index);
                    if (target >= 0 && target < updated.size()) { updated.set(target, editedSlot); GboardTopRowSwipeSettings.writeActions(context, updated); }
                    else GboardTopRowSwipeSettings.writeSlot(context, index, editedSlot);
                    safeRefresh(host);
                }, canDelete ? () -> {
                    List<GboardTopRowSwipeSettings.SlotText> updated = new ArrayList<>(GboardTopRowSwipeSettings.readActions(context));
                    int target = findActionIndex(updated, slot.id, index);
                    if (target >= 0 && target < updated.size() && updated.size() > 1) {
                        updated.remove(target); GboardTopRowSwipeSettings.writeActions(context, updated); safeRefresh(host);
                    }
                } : null);
            } catch (Throwable t) { Log.w(TAG, "Failed to show Top Row Swipe slot editor", t); }
        }
    }

    static final class ShowGlobalJavaScriptEditorAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final String globalJavaScript; private final GboardTopRowSwipeStrings strings;
        ShowGlobalJavaScriptEditorAction(GboardPatchesSettingsContract.FeatureHost host, String globalJavaScript, GboardTopRowSwipeStrings strings) {
            this.host = host; this.globalJavaScript = globalJavaScript; this.strings = strings;
        }
        @Override public void run() {
            Activity a = activeActivity(host);
            if (a != null) try { showGlobalJavaScriptDialog(a, host.getContext(), host, globalJavaScript, strings); }
            catch (Throwable t) { Log.w(TAG, "Failed to show Global JavaScript editor", t); }
        }
    }

    static final class ShowJavaScriptRuntimeLimitsAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host;
        private final GboardTopRowSwipeSettings.JavaScriptRuntimeLimits javaScriptRuntimeLimits;
        private final GboardTopRowSwipeStrings strings;
        ShowJavaScriptRuntimeLimitsAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits, GboardTopRowSwipeStrings strings) {
            this.host = host; this.javaScriptRuntimeLimits = limits; this.strings = strings;
        }
        @Override public void run() {
            Activity a = activeActivity(host);
            if (a != null) try { showJavaScriptRuntimeLimitsDialog(a, host.getContext(), host, javaScriptRuntimeLimits, strings); }
            catch (Throwable t) { Log.w(TAG, "Failed to show JavaScript runtime limits editor", t); }
        }
    }

    static final class ShowJavaScriptGuideDialogAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final String title, message; private final GboardTopRowSwipeStrings strings;
        ShowJavaScriptGuideDialogAction(GboardPatchesSettingsContract.FeatureHost host, String title, String message, GboardTopRowSwipeStrings strings) {
            this.host = host; this.title = title; this.message = message; this.strings = strings;
        }
        @Override public void run() { Activity a = activeActivity(host); if (a != null) new AlertDialog.Builder(a).setTitle(title).setMessage(message).setPositiveButton(strings.closeButton, null).show(); }
    }

    static final class ShowJavaScriptExamplesDialogAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings;
        ShowJavaScriptExamplesDialogAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this.host = host; this.strings = strings; }
        @Override public void run() { Activity a = activeActivity(host); if (a != null) showJavaScriptExamplesDialog(a, host, strings); }
    }

    static final class ResetSlotsAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings;
        ResetSlotsAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this.host = host; this.strings = strings; }
        @Override public void run() { Activity a = activeActivity(host); if (a != null) showResetGroupSlotsDialog(a, host.getContext(), host, strings); }
    }

    static final class ExportSlotsAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings;
        ExportSlotsAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this.host = host; this.strings = strings; }
        @Override public void run() {
            if (host == null || host.getContext() == null) return;
            Context ctx = host.getContext();
            try {
                String json = GboardTopRowSwipeSettings.exportSettings(
                        GboardTopRowSwipeSettings.readGlobalJavaScript(ctx), GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(ctx),
                        GboardTopRowSwipeSettings.readGroups(ctx), GboardTopRowSwipeSettings.readPanelColumns(ctx),
                        GboardTopRowSwipeSettings.readSwipeGroupId(ctx), GboardTopRowSwipeSettings.readActions(ctx));
                GboardPatchesSettingsContract.createTextDocument(host, EXPORT_FILE_NAME, EXPORT_MIME_TYPE, json,
                        () -> Toast.makeText(ctx, strings.exportDoneMessage, Toast.LENGTH_SHORT).show());
            } catch (Throwable t) { Log.w(TAG, "Failed to export Top Row Swipe slots", t); }
        }
    }

    static final class ImportSlotsAction implements Runnable {
        private final GboardPatchesSettingsContract.FeatureHost host; private final GboardTopRowSwipeStrings strings;
        ImportSlotsAction(GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) { this.host = host; this.strings = strings; }
        @Override public void run() {
            if (host == null || !(host.getContext() instanceof Activity activity)) return;
            try {
                GboardPatchesSettingsContract.openTextDocument(host, IMPORT_MIME_TYPES,
                        text -> importSlotsFromText(activity, host.getContext(), host, text, strings));
            } catch (Throwable t) { Log.w(TAG, "Failed to import Top Row Swipe slots", t); }
        }
    }

    private static Activity activeActivity(GboardPatchesSettingsContract.FeatureHost host) {
        return (host != null && host.getContext() instanceof Activity a && !a.isFinishing()) ? a : null;
    }

    private static int countInGroup(List<GboardTopRowSwipeSettings.SlotText> actions, String groupId) {
        int count = 0;
        for (GboardTopRowSwipeSettings.SlotText a : actions) if (a != null && groupId.equals(a.groupId)) count++;
        return count;
    }

    private static String[] groupLabels(List<GboardTopRowSwipeSettings.ActionGroup> groups,
            List<GboardTopRowSwipeSettings.SlotText> actions, GboardTopRowSwipeStrings strings) {
        String[] labels = new String[groups.size()];
        for (int i = 0; i < groups.size(); i++) {
            GboardTopRowSwipeSettings.ActionGroup g = groups.get(i);
            labels[i] = strings.groupDisplayName(g) + " (" + countInGroup(actions, g.id) + ")";
        }
        return labels;
    }

    private static int findActionIndex(List<GboardTopRowSwipeSettings.SlotText> actions, String id, int fallback) {
        if (actions == null) return -1;
        if (id != null && !id.isEmpty()) {
            for (int i = 0; i < actions.size(); i++) if (actions.get(i) != null && id.equals(actions.get(i).id)) return i;
            return -1;
        }
        return fallback >= 0 && fallback < actions.size() ? fallback : -1;
    }

    private static void safeRefresh(GboardPatchesSettingsContract.FeatureHost host) {
        if (host != null) try { GboardPatchesSettingsContract.refresh(host); }
        catch (Throwable t) { Log.w(TAG, "Failed to refresh Top Row Swipe settings", t); }
    }

    private static void showResetGroupSlotsDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) {
        try {
            List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(context);
            List<GboardTopRowSwipeSettings.SlotText> actions = GboardTopRowSwipeSettings.readActions(context);
            if (groups.isEmpty()) return;
            String[] labels = groupLabels(groups, actions, strings);
            new AlertDialog.Builder(activity).setTitle(strings.resetPickGroupTitle)
                    .setItems(labels, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setItems", (d, which) -> {
                        if (which < 0 || which >= groups.size()) return;
                        GboardTopRowSwipeSettings.ActionGroup selected = groups.get(which);
                        boolean isDefault = GboardTopRowSwipeSettings.DEFAULT_GROUP_ID.equals(selected.id);
                        if (!isDefault && countInGroup(actions, selected.id) == 0) {
                            Toast.makeText(activity, strings.groupEmptyMessage, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        String groupName = strings.groupDisplayName(selected);
                        new AlertDialog.Builder(activity).setTitle(strings.resetConfirmTitle(groupName))
                                .setMessage(isDefault ? strings.resetConfirmDefaultMessage(groupName) : strings.resetConfirmCustomMessage(groupName))
                                .setPositiveButton(strings.resetButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setPositiveButton", (dlg, w) -> {
                                    try {
                                        GboardTopRowSwipeSettings.resetGroupSlots(context, selected.id);
                                        Toast.makeText(activity, strings.resetDoneMessage(groupName), Toast.LENGTH_SHORT).show();
                                    } catch (Throwable t) { Log.w(TAG, "Failed to reset Top Row Swipe group slots", t); }
                                    safeRefresh(host);
                                })).setNegativeButton(strings.cancelButton, null).show();
                    })).setNegativeButton(strings.cancelButton, null).show();
        } catch (Throwable t) { Log.w(TAG, "Failed to show reset group slots dialog", t); }
    }

    private static void importSlotsFromText(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host, String text, GboardTopRowSwipeStrings strings) {
        try {
            GboardTopRowSwipeSettings.ExportedSettings imported = GboardTopRowSwipeSettings.parseExportedSettings(text);
            GboardTopRowSwipeSettings.writeImportedSettings(context, imported);
            Toast.makeText(context, strings.importDoneMessage, Toast.LENGTH_SHORT).show();
            safeRefresh(host);
        } catch (IllegalArgumentException e) {
            new AlertDialog.Builder(activity).setTitle(strings.importFailedTitle).setMessage(strings.importInvalidSummary).setPositiveButton(strings.closeButton, null).show();
        } catch (Throwable t) {
            Log.w(TAG, "Failed to apply imported Top Row Swipe slots", t);
            new AlertDialog.Builder(activity).setTitle(strings.importFailedTitle).setMessage(strings.importFailedSummary).setPositiveButton(strings.closeButton, null).show();
        }
    }

    private static void showJavaScriptExamplesDialog(Activity activity, GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) {
        if (activity == null || activity.isFinishing()) return;
        LinearLayout content = paddedColumn(activity, 20, 16);
        for (JavaScriptExampleSnippet example : buildJavaScriptExamples(strings)) addJavaScriptExampleCard(activity, host, content, example, strings);
        new AlertDialog.Builder(activity).setTitle(strings.javaScriptGuideExamplesDialogTitle)
                .setView(GboardTopRowUi.wrapInScroll(activity, content)).setPositiveButton(strings.closeButton, null).show();
    }

    private static void addJavaScriptExampleCard(Activity activity, GboardPatchesSettingsContract.FeatureHost host,
            LinearLayout parent, JavaScriptExampleSnippet example, GboardTopRowSwipeStrings strings) {
        if (activity == null || parent == null || example == null) return;
        ExampleCardPalette palette = ExampleCardPalette.from(activity);
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(GboardTopRowUi.roundedBox(palette.cardBackground, palette.cardStroke, dp(activity, 1), dp(activity, 12)));
        int pad = dp(activity, 12); card.setPadding(pad, pad, pad, pad);

        TextView titleView = new TextView(activity);
        titleView.setText(example.title); titleView.setTextSize(15f); titleView.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        titleView.setTextColor(palette.titleColor);

        TextView summaryView = new TextView(activity);
        summaryView.setText(example.summary); summaryView.setTextSize(13.5f);
        summaryView.setTextColor(palette.summaryColor);
        summaryView.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 6)));

        TextView codeView = new TextView(activity);
        codeView.setText(example.code); codeView.setTextSize(12.5f);
        codeView.setTextColor(palette.codeColor);
        codeView.setTypeface(Typeface.MONOSPACE); codeView.setTextIsSelectable(true);
        codeView.setHorizontallyScrolling(true);
        codeView.setHorizontalScrollBarEnabled(true);
        HorizontalScrollView codeScrollView = new HorizontalScrollView(activity);
        codeScrollView.setHorizontalScrollBarEnabled(true);
        codeScrollView.setBackground(GboardTopRowUi.roundedBox(palette.codeBackground, palette.codeStroke, dp(activity, 1), dp(activity, 8)));
        int codePad = dp(activity, 10); codeScrollView.setPadding(codePad, codePad, codePad, codePad);
        codeScrollView.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 10)));
        codeScrollView.addView(codeView, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        Button toggleButton = buildExampleCodeToggleButton(activity, strings);
        boolean shouldCollapseCode = example.codeLineCount() > EXAMPLE_CODE_COLLAPSED_MAX_LINES;
        if (shouldCollapseCode) {
            codeView.setMaxLines(EXAMPLE_CODE_COLLAPSED_MAX_LINES);
            toggleButton.setText(strings.javaScriptGuideExamplesExpandButton);
            toggleButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", view -> {
                if (codeView.getMaxLines() > EXAMPLE_CODE_COLLAPSED_MAX_LINES) {
                    codeView.setMaxLines(EXAMPLE_CODE_COLLAPSED_MAX_LINES);
                    toggleButton.setText(strings.javaScriptGuideExamplesExpandButton);
                    return;
                }
                codeView.setMaxLines(Integer.MAX_VALUE);
                toggleButton.setText(strings.javaScriptGuideExamplesCollapseButton);
            }));
        }

        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL); actionRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView copyButton = buildExampleActionPill(activity, strings.javaScriptGuideExamplesCopyButton, false);
        copyButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); copyJavaScriptExampleToClipboard(activity, example, strings);
        }));
        actionRow.addView(copyButton, GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView applyButton = buildExampleActionPill(activity, strings.javaScriptGuideExamplesApplyButton, true);
        applyButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", view -> {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); showApplyExampleToSlotDialog(activity, host, example, strings);
        }));
        LinearLayout.LayoutParams applyParams = GboardTopRowUi.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        applyParams.setMarginStart(dp(activity, 8));
        actionRow.addView(applyButton, applyParams);

        card.addView(titleView); card.addView(summaryView); card.addView(codeScrollView);
        if (shouldCollapseCode) card.addView(toggleButton);
        card.addView(actionRow, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 10)));
        parent.addView(card, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, parent.getChildCount() > 0 ? dp(activity, 12) : 0));
    }

    private static TextView buildExampleActionPill(Activity activity, String text, boolean primary) {
        boolean night = GboardTopRowUi.isNight(activity);
        int fill = primary ? (night ? 0xFF435174 : 0xFFD3E3FD) : (night ? 0xFF2A2E34 : 0xFFFFFFFF);
        int stroke = primary ? Color.TRANSPARENT : (night ? 0x29E2E2E6 : 0x1F44474E);
        int textColor = primary ? (night ? 0xFFD6E2FF : 0xFF0842A0) : (night ? 0xFFE2E2E6 : 0xFF191C20);
        int ripple = primary ? (night ? 0x33A8C7FA : 0x220B57D0) : (night ? 0x26A8C7FA : 0x170B57D0);
        TextView pill = new TextView(activity);
        pill.setText(text); pill.setGravity(Gravity.CENTER); pill.setSingleLine(true); pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setTextColor(textColor); pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        pill.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        pill.setMinimumHeight(dp(activity, 40)); pill.setPadding(dp(activity, 10), dp(activity, 8), dp(activity, 10), dp(activity, 8));
        pill.setClickable(true);
        pill.setBackground(GboardTopRowUi.ripplePill(fill, stroke, primary ? 0 : dp(activity, 1), dp(activity, 999), ripple));
        return pill;
    }

    static void showApplyExampleToSlotDialog(Activity activity, GboardPatchesSettingsContract.FeatureHost host,
            JavaScriptExampleSnippet example, GboardTopRowSwipeStrings strings) {
        if (activity == null || activity.isFinishing() || example == null) return;
        Context context = (host != null && host.getContext() != null) ? host.getContext() : activity;
        List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(context);
        List<GboardTopRowSwipeSettings.SlotText> allActions = GboardTopRowSwipeSettings.readActions(context);
        if (groups.isEmpty() || allActions.isEmpty()) return;
        boolean night = GboardTopRowUi.isNight(activity);
        String[] selectedGroupId = { groups.get(0).id };

        LinearLayout wrapper = new LinearLayout(activity); wrapper.setOrientation(LinearLayout.VERTICAL);
        LinearLayout chipsRow = new LinearLayout(activity); chipsRow.setOrientation(LinearLayout.HORIZONTAL); chipsRow.setGravity(Gravity.CENTER_VERTICAL);
        if (groups.size() > 1) {
            HorizontalScrollView chipsScroll = GboardTopRowUi.createChipBarScroll(activity, 8, 4);
            chipsScroll.addView(chipsRow, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams cp = GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.setMarginStart(dp(activity, 24)); cp.setMarginEnd(dp(activity, 24));
            wrapper.addView(chipsScroll, cp);
        }
        LinearLayout slotsContainer = new LinearLayout(activity);
        slotsContainer.setOrientation(LinearLayout.VERTICAL);
        slotsContainer.setPadding(dp(activity, 24), dp(activity, 8), dp(activity, 24), dp(activity, 12));
        ScrollView listScroll = GboardTopRowUi.wrapInScroll(activity, slotsContainer);
        wrapper.addView(listScroll, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        AlertDialog pickerDialog = new AlertDialog.Builder(activity).setTitle(strings.javaScriptGuideExamplesApplyDialogTitle)
                .setView(wrapper).setNegativeButton(strings.cancelButton, null).create();

        Runnable[] renderHolder = new Runnable[1];
        renderHolder[0] = () -> {
            if (groups.size() > 1) {
                chipsRow.removeAllViews();
                for (int i = 0; i < groups.size(); i++) {
                    GboardTopRowSwipeSettings.ActionGroup g = groups.get(i);
                    TextView chip = GboardTopRowUi.buildFilterChip(activity,
                            strings.groupDisplayName(g) + " (" + countInGroup(allActions, g.id) + ")",
                            g.id.equals(selectedGroupId[0]), 14, 8, 13f);
                    chip.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", v -> {
                        if (!g.id.equals(selectedGroupId[0])) {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            selectedGroupId[0] = g.id; renderHolder[0].run(); listScroll.scrollTo(0, 0);
                        }
                    }));
                    LinearLayout.LayoutParams params = GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i > 0) params.setMarginStart(dp(activity, 8));
                    chipsRow.addView(chip, params);
                }
            }
            slotsContainer.removeAllViews();
            int cardBg = night ? 0xFF1D2126 : 0xFFFFFFFF, cardStroke = night ? 0x26E2E2E6 : 0x1F44474E;
            int titleColor = night ? 0xFFE2E2E6 : 0xFF191C20, subColor = night ? 0xFFC4C6D0 : 0xFF44474E, ripple = night ? 0x26A8C7FA : 0x170B57D0;
            boolean hasAdd = allActions.size() < GboardTopRowSwipeSettings.MAX_ACTION_COUNT;
            if (hasAdd) {
                String targetGroupName = strings.groupDisplayNameById(groups, selectedGroupId[0]);
                LinearLayout addRow = buildActionOptionRow(activity, "+ " + strings.javaScriptGuideExamplesAddNewTitle,
                        String.format(strings.javaScriptGuideExamplesAddNewSummaryFormat, targetGroupName),
                        night ? 0xFF28354E : 0xFFE8F0FE, night ? 0xFF4D6B99 : 0xFF8AB4F8, night ? 0xFFD6E2FF : 0xFF132A56, subColor, ripple);
                addRow.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions add example action", v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    GboardTopRowSwipeSettings.writeActions(context, addExampleAsNewAction(
                            GboardTopRowSwipeSettings.readActions(context), selectedGroupId[0], example.title, example.code));
                    safeRefresh(host);
                    Toast.makeText(activity, String.format(strings.javaScriptGuideExamplesAddedFormat, example.title, targetGroupName), Toast.LENGTH_SHORT).show();
                    pickerDialog.dismiss();
                }));
                slotsContainer.addView(addRow, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            int localIndex = 0;
            for (int i = 0; i < allActions.size(); i++) {
                GboardTopRowSwipeSettings.SlotText action = allActions.get(i);
                if (action == null || !selectedGroupId[0].equals(action.groupId)) continue;
                String slotTitle = strings.actionRowTitle(localIndex, action.displayText, i);
                LinearLayout row = buildActionOptionRow(activity, slotTitle, strings.slotSummary(action).replace('\n', ' '), cardBg, cardStroke, titleColor, subColor, ripple);
                row.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    new AlertDialog.Builder(activity).setTitle(strings.javaScriptGuideExamplesApplyConfirmTitle)
                            .setMessage(String.format(strings.javaScriptGuideExamplesApplyConfirmMessageFormat, example.title, slotTitle))
                            .setPositiveButton(strings.saveButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setPositiveButton", (dlg, w) -> {
                                GboardTopRowSwipeSettings.writeActions(context, applyExampleToAction(
                                        GboardTopRowSwipeSettings.readActions(context), action.id, example.title, example.code));
                                safeRefresh(host);
                                Toast.makeText(activity, String.format(strings.javaScriptGuideExamplesAppliedFormat, example.title, slotTitle), Toast.LENGTH_SHORT).show();
                                pickerDialog.dismiss();
                            })).setNegativeButton(strings.cancelButton, null).show();
                }));
                slotsContainer.addView(row, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, (localIndex > 0 || hasAdd) ? dp(activity, 8) : 0));
                localIndex++;
            }
            if (localIndex == 0 && !hasAdd) {
                TextView empty = new TextView(activity);
                empty.setText(strings.groupEmptyMessage); empty.setTextColor(subColor); empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f); empty.setGravity(Gravity.CENTER);
                empty.setPadding(dp(activity, 12), dp(activity, 24), dp(activity, 12), dp(activity, 24));
                slotsContainer.addView(empty, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        };
        renderHolder[0].run();
        pickerDialog.show();
    }

    private static LinearLayout buildActionOptionRow(Activity activity, String title, String summary, int bg, int stroke, int titleColor, int subColor, int ripple) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL); row.setPadding(dp(activity, 14), dp(activity, 12), dp(activity, 14), dp(activity, 12));
        row.setClickable(true); row.setBackground(GboardTopRowUi.ripplePill(bg, stroke, dp(activity, 1), dp(activity, 14), ripple));
        TextView t = new TextView(activity);
        t.setText(title); t.setTextColor(titleColor); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); t.setSingleLine(true); t.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(t);
        TextView s = new TextView(activity);
        s.setText(summary); s.setTextColor(subColor); s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); s.setMaxLines(2); s.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(s, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 3)));
        return row;
    }

    static List<GboardTopRowSwipeSettings.SlotText> applyExampleToAction(
            List<GboardTopRowSwipeSettings.SlotText> actions, String targetActionId, String exampleTitle, String exampleCode) {
        if (actions == null || actions.isEmpty()) return actions;
        String safeTitle = (exampleTitle != null && !exampleTitle.trim().isEmpty()) ? exampleTitle.trim() : "JS";
        String safeCode = exampleCode != null ? exampleCode : "";
        List<GboardTopRowSwipeSettings.SlotText> updated = new ArrayList<>(actions.size());
        for (GboardTopRowSwipeSettings.SlotText item : actions) {
            if (item != null && targetActionId != null && targetActionId.equals(item.id)) {
                updated.add(new GboardTopRowSwipeSettings.SlotText(item.id, item.groupId, safeTitle, safeTitle, true, safeCode,
                        item.timeoutMs > 0 ? item.timeoutMs : GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS,
                        item.autoUseAllInput, item.showInToolbar, item.toolbarIcon, item.toolbarLabel));
            } else updated.add(item);
        }
        return updated;
    }

    static List<GboardTopRowSwipeSettings.SlotText> addExampleAsNewAction(
            List<GboardTopRowSwipeSettings.SlotText> actions, String targetGroupId, String exampleTitle, String exampleCode) {
        List<GboardTopRowSwipeSettings.SlotText> updated = actions != null ? new ArrayList<>(actions) : new ArrayList<>();
        if (updated.size() >= GboardTopRowSwipeSettings.MAX_ACTION_COUNT) return updated;
        String safeGroup = (targetGroupId != null && !targetGroupId.trim().isEmpty()) ? targetGroupId.trim() : GboardTopRowSwipeSettings.DEFAULT_GROUP_ID;
        String safeTitle = (exampleTitle != null && !exampleTitle.trim().isEmpty()) ? exampleTitle.trim() : "JS";
        updated.add(new GboardTopRowSwipeSettings.SlotText(GboardTopRowSwipeSettings.nextActionId(updated),
                safeGroup, safeTitle, safeTitle, true, exampleCode != null ? exampleCode : "", GboardTopRowSwipeSettings.DEFAULT_TIMEOUT_MS, false));
        return updated;
    }

    private static Button buildExampleCodeToggleButton(Activity activity, GboardTopRowSwipeStrings strings) {
        Button b = new Button(activity); b.setAllCaps(false);
        b.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 8)));
        return b;
    }

    private static void copyJavaScriptExampleToClipboard(Activity activity, JavaScriptExampleSnippet example, GboardTopRowSwipeStrings strings) {
        if (activity == null || example == null || strings == null) return;
        android.content.ClipboardManager clipboardManager = activity.getSystemService(android.content.ClipboardManager.class);
        if (clipboardManager == null) { Toast.makeText(activity, strings.javaScriptGuideExamplesClipboardUnavailable, Toast.LENGTH_SHORT).show(); return; }
        clipboardManager.setPrimaryClip(ClipData.newPlainText(example.title, example.code));
        Toast.makeText(activity, String.format(strings.javaScriptGuideExamplesCopiedFormat, example.title), Toast.LENGTH_SHORT).show();
    }

    static List<JavaScriptExampleSnippet> buildJavaScriptExamples(GboardTopRowSwipeStrings strings) {
        return Arrays.asList(
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_BASICS, strings.javaScriptExampleHelloWorldTitle, strings.javaScriptExampleHelloWorldSummary, "return \"Hello World!\";"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_BASICS, strings.javaScriptExampleReturnInputTitle, strings.javaScriptExampleReturnInputSummary, "return input;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_NETWORK, strings.javaScriptExampleIpTitle, strings.javaScriptExampleIpSummary, "const response = JSON.parse(httpGet(\"https://api.ipify.org?format=json\"));\nreturn response.ip || \"\";"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_NETWORK, strings.javaScriptExampleOpenAiTitle, strings.javaScriptExampleOpenAiSummary,
                        "const apiKey = \"REPLACE_WITH_OPENAI_API_KEY\";\nif (apiKey === \"REPLACE_WITH_OPENAI_API_KEY\") {\n  throw new Error(\"Set your OpenAI API key first.\");\n}\n\nconst prompt = input && input.trim()\n  ? \"Rewrite this more clearly:\\n\\n\" + input.trim()\n  : \"Say hello from OpenAI.\";\n\nconst response = JSON.parse(httpRequest({\n  method: \"POST\",\n  url: \"https://api.openai.com/v1/responses\",\n  headers: {\n    \"Content-Type\": \"application/json\",\n    \"Authorization\": \"Bearer \" + apiKey\n  },\n  body: JSON.stringify({\n    model: \"gpt-5.5\",\n    input: prompt\n  })\n}));\n\nif (response.output_text) {\n  return response.output_text;\n}\nconst first = response.output && response.output[0];\nconst content = first && first.content && first.content[0];\nreturn content && content.text ? content.text : \"\";"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_UTILS, strings.javaScriptExampleTimestampTitle, strings.javaScriptExampleTimestampSummary, "return String(Date.now());"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_NETWORK, strings.javaScriptExampleUkTimeTitle, strings.javaScriptExampleUkTimeSummary,
                        "const response = JSON.parse(\n  httpGet(\"https://timeapi.io/api/Time/current/zone?timeZone=Europe/London\")\n);\nconst date = response.date || \"\";\nconst time = response.time || \"\";\nreturn date && time ? (date + \" \" + time) : \"\";"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_UTILS, strings.javaScriptExampleUnitConvertTitle, strings.javaScriptExampleUnitConvertSummary,
                        "function truncate(value, decimals) {\n  const factor = Math.pow(10, decimals);\n  return (value < 0 ? Math.ceil(value * factor) : Math.floor(value * factor)) / factor;\n}\n\nconst text = input ? input.trim() : \"\";\nlet match = text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*(lbs?)$/i);\nif (match) {\n  const pounds = Number(match[1]);\n  const kg = truncate(pounds * 0.45359237, 2);\n  return kg.toFixed(2) + \"kg\";\n}\n\nmatch = text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*(kgs?)$/i);\nif (match) {\n  const kilograms = Number(match[1]);\n  const lbs = truncate(kilograms / 0.45359237, 2);\n  return lbs.toFixed(2) + \"lbs\";\n}\n\nmatch = text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*°?\\s*F$/i);\nif (match) {\n  const fahrenheit = Number(match[1]);\n  const celsius = truncate(((fahrenheit - 32) * 5) / 9, 1);\n  return celsius.toFixed(1) + \"C\";\n}\n\nmatch = text.match(/^(-?\\d+(?:\\.\\d+)?)\\s*°?\\s*C$/i);\nif (match) {\n  const celsius = Number(match[1]);\n  const fahrenheit = truncate((celsius * 9) / 5 + 32, 1);\n  return fahrenheit.toFixed(1) + \"F\";\n}\n\nreturn text;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, strings.javaScriptExampleCleanClipboardTitle, strings.javaScriptExampleCleanClipboardSummary, "const clip = getClipboard();\nreturn clip ? clip.replace(/\\s+/g, \" \").trim() : \"\";"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, strings.javaScriptExampleCopyUpperTitle, strings.javaScriptExampleCopyUpperSummary, "const text = input ? input.trim() : \"\";\nif (!text) {\n  return null;\n}\nsetClipboard(text.toUpperCase());\nreturn null;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, strings.javaScriptExampleSmartBracketsTitle, strings.javaScriptExampleSmartBracketsSummary, "if (input) {\n  return \"(\" + input + \")\";\n}\ncommitText(\"()\");\nmoveCursor(-1);\nreturn null;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, strings.javaScriptExampleTextExpanderTitle, strings.javaScriptExampleTextExpanderSummary, "const dict = {\n  btw: \"by the way\",\n  omw: \"on my way\",\n  shrug: \"¯\\\\_(ツ)_/¯\"\n};\nconst before = getTextBeforeCursor(16);\nconst match = before.match(/([a-zA-Z]+)$/);\nif (!match) return null;\nconst expanded = dict[match[1].toLowerCase()];\nif (!expanded) return null;\ndeleteBeforeCursor(match[1].length);\nreturn expanded;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, strings.javaScriptExampleCounterTitle, strings.javaScriptExampleCounterSummary, "const next = Number(storage.get(\"counter\") || \"0\") + 1;\nstorage.set(\"counter\", String(next));\nreturn \"#\" + next;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, strings.javaScriptExampleScratchpadTitle, strings.javaScriptExampleScratchpadSummary, "const key = \"scratchpad\";\nif (input && input.trim()) {\n  storage.set(key, input.trim());\n  return null;\n}\nreturn storage.get(key) || \"\";"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_HOST_APIS, "Interactive Study / AI Prompt", "Chain radio (showSingleChoice) and checkbox (showMultiChoice) pop-ups to build a custom prompt.",
                        "const topic = (typeof input === \"string\" && input.trim()) ? input.trim() : \"the topic\";\nconst style = showSingleChoice(\"1. Choose Output Style:\", [\n  \"Concise exam summary\",\n  \"Detailed step-by-step explanation\",\n  \"Handwritten study notes layout\"\n]);\nif (!style) return null;\nconst extras = showMultiChoice(\"2. Include Extras:\", [\n  \"Key definitions box\",\n  \"Real-world examples\",\n  \"5 self-test Q&As\"\n]);\nif (!extras) return null;\nconst extraText = extras.length > 0 ? \"\\nInclude: \" + extras.join(\", \") + \".\" : \"\";\nreturn \"Create a \" + style + \" about \" + topic + \".\" + extraText;"),
                new JavaScriptExampleSnippet(GboardTopRowExamplesFeature.CATEGORY_NETWORK, strings.javaScriptExampleWebhookPostTitle, strings.javaScriptExampleWebhookPostSummary, "const text = (input && input.trim()) || getClipboard().trim();\nif (!text) {\n  throw new Error(\"No input or clipboard text.\");\n}\nhttpPost(\n  \"https://httpbin.org/post\",\n  JSON.stringify({ text: text, sentAt: Date.now() })\n);\nreturn null;")
        );
    }

    static final class JavaScriptExampleSnippet {
        final String category, title, summary, code;
        JavaScriptExampleSnippet(String category, String title, String summary, String code) {
            this.category = category != null ? category : GboardTopRowExamplesFeature.CATEGORY_BASICS;
            this.title = title != null ? title : ""; this.summary = summary != null ? summary : ""; this.code = code != null ? code : "";
        }
        int codeLineCount() {
            if (code.isEmpty()) return 0;
            int count = 1;
            for (int i = 0; i < code.length(); i++) if (code.charAt(i) == '\n') count++;
            return count;
        }
    }

    private static void showGlobalJavaScriptDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host,
            String initialValue, GboardTopRowSwipeStrings strings) {
        EditText input = new EditText(activity);
        input.setHint(strings.globalJavaScriptHint); input.setSingleLine(false); input.setMinLines(8); input.setMaxLines(16);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setTypeface(Typeface.SANS_SERIF); input.setHorizontallyScrolling(true);
        input.setHorizontalScrollBarEnabled(true); input.setVerticalScrollBarEnabled(true);
        input.setText(initialValue != null ? initialValue : ""); input.setSelectAllOnFocus(false);
        input.setSelection(input.getText().length()); input.setTextIsSelectable(true);
        KeyListener editableKeyListener = input.getKeyListener(); int editableInputType = input.getInputType();
        TextView lockButton = GboardTopRowUi.buildEditorLockButton(activity);
        boolean[] locked = { true };
        input.setOnFocusChangeListener((v, hasFocus) -> { if (hasFocus && !locked[0]) showSoftInputForEditor(input, false); });
        input.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", v -> { if (!locked[0]) showSoftInputForEditor(input, false); }));
        Runnable applyLock = () -> applyEditorLockedState(input, editableKeyListener, editableInputType, locked[0], lockButton, strings);
        lockButton.setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", v -> { locked[0] = !locked[0]; applyLock.run(); }));
        applyLock.run();

        LinearLayout toolbar = new LinearLayout(activity); toolbar.setOrientation(LinearLayout.HORIZONTAL); toolbar.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        toolbar.addView(lockButton, GboardTopRowUi.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout content = new LinearLayout(activity); content.setOrientation(LinearLayout.VERTICAL);
        content.addView(toolbar, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        content.addView(input, GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(activity, 8)));

        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(strings.globalJavaScriptTitle)
                .setView(GboardTopRowUi.wrapInScroll(activity, content)).setPositiveButton(strings.saveButton, null)
                .setNegativeButton(strings.cancelButton, null).setNeutralButton(strings.clearButton, null).create();
        dialog.setOnShowListener(GboardTopRowSwipeUiSafety.show("GboardTopRowSwipeSlotActions setOnShowListener", ignored -> {
            if (dialog.getWindow() != null) dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", view -> {
                GboardTopRowSwipeSettings.writeGlobalJavaScript(context, input.getText() != null ? input.getText().toString() : "");
                safeRefresh(host); dialog.dismiss();
            }));
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", view -> {
                input.setText(""); if (input.getText() != null) input.setSelection(0);
            }));
        }));
        dialog.show();
    }

    private static void showJavaScriptRuntimeLimitsDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits initialLimits, GboardTopRowSwipeStrings strings) {
        GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits = initialLimits != null ? initialLimits : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
        LinearLayout content = new LinearLayout(activity); content.setOrientation(LinearLayout.VERTICAL);
        int dialogHorizontalPadding = dp(activity, 20);
        int dialogVerticalPadding = dp(activity, 16);
        content.setPadding(dialogHorizontalPadding, dialogVerticalPadding, dialogHorizontalPadding, dialogVerticalPadding);

        EditText respInput = buildNumberInput(activity, Integer.toString(limits.responseBodyLimitBytes / 1024), strings.javaScriptRuntimeResponseBodyLimitHint);
        EditText timeoutInput = buildNumberInput(activity, Integer.toString(limits.timeoutMaxMs), strings.javaScriptRuntimeTimeoutMaxHint);
        EditText memInput = buildNumberInput(activity, Integer.toString(limits.memoryLimitBytes / (1024 * 1024)), strings.javaScriptRuntimeMemoryLimitHint);
        EditText stackInput = buildNumberInput(activity, Integer.toString(limits.maxStackBytes / 1024), strings.javaScriptRuntimeMaxStackHint);
        EditText storageInput = buildNumberInput(activity, Integer.toString(limits.storageLimitBytes / 1024), strings.javaScriptRuntimeStorageLimitHint);
        addLabeledField(content, activity, strings.javaScriptRuntimeResponseBodyLimitLabel, respInput);
        addLabeledField(content, activity, strings.javaScriptRuntimeTimeoutMaxLabel, timeoutInput);
        addLabeledField(content, activity, strings.javaScriptRuntimeMemoryLimitLabel, memInput);
        addLabeledField(content, activity, strings.javaScriptRuntimeMaxStackLabel, stackInput);
        addLabeledField(content, activity, strings.javaScriptRuntimeStorageLimitLabel, storageInput);

        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(strings.javaScriptRuntimeLimitsDialogTitle)
                .setView(GboardTopRowUi.wrapInScroll(activity, content)).setPositiveButton(strings.saveButton, null)
                .setNegativeButton(strings.cancelButton, null).create();
        dialog.setOnShowListener(GboardTopRowSwipeUiSafety.show("GboardTopRowSwipeSlotActions setOnShowListener", ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions setOnClickListener", view -> {
                    try {
                        GboardTopRowSwipeSettings.writeJavaScriptRuntimeLimits(context, new GboardTopRowSwipeSettings.JavaScriptRuntimeLimits(
                                multiplySaturating(parsePositiveInt(respInput), 1024L), parsePositiveInt(timeoutInput),
                                multiplySaturating(parsePositiveInt(memInput), 1024L * 1024L),
                                multiplySaturating(parsePositiveInt(stackInput), 1024L), multiplySaturating(parsePositiveInt(storageInput), 1024L)));
                        safeRefresh(host); dialog.dismiss();
                    } catch (IllegalArgumentException e) { Toast.makeText(activity, strings.javaScriptRuntimeDialogError, Toast.LENGTH_SHORT).show(); }
                }))));
        dialog.show();
    }

    private static void showManageGroupsDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) {
        List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(context);
        List<GboardTopRowSwipeSettings.SlotText> actions = GboardTopRowSwipeSettings.readActions(context);
        AlertDialog.Builder b = new AlertDialog.Builder(activity).setTitle(strings.manageGroupsTitle)
                .setItems(groupLabels(groups, actions, strings), GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setItems", (d, which) -> {
                    if (which >= 0 && which < groups.size()) showEditGroupDialog(activity, context, host, strings, groups.get(which));
                })).setNegativeButton(strings.closeButton, null);
        if (groups.size() < GboardTopRowSwipeSettings.MAX_GROUP_COUNT) {
            b.setPositiveButton(strings.groupAddButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setPositiveButton", (d, w) -> showAddGroupDialogWithCallback(activity, context, host, strings, null)));
        }
        if (groups.size() > 1) {
            b.setNeutralButton(strings.groupReorderButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setNeutralButton", (d, w) -> showReorderGroupsDialog(activity, context, host, strings)));
        }
        b.show();
    }

    interface GroupCreatedCallback { void onCreated(String newGroupId); }

    static void showAddGroupDialogWithCallback(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeStrings strings, GroupCreatedCallback createdCallback) {
        showGroupNameDialog(activity, strings.groupAddButton, strings.groupNameHint, "", strings, null, name -> {
            if (name.isEmpty()) return;
            List<GboardTopRowSwipeSettings.ActionGroup> updated = new ArrayList<>(GboardTopRowSwipeSettings.readGroups(context));
            if (updated.size() < GboardTopRowSwipeSettings.MAX_GROUP_COUNT) {
                String newId = GboardTopRowSwipeSettings.nextGroupId(updated);
                updated.add(new GboardTopRowSwipeSettings.ActionGroup(newId, name));
                GboardTopRowSwipeSettings.writeGroups(context, updated);
                if (createdCallback != null) createdCallback.onCreated(newId);
                safeRefresh(host);
            }
        });
    }

    private static void showEditGroupDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeStrings strings, GboardTopRowSwipeSettings.ActionGroup group) {
        boolean isDefault = GboardTopRowSwipeSettings.DEFAULT_GROUP_ID.equals(group.id);
        Runnable deleteHandler = isDefault ? null : () -> {
            List<GboardTopRowSwipeSettings.ActionGroup> updated = new ArrayList<>();
            for (GboardTopRowSwipeSettings.ActionGroup g : GboardTopRowSwipeSettings.readGroups(context)) if (!group.id.equals(g.id)) updated.add(g);
            GboardTopRowSwipeSettings.writeGroups(context, updated); safeRefresh(host);
        };
        showGroupNameDialog(activity, strings.groupRenameTitle, strings.groupNameHint, strings.groupDisplayName(group), strings, deleteHandler, name -> {
            if (!isDefault && name.isEmpty()) return;
            List<GboardTopRowSwipeSettings.ActionGroup> updated = new ArrayList<>(GboardTopRowSwipeSettings.readGroups(context));
            for (int i = 0; i < updated.size(); i++) if (group.id.equals(updated.get(i).id)) { updated.set(i, new GboardTopRowSwipeSettings.ActionGroup(group.id, name)); break; }
            GboardTopRowSwipeSettings.writeGroups(context, updated); safeRefresh(host);
        });
    }

    private interface NameConsumer { void accept(String trimmedName); }
    private static void showGroupNameDialog(Activity activity, String title, String hint, String initial, GboardTopRowSwipeStrings strings,
            Runnable neutralAction, NameConsumer onSave) {
        EditText input = new EditText(activity); input.setSingleLine(true); input.setHint(hint);
        input.setText(initial); input.setSelection(input.getText().length());
        LinearLayout container = paddedColumn(activity, 20, 12);
        container.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), 0);
        container.addView(input);
        AlertDialog.Builder b = new AlertDialog.Builder(activity).setTitle(title).setView(container)
                .setPositiveButton(strings.saveButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setPositiveButton",
                        (d, w) -> onSave.accept(input.getText() != null ? input.getText().toString().trim() : "")))
                .setNegativeButton(strings.cancelButton, null);
        if (neutralAction != null) b.setNeutralButton(strings.groupDeleteButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setNeutralButton", (d, w) -> neutralAction.run()));
        b.show();
    }

    private static void showReorderGroupsDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) {
        List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(context);
        Map<String, GboardTopRowSwipeSettings.ActionGroup> byId = new LinkedHashMap<>();
        List<GboardTopRowSwipeReorderDialog.Item> items = new ArrayList<>(groups.size());
        for (GboardTopRowSwipeSettings.ActionGroup g : groups) { byId.put(g.id, g); items.add(new GboardTopRowSwipeReorderDialog.Item(g.id, strings.groupDisplayName(g), "")); }
        GboardTopRowSwipeReorderDialog.show(activity, strings.groupReorderButton, strings.groupReorderMessage, strings.saveButton, strings.cancelButton, items, ids -> {
            List<GboardTopRowSwipeSettings.ActionGroup> reordered = new ArrayList<>();
            for (String id : ids) if (byId.containsKey(id)) reordered.add(byId.get(id));
            if (!reordered.isEmpty()) { GboardTopRowSwipeSettings.writeGroups(context, reordered); safeRefresh(host); }
        });
    }

    private static void showJavaScriptStorageDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings) {
        Map<String, String> entries = GboardTopRowSwipeStorage.parseJson(GboardTopRowSwipeSettings.readJavaScriptStorageJson(context));
        int limitBytes = GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(context).storageLimitBytes;
        String header = strings.javaScriptStorageSummary(entries.size(), GboardTopRowSwipeStorage.measureUsedBytes(entries), limitBytes);
        if (entries.isEmpty()) {
            new AlertDialog.Builder(activity).setTitle(strings.javaScriptStorageTitle).setMessage(header + "\n\n" + strings.javaScriptStorageEmpty)
                    .setPositiveButton(strings.closeButton, null).show();
            return;
        }
        List<String> keys = new ArrayList<>(entries.keySet());
        String[] labels = new String[keys.size()];
        for (int i = 0; i < keys.size(); i++) {
            String v = entries.get(keys.get(i));
            labels[i] = keys.get(i) + " = " + ((v != null && v.length() > 48) ? v.substring(0, 45) + "..." : (v != null ? v : "")).replace('\n', ' ');
        }
        new AlertDialog.Builder(activity).setTitle(strings.javaScriptStorageTitle + " (" + header + ")")
                .setItems(labels, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions storage item", (d, which) -> {
                    if (which >= 0 && which < keys.size()) showJavaScriptStorageEntryDialog(activity, context, host, strings, keys.get(which), entries.get(keys.get(which)));
                }))
                .setNeutralButton(strings.javaScriptStorageClearAll, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions setNeutralButton", (d, w) -> {
                    GboardTopRowSwipeSettings.clearJavaScriptStorage(context); Toast.makeText(activity, strings.javaScriptStorageCleared, Toast.LENGTH_SHORT).show(); safeRefresh(host);
                })).setPositiveButton(strings.closeButton, null).show();
    }

    private static void showJavaScriptStorageEntryDialog(Activity activity, Context context, GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeStrings strings, String originalKey, String originalValue) {
        LinearLayout content = paddedColumn(activity, 20, 16);
        EditText keyInput = new EditText(activity); keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        keyInput.setSingleLine(true); keyInput.setText(originalKey != null ? originalKey : "");
        EditText valueInput = new EditText(activity); valueInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        valueInput.setSingleLine(false); valueInput.setMinLines(3); valueInput.setMaxLines(10); valueInput.setGravity(Gravity.TOP | Gravity.START);
        valueInput.setText(originalValue != null ? originalValue : "");
        addLabeledField(content, activity, strings.javaScriptStorageKeyLabel, keyInput);
        addLabeledField(content, activity, strings.javaScriptStorageValueLabel, valueInput);

        AlertDialog dialog = new AlertDialog.Builder(activity).setTitle(strings.javaScriptStorageEditTitle)
                .setView(GboardTopRowUi.wrapInScroll(activity, content))
                .setNeutralButton(strings.javaScriptStorageDeleteEntry, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions storage delete", (d, w) -> {
                    LinkedHashMap<String, String> latest = GboardTopRowSwipeStorage.parseJson(GboardTopRowSwipeSettings.readJavaScriptStorageJson(context));
                    latest.remove(originalKey); GboardTopRowSwipeSettings.writeJavaScriptStorageJson(context, GboardTopRowSwipeStorage.serializeJson(latest));
                    safeRefresh(host); showJavaScriptStorageDialog(activity, context, host, strings);
                }))
                .setNegativeButton(strings.cancelButton, GboardTopRowSwipeUiSafety.dialogClick("GboardTopRowSwipeSlotActions storage cancel",
                        (d, w) -> showJavaScriptStorageDialog(activity, context, host, strings)))
                .setPositiveButton(strings.saveButton, null).create();
        dialog.setOnShowListener(GboardTopRowSwipeUiSafety.show("GboardTopRowSwipeSlotActions storage show",
                ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(GboardTopRowSwipeUiSafety.click("GboardTopRowSwipeSlotActions storage save", view -> {
                    LinkedHashMap<String, String> latest = GboardTopRowSwipeStorage.parseJson(GboardTopRowSwipeSettings.readJavaScriptStorageJson(context));
                    GboardTopRowSwipeStorage.EditResult res = GboardTopRowSwipeStorage.editEntry(latest, originalKey,
                            keyInput.getText().toString(), valueInput.getText().toString(), GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(context).storageLimitBytes);
                    if (res != GboardTopRowSwipeStorage.EditResult.SAVED) {
                        String err = res == GboardTopRowSwipeStorage.EditResult.DUPLICATE_KEY ? strings.javaScriptStorageKeyExists
                                : (res == GboardTopRowSwipeStorage.EditResult.OVER_LIMIT ? strings.javaScriptStorageLimitError : strings.javaScriptStorageKeyError);
                        Toast.makeText(activity, err, Toast.LENGTH_SHORT).show(); return;
                    }
                    GboardTopRowSwipeSettings.writeJavaScriptStorageJson(context, GboardTopRowSwipeStorage.serializeJson(latest));
                    safeRefresh(host); dialog.dismiss(); showJavaScriptStorageDialog(activity, context, host, strings);
                }))));
        GboardTopRowSwipeUiSafety.run("GboardTopRowSwipeSlotActions storage open", dialog::show);
    }

    private static LinearLayout paddedColumn(Activity activity, int hDp, int vDp) {
        LinearLayout c = new LinearLayout(activity); c.setOrientation(LinearLayout.VERTICAL);
        int h = dp(activity, hDp), v = dp(activity, vDp); c.setPadding(h, v, h, v); return c;
    }

    private static EditText buildNumberInput(Context ctx, String val, String hint) {
        EditText i = new EditText(ctx); i.setInputType(InputType.TYPE_CLASS_NUMBER);
        i.setText(val != null ? val : ""); i.setHint(hint); i.setSingleLine(true); return i;
    }

    private static int multiplySaturating(int value, long multiplier) {
        long p = (long) value * multiplier;
        return p >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (p <= Integer.MIN_VALUE ? Integer.MIN_VALUE : (int) p);
    }

    private static void addLabeledField(LinearLayout content, Context context, String labelText, EditText input) {
        TextView label = new TextView(context); label.setText(labelText); label.setTextSize(14f);
        if (content.getChildCount() > 0) label.setLayoutParams(GboardTopRowUi.lpTop(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, dp(context, 12)));
        content.addView(label); content.addView(input, GboardTopRowUi.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static void applyEditorLockedState(EditText input, KeyListener editableKeyListener, int editableInputType,
            boolean locked, TextView lockButton, GboardTopRowSwipeStrings strings) {
        if (input == null || lockButton == null || strings == null) return;
        input.setFocusable(true); input.setFocusableInTouchMode(true); input.setClickable(true); input.setLongClickable(true);
        if (locked) {
            input.setKeyListener(null); input.setCursorVisible(false); input.setShowSoftInputOnFocus(false);
            GboardTopRowUi.hideSoftInput(input); input.clearFocus();
            lockButton.setText("\uD83D\uDD12 " + strings.editorLockedState);
            return;
        }
        input.setKeyListener(editableKeyListener); input.setInputType(editableInputType);
        input.setCursorVisible(true); input.setShowSoftInputOnFocus(true);
        lockButton.setText("\uD83D\uDD13 " + strings.editorUnlockedState);
        showSoftInputForEditor(input, true);
    }

    private static void showSoftInputForEditor(EditText input, boolean moveCursorToEnd) { GboardTopRowUi.requestSoftInput(input, moveCursorToEnd); }

    static final class ExampleCardPalette {
        final int cardBackground, cardStroke, titleColor, summaryColor, codeBackground, codeStroke, codeColor;
        private ExampleCardPalette(int cardBg, int cardStroke, int titleColor, int summaryColor, int codeBg, int codeStroke, int codeColor) {
            this.cardBackground = cardBg; this.cardStroke = cardStroke; this.titleColor = titleColor;
            this.summaryColor = summaryColor; this.codeBackground = codeBg; this.codeStroke = codeStroke; this.codeColor = codeColor;
        }
        static ExampleCardPalette from(Context context) { return forNightMode(GboardTopRowUi.isNight(context)); }
        static ExampleCardPalette forNightMode(boolean night) {
            return night ? new ExampleCardPalette(0xFF25282E, 0xFF393E46, 0xFFF5F7FA, 0xFFB8C0CC, 0xFF191C20, 0xFF393E46, 0xFFE6EDF3)
                    : new ExampleCardPalette(0xFFF1F3F4, 0xFFDADCE0, 0xFF202124, 0xFF5F6368, 0xFFFFFFFF, 0xFFDADCE0, 0xFF1F2328);
        }
    }

    private static int dp(Context context, int value) { return GboardTopRowUi.dp(context, value); }

    private static int parsePositiveInt(EditText input) {
        if (input == null || input.getText() == null) throw new IllegalArgumentException("Missing numeric input");
        String raw = input.getText().toString().trim();
        if (raw.isEmpty()) throw new IllegalArgumentException("Blank numeric input");
        try {
            int parsed = Integer.parseInt(raw);
            if (parsed <= 0) throw new IllegalArgumentException("Non-positive numeric input");
            return parsed;
        } catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid numeric input", e); }
    }
}
