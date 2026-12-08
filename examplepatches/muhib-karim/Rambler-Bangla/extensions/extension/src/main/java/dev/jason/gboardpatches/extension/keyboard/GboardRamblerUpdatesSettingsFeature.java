package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.BuildConfig;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → System &amp; Preferences: 1-tap launcher into Rambler Bangla OTA App Updates.
 */
public final class GboardRamblerUpdatesSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_UPDATES = "updates";

    private final Context textContext;

    public GboardRamblerUpdatesSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_app_updates_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_app_updates_summary);
    }

    @Override
    public String getEntryBadge(Context context) {
        String version = BuildConfig.PATCH_VERSION;
        return version == null || version.isEmpty() ? null : "v" + version;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "green";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_SYSTEM;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable();
    }

    @Override
    public void openRootEntry(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, SECTION_UPDATES)) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        String title = text(R.string.gboard_patches_app_updates_title);
        String summary = text(R.string.gboard_patches_app_updates_summary);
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
