package dev.jason.gboardpatches.extension.accessibilitylayout;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardAccessibilityLayoutSettingsFeature extends GboardBooleanFlagSettingsFeature {
    public GboardAccessibilityLayoutSettingsFeature(Context c) {
        super(GboardPatchesFeatureAvailability.FEATURE_ACCESSIBILITY_LAYOUT,
                t(c, R.string.gboard_patches_accessibility_layout_title), t(c, R.string.gboard_patches_accessibility_layout_summary),
                t(c, R.string.gboard_patches_accessibility_layout_title), t(c, R.string.gboard_patches_header_badge),
                t(c, R.string.gboard_patches_flag_patch_error_title), t(c, R.string.gboard_patches_flag_patch_error_summary),
                t(c, R.string.gboard_patches_flag_patch_section_feature),
                new GboardPatchesSettingsContract.PreviewSpec(t(c, R.string.gboard_patches_accessibility_layout_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage("settings-previews/accessibilitylayout/06_accessibility_keyboard.png",
                                t(c, R.string.gboard_patches_accessibility_preview_keyboard)),
                        new GboardPatchesSettingsContract.PreviewImage("settings-previews/accessibilitylayout/07_accessibility_layout_setting.jpg",
                                t(c, R.string.gboard_patches_accessibility_preview_setting))),
                new SettingsStore() {
                    @Override public void ensureDefault(SharedPreferences p) { GboardAccessibilityLayoutSettings.ensureDefault(p); }
                    @Override public boolean readEnabled(SharedPreferences p) { return GboardAccessibilityLayoutSettings.readEnabled(p); }
                    @Override public boolean writeEnabled(SharedPreferences p, boolean v) { return GboardAccessibilityLayoutSettings.writeEnabled(p, v); }
                });
    }

    private static String t(Context c, int id) { return GboardSettingsText.get(c, id); }
}
