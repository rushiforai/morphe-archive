package dev.jason.gboardpatches.extension.cursortrackpad;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardCursorTrackpadSettingsFeature extends GboardBooleanFlagSettingsFeature {
    public GboardCursorTrackpadSettingsFeature(Context c) {
        super(GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD,
                t(c, R.string.gboard_patches_cursor_trackpad_title), t(c, R.string.gboard_patches_cursor_trackpad_summary),
                t(c, R.string.gboard_patches_cursor_trackpad_title), t(c, R.string.gboard_patches_header_badge),
                t(c, R.string.gboard_patches_flag_patch_error_title), t(c, R.string.gboard_patches_flag_patch_error_summary),
                t(c, R.string.gboard_patches_flag_patch_section_feature),
                new GboardPatchesSettingsContract.PreviewSpec(t(c, R.string.gboard_patches_cursor_trackpad_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage("settings-previews/cursortrackpad/01_cursor_trackpad_mode.png",
                                t(c, R.string.gboard_patches_cursor_trackpad_preview_mode)),
                        new GboardPatchesSettingsContract.PreviewImage("settings-previews/cursortrackpad/02_cursor_trackpad_setting.jpg",
                                t(c, R.string.gboard_patches_cursor_trackpad_preview_setting))),
                new SettingsStore() {
                    @Override public void ensureDefault(SharedPreferences p) { GboardCursorTrackpadSettings.ensureDefault(p); }
                    @Override public boolean readEnabled(SharedPreferences p) { return GboardCursorTrackpadSettings.readEnabled(p); }
                    @Override public boolean writeEnabled(SharedPreferences p, boolean v) { return GboardCursorTrackpadSettings.writeEnabled(p, v); }
                });
    }

    private static String t(Context c, int id) { return GboardSettingsText.get(c, id); }
}
