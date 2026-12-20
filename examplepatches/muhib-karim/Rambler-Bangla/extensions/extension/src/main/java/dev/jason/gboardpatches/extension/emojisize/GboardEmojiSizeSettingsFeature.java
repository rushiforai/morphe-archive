package dev.jason.gboardpatches.extension.emojisize;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardEmojiSizeSettingsFeature extends GboardBooleanFlagSettingsFeature {
    public GboardEmojiSizeSettingsFeature(Context c) {
        super(GboardPatchesFeatureAvailability.FEATURE_EMOJI_SIZE,
                t(c, R.string.gboard_patches_emoji_size_title), t(c, R.string.gboard_patches_emoji_size_summary),
                t(c, R.string.gboard_patches_emoji_size_title), t(c, R.string.gboard_patches_header_badge),
                t(c, R.string.gboard_patches_flag_patch_error_title), t(c, R.string.gboard_patches_flag_patch_error_summary),
                t(c, R.string.gboard_patches_flag_patch_section_feature),
                new GboardPatchesSettingsContract.PreviewSpec(t(c, R.string.gboard_patches_emoji_size_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage("settings-previews/emojisize/05_emoji_size_setting.jpg",
                                t(c, R.string.gboard_patches_emoji_size_preview_setting))),
                new SettingsStore() {
                    @Override public void ensureDefault(SharedPreferences p) { GboardEmojiSizeSettings.ensureDefault(p); }
                    @Override public boolean readEnabled(SharedPreferences p) { return GboardEmojiSizeSettings.readEnabled(p); }
                    @Override public boolean writeEnabled(SharedPreferences p, boolean v) { return GboardEmojiSizeSettings.writeEnabled(p, v); }
                });
    }

    private static String t(Context c, int id) { return GboardSettingsText.get(c, id); }
}
