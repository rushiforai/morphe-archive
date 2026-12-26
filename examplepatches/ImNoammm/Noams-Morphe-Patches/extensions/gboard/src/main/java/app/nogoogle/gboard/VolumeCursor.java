package app.nogoogle.gboard;

import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.text.TextDirectionHeuristics;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

/** "Volume keys move the cursor" (No-Google settings → Keyboard). */
@SuppressWarnings("unused")
public final class VolumeCursor {
    private static final int LOOK = 1000; // characters on each side

    private static boolean taken;

    private VolumeCursor() {
    }

    /** Called with each hardware key before Gboard's own code: true keeps it from Gboard and from Android. */
    public static boolean key(InputMethodService ime, int key, KeyEvent event) {
        if (key != KeyEvent.KEYCODE_VOLUME_UP && key != KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN) { // comes again and again while the key is held
            taken = NoGoogleSettings.bool(NoGoogleSettings.VOLUME_CURSOR) && ime.isInputViewShown()
                    && move(ime, key == KeyEvent.KEYCODE_VOLUME_UP);
        }
        return taken;
    }

    /** One step to the left or right on the screen, as an arrow key does it. False in an empty field. */
    private static boolean move(InputMethodService ime, boolean left) {
        InputConnection text = ime.getCurrentInputConnection();
        EditorInfo field = ime.getCurrentInputEditorInfo();
        if (text == null || field == null) return false;
        if (field.inputType != InputType.TYPE_NULL) { // that is a terminal, which doesn't tell what's in it
            String before = string(text.getTextBeforeCursor(LOOK, 0)), after = string(text.getTextAfterCursor(LOOK, 0));
            boolean selected = !TextUtils.isEmpty(text.getSelectedText(0));
            if (!selected && before.isEmpty() && after.isEmpty()) return false;
            // At the end of the text an arrow key goes on to the app's next field or button
            if (!selected && (left != rightToLeft(before, after) ? before : after).isEmpty()) return true;
        }
        ime.sendDownUpKeyEvents(left ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT);
        return true;
    }

    private static String string(CharSequence text) {
        return text == null ? "" : text.toString();
    }

    /** The line the cursor is in reads from right to left. */
    private static boolean rightToLeft(String before, String after) {
        String line = before.substring(before.lastIndexOf('\n') + 1) + after.split("\n", 2)[0];
        return TextDirectionHeuristics.FIRSTSTRONG_LTR.isRtl(line, 0, line.length());
    }
}
