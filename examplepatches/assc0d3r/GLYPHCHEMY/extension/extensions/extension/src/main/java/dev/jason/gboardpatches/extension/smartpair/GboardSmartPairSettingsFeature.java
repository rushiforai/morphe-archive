package dev.jason.gboardpatches.extension.smartpair;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Keyboard: Smart Pair Auto-Close &amp; Wrap Selection.
 *
 * <p>Only shown when the patch's own manifest marker is present, so the screen cannot advertise a
 * runtime that was never installed.</p>
 */
public final class GboardSmartPairSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardSmartPairSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_smart_pair_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_smart_pair_entry_summary);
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
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SMART_PAIR);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context ctx = host == null ? textContext : host.getContext();
            if (ctx == null) {
                return unavailableScreen();
            }
            boolean enabled = GboardSmartPairSettings.readEnabled(ctx);
            boolean autoClose = GboardSmartPairSettings.readAutoClose(ctx);
            boolean wrapSelection = GboardSmartPairSettings.readWrapSelection(ctx);
            boolean symmetricBackspace = GboardSmartPairSettings.readSymmetricBackspace(ctx);

            String title = text(R.string.gboard_patches_smart_pair_title);

            List<GboardPatchesSettingsContract.Row> masterRows = new ArrayList<>();
            masterRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_smart_pair_enabled_title),
                    text(R.string.gboard_patches_smart_pair_enabled_summary),
                    true, enabled,
                    value -> {
                        GboardSmartPairSettings.writeEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }).setMasterToggle(true));

            List<GboardPatchesSettingsContract.Row> behaviorRows = new ArrayList<>();
            behaviorRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_smart_pair_wrap_title),
                    text(R.string.gboard_patches_smart_pair_wrap_summary),
                    enabled, wrapSelection,
                    value -> {
                        GboardSmartPairSettings.writeWrapSelection(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            behaviorRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_smart_pair_auto_close_title),
                    text(R.string.gboard_patches_smart_pair_auto_close_summary),
                    enabled, autoClose,
                    value -> {
                        GboardSmartPairSettings.writeAutoClose(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            behaviorRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_smart_pair_backspace_title),
                    text(R.string.gboard_patches_smart_pair_backspace_summary),
                    enabled, symmetricBackspace,
                    value -> {
                        GboardSmartPairSettings.writeSymmetricBackspace(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_smart_pair_section_feature), masterRows));
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_smart_pair_section_behavior), behaviorRows));

            return new GboardPatchesSettingsContract.Screen(
                    title,
                    text(R.string.gboard_patches_header_badge),
                    title,
                    text(R.string.gboard_patches_smart_pair_summary),
                    Collections.emptyList(),
                    sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable unavailable) {
            try {
                Log.w("GboardPatches", "Failed to render Smart Pair settings", unavailable);
            } catch (Throwable ignored) {
                // The unavailable screen remains the fallback.
            }
            return unavailableScreen();
        }
    }

    private GboardPatchesSettingsContract.Screen unavailableScreen() {
        return new GboardPatchesSettingsContract.Screen(
                text(R.string.gboard_patches_smart_pair_title),
                text(R.string.gboard_patches_header_badge),
                text(R.string.gboard_patches_smart_pair_title),
                text(R.string.gboard_patches_smart_pair_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_smart_pair_error_title),
                        text(R.string.gboard_patches_smart_pair_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
