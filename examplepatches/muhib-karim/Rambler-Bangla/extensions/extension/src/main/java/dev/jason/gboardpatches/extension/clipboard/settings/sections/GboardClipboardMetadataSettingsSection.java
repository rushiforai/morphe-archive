package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.List;

final class GboardClipboardMetadataSettingsSection {
    void appendRows(List<GboardPatchesSettingsContract.Row> rows, GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, boolean clipboardEnabled) {
        Context ctx = host.getContext();
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_show_expiry_countdown),
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_show_expiry_countdown_summary),
                clipboardEnabled, GboardClipboardSettings.readClipboardShowCountdown(preferences),
                v -> preferences.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_SHOW_COUNTDOWN, v).apply(),
                GboardClipboardSettingsSupport.singlePreview(ctx, R.string.gboard_patches_pref_show_expiry_countdown,
                        "settings-previews/clipboard/show_expiry_countdown.png", R.string.gboard_patches_preview_countdown_caption)));
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_show_creation_time),
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_show_creation_time_summary),
                clipboardEnabled, GboardClipboardSettings.readClipboardShowCreationTime(preferences),
                v -> preferences.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_SHOW_CREATION_TIME, v).apply(),
                GboardClipboardSettingsSupport.singlePreview(ctx, R.string.gboard_patches_pref_show_creation_time,
                        "settings-previews/clipboard/show_creation_time.png", R.string.gboard_patches_preview_creation_time_caption)));
        boolean showOrderIndex = GboardClipboardSettings.readClipboardShowOrderIndex(preferences);
        rows.add(new GboardPatchesSettingsContract.ToggleRow(
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_show_order_index),
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_show_order_index_summary),
                clipboardEnabled, showOrderIndex,
                v -> preferences.edit().putBoolean(GboardClipboardSettings.PREF_KEY_CLIPBOARD_SHOW_ORDER_INDEX, v).apply(),
                GboardClipboardSettingsSupport.singlePreview(ctx, R.string.gboard_patches_pref_show_order_index,
                        "settings-previews/clipboard/show_order_index.png", R.string.gboard_patches_preview_order_index_caption)));
        String sel = GboardClipboardSettings.readClipboardOrderIndexMode(preferences);
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_order_index_direction),
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_order_index_direction_summary),
                GboardSettingsText.get(ctx, GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST.equals(sel)
                        ? R.string.gboard_patches_order_index_oldest_first : R.string.gboard_patches_order_index_newest_first_default),
                clipboardEnabled && showOrderIndex, () -> showOrderIndexDirectionDialog(host, preferences)));
    }

    private void showOrderIndexDirectionDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences preferences) {
        Context ctx = host.getContext();
        GboardPatchesSettingsContract.showChoiceDialog(host, GboardSettingsText.get(ctx, R.string.gboard_patches_pref_order_index_direction),
                new String[] { GboardSettingsText.get(ctx, R.string.gboard_patches_order_index_newest_first_default),
                        GboardSettingsText.get(ctx, R.string.gboard_patches_order_index_oldest_first) },
                new String[] { GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_NEWEST_FIRST,
                        GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST },
                GboardClipboardSettings.readClipboardOrderIndexMode(preferences), "", () -> { },
                v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_ORDER_INDEX_MODE, v).apply());
    }
}
