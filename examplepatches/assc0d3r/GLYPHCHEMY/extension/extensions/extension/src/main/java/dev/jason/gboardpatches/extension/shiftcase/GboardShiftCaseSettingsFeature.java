package dev.jason.gboardpatches.extension.shiftcase;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardShiftCaseSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardShiftCaseSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_shift_case_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_shift_case_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.KEYBOARD;
    }

    @Override
    public String getEntryTone() {
        return "purple";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SHIFT_CASE_CYCLING);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean enabled = GboardShiftCaseSettings.readEnabled(ctx);
        boolean selectionOnly = GboardShiftCaseSettings.readSelectionOnly(ctx);
        String mode = GboardShiftCaseSettings.readMode(ctx);
        boolean cycleSelected = GboardShiftCaseSettings.MODE_CYCLE.equals(mode);
        boolean capitalizeSelected = GboardShiftCaseSettings.MODE_CAPITALIZE.equals(mode);

        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_shift_case_title),
                text(ctx, R.string.gboard_patches_shift_case_summary),
                true,
                enabled,
                value -> {
                    GboardShiftCaseSettings.writeEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });

        GboardPatchesSettingsContract.ToggleRow selectionOnlyToggle =
                new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_shift_case_selection_only_title),
                        text(ctx, R.string.gboard_patches_shift_case_selection_only_summary),
                        enabled,
                        selectionOnly,
                        value -> GboardShiftCaseSettings.writeSelectionOnly(ctx, value));

        GboardPatchesSettingsContract.ToggleRow cycleOption =
                new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_shift_case_mode_cycle_title),
                        text(ctx, R.string.gboard_patches_shift_case_mode_cycle_summary),
                        enabled,
                        cycleSelected,
                        value -> GboardShiftCaseSettings.writeMode(ctx,
                                value ? GboardShiftCaseSettings.MODE_CYCLE
                                        : GboardShiftCaseSettings.MODE_CAPITALIZE));

        GboardPatchesSettingsContract.ToggleRow capitalizeOption =
                new GboardPatchesSettingsContract.ToggleRow(
                        text(ctx, R.string.gboard_patches_shift_case_mode_cap_title),
                        text(ctx, R.string.gboard_patches_shift_case_mode_cap_summary),
                        enabled,
                        capitalizeSelected,
                        value -> GboardShiftCaseSettings.writeMode(ctx,
                                value ? GboardShiftCaseSettings.MODE_CAPITALIZE
                                        : GboardShiftCaseSettings.MODE_CYCLE));

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_shift_case_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_shift_case_title),
                text(ctx, R.string.gboard_patches_shift_case_summary),
                Collections.emptyList(),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_shift_case_title),
                                Arrays.asList(toggle, selectionOnlyToggle)),
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_shift_case_mode_section),
                                Arrays.asList(cycleOption, capitalizeOption))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
