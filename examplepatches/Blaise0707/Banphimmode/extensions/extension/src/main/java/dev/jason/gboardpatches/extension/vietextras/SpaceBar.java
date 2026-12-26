package dev.jason.gboardpatches.extension.vietextras;

import android.content.Context;
import android.content.SharedPreferences;
import android.inputmethodservice.InputMethodService;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;

import dev.jason.gboardpatches.extension.cursortrackpad.GboardCursorTrackpadSettings;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

/**
 * What holding the space bar does. Gboard has both a cursor mode and a list of languages for that,
 * and decides between them with settings of its own. If its list wants to open although the cursor
 * is wanted, the finger moves the cursor from here.
 */
final class SpaceBar {
    static final int CURSOR = 0;
    static final int LANGUAGES = 1;
    static final int NOTHING = 2;

    private static final int COLUMN_DP = 9;
    private static final int LINE_DP = 26;
    /** A finger that jumps does not send the cursor away. */
    private static final int MOST_STEPS = 8;
    private static final float FADED = 0.4f;
    private static final int FADE_MS = 90;

    private static WeakReference<View> touched = new WeakReference<>(null);
    private static boolean down;
    private static float x;
    private static float y;

    private static boolean moving;
    /** The rest of this touch is not for Gboard. */
    private static boolean ours;
    private static boolean cancelled;
    private static int pointer;
    private static float column;
    private static float line;
    private static WeakReference<View> faded = new WeakReference<>(null);

    /** What Gboard wanted to do the last time. */
    private static int stock;
    private static int held;
    private static int moved;

    private SpaceBar() {
    }

    static String status(Context context) {
        return "mode " + mode(context) + " held " + held + " (" + stock + ") moved " + moved;
    }

    static int mode(Context context) {
        SharedPreferences gboard = KeyboardHost.has(context, ExtrasSettings.FEATURE_TRACKPAD)
                ? GboardFlagRuntimeContext.preferencesOrNull(context) : null;
        if (gboard == null) return LANGUAGES;
        if (GboardCursorTrackpadSettings.readEnabled(gboard)) return CURSOR;
        return ExtrasSettings.spaceLanguages(context) ? LANGUAGES : NOTHING;
    }

    static void setMode(Context context, int mode) {
        ExtrasSettings.prefs(context).edit()
                .putBoolean(ExtrasSettings.KEY_SPACE_LANGUAGES, mode != NOTHING).apply();
        SharedPreferences gboard = GboardFlagRuntimeContext.preferencesOrNull(context);
        if (gboard != null) GboardCursorTrackpadSettings.writeEnabled(gboard, mode == CURSOR);
    }

    /** True if this was the space bar being held and Gboard should not show its languages. */
    static boolean onKey(InputMethodService service, Object event)
            throws ReflectiveOperationException {
        if (!KeyEvents.LONG_PRESS.equals(KeyEvents.action(event))
                || !LanguageKey.isSpace(KeyEvents.key(event))) {
            return false;
        }
        held++;
        stock = KeyEvents.code(event);
        int mode = mode(service);
        if (mode == LANGUAGES) return false;
        if (mode == CURSOR && down && !ours && !TelexSwipe.inGboardsField()) begin(service);
        return true;
    }

    private static void begin(InputMethodService service) {
        View keys = touched.get();
        InputConnection connection = service.getCurrentInputConnection();
        if (keys == null || connection == null) return;
        connection.finishComposingText();
        TelexSwipe.forget();
        moving = true;
        ours = true;
        cancelled = false;
        column = x;
        line = y;
        faded = new WeakReference<>(keys);
        keys.animate().alpha(FADED).setDuration(FADE_MS).start();
        keys.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
    }

    /** Null if the event is used up here. */
    static MotionEvent filter(View view, MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            stop();
            down = true;
            touched = new WeakReference<>(view);
            pointer = event.getPointerId(0);
        }
        if (touched.get() != view) return ours ? null : event;
        int index = event.findPointerIndex(pointer);
        if (index >= 0) {
            x = event.getX(index);
            y = event.getY(index);
        }
        boolean over = action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL;
        if (over) down = false;
        if (!ours) return event;

        if (moving && action == MotionEvent.ACTION_MOVE && index >= 0) follow(view);
        boolean lifted = action == MotionEvent.ACTION_POINTER_UP
                && event.getPointerId(event.getActionIndex()) == pointer;
        if (over || lifted) rest();
        if (over) ours = false;
        if (cancelled) return null;
        cancelled = true;
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        return cancel;
    }

    private static void follow(View keys) {
        InputMethodService service = KeyboardHost.lastService();
        if (service == null) return;
        float density = keys.getResources().getDisplayMetrics().density;
        int across = steps(x - column, COLUMN_DP * density);
        int along = steps(y - line, LINE_DP * density);
        column += across * COLUMN_DP * density;
        line += along * LINE_DP * density;
        press(service, across, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT);
        press(service, along, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN);
    }

    private static int steps(float distance, float step) {
        return (int) (distance / step);
    }

    private static void press(InputMethodService service, int steps, int back, int on) {
        for (int i = Math.min(MOST_STEPS, Math.abs(steps)); i > 0; i--) {
            // At the end of the text these keys would leave the field.
            InputConnection connection = service.getCurrentInputConnection();
            CharSequence rest = connection == null ? null : steps < 0
                    ? connection.getTextBeforeCursor(1, 0) : connection.getTextAfterCursor(1, 0);
            if (rest == null || rest.length() == 0) return;
            service.sendDownUpKeyEvents(steps < 0 ? back : on);
            moved++;
        }
    }

    private static void rest() {
        moving = false;
        View keys = faded.get();
        faded = new WeakReference<>(null);
        if (keys != null) keys.animate().alpha(1f).setDuration(FADE_MS).start();
    }

    /** The keyboard is gone or another one, or a new touch begins. */
    static void stop() {
        View keys = faded.get();
        if (keys != null) {
            keys.animate().cancel();
            keys.setAlpha(1f);
            faded = new WeakReference<>(null);
        }
        moving = false;
        ours = false;
        down = false;
    }
}
