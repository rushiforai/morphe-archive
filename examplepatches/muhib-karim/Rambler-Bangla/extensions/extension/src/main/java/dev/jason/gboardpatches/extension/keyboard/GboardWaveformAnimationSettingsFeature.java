package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Rambler &amp; Voice: 1-tap direct launcher into Rambler's Waveform &amp; Orb
 * Animations settings ({@code SECTION_WAVEFORM}).
 */
public final class GboardWaveformAnimationSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_WAVEFORM = "waveform";

    private final Context textContext;

    public GboardWaveformAnimationSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_waveform_animations_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_waveform_animations_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        return GboardRamblerKeyboardPrefs.readWaveformBadge(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.PALETTE;
    }

    @Override
    public String getEntryTone() {
        return "violet";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isWaveformFeatureAvailable();
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, SECTION_WAVEFORM)) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        String title = text(R.string.gboard_patches_waveform_animations_title);
        String summary = text(R.string.gboard_patches_waveform_animations_summary);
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
