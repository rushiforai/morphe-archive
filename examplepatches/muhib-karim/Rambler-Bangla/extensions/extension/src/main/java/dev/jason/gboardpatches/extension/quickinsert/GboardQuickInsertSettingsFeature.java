package dev.jason.gboardpatches.extension.quickinsert;

import android.content.Context;
import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.flagsettings.GboardBooleanFlagSettingsFeature;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardQuickInsertSettingsFeature extends GboardBooleanFlagSettingsFeature {
    private static final String PREVIEW_ROOT = "settings-previews/quickinsert/";

    public GboardQuickInsertSettingsFeature(Context c) {
        super(GboardPatchesFeatureAvailability.FEATURE_QUICK_INSERT,
                text(c, R.string.gboard_patches_quick_insert_title), text(c, R.string.gboard_patches_quick_insert_summary),
                text(c, R.string.gboard_patches_quick_insert_title), text(c, R.string.gboard_patches_header_badge),
                text(c, R.string.gboard_patches_quick_insert_error_title), text(c, R.string.gboard_patches_quick_insert_error_summary),
                text(c, R.string.gboard_patches_quick_insert_section_feature),
                new GboardPatchesSettingsContract.PreviewSpec(text(c, R.string.gboard_patches_quick_insert_title), "",
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        new GboardPatchesSettingsContract.PreviewImage(PREVIEW_ROOT + "01_quick_insert_panel.png", ""),
                        new GboardPatchesSettingsContract.PreviewImage(PREVIEW_ROOT + "02_quick_insert_access_point.png", "")),
                new SettingsStore() {
                    @Override public void ensureDefault(SharedPreferences p) { GboardQuickInsertSettings.ensureDefault(p); }
                    @Override public boolean readEnabled(SharedPreferences p) { return GboardQuickInsertSettings.readEnabled(p); }
                    @Override public boolean writeEnabled(SharedPreferences p, boolean v) { return GboardQuickInsertSettings.writeEnabled(p, v); }
                });
        declareRestartRequired(GboardQuickInsertSettings.PREF_KEY_ENABLED);
    }

    private static String text(Context c, int id) { return GboardSettingsText.get(c, id); }
}
