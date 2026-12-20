package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardAmoledDarkKeyboardSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardAmoledDarkKeyboardSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_amoled_dark_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_amoled_dark_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.DARK_MODE; }
    @Override public String getEntryTone() { return "violet"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean showRootEntryToggle() { return true; }
    @Override public boolean isAvailable(Context context) { return GboardRamblerKeyboardPrefs.isAmoledFeatureAvailable(); }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null ? null : GboardRamblerKeyboardPrefs.readAmoledDarkKeyboardEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        GboardPatchesSettingsContract.Row row = GboardKeyboardFeatureSupport.toggle(textContext, host,
                R.string.gboard_patches_amoled_dark_enabled_title, R.string.gboard_patches_amoled_dark_enabled_summary,
                true, GboardRamblerKeyboardPrefs.readAmoledDarkKeyboardEnabled(ctx), value -> {
                    GboardRamblerKeyboardPrefs.writeAmoledDarkKeyboardEnabled(ctx, value);
                    GboardPatchesSettingsContract.showMessage(host, GboardKeyboardFeatureSupport.t(textContext,
                            value ? R.string.gboard_patches_amoled_dark_toast_on
                                    : R.string.gboard_patches_amoled_dark_toast_off));
                }).setMasterToggle(true);
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_amoled_dark_title,
                R.string.gboard_patches_amoled_dark_summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_amoled_dark_section),
                        Collections.singletonList(row))));
    }
}
