package dev.jason.gboardpatches.extension.spaceswipe;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** The switch that turns the space bar swipe into a language switch. */
public final class GboardSpaceSwipeLanguageSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardSpaceSwipeLanguageSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_space_swipe_language_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_space_swipe_language_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_SPACE_SWIPE_LANGUAGE);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(host.getContext());
        var toggle = new GboardPatchesSettingsContract.ToggleRow(
                getEntryTitle(), "",
                preferences != null, GboardSpaceSwipeLanguageRuntime.enabled(preferences),
                value -> {
                    if (!preferences.edit()
                            .putBoolean(GboardSpaceSwipeLanguageRuntime.PREF_ENABLED, value)
                            .commit()) {
                        throw new IllegalStateException("Unable to save space swipe language");
                    }
                },
                new GboardPatchesSettingsContract.PreviewSpec(
                        getEntryTitle(), "",
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/spaceswipe/swipe_space.png", "")))
                .setMasterToggle(true);
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                getEntrySummary(), List.of(),
                List.of(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_flag_patch_section_feature),
                        List.of(toggle))),
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT);
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
