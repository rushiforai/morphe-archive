package io.github.jordanwoodson.extension.shared.twitch;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Handler;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Hold for 2x speed: a finger held on a video or clip plays it at twice the speed until it lifts.
 *
 * The touch is read where it enters the app (the main activity's dispatchTouchEvent, which the patch adds), so it
 * is the same in every theatre. A touch that stays still for the system's long-press time on the video, while a
 * recording plays, becomes Lurk's: the rest of the app gets a cancel, so the press doesn't end as a tap on the
 * player's controls, and the rate goes back when the finger lifts. A live stream has no duration and is left
 * alone: its player sets its own rate to stay close to live.
 *
 * The rate is set on Amazon IVS's player, which Twitch plays everything through, and put back to what it was, so
 * Twitch's own speed setting stays as the viewer left it.
 */
@SuppressWarnings("unused")
public final class TwitchHoldSpeed {
    static final String KEY = "hold_speed";
    static final float FAST = 2f;

    private static final int IDLE = 0;
    /** The finger is down on a playing recording and hasn't moved. */
    private static final int WAITING = 1;
    /** Playing fast; every event until the finger lifts is Lurk's. */
    private static final int FASTER = 2;

    private static final Handler MAIN = Guarded.handler("hold speed");
    /** IVS players that were started and not released. Any thread. */
    private static final Map<Object, Boolean> PLAYERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Runnable HELD = TwitchHoldSpeed::held;

    private static int state = IDLE;
    private static int pointer;
    private static float downX;
    private static float downY;
    private static long downTime;
    private static WeakReference<Activity> pressedActivity = new WeakReference<>(null);
    private static WeakReference<View> pressedVideo = new WeakReference<>(null);
    /** The players Lurk made faster, each with the rate it had. More than one for a clip with a blurred backdrop. */
    private static final Map<Object, Float> FAST_PLAYERS = new WeakHashMap<>();

    private TwitchHoldSpeed() {
    }

    /** Injection point: the start of IVS CorePlayerImpl.play(). Any thread. */
    public static void onPlay(Object player) {
        if (player != null) PLAYERS.put(player, Boolean.TRUE);
    }

    /** Injection point: the start of IVS CorePlayerImpl.release(). Any thread. */
    public static void onRelease(Object player) {
        if (player == null) return;
        PLAYERS.remove(player);
        synchronized (FAST_PLAYERS) {
            FAST_PLAYERS.remove(player);
        }
    }

    /**
     * Injection point: the start of the dispatchTouchEvent the patch adds to the main activity. True consumes the
     * event; false lets the activity dispatch it as usual.
     */
    public static boolean dispatch(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    // A touch that never ended (the window lost it): the video goes back to its speed first.
                    if (state == FASTER) slowDown();
                    state = IDLE;
                    MAIN.removeCallbacks(HELD);
                    if (begin(activity, event)) state = WAITING;
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (state == WAITING) {
                        int index = event.findPointerIndex(pointer);
                        int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
                        if (index < 0 || event.getPointerCount() > 1 || Math.abs(event.getX(index) - downX) > slop
                                || Math.abs(event.getY(index) - downY) > slop) {
                            state = IDLE;
                            MAIN.removeCallbacks(HELD);
                        }
                        return false;
                    }
                    return state == FASTER;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    MAIN.removeCallbacks(HELD);
                    boolean mine = state == FASTER;
                    if (mine) slowDown();
                    state = IDLE;
                    return mine;
                default:
                    // A second finger: pinch to zoom and the rest stay Twitch's.
                    MAIN.removeCallbacks(HELD);
                    if (state == FASTER) {
                        // The first finger's touch was cancelled for the app; what is left of it stays Lurk's.
                        return true;
                    }
                    state = IDLE;
                    return false;
            }
        } catch (Throwable t) {
            reset();
            Logger.d("hold speed: " + t);
            return false;
        }
    }

    /**
     * Whether a long press on the video is Lurk's to speed it up: the switch is on and a recording plays. Refresh
     * stream's long press on the video then leaves it alone, wherever on the video it is.
     */
    static boolean takes() {
        try {
            return on() && (state == FASTER || !recordings().isEmpty());
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean on() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    /** Whether a touch here may become a hold: one finger on the video, away from its edges, a recording playing. */
    private static boolean begin(Activity activity, MotionEvent event) {
        if (!on() || event.getPointerCount() != 1 || activity.isInPictureInPictureMode()) return false;
        AccessibilityManager accessibility = (AccessibilityManager) activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (accessibility != null && accessibility.isTouchExplorationEnabled()) return false;
        if (recordings().isEmpty()) return false;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return false;
        View video = TwitchPlayer.largestVideo((ViewGroup) decor, null);
        if (video == null || video.getWidth() == 0 || video.getHeight() == 0) return false;
        Rect rect = TwitchPlayer.rectIn(decor, video);
        float x = event.getX();
        float y = event.getY();
        if (!rect.contains((int) x, (int) y)) return false;
        // The top edge (system bars, the player's buttons) and the seek bar at the bottom keep their own presses.
        if (y < rect.top + rect.height() * 0.15f || y > rect.bottom - rect.height() * 0.2f) return false;
        // Chat over the video and other lists over it keep their long presses.
        if (scrollsOver(video, decor, x, y)) return false;
        pointer = event.getPointerId(0);
        downX = x;
        downY = y;
        downTime = event.getDownTime();
        pressedActivity = new WeakReference<>(activity);
        pressedVideo = new WeakReference<>(video);
        // Counted from when the finger went down, as the player's own long press is, and queued before it.
        MAIN.postAtTime(HELD, downTime + ViewConfiguration.getLongPressTimeout());
        return true;
    }

    /**
     * Whether something that scrolls up and down is drawn over the video at this point: a later sibling of the
     * video or of one of its parents. The screen the theatre was opened from lies under it and doesn't count.
     */
    private static boolean scrollsOver(View video, View decor, float x, float y) {
        View child = video;
        for (android.view.ViewParent parent = video.getParent(); parent instanceof ViewGroup; ) {
            ViewGroup group = (ViewGroup) parent;
            for (int i = group.indexOfChild(child) + 1; i < group.getChildCount(); i++) {
                View above = group.getChildAt(i);
                if (!above.isShown() || !TwitchPlayer.rectIn(decor, above).contains((int) x, (int) y)) continue;
                if (above.canScrollVertically(1) || above.canScrollVertically(-1)) return true;
                if (above instanceof ViewGroup && TwitchPlayer.scrollsVertically((ViewGroup) decor, (ViewGroup) above, x, y)) {
                    return true;
                }
            }
            if (group == decor) break;
            child = group;
            parent = group.getParent();
        }
        return false;
    }

    /** The finger stayed where it went down for the long-press time. Main thread. */
    private static void held() {
        if (state != WAITING) return;
        state = IDLE;
        try {
            Activity activity = pressedActivity.get();
            View video = pressedVideo.get();
            if (activity == null || video == null || !on() || !video.isShown() || activity.isInPictureInPictureMode()) {
                return;
            }
            int faster = 0;
            for (Object player : recordings()) {
                float rate = rate(player);
                if (rate >= FAST) continue;  // already this fast by Twitch's own setting
                setRate(player, FAST);
                synchronized (FAST_PLAYERS) {
                    FAST_PLAYERS.put(player, rate);
                }
                faster++;
                if (Logger.debug()) Logger.d("hold speed: " + rate + " to " + FAST + " at " + position(player) + " ms");
            }
            if (faster == 0) return;
            state = FASTER;
            // The rest of the app saw the finger go down: it gets a cancel in place of the rest of the touch.
            long now = android.os.SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_CANCEL, downX, downY, 0);
            try {
                activity.getWindow().superDispatchTouchEvent(cancel);
            } finally {
                cancel.recycle();
            }
            video.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            TwitchPlayer.showIndicator(activity.getWindow(), video, Strings.t("2x speed"),
                    TwitchPlayer.rectIn(activity.getWindow().getDecorView(), video));
        } catch (Throwable t) {
            reset();
            Logger.d("hold speed: " + t);
        }
    }

    /** Puts the rates back and takes the indicator away. Main thread. */
    private static void slowDown() {
        TwitchPlayer.hideIndicatorNow();
        Map<Object, Float> players;
        synchronized (FAST_PLAYERS) {
            players = new java.util.HashMap<>(FAST_PLAYERS);
            FAST_PLAYERS.clear();
        }
        for (Map.Entry<Object, Float> entry : players.entrySet()) {
            Object player = entry.getKey();
            if (!PLAYERS.containsKey(player)) continue;  // released meanwhile
            try {
                // Only while it is still Lurk's rate: a rate chosen in Twitch's menu meanwhile stays.
                float before = entry.getValue() > 0 ? entry.getValue() : 1f;
                if (rate(player) == FAST) setRate(player, before);
                if (Logger.debug()) Logger.d("hold speed: back to " + before + " at " + position(player) + " ms");
            } catch (Throwable t) {
                Logger.d("hold speed: " + t);
            }
        }
    }

    private static void reset() {
        MAIN.removeCallbacks(HELD);
        if (state == FASTER) {
            try {
                slowDown();
            } catch (Throwable ignored) {
                // Nothing more to put back.
            }
        }
        state = IDLE;
    }

    /** The started players that are playing something with an end: a video or a clip. */
    static List<Object> recordings() {
        List<Object> players;
        synchronized (PLAYERS) {
            players = new ArrayList<>(PLAYERS.keySet());
        }
        List<Object> playing = new ArrayList<>(1);
        for (Object player : players) {
            try {
                Object state = method(player, "getState").invoke(player);
                if (state == null || !"PLAYING".equals(state.toString())) continue;
                if ((Long) method(player, "getDuration").invoke(player) > 0) playing.add(player);
            } catch (Throwable t) {
                // A player that can't be asked isn't playing.
            }
        }
        return playing;
    }

    private static long position(Object player) throws ReflectiveOperationException {
        return (Long) method(player, "getPosition").invoke(player);
    }

    private static float rate(Object player) throws ReflectiveOperationException {
        return (Float) method(player, "getPlaybackRate").invoke(player);
    }

    private static void setRate(Object player, float rate) throws ReflectiveOperationException {
        Class<?> type = Class.forName("com.amazonaws.ivs.player.Player", false, player.getClass().getClassLoader());
        type.getMethod("setPlaybackRate", float.class).invoke(player, rate);
    }

    /** A public method of IVS's player, which keeps its names. */
    private static Method method(Object player, String name) throws ReflectiveOperationException {
        Class<?> type = Class.forName("com.amazonaws.ivs.player.Player", false, player.getClass().getClassLoader());
        return type.getMethod(name);
    }
}
