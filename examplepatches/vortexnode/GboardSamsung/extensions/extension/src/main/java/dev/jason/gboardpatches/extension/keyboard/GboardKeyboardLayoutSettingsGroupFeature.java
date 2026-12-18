package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Arrays;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.accesspointcount.GboardAccessPointCountSettingsFeature;
import dev.jason.gboardpatches.extension.keyeffects.GboardCustomSoundsSettingsFeature;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettingsFeature;
import dev.jason.gboardpatches.extension.toolbarroundchips.GboardSmoothSuggestionsSettingsFeature;
import dev.jason.gboardpatches.extension.toolbarroundchips.GboardToolbarRoundChipsSettingsFeature;
import dev.jason.gboardpatches.extension.closeproactivesuggestions.GboardCloseProactiveSuggestionsSettingsFeature;
import dev.jason.gboardpatches.extension.disablegifsstickers.GboardDisableGifsStickersSettingsFeature;
import dev.jason.gboardpatches.extension.customtheme.GboardCustomThemeSettingsFeature;
import dev.jason.gboardpatches.extension.frostedglass.GboardAmoledBlackSettingsFeature;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettingsFeature;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettingsFeature;
import dev.jason.gboardpatches.extension.liquidglass.GboardTranslateGlowSettingsFeature;
import dev.jason.gboardpatches.extension.roundedkeyboard.GboardRoundedKeyboardSettingsFeature;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardFeatureGroup;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettingsFeature;
import dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettingsFeature;
import dev.jason.gboardpatches.extension.splitkeyboard.GboardSplitKeyboardSettingsFeature;

public final class GboardKeyboardLayoutSettingsGroupFeature
        implements GboardPatchesSettingsContract.Feature {
    private final GboardFeatureGroup delegate;

    public GboardKeyboardLayoutSettingsGroupFeature(Context context) {
        delegate = new GboardFeatureGroup(
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_layout_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_layout_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_header_badge),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_header_summary),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_empty_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_empty_summary),
                Arrays.asList(
                        // 1. Themes & Glass
                        new GboardLiquidGlassSettingsFeature(context),
                        new GboardTranslateGlowSettingsFeature(context),
                        new GboardFrostedGlassSettingsFeature(context),
                        new GboardAmoledBlackSettingsFeature(context),
                        new GboardCustomThemeSettingsFeature(context),
                        // 2. Toolbars & Suggestions
                        new GboardSecondToolbarSettingsFeature(context),
                        new GboardToolbarRoundChipsSettingsFeature(context),
                        new GboardSmoothSuggestionsSettingsFeature(context),
                        new GboardAccessPointCountSettingsFeature(context),
                        new GboardCloseProactiveSuggestionsSettingsFeature(context),
                        new GboardDisableGifsStickersSettingsFeature(context),
                        // 3. Layout & Shape
                        new GboardRoundedKeyboardSettingsFeature(context),
                        new GboardSplitKeyboardSettingsFeature(context),
                        new GboardSpacebarLogoSettingsFeature(context),
                        new GboardSymbolFooterOrderSettingsFeature(context),
                        // 4. Effects & Sounds
                        new GboardKeyEffectsSettingsFeature(context),
                        new GboardCustomSoundsSettingsFeature(context)));
    }

    @Override
    public String getEntryTitle() {
        return delegate.getEntryTitle();
    }

    @Override
    public String getEntrySummary() {
        return delegate.getEntrySummary();
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.KEYBOARD_FILLED;
    }

    @Override
    public String getEntryTone() {
        return "green";
    }

    @Override
    public boolean isAvailable(Context context) {
        return delegate.isAvailable(context);
    }

    @Override
    public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() {
        return delegate.getNavigationChildren();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        return delegate.buildScreen(host);
    }
}
