package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Patches -> Keyboard Tools: live configuration for horizontal left/right swipe Undo &amp; Redo
 * (and optional Flexboard-style Delete-Word / Restore) on Gboard's 2nd (A-L) and 3rd (Z-M) rows.
 */
public final class GboardRowSwipeUndoSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String UNUSED_CUSTOM_VALUE = "__unused__";

    private final Context textContext;

    public GboardRowSwipeUndoSettingsFeature(Context context) {
        this.textContext = context;
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_row_swipe_undo_title);
    }

    @Override
    public String getEntrySummary() {
        return text(R.string.gboard_patches_row_swipe_undo_summary);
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
    public String getRootSectionKey() {
        return GboardPatchesSettingsContract.ROOT_SECTION_KEYBOARD;
    }

    @Override
    public boolean showRootEntryToggle() {
        return true;
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardRamblerKeyboardPrefs.isRowSwipeUndoAvailable()
                || GboardRamblerKeyboardPrefs.isUnlimitedUndoAvailable();
    }

    @Override
    public Boolean isEntryActive(Context context) {
        return context == null
                ? null
                : GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(context);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host == null ? textContext : host.getContext();
        boolean enabled = GboardRamblerKeyboardPrefs.readRowSwipeUndoEnabled(ctx);
        String mode = GboardRamblerKeyboardPrefs.readRowSwipeUndoMode(ctx);
        String activeRows = GboardRamblerKeyboardPrefs.readRowSwipeUndoRows(ctx);

        String title = text(R.string.gboard_patches_row_swipe_undo_title);
        String summary = text(R.string.gboard_patches_row_swipe_undo_summary);
        String badge = text(R.string.gboard_patches_header_badge);

        List<GboardPatchesSettingsContract.Row> rows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_row_swipe_undo_enabled_title),
                text(R.string.gboard_patches_row_swipe_undo_enabled_summary),
                true,
                enabled,
                value -> {
                    GboardRamblerKeyboardPrefs.writeRowSwipeUndoEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }).setMasterToggle(true));
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_row_swipe_undo_mode_title),
                text(R.string.gboard_patches_row_swipe_undo_mode_summary),
                modeLabel(mode),
                enabled,
                () -> showModeDialog(host, ctx, mode)));
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_row_swipe_undo_rows_title),
                text(R.string.gboard_patches_row_swipe_undo_rows_summary),
                rowsLabel(activeRows),
                enabled,
                () -> showRowsDialog(host, ctx, activeRows)));

        List<GboardPatchesSettingsContract.Section> sections =
                new ArrayList<GboardPatchesSettingsContract.Section>();
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_row_swipe_undo_section),
                rows));

        boolean spacebarSwipeLangOn =
                GboardRamblerKeyboardPrefs.readSpacebarSwipeLanguageEnabled(ctx);
        String spacebarSwipeDir =
                GboardRamblerKeyboardPrefs.readSpacebarSwipeLanguageDirection(ctx);
        List<GboardPatchesSettingsContract.Row> spacebarRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        spacebarRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_spacebar_swipe_lang_enabled_title),
                text(R.string.gboard_patches_spacebar_swipe_lang_enabled_summary),
                true,
                spacebarSwipeLangOn,
                value -> {
                    GboardRamblerKeyboardPrefs.writeSpacebarSwipeLanguageEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        spacebarRows.add(new GboardPatchesSettingsContract.SelectorRow(
                text(R.string.gboard_patches_spacebar_swipe_lang_dir_title),
                text(R.string.gboard_patches_spacebar_swipe_lang_dir_summary),
                spacebarDirLabel(spacebarSwipeDir),
                spacebarSwipeLangOn,
                () -> showSpacebarDirDialog(host, ctx, spacebarSwipeDir)));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_spacebar_swipe_lang_section),
                spacebarRows));

        List<GboardPatchesSettingsContract.Row> undoHistoryRows =
                new ArrayList<GboardPatchesSettingsContract.Row>();
        if (GboardRamblerKeyboardPrefs.isUnlimitedUndoAvailable()) {
            undoHistoryRows.add(new GboardPatchesSettingsContract.ToggleRow(
                    text(R.string.gboard_patches_unlimited_undo_title),
                    text(R.string.gboard_patches_unlimited_undo_summary),
                    true,
                    GboardRamblerKeyboardPrefs.readUnlimitedUndoEnabled(ctx),
                    value -> {
                        GboardRamblerKeyboardPrefs.writeUnlimitedUndoEnabled(ctx, value);
                        GboardPatchesSettingsContract.refresh(host);
                    }));
        }
        undoHistoryRows.add(new GboardPatchesSettingsContract.ToggleRow(
                text(R.string.gboard_patches_proactive_undo_title),
                text(R.string.gboard_patches_proactive_undo_summary),
                true,
                GboardRamblerKeyboardPrefs.readProactiveUndoEnabled(ctx),
                value -> {
                    GboardRamblerKeyboardPrefs.writeProactiveUndoEnabled(ctx, value);
                    GboardPatchesSettingsContract.refresh(host);
                }));
        sections.add(new GboardPatchesSettingsContract.Section(
                text(R.string.gboard_patches_undo_history_section),
                undoHistoryRows));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        text(R.string.gboard_patches_row_swipe_undo_note_title),
                        text(R.string.gboard_patches_row_swipe_undo_note_summary),
                        GboardPatchesSettingsContract.StatusTone.INFO)),
                sections);
    }

    private void showModeDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            String currentMode) {
        String[] labels = {
                text(R.string.gboard_patches_row_swipe_undo_mode_undo_redo),
                text(R.string.gboard_patches_row_swipe_undo_mode_delete_word)
        };
        String[] values = {
                GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_UNDO_REDO,
                GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD
        };
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(R.string.gboard_patches_row_swipe_undo_mode_title),
                labels,
                values,
                currentMode,
                UNUSED_CUSTOM_VALUE,
                () -> { },
                selected -> {
                    GboardRamblerKeyboardPrefs.writeRowSwipeUndoMode(ctx, selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showRowsDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            String currentRows) {
        String[] labels = {
                text(R.string.gboard_patches_row_swipe_undo_rows_both),
                text(R.string.gboard_patches_row_swipe_undo_rows_second),
                text(R.string.gboard_patches_row_swipe_undo_rows_third)
        };
        String[] values = {
                GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_BOTH,
                GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY,
                GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_THIRD_ONLY
        };
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(R.string.gboard_patches_row_swipe_undo_rows_title),
                labels,
                values,
                currentRows,
                UNUSED_CUSTOM_VALUE,
                () -> { },
                selected -> {
                    GboardRamblerKeyboardPrefs.writeRowSwipeUndoRows(ctx, selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private String modeLabel(String mode) {
        if (GboardRamblerKeyboardPrefs.ROW_SWIPE_MODE_DELETE_WORD.equals(mode)) {
            return text(R.string.gboard_patches_row_swipe_undo_mode_delete_word);
        }
        return text(R.string.gboard_patches_row_swipe_undo_mode_undo_redo);
    }

    private String rowsLabel(String rows) {
        if (GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_SECOND_ONLY.equals(rows)) {
            return text(R.string.gboard_patches_row_swipe_undo_rows_second);
        }
        if (GboardRamblerKeyboardPrefs.ROW_SWIPE_ROWS_THIRD_ONLY.equals(rows)) {
            return text(R.string.gboard_patches_row_swipe_undo_rows_third);
        }
        return text(R.string.gboard_patches_row_swipe_undo_rows_both);
    }

    private void showSpacebarDirDialog(
            GboardPatchesSettingsContract.FeatureHost host,
            Context ctx,
            String currentDir) {
        String[] labels = {
                text(R.string.gboard_patches_spacebar_swipe_lang_dir_right_next),
                text(R.string.gboard_patches_spacebar_swipe_lang_dir_left_next)
        };
        String[] values = {
                GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_DIR_RIGHT_NEXT,
                GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_DIR_LEFT_NEXT
        };
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                text(R.string.gboard_patches_spacebar_swipe_lang_dir_title),
                labels,
                values,
                currentDir,
                UNUSED_CUSTOM_VALUE,
                () -> { },
                selected -> {
                    GboardRamblerKeyboardPrefs.writeSpacebarSwipeLanguageDirection(ctx, selected);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private String spacebarDirLabel(String dir) {
        if (GboardRamblerKeyboardPrefs.SPACEBAR_SWIPE_DIR_LEFT_NEXT.equals(dir)) {
            return text(R.string.gboard_patches_spacebar_swipe_lang_dir_left_next);
        }
        return text(R.string.gboard_patches_spacebar_swipe_lang_dir_right_next);
    }

    private String text(int resId) {
        return GboardSettingsText.get(textContext, resId);
    }
}
