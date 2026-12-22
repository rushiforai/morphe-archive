/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.preference.Preference;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.List;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.StringSetting;
import app.hushtumblr.extension.tumblr.timeline.PostRules;

/**
 * Owns the Words to hide and Allowed words rows, editor dialog, draft retention and live preview
 * section for {@link HushTumblrPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class WordListEditor {
    private static final String WORDS_DRAFT_STATE = "hushtumblr_words_draft";

    private final HushTumblrPreferenceFragment page;
    @Nullable private AlertDialog wordsDialog;
    @Nullable private EditText wordsField;
    @Nullable private String wordsDraft;
    private int wordsSelectionStart;
    private int wordsSelectionEnd;
    private boolean restoreWordsEditor;
    private boolean editingAllowedWords;

    WordListEditor(HushTumblrPreferenceFragment page) {
        this.page = page;
    }

    void restoreState(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) return;
        wordsDraft = savedInstanceState.getString(WORDS_DRAFT_STATE);
        editingAllowedWords = savedInstanceState.getBoolean(WORDS_DRAFT_STATE + "_allowed");
        wordsSelectionStart = savedInstanceState.getInt(WORDS_DRAFT_STATE + "_start");
        wordsSelectionEnd = savedInstanceState.getInt(WORDS_DRAFT_STATE + "_end");
        restoreWordsEditor = wordsDraft != null;
    }

    void saveState(Bundle outState) {
        rememberDraft();
        if (wordsDraft != null) {
            outState.putString(WORDS_DRAFT_STATE, wordsDraft);
            outState.putBoolean(WORDS_DRAFT_STATE + "_allowed", editingAllowedWords);
            outState.putInt(WORDS_DRAFT_STATE + "_start", wordsSelectionStart);
            outState.putInt(WORDS_DRAFT_STATE + "_end", wordsSelectionEnd);
        }
    }

    boolean resumeIfPending() {
        if (!restoreWordsEditor || page.getContext() == null) return false;
        Preference row = page.findPreference(editingAllowedWords
                ? HushTumblrPreferenceFragment.ALLOWED_WORDS_ROW
                : HushTumblrPreferenceFragment.HIDDEN_WORDS_ROW);
        if (row != null) showWords(HushTumblrPreferenceFragment.themed(page.getContext()), row);
        return true;
    }

    void close() {
        rememberDraft();
        wordsDialog = null;
        wordsField = null;
    }

    /**
     * The list Hide posts with these words looks for. A tap opens it in a box, one entry a line, and
     * Save keeps it for the next page that loads. Under the box, {@link WordPreviewSection} tries
     * the list on a post typed there.
     */
    Preference wordsRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.HIDDEN_WORDS_ROW);
        row.setTitle(L10n.t("Words to hide"));
        row.setPersistent(false);
        row.setSummary(summary(TextSettings.HIDDEN_WORDS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showWords(context, p);
            return true;
        });
        return row;
    }

    Preference allowedWordsRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.ALLOWED_WORDS_ROW);
        row.setTitle(L10n.t("Allowed words"));
        row.setPersistent(false);
        row.setSummary(summary(TextSettings.ALLOWED_WORDS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showWords(context, p);
            return true;
        });
        return row;
    }

    private void showWords(Context context, Preference row) {
        if (wordsDialog != null && wordsDialog.isShowing()) return;
        editingAllowedWords = HushTumblrPreferenceFragment.ALLOWED_WORDS_ROW.equals(row.getKey());
        StringSetting setting = editingAllowedWords ? TextSettings.ALLOWED_WORDS : TextSettings.HIDDEN_WORDS;
        EditText field = new EditText(context);
        field.setId(android.R.id.edit);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setImeOptions(EditorInfo.IME_FLAG_NO_FULLSCREEN | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        int editorHeight = context.getResources().getDisplayMetrics().heightPixels / 4;
        field.setMinHeight(Math.min(editorHeight,
                Math.round(96 * context.getResources().getDisplayMetrics().density)));
        field.setMaxHeight(editorHeight);
        field.setVerticalScrollBarEnabled(true);
        field.setOnTouchListener((view, event) -> {
            int action = event.getActionMasked();
            boolean finished = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL;
            // The draft scrolls under a finger before the surrounding help and error text does.
            view.getParent().requestDisallowInterceptTouchEvent(!finished
                    && (view.canScrollVertically(-1) || view.canScrollVertically(1)));
            return false;
        });
        field.setHint(L10n.t("One word or phrase a line"));
        field.setText(wordsDraft == null ? setting.savedValue() : wordsDraft);
        if (wordsDraft != null) {
            field.setSelection(Math.min(wordsSelectionStart, field.length()),
                    Math.min(wordsSelectionEnd, field.length()));
        }
        LinearLayout editor = new LinearLayout(context);
        editor.setOrientation(LinearLayout.VERTICAL);
        int inset = Math.round(24 * context.getResources().getDisplayMetrics().density);
        editor.setPaddingRelative(inset, 0, inset, 0);
        TextView explanation = new TextView(context);
        explanation.setText(editingAllowedWords
                ? L10n.t("Allowed words keep a post when the word filter would hide it. Other filters still apply.")
                : L10n.t("Match whole words or phrases in the fields you chose. Case doesn't matter."));
        explanation.setTextSize(14);
        explanation.setTextColor(ScreenColors.DEFAULT.summary);
        explanation.setPaddingRelative(0, 0, 0, Math.round(12 * context.getResources().getDisplayMetrics().density));
        editor.addView(explanation);
        TextView label = new TextView(context);
        label.setText(L10n.t("One word or phrase a line"));
        label.setTextSize(13);
        label.setTextColor(ScreenColors.DEFAULT.heading);
        label.setLabelFor(android.R.id.edit);
        label.setPaddingRelative(0, 0, 0, Math.round(6 * context.getResources().getDisplayMetrics().density));
        editor.addView(label);
        editor.addView(field, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView feedback = new TextView(context);
        feedback.setText(L10n.t("Changes are saved only when you tap Save."));
        feedback.setTextSize(14);
        feedback.setTextColor(ScreenColors.DEFAULT.summary);
        feedback.setPaddingRelative(0, Math.round(8 * context.getResources().getDisplayMetrics().density), 0, 0);
        SpokenLine spoken = new SpokenLine(feedback);
        editor.addView(feedback);
        editor.addView(WordPreviewSection.build(context, editingAllowedWords, field));
        ScreenColors.startSide(label);
        ScreenColors.startSide(field);
        ScreenColors.startSide(feedback);
        // While a save runs. The field stays on, as a field switched off lets go of focus and the
        // caret leaves the draft. It takes no edits instead, and the buttons check this.
        boolean[] saving = {false};
        // The line under the field says why the last Save didn't keep the words, until an edit.
        boolean[] lineSaysWhy = {false};
        InputFilter[] filters = field.getFilters();
        InputFilter[] held = Arrays.copyOf(filters, filters.length + 1);
        held[filters.length] = (source, start, end, dest, dstart, dend) ->
                saving[0] ? dest.subSequence(dstart, dend) : null;
        field.setFilters(held);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                if (lineSaysWhy[0]) {
                    lineSaysWhy[0] = false;
                    spoken.show(L10n.t("Changes are saved only when you tap Save."));
                }
            }
            @Override public void afterTextChanged(Editable text) { }
        });
        ScrollView body = new ScrollView(context);
        body.addView(editor, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = page.show(new AlertDialog.Builder(context)
                .setTitle(row.getTitle())
                .setView(body)
                .setPositiveButton(L10n.t("Save"), null)
                .setNegativeButton(L10n.t("Cancel"), null));
        if (dialog == null) return;
        // With no mode of its own the dialog pans for the keyboard: it slid up to the cursor and
        // left Save and Cancel under the Samsung keyboard at twice the text size. Resized, the
        // body scrolls and the buttons stay above the keyboard.
        Window window = dialog.getWindow();
        if (window != null) window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        wordsDialog = dialog;
        wordsField = field;
        restoreWordsEditor = false;
        dialog.setOnDismissListener(ignored -> {
            page.shownDialogs.remove(dialog);
            spoken.cancel();
            if (wordsDialog == dialog) {
                wordsDialog = null;
                wordsField = null;
            }
        });
        dialog.setOnCancelListener(ignored -> {
            if (wordsDialog == dialog) clearDraft();
        });
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(ignored -> {
            if (saving[0] || wordsDialog != dialog || !page.isAdded()) return;
            clearDraft();
            dialog.dismiss();
        });
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(ignored -> {
            if (saving[0] || wordsDialog != dialog || !dialog.isShowing() || !page.isAdded()) return;
            String words = field.getText().toString().trim();
            rememberDraft();
            saving[0] = true;
            HushTumblrPreferenceFragment.setEditorBusy(dialog, true);
            lineSaysWhy[0] = false;
            spoken.busy(L10n.t("Saving changes"));
            String[] outcome = new String[1];
            if (!HushTumblrPreferenceFragment.submitEdit(() -> {
                String error = null;
                try {
                    if (!SettingsBackup.saveText(setting, words)) {
                        error = L10n.t("Couldn't save the words. Your earlier list is unchanged. Try again.");
                    }
                } catch (SettingsBackup.Rejected refused) {
                    error = refused.reason == SettingsBackup.Reason.SIZE
                            ? L10n.t("This list is too large for a settings backup. Shorten it before saving. Your draft is still here.")
                            : L10n.t("Couldn't save the words. Your earlier list is unchanged. Try again.");
                } catch (RuntimeException unavailable) {
                    Logger.printInfo(() -> "Word list save failed", unavailable);
                    error = L10n.t("Couldn't save the words. Your earlier list is unchanged. Try again.");
                }
                outcome[0] = error;
            }, () -> {
                if (wordsDialog != dialog || !dialog.isShowing() || !page.isAdded()) return;
                saving[0] = false;
                HushTumblrPreferenceFragment.setEditorBusy(dialog, false);
                if (outcome[0] != null) {
                    showRefusal(spoken, feedback, outcome[0], lineSaysWhy);
                    return;
                }
                spoken.cancel();
                row.setSummary(summary(setting.savedValue()));
                clearDraft();
                dialog.dismiss();
                Utils.showToastShort(L10n.t("Words saved"));
            })) {
                saving[0] = false;
                HushTumblrPreferenceFragment.setEditorBusy(dialog, false);
                showRefusal(spoken, feedback, L10n.t("Couldn't start that. Try again in a moment."), lineSaysWhy);
            }
        });
    }

    /**
     * Says [message] on the line under the words field and scrolls the line into view, as the
     * keyboard can cover it. That line is the one place it's said: an error on the field and a
     * toast each had a screen reader read it again.
     */
    private static void showRefusal(SpokenLine spoken, TextView feedback, String message, boolean[] lineSaysWhy) {
        spoken.say(message);
        lineSaysWhy[0] = true;
        feedback.post(() -> feedback.requestRectangleOnScreen(
                new Rect(0, 0, feedback.getWidth(), feedback.getHeight()), true));
    }

    private void rememberDraft() {
        if (wordsField == null || wordsDialog == null || !wordsDialog.isShowing()) return;
        wordsDraft = wordsField.getText().toString();
        wordsSelectionStart = Math.max(0, wordsField.getSelectionStart());
        wordsSelectionEnd = Math.max(0, wordsField.getSelectionEnd());
        restoreWordsEditor = true;
    }

    private void clearDraft() {
        wordsDraft = null;
        restoreWordsEditor = false;
    }

    /** The words row's summary: the saved entries, or how to add the first. */
    static String summary(String saved) {
        List<String> words = PostRules.wordList(saved);
        if (words.isEmpty()) return L10n.t("The list is empty. Tap to add words or phrases.");
        return L10n.f("Looks for: %1$s", shown(words));
    }

    /**
     * The person's own [words] as one isolated run, comma separated as they'd type them. The row's
     * summary and the settings file preview both show the list this way.
     */
    static String shown(List<String> words) {
        return L10n.isolate(String.join(", ", words));
    }
}
