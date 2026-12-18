package dev.jason.gboardpatches.extension.hidelongpressaccents;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Top-level Keyboard Tools entry for hiding diacritic/accent long-press popup variants. */
public final class GboardHideLongPressAccentsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardHideLongPressAccentsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_hide_long_press_accents_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_hide_long_press_accents_summary);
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
                context, GboardPatchesFeatureAvailability.FEATURE_HIDE_LONG_PRESS_ACCENTS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean enabled = GboardHideLongPressAccentsSettings.isEnabled(ctx);
        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_hide_long_press_accents_title),
                text(ctx, R.string.gboard_patches_hide_long_press_accents_summary),
                true,
                enabled,
                value -> GboardHideLongPressAccentsSettings.writeEnabled(ctx, value));
        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_hide_long_press_accents_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_hide_long_press_accents_title),
                text(ctx, R.string.gboard_patches_hide_long_press_accents_summary),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_hide_long_press_accents_title),
                        Collections.singletonList(toggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
