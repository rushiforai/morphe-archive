package dev.jason.gboardpatches.extension.settings;

import android.util.Log;

import java.util.List;

public final class GboardFeatureEntryState {
    private static final String TAG = "GboardPatches";

    private final GboardPatchesSettingsContract.ToggleRow masterToggle;
    private final boolean hasSubSettings;

    private GboardFeatureEntryState(GboardPatchesSettingsContract.ToggleRow masterToggle,
            boolean hasSubSettings) {
        this.masterToggle = masterToggle;
        this.hasSubSettings = hasSubSettings;
    }

    public GboardPatchesSettingsContract.ToggleRow getMasterToggle() {
        return masterToggle;
    }

    public boolean hasSubSettings() {
        return hasSubSettings;
    }

    public static GboardFeatureEntryState inspect(GboardPatchesSettingsContract.Feature feature,
            GboardPatchesSettingsContract.FeatureHost host) {
        if (feature == null) {
            return new GboardFeatureEntryState(null, true);
        }
        try {
            GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
            GboardPatchesSettingsContract.ToggleRow toggle = masterToggle(screen);
            if (toggle != null && !toggle.isRestartRequired()
                    && !(feature instanceof GboardMoreSettingsGroupFeature)) {
                toggle.setRestartRequired("auto:" + feature.getClass().getName() + ":s0:r0");
            }
            boolean subSettings = hasSubSettingsInternal(feature, screen, toggle);
            return new GboardFeatureEntryState(toggle, subSettings);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to inspect settings entry state: "
                    + feature.getClass().getName(), throwable);
            return new GboardFeatureEntryState(null, true);
        }
    }

    private static boolean hasSubSettingsInternal(
            GboardPatchesSettingsContract.Feature feature,
            GboardPatchesSettingsContract.Screen screen,
            GboardPatchesSettingsContract.ToggleRow masterToggle) {
        if (masterToggle == null) {
            return true;
        }
        if (feature.getNavigationChildren() != null
                && !feature.getNavigationChildren().isEmpty()) {
            return true;
        }
        if (screen == null) {
            return false;
        }
        int totalRows = 0;
        for (GboardPatchesSettingsContract.Section section : screen.getSections()) {
            if (section == null || section.getItems() == null) {
                continue;
            }
            totalRows += section.getItems().size();
            if (totalRows > 1) {
                return true;
            }
        }
        return false;
    }

    public static GboardPatchesSettingsContract.ToggleRow masterToggle(
            GboardPatchesSettingsContract.Screen screen) {
        if (screen == null || screen.getSections().isEmpty()) {
            return null;
        }
        List<GboardPatchesSettingsContract.Row> items = screen.getSections().get(0).getItems();
        if (items.isEmpty()) {
            return null;
        }
        GboardPatchesSettingsContract.Row row = items.get(0);
        if (row.isMasterToggleExplicit() != null && !row.isMasterToggleExplicit()) {
            return null;
        }
        if (row instanceof GboardPatchesSettingsContract.ToggleRow toggleRow) {
            return toggleRow;
        }
        if (row instanceof GboardPatchesSettingsContract.SwitchRow switchRow) {
            GboardPatchesSettingsContract.ToggleRow converted =
                    new GboardPatchesSettingsContract.ToggleRow(
                            switchRow.getTitle(),
                            switchRow.getSummary(),
                            switchRow.isEnabled(),
                            switchRow.isChecked(),
                            switchRow.getToggleAction(),
                            switchRow.getPreviewSpec());
            converted.setRestartRequired(switchRow.getRestartKey());
            if (switchRow.isMasterToggleExplicit() != null) {
                converted.setMasterToggle(switchRow.isMasterToggleExplicit());
            }
            return converted;
        }
        return null;
    }
}
