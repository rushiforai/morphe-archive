package app.nexyr.extension.gboard;

import android.content.res.Resources;
import android.graphics.PointF;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.util.Log;
import android.view.View;

/**
 * The trackpad: turns Gboard's trackpad on, tunes its flags as Gboard defines them, opens it from a
 * swipe by distance instead of time, and keeps the cursor on the first and last lines. Values come
 * from the settings page; the patches replace the *Default methods with the values picked in their
 * options.
 */
@SuppressWarnings("unused")
public final class TrackpadTuning {
    private TrackpadTuning() {
    }

    // Defaults, replaced by the patches: Gboard's own behaviour when the sensitivity patch is not applied.

    /** 1 once the sensitivity patch is applied (its settings then show). */
    static int sensitivityApplied() {
        return 0;
    }

    private static int speedDefault() {
        return 100;
    }

    private static int startDefault() {
        return 100;
    }

    private static int linearDefault() {
        return 0;
    }

    private static int activationDefault() {
        return 0;
    }

    private static int anyKeyDefault() {
        return 0;
    }

    private static int holdSymbolsDefault() {
        return 0;
    }

    private static int edgeLinesDefault() {
        return 0;
    }

    /** Cursor speed, in percent of Gboard's: the finger moves farther for each cursor step below 100. */
    static int speedPercent() {
        return Math.max(20, NexyrSettings.getInt(NexyrSettings.SPEED, speedDefault()));
    }

    /** Finger travel before the cursor starts moving, in percent of one step (of Gboard's first step). */
    static int startPercent() {
        return NexyrSettings.getInt(NexyrSettings.START, startDefault());
    }

    /**
     * The cursor follows the finger: same speed whatever the finger's, no movement lost between
     * steps, diagonal moves kept, no snapping at word ends, a thin edge area.
     */
    static boolean linear() {
        return NexyrSettings.getBool(NexyrSettings.LINEAR, linearDefault() != 0);
    }

    /**
     * Finger travel, in mm, that opens the trackpad from a swipe on the space bar (or delete, arrows),
     * with no waiting time. 0: Gboard's own rule (keep moving for about 150 ms).
     */
    static int activationDistanceMm() {
        return NexyrSettings.getInt(NexyrSettings.ACTIVATION, activationDefault());
    }

    /** A swipe from any key but Shift opens the trackpad, not only from the space bar and arrows. */
    static boolean anyKey() {
        return NexyrSettings.getBool(NexyrSettings.ANY_KEY, anyKeyDefault() != 0);
    }

    /** Holding ?123 (ABC) makes the other finger a trackpad. */
    static boolean holdSymbols() {
        return NexyrSettings.getBool(NexyrSettings.HOLD_SYMBOLS, holdSymbolsDefault() != 0);
    }

    /** Moving up on the first line (down on the last) does not send the cursor to the start (end). */
    static boolean edgeLines() {
        return NexyrSettings.getBool(NexyrSettings.EDGE_LINES, edgeLinesDefault() != 0);
    }

    /** Finger travel for one cursor step, in pixels, as the factory gave it (0: not known yet). */
    private static float stepPxX;
    private static float stepPxY;

    private static volatile boolean trackpadOpen;

    /** Patched at the start of the trackpad's activation. */
    public static void onTrackpadOpened() {
        trackpadOpen = true;
        edgeDirection = 0;
        edgeHeld = 0;
    }

    /** Patched at the start of the trackpad's deactivation. */
    public static void onTrackpadClosed() {
        trackpadOpen = false;
        edgeDirection = 0;
        edgeHeld = 0;
    }

    static boolean trackpadOpen() {
        return trackpadOpen;
    }

    /**
     * Patched after the swipe trigger checks the key the finger went down on: whether a swipe from it
     * opens the trackpad. Shift stays out, to be held while the other finger swipes.
     */
    public static boolean startKey(boolean gboardAllows, View key) {
        if (gboardAllows) return true;
        try {
            if (key == null || !(HoldTrackpad.active() || anyKey())) return false;
            String name = key.getId() == View.NO_ID ? "no id" : key.getResources().getResourceEntryName(key.getId());
            return name == null || !name.contains("shift");
        } catch (Throwable t) {
            return true;
        }
    }

    /**
     * Patched at the start of Gboard's flag registration, which every definition of a flag goes
     * through: the trackpad and its lock mode on by default.
     */
    public static Object flagDefault(String name, Object value) {
        if (name == null || !name.startsWith("free_cursor")) return value;
        try {
            if (value instanceof Boolean) {
                return "free_cursor".equals(name) || "free_cursor_lock_mode".equals(name) ? Boolean.TRUE : value;
            }
            if (value instanceof Double) return doubleFlag(name, (Double) value);
            if (value instanceof Long) return longFlag(name, (Long) value);
        } catch (Throwable ignored) {
        }
        return value;
    }

