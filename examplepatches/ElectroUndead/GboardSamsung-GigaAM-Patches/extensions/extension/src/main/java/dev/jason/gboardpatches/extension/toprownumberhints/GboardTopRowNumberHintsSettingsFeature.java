package dev.jason.gboardpatches.extension.toprownumberhints;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Top-level Keyboard Tools entry for top-row digit corner hints. */
public final class GboardTopRowNumberHintsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardTopRowNumberHintsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_top_row_number_hints_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_top_row_number_hints_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.KEYBOARD;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_NUMBER_HINTS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean enabled = GboardTopRowNumberHintsSettings.isEnabled(ctx);
        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_top_row_number_hints_title),
                text(ctx, R.string.gboard_patches_top_row_number_hints_summary),
                true,
                enabled,
                value -> GboardTopRowNumberHintsSettings.writeEnabled(ctx, value));
        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_top_row_number_hints_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_top_row_number_hints_title),
                text(ctx, R.string.gboard_patches_top_row_number_hints_summary),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_top_row_number_hints_title),
                        Collections.singletonList(toggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
