package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSlotActions.*;

final class GboardTopRowSwipeSlotRows {
    private static final String PREVIEW_IMAGE_TOOLBAR_PANEL = "settings-previews/keyboard/gboard_top_row_toolbar_panel_preview.png";
    private static final GboardTopRowSwipeStrings DEFAULT_STRINGS = GboardTopRowSwipeStrings.from(null);
    private GboardTopRowSwipeSlotRows() {}

    static List<GboardPatchesSettingsContract.Row> buildGeneralRows(Context context,
            GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings,
            boolean enabled, List<GboardTopRowSwipeSettings.ActionGroup> groups,
            List<GboardTopRowSwipeSettings.SlotText> slots, GboardTopRowSwipeActionsFeature actionsFeature) {
        int actionCount = slots != null ? slots.size() : 0;
        int groupCount = groups != null && !groups.isEmpty() ? groups.size() : 1;
        GboardTopRowSwipeActionsFeature targetFeature = actionsFeature != null
                ? actionsFeature : new GboardTopRowSwipeActionsFeature(host != null ? host.getContext() : null);
        return Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(strings.enabledTitle, strings.enabledSummary, true, enabled,
                        value -> GboardTopRowSwipeSettings.writeEnabled(context, value)),
                new GboardPatchesSettingsContract.NavigationRow(strings.manageActionsTitle,
                        strings.manageActionsSummary(actionCount, groupCount), Integer.toString(actionCount), enabled,
                        () -> GboardPatchesSettingsContract.openFeature(host, targetFeature)));
    }

    static List<GboardPatchesSettingsContract.Row> buildFloatingPanelRows(Context context,
            GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings,
            boolean enabled, boolean toolbarPanelEnabled, boolean panelAutoClose, int panelColumns) {
        GboardPatchesSettingsContract.PreviewSpec preview = new GboardPatchesSettingsContract.PreviewSpec(
                strings.toolbarPanelTitle, "", new GboardPatchesSettingsContract.PreviewImage(PREVIEW_IMAGE_TOOLBAR_PANEL, ""));
        return Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(strings.toolbarPanelTitle, strings.toolbarPanelSummary, enabled,
                        toolbarPanelEnabled, value -> GboardTopRowSwipeSettings.writeToolbarPanelEnabled(context, value), preview)
                        .setRestartRequired(GboardTopRowSwipeSettings.PREF_KEY_TOP_ROW_SWIPE_TOOLBAR_PANEL_ENABLED),
                new GboardPatchesSettingsContract.ToggleRow(strings.panelAutoCloseTitle, strings.panelAutoCloseSummary,
                        enabled && toolbarPanelEnabled, panelAutoClose,
                        value -> GboardTopRowSwipeSettings.writePanelAutoClose(context, value)),
                new GboardPatchesSettingsContract.SelectorRow(strings.panelColumnsTitle, strings.panelColumnsSummary,
                        strings.panelColumnsOption(panelColumns), enabled && toolbarPanelEnabled,
                        new ShowPanelColumnsSelectorAction(host, panelColumns, strings)));
    }

    static List<GboardPatchesSettingsContract.Row> buildTopRowSwipeRows(Context context,
            GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings, boolean enabled,
            boolean swipeGestureEnabled, String swipeGroupId, List<GboardTopRowSwipeSettings.ActionGroup> groups,
            List<GboardTopRowSwipeSettings.SlotText> actions, boolean englishQwertyEnabled, boolean zhuyinEnabled) {
        boolean subEnabled = enabled && swipeGestureEnabled;
        return Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(strings.swipeGestureTitle, strings.swipeGestureSummary, enabled,
                        swipeGestureEnabled, value -> GboardTopRowSwipeSettings.writeSwipeGestureEnabled(context, value)),
                new GboardPatchesSettingsContract.SelectorRow(strings.swipeGroupTitle, strings.swipeGroupSummary,
                        strings.swipeGroupDisplayName(groups, swipeGroupId), subEnabled,
                        new ShowSwipeGroupSelectorAction(host, groups, actions, swipeGroupId, strings)),
                new GboardPatchesSettingsContract.ToggleRow(strings.englishQwertyLayoutTitle, strings.englishQwertyLayoutSummary,
                        subEnabled, englishQwertyEnabled, value -> GboardTopRowSwipeSettings.writeEnglishQwertyEnabled(context, value)),
                new GboardPatchesSettingsContract.ToggleRow(strings.zhuyinLayoutTitle, strings.zhuyinLayoutSummary,
                        subEnabled, zhuyinEnabled, value -> GboardTopRowSwipeSettings.writeZhuyinEnabled(context, value)));
    }

    static List<GboardPatchesSettingsContract.Row> buildJavaScriptRows(Context context,
            GboardPatchesSettingsContract.FeatureHost host, GboardTopRowSwipeStrings strings, boolean subordinateRowsEnabled,
            String globalJavaScript, GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits, String javaScriptStorageJson) {
        Map<String, String> storageMap = GboardTopRowSwipeStorage.parseJson(javaScriptStorageJson);
        int limitBytes = limits != null ? limits.storageLimitBytes : GboardTopRowSwipeSettings.DEFAULT_STORAGE_LIMIT_BYTES;
        return Arrays.asList(
                new GboardPatchesSettingsContract.CommandRow(strings.globalJavaScriptTitle,
                        strings.globalJavaScriptSummary(globalJavaScript), subordinateRowsEnabled,
                        new ShowGlobalJavaScriptEditorAction(host, globalJavaScript, strings)),
                new GboardPatchesSettingsContract.SelectorRow(
                        strings.javaScriptRuntimeLimitsTitle, strings.javaScriptRuntimeLimitsSummary, "",
                        subordinateRowsEnabled, new ShowJavaScriptRuntimeLimitsAction(host, limits, strings)),
                new GboardPatchesSettingsContract.CommandRow(strings.javaScriptStorageTitle,
                        strings.javaScriptStorageSummary(storageMap.size(), GboardTopRowSwipeStorage.measureUsedBytes(storageMap), limitBytes),
                        subordinateRowsEnabled, new ShowJavaScriptStorageDialogAction(host, strings)));
    }

    static List<GboardPatchesSettingsContract.Row> buildTransferRows(GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeStrings strings, boolean subordinateRowsEnabled) {
        return Arrays.asList(
                new GboardPatchesSettingsContract.CommandRow(strings.exportTitle, strings.exportSummary,
                        subordinateRowsEnabled, new ExportSlotsAction(host, strings)),
                new GboardPatchesSettingsContract.CommandRow(strings.importTitle, strings.importSummary,
                        subordinateRowsEnabled, new ImportSlotsAction(host, strings)));
    }

    static List<GboardPatchesSettingsContract.Row> buildGuideRows(GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeStrings strings) {
        Context ctx = host != null ? host.getContext() : null;
        return buildGuideRows(host, strings, new GboardTopRowHostApiDocsFeature(ctx), new GboardTopRowExamplesFeature(ctx));
    }

    static List<GboardPatchesSettingsContract.Row> buildGuideRows(GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeStrings strings, GboardTopRowHostApiDocsFeature hostApiDocsFeature,
            GboardTopRowExamplesFeature examplesFeature) {
        Context ctx = host != null ? host.getContext() : null;
        GboardTopRowHostApiDocsFeature docsTarget = hostApiDocsFeature != null ? hostApiDocsFeature : new GboardTopRowHostApiDocsFeature(ctx);
        GboardTopRowExamplesFeature examplesTarget = examplesFeature != null ? examplesFeature : new GboardTopRowExamplesFeature(ctx);
        return Arrays.asList(
                new GboardPatchesSettingsContract.NavigationRow(strings.javaScriptGuideHttpTitle, strings.javaScriptGuideHttpSummary,
                        true, () -> GboardPatchesSettingsContract.openFeature(host, docsTarget)),
                new GboardPatchesSettingsContract.NavigationRow(strings.javaScriptGuideExamplesTitle, strings.javaScriptGuideExamplesSummary,
                        true, () -> GboardPatchesSettingsContract.openFeature(host, examplesTarget)),
                new GboardPatchesSettingsContract.CommandRow(strings.javaScriptGuideExecutionTitle, strings.javaScriptGuideExecutionSummary,
                        true, new ShowJavaScriptGuideDialogAction(host, strings.javaScriptGuideExecutionTitle, strings.javaScriptGuideExecutionDialogMessage, strings)),
                new GboardPatchesSettingsContract.CommandRow(strings.javaScriptGuideReturnTitle, strings.javaScriptGuideReturnSummary,
                        true, new ShowJavaScriptGuideDialogAction(host, strings.javaScriptGuideReturnTitle, strings.javaScriptGuideReturnDialogMessage, strings)),
                new GboardPatchesSettingsContract.CommandRow(strings.javaScriptGuideLimitsTitle, strings.javaScriptGuideLimitsSummary,
                        true, new ShowJavaScriptGuideDialogAction(host, strings.javaScriptGuideLimitsTitle, strings.javaScriptGuideLimitsDialogMessage, strings)),
                new GboardPatchesSettingsContract.CommandRow(strings.javaScriptGuideDocsTitle, strings.javaScriptGuideDocsSummary,
                        true, new OpenQuickJsDocsAction(host)));
    }

    static String slotSummary(GboardTopRowSwipeSettings.SlotText slot) { return DEFAULT_STRINGS.slotSummary(slot); }
}
