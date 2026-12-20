package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

public final class GboardLauncherIconSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardLauncherIconSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_launcher_icon_title); }
    @Override public String getEntrySummary() { return GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_launcher_icon_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.VISIBILITY_OFF; }
    @Override public String getEntryTone() { return "amber"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM; }
    @Override public boolean showRootEntryToggle() { return true; }
    @Override public boolean isAvailable(Context context) { return true; }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        GboardPatchesSettingsContract.Row row = GboardKeyboardFeatureSupport.toggle(textContext, host,
                R.string.gboard_patches_launcher_icon_enabled_title, R.string.gboard_patches_launcher_icon_enabled_summary,
                true, GboardRamblerKeyboardPrefs.readHideLauncherIcon(ctx), value -> {
                    boolean ok = GboardRamblerKeyboardPrefs.setLauncherIconHidden(ctx, value);
                    GboardPatchesSettingsContract.showMessage(host, GboardKeyboardFeatureSupport.t(textContext, ok
                            ? (value ? R.string.gboard_patches_launcher_icon_toast_hidden
                                    : R.string.gboard_patches_launcher_icon_toast_shown)
                            : R.string.gboard_patches_launcher_icon_toast_failed));
                }).setMasterToggle(true);
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_launcher_icon_title,
                R.string.gboard_patches_launcher_icon_summary, Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        GboardKeyboardFeatureSupport.t(textContext, R.string.gboard_patches_launcher_icon_section),
                        Collections.singletonList(row))));
    }
}
