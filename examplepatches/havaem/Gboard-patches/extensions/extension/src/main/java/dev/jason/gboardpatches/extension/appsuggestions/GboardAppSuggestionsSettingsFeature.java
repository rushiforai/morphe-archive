package dev.jason.gboardpatches.extension.appsuggestions;

import android.content.Context;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** The on/off switch and the apps where suggestions and autocorrect are off. */
public final class GboardAppSuggestionsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardAppSuggestionsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override public String getEntryTitle() {
        return text(R.string.gboard_patches_app_suggestions_title);
    }

    @Override public String getEntrySummary() {
        return text(R.string.gboard_patches_app_suggestions_summary);
    }

    @Override public boolean isAvailable(Context host) {
        return GboardPatchesFeatureAvailability.hasFeature(host,
                GboardPatchesFeatureAvailability.FEATURE_APP_SUGGESTIONS);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        return GboardAppSetScreen.build(host, GboardAppSuggestionsRuntime.APPS, getEntryTitle(),
                getEntrySummary(), text(R.string.gboard_patches_app_suggestions_apps_title));
    }

    private String text(int id) {
        return GboardSettingsText.get(context, id);
    }
}
