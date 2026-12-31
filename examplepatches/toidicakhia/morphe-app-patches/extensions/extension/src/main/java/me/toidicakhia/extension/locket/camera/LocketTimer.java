/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Camera self-timer: intercepts the main shutter when armed (3s / 5s / 10s),
// displays a viewfinder-centered cancellable countdown HUD with ring progress,
// and invokes the stock shutter callback directly when the countdown reaches zero.
package me.toidicakhia.extension.locket.camera;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

@SuppressWarnings("unused")
public final class LocketTimer {

    private static final String TAG = "LocketTimer";
    private static final Object COUNTDOWN_TAG = new Object();

    static final int COLOR_SCRIM = 0x45000000;
    static final int COLOR_RING_TRACK = 0x33FFFFFF;
    static final int COLOR_RING_ARC = 0xFFFFB800;
    static final int COLOR_CANCEL_BG = 0xD9171717;
    static final int COLOR_CANCEL_STROKE = 0x3DFFFFFF;
    static final float MAX_COUNTDOWN_FONT_SCALE = 1.15f;

    private static final float DIAL_SIZE_DP = 132f;
    private static final float RING_DIAMETER_DP = 118f;
    private static final float RING_STROKE_DP = 3f;
    private static final float CANCEL_PILL_HEIGHT_DP = 36f;
    private static final float CANCEL_GAP_DP = 14f;
    private static final float CANCEL_BOTTOM_INSET_DP = 16f;
    private static final float VIEWFINDER_TOP_CHROME_DP = 60f;
    private static final float VIEWFINDER_BOTTOM_CHROME_DP = 68f;
    private static final float FALLBACK_CENTER_Y_FRACTION = 0.42f;
    private static final long TICK_PULSE_MS = 180L;

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    interface ShutterAdapter {
        Object wrap(Object rawShutter, boolean isVideoShutter, Object captureUi);

        boolean isWrapped(Object candidate);

        void updateCaptureUi(Object wrapped, Object captureUi);
    }

    @FunctionalInterface
    interface ShutterInvoker {
        Object invoke();
    }

    static final class CountdownSession {
        private boolean running;
        private boolean cancelled;
        private int lastDisplayedSeconds = -1;

        synchronized boolean start() {
            if (running) {
                return false;
            }
            running = true;
            cancelled = false;
            lastDisplayedSeconds = -1;
            return true;
        }

        synchronized boolean cancel() {
            if (!running) {
                return false;
            }
            running = false;
            cancelled = true;
            lastDisplayedSeconds = -1;
            return true;
        }

        synchronized void complete() {
            running = false;
            cancelled = false;
            lastDisplayedSeconds = -1;
        }

        synchronized boolean isRunning() {
            return running;
        }

        synchronized boolean isCancelled() {
            return cancelled;
        }

        synchronized boolean shouldUpdateDisplayedSeconds(int seconds) {
            if (!running || seconds == lastDisplayedSeconds) {
                return false;
            }
            lastDisplayedSeconds = seconds;
            return true;
        }
    }

    private static final CountdownSession SESSION = new CountdownSession();
    private static final int[] SCRATCH_LOCATION = new int[2];
    private static final Object WRAPPER_LOCK = new Object();
    // Values are WeakReferences so wrapper->delegate->key never pins rawShutter in memory.
    private static final WeakHashMap<Object, WeakReference<Object>> PHOTO_WRAPPERS = new WeakHashMap<>();
    private static final WeakHashMap<Object, WeakReference<Object>> VIDEO_WRAPPERS = new WeakHashMap<>();

    private static boolean lifecycleRegistered;
    private static volatile ShutterAdapter shutterAdapterForTest;
    private static volatile WeakReference<Activity> hostActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> activeCountdownActivity = new WeakReference<>(null);
    private static volatile WeakReference<View> activeCountdownOverlay = new WeakReference<>(null);
    private static volatile WeakReference<ValueAnimator> activeRingAnimator = new WeakReference<>(null);
    private static volatile Runnable activeTickRunnable;

    private static volatile boolean kotlinUnitResolved;
    private static volatile Object cachedKotlinUnit;
    private static volatile boolean longPressTriggerResolved;
    private static volatile Object cachedLongPressTrigger;

