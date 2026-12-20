package dev.jason.gboardpatches.extension.shiftdelete;

import android.annotation.SuppressLint;
import android.content.*;
import android.util.Log;
import java.util.Collections;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardShiftDeleteSettingsFeature implements Feature {
    private final Context context;
    public GboardShiftDeleteSettingsFeature(Context context) { this.context = context; }
    @Override public String getEntryTitle() { return text(R.string.gboard_patches_shift_delete_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_shift_delete_entry_summary); }
    @Override public boolean isAvailable(Context host) { return GboardPatchesFeatureAvailability.hasFeature(host, GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE); }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(host.getContext());
            ToggleRow toggle = new ToggleRow(getEntryTitle(), "", prefs != null, GboardShiftDeleteSettings.enabled(prefs), v -> write(prefs, v));
            toggle.setRestartRequired(GboardShiftDeleteSettings.ENABLED).setMasterToggle(true);
            return new Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                    text(R.string.gboard_patches_shift_delete_summary), Collections.emptyList(),
                    Collections.singletonList(new Section(text(R.string.gboard_patches_flag_patch_section_feature), Collections.singletonList(toggle))),
                    RefreshPolicy.none(), PanelStyle.FLAT);
        } catch (Throwable failure) {
            try { Log.w("GboardPatches", "Failed to render Shift forward delete settings", failure); } catch (Throwable ignored) {}
            return new Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(),
                    text(R.string.gboard_patches_shift_delete_summary),
                    Collections.singletonList(new StatusBlock(text(R.string.gboard_patches_flag_patch_error_title),
                            text(R.string.gboard_patches_flag_patch_error_summary), StatusTone.WARNING)), Collections.emptyList());
        }
    }

    @SuppressLint("ApplySharedPref")
    private static void write(SharedPreferences preferences, boolean value) {
        if (preferences == null || !preferences.edit().putBoolean(GboardShiftDeleteSettings.ENABLED, value).commit()) {
            throw new IllegalStateException("Unable to save Shift forward delete");
        }
    }

    private String text(int id) { return GboardSettingsText.get(context, id); }
}
