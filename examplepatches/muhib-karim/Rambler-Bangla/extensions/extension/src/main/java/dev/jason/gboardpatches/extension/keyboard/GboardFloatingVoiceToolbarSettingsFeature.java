package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardFloatingVoiceToolbarSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_VOICE_ORB = "voice_orb";
    private final Context textContext;
    public GboardFloatingVoiceToolbarSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_floating_voice_toolbar_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_floating_voice_toolbar_summary); }
    @Override public String getEntryBadge(Context context) { return GboardRamblerKeyboardPrefs.readFloatingVoiceToolbarBadge(context); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "blue"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isVoiceOrbFeatureAvailable(); }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        GboardKeyboardFeatureSupport.openRambler(host, textContext, SECTION_VOICE_ORB);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return GboardKeyboardFeatureSupport.emptyScreen(textContext,
                R.string.gboard_patches_floating_voice_toolbar_title,
                R.string.gboard_patches_floating_voice_toolbar_summary);
    }
}
