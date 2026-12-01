package dev.jason.gboardpatches.extension.swiftkey;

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
 * Patches → Keyboard: SwiftKey Mode. Offers only the SwiftKey behaviours Gboard lacks.
 *
 * <ul>
 *   <li>SwiftKey-style Shift on the suggestion strip: Gboard's own Shift and Caps Lock keep their
 *       stock behaviour, and the suggestions for the word at the cursor cycle lower → Title →
 *       UPPER; the text changes only when a suggestion is tapped.</li>
 *   <li>Smart space trim before punctuation.</li>
 *   <li>On-device Typing Stats.</li>
 * </ul>
 */
public final class GboardSwiftKeySettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardSwiftKeySettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override public String getEntryTitle() { return text(R.string.gboard_patches_swiftkey_mode_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_swiftkey_mode_entry_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "blue"; }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context ctx = host == null ? textContext : host.getContext();
            if (ctx == null) return unavailableScreen();
            boolean enabled = GboardSwiftKeySettings.readEnabled(ctx);
            boolean stripCase = GboardSwiftKeySettings.readShiftCaseEnabled(ctx);
            boolean punctTrim = GboardSwiftKeySettings.readPunctTrimEnabled(ctx);
            boolean statsEnabled = GboardSwiftKeySettings.readTypingStatsEnabled(ctx);

            String title = text(R.string.gboard_patches_swiftkey_mode_title);
            String badge = text(R.string.gboard_patches_header_badge);

            List<GboardPatchesSettingsContract.Row> masterRows = new ArrayList<>();
            masterRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_swiftkey_mode_enabled_title),
                    text(R.string.gboard_patches_swiftkey_mode_enabled_summary),
                    true, enabled,
                    value -> {
                        GboardSwiftKeySettings.writeEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }).setMasterToggle(true));

            List<GboardPatchesSettingsContract.Row> shiftRows = new ArrayList<>();
            shiftRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_swiftkey_shift_case_title),
                    text(R.string.gboard_patches_swiftkey_shift_case_summary),
                    enabled, stripCase,
                    value -> {
                        GboardSwiftKeySettings.writeShiftCaseEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));

            List<GboardPatchesSettingsContract.Row> typingRows = new ArrayList<>();
            typingRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_swiftkey_punct_trim_title),
                    text(R.string.gboard_patches_swiftkey_punct_trim_summary),
                    enabled, punctTrim,
                    value -> {
                        GboardSwiftKeySettings.writePunctTrimEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));

            List<GboardPatchesSettingsContract.Row> statsRows = new ArrayList<>();
            statsRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_swiftkey_stats_title),
                    text(R.string.gboard_patches_swiftkey_stats_summary),
                    enabled, statsEnabled,
                    value -> {
                        GboardSwiftKeySettings.writeTypingStatsEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            GboardSwiftKeyTypingStats.Snapshot stats = GboardSwiftKeyTypingStats.read(ctx);
            String statsBody = stats.isEmpty()
                    ? text(R.string.gboard_patches_swiftkey_stats_empty)
                    : GboardSettingsText.format(textContext,
                            R.string.gboard_patches_swiftkey_stats_body,
                            stats.words, stats.keystrokes, stats.autocorrects,
                            stats.suggestions, stats.efficiencyPercent());
            statsRows.add(new GboardPatchesSettingsContract.InfoRow(
                    text(R.string.gboard_patches_swiftkey_stats_values_title),
                    statsBody, enabled && statsEnabled));
            statsRows.add(new GboardPatchesSettingsContract.CommandRow(
                    text(R.string.gboard_patches_swiftkey_stats_reset_title),
                    text(R.string.gboard_patches_swiftkey_stats_reset_summary),
                    enabled && statsEnabled && !stats.isEmpty(),
                    () -> {
                        GboardSwiftKeyTypingStats.reset(ctx);
                        GboardPatchesSettingsContract.showMessage(
                                host, text(R.string.gboard_patches_swiftkey_stats_reset_toast));
                        GboardPatchesSettingsContract.refresh(host);
                    }));

            List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_flag_patch_section_feature), masterRows));
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_swiftkey_section_shift), shiftRows));
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_swiftkey_section_typing), typingRows));
            sections.add(new GboardPatchesSettingsContract.Section(
                    text(R.string.gboard_patches_swiftkey_section_stats), statsRows));

            return new GboardPatchesSettingsContract.Screen(
                    title, badge, title,
                    text(R.string.gboard_patches_swiftkey_mode_summary),
                    Collections.emptyList(), sections,
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable unavailable) {
            try {
                Log.w("GboardPatches", "Failed to render SwiftKey Mode settings", unavailable);
            } catch (Throwable ignored) {
                // The unavailable screen remains the fallback.
            }
            return unavailableScreen();
        }
    }

    private GboardPatchesSettingsContract.Screen unavailableScreen() {
        return new GboardPatchesSettingsContract.Screen(
                text(R.string.gboard_patches_swiftkey_mode_title),
                text(R.string.gboard_patches_header_badge),
                text(R.string.gboard_patches_swiftkey_mode_title),
                text(R.string.gboard_patches_swiftkey_mode_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_flag_patch_error_title),
                        text(R.string.gboard_patches_flag_patch_error_summary),
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
