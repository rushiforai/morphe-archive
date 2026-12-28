package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.util.Log;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import java.util.Collections;

/** Settings screen for the optional ZWNJ/ZWJ key on the Bangla Akkhor layout. */
public final class GboardAkkhorLayoutSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final Context context;

    public GboardAkkhorLayoutSettingsFeature(Context context) { this.context = context; }
    private String t(int id) { return GboardSettingsText.get(context, id); }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_akkhor_layout_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_akkhor_layout_summary); }
    @Override public boolean isAvailable(Context c) { return GboardRamblerKeyboardPrefs.isAkkhorLayoutAvailable(); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            Context c = host.getContext();
            return new GboardPatchesSettingsContract.Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), "",
                    Collections.emptyList(), Collections.singletonList(new GboardPatchesSettingsContract.Section(
                            t(R.string.gboard_patches_akkhor_layout_section), Collections.singletonList(new GboardPatchesSettingsContract.ToggleRow(
                                    t(R.string.gboard_patches_akkhor_zwnj_enabled_title), t(R.string.gboard_patches_akkhor_zwnj_enabled_summary), true,
                                    GboardRamblerKeyboardPrefs.readAkkhorZwnjKeyEnabled(c),
                                    v -> GboardRamblerKeyboardPrefs.writeAkkhorZwnjKeyEnabled(c, v))))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render Akkhor layout settings", throwable);
            return buildErrorScreen();
        }
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        t(R.string.gboard_patches_flag_patch_error_title), t(R.string.gboard_patches_flag_patch_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }
}
