package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardEnglishUppercaseToggleSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final String headerBadge, entryTitle, entrySummary, errorTitle, errorSummary;
    private final String enabledTitle, enabledSummary, sectionBehavior;

    public GboardEnglishUppercaseToggleSettingsFeature(Context context) {
        headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
        entryTitle = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_title);
        entrySummary = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_summary);
        errorTitle = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_error_title);
        errorSummary = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_error_summary);
        enabledTitle = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_enabled_title);
        enabledSummary = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_enabled_summary);
        sectionBehavior = GboardSettingsText.get(context, R.string.gboard_patches_english_uppercase_toggle_section_behavior);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_ENGLISH_UPPERCASE_TOGGLE);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            SharedPreferences prefs = GboardEnglishUppercaseToggleSettings.preferences(host.getContext());
            GboardEnglishUppercaseToggleSettings.ensureDefaults(prefs);
            return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "",
                    Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(sectionBehavior,
                            Collections.singletonList(new GboardPatchesSettingsContract.ToggleRow(
                                    enabledTitle, enabledSummary, true,
                                    GboardEnglishUppercaseToggleSettings.readEnabled(prefs),
                                    v -> GboardEnglishUppercaseToggleSettings.writeEnabled(prefs, v))))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render English uppercase toggle settings screen", throwable);
            return buildErrorScreen();
        }
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
}
