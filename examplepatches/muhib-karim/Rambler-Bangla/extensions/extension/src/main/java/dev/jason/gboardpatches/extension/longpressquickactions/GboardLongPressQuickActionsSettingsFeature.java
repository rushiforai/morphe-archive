package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardLongPressQuickActionsSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches", PREVIEW_VIDEO = "settings-previews/keyboard/gboard_long_press_quick_actions_enabled_preview.mp4";
    private static final String[] MAPPING_KEYS = {"A", "Z", "C", "X", "V", "Y"};
    private final String entryTitle, entrySummary, headerBadge, errorTitle, errorSummary, enabledTitle, enabledSummary,
            globeDragTitle, globeDragSummary, selectAllTitle, selectAllSummary, placementTitle, placementSummary,
            placementFirstLabel, placementLastLabel, featureSectionTitle, mappingsSectionTitle;
    private final String[] actionLabels;

    public GboardLongPressQuickActionsSettingsFeature(Context c) {
        this(t(c, R.string.gboard_patches_long_press_quick_actions_title), t(c, R.string.gboard_patches_long_press_quick_actions_summary),
                t(c, R.string.gboard_patches_header_badge), t(c, R.string.gboard_patches_long_press_quick_actions_error_title),
                t(c, R.string.gboard_patches_long_press_quick_actions_error_summary), t(c, R.string.gboard_patches_long_press_quick_actions_enabled_title),
                t(c, R.string.gboard_patches_long_press_quick_actions_enabled_summary), t(c, R.string.gboard_patches_long_press_quick_actions_globe_drag_title),
                t(c, R.string.gboard_patches_long_press_quick_actions_globe_drag_summary), t(c, R.string.gboard_patches_long_press_quick_actions_select_all_title),
                t(c, R.string.gboard_patches_long_press_quick_actions_select_all_summary), t(c, R.string.gboard_patches_long_press_quick_actions_placement_title),
                t(c, R.string.gboard_patches_long_press_quick_actions_placement_summary), t(c, R.string.gboard_patches_long_press_quick_actions_placement_first),
                t(c, R.string.gboard_patches_long_press_quick_actions_placement_last), t(c, R.string.gboard_patches_long_press_quick_actions_section_feature),
                t(c, R.string.gboard_patches_long_press_quick_actions_section_mappings), new String[] {
                        t(c, R.string.gboard_patches_long_press_quick_actions_action_select_all), t(c, R.string.gboard_patches_long_press_quick_actions_action_undo),
                        t(c, R.string.gboard_patches_long_press_quick_actions_action_copy), t(c, R.string.gboard_patches_long_press_quick_actions_action_cut),
                        t(c, R.string.gboard_patches_long_press_quick_actions_action_paste), t(c, R.string.gboard_patches_long_press_quick_actions_action_redo)
                });
    }

    GboardLongPressQuickActionsSettingsFeature(String entryTitle, String entrySummary, String headerBadge, String errorTitle, String errorSummary,
            String enabledTitle, String enabledSummary, String globeDragTitle, String globeDragSummary, String selectAllTitle, String selectAllSummary,
            String placementTitle, String placementSummary, String placementFirstLabel, String placementLastLabel,
            String featureSectionTitle, String mappingsSectionTitle, String[] actionLabels) {
        this.entryTitle = entryTitle; this.entrySummary = entrySummary; this.headerBadge = headerBadge;
        this.errorTitle = errorTitle; this.errorSummary = errorSummary; this.enabledTitle = enabledTitle;
        this.enabledSummary = enabledSummary; this.globeDragTitle = globeDragTitle; this.globeDragSummary = globeDragSummary;
        this.selectAllTitle = selectAllTitle; this.selectAllSummary = selectAllSummary; this.placementTitle = placementTitle;
        this.placementSummary = placementSummary; this.placementFirstLabel = placementFirstLabel; this.placementLastLabel = placementLastLabel;
        this.featureSectionTitle = featureSectionTitle; this.mappingsSectionTitle = mappingsSectionTitle;
        this.actionLabels = actionLabels == null ? new String[0] : actionLabels.clone();
    }

    private static String t(Context ctx, int id) { return GboardSettingsText.get(ctx, id); }
    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_LONG_PRESS_QUICK_ACTIONS);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            Context ctx = host.getContext(); SharedPreferences prefs = GboardPatchesSettings.preferences(ctx);
            GboardLongPressQuickActionsSettings.ensureDefault(prefs);
            String placement = GboardLongPressQuickActionsSettings.readShortcutPlacement(prefs);
            return buildScreenForState(GboardLongPressQuickActionsSettings.readEnabled(prefs),
                    GboardLongPressQuickActionsSettings.readGlobeDragEnabled(prefs), GboardLongPressQuickActionsSettings.readSelectAllWhenUnselected(prefs), placement,
                    v -> GboardLongPressQuickActionsSettings.writeEnabled(ctx, v), v -> GboardLongPressQuickActionsSettings.writeGlobeDragEnabled(ctx, v),
                    v -> GboardLongPressQuickActionsSettings.writeSelectAllWhenUnselected(ctx, v),
                    () -> showPlacementDialog(host, placement, v -> GboardLongPressQuickActionsSettings.writeShortcutPlacement(ctx, v)));
        } catch (Throwable f) { logWarningSafely("Failed to render long-press quick action settings", f); return buildErrorScreen(); }
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(boolean enabled, boolean globeDrag, boolean selectAll, String placement,
            GboardPatchesSettingsContract.ToggleAction toggleAct, GboardPatchesSettingsContract.ToggleAction globeAct,
            GboardPatchesSettingsContract.ToggleAction selAllAct, Runnable placementAct) {
        List<GboardPatchesSettingsContract.Row> mappings = new ArrayList<>(6);
        for (int i = 0; i < MAPPING_KEYS.length; i++) {
            mappings.add(new GboardPatchesSettingsContract.InfoRow(MAPPING_KEYS[i], i < actionLabels.length && actionLabels[i] != null ? actionLabels[i] : "", true));
        }
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "", Collections.emptyList(), Arrays.asList(
                new GboardPatchesSettingsContract.Section(featureSectionTitle, Arrays.asList(
                        new GboardPatchesSettingsContract.ToggleRow(enabledTitle, enabledSummary, true, enabled, toggleAct,
                                new GboardPatchesSettingsContract.PreviewSpec(entryTitle, "", GboardPatchesSettingsContract.PreviewLayout.STACKED,
                                        GboardPatchesSettingsContract.PreviewVideo.fromAsset(PREVIEW_VIDEO, ""))),
                        new GboardPatchesSettingsContract.SwitchRow(globeDragTitle, globeDragSummary, enabled, globeDrag, globeAct),
                        new GboardPatchesSettingsContract.SwitchRow(selectAllTitle, selectAllSummary, enabled, selectAll, selAllAct),
                        new GboardPatchesSettingsContract.SelectorRow(placementTitle, placementSummary, placementLabel(placement), enabled, placementAct))),
                new GboardPatchesSettingsContract.Section(mappingsSectionTitle, mappings)),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    String placementLabel(String placement) { return GboardLongPressShortcutPlacement.isFirst(placement) ? placementFirstLabel : placementLastLabel; }

    void showPlacementDialog(GboardPatchesSettingsContract.FeatureHost host, String current, GboardPatchesSettingsContract.StringValueConsumer writer) {
        try {
            GboardPatchesSettingsContract.showChoiceDialog(host, placementTitle, new String[] {placementFirstLabel, placementLastLabel},
                    new String[] {GboardLongPressShortcutPlacement.FIRST, GboardLongPressShortcutPlacement.LAST},
                    GboardLongPressShortcutPlacement.normalize(current), "", () -> {},
                    v -> { try { if (writer != null) writer.accept(v); } catch (Throwable f) { logWarningSafely("Failed to update long-press shortcut placement", f); } });
        } catch (Throwable f) { logWarningSafely("Failed to show long-press shortcut placement dialog", f); }
    }

    private static void logWarningSafely(String msg, Throwable f) { try { Log.w(TAG, msg, f); } catch (Throwable ignored) {} }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
}
