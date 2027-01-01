package app.laftel.extension.text;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.Toast;

/**
 * Puts text into one of the app's inputs as if it was typed: the input's own text watchers tell JS.
 * Nothing is sent from here.
 */
public final class TextInsert {

    private TextInsert() {
    }

    /** Start of the selection (or the cursor); the end of the text when there is none. */
    public static int start(EditText input) {
        int start = Math.min(input.getSelectionStart(), input.getSelectionEnd());
        int end = Math.max(input.getSelectionStart(), input.getSelectionEnd());
        return start < 0 || end > input.length() ? input.length() : start;
    }

    /** End of the selection (or the cursor); the end of the text when there is none. */
    public static int end(EditText input) {
        int start = Math.min(input.getSelectionStart(), input.getSelectionEnd());
        int end = Math.max(input.getSelectionStart(), input.getSelectionEnd());
        return start < 0 || end > input.length() ? input.length() : end;
    }

    /**
     * Adds value at the cursor, or over the selection.
     *
     * @param tooLong toast when the input's length limit would cut value: all of it is added or nothing.
     * @return whether it was added.
     */
    public static boolean insert(EditText input, String value, String tooLong) {
        Editable text = input.getText();
        if (text == null) return false;
        int start = start(input);
        int end = end(input);
        for (InputFilter filter : input.getFilters()) {
            CharSequence allowed = filter.filter(value, 0, value.length(), text, start, end);
            if (allowed != null && allowed.length() < value.length()) {
                Toast.makeText(input.getContext(), tooLong, Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        input.beginBatchEdit();
        try {
            // A Korean syllable is usually still being composed here: keep it as it is.
            BaseInputConnection.removeComposingSpans(text);
            text.replace(start, end, value);
            input.setSelection(Math.min(start + value.length(), input.length()));
        } finally {
            input.endBatchEdit();
        }
        // The text changed outside the keyboard: without this it would go on composing the old syllable.
        InputMethodManager imm = (InputMethodManager) input.getContext()
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.restartInput(input);
        return true;
    }
}
