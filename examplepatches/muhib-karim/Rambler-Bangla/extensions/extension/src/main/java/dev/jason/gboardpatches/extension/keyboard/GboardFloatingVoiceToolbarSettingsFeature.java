package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Rambler &amp; Voice: 1-tap direct launcher into Rambler's Floating Voice Toolbar
 * &amp; Circular Orb settings ({@code SECTION_VOICE_ORB}).
 */
public final class GboardFloatingVoiceToolbarSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_VOICE_ORB = "voice_orb";

    private final Context textContext;

    public GboardFloatingVoiceToolbarSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_floating_voice_toolbar_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_floating_voice_toolbar_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        return GboardRamblerKeyboardPrefs.readFloatingVoiceToolbarBadge(context);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BOLT;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isVoiceOrbFeatureAvailable();
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, SECTION_VOICE_ORB)) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        String title = text(R.string.gboard_patches_floating_voice_toolbar_title);
        String summary = text(R.string.gboard_patches_floating_voice_toolbar_summary);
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
