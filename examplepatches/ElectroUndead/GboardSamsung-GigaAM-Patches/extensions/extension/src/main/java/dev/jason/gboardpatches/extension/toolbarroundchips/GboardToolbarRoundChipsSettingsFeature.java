package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.content.Context;
import android.util.Log;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Settings screen for adaptive Samsung-style circular icon chips on Gboard's top toolbar
 * and the optional fixed Rambler-style circular background behind the {@code ⊞} menu button.
 */
public final class GboardToolbarRoundChipsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    private final String title;
    private final String summary;
    private final String badge;
    private final String sectionTitle;
    private final String enabledTitle;
    private final String enabledSummary;
    private final String menuGridTitle;
    private final String menuGridSummary;
    private final String smoothSuggestionsTitle;
    private final String smoothSuggestionsSummary;

    public GboardToolbarRoundChipsSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_toolbar_round_chips_title);
        summary = text(context, R.string.gboard_patches_toolbar_round_chips_summary);
        badge = text(context, R.string.gboard_patches_header_badge);
        sectionTitle = text(context, R.string.gboard_patches_toolbar_round_chips_section);
        enabledTitle = text(context, R.string.gboard_patches_toolbar_round_chips_enabled_title);
        enabledSummary = text(context, R.string.gboard_patches_toolbar_round_chips_enabled_summary);
        menuGridTitle = text(context, R.string.gboard_patches_toolbar_round_chips_menu_grid_title);
        menuGridSummary = text(context, R.string.gboard_patches_toolbar_round_chips_menu_grid_summary);
        smoothSuggestionsTitle = text(context, R.string.gboard_patches_smooth_suggestions_title);
        smoothSuggestionsSummary = text(context, R.string.gboard_patches_smooth_suggestions_summary);
    }

    @Override
    public String getEntryTitle() {
        return title;
    }

    @Override
    public String getEntrySummary() {
        return summary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_TOOLBAR_ROUND_CHIPS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) {
                return errorScreen();
            }
            Context context = host.getContext();
            boolean enabled = GboardToolbarRoundChipsSettings.readEnabled(context);
            boolean menuGridEnabled = GboardToolbarRoundChipsSettings.readMenuGridEnabled(context);
            boolean smoothEnabled = GboardToolbarRoundChipsSettings.readSmoothSuggestionsEnabled(context);
            boolean highlightSmooth = GboardNewSettingsHighlight.isItemHighlighted(
                    context, GboardNewSettingsHighlight.ITEM_SMOOTH_SUGGESTIONS);
            boolean liquidGlassActive = dev.jason.gboardpatches.extension.liquidglass
                    .GboardLiquidGlassSettings.isEnabled(context);
            return buildScreenForState(
                    enabled,
                    value -> GboardToolbarRoundChipsSettings.writeEnabled(context, value),
                    menuGridEnabled,
                    value -> GboardToolbarRoundChipsSettings.writeMenuGridEnabled(context, value),
                    smoothEnabled,
                    highlightSmooth,
                    value -> {
                        GboardNewSettingsHighlight.markItemViewed(
                                context, GboardNewSettingsHighlight.ITEM_SMOOTH_SUGGESTIONS);
                        GboardToolbarRoundChipsSettings.writeSmoothSuggestionsEnabled(context, value);
                    },
                    !liquidGlassActive);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to render toolbar round chips settings", failure);
            return errorScreen();
        }
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(
            boolean enabled,
            GboardPatchesSettingsContract.ToggleAction toggleAction,
            boolean menuGridEnabled,
            GboardPatchesSettingsContract.ToggleAction menuGridToggleAction) {
        return buildScreenForState(enabled, toggleAction, menuGridEnabled, menuGridToggleAction,
                GboardToolbarRoundChipsSettings.DEFAULT_SMOOTH_SUGGESTIONS_ENABLED, false, value -> { },
                true);
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(
            boolean enabled,
            GboardPatchesSettingsContract.ToggleAction toggleAction,
            boolean menuGridEnabled,
            GboardPatchesSettingsContract.ToggleAction menuGridToggleAction,
            boolean smoothEnabled,
            boolean highlightSmooth,
            GboardPatchesSettingsContract.ToggleAction smoothToggleAction) {
        return buildScreenForState(enabled, toggleAction, menuGridEnabled, menuGridToggleAction,
                smoothEnabled, highlightSmooth, smoothToggleAction, true);
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(
            boolean enabled,
            GboardPatchesSettingsContract.ToggleAction toggleAction,
            boolean menuGridEnabled,
            GboardPatchesSettingsContract.ToggleAction menuGridToggleAction,
            boolean smoothEnabled,
            boolean highlightSmooth,
            GboardPatchesSettingsContract.ToggleAction smoothToggleAction,
            boolean controlsEnabled) {
        GboardPatchesSettingsContract.ToggleRow smoothRow =
                new GboardPatchesSettingsContract.ToggleRow(
                        smoothSuggestionsTitle,
                        smoothSuggestionsSummary,
                        true,
                        smoothEnabled,
                        smoothToggleAction);
        if (highlightSmooth) {
            smoothRow.setDecoration(
                    new GboardPatchesSettingsContract.RowDecoration().highlightDot(true));
        }
        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        sectionTitle,
                        Arrays.asList(
                                new GboardPatchesSettingsContract.ToggleRow(
                                        enabledTitle,
                                        enabledSummary,
                                        controlsEnabled,
                                        controlsEnabled && enabled,
                                        toggleAction),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        menuGridTitle,
                                        menuGridSummary,
                                        controlsEnabled,
                                        controlsEnabled && menuGridEnabled,
                                        menuGridToggleAction)))));
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        title,
                        summary,
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }
}
