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
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.misc.KeptLook;
import app.hushtelegram.extension.telegram.misc.TitleEmoji;

/**
 * The editor for the two words a message can carry next to its time ({@link KeptLook}): the one on a
 * kept message, and the one on an edited message. Save cleans what was typed and keeps the dialog
 * open on text that's too long. Empty goes back to the usual word. No restart: a chat measures its
 * bubbles again when it's opened.
 */
final class MarkEditor {
    /** The row for the word on a kept message. */
    static final String DELETED_KEY = "action_deleted_mark";
    /** The row for the word on an edited message. */
    static final String EDITED_KEY = "action_edited_mark";

    private MarkEditor() {}

    static String title(StringSetting setting) {
        return setting == Settings.EDITED_MARK ? L10n.t("Your word for edited") : L10n.t("Your word for deleted");
    }

    /** What the row says under its title: the saved word, or what the row is for. */
    static String summary(StringSetting setting) {
        String saved = setting.savedValue();
        boolean own = saved != null && !saved.isEmpty();
        if (setting == Settings.EDITED_MARK) {
            return own ? L10n.f("Edited messages say %1$s next to their time, on this phone only. Tap to change it.", L10n.isolate(saved))
                    : L10n.t("Type what an edited message says next to its time in place of Telegram's word. Only this phone shows it.");
        }
        return own ? L10n.f("Kept messages say %1$s next to their time. Tap to change it.", L10n.isolate(saved))
                : L10n.t("Type what a kept message says next to its time in place of deleted.");
    }

    /** Opens the editor over the settings page. The row's summary follows what's saved. */
    static AlertDialog open(Activity activity, Preference row, StringSetting setting) {
        EditText field = new EditText(HushTelegramPreferenceFragment.themed(activity));
        field.setId(android.R.id.edit);
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setHint(L10n.t("A word or an emoji"));
        field.setText(setting.savedValue());
        field.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        EditorForm form = new EditorForm(field.getContext(), setting == Settings.EDITED_MARK
                ? L10n.t("Shown next to the time of a message Telegram marks as edited. Only this phone shows it, and it works"
                        + " with Keep deleted messages off too. Leave it empty to keep Telegram's word. A chat that's open"
                        + " changes once you open it again.")
                : L10n.t("Shown next to the time of a message Keep deleted messages kept. Leave it empty to say deleted."
                        + " A chat that's open changes once you open it again."));
        form.add(field, field.getHint().toString());

        AlertDialog dialog = new AlertDialog.Builder(HushTelegramPreferenceFragment.themed(activity))
                .setTitle(title(setting))
                .setView(form)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
        ScreenColors.dialog(dialog);
        form.keepEdits(dialog);
        // The keyboard makes room rather than covering Save and Cancel.
        if (dialog.getWindow() != null) dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        // Set after show, so a word that can't be saved keeps the dialog and what was typed.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = TitleEmoji.clean(field.getText().toString());
            if (!KeptLook.allowed(value)) {
                refuse(form, field, L10n.t("That's too long. Try an emoji or two, or a short word."));
                return;
            }
            HushTelegramPreferenceFragment.save(dialog, () -> setting.saveCommitted(value), landed -> {
                if (!landed) {
                    refuse(form, field, L10n.t("Couldn't save the word. Try again in a moment."));
                    return;
                }
                row.setSummary(summary(setting));
                dialog.dismiss();
                Utils.showToastShort(L10n.t("Saved."));
            });
        });
        field.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            // The keyboard's Done is the Save button, and a Save that's waiting takes no second tap.
            if (dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled()) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            }
            return true;
        });
        return dialog;
    }

    private static void refuse(EditorForm form, EditText field, String why) {
        form.refuse(field, why);
        Utils.showToastLong(why);
    }
}
