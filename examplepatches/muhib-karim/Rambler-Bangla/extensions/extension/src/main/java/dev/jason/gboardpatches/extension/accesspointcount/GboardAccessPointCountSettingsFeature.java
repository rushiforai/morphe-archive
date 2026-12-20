package dev.jason.gboardpatches.extension.accesspointcount;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardAccessPointCountSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches", PREVIEW_IMAGE_ENABLED = "settings-previews/accesspointcount/enabled.png";
    private final String entryTitle, entrySummary, headerBadge, errorTitle, errorSummary, sectionTitle;
    private final String enabledTitle, enabledSummary, countTitle, countSummary, countDialogHint, countDialogError;

    public GboardAccessPointCountSettingsFeature(Context c) {
        this(t(c, R.string.gboard_patches_access_point_count_title), t(c, R.string.gboard_patches_access_point_count_summary),
                t(c, R.string.gboard_patches_header_badge), t(c, R.string.gboard_patches_access_point_count_error_title),
                t(c, R.string.gboard_patches_access_point_count_error_summary), t(c, R.string.gboard_patches_access_point_count_section),
                t(c, R.string.gboard_patches_access_point_count_enabled_title), t(c, R.string.gboard_patches_access_point_count_enabled_summary),
                t(c, R.string.gboard_patches_access_point_count_value_title), t(c, R.string.gboard_patches_access_point_count_value_summary),
                t(c, R.string.gboard_patches_access_point_count_value_hint), t(c, R.string.gboard_patches_access_point_count_value_error));
    }

    GboardAccessPointCountSettingsFeature(String entryTitle, String entrySummary, String headerBadge, String errorTitle, String errorSummary,
            String sectionTitle, String enabledTitle, String enabledSummary, String countTitle, String countSummary, String countDialogHint, String countDialogError) {
        this.entryTitle = entryTitle; this.entrySummary = entrySummary; this.headerBadge = headerBadge;
        this.errorTitle = errorTitle; this.errorSummary = errorSummary; this.sectionTitle = sectionTitle;
        this.enabledTitle = enabledTitle; this.enabledSummary = enabledSummary; this.countTitle = countTitle;
        this.countSummary = countSummary; this.countDialogHint = countDialogHint; this.countDialogError = countDialogError;
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context c) { return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_ACCESS_POINT_COUNT); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            SharedPreferences prefs = GboardPatchesSettings.preferences(host.getContext());
            GboardAccessPointCountSettings.ensureDefaults(preferencesSafe(prefs));
            return buildScreenForState(host, GboardAccessPointCountSettings.read(prefs),
                    v -> GboardAccessPointCountSettings.writeEnabled(prefs, v), v -> GboardAccessPointCountSettings.writeCount(prefs, v));
        } catch (Throwable throwable) { Log.w(TAG, "Failed to render access point count settings", throwable); return buildErrorScreen(); }
    }
    private static SharedPreferences preferencesSafe(SharedPreferences p) { return p; }

    GboardPatchesSettingsContract.Screen buildScreenForState(GboardPatchesSettingsContract.FeatureHost host, GboardAccessPointCountSettings.Snapshot snap,
            GboardPatchesSettingsContract.ToggleAction toggleAction, CountWriter countWriter) {
        var s = snap == null ? new GboardAccessPointCountSettings.Snapshot(GboardAccessPointCountSettings.DEFAULT_ENABLED, GboardAccessPointCountSettings.DEFAULT_COUNT) : snap;
        var preview = new GboardPatchesSettingsContract.PreviewSpec(enabledTitle, "", GboardPatchesSettingsContract.PreviewLayout.STACKED,
                new GboardPatchesSettingsContract.PreviewImage(PREVIEW_IMAGE_ENABLED, ""));
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "", Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(sectionTitle, Arrays.asList(
                        new GboardPatchesSettingsContract.ToggleRow(enabledTitle, enabledSummary, true, s.enabled, toggleAction, preview)
                                .setRestartRequired(GboardAccessPointCountSettings.PREF_KEY_ENABLED),
                        new GboardPatchesSettingsContract.SelectorRow(countTitle, countSummary, Integer.toString(s.count), true,
                                () -> showCountDialog(host, s.count, countWriter)).setRestartRequired(GboardAccessPointCountSettings.PREF_KEY_COUNT)))),
                GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    int validateCount(int v) { if (!GboardAccessPointCountSettings.isValidCount(v)) throw new IllegalArgumentException(countDialogError); return v; }
    private void showCountDialog(GboardPatchesSettingsContract.FeatureHost host, int current, CountWriter writer) {
        if (host == null || host.getContext() == null || writer == null) return;
        GboardPatchesSettingsContract.showPositiveIntegerDialog(host, countTitle, countDialogHint, current, v -> {
            if (!writer.write(validateCount(v))) throw new IllegalStateException("Failed to save access point count");
        });
    }
    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }
    private static String t(Context c, int id) { return GboardSettingsText.get(c, id); }
    @FunctionalInterface interface CountWriter { boolean write(int value); }
}
