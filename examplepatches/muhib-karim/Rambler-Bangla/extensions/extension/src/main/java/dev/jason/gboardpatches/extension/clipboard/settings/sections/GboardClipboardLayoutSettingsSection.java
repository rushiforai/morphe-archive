package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.List;

final class GboardClipboardLayoutSettingsSection {
    private static final String COLUMN_COUNT_RANGE_HINT = "1-10";

    void appendRows(List<GboardPatchesSettingsContract.Row> rows, GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, boolean clipboardEnabled) {
        Context context = host.getContext();
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                GboardSettingsText.get(context, R.string.gboard_patches_pref_clipboard_columns),
                GboardSettingsText.get(context, R.string.gboard_patches_pref_clipboard_columns_summary),
                currentColumnCountLabel(context, preferences), clipboardEnabled, () -> showColumnCountDialog(host, preferences),
                GboardClipboardSettingsSupport.preview(context, R.string.gboard_patches_pref_clipboard_columns,
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        "settings-previews/clipboard/column_count_one.png", R.string.gboard_patches_preview_column_count_one_caption,
                        "settings-previews/clipboard/column_count_three.png", R.string.gboard_patches_preview_column_count_three_caption)));
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                GboardSettingsText.get(context, R.string.gboard_patches_pref_content_max_lines),
                GboardSettingsText.get(context, R.string.gboard_patches_pref_content_max_lines_summary),
                currentPreviewLinesLabel(context, preferences), clipboardEnabled, () -> showPreviewLinesDialog(host, preferences),
                GboardClipboardSettingsSupport.preview(context, R.string.gboard_patches_pref_content_max_lines,
                        GboardPatchesSettingsContract.PreviewLayout.STACKED,
                        "settings-previews/clipboard/preview_lines_default_5.png", R.string.gboard_patches_preview_lines_default_caption,
                        "settings-previews/clipboard/preview_lines_extended_8.png", R.string.gboard_patches_preview_lines_extended_caption)));
    }

    private void showColumnCountDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences preferences) {
        Context context = host.getContext();
        String title = GboardSettingsText.get(context, R.string.gboard_patches_pref_clipboard_columns);
        String[] labels = {
                GboardSettingsText.get(context, R.string.gboard_patches_clipboard_columns_one),
                GboardSettingsText.get(context, R.string.gboard_patches_clipboard_columns_two_default),
                GboardSettingsText.get(context, R.string.gboard_patches_clipboard_columns_three),
                GboardSettingsText.get(context, R.string.gboard_patches_option_custom)
        };
        String[] values = {
                Integer.toString(GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_ONE),
                Integer.toString(GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_TWO),
                Integer.toString(GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_THREE),
                GboardClipboardSettings.PREF_VALUE_CUSTOM
        };
        int cur = GboardClipboardSettings.readClipboardColumnCount(preferences);
        String sel = cur >= GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_ONE && cur <= GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_THREE
                ? Integer.toString(cur) : GboardClipboardSettings.PREF_VALUE_CUSTOM;
        GboardPatchesSettingsContract.showChoiceDialog(host, title, labels, values, sel, GboardClipboardSettings.PREF_VALUE_CUSTOM,
                () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host, title, COLUMN_COUNT_RANGE_HINT, cur, v -> {
                    if (v < GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_MIN || v > GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_MAX) {
                        throw new IllegalArgumentException(COLUMN_COUNT_RANGE_HINT);
                    }
                    preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_COLUMN_COUNT, Integer.toString(v)).apply();
                }),
                v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_COLUMN_COUNT, v).apply());
    }

    private void showPreviewLinesDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences preferences) {
        Context context = host.getContext();
        String[] labels = {
                GboardSettingsText.get(context, R.string.gboard_patches_content_max_lines_option_five_default),
                GboardSettingsText.get(context, R.string.gboard_patches_content_max_lines_option_ten),
                GboardSettingsText.get(context, R.string.gboard_patches_option_custom)
        };
        String[] values = {
                Integer.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_CONTENT_MAX_LINES),
                Integer.toString(GboardClipboardSettings.CLIPBOARD_CONTENT_MAX_LINES_EXTENDED),
                GboardClipboardSettings.PREF_VALUE_CUSTOM
        };
        GboardPatchesSettingsContract.showChoiceDialog(host, GboardSettingsText.get(context, R.string.gboard_patches_pref_content_max_lines),
                labels, values, GboardClipboardSettingsSupport.readSelectionValue(preferences, GboardClipboardSettings.PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES,
                        Integer.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_CONTENT_MAX_LINES)),
                GboardClipboardSettings.PREF_VALUE_CUSTOM,
                () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host,
                        GboardSettingsText.get(context, R.string.gboard_patches_custom_content_max_lines_dialog_title),
                        GboardSettingsText.get(context, R.string.gboard_patches_custom_content_max_lines_dialog_hint),
                        GboardClipboardSettings.readClipboardContentMaxLinesCustomValue(preferences),
                        v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES, GboardClipboardSettings.PREF_VALUE_CUSTOM)
                                .putInt(GboardClipboardSettings.PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES_CUSTOM, v).apply()),
                v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES, v).apply());
    }

    private String currentColumnCountLabel(Context context, SharedPreferences preferences) {
        int sel = GboardClipboardSettings.readClipboardColumnCount(preferences);
        if (sel == GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_ONE) return GboardSettingsText.get(context, R.string.gboard_patches_clipboard_columns_one);
        if (sel == GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_TWO) return GboardSettingsText.get(context, R.string.gboard_patches_clipboard_columns_two_default);
        if (sel == GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_THREE) return GboardSettingsText.get(context, R.string.gboard_patches_clipboard_columns_three);
        return GboardClipboardSettingsSupport.formatCustomCountLabel(context, sel);
    }

    private String currentPreviewLinesLabel(Context context, SharedPreferences preferences) {
        String sel = GboardClipboardSettingsSupport.readSelectionValue(preferences, GboardClipboardSettings.PREF_KEY_CLIPBOARD_CONTENT_MAX_LINES,
                Integer.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_CONTENT_MAX_LINES));
        if (GboardClipboardSettings.PREF_VALUE_CUSTOM.equals(sel)) {
            return GboardClipboardSettingsSupport.formatCustomCountLabel(context, GboardClipboardSettings.readClipboardContentMaxLinesCustomValue(preferences));
        }
        return GboardSettingsText.get(context, Integer.toString(GboardClipboardSettings.CLIPBOARD_CONTENT_MAX_LINES_EXTENDED).equals(sel)
                ? R.string.gboard_patches_content_max_lines_option_ten : R.string.gboard_patches_content_max_lines_option_five_default);
    }
}
