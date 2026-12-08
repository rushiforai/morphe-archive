package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Voice &amp; Smart Input: 1-tap direct launcher into {@code RamblerEnhancementsActivity}
 * (no intermediate duplicate submenu).
 */
public final class GboardRamblerEnhancementsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_HUB = "";

    private final Context textContext;

    public GboardRamblerEnhancementsSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_rambler_hub_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_rambler_hub_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        android.content.SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(context);
        boolean banglaOn = prefs == null || prefs.getBoolean("pref_rambler_bangla_enabled", true);
        return banglaOn ? "Bangla ON" : "Hub";
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.TRANSLATE;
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
        return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable();
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, SECTION_HUB)) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        String title = text(R.string.gboard_patches_rambler_hub_title);
        String summary = text(R.string.gboard_patches_rambler_hub_summary);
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
