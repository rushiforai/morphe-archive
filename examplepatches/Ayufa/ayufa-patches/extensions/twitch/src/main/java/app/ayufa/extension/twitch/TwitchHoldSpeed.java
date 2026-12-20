package app.ayufa.extension.twitch;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.accessibility.AccessibilityManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Hold-for-2x playback speed for Twitch VODs (archives) and clips.
 * Holding a single finger on a playing recording switches IVS playback rate to 2.0x
 * until the finger is lifted, then restores the exact previous playback rate.
 * Live streams (duration <= 0) are untouched.
 */
@SuppressWarnings("unused")
public final class TwitchHoldSpeed {
    private static final float FAST_RATE = 2.0f;
    private static final int IDLE = 0;
    private static final int WAITING = 1;
    private static final int FASTER = 2;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Map<Object, Boolean> PLAYERS = Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());
    private static final Map<Object, Float> FAST_PLAYERS = new WeakHashMap<Object, Float>();

    private static int state = IDLE;
    private static int pointerId;
    private static float downX;
    private static float downY;
    private static long downTime;
    private static WeakReference<Activity> pressedActivity = new WeakReference<Activity>(null);
    private static WeakReference<View> pressedVideo = new WeakReference<View>(null);
    private static WeakReference<View> indicatorView = new WeakReference<View>(null);

    private static final Runnable ON_HELD = new Runnable() {
        @Override
        public void run() {
            activateFastPlayback();
        }
    };

    private TwitchHoldSpeed() {
    }

    /** Injection point: start of com.amazonaws.ivs.player.CorePlayerImpl.play(). */
    public static void onPlay(Object player) {
        if (player != null) {
            PLAYERS.put(player, Boolean.TRUE);
        }
    }

    /** Injection point: start of com.amazonaws.ivs.player.CorePlayerImpl.release(). */
    public static void onRelease(Object player) {
        if (player == null) return;
        PLAYERS.remove(player);
        synchronized (FAST_PLAYERS) {
            FAST_PLAYERS.remove(player);
        }
    }

    /**
     * Injection point: start of ViewerLandingActivity.dispatchTouchEvent(MotionEvent).
     * Returns true when this touch is consumed by active 2x playback.
     */
    public static boolean dispatch(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (state == FASTER) restoreSpeed();
                    state = IDLE;
                    MAIN.removeCallbacks(ON_HELD);
                    if (beginHold(activity, event)) {
                        state = WAITING;
                    }
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (state == WAITING) {
                        int index = event.findPointerIndex(pointerId);
                        int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
                        if (index < 0
                                || event.getPointerCount() > 1
                                || Math.abs(event.getX(index) - downX) > slop
                                || Math.abs(event.getY(index) - downY) > slop) {
                            state = IDLE;
                            MAIN.removeCallbacks(ON_HELD);
                        }
                        return false;
                    }
                    return state == FASTER;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    MAIN.removeCallbacks(ON_HELD);
                    boolean consumed = (state == FASTER);
                    if (consumed) restoreSpeed();
                    state = IDLE;
                    return consumed;
                default:
                    MAIN.removeCallbacks(ON_HELD);
                    if (state == FASTER) return true;
                    state = IDLE;
                    return false;
            }
        } catch (Throwable ignored) {
            reset();
            return false;
        }
    }

    private static boolean beginHold(Activity activity, MotionEvent event) {
        if (!TwitchSettings.isHold2xSpeedEnabled()) return false;
        if (event.getPointerCount() != 1 || activity.isInPictureInPictureMode()) return false;
        AccessibilityManager am = (AccessibilityManager) activity.getSystemService(Context.ACCESSIBILITY_SERVICE);
        if (am != null && am.isTouchExplorationEnabled()) return false;
        if (activeRecordings().isEmpty()) return false;

        Window window = activity.getWindow();
        if (window == null) return false;
        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) return false;

        View video = largestVideo((ViewGroup) decor, null);
        if (video == null || video.getWidth() <= 0 || video.getHeight() <= 0) return false;

        Rect rect = rectIn(decor, video);
        float x = event.getX();
        float y = event.getY();
        if (!rect.contains((int) x, (int) y)) return false;
        // Leave top controls and bottom seek bar untouched.
        if (y < rect.top + rect.height() * 0.15f || y > rect.bottom - rect.height() * 0.20f) {
            return false;
        }
        if (hasScrollableOverlayAt(video, decor, x, y)) return false;

        pointerId = event.getPointerId(0);
        downX = x;
        downY = y;
        downTime = event.getDownTime();
        pressedActivity = new WeakReference<Activity>(activity);
        pressedVideo = new WeakReference<View>(video);
        MAIN.postAtTime(ON_HELD, downTime + ViewConfiguration.getLongPressTimeout());
        return true;
    }

    private static void activateFastPlayback() {
        if (state != WAITING) return;
        state = IDLE;
        try {
            Activity activity = pressedActivity.get();
            View video = pressedVideo.get();
            if (activity == null || video == null || !TwitchSettings.isHold2xSpeedEnabled()
                    || !video.isShown() || activity.isInPictureInPictureMode()) {
                return;
            }
            int spedUp = 0;
            for (Object player : activeRecordings()) {
                float currentRate = getPlaybackRate(player);
                if (currentRate >= FAST_RATE) continue;
                setPlaybackRate(player, FAST_RATE);
                synchronized (FAST_PLAYERS) {
                    FAST_PLAYERS.put(player, currentRate);
                }
                spedUp++;
            }
            if (spedUp == 0) return;

            state = FASTER;
            long now = SystemClock.uptimeMillis();
            MotionEvent cancel = MotionEvent.obtain(downTime, now, MotionEvent.ACTION_CANCEL, downX, downY, 0);
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    window.superDispatchTouchEvent(cancel);
                }
            } finally {
                cancel.recycle();
            }

            video.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            showIndicator(activity, video);
        } catch (Throwable ignored) {
            reset();
        }
    }

    private static void restoreSpeed() {
        hideIndicator();
        Map<Object, Float> snapshot;
        synchronized (FAST_PLAYERS) {
            snapshot = new HashMap<Object, Float>(FAST_PLAYERS);
            FAST_PLAYERS.clear();
        }
        for (Map.Entry<Object, Float> entry : snapshot.entrySet()) {
            Object player = entry.getKey();
            if (!PLAYERS.containsKey(player)) continue;
            try {
                float previous = entry.getValue() > 0f ? entry.getValue() : 1.0f;
                if (getPlaybackRate(player) == FAST_RATE) {
                    setPlaybackRate(player, previous);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void reset() {
        MAIN.removeCallbacks(ON_HELD);
        try {
            // Always restore: FAST_PLAYERS may already contain sped-up players if activation failed midway.
            restoreSpeed();
        } catch (Throwable ignored) {
        }
        state = IDLE;
    }

    private static List<Object> activeRecordings() {
        List<Object> players;
        synchronized (PLAYERS) {
            players = new ArrayList<Object>(PLAYERS.keySet());
        }
        List<Object> recordings = new ArrayList<Object>(1);
        for (Object player : players) {
            try {
                Object playerState = ivsMethod(player, "getState").invoke(player);
                if (playerState == null || !"PLAYING".equals(playerState.toString())) continue;
                Long duration = (Long) ivsMethod(player, "getDuration").invoke(player);
                if (duration != null && duration > 0L) {
                    recordings.add(player);
                }
            } catch (Throwable ignored) {
            }
        }
        return recordings;
    }

    private static float getPlaybackRate(Object player) throws ReflectiveOperationException {
        return (Float) ivsMethod(player, "getPlaybackRate").invoke(player);
    }

    private static void setPlaybackRate(Object player, float rate) throws ReflectiveOperationException {
        Class<?> type = Class.forName("com.amazonaws.ivs.player.Player", false, player.getClass().getClassLoader());
        type.getMethod("setPlaybackRate", float.class).invoke(player, rate);
    }

    private static Method ivsMethod(Object player, String name) throws ReflectiveOperationException {
        Class<?> type = Class.forName("com.amazonaws.ivs.player.Player", false, player.getClass().getClassLoader());
        return type.getMethod(name);
    }

    private static View largestVideo(ViewGroup group, View best) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!child.isShown()) continue;
            if (child instanceof SurfaceView || child instanceof TextureView) {
                long area = (long) child.getWidth() * child.getHeight();
                long bestArea = best == null ? 0L : (long) best.getWidth() * best.getHeight();
                if (area > bestArea) {
                    best = child;
                }
            } else if (child instanceof ViewGroup) {
                best = largestVideo((ViewGroup) child, best);
            }
        }
        return best;
    }

    private static Rect rectIn(View ancestor, View target) {
        int[] a = new int[2];
        int[] t = new int[2];
        ancestor.getLocationInWindow(a);
        target.getLocationInWindow(t);
        int left = t[0] - a[0];
        int top = t[1] - a[1];
        return new Rect(left, top, left + target.getWidth(), top + target.getHeight());
    }

    private static boolean hasScrollableOverlayAt(View video, View decor, float x, float y) {
        View child = video;
        for (ViewParent parent = video.getParent(); parent instanceof ViewGroup; ) {
            ViewGroup group = (ViewGroup) parent;
            for (int i = group.indexOfChild(child) + 1; i < group.getChildCount(); i++) {
                View above = group.getChildAt(i);
                if (!above.isShown() || !rectIn(decor, above).contains((int) x, (int) y)) continue;
                if (above.canScrollVertically(1) || above.canScrollVertically(-1)) return true;
                if (above instanceof ViewGroup && scrollsVerticallyAt(decor, (ViewGroup) above, x, y)) {
                    return true;
                }
            }
            if (group == decor) break;
            child = group;
            parent = group.getParent();
        }
        return false;
    }

    private static boolean scrollsVerticallyAt(View decor, ViewGroup group, float x, float y) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (!child.isShown() || !rectIn(decor, child).contains((int) x, (int) y)) continue;
            if (child.canScrollVertically(1) || child.canScrollVertically(-1)) return true;
            if (child instanceof ViewGroup && scrollsVerticallyAt(decor, (ViewGroup) child, x, y)) {
                return true;
            }
        }
        return false;
    }

    private static void showIndicator(Activity activity, View video) {
        hideIndicator();
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            if (!(decor instanceof FrameLayout)) return;
            FrameLayout root = (FrameLayout) decor;
            Rect rect = rectIn(decor, video);
            float density = activity.getResources().getDisplayMetrics().density;

            TextView pill = new TextView(activity);
            pill.setText("2x >>");
            pill.setTextColor(Color.WHITE);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            int padH = Math.round(14 * density);
            int padV = Math.round(6 * density);
            pill.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC141826);
            bg.setCornerRadius(18 * density);
            bg.setStroke(Math.round(1 * density), 0xCC9146FF);
            pill.setBackground(bg);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.topMargin = rect.top + Math.round(16 * density);
            root.addView(pill, lp);
            indicatorView = new WeakReference<View>(pill);
        } catch (Throwable ignored) {
        }
    }

    private static void hideIndicator() {
        View v = indicatorView.get();
        indicatorView = new WeakReference<View>(null);
        if (v != null && v.getParent() instanceof ViewGroup) {
            try {
                ((ViewGroup) v.getParent()).removeView(v);
            } catch (Throwable ignored) {
            }
        }
    }
}
