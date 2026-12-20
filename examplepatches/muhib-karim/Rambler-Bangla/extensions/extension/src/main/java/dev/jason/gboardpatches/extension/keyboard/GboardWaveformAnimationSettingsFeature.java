package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardWaveformAnimationSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_WAVEFORM = "waveform";
    private final Context textContext;
    public GboardWaveformAnimationSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_waveform_animations_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_waveform_animations_summary); }
    @Override public String getEntryBadge(Context context) { return GboardRamblerKeyboardPrefs.readWaveformBadge(context); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.PALETTE; }
    @Override public String getEntryTone() { return "violet"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isWaveformFeatureAvailable(); }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        GboardKeyboardFeatureSupport.openRambler(host, textContext, SECTION_WAVEFORM);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return GboardKeyboardFeatureSupport.emptyScreen(textContext,
                R.string.gboard_patches_waveform_animations_title,
                R.string.gboard_patches_waveform_animations_summary);
    }
}
