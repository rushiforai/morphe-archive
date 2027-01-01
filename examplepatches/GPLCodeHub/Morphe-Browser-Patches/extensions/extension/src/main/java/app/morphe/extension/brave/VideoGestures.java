package app.morphe.extension.brave;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Minimal fullscreen brightness &amp; volume gesture overlay for Brave.
 *
 * <p>Uses the proven {@code v1.10.0-quetta.3} native {@link FrameLayout} overlay attached to
 * {@code android.R.id.content} during fullscreen, with zero JS injection, zero polling, and
 * zero extra player UI (no speed, long-press, seek, lock, rotate, sleep, playlist, or bar).
 *
 * <ul>
 *   <li>Left vertical swipe: hardware window brightness (restored on exit/pause).</li>
 *   <li>Right vertical swipe: hardware media volume ({@link AudioManager#STREAM_MUSIC}).</li>
 *   <li>Taps, horizontal swipes, and multi-touch gestures are forwarded directly to the
 *       underlying video player view so site controls keep working natively.</li>
 * </ul>
 */
public final class VideoGestures {

    private static final String TAG = "VideoGestures";
    private static final String MENU_OPEN_TOKEN = "__bvp_menu:1";
    private static final String MENU_CLOSE_TOKEN = "__bvp_menu:0";
    private static final String SYNC_TOKEN = "__bvp_sync";
    private static final int STREAM_MUSIC = AudioManager.STREAM_MUSIC;
    private static final long HUD_HIDE_MS = 750L;

    private static final int GESTURE_NONE = 0;
    private static final int GESTURE_BRIGHTNESS = 1;
    private static final int GESTURE_VOLUME = 2;
    private static final int GESTURE_FORWARDING = 3;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.Map<Object, WeakReference<Object>> TABS = new java.util.WeakHashMap<>();
    private static final java.util.Set<Object> VIDEO_PAGES =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    private static final Runnable SYNC = VideoGestures::syncVisibleTab;
    private static volatile boolean sCallbacksRegistered;
    private static volatile boolean sDelegateFullscreen;
    private static volatile boolean sMenuOpen;
    private static volatile WeakReference<Object> sFullscreenObserver = new WeakReference<>(null);
    private static volatile WeakReference<Object> sFullscreenVideo = new WeakReference<>(null);
    private static volatile WeakReference<Activity> sCurrentActivity = new WeakReference<>(null);
    private static volatile GestureOverlayView sOverlay;
    private static volatile WeakReference<Activity> sOverlayOwner = new WeakReference<>(null);

    private VideoGestures() {}

    /** Returns true when the ExclusiveAccessBubble fullscreen exit hint should be suppressed. */
    public static boolean shouldHideExitBubble() {
        return MorphePrefs.isVideoExitBubbleHidden();
    }

    /** Hooked after TabImpl writes its WebContents field so only live visible tabs receive messages. */
    public static void bindTab(Object tab, Object webContents) {
        if (tab == null || Looper.myLooper() != Looper.getMainLooper()) return;
        if (webContents == null) {
            TABS.remove(tab);
        } else {
            TABS.put(tab, new WeakReference<>(webContents));
        }
    }

    /** Hooked from {@code WebContentsObserverProxy.mediaStartedPlaying(IZZ)V}. */
    public static void onMediaStarted(Object observer, int id, boolean hasAudio, boolean hasVideo) {
        if (hasVideo) {
            markVideoPage(observer);
        }
    }

    /** Hooked from {@code primaryPageChanged}, {@code primaryMainFrameRenderProcessGone}, {@code wasDiscarded}, and {@code webContentsDestroyed}. */
    public static void documentGone(Object observer) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            VIDEO_PAGES.remove(observer);
        }
    }

    /** Called by generated {@code WebContentsImpl.morphePostPlayerConfig(String)V}. */
    public static boolean isVideoPage(Object observer) {
        return observer != null
                && Looper.myLooper() == Looper.getMainLooper()
                && VIDEO_PAGES.contains(observer);
    }

    private static void markVideoPage(Object observer) {
        if (observer == null || Looper.myLooper() != Looper.getMainLooper()) return;
        VIDEO_PAGES.add(observer);
        pushConfigToActiveTab(null);
    }

    private static String playerMessage(Context context) {
        StringBuilder sb = new StringBuilder("__bvp_cfg_v3:");
        sb.append(MorphePrefs.isVideoPlayerEnabled(context) ? "1" : "0");
        sb.append(MorphePrefs.isVideoFloatingBarEnabled(context) ? "1" : "0");
        sb.append(MorphePrefs.isVideoLongPressSpeedEnabled(context) ? "1" : "0");
        sb.append(MorphePrefs.isVideoDoubleTapSeekEnabled(context) ? "1" : "0");
        sb.append(MorphePrefs.isVideoFitToScreenEnabled(context) ? "1" : "0");
        return sb.toString();
    }

    private static boolean flag(Object target, String methodName) {
        try {
            return Boolean.TRUE.equals(target.getClass().getMethod(methodName).invoke(target));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static void syncVisibleTab() {
        Activity activity = sCurrentActivity.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || VIDEO_PAGES.isEmpty()) {
            return;
        }
        for (Object tab : new java.util.ArrayList<>(TABS.keySet())) {
            WeakReference<Object> wcRef = TABS.get(tab);
            Object wc = wcRef != null ? wcRef.get() : null;
            if (wc == null) continue;
            try {
                if (flag(tab, "isHidden")
                        || flag(tab, "isDestroyed")
                        || flag(tab, "isClosing")
                        || !flag(tab, "isInitialized")
                        || flag(tab, "isFrozen")
                        || flag(tab, "isNativePage")) {
                    continue;
                }
                Object currentWc = tab.getClass().getMethod("getWebContents").invoke(tab);
                if (wc != currentWc || flag(wc, "isDestroyed")) {
                    continue;
                }
                java.lang.reflect.Method post = wc.getClass().getMethod("morphePostPlayerConfig", String.class);
                post.invoke(wc, playerMessage(activity));
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
            }
        }
    }

    /** Schedules a debounced config post to the active visible video tab (no script eval). */
    public static void pushConfigToActiveTab(Activity activity) {
        if (sCurrentActivity.get() == null || VIDEO_PAGES.isEmpty()) return;
        if (!MAIN.hasCallbacks(SYNC)) {
            MAIN.postDelayed(SYNC, 50L);
        }
    }

    /** Called from {@code WebContentsDelegateAndroid.addMessageToConsole} when JS menu opens/closes or requests config sync. */
    public static void onConsoleMessage(String message) {
        if (message == null) return;
        try {
            if (MENU_OPEN_TOKEN.equals(message)) {
                sMenuOpen = true;
                GestureOverlayView overlay = sOverlay;
                if (overlay != null) {
                    MAIN.post(overlay::cancelActiveGesture);
                }
            } else if (MENU_CLOSE_TOKEN.equals(message)) {
                sMenuOpen = false;
            } else if (SYNC_TOKEN.equals(message)) {
                pushConfigToActiveTab(sCurrentActivity.get());
            }
        } catch (Throwable t) {
            Log.w(TAG, "onConsoleMessage failed", t);
        }
    }

    /** Called right after {@code ChromeTabbedActivity.onResume()}/{@code super.onResume()}. */
    public static void onActivityResumed(Activity activity) {
        if (activity == null) return;
        try {
            MorphePrefs.init(activity);
            registerCallbacksOnce(activity.getApplication());
            sCurrentActivity = new WeakReference<>(activity);
            pushConfigToActiveTab(activity);
            if (hasAnyFullscreen()) {
                MAIN.post(() -> attachOverlayIfNeeded(activity));
            }
        } catch (Throwable t) {
            Log.w(TAG, "onActivityResumed failed", t);
        }
    }

    /** Called from {@code ChromeTabbedActivity.onPause()V}. */
    public static void onActivityPaused(Activity activity) {
        try {
            if (activity == null || sCurrentActivity.get() == activity || sOverlayOwner.get() == activity) {
                sCurrentActivity.clear();
                MAIN.removeCallbacks(SYNC);
                clearFullscreenAndDetach();
            }
        } catch (Throwable t) {
            Log.w(TAG, "onActivityPaused failed", t);
        }
    }

    /** Called from {@code *WebContentsDelegateAndroid* / *FullscreenHtmlApiHandler*.enterFullscreenModeForTab}. */
    public static void onEnterFullscreen() {
        try {
            sDelegateFullscreen = true;
            Log.i(TAG, "onEnterFullscreen");
            MAIN.post(() -> {
                Activity activity = sCurrentActivity.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    pushConfigToActiveTab(activity);
                    attachOverlayIfNeeded(activity);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "onEnterFullscreen failed", t);
        }
    }

    /** Called from {@code *WebContentsDelegateAndroid* / *FullscreenHtmlApiHandler*.exitFullscreenModeForTab}. */
    public static void onExitFullscreen() {
        try {
            Log.i(TAG, "onExitFullscreen");
            clearFullscreenAndDetach();
        } catch (Throwable t) {
            Log.w(TAG, "onExitFullscreen failed", t);
        }
    }

    /** Backup hook from {@code WebContentsObserverProxy.didToggleFullscreenModeForTab(ZZ)V}. */
    public static void observerFullscreen(Object observer, boolean entered) {
        try {
            if (entered) {
                sFullscreenObserver = new WeakReference<>(observer);
                Log.i(TAG, "observerFullscreen=true");
                MAIN.post(() -> {
                    Activity activity = sCurrentActivity.get();
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        attachOverlayIfNeeded(activity);
                    }
                });
            } else if (sFullscreenObserver.get() == observer) {
                Log.i(TAG, "observerFullscreen=false");
                clearFullscreenAndDetach();
            }
        } catch (Throwable t) {
            Log.w(TAG, "observerFullscreen failed", t);
        }
    }

    /** Backup hook from {@code WebContentsObserverProxy.hasEffectivelyFullscreenVideoChange(Z)V}. */
    public static void videoFullscreen(Object observer, boolean active) {
        try {
            if (active) {
                markVideoPage(observer);
                sFullscreenVideo = new WeakReference<>(observer);
                Log.i(TAG, "videoFullscreen=true");
                MAIN.post(() -> {
                    Activity activity = sCurrentActivity.get();
                    if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                        attachOverlayIfNeeded(activity);
                    }
                });
            } else if (sFullscreenVideo.get() == observer) {
                sFullscreenVideo.clear();
                Log.i(TAG, "videoFullscreen=false");
                if (!hasAnyFullscreen()) {
                    MAIN.post(VideoGestures::detachOverlay);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "videoFullscreen failed", t);
        }
    }

    /** Backup hook from {@code WebContentsObserverProxy.webContentsDestroyed()V}. */
    public static void observerDestroy(Object observer) {
        try {
            documentGone(observer);
            boolean changed = false;
            if (sFullscreenObserver.get() == observer) {
                sFullscreenObserver.clear();
                changed = true;
            }
            if (sFullscreenVideo.get() == observer) {
                sFullscreenVideo.clear();
                changed = true;
            }
            if (changed && !hasAnyFullscreen()) {
                MAIN.post(VideoGestures::detachOverlay);
            }
        } catch (Throwable t) {
            Log.w(TAG, "observerDestroy failed", t);
        }
    }

    private static boolean hasAnyFullscreen() {
        return sDelegateFullscreen
                || sFullscreenObserver.get() != null
                || sFullscreenVideo.get() != null;
    }

    private static void clearFullscreenAndDetach() {
        sDelegateFullscreen = false;
        sMenuOpen = false;
        sFullscreenObserver.clear();
        sFullscreenVideo.clear();
        if (Looper.myLooper() == Looper.getMainLooper()) {
            detachOverlay();
        } else {
            MAIN.post(VideoGestures::detachOverlay);
        }
    }

    private static void registerCallbacksOnce(Application app) {
        if (app == null || sCallbacksRegistered) return;
        sCallbacksRegistered = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}

            @Override
            public void onActivityResumed(Activity a) {
                if (a != null && a.getClass().getName().contains("ChromeTabbedActivity")) {
                    sCurrentActivity = new WeakReference<>(a);
                }
            }

            @Override
            public void onActivityPaused(Activity a) {
                if (sOverlayOwner.get() == a) {
                    clearFullscreenAndDetach();
                }
            }

            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}

            @Override
            public void onActivityDestroyed(Activity a) {
                if (sOverlayOwner.get() == a) {
                    detachOverlay();
                }
                if (sCurrentActivity.get() == a) {
                    sCurrentActivity.clear();
                    MAIN.removeCallbacks(SYNC);
                }
            }
        });
    }

    private static void attachOverlayIfNeeded(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!MorphePrefs.isVideoGesturesEnabled(activity)) {
            detachOverlay();
            return;
        }
        if (activity.isInPictureInPictureMode()) {
            detachOverlay();
            return;
        }
        if (sOverlay != null && sOverlayOwner.get() == activity && sOverlay.getParent() != null) {
            sOverlay.bringToFront();
            return;
        }
        detachOverlay();
        try {
            View content = activity.findViewById(android.R.id.content);
            ViewGroup host = content instanceof ViewGroup
                    ? (ViewGroup) content
                    : (ViewGroup) activity.getWindow().getDecorView();
            if (host == null) return;
            GestureOverlayView overlay = new GestureOverlayView(activity);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            host.addView(overlay, lp);
            overlay.bringToFront();
            sOverlay = overlay;
            sOverlayOwner = new WeakReference<>(activity);
            Log.i(TAG, "Attached brightness/volume gesture overlay");
        } catch (Throwable t) {
            Log.w(TAG, "Unable to attach gesture overlay", t);
        }
    }

    private static void detachOverlay() {
        sMenuOpen = false;
        GestureOverlayView overlay = sOverlay;
        sOverlay = null;
        sOverlayOwner = new WeakReference<>(null);
        if (overlay == null) return;
        try {
            overlay.releaseResourcesAndRestoreWindow();
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            Log.i(TAG, "Detached brightness/volume gesture overlay");
        } catch (Throwable ignored) {
            // Best-effort cleanup.
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Transparent overlay view implementing ONLY left-side brightness and right-side volume
     * swipe gestures (exact {@code v1.10.0-quetta.3} math and HUD), forwarding taps, horizontal
     * swipes, and multi-touch events transparently to the underlying video player view.
     */
    private static final class GestureOverlayView extends FrameLayout {

        private final Activity activity;
        private final AudioManager audioManager;
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final int touchSlop;
        private final float density;
        private final float originalBrightness;

        private final LinearLayout centerHud;
        private final TextView centerHudIcon;
        private final TextView centerHudText;
        private final ProgressBar centerHudProgress;

        private int gestureMode = GESTURE_NONE;
        private float downX;
        private float downY;
        private float gestureStartRatio;
        private boolean isForwarding;
        private MotionEvent downEvent;
        private View forwardTarget;

        private static final long HOLD_FORWARD_DELAY_MS = 220L;

        private final Runnable hideHudRunnable = () -> hideHudNow();
        private final Runnable holdForwardRunnable = () -> forwardHeldDown();

        private void hideHudNow() {
            centerHud.setVisibility(GONE);
        }

        private void forwardHeldDown() {
            if (gestureMode == GESTURE_NONE && downEvent != null && getParent() instanceof ViewGroup) {
                gestureMode = GESTURE_FORWARDING;
                forwardDirect(downEvent);
                clearDownEvent();
            }
        }

        GestureOverlayView(Activity activity) {
            super(activity);
            this.activity = activity;
            this.audioManager = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            this.touchSlop = Math.max(8, ViewConfiguration.get(activity).getScaledTouchSlop());
            this.density = activity.getResources().getDisplayMetrics().density;
            float orig = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    orig = window.getAttributes().screenBrightness;
                }
            } catch (Throwable ignored) {
            }
            this.originalBrightness = orig;

            setBackgroundColor(Color.TRANSPARENT);
            setClickable(true);
            setFocusable(false);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            setElevation(24f * density);

            // Center Brightness / Volume HUD (exact v3 layout & styling).
            centerHud = new LinearLayout(activity);
            centerHud.setOrientation(LinearLayout.VERTICAL);
            centerHud.setGravity(Gravity.CENTER_HORIZONTAL);
            centerHud.setClickable(false);
            centerHud.setFocusable(false);
            centerHud.setPadding(dp(18), dp(12), dp(18), dp(12));
            centerHud.setVisibility(GONE);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xE0101218);
            bg.setCornerRadius(16f * density);
            bg.setStroke(Math.max(1, dp(1)), 0x2EFFFFFF);
            centerHud.setBackground(bg);

            centerHudIcon = new TextView(activity);
            centerHudIcon.setTextColor(Color.WHITE);
            centerHudIcon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            centerHudIcon.setGravity(Gravity.CENTER);
            centerHud.addView(centerHudIcon);

            centerHudText = new TextView(activity);
            centerHudText.setTextColor(Color.WHITE);
            centerHudText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            centerHudText.setTypeface(Typeface.DEFAULT_BOLD);
            centerHudText.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            htLp.topMargin = dp(4);
            centerHud.addView(centerHudText, htLp);

            centerHudProgress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            centerHudProgress.setMax(100);
            centerHudProgress.setProgressTintList(ColorStateList.valueOf(Color.WHITE));
            centerHudProgress.setProgressBackgroundTintList(ColorStateList.valueOf(0x44FFFFFF));
            LinearLayout.LayoutParams hpLp = new LinearLayout.LayoutParams(dp(130), dp(8));
            hpLp.topMargin = dp(8);
            centerHud.addView(centerHudProgress, hpLp);

            LayoutParams hudLp = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
            );
            addView(centerHud, hudLp);
        }

        private int dp(int value) {
            return Math.round(value * density);
        }

        void cancelActiveGesture() {
            handler.removeCallbacks(holdForwardRunnable);
            clearDownEvent();
            if (gestureMode == GESTURE_BRIGHTNESS || gestureMode == GESTURE_VOLUME) {
                scheduleHideHud();
            }
            if (gestureMode != GESTURE_FORWARDING) {
                gestureMode = GESTURE_NONE;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (isForwarding || event == null) return false;
            try {
                if (activity.isInPictureInPictureMode() || !MorphePrefs.isVideoGesturesEnabled(activity)) {
                    handler.removeCallbacks(holdForwardRunnable);
                    forwardDirect(event);
                    return false;
                }

                int action = event.getActionMasked();
                if (sMenuOpen) {
                    handler.removeCallbacks(holdForwardRunnable);
                    clearDownEvent();
                    if (action == MotionEvent.ACTION_DOWN) {
                        forwardTarget = null;
                        gestureMode = GESTURE_FORWARDING;
                        forwardDirect(event);
                    } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                        forwardToTarget(event);
                        forwardTarget = null;
                        gestureMode = GESTURE_NONE;
                    } else {
                        forwardToTarget(event);
                    }
                    return true;
                }

                float x = event.getX();
                float y = event.getY();

                switch (action) {
                    case MotionEvent.ACTION_DOWN:
                        handler.removeCallbacks(holdForwardRunnable);
                        clearDownEvent();
                        forwardTarget = null;
                        downEvent = MotionEvent.obtain(event);
                        downX = x;
                        downY = y;
                        gestureMode = GESTURE_NONE;
                        // Forward held presses to the JS player so long-press 2x speed and menu
                        // scrolling keep working alongside vertical brightness/volume swipes.
                        handler.postDelayed(holdForwardRunnable, HOLD_FORWARD_DELAY_MS);
                        return true;

                    case MotionEvent.ACTION_POINTER_DOWN:
                        handler.removeCallbacks(holdForwardRunnable);
                        if (gestureMode == GESTURE_NONE) {
                            beginForwarding(event);
                        } else if (gestureMode == GESTURE_BRIGHTNESS || gestureMode == GESTURE_VOLUME) {
                            gestureMode = GESTURE_NONE;
                            scheduleHideHud();
                        }
                        return true;

                    case MotionEvent.ACTION_MOVE: {
                        if (gestureMode == GESTURE_FORWARDING) {
                            forwardToTarget(event);
                            return true;
                        }
                        float dx = x - downX;
                        float dy = y - downY;
                        if (gestureMode == GESTURE_NONE) {
                            if (Math.hypot(dx, dy) > touchSlop) {
                                handler.removeCallbacks(holdForwardRunnable);
                                if (Math.abs(dx) > Math.abs(dy) * 1.15f) {
                                    beginForwarding(event);
                                    return true;
                                }
                                clearDownEvent();
                                if (downX < getWidth() * 0.5f) {
                                    gestureMode = GESTURE_BRIGHTNESS;
                                    gestureStartRatio = readCurrentBrightness();
                                } else {
                                    gestureMode = GESTURE_VOLUME;
                                    gestureStartRatio = readCurrentVolume();
                                }
                            } else {
                                return true;
                            }
                        }

                        float track = Math.max(dp(160), getHeight() * 0.55f);
                        float ratio = clamp(gestureStartRatio + (-dy / track), 0f, 1f);
                        if (gestureMode == GESTURE_BRIGHTNESS) {
                            float applied = clamp(ratio, 0.01f, 1f);
                            int percent = Math.max(1, Math.round(applied * 100f));
                            applyBrightness(applied);
                            showHud("\u2600", percent + "%", percent);
                        } else if (gestureMode == GESTURE_VOLUME) {
                            int percent = applyVolume(ratio);
                            showHud(percent <= 0 ? "\uD83D\uDD07" : "\uD83D\uDD0A", percent + "%", percent);
                        }
                        return true;
                    }

                    case MotionEvent.ACTION_UP:
                        handler.removeCallbacks(holdForwardRunnable);
                        if (gestureMode == GESTURE_NONE) {
                            // Pure tap: replay DOWN + UP directly to underlying player controls.
                            beginForwarding(event);
                        } else if (gestureMode == GESTURE_FORWARDING) {
                            forwardToTarget(event);
                        } else {
                            scheduleHideHud();
                        }
                        clearDownEvent();
                        forwardTarget = null;
                        gestureMode = GESTURE_NONE;
                        return true;

                    case MotionEvent.ACTION_CANCEL:
                        handler.removeCallbacks(holdForwardRunnable);
                        if (gestureMode == GESTURE_FORWARDING) {
                            forwardToTarget(event);
                        } else if (gestureMode == GESTURE_BRIGHTNESS || gestureMode == GESTURE_VOLUME) {
                            scheduleHideHud();
                        }
                        clearDownEvent();
                        forwardTarget = null;
                        gestureMode = GESTURE_NONE;
                        return true;

                    default:
                        if (gestureMode == GESTURE_FORWARDING) {
                            forwardToTarget(event);
                        }
                        return true;
                }
            } catch (Throwable t) {
                Log.w(TAG, "onTouchEvent failed", t);
                clearDownEvent();
                forwardTarget = null;
                gestureMode = GESTURE_NONE;
                return false;
            }
        }

        private void beginForwarding(MotionEvent current) {
            gestureMode = GESTURE_FORWARDING;
            if (downEvent != null) {
                forwardDirect(downEvent);
                clearDownEvent();
            }
            forwardToTarget(current);
        }

        private void forwardDirect(MotionEvent event) {
            if (event == null || !(getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) getParent();
            int myIndex = parent.indexOfChild(this);
            isForwarding = true;
            try {
                for (int i = myIndex - 1; i >= 0; i--) {
                    View child = parent.getChildAt(i);
                    if (child == null || child.getVisibility() != VISIBLE) continue;
                    MotionEvent copy = MotionEvent.obtain(event);
                    copy.offsetLocation(getLeft() - child.getLeft(), getTop() - child.getTop());
                    boolean handled = false;
                    try {
                        handled = child.dispatchTouchEvent(copy);
                    } finally {
                        copy.recycle();
                    }
                    if (handled) {
                        forwardTarget = child;
                        return;
                    }
                }
            } finally {
                isForwarding = false;
            }
        }

        private void forwardToTarget(MotionEvent event) {
            if (event == null || !(getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) getParent();
            View target = forwardTarget;
            if (target == null || target.getParent() != parent || target.getVisibility() != VISIBLE) {
                forwardDirect(event);
                return;
            }
            isForwarding = true;
            MotionEvent copy = MotionEvent.obtain(event);
            copy.offsetLocation(getLeft() - target.getLeft(), getTop() - target.getTop());
            try {
                target.dispatchTouchEvent(copy);
            } finally {
                copy.recycle();
                isForwarding = false;
            }
        }

        private void clearDownEvent() {
            if (downEvent != null) {
                downEvent.recycle();
                downEvent = null;
            }
        }

        private void showHud(String icon, String label, int progress) {
            handler.removeCallbacks(hideHudRunnable);
            centerHudIcon.setText(icon);
            centerHudText.setText(label);
            centerHudProgress.setProgress(Math.max(0, Math.min(100, progress)));
            centerHud.setVisibility(VISIBLE);
        }

        private void scheduleHideHud() {
            handler.removeCallbacks(hideHudRunnable);
            handler.postDelayed(hideHudRunnable, HUD_HIDE_MS);
        }

        private float readCurrentBrightness() {
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    WindowManager.LayoutParams attrs = window.getAttributes();
                    if (attrs.screenBrightness >= 0f && attrs.screenBrightness <= 1f) {
                        return attrs.screenBrightness;
                    }
                }
            } catch (Throwable ignored) {
            }
            try {
                int sys = Settings.System.getInt(
                        activity.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
                return clamp(sys / 255f, 0.05f, 1f);
            } catch (Throwable ignored) {
                return 0.5f;
            }
        }

        private void applyBrightness(float ratio) {
            try {
                Window window = activity.getWindow();
                if (window == null) return;
                WindowManager.LayoutParams attrs = window.getAttributes();
                attrs.screenBrightness = clamp(ratio, 0.01f, 1f);
                window.setAttributes(attrs);
            } catch (Throwable t) {
                Log.w(TAG, "applyBrightness failed", t);
            }
        }

        private int getMinMusicVolume() {
            if (audioManager == null) return 0;
            if (Build.VERSION.SDK_INT >= 28) {
                try {
                    return audioManager.getStreamMinVolume(STREAM_MUSIC);
                } catch (Throwable ignored) {
                }
            }
            return 0;
        }

        private float readCurrentVolume() {
            if (audioManager == null) return 0.5f;
            int min = getMinMusicVolume();
            int max = audioManager.getStreamMaxVolume(STREAM_MUSIC);
            if (max <= min) return 0f;
            int cur = audioManager.getStreamVolume(STREAM_MUSIC);
            return clamp((cur - min) / (float) (max - min), 0f, 1f);
        }

        private int applyVolume(float ratio) {
            if (audioManager == null) return 0;
            int min = getMinMusicVolume();
            int max = audioManager.getStreamMaxVolume(STREAM_MUSIC);
            if (max <= min) return 0;
            int target = min + Math.round(clamp(ratio, 0f, 1f) * (max - min));
            try {
                if (target != audioManager.getStreamVolume(STREAM_MUSIC)) {
                    audioManager.setStreamVolume(STREAM_MUSIC, target, 0);
                }
            } catch (SecurityException | IllegalArgumentException t) {
                Log.w(TAG, "setStreamVolume failed", t);
            }
            return Math.round(100f * (target - min) / (max - min));
        }

        void releaseResourcesAndRestoreWindow() {
            handler.removeCallbacksAndMessages(null);
            clearDownEvent();
            forwardTarget = null;
            gestureMode = GESTURE_NONE;
            try {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    Window window = activity.getWindow();
                    if (window != null) {
                        WindowManager.LayoutParams attrs = window.getAttributes();
                        if (attrs.screenBrightness != originalBrightness) {
                            attrs.screenBrightness = originalBrightness;
                            window.setAttributes(attrs);
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Activity may already be finishing.
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            clearDownEvent();
            forwardTarget = null;
            handler.removeCallbacksAndMessages(null);
            super.onDetachedFromWindow();
        }
    }
}