    private LocketTimer() {}

    public static boolean isCountdownRunning() {
        return SESSION.isRunning();
    }

    public static void apply(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)
                || activity.getWindow() == null
                || !LocketSettings.CAMERA_TIMER_ENABLED.isApplied()) {
            return;
        }
        hostActivityRef = new WeakReference<>(activity);
        registerLifecycleCallbacks(activity);
        LocketComposeBridge.notifyCameraChanged();
    }

    /** Re-syncs timer state and cancels any active countdown when disabled or paused. */
    public static void refresh(Activity activity) {
        if (!LocketSettings.CAMERA_TIMER_ENABLED.isActive()) {
            cancelCountdown(activity != null ? activity : resolveActiveActivity());
        }
        if (LocketUiKit.isActivityAlive(activity)) {
            hostActivityRef = new WeakReference<>(activity);
        }
        LocketComposeBridge.notifyCameraChanged();
    }

    // -------------------------------------------------------------------------
    // Shutter Callback Interception (Lsm2;.a p2 photo & p5 video)
    // -------------------------------------------------------------------------

    /**
     * Wraps {@code Lsm2;.a}'s photo shutter {@code Function1} ({@code p2}) so tapping the main
     * shutter while the self-timer is armed runs a cancellable countdown before invoking the stock
     * capture callback. Caches wrappers weakly to preserve Compose reference equality.
     */
    public static Object wrapPhotoShutter(Object captureUi, Object rawShutter) {
        return wrapShutterInternal(captureUi, rawShutter, false);
    }

    /**
     * Wraps {@code Lsm2;.a}'s video shutter {@code Function1} ({@code p5}) so tap-to-record in
     * video mode respects the armed self-timer while never delaying active-recording stop or
     * hold-to-record long-press gestures.
     */
    public static Object wrapVideoShutter(Object captureUi, Object rawShutter) {
        return wrapShutterInternal(captureUi, rawShutter, true);
    }

    private static ShutterAdapter resolveShutterAdapter() {
        ShutterAdapter override = shutterAdapterForTest;
        return override != null ? override : KotlinShutterAdapter.INSTANCE;
    }

    static void setShutterAdapterForTest(ShutterAdapter adapter) {
        shutterAdapterForTest = adapter;
        synchronized (WRAPPER_LOCK) {
            PHOTO_WRAPPERS.clear();
            VIDEO_WRAPPERS.clear();
        }
    }

    private static Object wrapShutterInternal(Object captureUi, Object rawShutter, boolean isVideoShutter) {
        if (rawShutter == null) {
            return null;
        }
        ShutterAdapter adapter = resolveShutterAdapter();
        if (adapter.isWrapped(rawShutter)) {
            adapter.updateCaptureUi(rawShutter, captureUi);
            return rawShutter;
        }
        WeakHashMap<Object, WeakReference<Object>> cache = isVideoShutter ? VIDEO_WRAPPERS : PHOTO_WRAPPERS;
        synchronized (WRAPPER_LOCK) {
            WeakReference<Object> cachedRef = cache.get(rawShutter);
            Object cached = cachedRef != null ? cachedRef.get() : null;
            if (cached != null) {
                adapter.updateCaptureUi(cached, captureUi);
                return cached;
            }
            try {
                Object wrapped = adapter.wrap(rawShutter, isVideoShutter, captureUi);
                if (wrapped == null || wrapped == rawShutter) {
                    return rawShutter;
                }
                cache.put(rawShutter, new WeakReference<>(wrapped));
                return wrapped;
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Failed wrapping shutter callback", error);
                return rawShutter;
            }
        }
    }

    static Object handleShutterInvocation(boolean isVideoShutter, Object captureUi,
            Object triggerArg, ShutterInvoker delegateInvoker) {
        if (SESSION.isRunning()) {
            // Swallow duplicate shutter presses while a countdown is already running.
            return resolveKotlinUnit();
        }
        Activity activity = resolveActiveActivity();
        boolean blocked = isCaptureBlocked(captureUi);
        if (LocketPocketShutter.shouldBlock(blocked)) {
            return resolveKotlinUnit();
        }
        boolean longPress = isLongPressTrigger(triggerArg);
        boolean timerActive = LocketSettings.CAMERA_TIMER_ENABLED.isActive();
        int seconds = LocketSettings.TIMER_SECONDS.get();
        if (shouldInterceptShutter(timerActive, seconds, false, isVideoShutter, blocked,
                longPress, LocketUiKit.isActivityAlive(activity))) {
            startCountdown(activity, () -> {
                if (!LocketPocketShutter.shouldBlock(false)) {
                    invokeSafely(delegateInvoker);
                }
            });
            return resolveKotlinUnit();
        }
        return delegateInvoker.invoke();
    }

    private static void invokeSafely(ShutterInvoker delegateInvoker) {
        try {
            delegateInvoker.invoke();
            LocketLogger.d(TAG, "Timer completed; stock shutter callback invoked");
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Timer stock shutter callback failed", error);
        }
    }

    /**
     * Intercepts a direct shutter trigger (e.g. from {@link LocketCoverRail}) when the self-timer
     * is armed. Returns {@code true} if the countdown was started and will invoke
     * {@code captureAction} on completion, or {@code false} to proceed immediately.
     */
    public static boolean interceptShutterAction(Activity activity, boolean isVideo, Runnable captureAction) {
        if (captureAction == null) {
            return false;
        }
        Activity target = LocketUiKit.isActivityAlive(activity) ? activity : resolveActiveActivity();
        if (LocketPocketShutter.shouldBlock(LocketCameraControls.isReviewScreen())) {
            return true;
        }
        boolean timerActive = LocketSettings.CAMERA_TIMER_ENABLED.isActive();
        int seconds = LocketSettings.TIMER_SECONDS.get();
        if (!shouldInterceptShutter(timerActive, seconds, SESSION.isRunning(), isVideo,
                LocketCameraControls.isReviewScreen(), false, LocketUiKit.isActivityAlive(target))) {
            return false;
        }
        startCountdown(target, () -> {
            if (!LocketPocketShutter.shouldBlock(false)) {
                captureAction.run();
            }
        });
        return true;
    }

    static boolean shouldInterceptShutter(boolean timerActive, int timerSeconds, boolean countdownRunning,
            boolean isVideoShutter, boolean reviewOrBusyOrRecording,
            boolean isLongPressTrigger, boolean hasLiveActivity) {
        if (!timerActive || timerSeconds <= 0 || countdownRunning || reviewOrBusyOrRecording || !hasLiveActivity) {
            return false;
        }
        return !isVideoShutter || !isLongPressTrigger;
    }

    static boolean isCaptureBlocked(Object captureUi) {
        return LocketCameraControls.isReviewScreen() || LocketViewfinderDrawer.isReviewOrRecording(captureUi);
    }

    static boolean isLongPressTrigger(Object triggerArg) {
        if (triggerArg == null) {
            return false;
        }
        Object longPress = resolveLongPressTrigger();
        if (longPress != null && triggerArg == longPress) {
            return true;
        }
        if (triggerArg instanceof Enum) {
            String enumName = ((Enum<?>) triggerArg).name();
            if (enumName != null && enumName.contains("LONG_PRESS")) {
                return true;
            }
        }
        String text = triggerArg.toString();
        return text != null && text.contains("LONG_PRESS");
    }

    private static Object resolveLongPressTrigger() {
        Object cached = cachedLongPressTrigger;
        if (longPressTriggerResolved && cached != null) {
            return cached;
        }
        Object resolved = null;
        try {
            resolved = Class.forName("vm2").getField("d").get(null);
        } catch (Throwable ignored) {
        }
        if (resolved != null) {
            cachedLongPressTrigger = resolved;
            longPressTriggerResolved = true;
        }
        return resolved;
    }

    /**
     * Lazy-loaded production adapter implementing {@code kotlin.jvm.functions.Function1} directly
     * with zero {@code java.lang.reflect.Proxy} overhead.
     */
    private static final class KotlinShutterAdapter implements ShutterAdapter {
        static final ShutterAdapter INSTANCE = new KotlinShutterAdapter();

        @Override
        @SuppressWarnings("unchecked")
        public Object wrap(Object rawShutter, boolean isVideoShutter, Object captureUi) {
            if (!(rawShutter instanceof kotlin.jvm.functions.Function1)) {
                return rawShutter;
            }
            return new ShutterFunction1((kotlin.jvm.functions.Function1<Object, Object>) rawShutter,
                    isVideoShutter, captureUi);
        }

        @Override
        public boolean isWrapped(Object candidate) {
            return candidate instanceof ShutterFunction1;
        }

        @Override
        public void updateCaptureUi(Object wrapped, Object captureUi) {
            if (wrapped instanceof ShutterFunction1) {
                ((ShutterFunction1) wrapped).captureUiRef = new WeakReference<>(captureUi);
            }
        }
    }

    private static final class ShutterFunction1 implements kotlin.jvm.functions.Function1<Object, Object> {
        final kotlin.jvm.functions.Function1<Object, Object> delegate;
        final boolean isVideoShutter;
        volatile WeakReference<Object> captureUiRef;

        ShutterFunction1(
                kotlin.jvm.functions.Function1<Object, Object> delegate, boolean isVideoShutter, Object captureUi) {
            this.delegate = delegate;
            this.isVideoShutter = isVideoShutter;
            this.captureUiRef = new WeakReference<>(captureUi);
        }

        @Override
        public Object invoke(Object triggerArg) {
            return handleShutterInvocation(isVideoShutter, captureUiRef.get(),
                    triggerArg, () -> delegate.invoke(triggerArg));
        }
    }

    static Object resolveKotlinUnit() {
        if (kotlinUnitResolved) {
            return cachedKotlinUnit;
        }
        Object resolved = null;
        try {
            Class<?> unitClass = Class.forName("kotlin.Unit");
            for (String fieldName : new String[] {"a", "INSTANCE"}) {
                try {
                    Field f = unitClass.getDeclaredField(fieldName);
                    if (Modifier.isStatic(f.getModifiers()) && unitClass.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        resolved = f.get(null);
                        if (resolved != null) {
                            break;
                        }
                    }
                } catch (NoSuchFieldException ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        cachedKotlinUnit = resolved;
        kotlinUnitResolved = true;
        return resolved;
    }

    private static Activity resolveActiveActivity() {
        Activity tracked = LocketComposeBridge.getTrackedActivity();
        if (LocketUiKit.isActivityAlive(tracked)) {
            return tracked;
        }
        Activity local = hostActivityRef.get();
        return LocketUiKit.isActivityAlive(local) ? local : null;
    }

    // -------------------------------------------------------------------------
    // Activity Lifecycle Cleanup
    // -------------------------------------------------------------------------

    private static void registerLifecycleCallbacks(Activity activity) {
        Application app = activity.getApplication();
        if (app == null) {
            return;
        }
        synchronized (LocketTimer.class) {
            if (lifecycleRegistered) {
                return;
            }
            lifecycleRegistered = true;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity a) {
                if (LocketUiKit.isActivityAlive(a)) {
                    hostActivityRef = new WeakReference<>(a);
                }
            }

            @Override
            public void onActivityPaused(Activity a) {
                if (a != null && a == activeCountdownActivity.get()) {
                    cancelCountdown(a);
                }
            }

            @Override
            public void onActivityStopped(Activity a) {
                if (a != null && a == activeCountdownActivity.get()) {
                    cancelCountdown(a);
                }
            }

            @Override
            public void onActivityDestroyed(Activity a) {
                if (a != null && a == activeCountdownActivity.get()) {
                    cancelCountdown(a);
                }
                if (a != null && a == hostActivityRef.get()) {
                    hostActivityRef.clear();
                }
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {}

            @Override
            public void onActivityStarted(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        });
    }

    // -------------------------------------------------------------------------
    // Viewfinder-Centered Countdown HUD
    // -------------------------------------------------------------------------

    static int computeCountdownCenterY(int decorHeight, int decorLocY, boolean hasPreview,
            int previewTop, int previewBottom) {
        if (hasPreview && previewBottom > previewTop) {
            return (previewTop - decorLocY) + (previewBottom - previewTop) / 2;
        }
        return Math.round(decorHeight * FALLBACK_CENTER_Y_FRACTION);
    }

    static int computeCountdownCenterX(int decorWidth, int decorLocX, boolean hasPreview,
            int previewLeft, int previewRight) {
        if (hasPreview && previewRight > previewLeft) {
            return (previewLeft - decorLocX) + (previewRight - previewLeft) / 2;
        }
        return decorWidth / 2;
    }

    static int computeCenteredLeftX(int decorWidth, int centerX, int viewWidth) {
        return Math.max(0, Math.min(Math.max(0, decorWidth - viewWidth), centerX - viewWidth / 2));
    }

    static float computeCountdownTextSizePx(int secondsLeft, float density, float fontScale) {
        float safeDensity = density > 0f ? density : 1f;
        float baseDp = secondsLeft >= 10 ? 54f : 64f;
        float safeScale = fontScale > 0f ? fontScale : 1.0f;
        float clampedScale = Math.max(1.0f, Math.min(safeScale, MAX_COUNTDOWN_FONT_SCALE));
        return baseDp * safeDensity * clampedScale;
    }

    static int computeDialTopY(int decorHeight, int decorLocY, int centerY, int dialSizePx, boolean hasPreview,
            int previewTop, int previewBottom, int topChromeReservePx, int bottomChromeReservePx,
            int cancelTouchHeightPx, int cancelGapPx) {
        int idealTop = centerY - dialSizePx / 2;
        if (hasPreview && previewBottom > previewTop) {
            int safeBottom = (previewBottom - decorLocY) - bottomChromeReservePx;
            int maxDialTopForCancel = safeBottom - cancelTouchHeightPx - cancelGapPx - dialSizePx;
            int minDialTop = (previewTop - decorLocY) + topChromeReservePx;
            if (idealTop > maxDialTopForCancel && maxDialTopForCancel >= minDialTop) {
                idealTop = maxDialTopForCancel;
            }
        }
        return Math.max(0, Math.min(Math.max(0, decorHeight - dialSizePx), idealTop));
    }

    static int computeCancelPillTopY(int decorHeight, int dialBottomY, int touchHeightPx,
            int bottomInsetPx, int minGapPx) {
        // Anchor directly below the countdown dial so the pill sits in the open lower-middle
        // viewfinder space, well above Locket's bottom-center Photo/Video mode switcher.
        int desiredTop = dialBottomY + minGapPx;
        int maxTop = Math.max(0, decorHeight - touchHeightPx - bottomInsetPx);
        return Math.max(0, Math.min(maxTop, desiredTop));
    }

    static long computeNextTickDelayMs(long remainingMs) {
        if (remainingMs <= 0L) {
            return 0L;
        }
        long mod = remainingMs % 1000L;
        long toNextBoundary = mod == 0L ? 1000L : mod;
        return Math.min(remainingMs, toNextBoundary);
    }

    static void startCountdown(Activity activity, Runnable onComplete) {
        if (onComplete == null || !LocketUiKit.isActivityAlive(activity) || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof FrameLayout)) {
            return;
        }
        if (!SESSION.start()) {
            return;
        }
        final int seconds = Math.max(1, LocketSettings.TIMER_SECONDS.get());
        final long totalMs = seconds * 1000L;
        final FrameLayout decor = (FrameLayout) decorView;
        final float density = activity.getResources().getDisplayMetrics().density;
        final float fontScale = activity.getResources().getConfiguration().fontScale;
        final boolean animationsEnabled = LocketUiKit.areAnimationsEnabled();

        Rect preview = LocketCameraControls.findPreviewRect(decor, null);
        boolean hasPreview = preview != null && !preview.isEmpty();
        int previewLeft = hasPreview ? preview.left : 0;
        int previewTop = hasPreview ? preview.top : 0;
        int previewRight = hasPreview ? preview.right : 0;
        int previewBottom = hasPreview ? preview.bottom : 0;
        decor.getLocationInWindow(SCRATCH_LOCATION);
        int decorW = Math.max(1, decor.getWidth());
        int decorH = Math.max(1, decor.getHeight());
        int centerX = computeCountdownCenterX(decorW, SCRATCH_LOCATION[0], hasPreview, previewLeft, previewRight);
        int centerY = computeCountdownCenterY(decorH, SCRATCH_LOCATION[1], hasPreview, previewTop, previewBottom);

        CountdownOverlayLayout overlay = new CountdownOverlayLayout(activity, () -> cancelCountdown(activity));
        overlay.setTag(COUNTDOWN_TAG);
        overlay.setBackgroundColor(COLOR_SCRIM);
        overlay.setClickable(true);
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        overlay.setContentDescription(LocketStrings.t("locket.self_timer_countdown_active_tap_anywhere_or_press_back_to_cancel"));
        overlay.setOnClickListener(v -> cancelCountdown(activity));

        int dialSizePx = LocketUiKit.dp(density, DIAL_SIZE_DP);
        FrameLayout dialContainer = new FrameLayout(activity);
        CountdownRingView ringView = new CountdownRingView(activity, density);
        dialContainer.addView(ringView,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView display = new TextView(activity);
        display.setTextSize(TypedValue.COMPLEX_UNIT_PX, computeCountdownTextSizePx(seconds, density, fontScale));
        display.setTypeface(LocketFonts.brandBold(activity));
        display.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        display.setGravity(Gravity.CENTER);
        display.setShadowLayer(LocketUiKit.dp(density, 10), 0f, LocketUiKit.dp(density, 3), 0x99000000);
        display.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        dialContainer.addView(
                display,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        int touchPx = LocketUiKit.dp(density, LocketUiKit.TOUCH_TARGET_DP);
        int cancelGapPx = LocketUiKit.dp(density, CANCEL_GAP_DP);
        int topChromeReservePx = LocketUiKit.dp(density, VIEWFINDER_TOP_CHROME_DP);
        int bottomChromeReservePx = LocketUiKit.dp(density, VIEWFINDER_BOTTOM_CHROME_DP);

        int dialLeft = computeCenteredLeftX(decorW, centerX, dialSizePx);
        int dialTop = computeDialTopY(decorH, SCRATCH_LOCATION[1], centerY, dialSizePx, hasPreview, previewTop,
                previewBottom, topChromeReservePx, bottomChromeReservePx, touchPx, cancelGapPx);
        FrameLayout.LayoutParams dialLp =
                new FrameLayout.LayoutParams(dialSizePx, dialSizePx, Gravity.LEFT | Gravity.TOP);
        dialLp.leftMargin = dialLeft;
        dialLp.topMargin = dialTop;
        overlay.addView(dialContainer, dialLp);

        LinearLayout cancelPill = createCancelPill(activity, density, touchPx);
        cancelPill.setOnClickListener(v -> cancelCountdown(activity));
        cancelPill.measure(View.MeasureSpec.makeMeasureSpec(decorW, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(touchPx, View.MeasureSpec.EXACTLY));
        int cancelWidth = Math.max(touchPx, cancelPill.getMeasuredWidth());

        int cancelBottomInset = LocketUiKit.dp(density, CANCEL_BOTTOM_INSET_DP);
        int cancelTop = computeCancelPillTopY(decorH, dialTop + dialSizePx, touchPx, cancelBottomInset, cancelGapPx);
        FrameLayout.LayoutParams cancelLp =
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, touchPx, Gravity.LEFT | Gravity.TOP);
        cancelLp.leftMargin = computeCenteredLeftX(decorW, centerX, cancelWidth);
        cancelLp.topMargin = cancelTop;
        overlay.addView(cancelPill, cancelLp);

        overlay.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.requestFocus();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (SESSION.isRunning() && activeCountdownOverlay.get() == v) {
                    cancelCountdown(activity);
                }
            }
        });

        activeCountdownActivity = new WeakReference<>(activity);
        activeCountdownOverlay = new WeakReference<>(overlay);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            overlay.setBackUnregister(PredictiveBackCompat.register(activity, () -> cancelCountdown(activity)));
        }
        decor.addView(overlay,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.requestFocus();

        // Hide bottom-start Compose badge while countdown HUD is active.
        LocketComposeBridge.notifyCameraChanged();

        if (animationsEnabled) {
            ValueAnimator ringAnim = ValueAnimator.ofFloat(1f, 0f);
            ringAnim.setDuration(totalMs);
            ringAnim.setInterpolator(new LinearInterpolator());
            ringAnim.addUpdateListener(anim -> ringView.setProgress((Float) anim.getAnimatedValue()));
            activeRingAnimator = new WeakReference<>(ringAnim);
            ringAnim.start();
        } else {
            ringView.setProgress(1f);
        }

        final long deadline = SystemClock.uptimeMillis() + totalMs;
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!SESSION.isRunning() || activeTickRunnable != this) {
                    return;
                }
                if (!LocketUiKit.isActivityAlive(activity) || !overlay.isAttachedToWindow()) {
                    cancelCountdown(activity);
                    return;
                }
                long remaining = deadline - SystemClock.uptimeMillis();
                if (remaining <= 0L) {
                    activeTickRunnable = null;
                    cancelRingAnimator();
                    SESSION.complete();
                    removeOverlay(overlay);
                    activeCountdownActivity.clear();
                    activeCountdownOverlay.clear();
                    LocketComposeBridge.notifyCameraChanged();
                    if (LocketSettings.CAMERA_TIMER_ENABLED.isActive()) {
                        onComplete.run();
                    }
                    return;
                }
                int secsLeft = (int) ((remaining + 999L) / 1000L);
                if (SESSION.shouldUpdateDisplayedSeconds(secsLeft)) {
                    display.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                            computeCountdownTextSizePx(secsLeft, density, fontScale));
                    display.setText(String.valueOf(secsLeft));
                    display.setContentDescription(secsLeft == 1
                            ? LocketStrings.t("locket.cd_one_second")
                            : LocketStrings.t("locket.cd_d_seconds", secsLeft));
                    performSafeHaptic(overlay, HapticFeedbackConstants.CLOCK_TICK);
                    if (animationsEnabled) {
                        display.animate().cancel();
                        display.setScaleX(1.12f);
                        display.setScaleY(1.12f);
                        display.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(TICK_PULSE_MS)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    } else {
                        ringView.setProgress(Math.max(0f, Math.min(1f, (float) secsLeft / seconds)));
                    }
                }
                long delay = Math.max(16L, computeNextTickDelayMs(remaining));
                MainHandlerHolder.INSTANCE.postDelayed(this, delay);
            }
        };
        activeTickRunnable = tick;
        tick.run();
    }

    private static LinearLayout createCancelPill(Activity activity, float density, int touchPx) {
        int vInset = Math.max(0, (touchPx - LocketUiKit.dp(density, CANCEL_PILL_HEIGHT_DP)) / 2);
        int radius = LocketUiKit.dp(density, CANCEL_PILL_HEIGHT_DP * 0.5f);
        int strokePx = Math.max(1, LocketUiKit.dp(density, 1));

        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setMinimumWidth(touchPx);
        pill.setMinimumHeight(touchPx);
        pill.setContentDescription(LocketStrings.t("locket.cancel_self_timer_countdown"));
        LocketUiKit.setButtonRole(pill);

        GradientDrawable shape = LocketUiKit.roundedRect(COLOR_CANCEL_BG, radius, strokePx, COLOR_CANCEL_STROKE);
        Drawable insetShape = new InsetDrawable(shape, 0, vInset, 0, vInset);
        Drawable mask = new InsetDrawable(LocketUiKit.roundedRect(0xFFFFFFFF, radius), 0, vInset, 0, vInset);
        pill.setBackground(new RippleDrawable(ColorStateList.valueOf(LocketUiKit.COLOR_RIPPLE), insetShape, mask));
        pill.setPaddingRelative(LocketUiKit.dp(density, 16), vInset, LocketUiKit.dp(density, 16), vInset);

        int iconSize = LocketUiKit.dp(density, 14);
        ImageView closeIcon = new ImageView(activity);
        closeIcon.setImageDrawable(LocketUiKit.closeDrawable(activity, LocketUiKit.COLOR_TEXT_PRIMARY, iconSize));
        closeIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(iconSize, iconSize);
        iconLp.setMarginEnd(LocketUiKit.dp(density, 6));
        pill.addView(closeIcon, iconLp);

        TextView label = new TextView(activity);
        label.setText(LocketStrings.t("locket.cancel"));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        label.setTypeface(LocketFonts.brandSemiBold(activity));
        label.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        label.setSingleLine(true);
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        pill.addView(
                label,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return pill;
    }

    static void cancelCountdown(Activity activity) {
        Runnable pending = activeTickRunnable;
        activeTickRunnable = null;
        if (pending != null) {
            MainHandlerHolder.INSTANCE.removeCallbacks(pending);
        }
        cancelRingAnimator();
        boolean wasRunning = SESSION.cancel();
        View overlay = activeCountdownOverlay.get();
        activeCountdownOverlay.clear();
        activeCountdownActivity.clear();
        removeOverlay(overlay);
        if (activity != null && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup) {
                View stray = decor.findViewWithTag(COUNTDOWN_TAG);
                removeOverlay(stray);
            }
        }
        LocketComposeBridge.notifyCameraChanged();
        if (wasRunning) {
            LocketLogger.d(TAG, "Countdown cancelled");
        }
    }

    private static void cancelRingAnimator() {
        ValueAnimator anim = activeRingAnimator.get();
        activeRingAnimator.clear();
        if (anim != null) {
            try {
                anim.cancel();
            } catch (RuntimeException ignored) {
            }
        }
    }

    private static void removeOverlay(View overlay) {
        if (overlay instanceof CountdownOverlayLayout) {
            ((CountdownOverlayLayout) overlay).unregisterBack();
        }
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private static void performSafeHaptic(View view, int feedbackConstant) {
        if (view == null || LocketSettings.DISABLE_HAPTICS.isActive()) {
            return;
        }
        try {
            view.performHapticFeedback(feedbackConstant);
        } catch (RuntimeException ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Custom Views & Predictive Back Support
    // -------------------------------------------------------------------------

    private static final class CountdownOverlayLayout extends FrameLayout {
        private final Runnable onBackCancel;
        private Runnable backUnregister;

        CountdownOverlayLayout(Context context, Runnable onBackCancel) {
            super(context);
            this.onBackCancel = onBackCancel;
        }

        void setBackUnregister(Runnable unregister) {
            this.backUnregister = unregister;
        }

        void unregisterBack() {
            Runnable action = backUnregister;
            backUnregister = null;
            if (action != null) {
                action.run();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            unregisterBack();
            super.onDetachedFromWindow();
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                if (event.getAction() == KeyEvent.ACTION_UP && onBackCancel != null) {
                    onBackCancel.run();
                }
                return true;
            }
            return super.dispatchKeyEvent(event);
        }
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private static final class PredictiveBackCompat {
        static Runnable register(Activity activity, Runnable onBack) {
            if (activity == null || onBack == null) {
                return null;
            }
            try {
                OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
                if (dispatcher == null) {
                    return null;
                }
                OnBackInvokedCallback callback = onBack::run;
                dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
                final WeakReference<OnBackInvokedDispatcher> dispatcherRef = new WeakReference<>(dispatcher);
                final AtomicBoolean unregistered = new AtomicBoolean(false);
                return () -> {
                    if (unregistered.compareAndSet(false, true)) {
                        OnBackInvokedDispatcher d = dispatcherRef.get();
                        if (d != null) {
                            try {
                                d.unregisterOnBackInvokedCallback(callback);
                            } catch (RuntimeException ignored) {
                            }
                        }
                    }
                };
            } catch (Throwable ignored) {
                return null;
            }
        }
    }

    private static final class CountdownRingView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF arcBounds = new RectF();
        private final float ringDiameterPx;
        private float progress = 1f;

        CountdownRingView(Context context, float density) {
            super(context);
            float strokePx = Math.max(2f, RING_STROKE_DP * density);
            ringDiameterPx = RING_DIAMETER_DP * density;

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeWidth(strokePx);
            trackPaint.setColor(COLOR_RING_TRACK);

            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);
            arcPaint.setStrokeWidth(strokePx);
            arcPaint.setColor(COLOR_RING_ARC);
        }

        void setProgress(float fraction) {
            float clamped = Math.max(0f, Math.min(1f, fraction));
            if (Math.abs(clamped - progress) > 0.001f) {
                progress = clamped;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            float r = Math.min(ringDiameterPx, Math.min(getWidth(), getHeight()) - arcPaint.getStrokeWidth()) * 0.5f;
            if (r <= 0f) {
                return;
            }
            arcBounds.set(cx - r, cy - r, cx + r, cy + r);
            canvas.drawCircle(cx, cy, r, trackPaint);
            if (progress > 0f) {
                canvas.drawArc(arcBounds, -90f, 360f * progress, false, arcPaint);
            }
        }
    }
}
