package dev.jason.gboardpatches.extension.closeproactivesuggestions;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardCloseProactiveSuggestionsSettingsFeature extends GboardBooleanFlagSettingsFeature {
    public GboardCloseProactiveSuggestionsSettingsFeature(Context c) {
        super(GboardPatchesFeatureAvailability.FEATURE_CLOSE_PROACTIVE_SUGGESTIONS,
                t(c, R.string.gboard_patches_close_proactive_suggestions_title),
                t(c, R.string.gboard_patches_close_proactive_suggestions_summary),
                t(c, R.string.gboard_patches_close_proactive_suggestions_title),
                t(c, R.string.gboard_patches_header_badge),
                t(c, R.string.gboard_patches_close_proactive_suggestions_error_title),
                t(c, R.string.gboard_patches_close_proactive_suggestions_error_summary),
                t(c, R.string.gboard_patches_close_proactive_suggestions_section_feature),
                new GboardPatchesSettingsContract.PreviewSpec(t(c, R.string.gboard_patches_close_proactive_suggestions_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/closeproactivesuggestions/01_close_proactive_suggestions.png", "")),
                new SettingsStore() {
                    @Override public void ensureDefault(SharedPreferences p) { GboardCloseProactiveSuggestionsSettings.ensureDefault(p); }
                    @Override public boolean readEnabled(SharedPreferences p) { return GboardCloseProactiveSuggestionsSettings.readEnabled(p); }
                    @Override public boolean writeEnabled(SharedPreferences p, boolean v) { return GboardCloseProactiveSuggestionsSettings.writeEnabled(p, v); }
                });
        declareRestartRequired(GboardCloseProactiveSuggestionsSettings.PREF_KEY_ENABLED);
    }

    private static String t(Context c, int id) { return GboardSettingsText.get(c, id); }
}
