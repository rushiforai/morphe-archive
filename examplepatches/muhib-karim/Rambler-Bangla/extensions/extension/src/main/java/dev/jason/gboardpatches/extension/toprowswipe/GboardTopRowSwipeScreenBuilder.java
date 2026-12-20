package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

final class GboardTopRowSwipeScreenBuilder {
    private static final String TAG = "GboardPatches";
    private GboardTopRowSwipeScreenBuilder() {}

    static GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host != null ? host.getContext() : null;
        return buildScreen(host, new GboardTopRowSwipeActionsFeature(ctx),
                new GboardTopRowHostApiDocsFeature(ctx), new GboardTopRowExamplesFeature(ctx));
    }

    static GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeActionsFeature actionsFeature) {
        Context ctx = host != null ? host.getContext() : null;
        return buildScreen(host, actionsFeature,
                new GboardTopRowHostApiDocsFeature(ctx), new GboardTopRowExamplesFeature(ctx));
    }

    static GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeActionsFeature actionsFeature, GboardTopRowHostApiDocsFeature hostApiDocsFeature) {
        Context ctx = host != null ? host.getContext() : null;
        return buildScreen(host, actionsFeature, hostApiDocsFeature, new GboardTopRowExamplesFeature(ctx));
    }

    static GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host,
            GboardTopRowSwipeActionsFeature actionsFeature, GboardTopRowHostApiDocsFeature hostApiDocsFeature,
            GboardTopRowExamplesFeature examplesFeature) {
        Context context = host != null ? host.getContext() : null;
        GboardTopRowSwipeStrings strings = GboardTopRowSwipeStrings.from(context);
        try {
            if (context == null) return buildErrorScreen(strings);
            GboardTopRowSwipeSettings.ensureDefaults(context);
            SharedPreferences prefs = GboardTopRowSwipeSettings.preferences(context);
            boolean enabled = GboardTopRowSwipeSettings.readEnabled(prefs);
            List<GboardTopRowSwipeSettings.ActionGroup> groups = GboardTopRowSwipeSettings.readGroups(prefs);
            List<GboardTopRowSwipeSettings.SlotText> slots = GboardTopRowSwipeSettings.readActions(prefs);

            List<GboardPatchesSettingsContract.Row> generalRows = GboardTopRowSwipeSlotRows.buildGeneralRows(
                    context, host, strings, enabled, groups, slots, actionsFeature);
            List<GboardPatchesSettingsContract.Row> floatingPanelRows = GboardTopRowSwipeSlotRows.buildFloatingPanelRows(
                    context, host, strings, enabled, GboardTopRowSwipeSettings.readToolbarPanelEnabled(prefs),
                    GboardTopRowSwipeSettings.readPanelAutoClose(prefs), GboardTopRowSwipeSettings.readPanelColumns(prefs));
            List<GboardPatchesSettingsContract.Row> topRowSwipeRows = GboardTopRowSwipeSlotRows.buildTopRowSwipeRows(
                    context, host, strings, enabled, GboardTopRowSwipeSettings.readSwipeGestureEnabled(prefs),
                    GboardTopRowSwipeSettings.readSwipeGroupId(prefs), groups, slots,
                    GboardTopRowSwipeSettings.readEnglishQwertyEnabled(prefs), GboardTopRowSwipeSettings.readZhuyinEnabled(prefs));
            List<GboardPatchesSettingsContract.Row> javaScriptRows = GboardTopRowSwipeSlotRows.buildJavaScriptRows(
                    context, host, strings, enabled, GboardTopRowSwipeSettings.readGlobalJavaScript(prefs),
                    GboardTopRowSwipeSettings.readJavaScriptRuntimeLimits(prefs),
                    GboardTopRowSwipeSettings.readJavaScriptStorageJson(prefs));
            List<GboardPatchesSettingsContract.Row> transferRows = GboardTopRowSwipeSlotRows.buildTransferRows(host, strings, enabled);
            List<GboardPatchesSettingsContract.Row> guideRows = GboardTopRowSwipeSlotRows.buildGuideRows(
                    host, strings, hostApiDocsFeature, examplesFeature);

            return new GboardPatchesSettingsContract.Screen(
                    strings.entryTitle, strings.headerBadge, strings.entryTitle, strings.headerSummary,
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(strings.sectionGeneral, generalRows),
                            new GboardPatchesSettingsContract.Section(strings.sectionFloatingPanel, floatingPanelRows),
                            new GboardPatchesSettingsContract.Section(strings.swipeGestureTitle, topRowSwipeRows),
                            new GboardPatchesSettingsContract.Section(
                                    strings.sectionJavaScript, javaScriptRows),
                            new GboardPatchesSettingsContract.Section(strings.sectionTransfer, transferRows),
                            new GboardPatchesSettingsContract.Section(strings.sectionJavaScriptGuide, null,
                                    GboardPatchesSettingsContract.SectionStyle.DEFAULT, guideRows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render Top Row Swipe settings screen", throwable);
            return buildErrorScreen(strings);
        }
    }

    static GboardPatchesSettingsContract.Screen buildErrorScreen(GboardTopRowSwipeStrings strings) {
        return new GboardPatchesSettingsContract.Screen(
                strings.entryTitle, strings.headerBadge, strings.entryTitle, strings.headerSummary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        strings.errorTitle, strings.errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
}
