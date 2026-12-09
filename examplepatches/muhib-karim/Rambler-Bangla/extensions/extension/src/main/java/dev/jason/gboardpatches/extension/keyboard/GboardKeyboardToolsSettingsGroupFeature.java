package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSettingsFeature;

import java.util.Arrays;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.editingaccesspoints.GboardEditingAccessPointsSettingsFeature;
import dev.jason.gboardpatches.extension.calculator.GboardCalculatorSettingsFeature;
import dev.jason.gboardpatches.extension.cursortrackpad.GboardCursorTrackpadSettingsFeature;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettingsFeature;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettingsFeature;
import dev.jason.gboardpatches.extension.ocr.GboardOcrSettingsFeature;
import dev.jason.gboardpatches.extension.quickinsert.GboardQuickInsertSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardFeatureGroup;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.shiftdelete.GboardShiftDeleteSettingsFeature;
import dev.jason.gboardpatches.extension.swipedismiss.GboardSwipeDismissSettingsFeature;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettingsFeature;
import dev.jason.gboardpatches.extension.websearch.GboardFloatingWebSearchSettingsFeature;

public final class GboardKeyboardToolsSettingsGroupFeature
        implements GboardPatchesSettingsContract.Feature {
    private final GboardFeatureGroup delegate;

    public GboardKeyboardToolsSettingsGroupFeature(Context context) {
        delegate = GboardFeatureGroup.withSubSections(
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_tools_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_tools_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_header_badge),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_header_summary),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_empty_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_group_keyboard_empty_summary),
                Arrays.asList(
                        new GboardFeatureGroup.SubSection(
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_subgroup_snippets_gestures),
                                Arrays.asList(
                                        new GboardTopRowSwipeSettingsFeature(context),
                                        new GboardRowSwipeUndoSettingsFeature(context),
                                        new GboardCursorTrackpadSettingsFeature(context),
                                        new GboardSwipeDismissSettingsFeature(context))),
                        new GboardFeatureGroup.SubSection(
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_subgroup_editing_shortcuts),
                                Arrays.asList(
                                        new GboardLongPressQuickActionsSettingsFeature(context),
                                        new GboardEditingAccessPointsSettingsFeature(context),
                                        new GboardShiftDeleteSettingsFeature(context),
                                        new GboardTranslateAndSpellCheckSettingsFeature(context),
                                        new GboardPerAppAutocorrectSettingsFeature(context))),
                        new GboardFeatureGroup.SubSection(
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_subgroup_utilities_feedback),
                                Arrays.asList(
                                        new GboardManualIncognitoSettingsFeature(context),
                                        new GboardOcrSettingsFeature(context),
                                        new GboardQuickInsertSettingsFeature(context),
                                        new GboardFloatingWebSearchSettingsFeature(context),
                                        new GboardCalculatorSettingsFeature(context),
                                        new GboardKeypressHapticsSettingsFeature(context)))));
    }

    @Override
    public String getEntryBadge(Context context) {
        return delegate.getEntryBadge(context);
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
        return GboardPatchesIcons.BOLT;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD;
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
