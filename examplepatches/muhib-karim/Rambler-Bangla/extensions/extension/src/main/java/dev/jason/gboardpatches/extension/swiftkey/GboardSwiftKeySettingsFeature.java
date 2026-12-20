package dev.jason.gboardpatches.extension.swiftkey;

import android.content.Context;
import java.util.*;
import java.util.function.BiConsumer;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.keyboard.GboardRamblerKeyboardPrefs;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardSwiftKeySettingsFeature implements Feature {
    private final Context textContext;
    public GboardSwiftKeySettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return text(R.string.gboard_patches_swiftkey_mode_title); }
    @Override public String getEntrySummary() { return text(R.string.gboard_patches_swiftkey_mode_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "blue"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean showRootEntryToggle() { return true; }
    @Override public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE)
                || GboardRamblerKeyboardPrefs.isAtMentionFeatureAvailable();
    }

    @Override public Screen buildScreen(FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        boolean en = GboardSwiftKeySettings.readEnabled(ctx), shortcutsEn = GboardSwiftKeySettings.readShortcutsEnabled(ctx);
        boolean statsEn = GboardSwiftKeySettings.readTypingStatsEnabled(ctx);
        int shortcutCount = GboardSwiftKeySettings.readShortcutsCount(ctx);
        GboardSwiftKeyTypingStats.Snapshot stats = GboardSwiftKeyTypingStats.read(ctx);
        Row master = toggle(host, ctx, R.string.gboard_patches_swiftkey_mode_enabled_title,
                R.string.gboard_patches_swiftkey_mode_enabled_summary, true, en, GboardSwiftKeySettings::writeEnabled).setMasterToggle(true);
        List<Row> shiftRows = Collections.singletonList(toggle(host, ctx, R.string.gboard_patches_swiftkey_shift_case_title,
                R.string.gboard_patches_swiftkey_shift_case_summary, en, GboardSwiftKeySettings.readShiftCaseEnabled(ctx),
                GboardSwiftKeySettings::writeShiftCaseEnabled));
        List<Row> typingRows = Arrays.asList(
                toggle(host, ctx, R.string.gboard_patches_swiftkey_quick_predict_space_title,
                        R.string.gboard_patches_swiftkey_quick_predict_space_summary, en,
                        GboardSwiftKeySettings.readQuickPredictSpaceEnabled(ctx), GboardSwiftKeySettings::writeQuickPredictSpaceEnabled),
                toggle(host, ctx, R.string.gboard_patches_swiftkey_backspace_undo_title,
                        R.string.gboard_patches_swiftkey_backspace_undo_summary, en,
                        GboardSwiftKeySettings.readBackspaceUndoSuggestionEnabled(ctx), GboardSwiftKeySettings::writeBackspaceUndoSuggestionEnabled),
                toggle(host, ctx, R.string.gboard_patches_swiftkey_auto_space_title,
                        R.string.gboard_patches_swiftkey_auto_space_summary, en,
                        GboardSwiftKeySettings.readAutoSpaceEnabled(ctx), GboardSwiftKeySettings::writeAutoSpaceEnabled),
                toggle(host, ctx, R.string.gboard_patches_swiftkey_punct_trim_title,
                        R.string.gboard_patches_swiftkey_punct_trim_summary, en,
                        GboardSwiftKeySettings.readPunctTrimEnabled(ctx), GboardSwiftKeySettings::writePunctTrimEnabled),
                toggle(host, ctx, R.string.gboard_patches_swiftkey_auto_cap_i_title,
                        R.string.gboard_patches_swiftkey_auto_cap_i_summary, en,
                        GboardSwiftKeySettings.readAutoCapIEnabled(ctx), GboardSwiftKeySettings::writeAutoCapIEnabled));
        String savedSummary = shortcutCount == 0 ? text(R.string.gboard_patches_swiftkey_shortcuts_saved_empty)
                : GboardSettingsText.format(textContext, R.string.gboard_patches_swiftkey_shortcuts_saved_preview,
                        shortcutCount, GboardSwiftKeySettings.readShortcutsPreview(ctx, 5));
        List<Row> shortcutRows = Arrays.asList(
                toggle(host, ctx, R.string.gboard_patches_swiftkey_shortcuts_enabled_title,
                        R.string.gboard_patches_swiftkey_shortcuts_enabled_summary, en, shortcutsEn, GboardSwiftKeySettings::writeShortcutsEnabled),
                toggle(host, ctx, R.string.gboard_patches_swiftkey_shortcuts_space_expand_title,
                        R.string.gboard_patches_swiftkey_shortcuts_space_expand_summary, en && shortcutsEn,
                        GboardSwiftKeySettings.readShortcutSpaceExpandEnabled(ctx), GboardSwiftKeySettings::writeShortcutSpaceExpandEnabled),
                inputCmd(host, R.string.gboard_patches_swiftkey_shortcuts_add_title, R.string.gboard_patches_swiftkey_shortcuts_add_summary,
                        en && shortcutsEn, R.string.gboard_patches_swiftkey_shortcuts_add_dialog_title,
                        R.string.gboard_patches_swiftkey_shortcuts_add_dialog_hint, raw -> {
                            int added = GboardSwiftKeySettings.addShortcutsFromInput(ctx, raw);
                            GboardPatchesSettingsContract.showMessage(host, added > 0
                                    ? GboardSettingsText.format(textContext, R.string.gboard_patches_swiftkey_shortcuts_added_toast, added)
                                    : text(R.string.gboard_patches_swiftkey_shortcuts_add_invalid_toast));
                        }),
                inputCmd(host, R.string.gboard_patches_swiftkey_shortcuts_remove_title, R.string.gboard_patches_swiftkey_shortcuts_remove_summary,
                        en && shortcutsEn && shortcutCount > 0, R.string.gboard_patches_swiftkey_shortcuts_remove_dialog_title,
                        R.string.gboard_patches_swiftkey_shortcuts_remove_dialog_hint, raw -> {
                            String trimmed = raw == null ? "" : raw.trim();
                            boolean ok = !trimmed.isEmpty() && GboardSwiftKeySettings.removeShortcut(ctx, trimmed);
                            GboardPatchesSettingsContract.showMessage(host, ok
                                    ? GboardSettingsText.format(textContext, R.string.gboard_patches_swiftkey_shortcuts_removed_toast, trimmed)
                                    : text(R.string.gboard_patches_swiftkey_shortcuts_remove_missing_toast));
                        }),
                new DangerRow(text(R.string.gboard_patches_swiftkey_shortcuts_saved_title), savedSummary, shortcutCount > 0, () -> {
                    GboardSwiftKeySettings.clearShortcuts(ctx);
                    GboardPatchesSettingsContract.showMessage(host, text(R.string.gboard_patches_swiftkey_shortcuts_cleared_toast));
                    GboardPatchesSettingsContract.refresh(host);
                }, text(R.string.gboard_patches_swiftkey_shortcuts_clear_confirm_title),
                        text(R.string.gboard_patches_swiftkey_shortcuts_clear_confirm_message)));
        String statsBody = stats.isEmpty() ? text(R.string.gboard_patches_swiftkey_stats_empty)
                : GboardSettingsText.format(textContext, R.string.gboard_patches_swiftkey_stats_body,
                        stats.words, stats.keystrokes, stats.autocorrects, stats.suggestions, stats.efficiencyPercent());
        List<Row> statsRows = Arrays.asList(
                toggle(host, ctx, R.string.gboard_patches_swiftkey_stats_title, R.string.gboard_patches_swiftkey_stats_summary,
                        en, statsEn, GboardSwiftKeySettings::writeTypingStatsEnabled),
                new InfoRow(text(R.string.gboard_patches_swiftkey_stats_values_title), statsBody, en && statsEn),
                new DangerRow(text(R.string.gboard_patches_swiftkey_stats_reset_title), text(R.string.gboard_patches_swiftkey_stats_reset_summary),
                        en && statsEn && !stats.isEmpty(), () -> { GboardSwiftKeyTypingStats.reset(ctx); GboardPatchesSettingsContract.refresh(host); },
                        text(R.string.gboard_patches_swiftkey_stats_reset_confirm_title),
                        text(R.string.gboard_patches_swiftkey_stats_reset_confirm_message)));
        return new Screen(getEntryTitle(), text(R.string.gboard_patches_header_badge), getEntryTitle(), getEntrySummary(), Collections.emptyList(),
                Arrays.asList(new Section(text(R.string.gboard_patches_flag_patch_section_feature), Collections.singletonList(master)),
                        new Section(text(R.string.gboard_patches_swiftkey_section_shift), shiftRows),
                        new Section(text(R.string.gboard_patches_swiftkey_section_typing), typingRows),
                        new Section(text(R.string.gboard_patches_swiftkey_section_shortcuts), shortcutRows),
                        new Section(text(R.string.gboard_patches_swiftkey_section_stats), statsRows)));
    }

    private ToggleRow toggle(FeatureHost host, Context ctx, int tId, int sId, boolean en, boolean checked, BiConsumer<Context, Boolean> w) {
        return new ToggleRow(text(tId), text(sId), en, checked, v -> { w.accept(ctx, v); GboardPatchesSettingsContract.refresh(host); });
    }

    private CommandRow inputCmd(FeatureHost host, int tId, int sId, boolean en, int dtId, int dhId, java.util.function.Consumer<String> onSubmit) {
        return new CommandRow(text(tId), text(sId), en, () -> GboardPatchesSettingsContract.showTextInputDialog(
                host, text(dtId), text(dhId), "", raw -> { onSubmit.accept(raw); GboardPatchesSettingsContract.refresh(host); }));
    }

    private String text(int resId) { return GboardSettingsText.get(textContext, resId); }
}
