package dev.jason.gboardpatches.extension.emojikitchenbrowse;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardEmojiKitchenBrowseSettingsFeature
        extends GboardBooleanFlagSettingsFeature {
    public GboardEmojiKitchenBrowseSettingsFeature(Context context) {
        super(
                GboardPatchesFeatureAvailability.FEATURE_EMOJI_KITCHEN_BROWSE,
                text(context, R.string.gboard_patches_emoji_kitchen_browse_title),
                text(context, R.string.gboard_patches_emoji_kitchen_browse_summary),
                text(context, R.string.gboard_patches_emoji_kitchen_browse_title),
                text(context, R.string.gboard_patches_header_badge),
                text(context, R.string.gboard_patches_flag_patch_error_title),
                text(context, R.string.gboard_patches_flag_patch_error_summary),
                text(context, R.string.gboard_patches_flag_patch_section_feature),
                new GboardPatchesSettingsContract.PreviewSpec(
                        text(context, R.string.gboard_patches_emoji_kitchen_browse_title),
                        "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage(
                                "settings-previews/emojikitchenbrowse/emoji_kitchen_browse.png",
                                text(context,
                                        R.string.gboard_patches_emoji_kitchen_browse_preview_setting))),
                new SettingsStore() {
                    @Override
                    public void ensureDefault(SharedPreferences preferences) {
                        GboardEmojiKitchenBrowseSettings.ensureDefault(preferences);
                    }

                    @Override
                    public boolean readEnabled(SharedPreferences preferences) {
                        return GboardEmojiKitchenBrowseSettings.readEnabled(preferences);
                    }

                    @Override
                    public boolean writeEnabled(
                            SharedPreferences preferences,
                            boolean enabled) {
                        return GboardEmojiKitchenBrowseSettings.writeEnabled(preferences, enabled);
                    }
                });
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }
}