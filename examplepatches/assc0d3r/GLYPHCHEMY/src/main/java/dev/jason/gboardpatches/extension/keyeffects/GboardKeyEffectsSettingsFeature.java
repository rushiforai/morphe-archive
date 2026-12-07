package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Keyboard Layout screen for Samsung Keys Cafe-inspired 2-layer Visual Key Press Effects:
 * - One-tap master toggle at the top
 * - Full live-animated Keys Cafe studio (underlay preview + Keyboard & Key color tabs +
 *   independent 4-color palettes + visual HSV picker)
 * - Effect intensity slider
 */
public final class GboardKeyEffectsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardKeyEffectsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_key_effects_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_key_effects_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SPARKLE;
    }

    @Override
    public String getEntryTone() {
        return "purple";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();

        boolean masterEnabled = GboardKeyEffectsSettings.isEffectsMasterEnabled(ctx);
        int intensity = GboardKeyEffectsSettings.getEffectIntensity(ctx);

        GboardPatchesSettingsContract.ToggleRow masterRow = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_key_effects_enable_title),
                text(ctx, R.string.gboard_patches_key_effects_enable_summary),
                true,
                masterEnabled,
                value -> {
                    GboardKeyEffectsSettings.writeEffectsMasterEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });

        GboardPatchesSettingsContract.CustomViewRow studioRow =
                new GboardPatchesSettingsContract.CustomViewRow(GboardKeyEffectsStudioView::create);

        GboardPatchesSettingsContract.SliderRow intensityRow =
                new GboardPatchesSettingsContract.SliderRow(
                text(ctx, R.string.gboard_patches_key_effects_intensity_title),
                intensity + "%",
                20,
                100,
                1,
                intensity,
                true,
                value -> value + "%",
                value -> {
                    GboardKeyEffectsSettings.writeEffectIntensity(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_key_effects_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_key_effects_title),
                text(ctx, R.string.gboard_patches_key_effects_summary),
                Collections.emptyList(),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_key_effects_title),
                                Collections.singletonList(masterRow)),
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_key_effects_section_visual),
                                Arrays.asList(studioRow, intensityRow))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
