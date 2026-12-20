package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardRamblerCustomInstructionsSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";
    private final Context textContext;
    public GboardRamblerCustomInstructionsSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_custom_instructions_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_custom_instructions_summary); }
    @Override public String getEntryBadge(Context context) { return GboardRamblerKeyboardPrefs.readCustomInstructionsBadge(context); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.SPARKLE; }
    @Override public String getEntryTone() { return "indigo"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isCustomInstructionsAvailable(); }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        GboardKeyboardFeatureSupport.openRambler(host, textContext, SECTION_CUSTOM_INSTRUCTIONS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return GboardKeyboardFeatureSupport.emptyScreen(textContext,
                R.string.gboard_patches_custom_instructions_title,
                R.string.gboard_patches_custom_instructions_summary);
    }
}
