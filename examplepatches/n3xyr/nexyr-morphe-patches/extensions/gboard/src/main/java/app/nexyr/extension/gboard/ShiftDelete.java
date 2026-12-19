package app.nexyr.extension.gboard;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;

/**
 * Shift + delete deletes a word: while a finger holds Shift on the letters keyboard, pressing
 * delete deletes the word before the cursor (or the selection) instead of one letter, and keeps
 * deleting words while held.
 *
 * Shift works as usual. The delete finger is never given to Gboard; instead Gboard's Shift is told
 * a key was used with it, as for Shift + a letter: on its release, Gboard puts Shift back as it
 * was. Until then, holding Shift does not lock the capitals.
 */
@SuppressWarnings("unused")
public final class ShiftDelete {
    private static final String TAG = "NexyrShiftDelete";
    private static final long REPEAT_DELAY_MS = 400;
    private static final long REPEAT_INTERVAL_MS = 150;
    /** Characters looked at before the cursor to find the word. */
    private static final int LOOK_BEHIND = 256;
    private static final String[] SHIFT_KEYS = {"key_pos_shift", "key_pos_shift_right"};
    /** Gboard's key codes that lock the capitals (long press or double tap on Shift). */
    private static final int CAPS_LOCK = 115;
    private static final int LOCK_SHIFT = -10012;

    /** Added by the patch to Gboard's Shift state. */
    public interface ShiftState {
        /** A key other than Shift was used while Shift is held. */
        void nexyrShiftUsed();
    }

    private static int shiftPointerId = -1;
    private static int deletePointerId = -1;
    /** Shift + delete in progress: the capitals are not locked until Shift is lifted. */
    private static boolean noLock;
    private static WeakReference<ShiftState> shiftState = new WeakReference<>(null);

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final Runnable repeat = new Runnable() {
        @Override
        public void run() {
            if (deletePointerId == -1) return;
            deleteWord();
            handler.postDelayed(this, REPEAT_INTERVAL_MS);
        }
    };

    private ShiftDelete() {
    }

    /** 1 once the patch is applied. */
    static int applied() {
        return 0;
    }

    static boolean enabled() {
        return applied() != 0 && NexyrSettings.getBool(NexyrSettings.SHIFT_DELETE, true);
    }

    /** Patched at the start of Gboard's Shift state handling of Shift's keys. */
    public static void onShiftState(Object state) {
        if (state instanceof ShiftState && shiftState.get() != state) shiftState = new WeakReference<>((ShiftState) state);
    }

    /** Patched where Gboard's Shift state reads a Shift key's code: 0 drops a capitals lock. */
    public static int shiftKeycode(int code) {
        if (noLock && (code == CAPS_LOCK || code == LOCK_SHIFT)) {
            Log.d(TAG, "Shift + delete: capitals lock skipped");
            return 0;
        }
        return code;
    }

    /**
     * Patched at the start of the keyboard views' touch dispatch. Returns the event the keyboard
     * should get: the same one, a copy without the delete finger, or null to skip it.
     */
    public static MotionEvent onKeyboardTouch(View keyboard, MotionEvent event) {
        if (Touches.injecting || keyboard == null || event == null) return event;
        try {
            NexyrSettings.from(keyboard);
            return touch(keyboard, event);
        } catch (Throwable t) {
            Log.e(TAG, "touch failed", t);
            reset();
            return event;
        }
    }

    private static MotionEvent touch(View keyboard, MotionEvent event) {
        int action = event.getActionMasked();
        int index = event.getActionIndex();
        if (action == MotionEvent.ACTION_DOWN) reset();
        if (shiftPointerId == -1 && deletePointerId == -1 && !enabled()) return event;

        if (Touches.goesDown(event)) {
            int id = event.getPointerId(index);
            float x = event.getRawX(index);
            float y = event.getRawY(index);
            if (shiftPointerId == -1 && Touches.keyAt(keyboard, x, y, SHIFT_KEYS) != null) {
                shiftPointerId = id;
            } else if (shiftPointerId != -1 && deletePointerId == -1 && event.findPointerIndex(shiftPointerId) >= 0
                    && Touches.keyAt(keyboard, x, y, "key_pos_del") != null) {
                deletePointerId = id;
                Log.d(TAG, "Shift + delete: deleting a word");
                if (!noLock) {
                    noLock = true;
                    ShiftState state = shiftState.get();
                    if (state != null) state.nexyrShiftUsed();
                }
                deleteWord();
                handler.postDelayed(repeat, REPEAT_DELAY_MS);
            }
        }

        MotionEvent out = event;
        if (deletePointerId != -1) {
            boolean lifted = Touches.lifts(event, deletePointerId) || event.findPointerIndex(deletePointerId) < 0;
            out = Touches.remove(event, deletePointerId);
            if (lifted) stopDeleting();
        }
        if (shiftPointerId != -1 && (Touches.lifts(event, shiftPointerId) || event.findPointerIndex(shiftPointerId) < 0)) {
            // Gboard gets Shift's release in this event: no more capitals lock to skip after it.
            shiftPointerId = -1;
            noLock = false;
        }
        return out;
    }

    private static void stopDeleting() {
        deletePointerId = -1;
        handler.removeCallbacks(repeat);
    }

    private static void reset() {
        stopDeleting();
        shiftPointerId = -1;
        noLock = false;
    }

    private static void deleteWord() {
        InputConnection ic = NexyrSettings.connection();
        if (ic == null) return;
        ic.beginBatchEdit();
        try {
            ic.finishComposingText();
            CharSequence selected = ic.getSelectedText(0);
            if (selected != null && selected.length() > 0) {
                ic.commitText("", 1);
                return;
            }
            int length = wordLength(ic.getTextBeforeCursor(LOOK_BEHIND, 0));
            if (length > 0) ic.deleteSurroundingText(length, 0);
        } finally {
            ic.endBatchEdit();
        }
    }

    /**
     * Length of what Ctrl + Backspace deletes at the end of text: the spaces before the cursor, then
     * the word before them (letters, digits, '_'), or else a run of the same other character.
     */
    static int wordLength(CharSequence text) {
        if (text == null) return 0;
        int end = text.length();
        int i = end;
        while (i > 0 && Character.isWhitespace(Character.codePointBefore(text, i)) && text.charAt(i - 1) != '\n') {
            i -= Character.charCount(Character.codePointBefore(text, i));
        }
        if (i == 0) return end;
        int last = Character.codePointBefore(text, i);
        if (last == '\n') {
            // A line break alone, when nothing but spaces follows it.
            return i == end ? 1 : end - i;
        }
        if (isWordChar(last)) {
            while (i > 0 && isWordChar(Character.codePointBefore(text, i))) {
                i -= Character.charCount(Character.codePointBefore(text, i));
            }
        } else {
            while (i > 0 && Character.codePointBefore(text, i) == last) {
                i -= Character.charCount(last);
            }
        }
        return end - i;
    }

    private static boolean isWordChar(int c) {
        return Character.isLetterOrDigit(c) || c == '_' || Character.getType(c) == Character.NON_SPACING_MARK;
    }
}
