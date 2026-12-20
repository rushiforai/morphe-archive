package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import dev.jason.gboardpatches.extension.BuildConfig;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardRamblerUpdatesSettingsFeature implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_UPDATES = "updates";
    private final Context textContext;
    public GboardRamblerUpdatesSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_app_updates_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_app_updates_summary); }

    @Override
    public String getEntryBadge(Context context) {
        String v = BuildConfig.PATCH_VERSION;
        return v == null || v.isEmpty() ? null : "v" + v;
    }

    @Override public int getEntryIcon() { return GboardPatchesIcons.SPARKLE; }
    @Override public String getEntryTone() { return "green"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable(); }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        GboardKeyboardFeatureSupport.openRambler(host, textContext, SECTION_UPDATES);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        return GboardKeyboardFeatureSupport.emptyScreen(textContext,
                R.string.gboard_patches_app_updates_title, R.string.gboard_patches_app_updates_summary);
    }
}
