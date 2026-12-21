package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.os.Build;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Standalone Keyboard Layout entry for the Translate input/keyboard rainbow glow. */
public final class GboardTranslateGlowSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context context;

    public GboardTranslateGlowSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_liquid_glass_translate_glow_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_liquid_glass_translate_glow_summary);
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
        return Build.VERSION.SDK_INT >= 33
                && GboardPatchesFeatureAvailability.hasFeature(
                        context, GboardPatchesFeatureAvailability.FEATURE_LIQUID_GLASS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean enabled = GboardLiquidGlassSettings.isTranslateGlowEnabled(ctx);
        String title = text(ctx, R.string.gboard_patches_liquid_glass_translate_glow_title);
        String summary = text(ctx, R.string.gboard_patches_liquid_glass_translate_glow_summary);
        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                title,
                summary,
                true,
                enabled,
                value -> {
                    GboardLiquidGlassSettings.writeTranslateGlow(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });
        return new GboardPatchesSettingsContract.Screen(
                title,
                text(ctx, R.string.gboard_patches_header_badge),
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        title,
                        Collections.singletonList(toggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
