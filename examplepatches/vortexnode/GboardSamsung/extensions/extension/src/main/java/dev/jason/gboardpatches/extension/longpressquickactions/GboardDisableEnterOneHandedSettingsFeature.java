package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Top-level Keyboard Tools entry for disabling long-press Enter one-handed mode. */
public final class GboardDisableEnterOneHandedSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardDisableEnterOneHandedSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_summary);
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
                context, GboardPatchesFeatureAvailability.FEATURE_LONG_PRESS_QUICK_ACTIONS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardNewSettingsHighlight.markItemViewed(
                ctx, GboardNewSettingsHighlight.ITEM_DISABLE_ENTER_ONE_HANDED);
        boolean enabled = GboardLongPressQuickActionsSettings.isDisableEnterOneHandedEnabled(ctx);
        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_title),
                text(ctx, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_summary),
                true,
                enabled,
                value -> GboardLongPressQuickActionsSettings.writeDisableEnterOneHanded(ctx, value));
        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_title),
                null,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_title),
                        Collections.singletonList(toggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