    /** A double flag's default, tuned. */
    static double doubleFlag(String name, double value) {
        if (name == null || !name.startsWith("free_cursor_")) return value;
        boolean linear = linear();
        switch (name) {
            case "free_cursor_horizontal_distance_mm_per_step":
            case "free_cursor_vertical_distance_mm_per_step":
                value = perStep(value);
                if (name.startsWith("free_cursor_horizontal")) stepPxX = mmToPx(value);
                else stepPxY = mmToPx(value);
                return value;
            case "free_cursor_horizontal_distance_mm_for_first_step":
            case "free_cursor_vertical_distance_mm_for_first_step":
                // Linear: the first step as long as the others, scaled by the start distance.
                return (linear ? perStep(value) : value) * startPercent() / 100.0;
            case "free_cursor_advanced_max_speed_factor":
                return linear ? 1.0 : value; // 1: no acceleration.
            case "free_cursor_horizontal_move_decay_factor":
            case "free_cursor_vertical_move_decay_factor":
                return linear ? 0.0 : value; // 0: movement short of a step is kept, not faded.
            case "free_cursor_vertical_move_reduction_angle_degrees":
                return linear ? 0.0 : value; // 0: a diagonal move also moves the cursor up or down.
            case "free_cursor_screen_edge_area_thickness_mm":
                return linear ? Math.min(value, 3.0) : value; // The cursor scrolls by itself only at the edge.
            default:
                return value;
        }
    }

    private static double perStep(double value) {
        int speed = speedPercent();
        return speed > 0 ? value * 100.0 / speed : value;
    }

    private static float mmToPx(double mm) {
        DisplayMetrics metrics = Resources.getSystem().getDisplayMetrics();
        return (float) (mm * metrics.xdpi / 25.4);
    }

    /** A long flag's default, tuned. */
    static long longFlag(String name, long value) {
        if (name == null || !name.startsWith("free_cursor_")) return value;
        if (name.startsWith("free_cursor_trigger_maintenance_duration")) {
            // The swipe's waiting time (base, extra per recent tap, extra cap): none when distance decides.
            return activationDistanceMm() > 0 ? 0 : value;
        }
        if (name.equals("free_cursor_horizontal_snap_count")) {
            return linear() ? 0 : value; // 0: no stop at word ends.
        }
        return value;
    }

    /**
     * Patched where the trackpad moved the cursor by steps along an axis: Gboard drops the finger's
     * movement left over after these steps. Returns what the next move starts from: that leftover
     * when linear, else 0 as Gboard does.
     */
    public static float leftoverX(float moved, int steps) {
        return leftover(moved, steps, stepPxX);
    }

    public static float leftoverY(float moved, int steps) {
        return leftover(moved, steps, stepPxY);
    }

    private static float leftover(float moved, int steps, float stepPx) {
        if (!linear() || stepPx <= 0) return 0f;
        float left = moved - steps * stepPx;
        // Never more than one step either way (a step Gboard skipped, at the edge, is not owed).
        return Math.max(-stepPx, Math.min(stepPx, left));
    }

    /**
     * Patched at the start of the swipe trigger's idle state. Gboard arms the trigger only for the
     * first finger down (ACTION_DOWN); a finger that lands on the space bar while another one already
     * holds Shift comes as ACTION_POINTER_DOWN: it gets the same, as a DOWN of that finger alone.
     */
    public static MotionEvent triggerDownEvent(MotionEvent event) {
        try {
            if (event != null && event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN) {
                return onlyPointer(event, event.getActionIndex(), MotionEvent.ACTION_DOWN);
            }
        } catch (Throwable ignored) {
        }
        return event;
    }

    /**
     * Patched at the start of the armed swipe trigger. It reads the finger it follows at the
     * action index, which is that finger only when it is alone: with another finger down, it gets
     * the event of its finger alone.
     */
    public static MotionEvent triggerEvent(MotionEvent event, int pointerId) {
        try {
            if (event == null || event.getPointerCount() < 2) return event;
            int index = event.findPointerIndex(pointerId);
            if (index < 0) return event;
            int action = event.getActionMasked();
            boolean ownAction = event.getActionIndex() == index;
            int single;
            if (action == MotionEvent.ACTION_CANCEL) {
                single = MotionEvent.ACTION_CANCEL;
            } else if (ownAction && (action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_UP)) {
                single = MotionEvent.ACTION_UP;
            } else if (ownAction && (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_DOWN)) {
                single = MotionEvent.ACTION_DOWN;
            } else {
                single = MotionEvent.ACTION_MOVE;
            }
            return onlyPointer(event, index, single);
        } catch (Throwable t) {
            return event;
        }
    }

