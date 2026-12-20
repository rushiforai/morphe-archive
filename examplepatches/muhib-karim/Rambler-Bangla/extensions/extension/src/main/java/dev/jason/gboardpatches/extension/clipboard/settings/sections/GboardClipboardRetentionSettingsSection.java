package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.List;

final class GboardClipboardRetentionSettingsSection {
    void appendRows(List<GboardPatchesSettingsContract.Row> rows, GboardPatchesSettingsContract.FeatureHost host,
            SharedPreferences preferences, boolean clipboardEnabled) {
        Context ctx = host.getContext();
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_ttl),
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_ttl_summary),
                currentTtlLabel(ctx, preferences), clipboardEnabled, () -> showTtlDialog(host, preferences)));
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_max_count),
                GboardSettingsText.get(ctx, R.string.gboard_patches_pref_max_count_summary),
                currentMaxCountLabel(ctx, preferences), clipboardEnabled, () -> showMaxCountDialog(host, preferences)));
    }

    private void showTtlDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences preferences) {
        Context ctx = host.getContext();
        String[] labels = {
                GboardSettingsText.get(ctx, R.string.gboard_patches_ttl_option_one_minute),
                GboardSettingsText.get(ctx, R.string.gboard_patches_ttl_option_one_hour_default),
                GboardSettingsText.get(ctx, R.string.gboard_patches_option_infinite),
                GboardSettingsText.get(ctx, R.string.gboard_patches_option_custom)
        };
        String[] values = {
                Long.toString(GboardClipboardSettings.TTL_ONE_MINUTE_MS),
                Long.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_TTL_MS),
                Long.toString(GboardClipboardSettings.INFINITE_TTL_MS),
                GboardClipboardSettings.PREF_VALUE_CUSTOM
        };
        GboardPatchesSettingsContract.showChoiceDialog(host, GboardSettingsText.get(ctx, R.string.gboard_patches_pref_ttl), labels, values,
                GboardClipboardSettingsSupport.readSelectionValue(preferences, GboardClipboardSettings.PREF_KEY_CLIPBOARD_TTL_MS,
                        Long.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_TTL_MS)),
                GboardClipboardSettings.PREF_VALUE_CUSTOM,
                () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host,
                        GboardSettingsText.get(ctx, R.string.gboard_patches_custom_ttl_dialog_title),
                        GboardSettingsText.get(ctx, R.string.gboard_patches_custom_ttl_dialog_hint),
                        GboardClipboardSettings.readClipboardTtlCustomMinutes(preferences),
                        v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_TTL_MS, GboardClipboardSettings.PREF_VALUE_CUSTOM)
                                .putInt(GboardClipboardSettings.PREF_KEY_CLIPBOARD_TTL_CUSTOM_MINUTES, v).apply()),
                v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_TTL_MS, v).apply());
    }

    private void showMaxCountDialog(GboardPatchesSettingsContract.FeatureHost host, SharedPreferences preferences) {
        Context ctx = host.getContext();
        String[] labels = {
                GboardSettingsText.get(ctx, R.string.gboard_patches_max_count_option_ten),
                GboardSettingsText.get(ctx, R.string.gboard_patches_max_count_option_hundred_default),
                GboardSettingsText.get(ctx, R.string.gboard_patches_option_infinite),
                GboardSettingsText.get(ctx, R.string.gboard_patches_option_custom)
        };
        String[] values = {
                Integer.toString(GboardClipboardSettings.MAX_COUNT_TEN),
                Integer.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_MAX_COUNT),
                Integer.toString(GboardClipboardSettings.INFINITE_MAX_COUNT),
                GboardClipboardSettings.PREF_VALUE_CUSTOM
        };
        GboardPatchesSettingsContract.showChoiceDialog(host, GboardSettingsText.get(ctx, R.string.gboard_patches_pref_max_count), labels, values,
                GboardClipboardSettingsSupport.readSelectionValue(preferences, GboardClipboardSettings.PREF_KEY_CLIPBOARD_MAX_COUNT,
                        Integer.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_MAX_COUNT)),
                GboardClipboardSettings.PREF_VALUE_CUSTOM,
                () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host,
                        GboardSettingsText.get(ctx, R.string.gboard_patches_custom_max_count_dialog_title),
                        GboardSettingsText.get(ctx, R.string.gboard_patches_custom_max_count_dialog_hint),
                        GboardClipboardSettings.readClipboardMaxCountCustomValue(preferences),
                        v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_MAX_COUNT, GboardClipboardSettings.PREF_VALUE_CUSTOM)
                                .putInt(GboardClipboardSettings.PREF_KEY_CLIPBOARD_MAX_COUNT_CUSTOM, v).apply()),
                v -> preferences.edit().putString(GboardClipboardSettings.PREF_KEY_CLIPBOARD_MAX_COUNT, v).apply());
    }

    private String currentTtlLabel(Context ctx, SharedPreferences prefs) {
        String sel = GboardClipboardSettingsSupport.readSelectionValue(prefs, GboardClipboardSettings.PREF_KEY_CLIPBOARD_TTL_MS,
                Long.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_TTL_MS));
        if (GboardClipboardSettings.PREF_VALUE_CUSTOM.equals(sel)) return GboardClipboardSettingsSupport.formatCustomMinutesLabel(ctx, GboardClipboardSettings.readClipboardTtlCustomMinutes(prefs));
        if (Long.toString(GboardClipboardSettings.TTL_ONE_MINUTE_MS).equals(sel)) return GboardSettingsText.get(ctx, R.string.gboard_patches_ttl_option_one_minute);
        return GboardSettingsText.get(ctx, Long.toString(GboardClipboardSettings.INFINITE_TTL_MS).equals(sel)
                ? R.string.gboard_patches_option_infinite : R.string.gboard_patches_ttl_option_one_hour_default);
    }

    private String currentMaxCountLabel(Context ctx, SharedPreferences prefs) {
        String sel = GboardClipboardSettingsSupport.readSelectionValue(prefs, GboardClipboardSettings.PREF_KEY_CLIPBOARD_MAX_COUNT,
                Integer.toString(GboardClipboardSettings.DEFAULT_CLIPBOARD_MAX_COUNT));
        if (GboardClipboardSettings.PREF_VALUE_CUSTOM.equals(sel)) return GboardClipboardSettingsSupport.formatCustomCountLabel(ctx, GboardClipboardSettings.readClipboardMaxCountCustomValue(prefs));
        if (Integer.toString(GboardClipboardSettings.MAX_COUNT_TEN).equals(sel)) return GboardSettingsText.get(ctx, R.string.gboard_patches_max_count_option_ten);
        return GboardSettingsText.get(ctx, Integer.toString(GboardClipboardSettings.INFINITE_MAX_COUNT).equals(sel)
                ? R.string.gboard_patches_option_infinite : R.string.gboard_patches_max_count_option_hundred_default);
    }
}
