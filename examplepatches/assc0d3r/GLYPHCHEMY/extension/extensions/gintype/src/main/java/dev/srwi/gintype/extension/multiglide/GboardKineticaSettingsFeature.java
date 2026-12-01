package dev.srwi.gintype.extension.multiglide;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import dev.srwi.gintype.extension.R;
import dev.srwi.gintype.extension.settings.GboardPatchesFeatureAvailability;
import dev.srwi.gintype.extension.settings.GboardPatchesSettings;
import dev.srwi.gintype.extension.settings.GboardPatchesSettingsContract;
import dev.srwi.gintype.extension.settings.GboardSettingsText;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Sub-page for tuning Kinetica decoder algorithm parameters and resetting them to defaults. */
public final class GboardKineticaSettingsFeature implements GboardPatchesSettingsContract.Feature {

    private static final String TAG = "GboardPatches";
    private static final int BEAM_WIDTH_STEP = 16;
    private static final float FREQ_WEIGHT_FLOOR_STEP = 0.01f;
    private static final float GEO_EXPONENT_STEP = 0.05f;
    private static final float BEAM_FREQ_WEIGHT_STEP = 0.05f;
    private static final float FLOAT_MATCH_EPS = 0.0005f;

    private interface IntSaver {
        boolean save(int value);
    }

    private interface FloatSaver {
        boolean save(float value);
    }

    private final String title;
    private final String summary;
    private final String headerSummary;
    private final String sectionAdaptive;
    private final String adaptiveTitle;
    private final String adaptiveSummary;
    private final String adaptiveSummaryLearning;
    private final String adaptiveSummaryMonitoring;
    private final String adaptiveSummaryAdapted;
    private final String adaptiveManagedSummary;
    private final String adaptiveAdjustedSummary;
    private final String adaptiveDisableTitle;
    private final String adaptiveDisableKeep;
    private final String adaptiveDisableRestore;
    private final String adaptiveResetTitle;
    private final String adaptiveResetSummary;
    private final String adaptiveResetConfirmTitle;
    private final String adaptiveResetConfirmMessage;
    private final String adaptiveResetDone;
    private final String sectionParameters;
    private final String beamWidthTitle;
    private final String beamWidthSummary;
    private final String freqWeightFloorTitle;
    private final String freqWeightFloorSummary;
    private final String geoExponentTitle;
    private final String geoExponentSummary;
    private final String beamFreqWeightTitle;
    private final String beamFreqWeightSummary;
    private final String defaultValueTemplate;
    private final String resetTitle;
    private final String resetSummary;
    private final String resetConfirmTitle;
    private final String resetConfirmMessage;
    private final String resetDone;
    private final String errorTitle;
    private final String errorSummary;

