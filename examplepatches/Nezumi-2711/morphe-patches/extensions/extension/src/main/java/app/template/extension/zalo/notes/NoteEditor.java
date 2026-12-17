package app.template.extension.zalo.notes;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.richtext.RichTextConfig;
import app.template.extension.zalo.chat.richtext.RichTextEditor;
import app.template.extension.zalo.chat.richtext.RichTextParser;
import app.template.extension.zalo.chat.richtext.RichTextRun;
import app.template.extension.zalo.chat.richtext.RichTextSerializer;
import app.template.extension.zalo.chat.richtext.RichTextSpans;
import app.template.extension.zalo.chat.richtext.RichTextToolbar;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * The full-screen page of one conversation's private note: the conversation name as the title, a
 * multi-line field with the chat input's formatting toolbar (bold, italic, underline, strikethrough, size,
 * color, lists) under it, and a delete action. There is no Save button: the note is saved a moment after
 * the last edit, when the window loses focus and when the page closes; an empty note is deleted.
 */
public final class NoteEditor {
    private NoteEditor() { }

    private static final String TAG = "NoteEditor";
    private static final long AUTOSAVE_DELAY_MS = 1000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /**
     * Opens the editor for {@code uid}'s note of the signed-in account. {@code name} is the conversation name
     * (null for the generic title); {@code onClosed} runs on the main thread after the page closed and the note was saved.
     */
    public static void show(Context context, String uid, String name, Runnable onClosed) {
        try {
            Activity activity = context instanceof Activity ? (Activity) context : ZaloEnv.activityOf(context);
            if (activity == null) activity = NoteScreen.topActivity();
            String key = ConversationNotes.keyFor(uid);
            if (activity == null || key == null) {
                NezumiLog.w(Patch.CONVERSATION_NOTES, TAG, "editor not opened (activity=" + (activity != null)
                    + ", key=" + (key != null) + ")");
                return;
            }
            new Session(activity, key, name, onClosed).open();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(Patch.CONVERSATION_NOTES, TAG, "unable to open the note editor", failure);
        }
    }

    private static final class Session {
        private final Activity activity;
        private final String key;
        private final Runnable onClosed;
        private final boolean vi;
        private final boolean dark;
        private final String title;
        private EditText edit;
        private Dialog page;
        /** What is stored now (null for none): saving is skipped while the field still matches it. */
        private Note saved;
        private boolean finished;
        private final Runnable autosave = this::save;

        Session(Activity activity, String key, String name, Runnable onClosed) {
            this.activity = activity;
            this.key = key;
            this.onClosed = onClosed;
            this.vi = ZaloEnv.isVietnamese(Patch.CONVERSATION_NOTES, activity);
            this.dark = ZaloUi.isDarkMode(activity);
            this.title = name == null || name.trim().isEmpty() ? (vi ? "Ghi chú riêng" : "Private note") : name.trim();
        }

        void open() {
            saved = ConversationNotes.get(activity, key);
            page = ZaloUi.page(activity, title, dark);
            LinearLayout screen = replaceBody(page);
            addDeleteAction(screen);
            page.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | (saved == null ? WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    : WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN));
            page.setOnDismissListener(dialog -> close());
            page.show();
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            if (saved == null) edit.requestFocus();
        }

