package app.template.extension.samsungkeyboard.controls;

import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

/**
 * Moves the cursor of the app's text field with key events, as the keyboard's own cursor control does: arrows, and
 * Ctrl + Home / End for the start and end of the text. With Shift held the move selects text.
 */
final class CursorKeys {
    /** How much text on each side of the cursor is read to find its direction. */
    private static final int NEAR = 40;

    /** The arrow a volume key stands for (up = left, down = right), or 0 for any other key. */
    static int forVolumeKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_VOLUME_UP:
                return KeyEvent.KEYCODE_DPAD_LEFT;
            case KeyEvent.KEYCODE_VOLUME_DOWN:
                return KeyEvent.KEYCODE_DPAD_RIGHT;
            default:
                return 0;
        }
    }

    /**
     * Whether an arrow has somewhere to go. At the edge of the text an arrow would leave the field (the app moves its
     * focus to the next button), so it is not sent there. [before] and [after] are the text next to the
     * cursor, null when the app does not say. Arrows move on the screen: in right-to-left text, left leads to the end.
     * A field without an input type (a terminal) gets every arrow.
     */
    static boolean hasRoom(int key, CharSequence before, CharSequence after, boolean selection, int inputType) {
        if (selection || inputType == InputType.TYPE_NULL) return true;
        if (key != KeyEvent.KEYCODE_DPAD_LEFT && key != KeyEvent.KEYCODE_DPAD_RIGHT) return true;
        CharSequence ahead = key == KeyEvent.KEYCODE_DPAD_LEFT != isRightToLeft(before, after) ? before : after;
        return ahead == null || ahead.length() > 0;
    }

    /**
     * The direction of the text at the cursor: that of the nearest letter before it, else of the nearest one after it,
     * else left to right. Spaces, digits and punctuation have none of their own.
     */
    static boolean isRightToLeft(CharSequence before, CharSequence after) {
        for (int i = before == null ? -1 : before.length() - 1; i >= 0; i--) {
            int direction = direction(before.charAt(i));
            if (direction != 0) return direction < 0;
        }
        for (int i = 0; after != null && i < after.length(); i++) {
            int direction = direction(after.charAt(i));
            if (direction != 0) return direction < 0;
        }
        return false;
    }

    /** 1 for a left-to-right letter, -1 for a right-to-left one, else 0. */
    private static int direction(char letter) {
        byte direction = Character.getDirectionality(letter);
        if (direction == Character.DIRECTIONALITY_LEFT_TO_RIGHT) return 1;
        return direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT || direction == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC ? -1 : 0;
    }

    /** The modifier state of [key]: Ctrl for Home and End (the whole text, not the line), Shift while selecting. */
    static int metaState(int key, boolean select) {
        int meta = key == KeyEvent.KEYCODE_MOVE_HOME || key == KeyEvent.KEYCODE_MOVE_END
                ? KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON : 0;
        return select ? meta | KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON : meta;
    }

    /** Sends [key] to the text field; false when there is no field or no text to move in. At an edge of the text nothing is sent. */
    static boolean send(InputMethodService service, int key, boolean select) {
        InputConnection field = service.getCurrentInputConnection();
        if (field == null) return false;
        if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
            EditorInfo info = service.getCurrentInputEditorInfo();
            CharSequence selected = field.getSelectedText(0);
            CharSequence before = field.getTextBeforeCursor(NEAR, 0), after = field.getTextAfterCursor(NEAR, 0);
            if (!hasRoom(key, before, after, selected != null && selected.length() > 0,
                    info == null ? InputType.TYPE_NULL : info.inputType)) {
                return !isEmpty(before) || !isEmpty(after);
            }
        }
        // Text views read Shift from a Shift key that is down, not from the arrow's modifiers.
        int shift = KeyEvent.META_SHIFT_ON | KeyEvent.META_SHIFT_LEFT_ON;
        int meta = metaState(key, select);
        if (select) event(field, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SHIFT_LEFT, shift);
        event(field, KeyEvent.ACTION_DOWN, key, meta);
        event(field, KeyEvent.ACTION_UP, key, meta);
        if (select) event(field, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SHIFT_LEFT, 0);
        return true;
    }

    private static boolean isEmpty(CharSequence side) {
        return side != null && side.length() == 0;
    }

    private static void event(InputConnection field, int action, int key, int meta) {
        long now = SystemClock.uptimeMillis();
        field.sendKeyEvent(new KeyEvent(now, now, action, key, 0, meta, KeyCharacterMap.VIRTUAL_KEYBOARD, 0,
                KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE));
    }

    private CursorKeys() { }
}
