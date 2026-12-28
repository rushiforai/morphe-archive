package me.toidicakhia.extension.locket.camera;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Right-hand rail overlay for cover screens, mirroring the Split
 * Studio layout: media preview on the left, a vertical button rail
 * beside it.
 *
 * <p>Camera mode shows gallery / shutter / flip, invoking the stock
 * callbacks captured from the capture row (`cl2.a`) and the
 * right-controls button (`oj2`). Compose mode (detected from the
 * captured flags on `gl2`) swaps the same three slots to
 * close / send / captions: close dispatches back, captions invokes
 * the stock captions callback, and send invokes the captured stock
 * send reactor (`ig` kind 4), which runs the full stock send
 * sequence and enqueues the upload. Shown only on short cover
 * viewports.
 *
 * <p>Opaque strips hide the pieces the stock Compose layout still
 * draws on cover: the footer column beside the preview (duplicated
 * flash / send / captions / close controls) and the corner below it
 * (the History up/down arrows). The three header buttons
 * (Rollcall / Friends / Profile) stay visible above the preview. The
 * strips are added before the rail container so the rail buttons stay
 * above them and remain tappable. The shutter size follows the
 * upstream Split Studio formula so it grows with the viewfinder
 * instead of staying at the 56dp floor.
 */
@SuppressWarnings("unused")
public final class LocketCoverRail {
    private static final String TAG = "LocketCoverRail";
    private static final String CONTAINER_TAG = "locket_cover_rail";
    private static final float TOUCH_TARGET_DP = 48f;
    private static final long POSITION_POLL_MS = 80L;
    private static final long IDLE_POLL_MS = 500L;
    private static final int FIND_BY_CLASS_BUDGET = 300;
    private static final java.util.concurrent.ConcurrentHashMap<
                    Class<?>, java.util.concurrent.ConcurrentHashMap<String, java.lang.reflect.Field>>
            GL2_FIELD_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Set<String> MISSING_GL2_FIELDS = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static volatile boolean gl2ReadySeen;
    private static int lastPreviewTopPx;

    private static final int PICKER_REQUEST_CODE = 0xC0DE;