    private static MotionEvent onlyPointer(MotionEvent event, int index, int action) {
        return TrackpadShiftSelect.copy(event, new int[] {index}, action);
    }

    /**
     * Patched at the start of the swipe trigger's touch handling: true while the finger, since it
     * went down at start, has not gone the activation distance (the trigger then waits).
     */
    public static boolean swipeTooShort(PointF start, MotionEvent event) {
        try {
            int mm = activationDistanceMm();
            if (mm <= 0 || start == null || event == null) return false;
            if (event.getActionMasked() != MotionEvent.ACTION_MOVE) return false;
            int index = event.getActionIndex();
            float dx = event.getX(index) - start.x;
            float dy = event.getY(index) - start.y;
            DisplayMetrics metrics = Resources.getSystem().getDisplayMetrics();
            float pxPerMm = (metrics.xdpi > 0 ? metrics.xdpi : metrics.densityDpi) / 25.4f;
            return Math.hypot(dx, dy) < mm * pxPerMm;
        } catch (Throwable t) {
            return false;
        }
    }

    // First and last lines: an editor moves the cursor up on its first line to the start of the text,
    // and down on its last line to the end. That move is undone, and the next ones held back, unless
    // the finger keeps going that way for EDGE_ESCAPE_STEPS more lines.

    private static final int KEY_UP = 19;
    private static final int KEY_DOWN = 20;
    private static final int EDGE_ESCAPE_STEPS = 3;
    /** Text looked at around the cursor for a line break. */
    private static final int LOOK = 1000;
    /** Text this short before (after) the cursor, with no line break, is on the first (last) line. */
    private static final int SURE_LINE = 12;

    /** KEY_UP or KEY_DOWN while the cursor is known to be on that edge line, else 0. */
    private static int edgeDirection;
    private static int edgeHeld;
    private static boolean checking;
    private static final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());

    /**
     * Patched at the start of the trackpad's cursor steps: how many of the count steps of key
     * (an arrow) to send.
     */
    public static int cursorSteps(int key, int count) {
        if (key != KEY_UP && key != KEY_DOWN) return count;
        try {
            if (!edgeLines()) return count;
            if (edgeDirection != 0 && edgeDirection != key) {
                edgeDirection = 0; // Going the other way: off the edge line.
                edgeHeld = 0;
            }
            if (edgeDirection == key) {
                edgeHeld += count;
                if (edgeHeld < EDGE_ESCAPE_STEPS) return 0;
                edgeDirection = 0; // A long move: to the start (end) it goes.
                edgeHeld = 0;
                return count;
            }
            if (checking) return count;
            android.view.inputmethod.InputConnection ic = NexyrSettings.connection();
            if (ic == null) return count;
            boolean up = key == KEY_UP;
            CharSequence side = up ? ic.getTextBeforeCursor(LOOK, 0) : ic.getTextAfterCursor(LOOK, 0);
            if (side == null || side.length() == 0) return count;
            if (side.toString().indexOf('\n') >= 0) return count; // A line break that way: not the edge line.
            if (side.length() <= SURE_LINE) {
                edgeDirection = key;
                edgeHeld = count;
                return 0;
            }
            // Maybe a long first (last) line shown on several: let the step go, and undo it if the
            // cursor went to the very start (end).
            android.view.inputmethod.ExtractedText before = ic.getExtractedText(new android.view.inputmethod.ExtractedTextRequest(), 0);
            if (before == null) return count;
            final int start = before.startOffset + before.selectionStart;
            final int end = before.startOffset + before.selectionEnd;
            final int direction = key;
            checking = true;
            handler.postDelayed(() -> {
                checking = false;
                android.view.inputmethod.InputConnection now = NexyrSettings.connection();
                if (now == null) return;
                CharSequence beyond = direction == KEY_UP ? now.getTextBeforeCursor(1, 0) : now.getTextAfterCursor(1, 0);
                if (beyond != null && beyond.length() == 0) {
                    now.setSelection(start, end);
                    edgeDirection = direction;
                    edgeHeld = 1;
                }
            }, 80);
            return count;
        } catch (Throwable t) {
            return count;
        }
    }
}
