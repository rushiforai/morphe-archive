package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches -> Keyboard -> Appearance & Theme: opt-in Google Sans Flex keyboard typography.
 */
public final class GboardGoogleSansSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardGoogleSansSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_google_sans_flex_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_google_sans_flex_summary);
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
        return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable();
    }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null
                ? null
                : GboardRamblerKeyboardPrefs.readGoogleSansFlexEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        String title = text(R.string.gboard_patches_google_sans_flex_title);
        String summary = text(R.string.gboard_patches_google_sans_flex_summary);
        String badge = text(R.string.gboard_patches_header_badge);
        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_google_sans_flex_section),
                        Collections.singletonList(new GboardPatchesSettingsContract.ToggleRow(
                                text(R.string.gboard_patches_google_sans_flex_enabled_title),
                                text(R.string.gboard_patches_google_sans_flex_enabled_summary),
                                true,
                                GboardRamblerKeyboardPrefs.readGoogleSansFlexEnabled(ctx),
                                value -> {
                                    GboardRamblerKeyboardPrefs.writeGoogleSansFlexEnabled(ctx, value);
                                    GboardPatchesSettingsContract.refresh(host);
                                }).setMasterToggle(true)
                                .setRestartRequired(
                                        GboardRamblerKeyboardPrefs.PREF_KEY_GOOGLE_SANS_FLEX_ENABLED)))));
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
