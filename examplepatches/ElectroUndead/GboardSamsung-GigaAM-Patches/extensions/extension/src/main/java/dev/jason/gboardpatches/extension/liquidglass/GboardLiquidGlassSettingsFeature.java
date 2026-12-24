package dev.jason.gboardpatches.extension.liquidglass;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Settings screen for Liquid Glass Keys. */
public final class GboardLiquidGlassSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";

    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String errorTitle;
    private final String errorSummary;
    private final String sectionTitle;
    private final String enabledTitle;
    private final String enabledSummary;
    private final String compatibilityTitle;
    private final String compatibilitySummary;
    private final String lensTitle;
    private final String lensSummary;
    private final String jellyTitle;
    private final String jellySummary;
    private final String tiltTitle;
    private final String tiltSummary;
    private final String denseGridTitle;
    private final String denseGridSummary;
    private final String releaseClickTitle;
    private final String releaseClickSummary;
    private final String releaseClickStrengthTitle;
    private final String releaseClickStrengthSummary;
    private final String frostTitle;
    private final String frostSummary;
    private final String backdropOpacityTitle;
    private final String backdropOpacitySummary;
    private final String popupOpacityEnabledTitle;
    private final String popupOpacityEnabledSummary;
    private final String popupOpacityTitle;
    private final String popupOpacitySummary;
    private final String thicknessTitle;
    private final String thicknessSummary;
    private final String depthTitle;
    private final String depthSummary;
    private final String refractionTitle;
    private final String refractionSummary;
    private final String squishTitle;
    private final String squishSummary;
    private final String edgeTitle;
    private final String edgeSummary;
    private final String tintTitle;
    private final String tintSummary;
    private final String dispersionTitle;
    private final String dispersionSummary;
    private final String resetTitle;
    private final String resetSummary;
    private final String resetDoneMessage;

    public GboardLiquidGlassSettingsFeature(Context context) {
        entryTitle = text(context, R.string.gboard_patches_liquid_glass_title);
        entrySummary = text(context, R.string.gboard_patches_liquid_glass_summary);
        headerBadge = text(context, R.string.gboard_patches_header_badge);
        errorTitle = text(context, R.string.gboard_patches_liquid_glass_error_title);
        errorSummary = text(context, R.string.gboard_patches_liquid_glass_error_summary);
        sectionTitle = text(context, R.string.gboard_patches_liquid_glass_section);
        enabledTitle = text(context, R.string.gboard_patches_liquid_glass_enabled_title);
        enabledSummary = text(context, R.string.gboard_patches_liquid_glass_enabled_summary);
        compatibilityTitle = text(context, R.string.gboard_patches_liquid_glass_compatibility_title);
        compatibilitySummary = text(context, R.string.gboard_patches_liquid_glass_compatibility_summary);
        lensTitle = text(context, R.string.gboard_patches_liquid_glass_lens_title);
        lensSummary = text(context, R.string.gboard_patches_liquid_glass_lens_summary);
        jellyTitle = text(context, R.string.gboard_patches_liquid_glass_jelly_title);
        jellySummary = text(context, R.string.gboard_patches_liquid_glass_jelly_summary);
        tiltTitle = text(context, R.string.gboard_patches_liquid_glass_tilt_title);
        tiltSummary = text(context, R.string.gboard_patches_liquid_glass_tilt_summary);
        denseGridTitle = text(context, R.string.gboard_patches_liquid_glass_dense_grid_title);
        denseGridSummary = text(context, R.string.gboard_patches_liquid_glass_dense_grid_summary);
        releaseClickTitle = text(context, R.string.gboard_patches_liquid_glass_release_click_title);
        releaseClickSummary = text(context, R.string.gboard_patches_liquid_glass_release_click_summary);
        releaseClickStrengthTitle = text(context, R.string.gboard_patches_liquid_glass_release_click_strength_title);
        releaseClickStrengthSummary = text(context, R.string.gboard_patches_liquid_glass_release_click_strength_summary);
        frostTitle = text(context, R.string.gboard_patches_liquid_glass_frost_title);
        frostSummary = text(context, R.string.gboard_patches_liquid_glass_frost_summary);
        backdropOpacityTitle = text(context, R.string.gboard_patches_liquid_glass_backdrop_opacity_title);
        backdropOpacitySummary = text(context, R.string.gboard_patches_liquid_glass_backdrop_opacity_summary);
        popupOpacityEnabledTitle = text(context, R.string.gboard_patches_liquid_glass_popup_opacity_enabled_title);
        popupOpacityEnabledSummary = text(context, R.string.gboard_patches_liquid_glass_popup_opacity_enabled_summary);
        popupOpacityTitle = text(context, R.string.gboard_patches_liquid_glass_popup_opacity_title);
        popupOpacitySummary = text(context, R.string.gboard_patches_liquid_glass_popup_opacity_summary);
        thicknessTitle = text(context, R.string.gboard_patches_liquid_glass_thickness_title);
        thicknessSummary = text(context, R.string.gboard_patches_liquid_glass_thickness_summary);
        depthTitle = text(context, R.string.gboard_patches_liquid_glass_depth_title);
        depthSummary = text(context, R.string.gboard_patches_liquid_glass_depth_summary);
        refractionTitle = text(context, R.string.gboard_patches_liquid_glass_refraction_title);
        refractionSummary = text(context, R.string.gboard_patches_liquid_glass_refraction_summary);
        squishTitle = text(context, R.string.gboard_patches_liquid_glass_squish_title);
        squishSummary = text(context, R.string.gboard_patches_liquid_glass_squish_summary);
        edgeTitle = text(context, R.string.gboard_patches_liquid_glass_edge_title);
        edgeSummary = text(context, R.string.gboard_patches_liquid_glass_edge_summary);
        tintTitle = text(context, R.string.gboard_patches_liquid_glass_tint_title);
        tintSummary = text(context, R.string.gboard_patches_liquid_glass_tint_summary);
        dispersionTitle = text(context, R.string.gboard_patches_liquid_glass_dispersion_title);
        dispersionSummary = text(context, R.string.gboard_patches_liquid_glass_dispersion_summary);
        resetTitle = text(context, R.string.gboard_patches_liquid_glass_reset_title);
        resetSummary = text(context, R.string.gboard_patches_liquid_glass_reset_summary);
        resetDoneMessage = text(context, R.string.gboard_patches_liquid_glass_reset_done);
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && GboardPatchesFeatureAvailability.hasFeature(
                        context, GboardPatchesFeatureAvailability.FEATURE_LIQUID_GLASS);
    }

    @Override
    public void onVisible(GboardPatchesSettingsContract.FeatureHost host) {
        if (host instanceof Activity activity) {
            activity.runOnUiThread(() -> GboardLiquidGlassWarningDialog.show(activity));
        }
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) {
                return errorScreen();
            }
            Context context = host.getContext();
            SharedPreferences preferences = GboardPatchesSettings.preferences(context);
            GboardLiquidGlassSettings.ensureDefaults(preferences);
            boolean enabled = GboardLiquidGlassSettings.readEnabled(preferences);
            boolean lensEnabled = GboardLiquidGlassSettings.readLensEnabled(preferences);
            boolean jellyEnabled = GboardLiquidGlassSettings.readJellyEnabled(preferences);
            boolean tiltEnabled = GboardLiquidGlassSettings.readTiltLightEnabled(preferences);
            boolean denseGridEnabled = GboardLiquidGlassSettings.readDenseGrid(preferences);
            int frostPct = GboardLiquidGlassSettings.readFrost(preferences);
            int backdropOpacityPct = GboardLiquidGlassSettings.readBackdropOpacity(preferences);
            boolean popupOpacityEnabled = GboardLiquidGlassSettings.readPopupOpacityEnabled(preferences);
            int popupOpacityPct = GboardLiquidGlassSettings.readPopupOpacity(preferences);
            int thicknessPct = GboardLiquidGlassSettings.readThickness(preferences);
            int depthPct = GboardLiquidGlassSettings.readDepth(preferences);
            int refractionPct = GboardLiquidGlassSettings.readRefraction(preferences);
            int squishPct = GboardLiquidGlassSettings.readPressSquish(preferences);
            int edgePct = GboardLiquidGlassSettings.readEdgeIntensity(preferences);
            int tintPct = GboardLiquidGlassSettings.readTintIntensity(preferences);
            int dispPct = GboardLiquidGlassSettings.readDispersion(preferences);

            List<GboardPatchesSettingsContract.Row> rows = new ArrayList<>();
            GboardPatchesSettingsContract.ToggleRow enableRow =
                    new GboardPatchesSettingsContract.ToggleRow(
                            enabledTitle, enabledSummary, true, enabled, value -> {
                                GboardNewSettingsHighlight.markItemViewed(
                                        context, GboardNewSettingsHighlight.ITEM_LIQUID_GLASS);
                                if (!GboardLiquidGlassSettings.writeEnabled(context, value)) {
                                    Log.w(TAG, "Failed to persist liquid glass state");
                                }
                                GboardPatchesSettingsContract.refresh(host);
                                requestRestart(host);
                            });
            if (GboardNewSettingsHighlight.isItemHighlighted(
                    context, GboardNewSettingsHighlight.ITEM_LIQUID_GLASS)) {
                enableRow.setDecoration(new GboardPatchesSettingsContract.RowDecoration().highlightDot(true));
            }
            rows.add(enableRow);
            rows.add(new GboardPatchesSettingsContract.InfoRow(
                    compatibilityTitle, compatibilitySummary, true));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    lensTitle, lensSummary, enabled && Build.VERSION.SDK_INT >= 33, lensEnabled, value -> {
                        GboardLiquidGlassSettings.writeLensEnabled(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    jellyTitle, jellySummary, enabled, jellyEnabled, value -> {
                        GboardLiquidGlassSettings.writeJellyEnabled(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    tiltTitle, tiltSummary, enabled && Build.VERSION.SDK_INT >= 33, tiltEnabled, value -> {
                        GboardLiquidGlassSettings.writeTiltLightEnabled(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    denseGridTitle, denseGridSummary, enabled, denseGridEnabled, value -> {
                        GboardLiquidGlassSettings.writeDenseGrid(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    frostTitle, frostSummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    frostPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeFrost(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    backdropOpacityTitle, backdropOpacitySummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    backdropOpacityPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeBackdropOpacity(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    popupOpacityEnabledTitle, popupOpacityEnabledSummary, enabled, popupOpacityEnabled, value -> {
                        GboardLiquidGlassSettings.writePopupOpacityEnabled(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    popupOpacityTitle, popupOpacitySummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    popupOpacityPct, enabled && popupOpacityEnabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writePopupOpacity(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    thicknessTitle, thicknessSummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    thicknessPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeThickness(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    depthTitle, depthSummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    depthPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeDepth(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    refractionTitle, refractionSummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    refractionPct, enabled && Build.VERSION.SDK_INT >= 33, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeRefraction(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    squishTitle, squishSummary,
                    GboardLiquidGlassSettings.MIN_PERCENT, GboardLiquidGlassSettings.MAX_PERCENT, 1,
                    squishPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writePressSquish(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    edgeTitle, edgeSummary,
                    GboardLiquidGlassSettings.MIN_EDGE_INTENSITY, GboardLiquidGlassSettings.MAX_EDGE_INTENSITY, 1,
                    edgePct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeEdgeIntensity(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    tintTitle, tintSummary,
                    GboardLiquidGlassSettings.MIN_TINT_INTENSITY, GboardLiquidGlassSettings.MAX_TINT_INTENSITY, 1,
                    tintPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeTintIntensity(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.SliderRow(
                    dispersionTitle, dispersionSummary,
                    GboardLiquidGlassSettings.MIN_DISPERSION, GboardLiquidGlassSettings.MAX_DISPERSION, 1,
                    dispPct, enabled, value -> value + "%", value -> {
                        GboardLiquidGlassSettings.writeDispersion(context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            rows.add(new GboardPatchesSettingsContract.ActionRow(
                    resetTitle, resetSummary, true, false, () -> {
                        GboardLiquidGlassSettings.resetToDefaults(context);
                        GboardPatchesSettingsContract.refresh(host);
                        GboardPatchesSettingsContract.showMessage(host, resetDoneMessage);
                    }));

            return new GboardPatchesSettingsContract.Screen(
                    entryTitle,
                    headerBadge,
                    entryTitle,
                    "",
                    Collections.emptyList(),
                    Collections.singletonList(
                            new GboardPatchesSettingsContract.Section(sectionTitle, rows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render liquid glass settings", throwable);
            return errorScreen();
        }
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle,
                        errorSummary,
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private static void requestRestart(GboardPatchesSettingsContract.FeatureHost host) {
        if (host instanceof GboardPatchesSettingsContract.Host) {
            try {
                ((GboardPatchesSettingsContract.Host) host).requestTargetRestart();
            } catch (Throwable ignored) {
                // The next keyboard lifecycle still picks up the persisted value.
            }
        }
    }
}
