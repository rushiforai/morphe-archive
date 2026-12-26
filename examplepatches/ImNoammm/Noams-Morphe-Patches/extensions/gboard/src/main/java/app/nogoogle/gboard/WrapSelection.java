package app.nogoogle.gboard;

import android.text.TextUtils;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

/**
 * "Wrap the selected text" (No-Google settings → Keyboard): a quote, a bracket or one of the marks chat apps use for bold
 * and italics goes around the selected text instead of replacing it.
 */
@SuppressWarnings("unused")
public final class WrapSelection {
    private static final String OPENING = "\"'`*_~([{<“‘«";
    private static final String CLOSING = "\"'`*_~)]}>”’»";

    private WrapSelection() {
    }

    /** Called before text goes to the app: true when it went around the selected text, so nothing is left to send. */
    public static boolean wrap(InputConnection app, CharSequence text) {
        int mark = text == null || text.length() != 1 ? -1 : OPENING.indexOf(text.charAt(0));
        if (mark < 0 || !NoGoogleSettings.bool(NoGoogleSettings.WRAP_SELECTION)) return false;
        if (Calculator.password(KeyboardNote.field())) return false; // nobody would see it there
        CharSequence selected = app.getSelectedText(0);
        if (TextUtils.isEmpty(selected)) return false;
        ExtractedText field = app.getExtractedText(new ExtractedTextRequest(), 0);
        app.beginBatchEdit();
        app.commitText(OPENING.charAt(mark) + selected.toString() + CLOSING.charAt(mark), 1);
        if (field != null) { // the text stays selected, so another mark can follow
            int start = field.startOffset + Math.min(field.selectionStart, field.selectionEnd) + 1;
            app.setSelection(start, start + selected.length());
        }
        app.endBatchEdit();
        return true;
    }
}
