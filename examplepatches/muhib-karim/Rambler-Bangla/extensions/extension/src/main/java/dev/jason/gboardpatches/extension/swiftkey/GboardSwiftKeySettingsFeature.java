package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches → Keyboard: SwiftKey Mode, offering only the SwiftKey behaviours Gboard lacks.
 *
 * <ul>
 *   <li>SwiftKey-style Shift on the suggestion strip (the text changes only when a suggestion is
 *       tapped; Gboard's own Shift and Caps Lock are untouched).</li>
 *   <li>Smart space trim before punctuation.</li>
 *   <li>Text expansion and clipboard shortcuts on the native strip.</li>
 *   <li>On-device Typing Stats.</li>
 * </ul>
 *
 * <p>Gboard's own settings are deliberately not duplicated here, and the previous 1-tap SwiftKey
 * Preset has been removed.</p>
 */
public final class GboardSwiftKeySettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;

    public GboardSwiftKeySettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override public String getEntryTitle() { return text(R.string.gboard_patches_swiftkey_mode_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_swiftkey_mode_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "blue"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean showRootEntryToggle() { return true; }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE)
                || GboardRamblerKeyboardPrefs.isAtMentionFeatureAvailable();
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        boolean enabled = GboardSwiftKeySettings.readEnabled(ctx);
        boolean stripCase = GboardSwiftKeySettings.readShiftCaseEnabled(ctx);
        boolean quickPredictSpace = GboardSwiftKeySettings.readQuickPredictSpaceEnabled(ctx);
        boolean backspaceUndo = GboardSwiftKeySettings.readBackspaceUndoSuggestionEnabled(ctx);
        boolean punctTrim = GboardSwiftKeySettings.readPunctTrimEnabled(ctx);
        boolean autoCapI = GboardSwiftKeySettings.readAutoCapIEnabled(ctx);
        boolean shortcutsEnabled = GboardSwiftKeySettings.readShortcutsEnabled(ctx);
        boolean shortcutSpaceExpand = GboardSwiftKeySettings.readShortcutSpaceExpandEnabled(ctx);
        boolean statsEnabled = GboardSwiftKeySettings.readTypingStatsEnabled(ctx);

        String title = text(R.string.gboard_patches_swiftkey_mode_title);
        String summary = text(R.string.gboard_patches_swiftkey_mode_summary);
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
                text(R.string.gboard_patches_swiftkey_quick_predict_space_title),
                text(R.string.gboard_patches_swiftkey_quick_predict_space_summary),
                enabled, quickPredictSpace,
                value -> {
                    GboardSwiftKeySettings.writeQuickPredictSpaceEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        typingRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_swiftkey_backspace_undo_title),
                text(R.string.gboard_patches_swiftkey_backspace_undo_summary),
                enabled, backspaceUndo,
                value -> {
                    GboardSwiftKeySettings.writeBackspaceUndoSuggestionEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        typingRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_swiftkey_auto_space_title),
                text(R.string.gboard_patches_swiftkey_auto_space_summary),
                enabled, GboardSwiftKeySettings.readAutoSpaceEnabled(ctx),
                value -> {
                    GboardSwiftKeySettings.writeAutoSpaceEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        typingRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_swiftkey_punct_trim_title),
                text(R.string.gboard_patches_swiftkey_punct_trim_summary),
                enabled, punctTrim,
                value -> {
                    GboardSwiftKeySettings.writePunctTrimEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        typingRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_swiftkey_auto_cap_i_title),
                text(R.string.gboard_patches_swiftkey_auto_cap_i_summary),
                enabled, autoCapI,
                value -> {
                    GboardSwiftKeySettings.writeAutoCapIEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));

        List<GboardPatchesSettingsContract.Row> shortcutRows = new ArrayList<>();
        shortcutRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_swiftkey_shortcuts_enabled_title),
                text(R.string.gboard_patches_swiftkey_shortcuts_enabled_summary),
                enabled, shortcutsEnabled,
                value -> {
                    GboardSwiftKeySettings.writeShortcutsEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        shortcutRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_swiftkey_shortcuts_space_expand_title),
                text(R.string.gboard_patches_swiftkey_shortcuts_space_expand_summary),
                enabled && shortcutsEnabled, shortcutSpaceExpand,
                value -> {
                    GboardSwiftKeySettings.writeShortcutSpaceExpandEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        shortcutRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(R.string.gboard_patches_swiftkey_shortcuts_add_title),
                text(R.string.gboard_patches_swiftkey_shortcuts_add_summary),
                enabled && shortcutsEnabled,
                () -> GboardPatchesSettingsContract.showTextInputDialog(
                        host,
                        text(R.string.gboard_patches_swiftkey_shortcuts_add_dialog_title),
                        text(R.string.gboard_patches_swiftkey_shortcuts_add_dialog_hint),
                        "",
                        raw -> {
                            int added = GboardSwiftKeySettings.addShortcutsFromInput(ctx, raw);
                            GboardPatchesSettingsContract.showMessage(
                                    host, added > 0
                                            ? GboardSettingsText.format(textContext,
                                                    R.string.gboard_patches_swiftkey_shortcuts_added_toast, added)
                                            : text(R.string.gboard_patches_swiftkey_shortcuts_add_invalid_toast));
                            GboardPatchesSettingsContract.refresh(host);
                        })));
        int shortcutCount = GboardSwiftKeySettings.readShortcutsCount(ctx);
        shortcutRows.add(new GboardPatchesSettingsContract.CommandRow(
                text(R.string.gboard_patches_swiftkey_shortcuts_remove_title),
                text(R.string.gboard_patches_swiftkey_shortcuts_remove_summary),
                enabled && shortcutsEnabled && shortcutCount > 0,
                () -> GboardPatchesSettingsContract.showTextInputDialog(
                        host,
                        text(R.string.gboard_patches_swiftkey_shortcuts_remove_dialog_title),
                        text(R.string.gboard_patches_swiftkey_shortcuts_remove_dialog_hint),
                        "",
                        raw -> {
                            String trimmed = raw == null ? "" : raw.trim();
                            boolean removed = !trimmed.isEmpty()
                                    && GboardSwiftKeySettings.removeShortcut(ctx, trimmed);
                            GboardPatchesSettingsContract.showMessage(
                                    host, removed
                                            ? GboardSettingsText.format(textContext,
                                                    R.string.gboard_patches_swiftkey_shortcuts_removed_toast, trimmed)
                                            : text(R.string.gboard_patches_swiftkey_shortcuts_remove_missing_toast));
                            GboardPatchesSettingsContract.refresh(host);
                        })));
        String savedSummary = shortcutCount == 0
                ? text(R.string.gboard_patches_swiftkey_shortcuts_saved_empty)
                : GboardSettingsText.format(textContext,
                        R.string.gboard_patches_swiftkey_shortcuts_saved_preview,
                        shortcutCount, GboardSwiftKeySettings.readShortcutsPreview(ctx, 5));
        shortcutRows.add(new GboardPatchesSettingsContract.DangerRow(
                text(R.string.gboard_patches_swiftkey_shortcuts_saved_title),
                savedSummary, shortcutCount > 0,
                () -> {
                    GboardSwiftKeySettings.clearShortcuts(ctx);
                    GboardPatchesSettingsContract.showMessage(
                            host, text(R.string.gboard_patches_swiftkey_shortcuts_cleared_toast));
                    GboardPatchesSettingsContract.refresh(host);
                },
                text(R.string.gboard_patches_swiftkey_shortcuts_clear_confirm_title),
                text(R.string.gboard_patches_swiftkey_shortcuts_clear_confirm_message)));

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
        statsRows.add(new GboardPatchesSettingsContract.DangerRow(
                text(R.string.gboard_patches_swiftkey_stats_reset_title),
                text(R.string.gboard_patches_swiftkey_stats_reset_summary),
                enabled && statsEnabled && !stats.isEmpty(),
                () -> {
                    GboardSwiftKeyTypingStats.reset(ctx);
                    GboardPatchesSettingsContract.refresh(host);
                },
                text(R.string.gboard_patches_swiftkey_stats_reset_confirm_title),
                text(R.string.gboard_patches_swiftkey_stats_reset_confirm_message)));

        List<GboardPatchesSettingsContract.Section> sections = new ArrayList<>();
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_flag_patch_section_feature), masterRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_swiftkey_section_shift), shiftRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_swiftkey_section_typing), typingRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_swiftkey_section_shortcuts), shortcutRows));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_swiftkey_section_stats), statsRows));

        return new GboardPatchesSettingsContract.Screen(
                title, badge, title, summary, Collections.emptyList(), sections);
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
