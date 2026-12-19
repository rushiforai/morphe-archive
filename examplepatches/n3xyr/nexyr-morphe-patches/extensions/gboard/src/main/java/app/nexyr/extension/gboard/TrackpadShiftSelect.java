package app.nexyr.extension.gboard;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.graphics.RectF;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Hold Shift with one finger while the other moves the cursor on Gboard's trackpad to select text.
 *
 * Gboard's trackpad (FreeCursorKeyboard) already selects text in its own "Select" mode: it sends a
 * shift key down to the app and every arrow key it sends after that extends the selection. The
 * patch gives FreeCursorKeyboard the {@link Host} interface to turn that mode on and off, and this
 * class drives it from a Shift key drawn over the trackpad.
 *
 * The trackpad moves the cursor by the average motion of all fingers down, so the finger on Shift
 * is taken out of every touch event before the trackpad sees it.
 */
@SuppressWarnings("unused")
public final class TrackpadShiftSelect {

    /** Added to FreeCursorKeyboard by the patch. */
    public interface Host {
        /** true: start Gboard's selection mode (shift down); false: end it (shift up). */
        void nexyrSetShiftSelecting(boolean selecting);
    }

    /** Tag of the trackpad body's background FrameLayout (the header's tags end in ".pseudo-header"). */
    private static final String BODY_TAG = ".keyboard-free-cursor-bg";
    private static final String LABEL_TAG = ".keyboard-free-cursor-label";
    static final String TAG = "NexyrShiftSelect";

    private static final List<WeakReference<ShiftKeyView>> views = new ArrayList<>();
    private static WeakReference<InputMethodService> service = new WeakReference<>(null);

    /** Pointer id of the finger on Shift, or -1. */
    private static int shiftPointerId = -1;
    /** The finger that held Shift when the trackpad closed, still down, or -1. */
    private static int leftoverPointerId = -1;
    /** The trackpad keyboard that is open, and the one whose selection mode Shift turned on. */
    private static Host currentHost;
    private static Host selectingHost;
    /** The trackpad just opened: a finger already down may be on Shift. */
    private static boolean adoptPending;
    /** The finger holding ?123 or ABC is on the key above (HoldTrackpad): selection as with Shift. */
    private static boolean holdOnShift;
    /** The trackpad keyboard whose selection mode that finger turned on, or null. */
    private static Host holdHost;

    private TrackpadShiftSelect() {
    }

    /** Patched at the start of FreeCursorKeyboard's view setup, for its header and body views. */
    /** 1 once the patch is applied. */
    static int applied() {
        return 0;
    }

    static boolean enabled() {
        return applied() != 0 && NexyrSettings.getBool(NexyrSettings.SHIFT_SELECT, true);
    }

