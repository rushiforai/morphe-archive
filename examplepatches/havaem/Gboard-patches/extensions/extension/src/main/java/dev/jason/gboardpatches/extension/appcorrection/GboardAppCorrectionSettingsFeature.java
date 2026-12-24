package dev.jason.gboardpatches.extension.appcorrection;

import android.content.Context;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.appsuggestions.GboardAppSetScreen;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** The on/off switch and the apps where autocorrect is off. */
public final class GboardAppCorrectionSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardAppCorrectionSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_app_correction_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_app_correction_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_APP_CORRECTION);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        return GboardAppSetScreen.build(host, GboardAppCorrectionRuntime.APPS, getEntryTitle(),
                getEntrySummary(), text(R.string.gboard_patches_app_correction_apps_title));
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
