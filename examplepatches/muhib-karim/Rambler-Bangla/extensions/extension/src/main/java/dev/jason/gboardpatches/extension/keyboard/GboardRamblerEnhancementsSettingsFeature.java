package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Voice &amp; Smart Input: direct bridge into {@code RamblerEnhancementsActivity}
 * sections for Bangla engine, Live Dictation Playground, Hex waveform, instructions &amp; app rules,
 * and OTA updates.
 */
public final class GboardRamblerEnhancementsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    public static final String SECTION_HUB = "";
    public static final String SECTION_BANGLA = "bangla";
    public static final String SECTION_PLAYGROUND = "playground";
    public static final String SECTION_WAVEFORM = "waveform";
    public static final String SECTION_CUSTOM_INSTRUCTIONS = "custom_instructions";
    public static final String SECTION_UPDATES = "updates";

    private final Context textContext;

    public GboardRamblerEnhancementsSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_rambler_hub_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_rambler_hub_summary);
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.TRANSLATE;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_VOICE_INPUT;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isRamblerEnhancementsAvailable();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        String title = text(R.string.gboard_patches_rambler_hub_title);
        String summary = text(R.string.gboard_patches_rambler_hub_summary);
        String badge = text(R.string.gboard_patches_header_badge);

        List<GboardPatchesSettingsContract.Row> rows = Arrays.<GboardPatchesSettingsContract.Row>asList(
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_rambler_open_hub_title),
                        text(R.string.gboard_patches_rambler_open_hub_summary),
                        true,
                        () -> openSection(host, ctx, SECTION_HUB)),
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_rambler_bangla_title),
                        text(R.string.gboard_patches_rambler_bangla_summary),
                        true,
                        () -> openSection(host, ctx, SECTION_BANGLA)),
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_rambler_playground_title),
                        text(R.string.gboard_patches_rambler_playground_summary),
                        true,
                        () -> openSection(host, ctx, SECTION_PLAYGROUND)),
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_rambler_waveform_title),
                        text(R.string.gboard_patches_rambler_waveform_summary),
                        true,
                        () -> openSection(host, ctx, SECTION_WAVEFORM)),
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_rambler_instructions_title),
                        text(R.string.gboard_patches_rambler_instructions_summary),
                        true,
                        () -> openSection(host, ctx, SECTION_CUSTOM_INSTRUCTIONS)),
                new GboardPatchesSettingsContract.CommandRow(
                        text(R.string.gboard_patches_rambler_updates_title),
                        text(R.string.gboard_patches_rambler_updates_summary),
                        true,
                        () -> openSection(host, ctx, SECTION_UPDATES)));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Collections.singletonList(new GboardPatchesSettingsContract.Section(
                        text(R.string.gboard_patches_rambler_hub_section),
                        rows)));
    }

    private void openSection(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            String section) {
        if (!GboardRamblerKeyboardPrefs.openRamblerSection(ctx, section)) {
            GboardPatchesSettingsContract.showMessage(
                    host, text(R.string.gboard_patches_rambler_hub_unavailable_toast));
        }
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
