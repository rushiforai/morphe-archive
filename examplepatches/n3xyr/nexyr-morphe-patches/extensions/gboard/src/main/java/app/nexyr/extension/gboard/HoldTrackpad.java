package app.nexyr.extension.gboard;

import android.graphics.RectF;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

/**
 * Trackpad while the ?123 key (ABC on the symbols keyboard) is held: another finger then opens the
 * trackpad by moving, and controls it. Lifting that finger keeps the trackpad open; lifting the
 * held key closes it. A tap on the key, alone, still switches keyboards. The held finger slid up
 * onto the key above (Shift, or =\< on the symbols) selects text, as Shift held does.
 */
@SuppressWarnings("unused")
public final class HoldTrackpad {
    private static final String TAG = "NexyrHoldTrackpad";
    private static final String[] HOLD_KEYS = {
            "key_pos_switch_to_symbol", "key_pos_switch_to_symbol_right", "key_pos_back_to_prime", "key_pos_back_to_prime2",
    };

    /** The finger holding the key, never given to Gboard unless the key is only tapped, or -1. */
    private static int holdId = -1;
    /** Another finger went down while the key was held: lifting it is not a tap any more. */
    private static boolean used;
    /** The finger controlling the trackpad, or -1. */
    private static int controlId = -1;
    /** A finger to keep from the keyboard until it is lifted, or -1. */
    private static int leftoverId = -1;
    /** On screen, the key above the held one: the held finger on it selects. Null: no selection. */
    private static RectF shiftZone;

    private HoldTrackpad() {
    }

    static boolean enabled() {
        return TrackpadTuning.holdSymbols();
    }

    /** The key is held: a swipe from any key opens the trackpad. */
    static boolean active() {
        return holdId != -1;
    }

    /** Patched at the start of the keyboard views' touch dispatch, as ShiftDelete. */
    public static MotionEvent onKeyboardTouch(View keyboard, MotionEvent event) {
        if (Touches.injecting || keyboard == null || event == null) return event;
        try {
            NexyrSettings.from(keyboard);
            return touch(keyboard, event);
        } catch (Throwable t) {
            Log.e(TAG, "touch failed", t);
            holdId = controlId = leftoverId = -1;
            endHold();
            return event;
        }
    }

    private static MotionEvent touch(View keyboard, MotionEvent event) {
        int action = event.getActionMasked();
        int index = event.getActionIndex();
        if (action == MotionEvent.ACTION_DOWN) {
            holdId = controlId = leftoverId = -1;
            used = false;
            endHold();
        }

        MotionEvent out = event;
        if (leftoverId != -1) {
            if (event.findPointerIndex(leftoverId) < 0) {
                leftoverId = -1;
            } else {
                boolean lifted = Touches.lifts(event, leftoverId);
                out = Touches.remove(event, leftoverId);
                if (lifted) leftoverId = -1;
                if (out == null) return null;
            }
        }
        if (holdId == -1) {
            if (!Touches.goesDown(out) || !enabled()) return out;
            int i = out.getActionIndex();
            if (Touches.keyAt(keyboard, out.getRawX(i), out.getRawY(i), HOLD_KEYS) == null) return out;
            holdId = out.getPointerId(i);
            used = false;
            controlId = -1;
            shiftZone = TrackpadShiftSelect.enabled() ? Touches.keyAbove(keyboard, out.getRawX(i), out.getRawY(i)) : null;
            Log.d(TAG, "key held: trackpad on another finger, Shift " + shiftZone);
            if (out.getActionMasked() == MotionEvent.ACTION_DOWN) {
                // A gesture Gboard never saw end (a keyboard switch midway, as a tap on this key
                // does) keeps its touch handlers to itself, the trackpad's trigger left out: a
                // cancel ends it, as no finger is down.
                MotionEvent cancel = Touches.only(out, holdId, MotionEvent.ACTION_CANCEL);
                if (cancel != null) Touches.inject(keyboard, cancel);
            }
            return Touches.remove(out, holdId);
        }

        int holdIndex = out.findPointerIndex(holdId);
        if (holdIndex < 0) {
            holdId = controlId = -1;
            endHold();
            return out;
        }
        int outAction = out.getActionMasked();
        int outIndex = out.getActionIndex();

        if (Touches.lifts(out, holdId)) {
            int id = holdId;
            holdId = -1;
            // Selection mode ends before the trackpad closes: the selection stays, as on Shift's lift.
            endHold();
            if (!used) {
                // A tap on the key: Gboard gets it whole.
                MotionEvent down = Touches.only(out, id, MotionEvent.ACTION_DOWN);
                if (down != null) Touches.inject(keyboard, down);
                // The key switched keyboards on its down: the up goes to the one shown now, as a
                // real one does, else that keyboard waits for the end of the touch.
                if (Touches.injectToHolder(keyboard, out)) return null;
                Log.d(TAG, "key tapped: no keyboard holder");
                return out;
            }
            if (TrackpadTuning.trackpadOpen()) {
                // The trackpad closes, as when its own finger is lifted.
                Log.d(TAG, "key lifted: trackpad closes");
                int control = controlId != -1 && out.findPointerIndex(controlId) >= 0 ? controlId : id;
                MotionEvent up = Touches.only(out, control, MotionEvent.ACTION_UP);
                if (control != id) leftoverId = control;
                controlId = -1;
                return up;
            }
            controlId = -1;
            return Touches.remove(out, id);
        }

        if (shiftZone != null) {
            boolean onShift = shiftZone.contains(out.getRawX(holdIndex), out.getRawY(holdIndex));
            // Slid onto Shift, the key is no longer tapped when lifted.
            if (onShift) used = true;
            TrackpadShiftSelect.setHoldOnShift(onShift);
        }

        if (Touches.goesDown(out) && out.getPointerId(outIndex) != holdId) {
            used = true;
            controlId = out.getPointerId(outIndex);
        }
        if (controlId != -1 && Touches.lifts(out, controlId)) {
            int control = controlId;
            controlId = -1;
            if (TrackpadTuning.trackpadOpen()) {
                // The controlling finger lifts: the trackpad stays open for the next one.
                return null;
            }
            if (outAction != MotionEvent.ACTION_CANCEL && out.getPointerCount() <= 2) {
                // Lifted before the trackpad opened: no letter is typed.
                MotionEvent cancel = Touches.remove(out, holdId);
                return cancel == null ? null : Touches.asCancel(cancel);
            }
        }
        return Touches.remove(out, holdId);
    }

    private static void endHold() {
        shiftZone = null;
        TrackpadShiftSelect.setHoldOnShift(false);
    }
}