    public GboardKineticaSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_kinetica_title);
        summary = text(context, R.string.gboard_patches_kinetica_summary);
        headerSummary = text(context, R.string.gboard_patches_kinetica_header_summary);
        sectionAdaptive = text(context, R.string.gboard_patches_kinetica_section_adaptive);
        adaptiveTitle = text(context, R.string.gboard_patches_kinetica_adaptive_title);
        adaptiveSummary = text(context, R.string.gboard_patches_kinetica_adaptive_summary);
        adaptiveSummaryLearning =
                text(context, R.string.gboard_patches_kinetica_adaptive_summary_learning);
        adaptiveSummaryMonitoring =
                text(context, R.string.gboard_patches_kinetica_adaptive_summary_monitoring);
        adaptiveSummaryAdapted =
                text(context, R.string.gboard_patches_kinetica_adaptive_summary_adapted);
        adaptiveManagedSummary =
                text(context, R.string.gboard_patches_kinetica_adaptive_managed_summary);
        adaptiveAdjustedSummary =
                text(context, R.string.gboard_patches_kinetica_adaptive_adjusted_summary);
        adaptiveDisableTitle =
                text(context, R.string.gboard_patches_kinetica_adaptive_disable_title);
        adaptiveDisableKeep =
                text(context, R.string.gboard_patches_kinetica_adaptive_disable_keep);
        adaptiveDisableRestore =
                text(context, R.string.gboard_patches_kinetica_adaptive_disable_restore);
        adaptiveResetTitle = text(context, R.string.gboard_patches_kinetica_adaptive_reset_title);
        adaptiveResetSummary =
                text(context, R.string.gboard_patches_kinetica_adaptive_reset_summary);
        adaptiveResetConfirmTitle =
                text(context, R.string.gboard_patches_kinetica_adaptive_reset_confirm_title);
        adaptiveResetConfirmMessage =
                text(context, R.string.gboard_patches_kinetica_adaptive_reset_confirm_message);
        adaptiveResetDone = text(context, R.string.gboard_patches_kinetica_adaptive_reset_done);
        sectionParameters = text(context, R.string.gboard_patches_kinetica_section_parameters);
        beamWidthTitle = text(context, R.string.gboard_patches_multiglide_beam_width_title);
        beamWidthSummary = text(context, R.string.gboard_patches_multiglide_beam_width_summary);
        freqWeightFloorTitle = text(context, R.string.gboard_patches_multiglide_freq_weight_floor_title);
        freqWeightFloorSummary =
                text(context, R.string.gboard_patches_multiglide_freq_weight_floor_summary);
        geoExponentTitle = text(context, R.string.gboard_patches_multiglide_geo_exponent_title);
        geoExponentSummary = text(context, R.string.gboard_patches_multiglide_geo_exponent_summary);
        beamFreqWeightTitle = text(context, R.string.gboard_patches_multiglide_beam_freq_weight_title);
        beamFreqWeightSummary =
                text(context, R.string.gboard_patches_multiglide_beam_freq_weight_summary);
        defaultValueTemplate = text(context, R.string.gboard_patches_multiglide_value_default);
        resetTitle = text(context, R.string.gboard_patches_kinetica_reset_title);
        resetSummary = text(context, R.string.gboard_patches_kinetica_reset_summary);
        resetConfirmTitle = text(context, R.string.gboard_patches_kinetica_reset_confirm_title);
        resetConfirmMessage = text(context, R.string.gboard_patches_kinetica_reset_confirm_message);
        resetDone = text(context, R.string.gboard_patches_kinetica_reset_done);
        errorTitle = text(context, R.string.gboard_patches_multiglide_error_title);
        errorSummary = text(context, R.string.gboard_patches_multiglide_error_summary);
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
                context, GboardPatchesFeatureAvailability.FEATURE_MULTIGLIDE);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) {
                return buildErrorScreen();
            }
            SharedPreferences preferences = GboardPatchesSettings.preferences(host.getContext());
            GboardMultiGlideSettings.ensureDefaults(preferences);
            GboardMultiGlideSettings.syncDecoderConstants(preferences);

            boolean multiGlideEnabled = GboardMultiGlideSettings.readEnabled(preferences);
            boolean adaptiveEnabled = GboardMultiGlideSettings.readAdaptiveTuningEnabled(preferences);
            int beamWidth = GboardMultiGlideSettings.readBeamWidth(preferences);
            float manualFloor = GboardMultiGlideSettings.readFreqWeightFloor(preferences);
            float manualGeo = GboardMultiGlideSettings.readGeoExponent(preferences);
            float adaptiveFloor = GboardMultiGlideSettings.readAdaptiveFreqWeightFloor(preferences);
            float adaptiveGeo = GboardMultiGlideSettings.readAdaptiveGeoExponent(preferences);
            float beamFreqWeight = GboardMultiGlideSettings.readBeamFreqWeight(preferences);
            boolean manualAdaptiveSlidersEnabled = multiGlideEnabled && !adaptiveEnabled;
            boolean floorChanged = Math.abs(adaptiveFloor - manualFloor) >= FLOAT_MATCH_EPS;
            boolean geoChanged = Math.abs(adaptiveGeo - manualGeo) >= FLOAT_MATCH_EPS;
            boolean hasAdaptiveChanges = floorChanged || geoChanged;

            String adaptiveSwitchSummary = adaptiveSummary;
            if (adaptiveEnabled) {
                MultiGlideAdaptiveTuner.Stats stats =
                        MultiGlideAdaptiveTuner.getInstance().getStats(preferences);
                if (hasAdaptiveChanges) {
                    adaptiveSwitchSummary = adaptiveSummaryAdapted;
                } else if (stats.correctionCount < MultiGlideAdaptiveTuner.MIN_CORRECTIONS_TO_TUNE) {
                    adaptiveSwitchSummary = adaptiveSummaryLearning;
                } else {
                    adaptiveSwitchSummary = adaptiveSummaryMonitoring;
                }
            }

            List<GboardPatchesSettingsContract.Row> adaptiveRows = new ArrayList<>(2);
            adaptiveRows.add(new GboardPatchesSettingsContract.SwitchRow(
                    adaptiveTitle,
                    adaptiveSwitchSummary,
                    multiGlideEnabled,
                    adaptiveEnabled,
                    checked -> {
                        if (checked) {
                            if (!GboardMultiGlideSettings.enableAdaptiveTuning(preferences)) {
                                throw new IllegalStateException("Failed to enable adaptive tuning");
                            }
                            GboardPatchesSettingsContract.refresh(host);
                            return;
                        }
                        if (!GboardMultiGlideSettings.hasAdaptiveChanges(preferences)) {
                            if (!GboardMultiGlideSettings.disableAdaptiveTuning(preferences, false)) {
                                throw new IllegalStateException("Failed to disable adaptive tuning");
                            }
                            GboardPatchesSettingsContract.refresh(host);
                            return;
                        }
                        // Revert switch visually until the user picks Keep or Restore in the dialog.
                        GboardPatchesSettingsContract.refresh(host);
                        String keepLabel = String.format(
                                Locale.US,
                                adaptiveDisableKeep,
                                String.format(Locale.US, "%.2f", adaptiveGeo),
                                String.format(Locale.US, "%.2f", adaptiveFloor));
                        String restoreLabel = String.format(
                                Locale.US,
                                adaptiveDisableRestore,
                                String.format(Locale.US, "%.2f", manualGeo),
                                String.format(Locale.US, "%.2f", manualFloor));
                        GboardPatchesSettingsContract.showSingleChoiceDialog(
                                host,
                                adaptiveDisableTitle,
                                new String[] {keepLabel, restoreLabel},
                                new String[] {"keep", "restore"},
                                "keep",
                                choice -> {
                                    boolean keepLearned = "keep".equals(choice);
                                    if (!GboardMultiGlideSettings.disableAdaptiveTuning(
                                            preferences, keepLearned)) {
                                        throw new IllegalStateException(
                                                "Failed to disable adaptive tuning");
                                    }
                                    GboardPatchesSettingsContract.refresh(host);
                                });
                    }));
            if (adaptiveEnabled) {
                adaptiveRows.add(new GboardPatchesSettingsContract.DangerRow(
                        adaptiveResetTitle,
                        adaptiveResetSummary,
                        multiGlideEnabled,
                        () -> {
                            MultiGlideAdaptiveTuner.getInstance()
                                    .resetLearnedParametersAndHistory(preferences);
                            GboardPatchesSettingsContract.refresh(host);
                            GboardPatchesSettingsContract.showMessage(host, adaptiveResetDone);
                        },
                        adaptiveResetConfirmTitle,
                        adaptiveResetConfirmMessage));
            }

            List<GboardPatchesSettingsContract.Row> parameterRows = new ArrayList<>(4);
            parameterRows.add(new GboardPatchesSettingsContract.SelectorRow(
                    beamWidthTitle,
                    beamWidthSummary,
                    formatBeamWidthLabel(beamWidth),
                    multiGlideEnabled,
                    () -> showIntSliderDialog(
                            host,
                            beamWidthTitle,
                            beamWidthSummary,
                            GboardMultiGlideSettings.MIN_BEAM_WIDTH,
                            GboardMultiGlideSettings.MAX_BEAM_WIDTH,
                            BEAM_WIDTH_STEP,
                            GboardMultiGlideSettings.DEFAULT_BEAM_WIDTH,
                            beamWidth,
                            v -> syncAfterSave(preferences,
                                    GboardMultiGlideSettings.writeBeamWidth(preferences, v)))));
            String floorSummary = !adaptiveEnabled
                    ? freqWeightFloorSummary
                    : freqWeightFloorSummary + "\n\n" + (floorChanged
                            ? String.format(
                                    Locale.US,
                                    adaptiveAdjustedSummary,
                                    String.format(Locale.US, "%.2f", manualFloor))
                            : adaptiveManagedSummary);
            String floorBadge = (adaptiveEnabled && floorChanged)
                    ? formatDeltaLabel(manualFloor, adaptiveFloor)
                    : formatFloatLabel(manualFloor, GboardMultiGlideSettings.DEFAULT_FREQ_WEIGHT_FLOOR);
            parameterRows.add(new GboardPatchesSettingsContract.SelectorRow(
                    freqWeightFloorTitle,
                    floorSummary,
                    floorBadge,
                    manualAdaptiveSlidersEnabled,
                    () -> showFloatSliderDialog(
                            host,
                            freqWeightFloorTitle,
                            freqWeightFloorSummary,
                            GboardMultiGlideSettings.MIN_FREQ_WEIGHT_FLOOR,
                            GboardMultiGlideSettings.MAX_FREQ_WEIGHT_FLOOR,
                            FREQ_WEIGHT_FLOOR_STEP,
                            GboardMultiGlideSettings.DEFAULT_FREQ_WEIGHT_FLOOR,
                            manualFloor,
                            v -> syncAfterSave(preferences,
                                    GboardMultiGlideSettings.writeFreqWeightFloor(preferences, v)))));
            String geoSummary = !adaptiveEnabled
                    ? geoExponentSummary
                    : geoExponentSummary + "\n\n" + (geoChanged
                            ? String.format(
                                    Locale.US,
                                    adaptiveAdjustedSummary,
                                    String.format(Locale.US, "%.2f", manualGeo))
                            : adaptiveManagedSummary);
            String geoBadge = (adaptiveEnabled && geoChanged)
                    ? formatDeltaLabel(manualGeo, adaptiveGeo)
                    : formatFloatLabel(manualGeo, GboardMultiGlideSettings.DEFAULT_GEO_EXPONENT);
            parameterRows.add(new GboardPatchesSettingsContract.SelectorRow(
                    geoExponentTitle,
                    geoSummary,
                    geoBadge,
                    manualAdaptiveSlidersEnabled,
                    () -> showFloatSliderDialog(
                            host,
                            geoExponentTitle,
                            geoExponentSummary,
                            GboardMultiGlideSettings.MIN_GEO_EXPONENT,
                            GboardMultiGlideSettings.MAX_GEO_EXPONENT,
                            GEO_EXPONENT_STEP,
                            GboardMultiGlideSettings.DEFAULT_GEO_EXPONENT,
                            manualGeo,
                            v -> syncAfterSave(preferences,
                                    GboardMultiGlideSettings.writeGeoExponent(preferences, v)))));
            parameterRows.add(new GboardPatchesSettingsContract.SelectorRow(
                    beamFreqWeightTitle,
                    beamFreqWeightSummary,
                    formatFloatLabel(beamFreqWeight, GboardMultiGlideSettings.DEFAULT_BEAM_FREQ_WEIGHT),
                    multiGlideEnabled,
                    () -> showFloatSliderDialog(
                            host,
                            beamFreqWeightTitle,
                            beamFreqWeightSummary,
                            GboardMultiGlideSettings.MIN_BEAM_FREQ_WEIGHT,
                            GboardMultiGlideSettings.MAX_BEAM_FREQ_WEIGHT,
                            BEAM_FREQ_WEIGHT_STEP,
                            GboardMultiGlideSettings.DEFAULT_BEAM_FREQ_WEIGHT,
                            beamFreqWeight,
                            v -> syncAfterSave(preferences,
                                    GboardMultiGlideSettings.writeBeamFreqWeight(preferences, v)))));

            List<GboardPatchesSettingsContract.Row> resetRows = Collections.singletonList(
                    new GboardPatchesSettingsContract.DangerRow(
                            resetTitle,
                            resetSummary,
                            true,
                            () -> {
                                GboardMultiGlideSettings.resetDecoderToDefaults(preferences);
                                GboardPatchesSettingsContract.refresh(host);
                                GboardPatchesSettingsContract.showMessage(host, resetDone);
                            },
                            resetConfirmTitle,
                            resetConfirmMessage));

            return new GboardPatchesSettingsContract.Screen(
                    title,
                    null,
                    title,
                    headerSummary,
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(
                                    sectionAdaptive, adaptiveRows),
                            new GboardPatchesSettingsContract.Section(
                                    sectionParameters, parameterRows),
                            new GboardPatchesSettingsContract.Section(
                                    null,
                                    null,
                                    GboardPatchesSettingsContract.SectionStyle.ADVANCED,
                                    resetRows)),
                    adaptiveEnabled
                            ? GboardPatchesSettingsContract.RefreshPolicy.fullScreen(2000L)
                            : GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            try {
                Log.w(TAG, "Failed to render Kinetica settings screen", throwable);
            } catch (Throwable ignored) {
                // Fallback error screen below handles recovery.
            }
            return buildErrorScreen();
        }
    }

    private static boolean syncAfterSave(SharedPreferences preferences, boolean ok) {
        if (ok) {
            GboardMultiGlideSettings.syncDecoderConstants(preferences);
        }
        return ok;
    }

    private void showIntSliderDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            String dialogTitle,
            String description,
            int min,
            int max,
            int step,
            int defaultValue,
            int currentValue,
            IntSaver saver) {
        int totalSteps = Math.max(1, (max - min) / step);
        int initialProgress = GboardMultiGlideSettingsFeature.sliderStepForInt(
                currentValue, min, max, step);
        int defaultProgress = GboardMultiGlideSettingsFeature.sliderStepForInt(
                defaultValue, min, max, step);
        GboardPatchesSettingsContract.showSliderDialog(
                host,
                dialogTitle,
                description,
                totalSteps,
                initialProgress,
                defaultProgress,
                Integer.toString(min),
                Integer.toString(max),
                p -> formatBeamWidthLabel(
                        GboardMultiGlideSettingsFeature.intValueForSliderStep(p, min, max, step)),
                p -> {
                    int value = GboardMultiGlideSettingsFeature.intValueForSliderStep(
                            p, min, max, step);
                    if (!saver.save(value)) {
                        throw new IllegalStateException("Failed to persist " + dialogTitle);
                    }
                });
    }

    private void showFloatSliderDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            String dialogTitle,
            String description,
            float min,
            float max,
            float step,
            float defaultValue,
            float currentValue,
            FloatSaver saver) {
        int totalSteps = Math.max(1, Math.round((max - min) / step));
        int initialProgress = GboardMultiGlideSettingsFeature.sliderStepForFloat(
                currentValue, min, max, step);
        int defaultProgress = GboardMultiGlideSettingsFeature.sliderStepForFloat(
                defaultValue, min, max, step);
        GboardPatchesSettingsContract.showSliderDialog(
                host,
                dialogTitle,
                description,
                totalSteps,
                initialProgress,
                defaultProgress,
                String.format(Locale.US, "%.2f", min),
                String.format(Locale.US, "%.2f", max),
                p -> formatFloatLabel(
                        GboardMultiGlideSettingsFeature.floatValueForSliderStep(
                                p, min, max, step),
                        defaultValue),
                p -> {
                    float value = GboardMultiGlideSettingsFeature.floatValueForSliderStep(
                            p, min, max, step);
                    if (!saver.save(value)) {
                        throw new IllegalStateException("Failed to persist " + dialogTitle);
                    }
                });
    }

    private static String formatDeltaLabel(float baseline, float adapted) {
        float delta = adapted - baseline;
        return String.format(Locale.US, "%.2f (%+.2f)", adapted, delta);
    }

    private String formatBeamWidthLabel(int beamWidth) {
        String num = Integer.toString(beamWidth);
        if (beamWidth == GboardMultiGlideSettings.DEFAULT_BEAM_WIDTH) {
            return String.format(Locale.US, defaultValueTemplate, num);
        }
        return num;
    }

    private String formatFloatLabel(float value, float defaultValue) {
        String num = String.format(Locale.US, "%.2f", value);
        if (Math.abs(value - defaultValue) < FLOAT_MATCH_EPS) {
            return String.format(Locale.US, defaultValueTemplate, num);
        }
        return num;
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                title,
                null,
                title,
                summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle,
                        errorSummary,
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private static String text(Context context, int id) {
        return GboardSettingsText.get(context, id);
    }
}
