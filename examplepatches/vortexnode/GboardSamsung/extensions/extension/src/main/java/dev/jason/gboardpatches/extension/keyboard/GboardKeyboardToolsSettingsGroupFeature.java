package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSettingsFeature;

import java.util.Arrays;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.autofill.GboardAutofillSettingsFeature;
import dev.jason.gboardpatches.extension.editingaccesspoints.GboardEditingAccessPointsSettingsFeature;
import dev.jason.gboardpatches.extension.fastaccessbar.GboardFastAccessBarSettingsFeature;
import dev.jason.gboardpatches.extension.calculator.GboardCalculatorSettingsFeature;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettingsFeature;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardCircleToSearchEnterSettingsFeature;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardDisableEnterOneHandedSettingsFeature;
import dev.jason.gboardpatches.extension.hidelongpressaccents.GboardHideLongPressAccentsSettingsFeature;
import dev.jason.gboardpatches.extension.toprownumberhints.GboardTopRowNumberHintsSettingsFeature;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardWhatsAppEnterSettingsFeature;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettingsFeature;
import dev.jason.gboardpatches.extension.ocr.GboardOcrSettingsFeature;
import dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierSettingsFeature;
import dev.jason.gboardpatches.extension.shiftcase.GboardShiftCaseSettingsFeature;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettingsFeature;
import dev.jason.gboardpatches.extension.settings.GboardFeatureGroup;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.splitkeyboard.GboardSplitKeyboardSettingsFeature;
import dev.jason.gboardpatches.extension.swipedismiss.GboardSwipeDismissSettingsFeature;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettingsFeature;
import dev.jason.gboardpatches.extension.websearch.GboardFloatingWebSearchSettingsFeature;

public final class GboardKeyboardToolsSettingsGroupFeature
        implements GboardPatchesSettingsContract.Feature {
    private final GboardFeatureGroup delegate;

    public GboardKeyboardToolsSettingsGroupFeature(Context context) {
        delegate = new GboardFeatureGroup(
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
                        // 1. Typing & Input
                        new GboardShiftCaseSettingsFeature(context),
                        new GboardHideLongPressAccentsSettingsFeature(context),
                        new GboardTopRowNumberHintsSettingsFeature(context),
                        new GboardTextShortcutsSettingsFeature(context),
                        new GboardCursorMagnifierSettingsFeature(context),
                        new GboardKeypressHapticsSettingsFeature(context),
                        new GboardSplitKeyboardSettingsFeature(context),
                        // 2. Enter Key & Quick Actions
                        new GboardLongPressQuickActionsSettingsFeature(context),
                        new GboardWhatsAppEnterSettingsFeature(context),
                        new GboardCircleToSearchEnterSettingsFeature(context),
                        new GboardDisableEnterOneHandedSettingsFeature(context),
                        new GboardSwipeDismissSettingsFeature(context),
                        // 3. Tools & Shortcuts
                        new GboardAutofillSettingsFeature(context),
                        new GboardOcrSettingsFeature(context),
                        new GboardFloatingWebSearchSettingsFeature(context),
                        new GboardCalculatorSettingsFeature(context),
                        new GboardEditingAccessPointsSettingsFeature(context),
                        new GboardSecondToolbarSettingsFeature(context),
                        new GboardFastAccessBarSettingsFeature(context),
                        new GboardManualIncognitoSettingsFeature(context)));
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
