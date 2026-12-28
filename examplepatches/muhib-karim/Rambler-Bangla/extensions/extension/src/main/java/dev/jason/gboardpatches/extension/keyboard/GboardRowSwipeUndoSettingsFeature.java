package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

public final class GboardRowSwipeUndoSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private final Context textContext;
    public GboardRowSwipeUndoSettingsFeature(Context context) { this.textContext = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_row_swipe_undo_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_row_swipe_undo_summary); }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "teal"; }
    @Override public String getRootSectionKey() { return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD; }
    @Override public boolean showRootEntryToggle() { return true; }
    @Override public boolean isAvailable(Context c) { return GboardRamblerKeyboardPrefs.isRowSwipeUndoAvailable() || GboardRamblerKeyboardPrefs.isUnlimitedUndoAvailable(); }
    @Override public Boolean isEntryActive(Context c) { return c == null ? null : GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(c); }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = GboardKeyboardFeatureSupport.ctx(host, textContext);
        boolean enabled = GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(ctx), spacebarOn = GboardRamblerKeyboardPrefs.readSpacebarSwipeLanguageEnabled(ctx);
        String mode = GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(ctx), activeRows = GboardRamblerKeyboardPrefs.readRowSwipeUndoRows(ctx);
        String spacebarDir = GboardRamblerKeyboardPrefs.readSpacebarSwipeLanguageDirection(ctx);
        String spacebarStyle = GboardRamblerKeyboardPrefs.readSpacebarSwipeLanguageStyle(ctx);

        List<GboardPatchesSettingsContract.Row> undoRows = new ArrayList<>();
        if (GboardRamblerKeyboardPrefs.isUnlimitedUndoAvailable()) {
            undoRows.add(GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_unlimited_undo_title,
                    R.string.gboard_patches_unlimited_undo_summary, true, GboardRamblerKeyboardPrefs.readUnlimitedUndoEnabled(ctx),
                    v -> GboardRamblerKeyboardPrefs.writeUnlimitedUndoEnabled(ctx, v)));
        }
        undoRows.add(GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_proactive_undo_title,
                R.string.gboard_patches_proactive_undo_summary, true, GboardRamblerKeyboardPrefs.readProactiveUndoEnabled(ctx),
                v -> GboardRamblerKeyboardPrefs.writeProactiveUndoEnabled(ctx, v)));

        List<GboardPatchesSettingsContract.Section> sections = Arrays.asList(
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_row_swipe_undo_section), Arrays.asList(
                        GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_row_swipe_undo_enabled_title,
                                R.string.gboard_patches_row_swipe_undo_enabled_summary, true, enabled,
                                v -> GboardRamblerKeyboardPrefs.writeRowSwipeUndoEnabled(ctx, v)).setMasterToggle(true),
                        new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_row_swipe_undo_mode_title), t(R.string.gboard_patches_row_swipe_undo_mode_summary),
                                modeLabel(mode), enabled, () -> GboardKeyboardFeatureSupport.showChoice(host, t(R.string.gboard_patches_row_swipe_undo_mode_title),
                                        new String[] { t(R.string.gboard_patches_row_swipe_undo_mode_undo_redo), t(R.string.gboard_patches_row_swipe_undo_mode_delete_word) },
                                        new String[] { GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_UNDO_REDO, GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD },
                                        mode, s -> GboardRamblerKeyboardPrefs.writeRowSwipeUndoMode(ctx, s))),
                        new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_row_swipe_undo_rows_title), t(R.string.gboard_patches_row_swipe_undo_rows_summary),
                                rowsLabel(activeRows), enabled, () -> GboardKeyboardFeatureSupport.showChoice(host, t(R.string.gboard_patches_row_swipe_undo_rows_title),
                                        new String[] { t(R.string.gboard_patches_row_swipe_undo_rows_both), t(R.string.gboard_patches_row_swipe_undo_rows_second), t(R.string.gboard_patches_row_swipe_undo_rows_third) },
                                        new String[] { GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_BOTH, GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY, GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_THIRD_ONLY },
                                        activeRows, s -> GboardRamblerKeyboardPrefs.writeRowSwipeUndoRows(ctx, s))))),
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_spacebar_swipe_lang_section), Arrays.asList(
                        GboardKeyboardFeatureSupport.toggle(textContext, host, R.string.gboard_patches_spacebar_swipe_lang_enabled_title,
                                R.string.gboard_patches_spacebar_swipe_lang_enabled_summary, true, spacebarOn,
                                v -> GboardRamblerKeyboardPrefs.writeSpacebarSwipeLanguageEnabled(ctx, v)),
                        new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_spacebar_swipe_lang_dir_title), t(R.string.gboard_patches_spacebar_swipe_lang_dir_summary),
                                spacebarDirLabel(spacebarDir), spacebarOn, () -> GboardKeyboardFeatureSupport.showChoice(host, t(R.string.gboard_patches_spacebar_swipe_lang_dir_title),
                                        new String[] { t(R.string.gboard_patches_spacebar_swipe_lang_dir_right_next), t(R.string.gboard_patches_spacebar_swipe_lang_dir_left_next) },
                                        new String[] { GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_DIR_RIGHT_NEXT, GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_DIR_LEFT_NEXT },
                                        spacebarDir, s -> GboardRamblerKeyboardPrefs.writeSpacebarSwipeLanguageDirection(ctx, s))),
                        new GboardPatchesSettingsContract.SelectorRow(t(R.string.gboard_patches_spacebar_swipe_lang_style_title), t(R.string.gboard_patches_spacebar_swipe_lang_style_summary),
                                spacebarStyleLabel(spacebarStyle), spacebarOn, () -> GboardKeyboardFeatureSupport.showChoice(host, t(R.string.gboard_patches_spacebar_swipe_lang_style_title),
                                        new String[] { t(R.string.gboard_patches_spacebar_swipe_lang_style_quick), t(R.string.gboard_patches_spacebar_swipe_lang_style_ridmik) },
                                        new String[] { GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_STYLE_QUICK, GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_STYLE_RIDMIK },
                                        spacebarStyle, s -> GboardRamblerKeyboardPrefs.writeSpacebarSwipeLanguageStyle(ctx, s))))),
                new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_undo_history_section), undoRows));
        return GboardKeyboardFeatureSupport.screen(textContext, R.string.gboard_patches_row_swipe_undo_title, R.string.gboard_patches_row_swipe_undo_summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(t(R.string.gboard_patches_row_swipe_undo_note_title),
                        t(R.string.gboard_patches_row_swipe_undo_note_summary), GboardPatchesSettingsContract.StatusTone.INFO)), sections);
    }

    private String modeLabel(String mode) {
        return t(GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD.equals(mode)
                ? R.string.gboard_patches_row_swipe_undo_mode_delete_word : R.string.gboard_patches_row_swipe_undo_mode_undo_redo);
    }
    private String rowsLabel(String rows) {
        if (GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY.equals(rows)) return t(R.string.gboard_patches_row_swipe_undo_rows_second);
        return t(GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_THIRD_ONLY.equals(rows) ? R.string.gboard_patches_row_swipe_undo_rows_third : R.string.gboard_patches_row_swipe_undo_rows_both);
    }
    private String spacebarDirLabel(String dir) {
        return t(GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(dir)
                ? R.string.gboard_patches_spacebar_swipe_lang_dir_left_next : R.string.gboard_patches_spacebar_swipe_lang_dir_right_next);
    }
    private String spacebarStyleLabel(String style) {
        return t(GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_STYLE_RIDMIK.equals(style)
                ? R.string.gboard_patches_spacebar_swipe_lang_style_ridmik : R.string.gboard_patches_spacebar_swipe_lang_style_quick);
    }
    private String t(int resId) { return GboardKeyboardFeatureSupport.t(textContext, resId); }
}