    public static void onKeyboardView(Object keyboard, View keyboardView) {
        try {
            if (!(keyboard instanceof Host) || keyboardView == null) return;
            NexyrSettings.from(keyboardView);
            boolean on = enabled();
            for (Context c = keyboardView.getContext(); c instanceof ContextWrapper; c = ((ContextWrapper) c).getBaseContext()) {
                if (c instanceof InputMethodService) {
                    service = new WeakReference<>((InputMethodService) c);
                    break;
                }
            }
            View body = keyboardView.findViewWithTag(BODY_TAG);
            if (!(body instanceof FrameLayout)) return;
            FrameLayout frame = (FrameLayout) body;
            for (int i = 0; i < frame.getChildCount(); i++) {
                View child = frame.getChildAt(i);
                if (child instanceof ShiftKeyView) {
                    child.setVisibility(on ? View.VISIBLE : View.GONE);
                    return;
                }
            }
            if (!on) return;
            ShiftKeyView shift = new ShiftKeyView(frame.getContext());
            View label = keyboardView.findViewWithTag(LABEL_TAG);
            if (label instanceof android.widget.TextView) {
                shift.setColor(((android.widget.TextView) label).getCurrentTextColor());
            }
            frame.addView(shift, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            synchronized (views) {
                views.add(new WeakReference<>(shift));
            }
        } catch (Throwable ignored) {
            // Never break the keyboard: without the Shift key the trackpad works as before.
        }
    }

    /** Whether a finger holds Shift on the trackpad (for a Shift key laid out after it went down). */
    static boolean isShiftHeld() {
        return shiftPointerId != -1;
    }

    /** Patched at the start of FreeCursorKeyboard's activation (the trackpad opens). */
    public static void onTrackpadOpened(Object keyboard) {
        Log.d(TAG, "trackpad opened" + (shiftPointerId != -1 ? " (Shift was held)" : "") + ", " + selection());
        releaseShift(false);
        holdHost = null;
        if (keyboard instanceof Host) currentHost = (Host) keyboard;
        // A finger may already be on Shift: pressed on the letters keyboard before the space bar.
        adoptPending = true;
    }

    /** Patched at the start of FreeCursorKeyboard's deactivation (the trackpad closes). */
    public static void onTrackpadClosed() {
        Log.d(TAG, "trackpad closed, " + selection());
        // A finger still on Shift goes on in the same touch stream, now to the letters keyboard:
        // lifting it there would be a tap on Shift (an uppercase letter next).
        leftoverPointerId = shiftPointerId;
        // Gboard ends its selection mode itself when the trackpad closes.
        releaseShift(false);
        if (holdHost != null) {
            holdHost = null;
            setViewsPressed(false);
        }
        adoptPending = false;
    }

    /**
     * From HoldTrackpad: whether the finger holding ?123 or ABC is on Shift. While it is, the open
     * trackpad selects; the trackpad not open yet, it selects once open.
     */
    static void setHoldOnShift(boolean on) {
        if (holdOnShift == on) return;
        holdOnShift = on;
        Log.d(TAG, "held key finger " + (on ? "on" : "off") + " Shift");
        syncHoldShift();
    }

    private static void syncHoldShift() {
        try {
            boolean selecting = holdOnShift && currentHost != null && TrackpadTuning.trackpadOpen() && enabled();
            if (selecting == (holdHost != null)) return;
            if (selecting) {
                holdHost = currentHost;
                if (shiftPointerId != -1) return; // The real Shift already selects.
                setViewsPressed(true);
                holdHost.nexyrSetShiftSelecting(true);
                Log.d(TAG, "selection mode on from the held key, " + selection());
            } else {
                Host host = holdHost;
                holdHost = null;
                if (shiftPointerId != -1) return;
                setViewsPressed(false);
                host.nexyrSetShiftSelecting(false);
                Log.d(TAG, "selection mode off from the held key, " + selection());
            }
        } catch (Throwable t) {
            Log.e(TAG, "held key selection failed", t);
        }
    }

    /**
     * Patched at the start of the trackpad's touch handlers. Returns the event the trackpad should
     * see: the same one, a copy without the finger on Shift, or null to skip it.
     */
    public static MotionEvent filterMotionEvent(MotionEvent event) {
        if (holdOnShift != (holdHost != null)) syncHoldShift();
        if (shiftPointerId == -1 && !enabled()) return event;
        try {
            int action = event == null ? -1 : event.getActionMasked();
            boolean logged = action != MotionEvent.ACTION_MOVE;
            String before = logged ? describe(event) : null;
            MotionEvent result = filter(event);
            if (logged) Log.d(TAG, before + " -> " + (result == null ? "dropped" : describe(result))
                    + ", Shift finger " + shiftPointerId);
            return result;
        } catch (Throwable t) {
            Log.e(TAG, "filter failed", t);
            return event;
        }
    }

    static String describe(MotionEvent event) {
        if (event == null) return "null";
        StringBuilder text = new StringBuilder(MotionEvent.actionToString(event.getActionMasked()))
                .append('@').append(event.getActionIndex());
        for (int i = 0; i < event.getPointerCount(); i++) {
            text.append(" [").append(event.getPointerId(i)).append(' ')
                    .append(Math.round(event.getRawX(i))).append(',').append(Math.round(event.getRawY(i))).append(']');
        }
        return text.toString();
    }

    private static MotionEvent filter(MotionEvent event) {
        if (event == null) return null;
        int action = event.getActionMasked();
        int index = event.getActionIndex();

        if (adoptPending && event.getPointerCount() > 1) {
            // The first event of the open trackpad with more than one finger: Shift's, if held, is
            // in it. (Opened by a swipe, the trackpad first gets the space bar finger alone.)
            adoptPending = false;
            if (shiftPointerId == -1) adoptHeldShift(event, action, index);
        }

        if (shiftPointerId == -1) {
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                ShiftKeyView view = visibleViewAt(event.getRawX(index), event.getRawY(index), false);
                if (view != null) {
                    pressShift(event.getPointerId(index));
                    // The Shift finger going down is not a trackpad event.
                    return event.getPointerCount() > 1 ? without(event, shiftPointerId, MotionEvent.ACTION_MOVE, -1) : null;
                }
            }
            return event;
        }

        int shiftIndex = event.findPointerIndex(shiftPointerId);
        if (shiftIndex < 0) {
            // The stream lost our pointer (new gesture): let it through unchanged.
            releaseShift(true);
            return event;
        }
        int others = event.getPointerCount() - 1;

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (index == shiftIndex) return others > 0 ? without(event, shiftPointerId, MotionEvent.ACTION_MOVE, -1) : null;
                // Another finger joins: for the trackpad it is the first one if Shift was alone.
                return others == 1
                        ? without(event, shiftPointerId, MotionEvent.ACTION_DOWN, -1)
                        : without(event, shiftPointerId, MotionEvent.ACTION_POINTER_DOWN, index);
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (index == shiftIndex) {
                    int shiftId = shiftPointerId;
                    releaseShift(true);
                    if (others > 0) return without(event, shiftId, MotionEvent.ACTION_MOVE, -1);
                    // Shift was the last finger: the trackpad closes now, as on its own finger's lift.
                    Log.d(TAG, "Shift was the last finger: trackpad closes");
                    return copy(event, new int[] {shiftIndex}, MotionEvent.ACTION_UP);
                }
                if (others == 1) {
                    // The trackpad's finger lifts while Shift is held: the trackpad stays open for
                    // the next one, which goes on from where it goes down.
                    Log.d(TAG, "trackpad finger lifted, Shift held: trackpad stays open");
                    return null;
                }
                return without(event, shiftPointerId, MotionEvent.ACTION_POINTER_UP, index);
            case MotionEvent.ACTION_CANCEL:
                int shiftId = shiftPointerId;
                releaseShift(true);
                return others > 0 ? without(event, shiftId, MotionEvent.ACTION_CANCEL, -1) : null;
            default: // MOVE and the rest
                return others > 0 ? without(event, shiftPointerId, action, -1) : null;
        }
    }

    /**
     * Shift held down on the letters keyboard before the trackpad opened: that finger is already in
     * the trackpad's first touch event, without a DOWN of its own. It has to be found in that very
     * event, before the trackpad sees it (a finger at the screen's edge makes the trackpad scroll),
     * so before the trackpad's own Shift key is laid out: by where the letters keyboard's Shift was,
     * or else as a finger on the left side, above the finger on the space bar.
     */
    private static void adoptHeldShift(MotionEvent event, int action, int index) {
        boolean pointerChange = action != MotionEvent.ACTION_MOVE;
        RectF shift = ShiftKeyView.lastShiftOnScreen();
        int count = event.getPointerCount();
        float lowest = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < count; i++) lowest = Math.max(lowest, event.getRawY(i));
        DisplayMetrics metrics = Resources.getSystem().getDisplayMetrics();
        int found = -1;
        for (int i = 0; i < count; i++) {
            if (pointerChange && i == index) continue;
            float x = event.getRawX(i);
            float y = event.getRawY(i);
            boolean onShift;
            if (shift != null) {
                RectF near = new RectF(shift);
                near.inset(-shift.width() * 0.35f, -shift.height() * 0.35f);
                onShift = near.contains(x, y);
            } else {
                onShift = x < metrics.widthPixels * 0.3f && y < lowest - 20 * metrics.density;
            }
            if (onShift && (found == -1 || x < event.getRawX(found))) found = i;
        }
        if (found == -1) {
            // Not where the letters keyboard's Shift was seen: a finger on the left, above the other one.
            for (int i = 0; i < count; i++) {
                if (pointerChange && i == index) continue;
                float x = event.getRawX(i);
                if (x < metrics.widthPixels * 0.3f && event.getRawY(i) < lowest - 20 * metrics.density
                        && (found == -1 || x < event.getRawX(found))) found = i;
            }
        }
        Log.d(TAG, describe(event) + ": " + count + " fingers, Shift " + (found == -1 ? "not held"
                : "held at " + event.getRawX(found) + "," + event.getRawY(found))
                + (shift != null ? " (letters Shift " + shift + ")" : " (letters Shift not known yet)"));
        if (found != -1) pressShift(event.getPointerId(found));
    }

    private static void pressShift(int pointerId) {
        Log.d(TAG, "Shift pressed by finger " + pointerId + (currentHost == null ? ", no trackpad keyboard" : ""));
        shiftPointerId = pointerId;
        setViewsPressed(true);
        selectingHost = currentHost;
        Log.d(TAG, "before selection mode: " + selection());
        if (selectingHost != null) selectingHost.nexyrSetShiftSelecting(true);
        Log.d(TAG, "selection mode on: anchor " + field(selectingHost, "k") + ", " + selection());
    }

    /**
     * Patched at the start of the keyboard views' touch dispatch: true to drop the event. Drops the
     * touches of a finger left on Shift when the trackpad closed, until it is lifted.
     */
    public static boolean dropLeftover(MotionEvent event) {
        try {
            if (leftoverPointerId == -1 || event == null) return false;
            int action = event.getActionMasked();
            int index = event.findPointerIndex(leftoverPointerId);
            if (action == MotionEvent.ACTION_DOWN || index < 0) {
                leftoverPointerId = -1; // A new touch: the finger is gone.
                return false;
            }
            boolean lifted = action == MotionEvent.ACTION_CANCEL || action == MotionEvent.ACTION_UP
                    || (action == MotionEvent.ACTION_POINTER_UP && event.getActionIndex() == index);
            if (lifted) {
                Log.d(TAG, "Shift finger lifted after the trackpad closed: dropped " + describe(event));
                leftoverPointerId = -1;
            }
            return true;
        } catch (Throwable t) {
            leftoverPointerId = -1;
            return false;
        }
    }

    /** The editor's real selection, for the logs. */
    static String selection() {
        try {
            InputMethodService ims = service.get();
            InputConnection ic = ims == null ? null : ims.getCurrentInputConnection();
            if (ic == null) return "no editor";
            ExtractedTextRequest request = new ExtractedTextRequest();
            request.hintMaxChars = 1;
            ExtractedText text = ic.getExtractedText(request, 0);
            if (text == null) return "selection unknown";
            CharSequence before = ic.getTextBeforeCursor(1, 0);
            String shown = before == null ? "?" : before.toString().replace("\n", "\\n");
            return "selection " + (text.startOffset + text.selectionStart) + ".." + (text.startOffset + text.selectionEnd)
                    + " after '" + shown + "'";
        } catch (Throwable t) {
            return "selection error " + t;
        }
    }

    private static Object field(Object target, String name) {
        try {
            java.lang.reflect.Field f = target.getClass().getField(name);
            return f.get(target);
        } catch (Throwable t) {
            return "?";
        }
    }

    private static void releaseShift(boolean endSelectionMode) {
        if (shiftPointerId == -1) return;
        Log.d(TAG, "Shift released" + (endSelectionMode ? "" : " (trackpad reset)"));
        shiftPointerId = -1;
        setViewsPressed(false);
        Host host = selectingHost;
        selectingHost = null;
        if (endSelectionMode && host != null) host.nexyrSetShiftSelecting(false);
    }

    private static void setViewsPressed(boolean pressed) {
        synchronized (views) {
            for (WeakReference<ShiftKeyView> ref : views) {
                ShiftKeyView view = ref.get();
                if (view != null) view.setShiftPressed(pressed);
            }
        }
    }

    private static ShiftKeyView visibleViewAt(float rawX, float rawY, boolean lenient) {
        synchronized (views) {
            Iterator<WeakReference<ShiftKeyView>> it = views.iterator();
            while (it.hasNext()) {
                ShiftKeyView view = it.next().get();
                if (view == null) {
                    it.remove();
                    continue;
                }
                if (view.isAttachedToWindow() && view.isShown() && view.contains(rawX, rawY, lenient)) return view;
            }
        }
        return null;
    }

    /**
     * A copy of event without pointer removedId, as action. For POINTER_DOWN/UP, actionIndex is the
     * index in event of the pointer the action is about.
     */
    static MotionEvent without(MotionEvent event, int removedId, int action, int actionIndex) {
        int count = event.getPointerCount();
        int[] kept = new int[count];
        int keptCount = 0;
        int newActionIndex = 0;
        for (int i = 0; i < count; i++) {
            if (event.getPointerId(i) == removedId) continue;
            if (i == actionIndex) newActionIndex = keptCount;
            kept[keptCount++] = i;
        }
        if (keptCount == count) return event; // Not in this event: nothing to take out.
        int fullAction = action;
        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) {
            fullAction = action | (newActionIndex << MotionEvent.ACTION_POINTER_INDEX_SHIFT);
        }
        return copy(event, java.util.Arrays.copyOf(kept, keptCount), fullAction);
    }

    /**
     * A copy of event with only the pointers at indices, as action. The trackpad reads both the
     * view's coordinates (getX) and the screen's (getRawX): the copy keeps both.
     */
    static MotionEvent copy(MotionEvent event, int[] indices, int action) {
        int n = indices.length;
        MotionEvent.PointerProperties[] props = new MotionEvent.PointerProperties[n];
        MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[n];
        for (int j = 0; j < n; j++) {
            int i = indices[j];
            props[j] = new MotionEvent.PointerProperties();
            event.getPointerProperties(i, props[j]);
            coords[j] = new MotionEvent.PointerCoords();
            event.getPointerCoords(i, coords[j]);
            // Built on the screen's coordinates, then moved to the view's below.
            coords[j].x = event.getRawX(i);
            coords[j].y = event.getRawY(i);
        }
        MotionEvent copy = MotionEvent.obtain(event.getDownTime(), event.getEventTime(), action,
                n, props, coords, event.getMetaState(), event.getButtonState(),
                event.getXPrecision(), event.getYPrecision(), event.getDeviceId(), event.getEdgeFlags(),
                event.getSource(), event.getFlags());
        copy.offsetLocation(event.getX(indices[0]) - event.getRawX(indices[0]),
                event.getY(indices[0]) - event.getRawY(indices[0]));
        return copy;
    }
}
