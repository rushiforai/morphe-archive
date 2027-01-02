package app.nogoogle.gboard.voice;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import app.nogoogle.gboard.Calculator;
import app.nogoogle.gboard.Fonts;
import app.nogoogle.gboard.KeyboardNote;
import app.nogoogle.gboard.Look;

/**
 * What was said when the keyboard closed before it was typed. A button over the suggestions types it once the keyboard
 * is open again: not by itself, since that can be another chat. Everything here runs on the main thread.
 */
public final class LeftoverText {
    private static final long OPENING_MS = 500; // until the keyboard is on screen
    private static final long KEEP_MS = 60 * 60_000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static String text; // only ever in memory
    private static long since;
    private static boolean spaceless; // its language has no spaces between words
    private static PopupWindow shown;
    private static String around; // the field's text around the cursor when it was shown

    private LeftoverText() {
    }

    /** From KeyboardNote, each time the keyboard opens or goes to another text field. */
    public static void keyboardShown(InputMethodService ime) {
        hide();
        MAIN.postDelayed(() -> show(ime), OPENING_MS);
    }

    /**
     * From Calculator, each time the text or the cursor changes. Once it's the text, the suggestions are needed: the button is
     * back when the keyboard opens again.
     */
    public static void typed(InputMethodService ime) {
        if (shown != null && !textAround(ime).equals(around)) hide();
    }

    /** Keeps it until it's typed or thrown away, an hour at most, together with what is still there from before. */
    static void keep(String more, boolean withoutSpaces) {
        text = text == null ? more : text + (withoutSpaces ? "" : " ") + more;
        spaceless = withoutSpaces;
        since = SystemClock.elapsedRealtime();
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

    /** Shows the button, or that it's still transcribing. Nothing when there is no text, or while voice typing is open. */
    static void show(InputMethodService ime) {
        hide();
        if (SystemClock.elapsedRealtime() - since > KEEP_MS) text = null;
        if (VoiceController.isOpen() || text == null && !VoiceController.transcribingClosed() || !ime.isInputViewShown()
                || Calculator.password(ime.getCurrentInputEditorInfo())) return;
        LinearLayout chip = new LinearLayout(ime);
        TextView insert = new TextView(ime);
        insert.setText(text == null ? "Transcribing…" : "Insert voice text");
        insert.setTextColor(Color.WHITE);
        insert.setTextSize(16);
        Fonts.applyLikeKeys(insert);
        insert.setGravity(Gravity.CENTER);
        insert.setPaddingRelative(Look.dp(ime, 48), 0, 0, 0); // as wide as the cross, so it's in the middle
        if (text != null) insert.setOnClickListener(v -> type(ime));
        chip.addView(insert, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        ImageView close = new ImageView(ime);
        close.setImageDrawable(Look.cross(ime));
        close.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        close.setScaleType(ImageView.ScaleType.CENTER);
        close.setContentDescription("Delete voice text");
        close.setOnClickListener(v -> {
            if (text == null) VoiceController.cancelClosed();
            text = null;
            hide();
        });
        chip.addView(close, new LinearLayout.LayoutParams(Look.dp(ime, 48), ViewGroup.LayoutParams.MATCH_PARENT));
        shown = KeyboardNote.overSuggestions(ime, chip, true);
        around = textAround(ime);
    }

    private static String textAround(InputMethodService ime) {
        InputConnection ic = ime.getCurrentInputConnection();
        return ic == null ? "" : "" + ic.getTextBeforeCursor(1000, 0) + ic.getTextAfterCursor(1000, 0);
    }

    private static void type(InputMethodService ime) {
        InputConnection ic = ime.getCurrentInputConnection();
        if (ic == null || text == null) return;
        ic.commitText(spaceless ? text : VoiceController.withLeadingSpace(ic, text), 1);
        text = null;
        hide();
    }
}
