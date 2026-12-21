package dev.jason.gboardpatches.extension.autofill;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Keyboard Tools settings screen for the Autofill Toolbar Button patch. */
public final class GboardAutofillSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardAutofillSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_autofill_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_autofill_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.PERSON;
    }

    @Override
    public String getEntryTone() {
        return "teal";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_AUTOFILL_TOOLBAR_BUTTON);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean enabled = GboardAutofillSettings.isEnabled(ctx);
        boolean fallback = GboardAutofillSettings.isOpenProviderFallbackEnabled(ctx);

        GboardPatchesSettingsContract.ToggleRow enableRow = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_autofill_title),
                text(ctx, R.string.gboard_patches_autofill_summary),
                true,
                enabled,
                value -> GboardAutofillSettings.setEnabled(ctx, value));

        GboardPatchesSettingsContract.ToggleRow fallbackRow = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_autofill_fallback_title),
                text(ctx, R.string.gboard_patches_autofill_fallback_summary),
                true,
                fallback,
                value -> GboardAutofillSettings.setOpenProviderFallbackEnabled(ctx, value));

        GboardPatchesSettingsContract.ActionRow systemSettingsRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_autofill_open_settings_title),
                text(ctx, R.string.gboard_patches_autofill_open_settings_summary),
                true,
                () -> GboardAutofillRuntime.openSystemAutofillSettings(ctx));

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_autofill_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_autofill_title),
                text(ctx, R.string.gboard_patches_autofill_summary),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_autofill_title),
                        Arrays.asList(enableRow, fallbackRow, systemSettingsRow))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
