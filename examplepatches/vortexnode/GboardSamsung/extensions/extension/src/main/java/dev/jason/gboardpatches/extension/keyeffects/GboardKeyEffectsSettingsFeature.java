package dev.jason.gboardpatches.extension.keyeffects;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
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
        GboardNewSettingsHighlight.markItemViewed(ctx, GboardNewSettingsHighlight.ITEM_KEY_EFFECTS);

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

        GboardPatchesSettingsContract.ActionRow intensityRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_key_effects_intensity_title),
                intensity + "%",
                true,
                () -> host.submit(h -> h.showSliderDialog(
                        text(ctx, R.string.gboard_patches_key_effects_intensity_title),
                        20,
                        100,
                        GboardKeyEffectsSettings.DEFAULT_EFFECT_INTENSITY,
                        intensity,
                        null,
                        value -> {
                            GboardKeyEffectsSettings.writeEffectIntensity(ctx, value);
                            h.refresh();
                        })));

        GboardPatchesSettingsContract.ActionRow resetRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_reset_section_title),
                text(ctx, R.string.gboard_patches_reset_section_summary),
                true,
                false,
                () -> dev.jason.gboardpatches.extension.settings.GboardPatchesResetManager
                        .showResetConfirmDialog(
                                host,
                                text(ctx, R.string.gboard_patches_reset_section_confirm_title),
                                text(ctx, R.string.gboard_patches_reset_section_confirm_message),
                                text(ctx, R.string.gboard_patches_reset_confirm_action),
                                text(ctx, R.string.gboard_patches_reset_cancel_action),
                                () -> {
                                    dev.jason.gboardpatches.extension.settings
                                            .GboardPatchesResetManager.resetKeyEffects(ctx);
                                    GboardPatchesSettingsContract.refresh(host);
                                    GboardPatchesSettingsContract.showMessage(
                                            host, text(ctx, R.string.gboard_patches_reset_section_done));
                                }));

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
                                Arrays.asList(studioRow, intensityRow, resetRow))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
