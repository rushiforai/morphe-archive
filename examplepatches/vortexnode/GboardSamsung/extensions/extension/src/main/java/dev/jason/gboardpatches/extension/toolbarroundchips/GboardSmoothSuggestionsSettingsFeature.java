package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Top-level Keyboard Layout entry for Smooth suggestion animations. */
public final class GboardSmoothSuggestionsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardSmoothSuggestionsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_smooth_suggestions_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_smooth_suggestions_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SMOOTH_SUGGESTIONS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardNewSettingsHighlight.markItemViewed(ctx, GboardNewSettingsHighlight.ITEM_SMOOTH_SUGGESTIONS);
        boolean enabled = GboardToolbarRoundChipsSettings.readSmoothSuggestionsEnabled(ctx);
        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_smooth_suggestions_title),
                text(ctx, R.string.gboard_patches_smooth_suggestions_summary),
                true,
                enabled,
                value -> GboardToolbarRoundChipsSettings.writeSmoothSuggestionsEnabled(ctx, value));
        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_smooth_suggestions_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_smooth_suggestions_title),
                text(ctx, R.string.gboard_patches_smooth_suggestions_summary),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_smooth_suggestions_title),
                        Collections.singletonList(toggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
