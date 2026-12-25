package app.hushmessenger.extension;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Plays the next voice message (#309). Messenger's player tells a voice bubble's listener when its clip plays to the
 * end, and the patch hands that listener here first. With the switch on, the next voice bubble further down the chat
 * gets a tap at its play button, the same tap a finger gives it, so Messenger starts it with its own player, its own
 * progress and its own pause. That one finishing starts the one after it, and the run stops after the last voice
 * message on screen. A pause or a clip you stop never reaches here.
 *
 * <p>The next bubble is the nearest view of the finished bubble's own class below it. When none is laid out and the
 * chat can still scroll down, the chat moves down by a couple of bubbles and looks again, a few times at most, so a
 * voice message just under the screen's edge still plays. A bubble that's laid out but not fully on screen is brought
 * into view first. Leaving the chat detaches the bubble, and then nothing plays.
 */
public final class VoiceAutoplay {
    private VoiceAutoplay() {}

    static final String KEY = "voice_autoplay";
    /** Long enough for the finished bubble to show its play button again before the next one starts. */
    static final long SETTLE_MS = 350;
    /** How far the chat moves when the next voice message isn't laid out yet, in bubble heights. */
    static final int NUDGE_BUBBLES = 2;
    /** How many times it moves before giving up. */
    static final int NUDGES = 3;
    /** How long the tap's finger stays down. */
    static final long TAP_MS = 60;

    private static volatile boolean logged;
    private static Handler main;

    /** Called by the patch as a voice bubble's listener hears its clip play to the end. Off, it returns at once. */
    public static void finished(Object listener) {
        try {
            if (!Settings.voiceAutoplay()) return;
            View bubble = bubbleOf(listener);
            if (bubble == null) return;
            int[] at = new int[2];
            bubble.getLocationOnScreen(at);
            schedule(bubble, bubble.getClass(), at[1] + bubble.getHeight() / 2, NUDGES);
        } catch (Throwable error) {
            Settings.hookFailedPrivately(KEY, "Can't find the next voice message", error);
        }
    }

    private static void schedule(View bubble, Class<?> kind, int after, int nudges) {
        handler().postDelayed(() -> {
            try {
                next(bubble, kind, after, nudges);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(KEY, "Can't play the next voice message", error);
            }
        }, SETTLE_MS);
    }

    private static synchronized Handler handler() {
        if (main == null) main = new Handler(Looper.getMainLooper());
        return main;
    }

    /** The bubble itself, or the one view its listener holds. */
    static View bubbleOf(Object listener) throws IllegalAccessException {
        if (listener instanceof View) return (View) listener;
        if (listener == null) return null;
        for (Field field : listener.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != Object.class) continue;
            field.setAccessible(true);
            Object held = field.get(listener);
            if (held instanceof View) return (View) held;
        }
        return null;
    }

    /** Taps the first bubble of [kind] whose middle is below [after], on screen, or moves the chat down and looks again. */
    static void next(View bubble, Class<?> kind, int after, int nudges) {
        if (!bubble.isAttachedToWindow() || !bubble.isShown()) return;
        View next = below(bubble.getRootView(), kind, after);
        if (next != null) {
            next.requestRectangleOnScreen(new Rect(0, 0, next.getWidth(), next.getHeight()), true);
            tap(next);
            if (!logged) {
                logged = true;
                android.util.Log.i("HushMessenger", "voice_autoplay: the next voice message starts after the one you played");
            }
            return;
        }
        if (nudges <= 0) return;
        View chat = scroller(bubble);
        if (chat == null) return;
        int step = Math.max(1, bubble.getHeight()) * NUDGE_BUBBLES;
        chat.scrollBy(0, step);
        schedule(bubble, kind, after - step, nudges - 1);
    }

    /** The nearest laid out view of [kind] in [root] whose middle is below [after], in screen pixels. */
    static View below(View root, Class<?> kind, int after) {
        View[] best = new View[1];
        int[] bestMiddle = {Integer.MAX_VALUE};
        int[] at = new int[2];
        walk(root, view -> {
            if (view.getClass() != kind || view.getVisibility() != View.VISIBLE || view.getHeight() == 0) return;
            view.getLocationOnScreen(at);
            int middle = at[1] + view.getHeight() / 2;
            if (middle > after && middle < bestMiddle[0]) {
                bestMiddle[0] = middle;
                best[0] = view;
            }
        });
        return best[0];
    }

    private interface Visit { void on(View view); }

    private static void walk(View view, Visit visit) {
        visit.on(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), visit);
        }
    }

    /** The nearest ancestor that can still scroll down: the chat's list. */
    static View scroller(View bubble) {
        ViewParent parent = bubble.getParent();
        while (parent instanceof View) {
            View view = (View) parent;
            if (view.canScrollVertically(1)) return view;
            parent = view.getParent();
        }
        return null;
    }

    /** A finger's tap at the play button, which sits at the bubble's start: down, then up a moment later. */
    static void tap(View bubble) {
        float x = Math.min(bubble.getHeight(), bubble.getWidth()) / 2f;
        if (bubble.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) x = bubble.getWidth() - x;
        float y = bubble.getHeight() / 2f;
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + TAP_MS, MotionEvent.ACTION_UP, x, y, 0);
        down.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        up.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        try {
            bubble.dispatchTouchEvent(down);
            bubble.dispatchTouchEvent(up);
        } finally {
            down.recycle();
            up.recycle();
        }
    }

    static void resetForTests() {
        logged = false;
    }
}
