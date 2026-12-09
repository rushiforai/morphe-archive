package dev.jason.gboardpatches.extension.clipboardcontentlimit;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.List;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardClipboardContentLimitSettingsRow {
    private static final String VALUE_UNLIMITED = "unlimited";
    private static final String VALUE_DEFAULT =
            Integer.toString(GboardClipboardContentLimitSettings.DEFAULT_MAX_CHARACTERS);
    private static final String VALUE_LARGE =
            Integer.toString(GboardClipboardContentLimitSettings.LARGE_PRESET_CHARACTERS);
    private static final String VALUE_CUSTOM = "custom";

    public void appendRow(List<GboardPatchesSettingsContract.Row> rows,
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host.getContext();
        SharedPreferences preferences =
                GboardClipboardContentLimitSettings.preferences(context);
        GboardClipboardContentLimitSettings.ensureDefault(preferences);
        boolean unlimited = GboardClipboardContentLimitSettings.readUnlimited(preferences);
        int currentValue =
                GboardClipboardContentLimitSettings.readMaxCharacters(preferences);
        String displayValue = unlimited
                ? GboardSettingsText.get(context,
                        R.string.gboard_patches_clipboard_content_limit_unlimited)
                : Integer.toString(currentValue);
        String currentChoice;
        if (unlimited) {
            currentChoice = VALUE_UNLIMITED;
        } else if (currentValue == GboardClipboardContentLimitSettings.DEFAULT_MAX_CHARACTERS) {
            currentChoice = VALUE_DEFAULT;
        } else if (currentValue == GboardClipboardContentLimitSettings.LARGE_PRESET_CHARACTERS) {
            currentChoice = VALUE_LARGE;
        } else {
            currentChoice = VALUE_CUSTOM;
        }
        String[] labels = {
                GboardSettingsText.get(context,
                        R.string.gboard_patches_clipboard_content_limit_option_unlimited),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_clipboard_content_limit_option_default),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_clipboard_content_limit_option_large),
                GboardSettingsText.get(context, R.string.gboard_patches_option_custom)
        };
        String[] values = {VALUE_UNLIMITED, VALUE_DEFAULT, VALUE_LARGE, VALUE_CUSTOM};
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                GboardSettingsText.get(context,
                        R.string.gboard_patches_clipboard_content_limit_title),
                GboardSettingsText.get(context,
                        R.string.gboard_patches_clipboard_content_limit_summary),
                displayValue,
                true,
                () -> GboardPatchesSettingsContract.showChoiceDialog(
                        host,
                        GboardSettingsText.get(context,
                                R.string.gboard_patches_clipboard_content_limit_dialog_title),
                        labels,
                        values,
                        currentChoice,
                        VALUE_CUSTOM,
                        () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(
                                host,
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_clipboard_content_limit_dialog_title),
                                GboardSettingsText.get(context,
                                        R.string.gboard_patches_clipboard_content_limit_dialog_hint),
                                currentValue,
                                value -> {
                                    GboardClipboardContentLimitSettings.writeMaxCharacters(
                                            context, value);
                                    GboardPatchesSettingsContract.refresh(host);
                                }),
                        selected -> {
                            if (VALUE_UNLIMITED.equals(selected)) {
                                GboardClipboardContentLimitSettings.writeUnlimited(context, true);
                            } else if (VALUE_DEFAULT.equals(selected)) {
                                GboardClipboardContentLimitSettings.writeMaxCharacters(
                                        context,
                                        GboardClipboardContentLimitSettings.DEFAULT_MAX_CHARACTERS);
                            } else if (VALUE_LARGE.equals(selected)) {
                                GboardClipboardContentLimitSettings.writeMaxCharacters(
                                        context,
                                        GboardClipboardContentLimitSettings.LARGE_PRESET_CHARACTERS);
                            }
                            GboardPatchesSettingsContract.refresh(host);
                        })));
    }
}
