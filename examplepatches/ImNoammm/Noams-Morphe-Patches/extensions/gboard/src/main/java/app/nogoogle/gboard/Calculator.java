package app.nogoogle.gboard;

import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.PopupWindow;
import android.widget.TextView;

import app.nogoogle.gboard.voice.LeftoverText;

import java.text.DecimalFormatSymbols;

/**
 * "Calculator" (off by default): "=" after a sum shows the answer over the suggestions, and a tap adds it to the
 * text. Everything here runs on the main thread.
 */
@SuppressWarnings("unused")
public final class Calculator {
    private static final int LOOK_BACK = 80; // characters before the cursor
    private static final long PAUSE_MS = 120; // fast typing asks the app for its text only once
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static PopupWindow shown;

    private Calculator() {
    }

    /** Patched in at the start of Gboard's onUpdateSelection: the text or the cursor changed. */
    public static void typed(InputMethodService ime) {
        LeftoverText.typed(ime);
        hide();
        if (NoGoogleSettings.bool(NoGoogleSettings.CALCULATOR)) MAIN.postDelayed(() -> look(ime), PAUSE_MS);
    }

    static void hide() {
        MAIN.removeCallbacksAndMessages(null);
        PopupWindow p = shown;
        shown = null;
        try {
            if (p != null) p.dismiss();
        } catch (RuntimeException ignored) { // the keyboard went away meanwhile
        }
    }

    private static void look(InputMethodService ime) {
        EditorInfo field = ime.getCurrentInputEditorInfo();
        InputConnection text = ime.getCurrentInputConnection();
        if (text == null || password(field) || !ime.isInputViewShown()) return;
        CharSequence before = text.getTextBeforeCursor(LOOK_BACK, 0);
        if (before == null) return;
        String answer = Sum.answer(before, DecimalFormatSymbols.getInstance().getDecimalSeparator());
        if (answer != null) show(ime, answer);
    }

    public static boolean password(EditorInfo field) {
        int type = field == null ? 0 : field.inputType;
        int variation = type & InputType.TYPE_MASK_VARIATION;
        return (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
                ? variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                : variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
    }

    private static void show(InputMethodService ime, String answer) {
        float dp = ime.getResources().getDisplayMetrics().density;
        TextView chip = new TextView(ime);
        chip.setText(answer);
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(18);
        Fonts.applyLikeKeys(chip);
        chip.setGravity(Gravity.CENTER);
        chip.setMinWidth((int) (96 * dp));
        chip.setPadding((int) (20 * dp), 0, (int) (20 * dp), 0);
        chip.setOnClickListener(v -> {
            hide();
            InputConnection text = ime.getCurrentInputConnection();
            if (text != null) text.commitText(answer, 1);
        });
        shown = KeyboardNote.overSuggestions(ime, chip, false);
    }
}