        /** Swaps the page's scrolling list for the field and the toolbar; returns the page's column. */
        private LinearLayout replaceBody(Dialog dialog) {
            View list = dialog.findViewById(android.R.id.content).findViewWithTag("nezumi-list");
            ViewGroup scroll = (ViewGroup) list.getParent();
            LinearLayout screen = (LinearLayout) scroll.getParent();
            int index = screen.indexOfChild(scroll);
            screen.removeView(scroll);

            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setBackgroundColor(ZaloUi.surface(activity, dark));

            edit = new EditText(activity);
            edit.setBackground(null);
            edit.setTextColor(ZaloUi.primaryText(activity, dark));
            edit.setHintTextColor(ZaloUi.secondaryText(dark));
            edit.setHint(vi ? "Ghi chú riêng, chỉ mình bạn xem được" : "Private note, only you can see it");
            edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            edit.setGravity(Gravity.TOP | Gravity.START);
            edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            edit.setFilters(new InputFilter[] { new InputFilter.LengthFilter(ConversationNotes.MAX_LENGTH) });
            edit.setVerticalScrollBarEnabled(true);
            int pad = ZaloUi.px(activity, 16);
            edit.setPadding(pad, pad, pad, pad);
            body.addView(edit, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            // Stored text first, then the editor, then its styles: the editor's watchers never see the load.
            if (saved != null) {
                edit.setText(saved.text);
                edit.setSelection(edit.getText().length());
            }

            FrameLayout bar = new FrameLayout(activity);
            bar.setBackgroundColor(ZaloUi.surface(activity, dark));
            FrameLayout placeholder = new FrameLayout(activity);
            bar.addView(placeholder, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0));
            body.addView(bar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
            RichTextEditor editor = RichTextToolbar.attach(bar, placeholder, edit);
            if (editor != null && saved != null && saved.styles != null) {
                List<RichTextRun> runs = RichTextParser.parse(saved.styles, saved.text);
                if (!runs.isEmpty()) editor.applyRuns(runs);
            }
            edit.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence text, int start, int before, int count) { }

                @Override
                public void afterTextChanged(Editable text) {
                    MAIN.removeCallbacks(autosave);
                    MAIN.postDelayed(autosave, AUTOSAVE_DELAY_MS);
                }
            });
            // Leaving the app or opening the delete dialog: keep what is typed (also covers a style-only change).
            edit.getViewTreeObserver().addOnWindowFocusChangeListener(hasFocus -> {
                if (!hasFocus) save();
            });
            screen.addView(body, index, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
            // The keyboard (adjustResize) and the navigation bar shrink the body from below, like the status bar from above.
            screen.setOnApplyWindowInsetsListener((view, insets) -> {
                view.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
                return insets;
            });
            return screen;
        }

        private void addDeleteAction(LinearLayout screen) {
            View titleView = screen.findViewWithTag(ZaloUi.PAGE_TITLE_TAG);
            if (!(titleView instanceof TextView) || !(titleView.getParent() instanceof LinearLayout)) return;
            int onHeader = ((TextView) titleView).getCurrentTextColor();
            LinearLayout header = (LinearLayout) titleView.getParent();
            String label = vi ? "Xoá ghi chú" : "Delete note";
            View action;
            Drawable icon = ZaloUi.zdsIcon(activity, "delete", dark);
            if (icon != null) {
                icon.setTint(onHeader);
                ImageView image = new ImageView(activity);
                image.setImageDrawable(icon);
                image.setScaleType(ImageView.ScaleType.CENTER);
                action = image;
            } else {
                TextView text = ZaloUi.text(activity, label, dark);
                text.setTextColor(onHeader);
                text.setGravity(Gravity.CENTER);
                text.setPadding(ZaloUi.px(activity, 16), 0, ZaloUi.px(activity, 16), 0);
                action = text;
            }
            action.setContentDescription(label);
            action.setOnClickListener(view -> confirmDelete(label));
            header.addView(action, new LinearLayout.LayoutParams(
                icon != null ? ZaloUi.px(activity, 56) : ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }

        private void confirmDelete(String label) {
            if (edit.getText().toString().trim().isEmpty() && saved == null) {
                page.dismiss();
                return;
            }
            ZaloUi.confirm(activity, dark, label + "?",
                vi ? "Ghi chú này sẽ bị xoá khỏi thiết bị và không thể khôi phục."
                    : "This note will be deleted from this device and cannot be restored.",
                vi ? "Hủy" : "Cancel", vi ? "Xoá" : "Delete", null, () -> {
                    MAIN.removeCallbacks(autosave);
                    finished = true;
                    ConversationNotes.remove(activity, key);
                    saved = null;
                    NezumiLog.i(Patch.CONVERSATION_NOTES, TAG, "note deleted");
                    page.dismiss();
                });
        }

        /** The text and styles in the field as a note stamped now, or null when the field is blank. */
        private Note current() {
            String text = edit.getText().toString();
            if (text.trim().isEmpty()) return null;
            String styles = RichTextSerializer.serialize(text, RichTextSpans.collectRuns(edit.getText()), RichTextConfig.current());
            return new Note(text, styles, System.currentTimeMillis());
        }

        /** Writes the field to the store when it differs from what is stored; a blank field deletes the note. */
        private void save() {
            if (finished) return;
            MAIN.removeCallbacks(autosave);
            try {
                Note note = current();
                if (note == null) {
                    if (saved != null) {
                        ConversationNotes.remove(activity, key);
                        saved = null;
                    }
                    return;
                }
                if (saved != null && saved.text.equals(note.text)
                        && (saved.styles == null ? note.styles == null : saved.styles.equals(note.styles))) {
                    return;
                }
                ConversationNotes.put(activity, key, note);
                saved = note;
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "note not saved", failure);
            }
        }

        private void close() {
            save();
            finished = true;
            MAIN.removeCallbacks(autosave);
            // The chat screen does not resume when chat info closes, so its header button follows the edit here.
            NoteHeader.refreshLast();
            if (onClosed != null) {
                try {
                    onClosed.run();
                } catch (RuntimeException failure) {
                    NezumiLog.swallowedOnce(Patch.CONVERSATION_NOTES, TAG, "closed callback failed", failure);
                }
            }
        }
    }
}
