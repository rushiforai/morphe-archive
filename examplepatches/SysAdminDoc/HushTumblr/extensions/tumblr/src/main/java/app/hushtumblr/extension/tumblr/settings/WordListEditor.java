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
import app.hushtumblr.extension.tumblr.ui.ReaderName;

/**
 * Owns the Words to hide, Allowed words, allowed blogs and tag set rows, their editor dialog, draft
 * retention and live preview section for {@link HushTumblrPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class WordListEditor {
    private static final String WORDS_DRAFT_STATE = "hushtumblr_words_draft";

    private enum Mode { HIDDEN_WORDS, ALLOWED_WORDS, REBLOG_ALLOWED_BLOGS, TAG_SETS, READER_NAME }

    private final HushTumblrPreferenceFragment page;
    @Nullable private AlertDialog wordsDialog;
    @Nullable private EditText wordsField;
    @Nullable private String wordsDraft;
    private int wordsSelectionStart;
    private int wordsSelectionEnd;
    /** The field had focus when the draft was kept, so a rebuilt editor gives it focus again. */
    private boolean wordsFocused;
    private boolean restoreWordsEditor;
    private Mode editingMode = Mode.HIDDEN_WORDS;

    WordListEditor(HushTumblrPreferenceFragment page) {
        this.page = page;
    }

    void restoreState(@Nullable Bundle savedInstanceState) {
        if (savedInstanceState == null) return;
        wordsDraft = savedInstanceState.getString(WORDS_DRAFT_STATE);
        String savedMode = savedInstanceState.getString(WORDS_DRAFT_STATE + "_mode");
        if (Mode.REBLOG_ALLOWED_BLOGS.name().equals(savedMode)) editingMode = Mode.REBLOG_ALLOWED_BLOGS;
        else if (Mode.TAG_SETS.name().equals(savedMode)) editingMode = Mode.TAG_SETS;
        else if (Mode.READER_NAME.name().equals(savedMode)) editingMode = Mode.READER_NAME;
        else if (Mode.ALLOWED_WORDS.name().equals(savedMode) || savedInstanceState.getBoolean(WORDS_DRAFT_STATE + "_allowed")) {
            editingMode = Mode.ALLOWED_WORDS;
        } else {
            editingMode = Mode.HIDDEN_WORDS;
        }
        wordsSelectionStart = savedInstanceState.getInt(WORDS_DRAFT_STATE + "_start");
        wordsSelectionEnd = savedInstanceState.getInt(WORDS_DRAFT_STATE + "_end");
        wordsFocused = savedInstanceState.getBoolean(WORDS_DRAFT_STATE + "_focused");
        restoreWordsEditor = wordsDraft != null;
    }

    void saveState(Bundle outState) {
        rememberDraft();
        if (wordsDraft != null) {
            outState.putString(WORDS_DRAFT_STATE, wordsDraft);
            outState.putString(WORDS_DRAFT_STATE + "_mode", editingMode.name());
            outState.putBoolean(WORDS_DRAFT_STATE + "_allowed", editingMode == Mode.ALLOWED_WORDS);
            outState.putInt(WORDS_DRAFT_STATE + "_start", wordsSelectionStart);
            outState.putInt(WORDS_DRAFT_STATE + "_end", wordsSelectionEnd);
            outState.putBoolean(WORDS_DRAFT_STATE + "_focused", wordsFocused);
        }
    }

    boolean resumeIfPending() {
        if (!restoreWordsEditor || page.getContext() == null) return false;
        String key;
        switch (editingMode) {
            case REBLOG_ALLOWED_BLOGS: key = HushTumblrPreferenceFragment.REBLOG_ALLOWED_BLOGS_ROW; break;
            case ALLOWED_WORDS: key = HushTumblrPreferenceFragment.ALLOWED_WORDS_ROW; break;
            case TAG_SETS: key = HushTumblrPreferenceFragment.TAG_SETS_ROW; break;
            case READER_NAME: key = HushTumblrPreferenceFragment.READER_NAME_ROW; break;
            default: key = HushTumblrPreferenceFragment.HIDDEN_WORDS_ROW;
        }
        Preference row = page.findPreference(key);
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

    Preference reblogAllowedBlogsRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.REBLOG_ALLOWED_BLOGS_ROW);
        row.setTitle(L10n.t("Always show reblogs from these blogs"));
        row.setPersistent(false);
        row.setSummary(blogSummary(TextSettings.REBLOG_ALLOWED_BLOGS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showWords(context, p);
            return true;
        });
        return row;
    }

    /** The sets Quick tags offers on Tumblr's tag screen, one a line in the box. */
    Preference tagSetsRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.TAG_SETS_ROW);
        row.setTitle(L10n.t("Your tag sets"));
        row.setPersistent(false);
        row.setSummary(tagSetSummary(TextSettings.TAG_SETS.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showWords(context, p);
            return true;
        });
        return row;
    }

    /** The name Fill in Y/N shows, in a box of one line. */
    Preference readerNameRow(Context context) {
        HushTumblrPreferenceFragment.Row row = new HushTumblrPreferenceFragment.Row(context);
        row.setKey(HushTumblrPreferenceFragment.READER_NAME_ROW);
        row.setTitle(L10n.t("Your name for Y/N"));
        row.setPersistent(false);
        row.setSummary(readerNameSummary(TextSettings.READER_NAME.savedValue()));
        row.setOnPreferenceClickListener(p -> {
            showWords(context, p);
            return true;
        });
        return row;
    }

    private void showWords(Context context, Preference row) {
        if (wordsDialog != null && wordsDialog.isShowing()) return;
        Mode mode = HushTumblrPreferenceFragment.REBLOG_ALLOWED_BLOGS_ROW.equals(row.getKey())
                ? Mode.REBLOG_ALLOWED_BLOGS
                : HushTumblrPreferenceFragment.TAG_SETS_ROW.equals(row.getKey())
                        ? Mode.TAG_SETS
                        : HushTumblrPreferenceFragment.READER_NAME_ROW.equals(row.getKey())
                                ? Mode.READER_NAME
                                : HushTumblrPreferenceFragment.ALLOWED_WORDS_ROW.equals(row.getKey())
                                        ? Mode.ALLOWED_WORDS
                                        : Mode.HIDDEN_WORDS;
        editingMode = mode;
        boolean editingBlogs = mode == Mode.REBLOG_ALLOWED_BLOGS;
        boolean editingTagSets = mode == Mode.TAG_SETS;
        boolean editingName = mode == Mode.READER_NAME;
        boolean editingAllowedWords = mode == Mode.ALLOWED_WORDS;
        String entries = editingBlogs ? L10n.t("One blog name a line")
                : editingTagSets ? L10n.t("Name: tag, tag, tag") : editingName ? L10n.t("Name")
                : L10n.t("One word or phrase a line");
        StringSetting setting = editingBlogs
                ? TextSettings.REBLOG_ALLOWED_BLOGS
                : editingTagSets ? TextSettings.TAG_SETS : editingName ? TextSettings.READER_NAME
                : editingAllowedWords ? TextSettings.ALLOWED_WORDS : TextSettings.HIDDEN_WORDS;
        EditText field = new EditText(context);
        field.setId(android.R.id.edit);
        field.setInputType(editingName ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PERSON_NAME
                | InputType.TYPE_TEXT_FLAG_CAP_WORDS : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setImeOptions(EditorInfo.IME_FLAG_NO_FULLSCREEN | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        int editorHeight = context.getResources().getDisplayMetrics().heightPixels / 4;
        if (!editingName) {
            field.setMinHeight(Math.min(editorHeight,
                    Math.round(96 * context.getResources().getDisplayMetrics().density)));
        }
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
        field.setHint(entries);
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
        explanation.setText(editingBlogs
                ? L10n.t("When reblogs are hidden, keep reblogs from these blogs. Other post filters still apply.")
                : editingTagSets ? L10n.t("Each line is a set: its name, a colon, then its tags with commas between them.")
                : editingName ? L10n.t("Y/N, y/n and (Y/N) standing alone in post text show as this name. Leave it empty to turn it off.")
                : editingAllowedWords
                        ? L10n.t("Allowed words keep a post when the word filter would hide it. Other filters still apply.")
                        : L10n.t("Match whole words or phrases in the fields you chose. Case doesn't matter."));
        explanation.setTextSize(14);
        explanation.setTextColor(ScreenColors.DEFAULT.summary);
        explanation.setPaddingRelative(0, 0, 0, Math.round(12 * context.getResources().getDisplayMetrics().density));
        editor.addView(explanation);
        TextView label = new TextView(context);
        label.setText(entries);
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
        if (!editingBlogs && !editingTagSets && !editingName) editor.addView(WordPreviewSection.build(context, editingAllowedWords, field));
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
        // A rebuilt editor would hand focus to its scrolling body, and the draft would look let go
        // of. Its caret was put back above; one tap on the focused field brings the keyboard.
        if (wordsDraft != null && wordsFocused) field.requestFocus();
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
            String raw = field.getText().toString().trim();
            String valueToSave;
            if (editingBlogs) {
                valueToSave = PostRules.validateBlogList(raw);
                if (valueToSave == null) {
                    showRefusal(spoken, feedback,
                            L10n.t("Enter valid Tumblr blog names, one a line."), lineSaysWhy);
                    return;
                }
            } else if (editingTagSets) {
                valueToSave = TagSets.validate(raw);
                if (valueToSave == null) {
                    showRefusal(spoken, feedback,
                            L10n.t("Each line needs a name, a colon and up to 30 tags, like art: my art, sketches."), lineSaysWhy);
                    return;
                }
            } else if (editingName) {
                valueToSave = ReaderName.clean(raw);
                if (valueToSave == null) {
                    showRefusal(spoken, feedback, L10n.t("Use one line of up to 40 characters."), lineSaysWhy);
                    return;
                }
            } else {
                valueToSave = raw;
            }
            rememberDraft();
            saving[0] = true;
            HushTumblrPreferenceFragment.setEditorBusy(dialog, true);
            lineSaysWhy[0] = false;
            spoken.busy(L10n.t("Saving changes"));
            String[] outcome = new String[1];
            if (!HushTumblrPreferenceFragment.submitEdit(() -> {
                String error = null;
                try {
                    if (!SettingsBackup.saveText(setting, valueToSave)) {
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
                row.setSummary(editingBlogs ? blogSummary(setting.savedValue())
                        : editingTagSets ? tagSetSummary(setting.savedValue())
                        : editingName ? readerNameSummary(setting.savedValue()) : summary(setting.savedValue()));
                clearDraft();
                dialog.dismiss();
                Utils.showToastShort(editingBlogs ? L10n.t("Blogs saved")
                        : editingTagSets ? L10n.t("Tag sets saved")
                        : editingName ? L10n.t("Name saved") : L10n.t("Words saved"));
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
        wordsFocused = wordsField.isFocused();
        restoreWordsEditor = true;
    }

    private void clearDraft() {
        wordsDraft = null;
        wordsFocused = false;
        restoreWordsEditor = false;
    }

    /** The words row's summary: the saved entries, or how to add the first. */
    static String summary(String saved) {
        List<String> words = PostRules.wordList(saved);
        if (words.isEmpty()) return L10n.t("The list is empty. Tap to add words or phrases.");
        return L10n.f("Looks for: %1$s", shown(words));
    }

    /** The reblog-allowed blogs row's summary: saved blog names, or how to add the first. */
    static String blogSummary(String saved) {
        List<String> blogs = PostRules.blogList(saved);
        if (blogs.isEmpty()) return L10n.t("The list is empty. Tap to add blog names.");
        return L10n.f("Always shows reblogs from: %1$s", shown(blogs));
    }

    /** The tag sets row's summary: what the sets are called, or how to add the first. */
    static String tagSetSummary(String saved) {
        List<String> names = TagSets.names(saved);
        if (names.isEmpty()) return L10n.t("The list is empty. Tap to add a set, or save one from the tag screen.");
        return L10n.f("Your sets: %1$s", shown(names));
    }

    /** The Y/N name row's summary: the saved name, or that Y/N stays as written. */
    static String readerNameSummary(String saved) {
        String name = ReaderName.clean(saved);
        if (name == null || name.isEmpty()) return L10n.t("No name set, so Y/N stays as it is. Tap to set one.");
        return L10n.f("Y/N shows as %1$s", L10n.isolate(name));
    }

    /**
     * The person's own [words] as one isolated run, comma separated as they'd type them. The row's
     * summary and the settings file preview both show the list this way.
     */
    static String shown(List<String> words) {
        return L10n.isolate(String.join(", ", words));
    }
}
