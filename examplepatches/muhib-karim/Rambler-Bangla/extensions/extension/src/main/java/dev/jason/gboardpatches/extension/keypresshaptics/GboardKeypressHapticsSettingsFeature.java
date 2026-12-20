package dev.jason.gboardpatches.extension.keypresshaptics;

import android.content.Context;
import android.util.Log;
import java.util.Collections;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardKeypressHapticsSettingsFeature implements Feature {
    private final String title, summary, entrySummary, badge, section, errorTitle, errorSummary;

    public GboardKeypressHapticsSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_keypress_haptics_title); summary = text(context, R.string.gboard_patches_keypress_haptics_summary);
        entrySummary = text(context, R.string.gboard_patches_keypress_haptics_entry_summary); badge = text(context, R.string.gboard_patches_header_badge);
        section = text(context, R.string.gboard_patches_flag_patch_section_feature); errorTitle = text(context, R.string.gboard_patches_flag_patch_error_title);
        errorSummary = text(context, R.string.gboard_patches_flag_patch_error_summary);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public boolean isAvailable(Context c) { return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_KEYPRESS_HAPTICS); }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            Context context = host == null ? null : host.getContext(); if (context == null) return unavailableScreen();
            Boolean setting = GboardPatchesSettings.readKeypressHapticsEnabled(context), supported = GboardKeypressHapticsSupport.read(context);
            String support = text(context, supported == null ? R.string.gboard_patches_keypress_haptics_support_unknown
                    : supported ? R.string.gboard_patches_keypress_haptics_supported : R.string.gboard_patches_keypress_haptics_unsupported);
            return new Screen(title, badge, title, summary, Collections.emptyList(),
                    Collections.singletonList(new Section(section, Collections.singletonList(
                            new ToggleRow(title, support, setting != null, Boolean.TRUE.equals(setting), value -> {
                                if (!GboardPatchesSettings.writeKeypressHapticsEnabled(context, value)) GboardPatchesSettingsContract.refresh(host);
                            }).setRestartRequired(GboardKeypressHapticsSettings.PREF_KEY_ENABLED)))),
                    RefreshPolicy.none(), PanelStyle.FLAT);
        } catch (Throwable unavailable) {
            try { Log.w("GboardPatches", "Failed to render keypress haptics settings", unavailable); } catch (Throwable ignored) {}
            return unavailableScreen();
        }
    }

    private Screen unavailableScreen() {
        return new Screen(title, badge, title, summary,
                Collections.singletonList(new StatusBlock(errorTitle, errorSummary, StatusTone.WARNING)), Collections.emptyList());
    }

    private static String text(Context c, int id) { return GboardSettingsText.get(c, id); }
}
