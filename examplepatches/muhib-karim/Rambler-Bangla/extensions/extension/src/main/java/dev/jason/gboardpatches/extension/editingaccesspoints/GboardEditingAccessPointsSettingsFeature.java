package dev.jason.gboardpatches.extension.editingaccesspoints;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardEditingAccessPointsSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String PREVIEW_IMAGE_ENABLED = "settings-previews/editingaccesspoints/01_toolbar_editing_buttons.png";
    private final Context context;

    public GboardEditingAccessPointsSettingsFeature(Context context) { this.context = context; }
    @Override public String getEntryTitle() { return text(R.string.gboard_edit_ap_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_edit_ap_summary); }
    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host, GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            return buildSettingsScreen(host);
        } catch (Throwable ignored) {
            return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge),
                    getEntryTitle(), "", Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                            getEntryTitle(), text(R.string.gboard_edit_ap_error), GboardPatchesSettingsContract.StatusTone.WARNING)),
                    Collections.emptyList());
        }
    }

    private GboardPatchesSettingsContract.Screen buildSettingsScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context owner = host.getContext();
        SharedPreferences prefs = GboardPatchesSettings.preferences(owner);
        boolean enabled = GboardEditingAccessPointsSettings.read(prefs, GboardEditingAccessPointsSettings.ENABLED);
        List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                getEntryTitle(), text(R.string.gboard_edit_ap_restart), true, enabled,
                v -> write(owner, GboardEditingAccessPointsSettings.ENABLED, v),
                new GboardPatchesSettingsContract.PreviewSpec(getEntryTitle(), "",
                        new GboardPatchesSettingsContract.PreviewImage(PREVIEW_IMAGE_ENABLED, "")))
                .setRestartRequired(GboardEditingAccessPointsSettings.ENABLED)
                .setMasterToggle(true));
        for (EditorAction action : EditorAction.values()) {
            String key = GboardEditingAccessPointsSettings.key(action);
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(action.settingsLabelRes), "", enabled, GboardEditingAccessPointsSettings.read(prefs, key),
                    v -> write(owner, key, v)).setRestartRequired(key));
        }
        rows.add(new GboardPatchesSettingsContract.SwitchRow(
                text(R.string.gboard_edit_ap_select_all_unselected_title),
                text(R.string.gboard_edit_ap_select_all_unselected_summary), enabled,
                GboardEditingAccessPointsSettings.read(prefs, GboardEditingAccessPointsSettings.SELECT_ALL_WHEN_UNSELECTED),
                v -> write(owner, GboardEditingAccessPointsSettings.SELECT_ALL_WHEN_UNSELECTED, v)));
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge),
                getEntryTitle(), getEntrySummary(), Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_edit_ap_section_feature), rows)),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    @SuppressLint("ApplySharedPref")
    private static void write(Context context, String key, boolean value) {
        if (!GboardPatchesSettings.preferences(context).edit().putBoolean(key, value).commit()) {
            throw new IllegalStateException("Unable to save editing buttons");
        }
    }

    private String text(int id) { return GboardSettingsText.get(context, id); }
}