    private static volatile Object galleryFunctionA;
    private static volatile Object galleryFunctionB;
    private static volatile Object pickFunctionA;
    private static volatile Object pickFunctionB;
    private static volatile Object videoFunction2;
    private static volatile Object flipFunction;
    private static volatile Object captionsFunction;
    private static volatile Object sendSlot;
    private static volatile Object cameraState;
    private static volatile Object pickDispatcher;
    private static volatile Object previewFunctionA;
    private static volatile Object previewFunctionB;
    private static volatile Object previewFunctionC;
    private static volatile WeakReference<Activity> pickerActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<ViewGroup> trackedDecorRef = new WeakReference<>(null);
    private static volatile WeakReference<RailViews> trackedViewsRef = new WeakReference<>(null);
    private static volatile WeakReference<View> trackedCornerStripRef = new WeakReference<>(null);
    private static volatile WeakReference<View> trackedBottomRightStripRef = new WeakReference<>(null);
    private static boolean callbacksRegistered;
    private static volatile boolean pollerPaused;
    private static final Runnable POLL_RUNNABLE = LocketCoverRail::pollTracked;
    private static final ExecutorService THUMBNAIL_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "locket-cover-thumb");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicBoolean thumbnailRefreshInFlight = new AtomicBoolean(false);
    private static final android.animation.ArgbEvaluator ARGB_EVALUATOR = new android.animation.ArgbEvaluator();

    private static Activity livePickerActivity() {
        Activity activity = pickerActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        return activity;
    }

    private static View liveDecorView() {
        Activity activity = livePickerActivity();
        if (activity == null || activity.getWindow() == null) {
            return null;
        }
        return activity.getWindow().getDecorView();
    }

    private LocketCoverRail() {}

    /**
     * Called from the capture row entry with its stock callbacks.
     */
    public static void captureShutterRow(float size, Object gl2, Object function1, Object function0A, Object vf2,
            Object function1B, Object function2, Object function0B, Object composer, int flags) {
        galleryFunctionA = function0A;
        galleryFunctionB = function0B;
        pickFunctionA = function1;
        pickFunctionB = function1B;
        videoFunction2 = function2;
        cameraState = gl2;
    }

    /**
     * Called from the preview-side controls construction.
     */
    public static void capturePreviewRow(Object thiz, boolean visible, Object gl2, Object vvc, Object function0A,
            Object function0B, boolean flag, Object list, Object function0C, Object n09) {
        previewFunctionA = function0A;
        previewFunctionB = function0B;
        previewFunctionC = function0C;
        cameraState = gl2;
    }

    /**
     * Called from the picker result dispatcher entry and constructors.
     */
    public static void captureDispatcher(Object dispatcher) {
        if (dispatcher == null) {
            return;
        }
        try {
            java.lang.reflect.Field modeField = dispatcher.getClass().getField("a");
            Object mode = modeField.get(dispatcher);
            if (mode instanceof Number && ((Number) mode).byteValue() == 6) {
                pickDispatcher = dispatcher;
            }
        } catch (ReflectiveOperationException ignored) {
            // Not a mode-tagged dispatcher instance.
        }
    }

    // Stock send callbacks captured for the cover rail Send button:
    // the send reactor (`ig` kind 4) is the primary path; the send
    // action (`sy6` kind 22) plus the prepared-media holder are the
    // fallback. `sendFunctionW` is a side-effect-free footer getter
    // passed as the send action's (null-checked) callback argument.
    private static volatile Object sendSy6;
    private static volatile Object s79Holder;
    private static volatile Object sendReactor;
    private static volatile Object sendFunctionW;
    private static volatile boolean selectedVideoMode;
    private static volatile boolean railRecording;
    private static volatile WeakReference<ModePillView> modePillViewRef = new WeakReference<>(null);
    private static volatile WeakReference<RailViews.SendButtonView> sendButtonViewRef = new WeakReference<>(null);
    private static volatile WeakReference<ImageView> galleryButtonRef = new WeakReference<>(null);

    /**
     * Called from the send-action lambda construction (`sy6` kind 22).
     */
    public static void captureSy6(Object thiz, Object arg1, Object arg2, Object arg3, Object arg4, byte kind) {
        if (kind == 22 && thiz != null && arg1 != null && "fh6".equals(arg1.getClass().getSimpleName())) {
            sendSy6 = thiz;
        }
    }

    /**
     * Called from the send reactor lambda construction (`ig` kind 4).
     */
    public static void captureSendReactor(Object thiz, Object arg1, Object arg2, Object arg3, Object arg4,
            Object arg5, byte kind) {
        if (kind == LocketQuickSnap.SEND_KIND && thiz != null) {
            sendReactor = thiz;
        }
    }

    private static volatile Object videoModeEffect;

    /**
     * Called from the video-mode sync effect construction (`yh2`).
     */
    public static void captureVideoModeEffect(Object thiz, boolean a, boolean b, Object gl2, Object ql2, boolean e,
            Object i92, Object holderI, Object holderV, Object holderW, Object scope, Object i50) {
        videoModeEffect = thiz;
    }

    private static Object yh2Field(String name) {
        Object yh2 = videoModeEffect;
        if (yh2 == null) {
            return null;
        }
        try {
            java.lang.reflect.Field field = yh2.getClass().getField(name);
            field.setAccessible(true);
            return field.get(yh2);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /**
     * Sets the stock video-mode holders on the captured sync effect
     * (`yh2`): the mode holder `w` to VIDEO/PHOTO and the boolean
     * gate `i` accordingly. The gate makes the stock effect skip
     * its mode sync while a rail recording is in progress (it
     * otherwise reverts the capture mode to PHOTO within ~500ms,
     * detaching the video session before recording can start).
     */
    private static void setVideoModeHolder(boolean video) {
        Object holder = yh2Field("w");
        if (holder != null) {
            try {
                Class<?> modeClass = Class.forName("c42");
                Object mode = modeClass.getField(video ? "b" : "a").get(null);
                holder.getClass().getMethod("setValue", Object.class).invoke(holder, mode);
            } catch (Throwable e) {
                LocketLogger.w(TAG, "stock mode holder set failed", e);
            }
        }
        Object gate = yh2Field("i");
        if (gate != null) {
            try {
                gate.getClass().getMethod("setValue", Object.class).invoke(gate, Boolean.valueOf(video));
            } catch (Throwable e) {
                LocketLogger.w(TAG, "stock mode gate set failed", e);
            }
        }
    }

    /**
     * Photo/Video switch: records the selection, updates the pill,
     * and switches the capture mode through the stock mode holders
     * plus `i92.d1` (with the direct field fallback if the switch
     * refused, mirroring the long-press flow).
     */
    private static void setSelectedVideoMode(boolean video) {
        if (railRecording) {
            return;
        }
        selectedVideoMode = video;
        ModePillView pill = modePillViewRef.get();
        if (pill != null) {
            pill.setVideoSelected(video);
        }
        setVideoModeHolder(video);
        setCaptureModeViaD1(video);
        View decor = liveDecorView();
        if (decor != null) {
            final Activity scheduledActivity = livePickerActivity();
            decor.postDelayed(
                    () -> {
                        if (scheduledActivity != pickerActivityRef.get()
                                || !canRunDelayedRailAction(scheduledActivity)) {
                            return;
                        }
                        if (selectedVideoMode == video && isVideoMode() != video) {
                            mutateModeField(video);
                        }
                    },
                    900);
        }
    }

    /**
     * Tap-started recording in VIDEO mode (starter with SOFTWARE_TAP).
     */
    private static boolean invokeShutterToggleStart() {
        return invokeShutterToggleStart(null);
    }

    private static boolean invokeShutterToggleStart(Runnable onDeferredStart) {
        if (railRecording) {
            return false;
        }
        Object trigger = shutterTrigger();
        if (trigger == null || pickFunctionB == null) {
            return false;
        }
        if (LocketTimer.interceptShutterAction(livePickerActivity(), true, () -> {
            if (startShutterToggleRecordingNow() && onDeferredStart != null) {
                onDeferredStart.run();
            }
        })) {
            return false;
        }
        return startShutterToggleRecordingNow();
    }

    private static boolean startShutterToggleRecordingNow() {
        Object trigger = shutterTrigger();
        if (trigger == null || pickFunctionB == null) {
            return false;
        }
        videoWanted = true;
        railRecording = true;
        setVideoModeHolder(true);
        // The starter duration also becomes the recorder duration
        // limit, so tap-recorded clips use the configured maximum
        // instead of the 1s long-press gate value.
        nudgeVideoGates(Math.min(LocketSettings.effectiveRecordingDurationMs(10_000L), 9999L));
        if (isVideoMode()) {
            boolean ok = invokeFunction1(pickFunctionB, trigger, "videoToggleStart");
            if (!ok) {
                videoWanted = false;
                railRecording = false;
                return false;
            }
            return true;
        }
        setCaptureModeViaD1(true);
        View decor = liveDecorView();
        if (decor != null) {
            final Activity scheduledActivity = livePickerActivity();
            decor.postDelayed(
                    () -> {
                        if (scheduledActivity != pickerActivityRef.get()
                                || !canRunDelayedRailAction(scheduledActivity)) {
                            return;
                        }
                        if (videoWanted) {
                            if (!isVideoMode()) {
                                mutateModeField(true);
                            }
                            nudgeVideoGates(Math.min(LocketSettings.effectiveRecordingDurationMs(10_000L), 9999L));
                            invokeFunction1(pickFunctionB, trigger, "videoToggleStart");
                        }
                    },
                    900);
        } else {
            boolean ok = invokeFunction1(pickFunctionB, trigger, "videoToggleStart");
            if (!ok) {
                videoWanted = false;
                railRecording = false;
                return false;
            }
        }
        return true;
    }

    /**
     * Tap-stopped recording in VIDEO mode; selection stays VIDEO.
     */
    private static void invokeShutterToggleStop() {
        videoWanted = false;
        railRecording = false;
        Object trigger = shutterTrigger();
        if (trigger != null) {
            invokeFunction1(pickFunctionB, trigger, "videoToggleStop");
        }
    }

    /**
     * Called from the prepared-media read (`oq7.i` argument).
     */
    public static void captureS79Holder(Object holder) {
        if (holder != null) {
            s79Holder = holder;
        }
    }

    private static Object liveS79() {
        Object holder = s79Holder;
        if (holder == null) {
            return null;
        }
        try {
            Object value = holder.getClass().getMethod("getValue").invoke(holder);
            if (value != null && "sb9".equals(value.getClass().getSimpleName())) {
                return value;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Called from the capture footer construction.
     */
    public static void captureSendCandidates(Object thiz, boolean a, boolean b, Object gl2, Object slot,
            Object modifier, boolean flag, Object yme, Object functionV, Object functionW, Object functionX) {
        sendSlot = slot;
        cameraState = gl2;
        sendFunctionW = functionW;
    }

    /**
     * Called from the right-controls button construction.
     */
    public static void captureFlipRow(Object thiz, boolean visible, Object captionsFunctionValue,
            Object flipFunctionValue, Object gl2, boolean flag, Object vvc, Object i50A, Object i50B) {
        captionsFunction = captionsFunctionValue;
        flipFunction = flipFunctionValue;
    }

    /**
     * Installs the rail overlay. Called from MainActivity.onCreate.
     * On non-cover screens this records the host Activity and lifecycle hooks
     * without inflating views or scheduling the 80 ms poller; if the device
     * folds into cover mode mid-session, {@link #onCoverLayoutChanged(Activity)}
     * lazily attaches and starts the rail.
     */
    public static void install(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || activity.getWindow() == null) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        registerLifecycleCallbacks(activity);
        Activity prevActivity = pickerActivityRef.get();
        if (prevActivity != activity) {
            if (prevActivity != null) {
                clearActivityRefs(prevActivity, trackedViewsRef.get());
            } else {
                ViewGroup prevDecor = trackedDecorRef.get();
                if (prevDecor != null) {
                    prevDecor.removeCallbacks(POLL_RUNNABLE);
                }
                detachFromParent(trackedCornerStripRef.get());
                detachFromParent(trackedBottomRightStripRef.get());
                RailViews prevViews = trackedViewsRef.get();
                if (prevViews != null) {
                    detachFromParent(prevViews.container);
                }
                trackedViewsRef = new WeakReference<>(null);
                trackedCornerStripRef = new WeakReference<>(null);
                trackedBottomRightStripRef = new WeakReference<>(null);
                gl2ReadySeen = false;
            }
            pickerActivityRef = new WeakReference<>(activity);
            trackedDecorRef = new WeakReference<>(decor);
            pollerPaused = false;
        } else {
            trackedDecorRef = new WeakReference<>(decor);
        }
        if (!LocketCompactPreviewScale.isCoverLayout()) {
            return;
        }
        decor.post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (!LocketCompactPreviewScale.isCoverLayout()) {
                return;
            }
            if (decor.findViewWithTag(CONTAINER_TAG) != null) {
                if (!pollerPaused) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                    decor.post(POLL_RUNNABLE);
                }
                return;
            }
            pickerActivityRef = new WeakReference<>(activity);
            trackedDecorRef = new WeakReference<>(decor);
            appliedPickedUri = null;
            lastThumbnailId = 0L;
            lastThumbnailAtMs = 0L;
            RailViews views = new RailViews(activity);
            // Opaque strip over the bottom-right corner: stock
            // footer buttons (flash in camera, captions/close in
            // compose) overflow the end-aligned footer column and
            // peek out below the rail, duplicating rail controls.
            View cornerStrip = new View(activity);
            cornerStrip.setTag("locket_cover_bottom_right_strip");
            cornerStrip.setBackgroundColor(android.graphics.Color.BLACK);
            cornerStrip.setClickable(true);
            cornerStrip.setVisibility(View.GONE);
            decor.addView(
                    cornerStrip,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            // Opaque strip over the bottom-right corner below the rail:
            // the stock History up/down arrows sit there on cover
            // screens and would otherwise float beside the History
            // label. The History label itself is centred and stays
            // clear of this corner.
            View bottomRightStrip = new View(activity);
            bottomRightStrip.setTag("locket_cover_bottom_right_strip2");
            bottomRightStrip.setBackgroundColor(android.graphics.Color.BLACK);
            bottomRightStrip.setClickable(true);
            bottomRightStrip.setVisibility(View.GONE);
            decor.addView(
                    bottomRightStrip,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            // Rail container last so its buttons draw (and receive
            // touches) above the masking strips. The strips have an
            // opaque black background; the transparent rail container
            // on top must not block touches outside its buttons.
            decor.addView(
                    views.container,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            trackedViewsRef = new WeakReference<>(views);
            trackedCornerStripRef = new WeakReference<>(cornerStrip);
            trackedBottomRightStripRef = new WeakReference<>(bottomRightStrip);
            poll(activity, decor, views, cornerStrip, bottomRightStrip);
        });
    }

    /**
     * Notifies the cover rail that {@link LocketCompactPreviewScale#isCoverLayout()} changed
     * (e.g. Z Flip fold/unfold mid-session without recreating {@code MainActivity}).
     * Lazily attaches/starts polling when entering cover layout and hides/stops polling
     * when leaving it.
     */
    public static void onCoverLayoutChanged(Activity activity) {
        Activity target = activity != null ? activity : livePickerActivity();
        if (target == null || target.isFinishing() || target.isDestroyed() || target.getWindow() == null) {
            return;
        }
        View decorView = target.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) {
            return;
        }
        ViewGroup decor = (ViewGroup) decorView;
        if (LocketCompactPreviewScale.isCoverLayout()) {
            RailViews views = trackedViewsRef.get();
            View cornerStrip = trackedCornerStripRef.get();
            View bottomRightStrip = trackedBottomRightStripRef.get();
            if (pickerActivityRef.get() == target
                    && views != null
                    && cornerStrip != null
                    && bottomRightStrip != null
                    && decor.findViewWithTag(CONTAINER_TAG) != null) {
                trackedDecorRef = new WeakReference<>(decor);
                if (!pollerPaused) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                    decor.post(POLL_RUNNABLE);
                }
            } else {
                install(target);
            }
        } else {
            decor.removeCallbacks(POLL_RUNNABLE);
            ViewGroup trackedDecor = trackedDecorRef.get();
            if (trackedDecor != null && trackedDecor != decor) {
                trackedDecor.removeCallbacks(POLL_RUNNABLE);
            }
            decor.post(() -> {
                if (LocketCompactPreviewScale.isCoverLayout()) {
                    return;
                }
                hideRailViews(trackedViewsRef.get(), trackedCornerStripRef.get(), trackedBottomRightStripRef.get());
            });
        }
    }

    private static void hideRailViews(RailViews views, View cornerStrip, View bottomRightStrip) {
        if (cornerStrip != null && cornerStrip.getVisibility() != View.GONE) {
            cornerStrip.setVisibility(View.GONE);
        }
        if (bottomRightStrip != null && bottomRightStrip.getVisibility() != View.GONE) {
            bottomRightStrip.setVisibility(View.GONE);
        }
        if (views != null) {
            views.shutterButton.cancelAnimators();
            views.sendButton.resetToSend();
            if (views.container.getVisibility() != View.GONE) {
                views.container.setVisibility(View.GONE);
            }
        }
    }

    private static void registerLifecycleCallbacks(Activity activity) {
        Application application = activity.getApplication();
        if (application == null) {
            return;
        }
        synchronized (LocketCoverRail.class) {
            if (callbacksRegistered) {
                return;
            }
            callbacksRegistered = true;
        }
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity resumed) {
                if (resumed == null || resumed != pickerActivityRef.get()) {
                    return;
                }
                pollerPaused = false;
                if (!LocketCompactPreviewScale.isCoverLayout()) {
                    return;
                }
                ViewGroup decor = trackedDecorRef.get();
                RailViews views = trackedViewsRef.get();
                if (decor != null
                        && views != null
                        && trackedCornerStripRef.get() != null
                        && trackedBottomRightStripRef.get() != null
                        && decor.findViewWithTag(CONTAINER_TAG) != null) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                    decor.post(POLL_RUNNABLE);
                } else {
                    install(resumed);
                }
            }

            @Override
            public void onActivityPaused(Activity paused) {
                if (paused == null || paused != pickerActivityRef.get()) {
                    return;
                }
                pollerPaused = true;
                ViewGroup decor = trackedDecorRef.get();
                if (decor != null) {
                    decor.removeCallbacks(POLL_RUNNABLE);
                }
                RailViews views = trackedViewsRef.get();
                if (views != null) {
                    views.shutterButton.cancelAnimators();
                }
            }

            @Override
            public void onActivityDestroyed(Activity destroyed) {
                if (destroyed == null || destroyed != pickerActivityRef.get()) {
                    return;
                }
                pollerPaused = true;
                clearActivityRefs(destroyed, trackedViewsRef.get());
            }

            @Override
            public void onActivityCreated(Activity a, Bundle b) {}

            @Override
            public void onActivityStarted(Activity a) {}

            @Override
            public void onActivityStopped(Activity a) {}

            @Override
            public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        });
    }

    private static void pollTracked() {
        if (pollerPaused) {
            return;
        }
        Activity activity = pickerActivityRef.get();
        ViewGroup decor = trackedDecorRef.get();
        RailViews views = trackedViewsRef.get();
        View cornerStrip = trackedCornerStripRef.get();
        View bottomRightStrip = trackedBottomRightStripRef.get();
        if (activity == null || decor == null || views == null || cornerStrip == null || bottomRightStrip == null) {
            return;
        }
        poll(activity, decor, views, cornerStrip, bottomRightStrip);
    }

    private static final class RailViews {
        final FrameLayout container;
        final ImageView galleryButton;
        final ShutterView shutterButton;
        final ImageView flipButton;
        final TextView closeButton;
        final SendButtonView sendButton;
        final ImageView captionsButton;
        final ModePillView modePill;

        RailViews(Context context) {
            float density = context.getResources().getDisplayMetrics().density;
            container = new FrameLayout(context);
            container.setTag(CONTAINER_TAG);
            container.setVisibility(View.GONE);
            container.setClickable(false);
            container.setFocusable(false);

            galleryButton = galleryButton(context, density);
            galleryButtonRef = new WeakReference<>(galleryButton);
            galleryButton.setContentDescription(LocketStrings.t("locket.gallery"));
            galleryButton.setOnClickListener(ignored -> invokeGallery());
            flipButton = flipButton(context, density);
            int nativeFlip =
                    context.getResources().getIdentifier("ic_camera_flip", "drawable", context.getPackageName());
            if (nativeFlip != 0) {
                flipButton.setImageResource(nativeFlip);
            }
            flipButton.setContentDescription(LocketStrings.t("locket.flip_camera"));
            flipButton.setOnClickListener(ignored -> invokeFunction0(flipFunction, "flip"));
            shutterButton = new ShutterView(context);
            shutterButton.setContentDescription(LocketStrings.t("locket.take_photo"));
            closeButton = textButton(context, "\u2715", 22f);
            closeButton.setContentDescription(LocketStrings.t("locket.close"));
            closeButton.setOnClickListener(ignored -> dispatchBack(context));
            sendButton = new SendButtonView(context);
            sendButtonViewRef = new WeakReference<>(sendButton);
            sendButton.setOnClickListener(ignored -> invokeSend());
            captionsButton = captionsButton(context);
            captionsButton.setContentDescription(LocketStrings.t("locket.captions"));
            captionsButton.setOnClickListener(ignored -> invokeFunction0(captionsFunction, "captions"));

            int target = Math.round(TOUCH_TARGET_DP * density);
            container.addView(galleryButton, new FrameLayout.LayoutParams(target, target));
            container.addView(shutterButton, new FrameLayout.LayoutParams(target, target));
            container.addView(flipButton, new FrameLayout.LayoutParams(target, target));
            container.addView(closeButton, new FrameLayout.LayoutParams(target, target));
            container.addView(sendButton, new FrameLayout.LayoutParams(target, target));
            container.addView(captionsButton, new FrameLayout.LayoutParams(target, target));
            modePill = new ModePillView(context, density);
            modePillViewRef = new WeakReference<>(modePill);
            container.addView(
                    modePill,
                    new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        ImageView galleryButton(Context context, float density) {
            ImageView view = new ImageView(context);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(0x66000000);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(android.graphics.Color.WHITE);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1FFFFFFF), circle, mask));
            int nativeGallery =
                    context.getResources().getIdentifier("ic_nav_gallery", "drawable", context.getPackageName());
            view.setImageResource(nativeGallery != 0 ? nativeGallery : android.R.drawable.ic_menu_gallery);
            view.setColorFilter(android.graphics.Color.WHITE);
            view.setScaleType(ImageView.ScaleType.CENTER_CROP);
            int padding = Math.round(8 * density);
            view.setPadding(padding, padding, padding, padding);
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }

        ImageView flipButton(Context context, float density) {
            ImageView view = new ImageView(context);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(android.graphics.Color.WHITE);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, mask));
            view.setImageResource(android.R.drawable.ic_menu_rotate);
            view.setColorFilter(android.graphics.Color.WHITE);
            // Match the stock flip icon box (about 38x29dp in a 48dp target).
            view.setPadding(Math.round(5 * density), Math.round(10 * density),
                    Math.round(5 * density), Math.round(10 * density));
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }

        TextView textButton(Context context, String text, float textSizeSp) {
            TextView view = new TextView(context);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(android.graphics.Color.WHITE);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, mask));
            view.setText(text);
            view.setTextColor(android.graphics.Color.WHITE);
            view.setTextSize(textSizeSp);
            view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            view.setGravity(Gravity.CENTER);
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }

        /**
         * Stock send morph button: dark circle (#1F1F1F) with the
         * white outline plane (`ic_send` from `cl2`). On send it
         * animates to the gold circle (#FCB503) with the black
         * checkmark (`feedback_checkmark`, "Photo queued") in the
         * capture row, crossfading the icon while the background
         * color transitions. Reset instantly when leaving compose.
         */
        final class SendButtonView extends ImageView {
            private static final int SEND_BG = 0xFF1F1F1F;
            private static final int SENT_BG = 0xFFFCB503;
            private static final long MORPH_MS = 400L;

            private final GradientDrawable circle;
            private final int planeRes;
            private final int tickRes;
            private final float density;
            private final String sentDescription;
            private boolean sending;
            private boolean swapped;
            private ValueAnimator morphAnimator;

            SendButtonView(Context context) {
                super(context);
                density = context.getResources().getDisplayMetrics().density;
                circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(SEND_BG);
                GradientDrawable mask = new GradientDrawable();
                mask.setShape(GradientDrawable.OVAL);
                mask.setColor(android.graphics.Color.WHITE);
                setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), circle, mask));
                planeRes = context.getResources().getIdentifier("ic_send", "drawable", context.getPackageName());
                tickRes = context.getResources()
                        .getIdentifier("feedback_checkmark", "drawable", context.getPackageName());
                sentDescription = LocketStrings.t("locket.photo_queued");
                setImageResource(planeRes != 0 ? planeRes : android.R.drawable.ic_menu_send);
                setColorFilter(android.graphics.Color.WHITE);
                int padding = padFor(false);
                setPadding(padding, padding, padding, padding);
                setContentDescription(LocketStrings.t("locket.send"));
                setClickable(true);
                setFocusable(true);
            }

            boolean isSending() {
                return sending;
            }

            // Icon padding as a fraction of the button diameter,
            // matching the stock glyph-to-button ratios (plane
            // glyph ~0.41 of the circle, tick glyph ~0.30).
            private int padFor(boolean tick) {
                int width = getWidth();
                if (width <= 0) {
                    return Math.round((tick ? 19f : 16f) * density);
                }
                return Math.round(width * (tick ? 0.325f : 0.295f));
            }

            @Override
            protected void onSizeChanged(int w, int h, int oldw, int oldh) {
                super.onSizeChanged(w, h, oldw, oldh);
                if (w > 0) {
                    int padding = padFor(swapped);
                    setPadding(padding, padding, padding, padding);
                }
            }

            /**
             * Morph plane-on-dark into tick-on-gold (stock send effect).
             */
            void animateToSent() {
                if (sending) {
                    return;
                }
                sending = true;
                swapped = false;
                setEnabled(false);
                setContentDescription(sentDescription);
                if (morphAnimator != null) {
                    morphAnimator.cancel();
                }
                morphAnimator = ValueAnimator.ofFloat(0f, 1f);
                morphAnimator.setDuration(MORPH_MS);
                morphAnimator.setInterpolator(new DecelerateInterpolator());
                morphAnimator.addUpdateListener(animation -> {
                    float fraction = (Float) animation.getAnimatedValue();
                    int color = (Integer) ARGB_EVALUATOR.evaluate(fraction, SEND_BG, SENT_BG);
                    circle.setColor(color);
                    if (fraction < 0.5f) {
                        setImageAlpha(Math.round(255f * (1f - 2f * fraction)));
                    } else {
                        if (!swapped) {
                            swapped = true;
                            setImageResource(tickRes != 0 ? tickRes : android.R.drawable.ic_menu_send);
                            if (getDrawable() != null) {
                                getDrawable().mutate();
                            }
                            setColorFilter(android.graphics.Color.BLACK);
                            int tickPad = padFor(true);
                            setPadding(tickPad, tickPad, tickPad, tickPad);
                        }
                        setImageAlpha(Math.round(255f * (2f * fraction - 1f)));
                    }
                });
                morphAnimator.start();
            }

            /**
             * Instantly restore the plane-on-dark state (compose exited).
             */
            void resetToSend() {
                if (morphAnimator != null) {
                    morphAnimator.cancel();
                    morphAnimator = null;
                }
                boolean wasSending = sending;
                sending = false;
                swapped = false;
                if (!wasSending && getDrawable() != null && planeRes != 0 && getDrawable().getConstantState() != null) {
                    // Already in send state; keep poll calls cheap.
                    return;
                }
                circle.setColor(SEND_BG);
                setImageResource(planeRes != 0 ? planeRes : android.R.drawable.ic_menu_send);
                if (getDrawable() != null) {
                    getDrawable().mutate();
                }
                setImageAlpha(255);
                setColorFilter(android.graphics.Color.WHITE);
                int planePad = padFor(false);
                setPadding(planePad, planePad, planePad, planePad);
                setContentDescription(LocketStrings.t("locket.send"));
                setEnabled(true);
            }
        }

        ImageView captionsButton(Context context) {
            ImageView view = new ImageView(context);
            float density = context.getResources().getDisplayMetrics().density;
            // Stock captions icon (`ic_captions` from `oj2`), bare
            // with no circle background like the stock footer button.
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(android.graphics.Color.WHITE);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, mask));
            int nativeCaptions =
                    context.getResources().getIdentifier("ic_captions", "drawable", context.getPackageName());
            if (nativeCaptions != 0) {
                view.setImageResource(nativeCaptions);
                view.setColorFilter(android.graphics.Color.WHITE);
            }
            int padding = Math.round(10 * density);
            view.setPadding(padding, padding, padding, padding);
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }
    }

    /**
     * Photo/Video mode switch pill inside the preview (upstream
     * cover design): a dark pill with two circular segments; the
     * selected segment is a gold circle with a black icon
     * (`ic_photo_camera` / `ic_videocam`), the other is bare on the
     * pill with a white icon.
     */
    private static final class ModePillView extends FrameLayout {
        static final int SEGMENT_DP = 40;
        static final int WIDTH_DP = SEGMENT_DP * 2;
        private static final int GOLD = 0xFFFCB503;

        private final ImageView photoSegment;
        private final ImageView videoSegment;
        private final GradientDrawable photoCircle;
        private final GradientDrawable videoCircle;
        private boolean videoSelected;

        ModePillView(Context context, float density) {
            super(context);
            int seg = Math.round(SEGMENT_DP * density);
            GradientDrawable pill = new GradientDrawable();
            pill.setShape(GradientDrawable.RECTANGLE);
            pill.setCornerRadius(seg / 2f);
            // Translucent track (~40% dark gray) so the preview
            // shows through, matching the upstream design.
            pill.setColor(0x663A3A3A);
            setBackground(pill);

            photoCircle = segmentCircle();
            videoCircle = segmentCircle();
            photoSegment = segment(context, "ic_photo_camera",
                    LocketStrings.t("locket.photo_segment"), photoCircle, density);
            videoSegment = segment(context, "ic_videocam",
                    LocketStrings.t("locket.video_segment"), videoCircle, density);
            FrameLayout.LayoutParams photoParams = new FrameLayout.LayoutParams(seg, seg);
            photoParams.gravity = Gravity.TOP | Gravity.START;
            photoSegment.setLayoutParams(photoParams);
            FrameLayout.LayoutParams videoParams = new FrameLayout.LayoutParams(seg, seg);
            videoParams.gravity = Gravity.TOP | Gravity.START;
            videoParams.leftMargin = seg;
            videoSegment.setLayoutParams(videoParams);
            addView(photoSegment);
            addView(videoSegment);
            photoSegment.setOnClickListener(ignored -> setSelectedVideoMode(false));
            videoSegment.setOnClickListener(ignored -> setSelectedVideoMode(true));
            setVideoSelected(false);
        }

        private GradientDrawable segmentCircle() {
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(android.graphics.Color.TRANSPARENT);
            return circle;
        }

        private ImageView segment(Context context, String drawableName, String description,
                GradientDrawable circle, float density) {
            ImageView view = new ImageView(context);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(android.graphics.Color.WHITE);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), circle, mask));
            int icon = context.getResources().getIdentifier(drawableName, "drawable", context.getPackageName());
            view.setImageResource(icon != 0 ? icon : android.R.drawable.ic_menu_camera);
            int padding = Math.round(10 * density);
            view.setPadding(padding, padding, padding, padding);
            view.setContentDescription(description);
            view.setClickable(true);
            view.setFocusable(true);
            return view;
        }

        void setVideoSelected(boolean video) {
            videoSelected = video;
            photoCircle.setColor(video ? android.graphics.Color.TRANSPARENT : GOLD);
            videoCircle.setColor(video ? GOLD : android.graphics.Color.TRANSPARENT);
            photoSegment.setColorFilter(video ? android.graphics.Color.WHITE : android.graphics.Color.BLACK);
            videoSegment.setColorFilter(video ? android.graphics.Color.BLACK : android.graphics.Color.WHITE);
        }
    }

    private static void dispatchBack(Context context) {
        if (!(context instanceof Activity)) {
            return;
        }
        Activity activity = (Activity) context;
        try {
            activity.getClass().getMethod("onBackPressed").invoke(activity);
            return;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "Cover rail close via onBackPressed failed", e);
        }
        long now = android.os.SystemClock.uptimeMillis();
        activity.dispatchKeyEvent(new android.view.KeyEvent(now, now, android.view.KeyEvent.ACTION_DOWN,
                android.view.KeyEvent.KEYCODE_BACK, 0));
        activity.dispatchKeyEvent(new android.view.KeyEvent(now + 50, now + 50, android.view.KeyEvent.ACTION_UP,
                android.view.KeyEvent.KEYCODE_BACK, 0));
    }

    private static void invokeSend() {
        // Primary path: the stock send reactor (`ig` kind 4,
        // captured at construction in the camera root). Invoking it
        // performs the full stock send sequence: it marks the
        // pending media and invokes the send action (`sy6` kind 22)
        // with the stock completion callback, which enqueues the
        // upload and returns to the camera. The reactor is normally
        // driven by the send-button state inside the stock
        // composition, which does not fire on cover screens.
        RailViews.SendButtonView button = sendButtonViewRef.get();
        if (button != null && button.isSending()) {
            return;
        }
        Object reactor = sendReactor;
        if (reactor != null && invokeFunction0(reactor, "send")) {
            if (button != null) {
                button.animateToSent();
            }
            return;
        }
        // Fallback: invoke the stock send action directly with the
        // live prepared media. Its callback argument is forwarded
        // to the upload pipeline as the completion callback; pass
        // the side-effect-free footer getter captured from `pj2`.
        Object sy6 = sendSy6;
        Object s79 = liveS79();
        Object callback = sendFunctionW;
        if (sy6 != null && s79 != null && callback != null && invokeFunction2Arg(sy6, s79, callback, "send")) {
            if (button != null) {
                button.animateToSent();
            }
            return;
        }
        // Last resort: the send holder reached via slot.c.d.
        LocketLogger.w(TAG, "Cover rail send: reactor unavailable, falling back to holder.e");
        Object holder = findByClassName(
                sendSlot, "q4e", 0, java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()), new int[] {
                    FIND_BY_CLASS_BUDGET
                });
        if (holder == null) {
            LocketLogger.w(TAG, "Cover rail send: send holder not reachable from slot");
            return;
        }
        try {
            java.lang.reflect.Field nField = holder.getClass().getField("n");
            boolean n = nField.getBoolean(holder);
            Method e = holder.getClass().getMethod("e", boolean.class, boolean.class);
            e.setAccessible(true);
            e.invoke(holder, n, false);
        } catch (Throwable e) {
            LocketLogger.w(TAG, "Cover rail send holder invoke failed", e);
        }
    }

    private static Object findByClassName(Object target, String simpleName, int depth,
            java.util.Set<Object> seen, int[] budget) {
        if (target == null || depth > 3 || budget[0]-- <= 0 || !seen.add(target)) {
            return null;
        }
        if (simpleName.equals(target.getClass().getSimpleName())) {
            return target;
        }
        for (Class<?> type = target.getClass(); type != null && budget[0] > 0; type = type.getSuperclass()) {
            for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                if (budget[0] <= 0) {
                    return null;
                }
                Object value;
                try {
                    field.setAccessible(true);
                    value = field.get(target);
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    continue;
                }
                if (value == null
                        || value instanceof CharSequence
                        || value instanceof Number
                        || value instanceof Boolean
                        || value instanceof Enum
                        || value instanceof Class
                        || value instanceof java.util.Collection
                        || value instanceof java.util.Map
                        || value.getClass().isArray()
                        || value.getClass().getName().startsWith("java.")
                        || value.getClass().getName().startsWith("kotlin.")) {
                    continue;
                }
                Object found = findByClassName(value, simpleName, depth + 1, seen, budget);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * Whether the stock History viewer is currently expanded.
     * Empirically gl2.F goes true once the camera becomes ready and
     * flips false the moment the viewer opens (before the expand
     * animation and preview-host detachment), while the compose
     * review flags a/n stay false. The ready latch ignores the startup
     * phase where F is still false.
     */
    private static boolean isHistoryViewerOpen(Object state) {
        if (state == null) {
            return false;
        }
        if (readGl2Boolean(state, "F")) {
            gl2ReadySeen = true;
            return false;
        }
        return gl2ReadySeen && !isReviewOpen(state);
    }

    /** 2.6.2 wm2 (CaptureUi): a = review, n = videoReview; g is fastPhotoCapture. */
    static boolean isReviewOpen(Object state) {
        return readGl2Boolean(state, "a") || readGl2Boolean(state, "n");
    }

    private static boolean readGl2Boolean(Object state, String name) {
        if (state == null || name == null) {
            return false;
        }
        Class<?> cls = state.getClass();
        String missingKey = cls.getName() + "#" + name;
        if (MISSING_GL2_FIELDS.contains(missingKey)) {
            return false;
        }
        java.util.concurrent.ConcurrentHashMap<String, java.lang.reflect.Field> perClass =
                GL2_FIELD_CACHE.computeIfAbsent(cls, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
        java.lang.reflect.Field field = perClass.get(name);
        if (field == null) {
            try {
                java.lang.reflect.Field resolved = cls.getField(name);
                if (resolved.getType() != boolean.class) {
                    MISSING_GL2_FIELDS.add(missingKey);
                    return false;
                }
                resolved.setAccessible(true);
                java.lang.reflect.Field existing = perClass.putIfAbsent(name, resolved);
                field = existing != null ? existing : resolved;
            } catch (ReflectiveOperationException ignored) {
                MISSING_GL2_FIELDS.add(missingKey);
                return false;
            }
        }
        try {
            return field.getBoolean(state);
        } catch (IllegalAccessException | IllegalArgumentException ignored) {
            return false;
        }
    }

    /**
     * Shutter button matching the stock Locket button: white fill,
     * thin black gap, ~4dp gold ring. Pressing scales it down with a
     * spring back on release; holding starts video with the ring
     * filling clockwise over the effective recording duration while
     * the inner circle shrinks.
     */
    private static final class ShutterView extends View {
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint gapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float pressScale = 1f;
        private float innerScale = 1f;
        private float progress;
        private boolean recording;
        private ValueAnimator scaleAnimator;
        private ValueAnimator innerAnimator;
        private ValueAnimator progressAnimator;

        private boolean toggleRecording;

        private final Runnable longPressRunnable = () -> {
            if (toggleRecording) {
                return;
            }
            recording = true;
            invokeShutterPress(true);
            animateInnerScale(0.55f);
            startProgress();
        };

        ShutterView(Context context) {
            super(context);
            setClickable(true);
            setFocusable(true);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setColor(0xFFFFB000);
            progressPaint.setStyle(Paint.Style.STROKE);
            progressPaint.setColor(0xFFFFB000);
            progressPaint.setStrokeCap(Paint.Cap.ROUND);
            gapPaint.setStyle(Paint.Style.FILL);
            gapPaint.setColor(0xFF000000);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(0xFFFFFFFF);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float ringWidth = 4 * density;
            ringPaint.setStrokeWidth(ringWidth);
            progressPaint.setStrokeWidth(ringWidth);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float outer = Math.min(getWidth(), getHeight()) / 2f;
            canvas.save();
            canvas.scale(pressScale, pressScale, cx, cy);
            canvas.drawCircle(cx, cy, outer - ringWidth / 2, ringPaint);
            if (progress > 0f) {
                float inset = ringWidth / 2;
                canvas.drawArc(cx - outer + inset, cy - outer + inset, cx + outer - inset, cy + outer - inset, -90f,
                        progress * 360f, false, progressPaint);
            }
            float gapRadius = outer - ringWidth - 2 * density;
            canvas.drawCircle(cx, cy, gapRadius, gapPaint);
            float fillRadius = Math.max(0f, gapRadius - 2 * density) * innerScale;
            canvas.drawCircle(cx, cy, fillRadius, fillPaint);
            canvas.restore();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    removeCallbacks(longPressRunnable);
                    postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout());
                    animatePressScale(0.88f, 120);
                    return true;
                case MotionEvent.ACTION_UP:
                    removeCallbacks(longPressRunnable);
                    animatePressScale(1f, 260);
                    if (recording) {
                        stopRecording();
                    } else if (selectedVideoMode) {
                        Runnable enterRecordingUi = () -> {
                            toggleRecording = true;
                            recording = true;
                            animateInnerScale(0.55f);
                            startProgress();
                        };
                        if (invokeShutterToggleStart(enterRecordingUi)) {
                            enterRecordingUi.run();
                        }
                    } else {
                        invokeShutterPress(false);
                    }
                    performClick();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    removeCallbacks(longPressRunnable);
                    animatePressScale(1f, 260);
                    if (recording) {
                        stopRecording();
                    }
                    return true;
                default:
                    return super.onTouchEvent(event);
            }
        }

        /**
         * Clears the recording visuals without invoking any stock
         * callbacks (used when compose opens after a stock-side
         * auto-stop, so the next shutter tap captures normally).
         */
        void resetRecordingVisual() {
            if (!recording && !toggleRecording) {
                return;
            }
            recording = false;
            toggleRecording = false;
            if (progressAnimator != null) {
                progressAnimator.cancel();
            }
            progress = 0f;
            animateInnerScale(1f);
            invalidate();
        }

        void cancelAnimators() {
            removeCallbacks(longPressRunnable);
            recording = false;
            toggleRecording = false;
            progress = 0f;
            if (scaleAnimator != null) {
                scaleAnimator.removeAllUpdateListeners();
                scaleAnimator.removeAllListeners();
                scaleAnimator.cancel();
                scaleAnimator = null;
            }
            if (innerAnimator != null) {
                innerAnimator.removeAllUpdateListeners();
                innerAnimator.removeAllListeners();
                innerAnimator.cancel();
                innerAnimator = null;
            }
            if (progressAnimator != null) {
                progressAnimator.removeAllUpdateListeners();
                progressAnimator.removeAllListeners();
                progressAnimator.cancel();
                progressAnimator = null;
            }
        }

        private void stopRecording() {
            recording = false;
            if (progressAnimator != null) {
                progressAnimator.cancel();
            }
            progress = 0f;
            animateInnerScale(1f);
            if (toggleRecording) {
                toggleRecording = false;
                invokeShutterToggleStop();
            } else {
                invokeShutterStop();
            }
            invalidate();
        }

        private void animatePressScale(float target, long durationMs) {
            if (scaleAnimator != null) {
                scaleAnimator.cancel();
            }
            scaleAnimator = ValueAnimator.ofFloat(pressScale, target);
            scaleAnimator.setDuration(durationMs);
            scaleAnimator.setInterpolator(target < 1f ? new DecelerateInterpolator() : new OvershootInterpolator(2f));
            scaleAnimator.addUpdateListener(animation -> {
                pressScale = (Float) animation.getAnimatedValue();
                invalidate();
            });
            scaleAnimator.start();
        }

        private void animateInnerScale(float target) {
            if (innerAnimator != null) {
                innerAnimator.cancel();
            }
            innerAnimator = ValueAnimator.ofFloat(innerScale, target);
            innerAnimator.setDuration(300);
            innerAnimator.setInterpolator(new DecelerateInterpolator());
            innerAnimator.addUpdateListener(animation -> {
                innerScale = (Float) animation.getAnimatedValue();
                invalidate();
            });
            innerAnimator.start();
        }

        private void startProgress() {
            if (progressAnimator != null) {
                progressAnimator.cancel();
            }
            long durationMs = LocketSettings.effectiveRecordingDurationMs(10_000L);
            progressAnimator = ValueAnimator.ofFloat(0f, 1f);
            progressAnimator.setDuration(durationMs);
            progressAnimator.setInterpolator(new DecelerateInterpolator());
            progressAnimator.addUpdateListener(animation -> {
                progress = (Float) animation.getAnimatedValue();
                invalidate();
            });
            progressAnimator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(android.animation.Animator animation) {
                    if (recording) {
                        stopRecording();
                    }
                }
            });
            progressAnimator.start();
        }
    }

    private static volatile Object shutterTrigger;

    private static Object shutterTrigger() {
        Object trigger = shutterTrigger;
        if (trigger == null) {
            try {
                trigger = Class.forName("vm2").getField("b").get(null);
                shutterTrigger = trigger;
            } catch (ReflectiveOperationException e) {
                LocketLogger.w(TAG, "Cover rail shutter trigger unavailable", e);
            }
        }
        return trigger;
    }

    private static Object longPressTrigger() {
        try {
            return Class.forName("vm2").getField("d").get(null);
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "Cover rail long-press trigger unavailable", e);
            return null;
        }
    }

    private static void invokeShutterPress(boolean longPress) {
        if (!longPress) {
            Object trigger = shutterTrigger();
            if (trigger == null) {
                return;
            }
            Runnable firePhoto = () -> {
                if (!invokeFunction1(pickFunctionA, trigger, "shutter")) {
                    invokeFunction1(pickFunctionB, trigger, "shutterFallback");
                }
            };
            if (LocketTimer.interceptShutterAction(livePickerActivity(), false, firePhoto)) {
                return;
            }
            firePhoto.run();
            return;
        }
        // Stock long-press (`oae`): the press-state Function2 fires
        // with (true, SOFTWARE_LONG_PRESS), the capture mode switches
        // to VIDEO, and the long-press Function1 (`zh2`) starts the
        // recording once the video session is previewing. The mode
        // switch rebinds the camera, so the starter call is delayed
        // until the preview is back; releasing early cancels it.
        // The stock mode holders are also set (see
        // setVideoModeHolder) so the mode-sync effect does not
        // revert the switch back to PHOTO mid-press.
        Object trigger = longPressTrigger();
        if (trigger == null) {
            return;
        }
        videoWanted = true;
        railRecording = true;
        invokeFunction2(videoFunction2, true, trigger, "videoPressState");
        setVideoModeHolder(true);
        nudgeVideoGates();
        setCaptureModeViaD1(true);
        View decor = liveDecorView();
        if (decor != null) {
            final Activity scheduledActivity = livePickerActivity();
            decor.postDelayed(
                    () -> {
                        if (scheduledActivity != pickerActivityRef.get()
                                || !canRunDelayedRailAction(scheduledActivity)) {
                            return;
                        }
                        if (videoWanted) {
                            if (!isVideoMode()) {
                                mutateModeField(true);
                            }
                            nudgeVideoGates();
                            invokeFunction1(pickFunctionB, trigger, "videoPress");
                        }
                    },
                    900);
        } else {
            invokeFunction1(pickFunctionB, trigger, "videoPress");
        }
    }

    private static void nudgeVideoGates() {
        nudgeVideoGates(1000L);
    }

    private static void nudgeVideoGates(long durationMs) {
        // The stock video starter (`xh2`, reached through the `zh2`
        // Function1's holder) gates on the press duration captured
        // at composition time and on `gl2.c`. In cover mode the
        // native gesture handler never runs, so neither advances;
        // nudge them on the live instances before invoking.
        Object fn = pickFunctionB;
        if (fn != null) {
            try {
                Object holder = fn.getClass().getField("w").get(fn);
                Object starter = holder.getClass().getMethod("getValue").invoke(holder);
                nudgeBoolean(fn, "b");
                nudgeBoolean(fn, "c");
                if (starter != null) {
                    nudgeBoolean(starter, "b");
                    nudgeBoolean(starter, "c");
                    java.lang.reflect.Field duration = starter.getClass().getField("i");
                    duration.setAccessible(true);
                    duration.setLong(starter, durationMs);
                    nudgeGl2C(starter.getClass().getField("d").get(starter));
                }
            } catch (ReflectiveOperationException e) {
                LocketLogger.w(TAG, "video starter nudge failed", e);
            }
            try {
                nudgeGl2C(fn.getClass().getField("d").get(fn));
            } catch (ReflectiveOperationException e) {
                LocketLogger.w(TAG, "videoPressB gl2 nudge failed", e);
            }
        }
        nudgeGl2C(cameraState);
    }

    private static void nudgeBoolean(Object target, String name) {
        if (target == null) {
            return;
        }
        try {
            java.lang.reflect.Field field = target.getClass().getField(name);
            if (field.getType() == boolean.class && !field.getBoolean(target)) {
                field.setAccessible(true);
                field.setBoolean(target, true);
            }
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "gate nudge failed " + name, e);
        }
    }

    private static void nudgeGl2C(Object gl2) {
        if (gl2 == null) {
            return;
        }
        try {
            java.lang.reflect.Field c = gl2.getClass().getField("c");
            if (c.getType() == boolean.class && !c.getBoolean(gl2)) {
                c.setAccessible(true);
                c.setBoolean(gl2, true);
            }
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "gl2.c nudge failed", e);
        }
    }

    private static volatile boolean videoWanted;

    private static Object captureController() {
        try {
            Object fn = pickFunctionB;
            if (fn == null) {
                return null;
            }
            Object holder = fn.getClass().getField("w").get(fn);
            Object starter = holder.getClass().getMethod("getValue").invoke(holder);
            return starter != null ? starter.getClass().getField("e").get(starter) : null;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "capture controller unavailable", e);
            return null;
        }
    }

    private static Object captureState() {
        Object controller = captureController();
        if (controller == null) {
            return null;
        }
        try {
            Object stateFlow = controller.getClass().getField("I0").get(controller);
            Object line = stateFlow.getClass().getField("a").get(stateFlow);
            return line.getClass().getMethod("getValue").invoke(line);
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "capture state unavailable", e);
            return null;
        }
    }

    private static boolean isVideoMode() {
        Object state = captureState();
        if (state == null) {
            return false;
        }
        try {
            Object mode = state.getClass().getField("b").get(state);
            Object video = Class.forName("c42").getField("b").get(null);
            return mode == video;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "capture mode read failed", e);
            return false;
        }
    }

    private static void setCaptureModeViaD1(boolean video) {
        Object controller = captureController();
        if (controller == null) {
            return;
        }
        try {
            Class<?> modeClass = Class.forName("c42");
            Object mode = modeClass.getField(video ? "b" : "a").get(null);
            controller.getClass().getMethod("d1", modeClass).invoke(controller, mode);
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "capture mode switch failed", e);
        }
    }

    private static void mutateModeField(boolean video) {
        // Fallback when `i92.d1` refuses VIDEO for the shrunken cover
        // preview (supported-combo check `i92.H`): switch the mode
        // field of the live capture state directly.
        Object state = captureState();
        if (state == null) {
            return;
        }
        try {
            Class<?> modeClass = Class.forName("c42");
            Object mode = modeClass.getField(video ? "b" : "a").get(null);
            java.lang.reflect.Field modeField = state.getClass().getField("b");
            modeField.setAccessible(true);
            modeField.set(state, mode);
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "capture mode field switch failed", e);
        }
    }

    private static void invokeShutterStop() {
        videoWanted = false;
        railRecording = false;
        Object trigger = longPressTrigger();
        if (trigger != null) {
            invokeFunction1(pickFunctionB, trigger, "videoStop");
            invokeFunction2(videoFunction2, false, trigger, "videoStopState");
        }
        View decor = liveDecorView();
        if (decor != null) {
            final Activity scheduledActivity = livePickerActivity();
            decor.postDelayed(
                    () -> {
                        if (scheduledActivity != pickerActivityRef.get()
                                || !canRunDelayedRailAction(scheduledActivity)) {
                            return;
                        }
                        boolean restoreVideo = selectedVideoMode;
                        setVideoModeHolder(restoreVideo);
                        setCaptureModeViaD1(restoreVideo);
                        mutateModeField(restoreVideo);
                    },
                    1500);
        }
    }

    private static boolean invokeFunction2Arg(Object function, Object arg1, Object arg2, String label) {
        if (function == null) {
            return false;
        }
        try {
            for (Method method : function.getClass().getMethods()) {
                if ("invoke".equals(method.getName()) && method.getParameterCount() == 2) {
                    method.setAccessible(true);
                    method.invoke(function, arg1, arg2);
                    return true;
                }
            }
            LocketLogger.w(TAG, "Cover rail " + label + " has no two-arg invoke");
            return false;
        } catch (InvocationTargetException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e.getCause() != null ? e.getCause() : e);
            return false;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e);
            return false;
        }
    }

    private static boolean invokeFunction2(Object function, boolean pressed, Object trigger, String label) {
        if (function == null) {
            LocketLogger.w(TAG, "Cover rail " + label + " has no captured callback yet");
            return false;
        }
        try {
            for (Method method : function.getClass().getMethods()) {
                if ("invoke".equals(method.getName()) && method.getParameterCount() == 2) {
                    method.setAccessible(true);
                    method.invoke(function, pressed, trigger);
                    return true;
                }
            }
            LocketLogger.w(TAG, "Cover rail " + label + " has no two-arg invoke");
            return false;
        } catch (InvocationTargetException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e.getCause() != null ? e.getCause() : e);
            return false;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e);
            return false;
        }
    }

    private static void invokeGallery() {
        Activity activity = livePickerActivity();
        if (activity != null) {
            try {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                intent.setType("image/*");
                activity.startActivityForResult(intent, PICKER_REQUEST_CODE);
                return;
            } catch (RuntimeException e) {
                LocketLogger.w(TAG, "Cover rail gallery picker launch failed", e);
            }
        }
        if (invokeFunction0(galleryFunctionA, "galleryA") || invokeFunction0(galleryFunctionB, "galleryB")) {
            return;
        }
        LocketLogger.w(TAG, "Cover rail gallery has no captured callback yet");
    }

    /**
     * Called from the host activity result hook patched into the
     * ComponentActivity base class. Returns true when the result was
     * for the cover rail picker and has been consumed.
     */
    public static boolean handlePickerResult(int requestCode, int resultCode, Intent data) {
        if (requestCode != PICKER_REQUEST_CODE) {
            return false;
        }
        onPickerResult(resultCode, data != null ? data.getData() : null);
        return true;
    }

    private static void onPickerResult(int resultCode, Uri uri) {
        if (resultCode != android.app.Activity.RESULT_OK || uri == null) {
            return;
        }
        cachePickedThumbnail(uri);
        if (dispatchPick(pickDispatcher, uri)) {
            return;
        }
        if (invokeFunction1(pickFunctionA, uri, "pickA") || invokeFunction1(pickFunctionB, uri, "pickB")) {
            return;
        }
        LocketLogger.w(TAG, "Cover rail picked media but no pick callback accepted it");
        LocketLogger.d(TAG, "Cover rail unaccepted pick uri=" + uri);
    }

    /** Hands the pick to the stock result callback: 2.6.2 {@code hn.e(Object)} (onActivityResult). */
    static boolean dispatchPick(Object dispatcher, Object uri) {
        if (dispatcher == null) {
            return false;
        }
        try {
            Method dispatch = dispatcher.getClass().getMethod("e", Object.class);
            dispatch.setAccessible(true);
            dispatch.invoke(dispatcher, uri);
            return true;
        } catch (Throwable e) {
            LocketLogger.w(TAG, "Cover rail pick dispatch failed", e);
            return false;
        }
    }

    private static boolean invokeFunction1(Object function, Object arg, String label) {
        if (function == null) {
            return false;
        }
        try {
            for (Method method : function.getClass().getMethods()) {
                if ("invoke".equals(method.getName()) && method.getParameterCount() == 1) {
                    method.setAccessible(true);
                    method.invoke(function, arg);
                    return true;
                }
            }
            LocketLogger.w(TAG, "Cover rail " + label + " has no single-arg invoke");
            return false;
        } catch (InvocationTargetException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e.getCause() != null ? e.getCause() : e);
            return false;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e);
            return false;
        }
    }

    private static boolean invokeFunction0(Object function, String label) {
        if (function == null) {
            return false;
        }
        try {
            function.getClass().getMethod("invoke").invoke(function);
            return true;
        } catch (ReflectiveOperationException e) {
            LocketLogger.w(TAG, "Cover rail " + label + " invoke failed", e);
            return false;
        }
    }

    private static boolean canRunDelayedRailAction(Activity activity) {
        return activity != null
                && !activity.isFinishing()
                && !activity.isDestroyed()
                && !LocketSettings.isPaused()
                && !pollerPaused;
    }

    private static void detachFromParent(View view) {
        if (view != null && view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
    }

    private static void clearActivityRefs(Activity activity, RailViews views) {
        ViewGroup decor = trackedDecorRef.get();
        if (decor != null) {
            decor.removeCallbacks(POLL_RUNNABLE);
        }
        if (views != null) {
            views.shutterButton.cancelAnimators();
            views.sendButton.resetToSend();
            detachFromParent(views.container);
            if (modePillViewRef.get() == views.modePill) {
                modePillViewRef = new WeakReference<>(null);
            }
            if (sendButtonViewRef.get() == views.sendButton) {
                sendButtonViewRef = new WeakReference<>(null);
            }
            if (galleryButtonRef.get() == views.galleryButton) {
                galleryButtonRef = new WeakReference<>(null);
            }
        }
        if (activity == null || pickerActivityRef.get() == activity) {
            detachFromParent(trackedCornerStripRef.get());
            detachFromParent(trackedBottomRightStripRef.get());
            pickerActivityRef = new WeakReference<>(null);
            trackedDecorRef = new WeakReference<>(null);
            trackedViewsRef = new WeakReference<>(null);
            trackedCornerStripRef = new WeakReference<>(null);
            trackedBottomRightStripRef = new WeakReference<>(null);
            cachedPreviewViewRef = new WeakReference<>(null);
            pickedThumbnail = null;
            appliedPickedUri = null;
            gl2ReadySeen = false;
            lastPreviewTopPx = 0;
        }
        galleryFunctionA = null;
        galleryFunctionB = null;
        pickFunctionA = null;
        pickFunctionB = null;
        videoFunction2 = null;
        flipFunction = null;
        captionsFunction = null;
        sendSlot = null;
        cameraState = null;
        pickDispatcher = null;
        previewFunctionA = null;
        previewFunctionB = null;
        previewFunctionC = null;
        sendSy6 = null;
        s79Holder = null;
        sendReactor = null;
        sendFunctionW = null;
        videoModeEffect = null;
        selectedVideoMode = false;
        videoWanted = false;
        railRecording = false;
    }

    private static void poll(Activity activity, ViewGroup decor, RailViews views,
            View cornerStrip, View bottomRightStrip) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            clearActivityRefs(activity, views);
            return;
        }
        if (pollerPaused) {
            return;
        }
        if (!LocketCompactPreviewScale.isCoverLayout()) {
            hideRailViews(views, cornerStrip, bottomRightStrip);
            return;
        }
        boolean show = !LocketSettings.isPaused()
                && LocketSettings.COMPACT_PREVIEW.isApplied()
                && LocketCompactPreviewScale.isCoverLayout();
        float density = activity.getResources().getDisplayMetrics().density;
        // History viewer open: stock sets gl2.F false while the viewer
        // is expanded (it flips at tap time, before the expand
        // animation runs and before the preview host detaches).
        // Hiding the rail/strips on this flag avoids the overlay
        // peeking through the camera->History transition.
        boolean viewerOpen = isHistoryViewerOpen(cameraState);
        Rect previewRect = show ? findPreviewRect(decor) : null;
        if (previewRect != null) {
            lastPreviewTopPx = previewRect.top;
        }
        if (viewerOpen) {
            // Rail and corner strip hide with the viewer.
            previewRect = null;
        } else if (previewRect == null && show) {
            Object state = cameraState;
            boolean captured = isReviewOpen(state);
            if (captured) {
                // Compose state: the preview host is gone once the
                // captured media replaces it, so fall back to the
                // media area implied by the rail layout fractions.
                previewRect = new Rect(0, Math.round(85 * density),
                        Math.round(decor.getWidth() * 0.75f), decor.getHeight() - Math.round(140 * density));
            }
        }
        if (previewRect == null) {
            cornerStrip.setVisibility(View.GONE);
            bottomRightStrip.setVisibility(View.GONE);
            if (views.container.getVisibility() != View.GONE) {
                views.container.setVisibility(View.GONE);
            }
        } else {
            int target = Math.round(TOUCH_TARGET_DP * density);
            // Rail beside the preview: top button near its top, middle
            // button at its vertical centre, bottom button near its
            // bottom (Split Studio). Camera mode shows
            // gallery/shutter/flip; compose mode (live preview surface
            // gone, captured media showing) shows close/send/captions
            // in the same slots.
            int railCentreX = previewRect.right + Math.max(0, decor.getWidth() - previewRect.right) / 2;
            // Spread the three rail slots evenly over the preview
            // height (21% / 50% / 79%), clamped so the 48dp buttons
            // stay fully inside the preview on short cover screens
            // instead of bunching up in the middle.
            int previewHeight = previewRect.height();
            int halfTarget = target / 2;
            int topOffset = Math.max(halfTarget, Math.min(Math.round(previewHeight * 0.21f), previewHeight / 2));
            int bottomOffset = Math.max(previewHeight / 2,
                    Math.min(Math.round(previewHeight * 0.79f), previewHeight - halfTarget));
            int topCentreY = previewRect.top + topOffset;
            int middleCentreY = (previewRect.top + previewRect.bottom) / 2;
            int bottomCentreY = previewRect.top + bottomOffset;
            Object state = cameraState;
            boolean compose = state != null
                    ? isReviewOpen(state)
                    : !hasLiveSurface(cachedPreviewViewRef.get());
            // Cover the whole stock footer column beside the preview
            // (end-aligned capture row and compose send/captions/
            // close controls). It is drawn under the rail container,
            // so the overlay buttons stay visible and tappable while
            // the duplicated stock controls are hidden. The strip
            // stops at the preview's bottom edge so the History row
            // underneath remains visible.
            int cornerLeft = previewRect.right;
            int cornerWidth = Math.max(0, decor.getWidth() - cornerLeft);
            int cornerTop = previewRect.top;
            int cornerHeight = previewRect.height();
            FrameLayout.LayoutParams cornerParams = (FrameLayout.LayoutParams) cornerStrip.getLayoutParams();
            if (cornerParams.width != cornerWidth || cornerParams.height != cornerHeight) {
                cornerParams.width = cornerWidth;
                cornerParams.height = cornerHeight;
                cornerStrip.setLayoutParams(cornerParams);
            }
            place(cornerStrip, cornerLeft, cornerTop);
            cornerStrip.setVisibility(View.VISIBLE);
            // Bottom-right corner below the preview: hide the stock
            // History navigation arrows while leaving the centred
            // History label untouched. In camera mode the arrows extend
            // left of the rail (their position follows the History row,
            // not the rail), so cover everything right of the preview;
            // in compose the same band holds the recipient row, so only
            // the far corner is masked.
            int bottomStripLeft = compose ? railCentreX + target / 2 + Math.round(8 * density) : previewRect.right;
            int bottomStripWidth = Math.max(0, decor.getWidth() - bottomStripLeft);
            int bottomStripTop = previewRect.bottom;
            int bottomStripHeight = Math.max(0, decor.getHeight() - bottomStripTop);
            FrameLayout.LayoutParams bottomStripParams = (FrameLayout.LayoutParams) bottomRightStrip.getLayoutParams();
            if (bottomStripParams.width != bottomStripWidth || bottomStripParams.height != bottomStripHeight) {
                bottomStripParams.width = bottomStripWidth;
                bottomStripParams.height = bottomStripHeight;
                bottomRightStrip.setLayoutParams(bottomStripParams);
            }
            place(bottomRightStrip, bottomStripLeft, bottomStripTop);
            bottomRightStrip.setVisibility(View.VISIBLE);
            place(views.galleryButton, railCentreX - target / 2, topCentreY - target / 2);
            place(views.flipButton, railCentreX - target / 2, bottomCentreY - target / 2);
            place(views.closeButton, railCentreX - target / 2, topCentreY - target / 2);
            place(views.captionsButton, railCentreX - target / 2, bottomCentreY - target / 2);
            // Upstream Split Studio shutter size:
            // clamp(min(railWidth * 0.85, cameraWidth * 0.28), 56, 82)
            // where railWidth = clamp(round(appWidth * 0.235), 84, 102).
            // It grows with the viewfinder, so a larger cover preview
            // gets the bolder 72dp thumb shutter of the design instead
            // of the 56dp floor.
            float appWidthDp = decor.getWidth() / density;
            float railWidthDp = Math.max(84f, Math.min(102f, Math.round(appWidthDp * 0.235f)));
            float previewWidthDp = previewRect.width() / density;
            float shutterDp = Math.max(56f, Math.min(82f, Math.min(railWidthDp * 0.85f, previewWidthDp * 0.28f)));
            int shutterSize = Math.round(shutterDp * density);
            FrameLayout.LayoutParams shutterParams = (FrameLayout.LayoutParams) views.shutterButton.getLayoutParams();
            if (shutterParams.width != shutterSize || shutterParams.height != shutterSize) {
                shutterParams.width = shutterSize;
                shutterParams.height = shutterSize;
                views.shutterButton.setLayoutParams(shutterParams);
            }
            place(views.shutterButton, railCentreX - shutterSize / 2, middleCentreY - shutterSize / 2);
            FrameLayout.LayoutParams sendParams = (FrameLayout.LayoutParams) views.sendButton.getLayoutParams();
            if (sendParams.width != shutterSize || sendParams.height != shutterSize) {
                sendParams.width = shutterSize;
                sendParams.height = shutterSize;
                views.sendButton.setLayoutParams(sendParams);
            }
            place(views.sendButton, railCentreX - shutterSize / 2, middleCentreY - shutterSize / 2);
            // Photo/Video mode switch pill at the preview's bottom.
            int pillWidth = Math.round(ModePillView.WIDTH_DP * density);
            int pillHeight = Math.round(ModePillView.SEGMENT_DP * density);
            FrameLayout.LayoutParams pillParams = (FrameLayout.LayoutParams) views.modePill.getLayoutParams();
            if (pillParams.width != pillWidth || pillParams.height != pillHeight) {
                pillParams.width = pillWidth;
                pillParams.height = pillHeight;
                views.modePill.setLayoutParams(pillParams);
            }
            int pillLeft = previewRect.left + (previewRect.width() - pillWidth) / 2;
            int pillBottomMargin = Math.round(30 * density);
            place(views.modePill, pillLeft, previewRect.bottom - pillBottomMargin - pillHeight);
            views.modePill.setVisibility(compose ? View.GONE : View.VISIBLE);
            views.modePill.setEnabled(!railRecording);
            views.galleryButton.setVisibility(compose ? View.GONE : View.VISIBLE);
            views.shutterButton.setVisibility(compose ? View.GONE : View.VISIBLE);
            views.flipButton.setVisibility(compose ? View.GONE : View.VISIBLE);
            views.closeButton.setVisibility(compose ? View.VISIBLE : View.GONE);
            views.sendButton.setVisibility(compose ? View.VISIBLE : View.GONE);
            views.captionsButton.setVisibility(compose ? View.VISIBLE : View.GONE);
            if (compose) {
                views.shutterButton.resetRecordingVisual();
            }
            if (!compose) {
                // Left compose (sent or closed): restore the send
                // button's plane-on-dark resting state.
                views.sendButton.resetToSend();
                refreshGalleryThumbnail(activity, views.galleryButton);
            }
            if (views.container.getVisibility() != View.VISIBLE) {
                views.container.setVisibility(View.VISIBLE);
            }
        }
        if (!activity.isFinishing() && !activity.isDestroyed() && decor.isAttachedToWindow()) {
            if (!pollerPaused && LocketCompactPreviewScale.isCoverLayout()) {
                long nextDelayMs = (!show || viewerOpen) ? IDLE_POLL_MS : POSITION_POLL_MS;
                decor.removeCallbacks(POLL_RUNNABLE);
                decor.postDelayed(POLL_RUNNABLE, nextDelayMs);
            }
        } else {
            clearActivityRefs(activity, views);
        }
    }

    private static boolean hasLiveSurface(View view) {
        if (view == null) {
            return false;
        }
        if ((view instanceof android.view.SurfaceView
                        || view instanceof android.view.TextureView
                        || view instanceof android.opengl.GLSurfaceView)
                && view.isAttachedToWindow()
                && view.getVisibility() == View.VISIBLE
                && view.getWidth() > 0
                && view.getHeight() > 0) {
            return true;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasLiveSurface(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static volatile long lastThumbnailId;
    private static long lastThumbnailAtMs;

    private static final class PickedThumbnail {
        final android.graphics.Bitmap bitmap;
        final String uri;

        PickedThumbnail(android.graphics.Bitmap bitmap, String uri) {
            this.bitmap = bitmap;
            this.uri = uri;
        }
    }

    // Thumbnail decoded from the last picker Uri (grant-scoped, so
    // it works even when whole-library media access is denied or
    // limited to selected photos, where the MediaStore query in
    // refreshGalleryThumbnail returns nothing).
    private static volatile PickedThumbnail pickedThumbnail;
    private static volatile String appliedPickedUri;

    private static void applyGalleryBitmap(ImageView galleryButton, android.graphics.Bitmap bitmap) {
        galleryButton.setImageBitmap(bitmap);
        galleryButton.setColorFilter(null);
        galleryButton.setPadding(0, 0, 0, 0);
    }

    private static void cachePickedThumbnail(Uri uri) {
        if (LocketSettings.isPaused()) {
            return;
        }
        Activity activity = livePickerActivity();
        if (activity == null) {
            return;
        }
        Context appContext = activity.getApplicationContext();
        String uriText = uri.toString();
        THUMBNAIL_EXECUTOR.execute(() -> {
            try {
                if (LocketSettings.isPaused()) {
                    return;
                }
                android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                try (java.io.InputStream input = appContext.getContentResolver().openInputStream(uri)) {
                    if (input == null) {
                        return;
                    }
                    android.graphics.BitmapFactory.decodeStream(input, null, bounds);
                }
                int maxDimension = Math.max(bounds.outWidth, bounds.outHeight);
                if (maxDimension <= 0) {
                    return;
                }
                int sample = 1;
                while (maxDimension / (sample * 2) >= 160) {
                    sample *= 2;
                }
                android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                options.inSampleSize = sample;
                android.graphics.Bitmap bitmap;
                try (java.io.InputStream input = appContext.getContentResolver().openInputStream(uri)) {
                    if (input == null) {
                        return;
                    }
                    bitmap = android.graphics.BitmapFactory.decodeStream(input, null, options);
                }
                if (bitmap != null) {
                    if (LocketSettings.isPaused()) {
                        bitmap.recycle();
                        return;
                    }
                    PickedThumbnail snapshot = new PickedThumbnail(bitmap, uriText);
                    pickedThumbnail = snapshot;
                    ImageView button = galleryButtonRef.get();
                    if (button != null) {
                        button.post(() -> {
                            PickedThumbnail latest = pickedThumbnail;
                            if (button.isAttachedToWindow() && latest == snapshot) {
                                appliedPickedUri = snapshot.uri;
                                applyGalleryBitmap(button, snapshot.bitmap);
                            }
                        });
                    }
                }
            } catch (Throwable ignored) {
                // Picker Uri unreadable: keep the fallback gallery icon.
            }
        });
    }

    private static void refreshGalleryThumbnail(Activity activity, ImageView galleryButton) {
        PickedThumbnail pending = pickedThumbnail;
        if (pending != null && pending.uri != null && !pending.uri.equals(appliedPickedUri)) {
            appliedPickedUri = pending.uri;
            applyGalleryBitmap(galleryButton, pending.bitmap);
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastThumbnailAtMs < 2000) {
            return;
        }
        if (!thumbnailRefreshInFlight.compareAndSet(false, true)) {
            return;
        }
        lastThumbnailAtMs = now;
        Context appContext = activity.getApplicationContext();
        WeakReference<Activity> activityRef = new WeakReference<>(activity);
        WeakReference<ImageView> buttonRef = new WeakReference<>(galleryButton);
        try {
            THUMBNAIL_EXECUTOR.execute(() -> {
                try {
                    long id = -1;
                    try (android.database.Cursor cursor = appContext
                            .getContentResolver()
                            .query(
                                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                    new String[] {MediaStore.Images.Media._ID},
                                    null,
                                    null,
                                    MediaStore.Images.Media.DATE_ADDED + " DESC")) {
                        if (cursor != null && cursor.moveToFirst()) {
                            id = cursor.getLong(0);
                        }
                    } catch (Exception ignored) {
                        // No whole-library access (denied / selected photos only):
                        // picked thumbnail fallback is applied on the UI thread above.
                    }
                    if (id >= 0 && id != lastThumbnailId) {
                        Uri uri =
                                Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
                        android.graphics.Bitmap bitmap = loadMediaThumbnail(appContext, uri, id);
                        if (bitmap != null) {
                            final long resolvedId = id;
                            ImageView button = buttonRef.get();
                            Activity host = activityRef.get();
                            if (button != null && host != null && !host.isFinishing() && !host.isDestroyed()) {
                                button.post(() -> {
                                    Activity current = activityRef.get();
                                    if (current != null
                                            && !current.isFinishing()
                                            && !current.isDestroyed()
                                            && button.isAttachedToWindow()) {
                                        lastThumbnailId = resolvedId;
                                        applyGalleryBitmap(button, bitmap);
                                    }
                                });
                            }
                        }
                    }
                } catch (Throwable ignored) {
                    // Keep existing gallery icon or picked thumbnail on load failure.
                } finally {
                    thumbnailRefreshInFlight.set(false);
                }
            });
        } catch (RuntimeException ignored) {
            thumbnailRefreshInFlight.set(false);
        }
    }

    @SuppressWarnings("deprecation")
    private static android.graphics.Bitmap loadMediaThumbnail(Context appContext, Uri uri, long id) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            return appContext.getContentResolver().loadThumbnail(uri, new android.util.Size(160, 160), null);
        }
        return MediaStore.Images.Thumbnails.getThumbnail(appContext.getContentResolver(), id,
                MediaStore.Images.Thumbnails.MINI_KIND, null);
    }

    private static void place(View view, int left, int top) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        if (params == null) {
            return;
        }
        if (params.leftMargin != left || params.topMargin != top) {
            params.gravity = Gravity.TOP | Gravity.START;
            params.leftMargin = left;
            params.topMargin = top;
            view.setLayoutParams(params);
        }
    }

    private static final Rect PREVIEW_RECT = new Rect();
    private static WeakReference<View> cachedPreviewViewRef = new WeakReference<>(null);
    private static long lastSearchUptimeMs;

    private static Rect findPreviewRect(ViewGroup decor) {
        View previewView = cachedPreviewViewRef.get();
        if (previewView != null
                && previewView.isAttachedToWindow()
                && previewView.getGlobalVisibleRect(PREVIEW_RECT)
                && !PREVIEW_RECT.isEmpty()) {
            return PREVIEW_RECT;
        }
        long now = SystemClock.uptimeMillis();
        if (now - lastSearchUptimeMs < POSITION_POLL_MS) {
            return null;
        }
        lastSearchUptimeMs = now;
        previewView = LocketCameraControls.findPreviewHost(decor);
        cachedPreviewViewRef = new WeakReference<>(previewView);
        if (previewView == null || !previewView.getGlobalVisibleRect(PREVIEW_RECT) || PREVIEW_RECT.isEmpty()) {
            return null;
        }
        return PREVIEW_RECT;
    }
}
