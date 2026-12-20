package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardGoogleSansSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardGoogleSansSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_google_sans_flex_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_google_sans_flex_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.PALETTE; }
    @Override public String getEntryTone() { return "violet"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable(); }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null ? null : GboardRamblerKeyboardPrefs.readGoogleSansFlexEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        GboardPatchesSettingsContract.Row row = GboardKeyboardFeatureSupport.toggle(textContext, host,
                R.string.gboard_patches_google_sans_flex_enabled_title, R.string.gboard_patches_google_sans_flex_enabled_summary,
                true, GboardRamblerKeyboardPrefs.readGoogleSansFlexEnabled(ctx),
                value -> GboardRamblerKeyboardPrefs.writeGoogleSansFlexEnabled(ctx, value))
                .setMasterToggle(true)
                .setRestartRequired(GboardRamblerKeyboardPrefs.PREF_KEY_GOOGLE_SANS_FLEX_ENABLED);
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_google_sans_flex_title,
                R.string.gboard_patches_google_sans_flex_summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_google_sans_flex_section),
                        Collections.singletonList(row))));
    }
}
