/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.misc.MessageFilters;

/**
 * The box Filter these words opens over a chat: one filter, filled with the message's text, that Save
 * adds to the end of a list {@link FilterEditor} edits whole. A filter that can't be used keeps the
 * box open and says why.
 */
public final class FilterPrompt {
    private FilterPrompt() {}

    /**
     * Shows the box over [activity], filled with [words]. [added] runs on the main thread once the
     * filter is on [list], before the box closes.
     */
    public static AlertDialog ask(Activity activity, StringSetting list, boolean channel, String words, Runnable added) {
        EditText field = new EditText(HushTelegramPreferenceFragment.themed(activity));
        field.setId(android.R.id.edit);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        // Someone else's words, so the keyboard learns nothing from them.
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI
                | EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        field.setFilters(new InputFilter[] {new InputFilter.LengthFilter(MessageFilters.MAX_FILTER_CHARS)});
        field.setSaveEnabled(false);
        field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        field.setHint(L10n.t("Words to hide"));
        field.setText(words);
        field.selectAll();
        EditorForm form = new EditorForm(field.getContext(), channel
                ? L10n.t("Channel posts with these words in them are left out on this phone. Keep only the part you don't want to see.")
                : L10n.t("Group messages with these words in them are left out on this phone. Keep only the part you don't want to see."));
        form.add(field, field.getHint().toString());

        AlertDialog dialog = new AlertDialog.Builder(HushTelegramPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Filter these words"))
                .setView(form)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
        ScreenColors.dialog(dialog);
        form.keepEdits(dialog);
        // The keyboard makes room rather than covering the buttons.
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        // Set after show, so Save doesn't close the box on its own.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String typed = field.getText().toString().trim();
            String refused = refusal(list.savedValue(), typed);
            if (refused != null) {
                form.refuse(field, refused);
                return;
            }
            // The list is read again where it's written, in case the settings page saved it meanwhile.
            HushTelegramPreferenceFragment.save(dialog, () -> {
                String now = list.savedValue();
                return refusal(now, typed) == null && (has(now, typed) || list.saveCommitted(with(now, typed)));
            }, landed -> {
                if (!landed) {
                    Logger.printInfo(() -> "Message filter not added: " + list.key);
                    form.refuse(field, L10n.t("Couldn't save the filters. Try again in a moment."));
                    return;
                }
                added.run();
                Utils.showToastShort(L10n.t("Filter added."));
                dialog.dismiss();
            });
        });
        field.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            return true;
        });
        field.requestFocus();
        return dialog;
    }

    /** Why [typed] can't join the list, or null when it can, or is on it already. */
    @Nullable
    static String refusal(String list, String typed) {
        if (typed.isEmpty()) return L10n.t("Type the words to hide.");
        if (has(list, typed)) return null;
        List<String> lines = MessageFilters.lines(list);
        if (lines.size() >= MessageFilters.MAX_FILTERS) {
            return L10n.f("A list holds up to %1$d filters.", MessageFilters.MAX_FILTERS);
        }
        long[] spent = new long[1];
        for (String line : lines) MessageFilters.problem(line, spent);
        if (MessageFilters.problem(typed, spent) != null) return L10n.t("That can't be used as a filter. Take off the slashes.");
        return MessageFilters.fits(MessageFilters.lines(with(list, typed))) ? null
                : L10n.t("This list is too long for a settings file. Remove a few lines.");
    }

    /** Whether the list holds the filter. Case doesn't matter to a filter, so it doesn't here. */
    private static boolean has(String list, String typed) {
        for (String line : MessageFilters.lines(list)) if (line.equalsIgnoreCase(typed)) return true;
        return false;
    }

    /** The list with the filter at its end. */
    private static String with(String list, String typed) {
        List<String> lines = new ArrayList<>(MessageFilters.lines(list));
        lines.add(typed);
        return MessageFilters.join(lines);
    }
}
