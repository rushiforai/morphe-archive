package io.github.jordanwoodson.extension.shared.rumble;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityManager;

import java.lang.ref.WeakReference;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Hold for 2x speed on Rumble's video page: a finger held on a recording plays it at twice the speed until it lifts.
 *
 * A touch that stays still on the video for the system's long-press time becomes Lurk's: Rumble gets a cancel, so the
 * press doesn't end as a tap that shows or hides its controls. The speed goes through the setter that Rumble's Shorts
 * use for their own hold. It doesn't change the picked speed, so Rumble's menu, Remember playback speed and the next
 * video stay as they were. Live streams, ads, the mini player and feed previews are left alone.
 */
@SuppressWarnings("unused")
public final class RumbleHoldSpeed {
    static final String KEY = "hold_speed";

    private static final int IDLE = 0;
    /** The finger is down on a playing recording and hasn't moved. */
    private static final int WAITING = 1;
    /** Playing fast; every event until the finger lifts is Lurk's. */
    private static final int FASTER = 2;

    private static final Runnable HELD = RumbleHoldSpeed::held;
    /** The main thread's handler, made at the first touch on a video. */
    private static Handler main;

    private static int state = IDLE;
    private static int pointer;
    private static float downX;
    private static float downY;
    private static long downTime;
    private static WeakReference<Activity> pressed = new WeakReference<>(null);
    /** The player Lurk made faster, and the speed it had (a constant of Rumble's enum). */
    private static WeakReference<Object> fast = new WeakReference<>(null);
    private static Object before;

    private RumbleHoldSpeed() {
    }

    /** RumbleTouch asks here for every touch. True consumes the event; false leaves it to the app. Main thread. */
    static boolean dispatch(Activity activity, MotionEvent event) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    // A touch that never ended (the window lost it): the video goes back to its speed first.
                    stop();
                    if (on() && begin(activity, event)) state = WAITING;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (state == WAITING && moved(activity, event)) stop();
                    return state == FASTER;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    boolean mine = state == FASTER;
                    stop();
                    return mine;
                default:
                    // A second finger. Rumble no longer has the first one while the video plays fast.
                    if (state == FASTER) return true;
                    stop();
                    return false;
            }
        } catch (Throwable t) {
            Logger.d("hold speed: " + t);
            stop();
            return false;
        }
    }

    private static boolean on() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    private static boolean moved(Activity activity, MotionEvent event) {
        int index = event.findPointerIndex(pointer);
        int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        return index < 0 || Math.abs(event.getX(index) - downX) > slop || Math.abs(event.getY(index) - downY) > slop;
    }

    /** Whether a touch here may become a hold: one finger on the video, away from its edges, a recording playing. */
    private static boolean begin(Activity activity, MotionEvent event) {
        if (event.getPointerCount() != 1 || activity.isInPictureInPictureMode()) return false;
        AccessibilityManager accessibility = (AccessibilityManager) activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (accessibility != null && accessibility.isTouchExplorationEnabled()) return false;
        View[] frame = {null};
        if (playing(activity, frame) == null) return false;
        int[] at = new int[2];
        frame[0].getLocationOnScreen(at);
        float x = event.getRawX() - at[0];
        float y = event.getRawY() - at[1];
        int height = frame[0].getHeight();
        if (x < 0 || x >= frame[0].getWidth()) return false;
        // The top edge (system bars, the player's buttons) and the seek bar at the bottom keep their own presses.
        if (y < height * 0.15f || y > height * 0.8f) return false;
        pointer = event.getPointerId(0);
        downX = event.getX();
        downY = event.getY();
        downTime = event.getDownTime();
        pressed = new WeakReference<>(activity);
        if (main == null) main = new Handler(Looper.getMainLooper());
        main.postAtTime(HELD, downTime + ViewConfiguration.getLongPressTimeout());
        return true;
    }

    /**
     * The video page's player while it plays a recording with nothing of Rumble's over it, or null. Its frame goes
     * into {@code frame}.
     */
    private static Object playing(Activity activity, View[] frame) {
        Object player = RumbleRemote.pagePlayer(activity, frame);
        if (player == null || !recording(player) || !RumbleRemote.isPlaying(player) || RumbleRemote.sheetOpen()) return null;
        // An ad plays in a player of its own, at its own speed.
        return RumbleRemote.viewPlayer((View) frame[0].getParent()) == content(player) ? player : null;
    }

    /** The finger stayed where it went down for the long-press time. Main thread. */
    private static void held() {
        if (state != WAITING) return;
        state = IDLE;
        try {
            Activity activity = pressed.get();
            if (activity == null || !on() || activity.isInPictureInPictureMode()) return;
            View[] frame = {null};
            Object player = playing(activity, frame);
            if (player == null) return;
            Object speed = speed(player);
            Object twice = twice();
            if (speed == null || twice == null || speed == twice) return;  // already 2x, by the viewer's own pick
            setSpeed(player, twice, hold());
            fast = new WeakReference<>(player);
            before = speed;
            state = FASTER;
            // Rumble saw the finger go down: it gets a cancel in place of the rest of the touch.
            MotionEvent cancel = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, downX, downY, 0);
            try {
                activity.getWindow().superDispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
            frame[0].performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            RumbleGestures.showAtTop(activity, Strings.t("2x speed"), frame[0]);
            Logger.d("hold speed: " + speed + " to " + twice);
        } catch (Throwable t) {
            Logger.d("hold speed: " + t);
            stop();
        }
    }

    /** Ends a hold or the wait for one: the video goes back to its speed. Main thread. */
    private static void stop() {
        if (main != null) main.removeCallbacks(HELD);
        boolean faster = state == FASTER;
        state = IDLE;
        if (!faster) return;
        RumbleGestures.hideIndicator();
        Object player = fast.get();
        Object speed = before;
        fast = new WeakReference<>(null);
        before = null;
        try {
            // Only while it is still Lurk's: another video that started meanwhile has its own speed.
            if (player != null && speed(player) == twice()) setSpeed(player, speed, null);
            Logger.d("hold speed: back to " + speed);
        } catch (Throwable t) {
            Logger.d("hold speed: " + t);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Replaced at patch time with reads and calls of the player's renamed members.

    /** The player's speed, a constant of Rumble's speed enum. */
    private static Object speed(Object player) {
        return null;
    }

    /** Sets the player's speed without storing it as the picked one. {@code mode} is {@link #hold} or null. */
    private static void setSpeed(Object player, Object speed, Object mode) {
    }

    /** Rumble's constant for 2x. */
    private static Object twice() {
        return null;
    }

    /** Rumble's constant for a speed that lasts as long as a press. */
    private static Object hold() {
        return null;
    }

    /** Whether the player's video is a recording: not live, with or without rewind. */
    private static boolean recording(Object player) {
        return false;
    }

    /** The Media3 player of the video itself; ads have another. */
    private static Object content(Object player) {
        return null;
    }
}
