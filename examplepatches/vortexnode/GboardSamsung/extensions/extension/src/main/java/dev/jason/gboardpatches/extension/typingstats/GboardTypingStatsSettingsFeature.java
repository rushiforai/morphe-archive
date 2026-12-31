package dev.jason.gboardpatches.extension.typingstats;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardNewSettingsHighlight;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Root Patches screen for Typing Statistics & Typo Analyze (Samsung Keys Cafe-inspired).
 */
public final class GboardTypingStatsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {

    private final Context context;

    public GboardTypingStatsSettingsFeature(Context context) {
        this.context = context;
    }

    @Override
    public String getEntryTitle() {
        return text(context, R.string.gboard_patches_typing_stats_title);
    }

    @Override
    public String getEntrySummary() {
        return text(context, R.string.gboard_patches_typing_stats_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.BOLT;
    }

    @Override
    public String getEntryTone() {
        return "teal";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_TYPING_STATS);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        GboardNewSettingsHighlight.markItemViewed(ctx, GboardNewSettingsHighlight.ITEM_TYPING_STATS);

        boolean enabled = GboardTypingStatsSettings.isEnabled(ctx);

        GboardPatchesSettingsContract.ToggleRow enableRow = new GboardPatchesSettingsContract.ToggleRow(
                text(ctx, R.string.gboard_patches_typing_stats_enable_title),
                text(ctx, R.string.gboard_patches_typing_stats_enable_summary),
                true,
                enabled,
                value -> {
                    GboardTypingStatsSettings.writeEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                });

        GboardPatchesSettingsContract.CustomViewRow dashboardRow =
                new GboardPatchesSettingsContract.CustomViewRow(h -> GboardTypingStatsDashboardView.create(h.getContext()));

        GboardPatchesSettingsContract.ActionRow resetRow = new GboardPatchesSettingsContract.ActionRow(
                text(ctx, R.string.gboard_patches_typing_stats_reset_title),
                text(ctx, R.string.gboard_patches_typing_stats_reset_summary),
                true,
                () -> new android.app.AlertDialog.Builder(ctx)
                        .setTitle(text(ctx, R.string.gboard_patches_typing_stats_reset_title))
                        .setMessage(text(ctx, R.string.gboard_patches_typing_stats_reset_confirm))
                        .setPositiveButton(text(ctx, R.string.gboard_patches_typing_stats_reset_title), (d, w) -> {
                            GboardTypingStatsSettings.resetAll(ctx);
                            GboardPatchesSettingsContract.refresh(host);
                        })
                        .setNegativeButton(text(ctx, R.string.gboard_patches_dialog_cancel), null)
                        .show());

        return new GboardPatchesSettingsContract.Screen(
                text(ctx, R.string.gboard_patches_typing_stats_title),
                text(ctx, R.string.gboard_patches_header_badge),
                text(ctx, R.string.gboard_patches_typing_stats_title),
                text(ctx, R.string.gboard_patches_typing_stats_summary),
                Collections.emptyList(),
                Arrays.asList(
                        new GboardPatchesSettingsContract.Section(
                                text(ctx, R.string.gboard_patches_typing_stats_title),
                                Arrays.asList(enableRow, dashboardRow, resetRow))));
    }

    private static String text(Context context, int resId) {
        return GboardSettingsText.get(context, resId);
    }
}
