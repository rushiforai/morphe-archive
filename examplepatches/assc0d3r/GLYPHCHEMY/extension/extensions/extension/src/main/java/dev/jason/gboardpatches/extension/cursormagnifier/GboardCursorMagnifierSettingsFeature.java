package dev.jason.gboardpatches.extension.cursormagnifier;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardCursorMagnifierSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardCursorMagnifierSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_cursor_magnifier_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_cursor_magnifier_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.SEARCH;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_CURSOR_MAGNIFIER);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean enabled = GboardCursorMagnifierSettings.readEnabled(ctx);
        boolean nearCursor = GboardCursorMagnifierSettings.readPositionMode(ctx)
                == GboardCursorMagnifierSettings.POSITION_NEAR_CURSOR;
        boolean centerLocked = GboardCursorMagnifierSettings.readCenterLocked(ctx);

        GboardPatchesSettingsContract.ToggleRow toggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_cursor_magnifier_title),
                text(ctx, R.string.gboard_patches_cursor_magnifier_summary),
                true,
                enabled,
                value -> {
                    GboardCursorMagnifierSettings.writeEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });
        GboardPatchesSettingsContract.ToggleRow nearCursorToggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_cursor_magnifier_near_cursor_title),
                text(ctx, R.string.gboard_patches_cursor_magnifier_near_cursor_summary),
                enabled,
                nearCursor,
                value -> {
                    GboardCursorMagnifierSettings.writePositionMode(
                            ctx,
                            value
                                    ? GboardCursorMagnifierSettings.POSITION_NEAR_CURSOR
                                    : GboardCursorMagnifierSettings.POSITION_ABOVE_KEYBOARD);
                    GboardPatchesSettingsContract.refresh(host);
                });
        GboardPatchesSettingsContract.ToggleRow centerToggle = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_cursor_magnifier_center_title),
                text(ctx, R.string.gboard_patches_cursor_magnifier_center_summary),
                enabled && !nearCursor,
                centerLocked,
                value -> GboardCursorMagnifierSettings.writeCenterLocked(ctx, value));

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_cursor_magnifier_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_cursor_magnifier_title),
                text(ctx, R.string.gboard_patches_cursor_magnifier_summary),
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(ctx, R.string.gboard_patches_cursor_magnifier_title),
                        Arrays.asList(toggle, nearCursorToggle, centerToggle))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
