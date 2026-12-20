package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardRamblerEnhancementsSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_HUB = "";
    private final Context textContext;
    public GboardRamblerEnhancementsSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_rambler_hub_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_rambler_hub_summary); }

    @Override
    public String getEntryBadge(Context context) {
        SharedPreferences prefs = GboardRamblerKeyboardPrefs.preferencesOrNull(context);
        return prefs == null || prefs.getBoolean("pref_rambler_bangla_enabled", true) ? "Bangla ON" : "Hub";
    }

    @Override public int getEntryIcon() { return GboardPatchesIcons.TRANSLATE; }
    @Override public String getEntryTone() { return "blue"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable(); }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        GboardKeyboardFeatureSupport.openRambler(host, textContext, SECTION_HUB);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return GboardKeyboardFeatureSupport.emptyScreen(textContext,
                R.string.gboard_patches_rambler_hub_title, R.string.gboard_patches_rambler_hub_summary);
    }
}
