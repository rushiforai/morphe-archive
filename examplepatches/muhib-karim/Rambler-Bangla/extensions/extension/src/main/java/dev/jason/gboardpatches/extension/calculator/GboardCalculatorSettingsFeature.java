package dev.jason.gboardpatches.extension.calculator;

import android.content.Context;
import android.util.Log;
import java.util.Arrays;
import java.util.Collections;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardCalculatorSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private final String title, summary, headerBadge, enableTitle, enableSummary, sectionFeature,
            sectionUsage, usageTitle, usageSummary, limitsTitle, limitsSummary, errorTitle, errorSummary;

    public GboardCalculatorSettingsFeature(Context ctx) {
        title = text(ctx, R.string.gboard_patches_calculator_title);
        summary = text(ctx, R.string.gboard_patches_calculator_summary);
        headerBadge = text(ctx, R.string.gboard_patches_header_badge);
        enableTitle = text(ctx, R.string.gboard_patches_calculator_enable_title);
        enableSummary = text(ctx, R.string.gboard_patches_calculator_enable_summary);
        sectionFeature = text(ctx, R.string.gboard_patches_calculator_section_feature);
        sectionUsage = text(ctx, R.string.gboard_patches_calculator_section_usage);
        usageTitle = text(ctx, R.string.gboard_patches_calculator_usage_title);
        usageSummary = text(ctx, R.string.gboard_patches_calculator_usage_summary);
        limitsTitle = text(ctx, R.string.gboard_patches_calculator_limits_title);
        limitsSummary = text(ctx, R.string.gboard_patches_calculator_limits_summary);
        errorTitle = text(ctx, R.string.gboard_patches_calculator_error_title);
        errorSummary = text(ctx, R.string.gboard_patches_calculator_error_summary);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return summary; }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_SIMPLE_CALCULATOR);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errorScreen();
            Context ctx = host.getContext();
            return buildScreenForState(GboardCalculatorSettings.readEnabled(ctx), v -> GboardCalculatorSettings.writeEnabled(ctx, v));
        } catch (Throwable t) {
            Log.w(TAG, "Failed to render calculator settings", t);
            return errorScreen();
        }
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(boolean enabled, GboardPatchesSettingsContract.ToggleAction action) {
        return new GboardPatchesSettingsContract.Screen(title, headerBadge, title, summary, Collections.emptyList(), Arrays.asList(
                new GboardPatchesSettingsContract.Section(sectionFeature, Collections.singletonList(
                        new GboardPatchesSettingsContract.ToggleRow(enableTitle, enableSummary, true, enabled, action))),
                new GboardPatchesSettingsContract.Section(sectionUsage, Arrays.asList(
                        new GboardPatchesSettingsContract.InfoRow(usageTitle, usageSummary, true),
                        new GboardPatchesSettingsContract.InfoRow(limitsTitle, limitsSummary, true)))));
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(title, headerBadge, title, summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)), Collections.emptyList());
    }

    private static String text(Context ctx, int id) { return GboardSettingsText.get(ctx, id); }
}
