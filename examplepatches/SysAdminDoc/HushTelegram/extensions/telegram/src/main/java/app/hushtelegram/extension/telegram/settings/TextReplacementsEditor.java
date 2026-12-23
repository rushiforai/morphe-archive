/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.preference.Preference;
import android.text.InputType;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.misc.TextReplacements;

/**
 * The editor for Text replacements: one {@code short -> longer} per line. Save keeps the lines that
 * are one, leaves out the rest and says how many it left out.
 */
final class TextReplacementsEditor {
    static final String KEY = "action_text_replacements";

    private TextReplacementsEditor() {}

    /** What the row says under its title: how many there are, or how to add one. */
    static String summary() {
        int count = TextReplacements.saved().rules.size();
        if (count == 0) return L10n.t("Empty. Add one per line, like omw -> On my way.");
        return L10n.f("Replacements: %1$s", count);
    }

    /** Opens the editor over the settings page. The row's summary follows what's saved. */
    static AlertDialog open(Activity activity, Preference row) {
        EditText field = new EditText(HushTelegramPreferenceFragment.themed(activity));
        field.setId(android.R.id.edit);
        // No suggestions, or the keyboard would correct the very words this is for.
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setSingleLine(false);
        field.setMinLines(3);
        field.setMaxLines(6);
        field.setHorizontallyScrolling(false);
        field.setHint(L10n.t("One per line, like omw -> On my way"));
        field.setText(TextReplacements.saved().text());
        field.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        EditorForm form = new EditorForm(field.getContext(), L10n.f("Each line is a short text, an arrow and what it becomes. "
                + "%1$s in the longer text starts a new line. A short text has no spaces and can't start with @, # or /. "
                + "Lines that aren't like that are left out.", TextReplacements.NEW_LINE));
        form.add(field, field.getHint().toString());

        AlertDialog dialog = new AlertDialog.Builder(HushTelegramPreferenceFragment.themed(activity))
                .setTitle(L10n.t("Replacement list"))
                .setView(form)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
        ScreenColors.dialog(dialog);
        form.keepEdits(dialog);
        // The keyboard makes room rather than covering Save and Cancel.
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        // Set after show, so a list that can't be saved keeps the dialog and what was typed.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            TextReplacements.Parsed parsed = TextReplacements.parse(field.getText().toString());
            if (parsed.text().length() > TextReplacements.MAX_TEXT) {
                refuse(form, field, L10n.t("The list is too long. Take some out."));
                return;
            }
            HushTelegramPreferenceFragment.save(dialog, () -> TextReplacements.save(parsed), landed -> {
                if (!landed) {
                    refuse(form, field, L10n.t("Couldn't save the list. Try again."));
                    return;
                }
                row.setSummary(summary());
                dialog.dismiss();
                if (parsed.skipped > 0) Utils.showToastLong(L10n.f("Lines left out: %1$s.", parsed.skipped));
            });
        });
        return dialog;
    }

    private static void refuse(EditorForm form, EditText field, String reason) {
        form.refuse(field, reason);
        Utils.showToastLong(reason);
    }
}
