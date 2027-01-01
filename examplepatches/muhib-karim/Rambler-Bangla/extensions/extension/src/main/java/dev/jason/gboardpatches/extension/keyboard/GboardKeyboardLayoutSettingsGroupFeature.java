package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.accessibilitylayout.GboardAccessibilityLayoutSettingsFeature;
import dev.jason.gboardpatches.extension.accesspointcount.GboardAccessPointCountSettingsFeature;
import dev.jason.gboardpatches.extension.accesspointvisibility.GboardAccessPointVisibilitySettingsFeature;
import dev.jason.gboardpatches.extension.accesspointsmenu.GboardAccessPointsMenuSettingsFeature;
import dev.jason.gboardpatches.extension.closeproactivesuggestions.GboardCloseProactiveSuggestionsSettingsFeature;
import dev.jason.gboardpatches.extension.hidelongpressaccents.GboardHideLongPressAccentsSettingsFeature;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardFeatureGroup;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.splitkeyboard.GboardSplitKeyboardSettingsFeature;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettingsFeature;
import dev.jason.gboardpatches.extension.zhuyinbottomrow.GboardZhuyinBottomRowWeightSettingsFeature;

public final class GboardKeyboardLayoutSettingsGroupFeature implements GboardPatchesSettingsContract.Feature {
    private final GboardFeatureGroup delegate;

    public GboardKeyboardLayoutSettingsGroupFeature(Context context) {
        delegate = GboardFeatureGroup.withSubSections(
                GboardSettingsText.get(context, R.string.gboard_patches_group_keyboard_layout_title),
                GboardSettingsText.get(context, R.string.gboard_patches_group_keyboard_layout_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_header_badge),
                GboardSettingsText.get(context, R.string.gboard_patches_group_keyboard_header_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_group_keyboard_empty_title),
                GboardSettingsText.get(context, R.string.gboard_patches_group_keyboard_empty_summary),
                Arrays.asList(
                        new GboardFeatureGroup.SubSection(
                                GboardSettingsText.get(context, R.string.gboard_patches_subgroup_toolbar_suggestions),
                                Arrays.asList(
                                        new GboardAccessPointCountSettingsFeature(context),
                                        new GboardAccessPointVisibilitySettingsFeature(context),
                                        new GboardSecondToolbarSettingsFeature(context),
                                        new GboardAccessPointsMenuSettingsFeature(context),
                                        new GboardCloseProactiveSuggestionsSettingsFeature(context),
                                        new GboardSymbolFooterOrderSettingsFeature(context))),
                        new GboardFeatureGroup.SubSection(
                                GboardSettingsText.get(context, R.string.gboard_patches_subgroup_keyboard_layouts),
                                Arrays.asList(
                                        new GboardSplitKeyboardSettingsFeature(context),
                                        new GboardAccessibilityLayoutSettingsFeature(context),
                                        new GboardAkkhorLayoutSettingsFeature(context),
                                        new GboardRidmikBanglaSettingsFeature(context))),
                        new GboardFeatureGroup.SubSection(
                                GboardSettingsText.get(context, R.string.gboard_patches_subgroup_keys_regional),
                                Arrays.asList(
                                        new GboardHideLongPressAccentsSettingsFeature(context),
                                        new GboardEnglishUppercaseToggleSettingsFeature(context),
                                        new GboardLatinGlobeKeyIgnoreIntervalSettingsFeature(context),
                                        new GboardZhuyinBottomRowWeightSettingsFeature(context)))),
                DETAILED_CHILD_CLASSES);
    }

    @Override public String getEntryBadge(Context context) { return delegate.getEntryBadge(context); }
    @Override public String getEntryTitle() { return delegate.getEntryTitle(); }
    @Override public String getEntrySummary() { return delegate.getEntrySummary(); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.KEYBOARD_FILLED; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean isAvailable(Context context) { return delegate.isAvailable(context); }
    @Override public List<GboardPatchesSettingsContract.Feature> getNavigationChildren() { return delegate.getNavigationChildren(); }
    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) { return delegate.buildScreen(host); }

    private static final Set<String> DETAILED_CHILD_CLASSES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "dev.jason.gboardpatches.extension.accesspointcount.GboardAccessPointCountSettingsFeature",
            "dev.jason.gboardpatches.extension.accesspointsmenu.GboardAccessPointsMenuSettingsFeature",
            "dev.jason.gboardpatches.extension.closeproactivesuggestions.GboardCloseProactiveSuggestionsSettingsFeature",
            "dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettingsFeature",
            "dev.jason.gboardpatches.extension.accessibilitylayout.GboardAccessibilityLayoutSettingsFeature",
            "dev.jason.gboardpatches.extension.hidelongpressaccents.GboardHideLongPressAccentsSettingsFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardEnglishUppercaseToggleSettingsFeature",
            "dev.jason.gboardpatches.extension.keyboard.GboardLatinGlobeKeyIgnoreIntervalSettingsFeature",
            "dev.jason.gboardpatches.extension.zhuyinbottomrow.GboardZhuyinBottomRowWeightSettingsFeature")));
}
