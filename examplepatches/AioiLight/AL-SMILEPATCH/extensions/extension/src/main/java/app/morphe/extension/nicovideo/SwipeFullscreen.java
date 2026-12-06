package app.morphe.extension.nicovideo;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Swipe up on the video area to enter landscape fullscreen,
 * swipe down to return to portrait (YouTube-style).
 *
 * v7 design notes:
 * - v4-v6 installed an OnTouchListener on EVERY view in the hierarchy.
 *   That overwrote OnTouchListeners the app itself had installed (e.g.
 *   on NicoVideoPlayerView / PlayerAreaView), which silently killed
 *   tap-to-show-controls. Never do that again.
 * - v7 observes touches at the Window level instead: the activity's
 *   Window.Callback is wrapped (delegate pattern, observe-only) so
 *   every MotionEvent is seen at dispatch time, before any view gets
 *   it, and nothing in the app is replaced or consumed. The gesture is
 *   evaluated from raw coordinates, restricted to gestures that start
 *   inside the NicoVideoPlayerView's on-screen bounds.
 * - Actions still go through the app's own routines via reflection
 *   (names verified in jp.nicovideo.android 9.20.0 (485)):
 *   enter = fragment.G0(1, new n9a(fragment, 6)) (the fullscreen
 *   button's own call), exit = fragment.D0(false) from landscape modes
 *   or fragment.H0() from PORTRAIT_FULLSCREEN.
 * - The mode watcher (v6) is kept: it Toasts every display-mode change
 *   for ~40s after the player opens, to observe what the real button
 *   does.
 */
public final class SwipeFullscreen {

    private static final boolean DEBUG = false;

    private static final String PLAYER_VIEW_CLASS =
            "jp.nicovideo.android.ui.widget.video.NicoVideoPlayerView";

    private static final java.util.Map<Window, ObservingCallback> OBSERVERS =
            new WeakHashMap<Window, ObservingCallback>();

    private SwipeFullscreen() {
    }

    private static void toast(Context context, String message) {
        if (!DEBUG) {
            return;
        }
        try {
            if (context != null) {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void toastError(Context context, Throwable t) {
        Throwable cause = t;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        toast(context, "SWIPE error: " + cause.getClass().getSimpleName() + ": " + cause.getMessage());
    }

    // ------------------------------------------------------------------
    // Mode watcher (diagnostic): Toast every display-mode change.
    // ------------------------------------------------------------------
    private static boolean watching = false;

    private static String modeLetter(Object mode) {
        if (mode == null) {
            return "null";
        }
        try {
            for (java.lang.reflect.Field f : mode.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                        && f.getType() == mode.getClass() && f.get(null) == mode) {
                    return f.getName();
                }
            }
        } catch (Throwable ignored) {
        }
        return "?";
    }

    private static void startModeWatch(final Object fragment, final Context context) {
        if (!DEBUG || watching) {
            return;
        }
        watching = true;
        final android.os.Handler handler =
                new android.os.Handler(android.os.Looper.getMainLooper());
        final Object[] last = { null };
        final int[] ticks = { 0 };
        final Runnable[] self = new Runnable[1];
        self[0] = new Runnable() {
            @Override
            public void run() {
                ticks[0]++;
                try {
                    Object mode = currentMode(fragment);
                    if (mode != last[0]) {
                        boolean y = false;
                        try {
                            y = (Boolean) fragment.getClass().getMethod("Y").invoke(fragment);
                        } catch (Throwable ignored) {
                        }
                        toast(context, "MODE -> " + modeLetter(mode) + " Y=" + y);
                        last[0] = mode;
                    }
                } catch (Throwable ignored) {
                }
                if (ticks[0] < 160) {
                    handler.postDelayed(self[0], 250);
                } else {
                    watching = false;
                }
            }
        };
        handler.post(self[0]);
    }

    // ------------------------------------------------------------------
    // Entry point (patched into VideoPlayerFragment.onResume).
    // ------------------------------------------------------------------
    /** Entry for the "Swipe to fullscreen" patch. */
    public static void onPlayerResume(Object fragment) {
        ensureObserver(fragment, true, false);
    }

    /** Entry for the "Hold for 2x speed" patch. */
    public static void onPlayerResumeHold(Object fragment) {
        ensureObserver(fragment, false, true);
    }

    private static void ensureObserver(Object fragment, boolean swipe, boolean hold) {
        try {
            Method getActivity = fragment.getClass().getMethod("getActivity");
            final Activity activity = (Activity) getActivity.invoke(fragment);
            if (activity == null) {
                return;
            }
            final Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            startModeWatch(fragment, activity);
            synchronized (OBSERVERS) {
                ObservingCallback existing = OBSERVERS.get(window);
                if (existing != null) {
                    // One observer per window; patches just enable features.
                    existing.fragmentRef = new WeakReference<Object>(fragment);
                    existing.swipeEnabled |= swipe;
                    existing.holdEnabled |= hold;
                    return;
                }
                Window.Callback original = window.getCallback();
                if (original == null) {
                    return;
                }
                ObservingCallback callback = new ObservingCallback(
                        original, new WeakReference<Object>(fragment), activity);
                callback.swipeEnabled = swipe;
                callback.holdEnabled = hold;
                OBSERVERS.put(window, callback);
                window.setCallback(callback);
            }
            toast(activity, "SWIPE v7 window observer installed");
        } catch (Throwable ignored) {
            // Never break the host app because of the extension.
        }
    }

    // ------------------------------------------------------------------
    // Gesture evaluation (called from the window callback observer).
    // ------------------------------------------------------------------
    private static final class GestureState {
        float downX;
        float downY;
        float lastX;
        float lastY;
        boolean downInsidePlayer;
        boolean tracking;
        boolean handled;
        // Hold-for-2x state.
        boolean holdActive;
        float savedSpeed;
        Runnable pendingHold;
    }

    private static final long HOLD_DELAY_MS = 450;
    private static final float HOLD_SPEED = 2.0f;

    private static void onObservedEvent(ObservingCallback callback, GestureState state,
                                        Object fragment, View rootView,
                                        MotionEvent event, Context context) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    state.downX = event.getRawX();
                    state.downY = event.getRawY();
                    state.lastX = event.getRawX();
                    state.lastY = event.getRawY();
                    state.tracking = true;
                    state.handled = false;
                    state.downInsidePlayer = isInsidePlayer(rootView, event);
                    if (callback.holdEnabled && state.downInsidePlayer) {
                        scheduleHoldActivation(callback, state, context);
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    state.lastX = event.getRawX();
                    state.lastY = event.getRawY();
                    break;
                case MotionEvent.ACTION_UP: {
                    cancelPendingHold(state);
                    if (state.holdActive) {
                        restoreSpeed(callback, state, context);
                    }
                    if (!callback.swipeEnabled) {
                        state.tracking = false;
                        break;
                    }
                    if (!state.tracking || state.handled) {
                        break;
                    }
                    state.tracking = false;
                    if (!state.downInsidePlayer || fragment == null) {
                        break;
                    }
                    float dx = event.getRawX() - state.downX;
                    float dy = event.getRawY() - state.downY; // Positive = downward.
                    float threshold = 80f * context.getResources().getDisplayMetrics().density;
                    if (Math.abs(dy) < threshold) {
                        break;
                    }
                    if (Math.abs(dy) < 1.5f * Math.abs(dx)) {
                        break; // Mostly horizontal: not our gesture.
                    }
                    state.handled = true;
                    final boolean swipeUp = dy < 0;
                    final Object frag = fragment;
                    final Context ctx = context;
                    toast(context, "SWIPE gesture " + (swipeUp ? "UP" : "DOWN")
                            + " (firing delayed)");
                    // v8: the app itself also handles vertical swipes on
                    // the player (its own gesture lands in portrait
                    // fullscreen and wins the race against an immediate
                    // call). The real button was observed to reach mode
                    // e via G0(1, n9a(6)) with Y=false, so fire the same
                    // call AFTER the app's gesture handling settles.
                    new android.os.Handler(android.os.Looper.getMainLooper())
                            .postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Object mode = currentMode(frag);
                                        boolean landscape = isLandscapeMode(mode)
                                                || isPortraitFullscreenMode(mode);
                                        if (swipeUp && !isLandscapeMode(mode)) {
                                            enterLandscapeFullscreen(frag);
                                            toast(ctx, "SWIPE delayed rotate-to-landscape fired"
                                                    + " (mode was " + modeLetter(mode) + ")");
                                        } else if (!swipeUp && landscape) {
                                            exitToPortrait(frag);
                                            toast(ctx, "SWIPE delayed rotate-to-portrait fired"
                                                    + " (mode was " + modeLetter(mode) + ")");
                                        }
                                    } catch (Throwable t) {
                                        toastError(ctx, t);
                                    }
                                }
                            }, 100);
                    break;
                }
                case MotionEvent.ACTION_CANCEL:
                    cancelPendingHold(state);
                    if (state.holdActive) {
                        restoreSpeed(callback, state, context);
                    }
                    state.tracking = false;
                    break;
                default:
                    break;
            }
        } catch (Throwable t) {
            toastError(context, t);
        }
    }

    private static void scheduleHoldActivation(final ObservingCallback callback,
                                               final GestureState state,
                                               final Context context) {
        cancelPendingHold(state);
        final android.os.Handler handler =
                new android.os.Handler(android.os.Looper.getMainLooper());
        state.pendingHold = new Runnable() {
            @Override
            public void run() {
                state.pendingHold = null;
                try {
                    if (!state.tracking || state.holdActive) {
                        return;
                    }
                    float moved = (float) Math.hypot(
                            state.lastX - state.downX, state.lastY - state.downY);
                    float slop = 30f * context.getResources().getDisplayMetrics().density;
                    if (moved > slop) {
                        return; // It became a drag/swipe, not a hold.
                    }
                    Object fragment = callback.fragmentRef.get();
                    if (fragment == null) {
                        return;
                    }
                    float current = getSpeed(fragment);
                    state.savedSpeed = current;
                    if (current != HOLD_SPEED) {
                        setSpeed(fragment, HOLD_SPEED);
                    }
                    state.holdActive = true;
                    toast(context, "HOLD 2x activated (was " + current + ")");
                } catch (Throwable t) {
                    toastError(context, t);
                }
            }
        };
        handler.postDelayed(state.pendingHold, HOLD_DELAY_MS);
    }

    private static void cancelPendingHold(GestureState state) {
        if (state.pendingHold != null) {
            new android.os.Handler(android.os.Looper.getMainLooper())
                    .removeCallbacks(state.pendingHold);
            state.pendingHold = null;
        }
    }

    private static void restoreSpeed(ObservingCallback callback, GestureState state,
                                     Context context) {
        state.holdActive = false;
        try {
            Object fragment = callback.fragmentRef.get();
            if (fragment != null) {
                setSpeed(fragment, state.savedSpeed);
            }
            toast(context, "HOLD 2x released (back to " + state.savedSpeed + ")");
        } catch (Throwable t) {
            toastError(context, t);
        }
    }

    /**
     * The app's player core: fragment.F() -> h9a.a -> c5a, whose field o
     * is the current playback speed and whose a() applies it to the
     * ExoPlayer (preserving pitch). This is the same state the app's own
     * speed setting writes (fragment.m0), minus the settings persistence
     * and UI-state notification, which a temporary hold must not touch.
     * The comment clock reads the same value, so comments stay in sync.
     */
    private static Object playerCore(Object fragment) throws Exception {
        Object h9a = fragment.getClass().getMethod("F").invoke(fragment);
        if (h9a == null) {
            return null;
        }
        return h9a.getClass().getField("a").get(h9a);
    }

    private static float getSpeed(Object fragment) throws Exception {
        Object core = playerCore(fragment);
        if (core == null) {
            return 1.0f;
        }
        return core.getClass().getField("o").getFloat(core);
    }

    private static void setSpeed(Object fragment, float speed) throws Exception {
        Object core = playerCore(fragment);
        if (core == null) {
            return;
        }
        core.getClass().getField("o").setFloat(core, speed);
        core.getClass().getMethod("a").invoke(core);
    }

    /**
     * True only when the gesture starts on the MAIN player. When the
     * player is shrunk (miniplayer strip / floating mini player while
     * browsing search etc.), its on-screen rect is small, and gestures
     * there must not trigger fullscreen or hold-to-speed: require the
     * player to span most of the screen width and a real video height.
     * In landscape fullscreen the player fills the screen, so the exit
     * swipe still passes this gate.
     */
    private static boolean isInsidePlayer(View rootView, MotionEvent event) {
        if (rootView == null) {
            return false;
        }
        View player = findByClassName(rootView, PLAYER_VIEW_CLASS);
        if (player == null) {
            return false;
        }
        Rect rect = new Rect();
        if (!player.getGlobalVisibleRect(rect)) {
            return false;
        }
        android.util.DisplayMetrics metrics =
                rootView.getResources().getDisplayMetrics();
        float minHeight = 150f * metrics.density;
        if (rect.width() < metrics.widthPixels * 0.85f
                || rect.height() < minHeight) {
            return false; // Shrunk / miniplayer state.
        }
        return rect.contains((int) event.getRawX(), (int) event.getRawY());
    }

    private static View findByClassName(View view, String className) {
        if (view.getClass().getName().equals(className)) {
            return view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByClassName(group.getChildAt(i), className);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // App actions (reflection). The single-letter member names below
    // (I, b, F, a, o) are looked up on objects/classes obtained at
    // runtime, so they survive class renames; they would only break if
    // the members themselves are renamed. Verified in 9.20.0 (485)
    // and 9.21.0 (486).
    // ------------------------------------------------------------------
    private static Object currentMode(Object fragment) throws Exception {
        Method i = fragment.getClass().getMethod("I");
        return i.invoke(fragment);
    }

    private static boolean isLandscapeMode(Object mode) throws Exception {
        if (mode == null) {
            return false;
        }
        Method b = mode.getClass().getMethod("b");
        return Boolean.TRUE.equals(b.invoke(mode));
    }

    /**
     * True if the mode is the PORTRAIT_FULLSCREEN enum constant (static
     * field "b" of the display-mode enum). The enum class is derived
     * from the mode object itself instead of being looked up by its
     * obfuscated class name: that name changed between app versions
     * (and in 9.21.0 the old name belongs to an unrelated class with no
     * field "b", which silently broke the swipe-down exit).
     */
    private static boolean isPortraitFullscreenMode(Object mode) {
        if (mode == null) {
            return false;
        }
        try {
            return mode == mode.getClass().getField("b").get(null);
        } catch (Throwable ignored) {
            return false;
        }
    }

    // v9: do not fight the app's display-mode flow at all. The user
    // observed that simply rotating the device to landscape makes the
    // app enter landscape fullscreen by itself, so the swipe only
    // forces the requested orientation and lets the app's own
    // rotation handling (sensor observer / config change) do the rest.
    private static final int ORIENTATION_UNSPECIFIED = -1;
    private static final int ORIENTATION_SENSOR_LANDSCAPE = 6;
    private static final int ORIENTATION_SENSOR_PORTRAIT = 7;

    private static Activity activityOf(Object fragment) throws Exception {
        return (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
    }

    private static void enterLandscapeFullscreen(Object fragment) throws Exception {
        Activity activity = activityOf(fragment);
        if (activity != null) {
            activity.setRequestedOrientation(ORIENTATION_SENSOR_LANDSCAPE);
        }
    }

    private static void exitToPortrait(final Object fragment) throws Exception {
        final Activity activity = activityOf(fragment);
        if (activity == null) {
            return;
        }
        activity.setRequestedOrientation(ORIENTATION_SENSOR_PORTRAIT);
        // Once the app has settled back into portrait, hand orientation
        // control back so physical rotation works normally again.
        new android.os.Handler(android.os.Looper.getMainLooper())
                .postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Object mode = currentMode(fragment);
                            if (!isLandscapeMode(mode)) {
                                activity.setRequestedOrientation(ORIENTATION_UNSPECIFIED);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }, 1000);
    }

    // ------------------------------------------------------------------
    // Observe-only Window.Callback delegate.
    // ------------------------------------------------------------------
    private static final class ObservingCallback implements Window.Callback {
        private final Window.Callback delegate;
        WeakReference<Object> fragmentRef;
        volatile boolean swipeEnabled;
        volatile boolean holdEnabled;
        private final Context context;
        private final GestureState gesture = new GestureState();

        ObservingCallback(Window.Callback delegate, WeakReference<Object> fragmentRef,
                          Context context) {
            this.delegate = delegate;
            this.fragmentRef = fragmentRef;
            this.context = context;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return delegate.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return delegate.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            try {
                Object fragment = fragmentRef.get();
                View rootView = null;
                if (fragment != null) {
                    try {
                        rootView = (View) fragment.getClass().getMethod("getView").invoke(fragment);
                    } catch (Throwable ignored) {
                    }
                }
                onObservedEvent(this, gesture, fragment, rootView, event, context);
            } catch (Throwable ignored) {
            }
            return delegate.dispatchTouchEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return delegate.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return delegate.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return delegate.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return delegate.onCreatePanelView(featureId);
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return delegate.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return delegate.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return delegate.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return delegate.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(android.view.WindowManager.LayoutParams params) {
            delegate.onWindowAttributesChanged(params);
        }

        @Override
        public void onContentChanged() {
            delegate.onContentChanged();
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            delegate.onWindowFocusChanged(hasFocus);
        }

        @Override
        public void onAttachedToWindow() {
            delegate.onAttachedToWindow();
        }

        @Override
        public void onDetachedFromWindow() {
            delegate.onDetachedFromWindow();
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            delegate.onPanelClosed(featureId, menu);
        }

        @Override
        public boolean onSearchRequested() {
            return delegate.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return delegate.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return delegate.onWindowStartingActionMode(callback);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return delegate.onWindowStartingActionMode(callback, type);
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            delegate.onActionModeStarted(mode);
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            delegate.onActionModeFinished(mode);
        }
    }
}
