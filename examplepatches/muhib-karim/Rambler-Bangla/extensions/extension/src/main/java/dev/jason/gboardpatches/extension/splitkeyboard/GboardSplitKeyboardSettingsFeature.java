package dev.jason.gboardpatches.extension.splitkeyboard;

import android.content.*;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardSplitKeyboardSettingsFeature implements Feature {
    private static final String PREVIEW = "settings-previews/splitkeyboard/08_split_keyboard.png";
    private final String entryTitle, entrySummary, masterTitle, autoTitle, autoSummary;
    private final String headerBadge, errorTitle, errorSummary, sectionTitle, previewCaption;

    public GboardSplitKeyboardSettingsFeature(Context c) {
        entryTitle = text(c, R.string.gboard_patches_split_keyboard_title); entrySummary = text(c, R.string.gboard_patches_split_keyboard_summary);
        masterTitle = text(c, R.string.gboard_patches_split_keyboard_toggle_title); autoTitle = text(c, R.string.gboard_patches_split_keyboard_auto_title);
        autoSummary = text(c, R.string.gboard_patches_split_keyboard_auto_summary); headerBadge = text(c, R.string.gboard_patches_header_badge);
        errorTitle = text(c, R.string.gboard_patches_flag_patch_error_title); errorSummary = text(c, R.string.gboard_patches_flag_patch_error_summary);
        sectionTitle = text(c, R.string.gboard_patches_flag_patch_section_feature); previewCaption = text(c, R.string.gboard_patches_split_keyboard_preview_layout);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public Boolean isEntryActive(Context c) { SharedPreferences p = GboardPatchesSettings.preferencesOrNull(c); return p == null ? null : GboardSplitKeyboardSettings.readEnabled(p); }
    @Override public boolean isAvailable(Context c) { return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_SPLIT_KEYBOARD); }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            SharedPreferences p = GboardPatchesSettings.preferences(host.getContext());
            GboardSplitKeyboardSettings.ensureDefault(p);
            return buildScreenForState(GboardSplitKeyboardSettings.readEnabled(p), GboardSplitKeyboardSettings.readAutoSplitEnabled(p),
                    v -> { if (GboardSplitKeyboardSettings.writeEnabled(p, v)) GboardPatchesSettingsContract.refresh(host); },
                    v -> GboardSplitKeyboardSettings.writeAutoSplitEnabled(p, v));
        } catch (Throwable failure) { Log.w("GboardPatches", "Failed to render split keyboard settings", failure); return buildErrorScreen(); }
    }

    public Screen buildScreenForState(boolean masterEnabled, boolean autoSplitEnabled, ToggleAction masterToggle, ToggleAction autoSplitToggle) {
        PreviewSpec preview = new PreviewSpec(entryTitle, "", PreviewLayout.STACKED, new PreviewImage(PREVIEW, previewCaption));
        return new Screen(entryTitle, headerBadge, entryTitle, "", Collections.emptyList(), Collections.singletonList(new Section(sectionTitle,
                Arrays.asList(new ToggleRow(masterTitle, "", true, masterEnabled, masterToggle, preview),
                        new ToggleRow(autoTitle, autoSummary, masterEnabled, autoSplitEnabled, autoSplitToggle)))),
                RefreshPolicy.none(), PanelStyle.FLAT);
    }

    private Screen buildErrorScreen() {
        return new Screen(entryTitle, headerBadge, entryTitle, "",
                Collections.singletonList(new StatusBlock(errorTitle, errorSummary, StatusTone.WARNING)), Collections.emptyList());
    }

    private static String text(Context c, int id) { return GboardSettingsText.get(c, id); }
}
