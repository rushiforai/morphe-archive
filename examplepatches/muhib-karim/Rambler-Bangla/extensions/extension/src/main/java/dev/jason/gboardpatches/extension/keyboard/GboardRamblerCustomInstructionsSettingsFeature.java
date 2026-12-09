package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Rambler &amp; Voice: 1-tap direct launcher into Rambler's Custom Instructions screen
 * ({@code SECTION_CUSTOM_INSTRUCTIONS} — default prompt, quick presets, per-app &amp; per-language rules).
 */
public final class GboardRamblerCustomInstructionsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";

    private final Context textContext;

    public GboardRamblerCustomInstructionsSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_custom_instructions_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_custom_instructions_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        return GboardRamblerKeyboardPrefs.readCustomInstructionsBadge(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "indigo";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isCustomInstructionsAvailable();
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, SECTION_CUSTOM_INSTRUCTIONS)) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        String title = text(R.string.gboard_patches_custom_instructions_title);
        String summary = text(R.string.gboard_patches_custom_instructions_summary);
        String badge = text(R.string.gboard_patches_header_badge);
        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
