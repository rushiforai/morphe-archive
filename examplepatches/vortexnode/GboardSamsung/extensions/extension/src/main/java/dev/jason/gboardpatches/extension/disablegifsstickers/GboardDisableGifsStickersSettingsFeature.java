package dev.jason.gboardpatches.extension.disablegifsstickers;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardDisableGifsStickersSettingsFeature
        extends GboardBooleanFlagSettingsFeature {
    public GboardDisableGifsStickersSettingsFeature(Context context) {
        super(
                GboardPatchesFeatureAvailability.FEATURE_DISABLE_GIFS_STICKERS,
                text(context, R.string.gboard_patches_disable_gifs_stickers_title),
                text(context, R.string.gboard_patches_disable_gifs_stickers_summary),
                text(context, R.string.gboard_patches_disable_gifs_stickers_title),
                text(context, R.string.gboard_patches_header_badge),
                text(context, R.string.gboard_patches_disable_gifs_stickers_error_title),
                text(context, R.string.gboard_patches_disable_gifs_stickers_error_summary),
                text(context, R.string.gboard_patches_disable_gifs_stickers_section_feature),
                null,
                new SettingsStore() {
                    @Override
                    public void ensureDefault(SharedPreferences preferences) {
                        GboardDisableGifsStickersSettings.ensureDefault(preferences);
                    }

                    @Override
                    public boolean readEnabled(SharedPreferences preferences) {
                        return GboardDisableGifsStickersSettings.readEnabled(preferences);
                    }

                    @Override
                    public boolean writeEnabled(
                            SharedPreferences preferences,
                            boolean enabled) {
                        return GboardDisableGifsStickersSettings
                                .writeEnabled(preferences, enabled);
                    }
                });
        declareRestartRequired(GboardDisableGifsStickersSettings.PREF_KEY_ENABLED);
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }
}
