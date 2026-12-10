// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketGridDrawable.java
// Java / Android API 26+ / ViewOverlay composition grid, self-timer countdown HUD & collapsible '<' viewfinder drawer

package io.github.ryuuseiakira.locket.extension;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Draws a live-configurable composition grid ({@code thirds}, {@code grid4}, {@code golden},
 * {@code crosshair}), a 60 fps self-timer countdown HUD, and a unified collapsible {@code <}
 * viewfinder drawer pill inside {@code PreviewView}'s {@link android.view.ViewOverlay}.
 *
 * <p>Attaching to {@code ViewOverlay} keeps grid lines, countdown HUD, and drawer controls intact
 * across CameraX surface re-inits ({@code removeAllViews()}), hides them naturally behind
 * post-capture previews and sheets, and guarantees none ever appear in captured photos or
 * {@code PixelCopy} / {@code getBitmap()} snapshots.
 *
 * <p>Collapsed, the drawer renders a single {@code 34dp} {@code ^} pill anchored in the
 * bottom-right corner ({@code right: 24dp, bottom: 17dp}, aligned with the bottom Photo/Video bar
 * and below the top-right Zoom pill), with a subtle gold indicator dot whenever any custom tool
 * inside is active. Tapping {@code ^} expands a frosted vertical capsule upward listing every
 * enabled custom icon (Grid, Timer, and future tools). Tapping {@code v} or anywhere outside
 * collapses it cleanly without consuming outside viewfinder touches.
 */
@SuppressWarnings("unused")
public final class LocketGridDrawable extends Drawable {

    public static final String STYLE_THIRDS = "thirds";
    public static final String STYLE_GRID4 = "grid4";
    public static final String STYLE_GOLDEN = "golden";
    public static final String STYLE_CROSSHAIR = "crosshair";

    private static final String[] STYLE_ORDER = {
            STYLE_THIRDS, STYLE_GRID4, STYLE_GOLDEN, STYLE_CROSSHAIR
    };
    private static final int[] TIMER_BASE_STOPS = {0, 3, 5, 10};

    public static final int BTN_NONE = 0;
    public static final int BTN_GRID = 1;
    public static final int BTN_TIMER = 2;
    public static final int BTN_DRAWER = 3;
    public static final int BTN_MIC = 4;
    public static final int BTN_EXPOSURE = 7;
    public static final int BTN_DRAFTS = 8;
    public static final int BTN_PILL_BOOKMARKS = 9;
    public static final int BTN_PILL_SEARCH = 10;

    /** Home capture stages reported by JS over {@code locket:camera:<stage>}. */
    public static final int STAGE_PRECAPTURE = 0;
    public static final int STAGE_RECORDING = 1;
    public static final int STAGE_MEDIA_SELECTED = 2;

    /** Golden ratio conjugate: 1 / (1 + phi) = (3 - sqrt(5)) / 2 ~= 0.38196601. */
    static final float GOLDEN_LOWER = 0.38196601f;
    static final float GOLDEN_UPPER = 1.0f - GOLDEN_LOWER;

    /** Collapsed `^` anchor sits at bottom-right (`right: 24dp, bottom: 17dp`), expanding upward below Zoom. */
    static final float BTN_SIZE_DP = 34f;
    static final float BTN_LEFT_DP = 24f;
    static final float BTN_RIGHT_DP = 24f;
    static final float BTN_BOTTOM_DP = 17f;
    static final float DRAWER_RIGHT_DP = 24f;
    static final float DRAWER_BOTTOM_DP = 17f;
    static final float COMPACT_VIEWFINDER_MAX_DP = 260f;
    static final float COMPACT_DRAWER_RIGHT_DP = 14f;
    static final float COMPACT_DRAWER_BOTTOM_DP = 12f;
    static final float TIGHT_VIEWFINDER_MAX_DP = 225f;
    static final float TIGHT_DRAWER_RIGHT_DP = 8f;
    static final float TIGHT_BTN_SIZE_DP = 28f;
    static final float DRAWER_EDGE_MIN_MARGIN_DP = 6f;
    static final float DRAWER_TOP_CLEARANCE_DP = 68f; // 24dp top + 34dp Zoom pill + 10dp gap
    static final float DRAWER_CAPSULE_W_DP = 40f;
    static final float DRAWER_COMPACT_MIN_W_DP = 28f;
    static final float DRAWER_COMPACT_MIN_SCALE = 0.40f;
    static final float DRAWER_ICON_SIZE_DP = 32f;
    static final float DRAWER_ICON_GAP_DP = 6f;
    static final float DRAWER_PAD_V_DP = 4f;
    static final float DRAWER_DIVIDER_H_DP = 9f;
    static final float BTN_HIT_HALF_DP = 24f; // 48dp x 48dp touch target for collapsed anchor
    static final float CAPSULE_HIT_PAD_DP = 6f;
    static final float TOP_PILL_TOP_DP = 24f;
    static final float TOP_PILL_ICON_SIZE_DP = 26f;
    static final float TOP_PILL_GAP_DP = 10f;
    static final float TOP_PILL_PAD_H_DP = 10f;
    static final float TOP_PILL_PAD_V_DP = 4f;
    static final float TOP_PILL_MARGIN_DP = 8f;
    private static final long LONG_PRESS_MS = 450L;
    private static final long DRAWER_ANIM_MS = 200L;

    // Cover screen viewfinder swipe-down top bar gesture constants.
    static final float COVER_SWIPE_REVEAL_DP = 44f;
    static final float COVER_SWIPE_HIDE_DP = 36f;
    static final float COVER_SWIPE_DIRECTION_RATIO = 1.4f;
    static final float COVER_HEADER_BAR_HEIGHT_DP = 64f;
    static final float COVER_TAP_SLOP_DP = 12f;
    static final int COVER_SWIPE_ACTION_NONE = 0;
    static final int COVER_SWIPE_ACTION_REVEAL = 1;
    static final int COVER_SWIPE_ACTION_HIDE = -1;

    // Collapsed fill matches Locket's native CameraOverlayButton (Flash & Zoom: BLACK20 = rgba(0,0,0,0.20)).
    private static final int COLOR_DRAWER_BG_COLLAPSED = 0x33000000;
    private static final int COLOR_DRAWER_BG_EXPANDED = 0xB3000000;
    private static final int COLOR_DRAWER_STROKE = 0x3DFFFFFF;
    private static final int COLOR_DRAWER_DIVIDER = 0x2EFFFFFF;
    private static final int COLOR_BTN_BG_OFF = 0x26FFFFFF;
    private static final int COLOR_BTN_STROKE_OFF = 0x26FFFFFF;
    private static final int COLOR_BTN_ICON_OFF = 0xE0FFFFFF;
    private static final int COLOR_BTN_BG_ON = 0x45FFB800;
    private static final int COLOR_BTN_STROKE_ON = 0xFFFFB800;
    private static final int COLOR_BTN_ICON_ON = 0xFFFFB800;
    private static final int COLOR_CHEVRON = 0xFFFFFFFF;
    private static final int COLOR_TOP_PILL_BG = 0x33000000;
    private static final int COLOR_TOP_PILL_STROKE = COLOR_BTN_STROKE_ON;
    private static final int COLOR_TOP_PILL_ICON_ON = 0xFFFFB800;
    private static final int COLOR_TOP_PILL_ICON_OFF = 0xE6FFFFFF;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, Attachment> ATTACHED = new WeakHashMap<>();

    // UI-thread touch & drawer expansion state (WeakReference avoids static View pinning).
    private static WeakReference<View> trackingViewRef = new WeakReference<>(null);
    private static WeakReference<LocketGridDrawable> trackingDrawableRef = new WeakReference<>(null);
    private static int trackingButton = BTN_NONE;
    private static float downRawX;
    private static float downRawY;
    private static boolean longPressTriggered;
    private static Runnable pendingLongPress;

    private static volatile boolean drawerExpanded;
    private static volatile float drawerProgress;
    private static volatile float drawerAnimFrom;
    private static volatile float drawerAnimTo;
    private static volatile long drawerAnimStartMs;
    private static volatile int captureStage = STAGE_PRECAPTURE;
    private static volatile long lastAttachedPreviewUptimeMs;

    // Cover screen swipe-down revealable top bar gesture state (UI-thread touch + volatile reveal flag).
    private static volatile boolean coverHeaderRevealed;
    private static boolean coverSwipeTracking;
    private static boolean coverSwipeCanReveal;
    private static boolean coverSwipeConsumed;
    private static float coverSwipeDownX;
    private static float coverSwipeDownY;
    private static float coverSwipeDensity = 1f;
    private static float coverSwipeStatusTopPx;
    private static WeakReference<View> coverSwipeViewRef = new WeakReference<>(null);

    // Self-timer countdown HUD state (monotonic uptimeMillis; 0 = inactive).
    private static volatile long timerStartMs;
    private static volatile long timerDurationMs;

    // Brief floating HUD pill state shown when cycling EV exposure bias.
    private static volatile String hudPillText;
    private static volatile long hudPillUntilMs;
    private static final long HUD_PILL_DURATION_MS = 1600L;

    // Animated golden Tap-to-Focus reticle state (React Native DP or normalized 0..1 + monotonic uptime).
    private static volatile float focusNormX = -1f;
    private static volatile float focusNormY = -1f;
    private static volatile boolean focusIsDp;
    private static volatile long focusStartMs;
    private static final long FOCUS_RETICLE_DURATION_MS = 1200L;

    private final Paint linePaint;
    private final Paint shadowPaint;
    private final Paint capsuleFillPaint;
    private final Paint capsuleStrokePaint;
    private final Paint dividerPaint;
    private final Paint btnFillPaint;
    private final Paint btnStrokePaint;
    private final Paint btnIconPaint;
    private final Paint btnTextPaint;
    private final Paint dotFillPaint;
    private final Paint dotRingPaint;
    private final Paint timerBgPaint;
    private final Paint timerTrackPaint;
    private final Paint timerRingPaint;
    private final Paint timerTextPaint;
    private final Paint timerTextShadowPaint;
    private final Path clipPath = new Path();
    private final RectF scratchRectF = new RectF();
    private volatile float density;
    private final WeakReference<Context> hostContextRef;
    private final WeakReference<View> hostViewRef;
    private volatile int pressedButton = BTN_NONE;
    private Runnable drawerAnimTick;
    private Runnable timerAnimTick;
    private Runnable focusAnimTick;
    private boolean focusTickScheduled;
    private Runnable hudAnimTick;
    private boolean hudTickScheduled;

    private Runnable getOrCreateDrawerAnimTick() {
        if (drawerAnimTick == null) {
            drawerAnimTick = new Runnable() {
                @Override
                public void run() {
                    View v = hostViewRef != null ? hostViewRef.get() : null;
                    if (v == null) {
                        return;
                    }
                    computeCurrentDrawerProgress();
                    setBounds(0, 0, v.getWidth(), v.getHeight());
                    invalidateSelf();
                    v.invalidate();
                    if (drawerAnimStartMs > 0L && v.isAttachedToWindow()) {
                        v.postOnAnimation(this);
                    }
                }
            };
        }
        return drawerAnimTick;
    }

    private Runnable getOrCreateTimerAnimTick() {
        if (timerAnimTick == null) {
            timerAnimTick = new Runnable() {
                @Override
                public void run() {
                    View v = hostViewRef != null ? hostViewRef.get() : null;
                    if (v == null) {
                        return;
                    }
                    setBounds(0, 0, v.getWidth(), v.getHeight());
                    invalidateSelf();
                    v.invalidate();
                    if (isTimerActiveNow() && v.isAttachedToWindow()) {
                        v.postOnAnimation(this);
                    }
                }
            };
        }
        return timerAnimTick;
    }

    private void scheduleFocusTick(View host) {
        if (host == null || focusTickScheduled) {
            return;
        }
        if (focusAnimTick == null) {
            focusAnimTick = () -> {
                focusTickScheduled = false;
                View h = hostViewRef != null ? hostViewRef.get() : null;
                if (h != null) {
                    invalidateSelf();
                    h.invalidate();
                }
            };
        }
        focusTickScheduled = true;
        host.removeCallbacks(focusAnimTick);
        host.postOnAnimation(focusAnimTick);
    }

    private void scheduleHudTick(View host) {
        if (host == null || hudTickScheduled) {
            return;
        }
        if (hudAnimTick == null) {
            hudAnimTick = () -> {
                hudTickScheduled = false;
                View h = hostViewRef != null ? hostViewRef.get() : null;
                if (h != null) {
                    invalidateSelf();
                    h.invalidate();
                }
            };
        }
        hudTickScheduled = true;
        host.removeCallbacks(hudAnimTick);
        host.postOnAnimation(hudAnimTick);
    }

    private void clearScheduledTicks(View v) {
        if (v != null) {
            if (drawerAnimTick != null) {
                v.removeCallbacks(drawerAnimTick);
            }
            if (timerAnimTick != null) {
                v.removeCallbacks(timerAnimTick);
            }
            if (focusAnimTick != null) {
                v.removeCallbacks(focusAnimTick);
            }
            if (hudAnimTick != null) {
                v.removeCallbacks(hudAnimTick);
            }
        }
        focusTickScheduled = false;
        hudTickScheduled = false;
    }

    private float resolveLiveDensity(View host) {
        View target = host != null ? host : (hostViewRef != null ? hostViewRef.get() : null);
        if (target != null && target.getResources() != null) {
            float live = target.getResources().getDisplayMetrics().density;
            if (live > 0f) {
                this.density = live;
                return live;
            }
        }
        return this.density;
    }

    private float spToPx(float sp, float maxFontScale) {
        View target = hostViewRef != null ? hostViewRef.get() : null;
        if (target != null && target.getResources() != null) {
            try {
                DisplayMetrics dm = target.getResources().getDisplayMetrics();
                float px = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, dm);
                float cap = sp * density * maxFontScale;
                return Math.min(px, cap);
            } catch (RuntimeException ignored) {
                // Pure-JVM unit test without Android TypedValue.
            }
        }
        return sp * density;
    }

    private static boolean areAnimatorsEnabledSafe() {
        try {
            return ValueAnimator.areAnimatorsEnabled();
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    private static final class Attachment {
        final LocketGridDrawable drawable;
        final View.OnLayoutChangeListener layoutListener;
        final View.OnAttachStateChangeListener attachListener;

        Attachment(
                LocketGridDrawable drawable,
                View.OnLayoutChangeListener layoutListener,
                View.OnAttachStateChangeListener attachListener
        ) {
            this.drawable = drawable;
            this.layoutListener = layoutListener;
            this.attachListener = attachListener;
        }
    }

    LocketGridDrawable(float density) {
        this(density, null, null);
    }

    LocketGridDrawable(float density, Context hostContext) {
        this(density, hostContext, null);
    }

    LocketGridDrawable(float density, Context hostContext, View hostView) {
        this.density = density > 0f ? density : 1f;
        this.hostContextRef = new WeakReference<>(hostContext);
        this.hostViewRef = hostView != null ? new WeakReference<>(hostView) : null;
        this.linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.linePaint.setStyle(Paint.Style.STROKE);
        this.linePaint.setStrokeCap(Paint.Cap.SQUARE);

        this.shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.shadowPaint.setStyle(Paint.Style.STROKE);
        this.shadowPaint.setStrokeCap(Paint.Cap.SQUARE);

        this.capsuleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.capsuleFillPaint.setStyle(Paint.Style.FILL);

        this.capsuleStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.capsuleStrokePaint.setStyle(Paint.Style.STROKE);

        this.dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.dividerPaint.setStyle(Paint.Style.STROKE);
        this.dividerPaint.setStrokeCap(Paint.Cap.ROUND);
        this.dividerPaint.setColor(COLOR_DRAWER_DIVIDER);

        this.btnFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.btnFillPaint.setStyle(Paint.Style.FILL);

        this.btnStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.btnStrokePaint.setStyle(Paint.Style.STROKE);

        this.btnIconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.btnIconPaint.setStyle(Paint.Style.STROKE);
        this.btnIconPaint.setStrokeCap(Paint.Cap.ROUND);
        this.btnIconPaint.setStrokeJoin(Paint.Join.ROUND);

        this.btnTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.btnTextPaint.setTextAlign(Paint.Align.CENTER);
        this.btnTextPaint.setTypeface(Typeface.DEFAULT_BOLD);

        this.dotFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.dotFillPaint.setStyle(Paint.Style.FILL);
        this.dotFillPaint.setColor(COLOR_BTN_ICON_ON);

        this.dotRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.dotRingPaint.setStyle(Paint.Style.STROKE);
        this.dotRingPaint.setColor(0xD9000000);

        this.timerBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.timerBgPaint.setStyle(Paint.Style.FILL);
        this.timerBgPaint.setColor(0x99000000);

        this.timerTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.timerTrackPaint.setStyle(Paint.Style.STROKE);
        this.timerTrackPaint.setColor(0x38FFFFFF);

        this.timerRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.timerRingPaint.setStyle(Paint.Style.STROKE);
        this.timerRingPaint.setStrokeCap(Paint.Cap.ROUND);
        this.timerRingPaint.setColor(0xFFFFB800);

        this.timerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.timerTextPaint.setColor(0xFFFFFFFF);
        this.timerTextPaint.setTextAlign(Paint.Align.CENTER);
        this.timerTextPaint.setTypeface(Typeface.DEFAULT_BOLD);

        this.timerTextShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.timerTextShadowPaint.setColor(0x88000000);
        this.timerTextShadowPaint.setTextAlign(Paint.Align.CENTER);
        this.timerTextShadowPaint.setTypeface(Typeface.DEFAULT_BOLD);
    }

    /**
     * Attaches a {@link LocketGridDrawable} to [previewView]'s {@code ViewOverlay} (idempotent).
     * Called from the epilogue of {@code HybridPreviewViewManager.createViewInstance}.
     */
    public static void attach(View previewView) {
        if (previewView == null) {
            return;
        }
        synchronized (LOCK) {
            lastAttachedPreviewUptimeMs = safeUptimeMillis();
            if (ATTACHED.containsKey(previewView)) {
                return;
            }
            float density = previewView.getResources() != null
                    ? previewView.getResources().getDisplayMetrics().density
                    : 1f;
            final LocketGridDrawable drawable = new LocketGridDrawable(density, previewView.getContext(), previewView);
            drawable.setBounds(0, 0, previewView.getWidth(), previewView.getHeight());
            View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or_, ob) -> {
                drawable.resolveLiveDensity(v);
                drawable.setBounds(0, 0, Math.max(0, r - l), Math.max(0, b - t));
                drawable.invalidateSelf();
                if (coverHeaderRevealed && !isActivityInCoverMode(LocketLifecycle.getResumedActivity(), v)) {
                    dismissCoverHeaderIfRevealed();
                }
            };
            previewView.addOnLayoutChangeListener(listener);
            View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    lastAttachedPreviewUptimeMs = safeUptimeMillis();
                    LocketLifecycle.syncBrightnessForResumedActivity();
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    drawable.clearScheduledTicks(v);
                    LocketLifecycle.syncBrightnessForResumedActivity();
                }
            };
            previewView.addOnAttachStateChangeListener(attachListener);
            // NEVER call setOnHierarchyChangeListener on PreviewView: Nitro Camera uses it under
            // Fabric to measure CameraX's child preview surface.
            previewView.getOverlay().add(drawable);
            ATTACHED.put(previewView, new Attachment(drawable, listener, attachListener));
            LocketPatchesLogger.debug("Grid", "Attached LocketGridDrawable to PreviewView");
        }
        LocketLifecycle.syncBrightnessForResumedActivity();
    }

    /**
     * Reverse path: removes the overlay and layout listener when React Native drops the view.
     * Called from {@code HybridPreviewViewManager.onDropViewInstance}.
     */
    public static void detach(View previewView) {
        if (previewView == null) {
            return;
        }
        if (trackingViewRef.get() == previewView) {
            cancelTracking();
        }
        Attachment removed;
        boolean becameEmpty;
        synchronized (LOCK) {
            removed = ATTACHED.remove(previewView);
            if (removed != null) {
                lastAttachedPreviewUptimeMs = safeUptimeMillis();
            }
            becameEmpty = ATTACHED.isEmpty();
            if (becameEmpty) {
                captureStage = STAGE_PRECAPTURE;
                resetDrawerImmediate();
            }
        }
        if (becameEmpty) {
            dismissCoverHeaderIfRevealed();
            LocketBridgeDispatcher.cancelTimerCountdown();
            LocketScreenFlash.restoreImmediate();
            LocketLifecycle.syncBrightnessForResumedActivity();
        }
        if (removed != null) {
            removed.drawable.clearScheduledTicks(previewView);
            previewView.removeOnLayoutChangeListener(removed.layoutListener);
            if (removed.attachListener != null) {
                previewView.removeOnAttachStateChangeListener(removed.attachListener);
            }
            previewView.getOverlay().remove(removed.drawable);
            LocketPatchesLogger.debug("Grid", "Detached LocketGridDrawable from PreviewView");
        }
    }

    /** Invalidates every attached preview overlay so live toggle/style/opacity edits apply at once. */
    public static void refreshAll() {
        if (LocketPatchesSettings.isPaused() || !LocketPatchesSettings.isViewfinderIconsVisible()) {
            resetDrawerImmediate();
        }
        List<View> views;
        List<LocketGridDrawable> drawables;
        synchronized (LOCK) {
            if (ATTACHED.isEmpty()) {
                return;
            }
            views = new ArrayList<>(ATTACHED.size());
            drawables = new ArrayList<>(ATTACHED.size());
            for (WeakHashMap.Entry<View, Attachment> entry : ATTACHED.entrySet()) {
                View v = entry.getKey();
                Attachment att = entry.getValue();
                if (v != null && att != null) {
                    views.add(v);
                    drawables.add(att.drawable);
                }
            }
        }
        for (int i = 0; i < views.size(); i++) {
            final View v = views.get(i);
            final LocketGridDrawable d = drawables.get(i);
            v.post(() -> {
                if (captureStage != STAGE_PRECAPTURE
                        || LocketPatchesSettings.isPaused()
                        || !LocketPatchesSettings.isViewfinderIconsVisible()) {
                    cancelTracking();
                }
                d.resolveLiveDensity(v);
                d.setBounds(0, 0, v.getWidth(), v.getHeight());
                d.invalidateSelf();
                v.invalidate();
            });
        }
    }

    private static void resetDrawerImmediate() {
        drawerExpanded = false;
        drawerProgress = 0f;
        drawerAnimFrom = 0f;
        drawerAnimTo = 0f;
        drawerAnimStartMs = 0L;
    }

    /**
     * Updates the live Home capture stage ({@link #STAGE_PRECAPTURE}, {@link #STAGE_RECORDING},
     * or {@link #STAGE_MEDIA_SELECTED}). Leaving live preview immediately collapses the arrow
     * drawer and redraws all attached overlays so the drawer never lingers over selected media.
     */
    public static void setCaptureStage(int stage) {
        int clamped = stage == STAGE_RECORDING
                ? STAGE_RECORDING
                : (stage >= STAGE_MEDIA_SELECTED ? STAGE_MEDIA_SELECTED : STAGE_PRECAPTURE);
        int prev = captureStage;
        captureStage = clamped;
        if (clamped != STAGE_PRECAPTURE) {
            dismissCoverHeaderIfRevealed();
            cancelTrackingOnMainThread();
            resetDrawerImmediate();
        }
        if (prev != clamped) {
            refreshAll();
        }
    }

    /** Returns {@code true} if at least one tracked {@code PreviewView} is currently attached to a window. */
    public static boolean hasAnyAttachedPreview() {
        synchronized (LOCK) {
            for (View attached : ATTACHED.keySet()) {
                if (attached != null && attached.isAttachedToWindow()) {
                    lastAttachedPreviewUptimeMs = safeUptimeMillis();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if a tracked {@code PreviewView} was attached or detached within the
     * last {@code graceMs} milliseconds so brief React Native detaches during gallery picking do
     * not falsely disable No-Crop.
     */
    public static boolean hasRecentlyAttachedPreview(long graceMs) {
        if (graceMs <= 0L) {
            return false;
        }
        long last = lastAttachedPreviewUptimeMs;
        if (last <= 0L) {
            return false;
        }
        long elapsed = safeUptimeMillis() - last;
        return elapsed >= 0L && elapsed <= graceMs;
    }

    private static long safeUptimeMillis() {
        try {
            return SystemClock.uptimeMillis();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    /** Immediately collapses the drawer when leaving the Camera screen. */
    public static void collapseDrawerIfExpanded() {
        if (drawerExpanded || drawerProgress > 0f || drawerAnimStartMs > 0L) {
            cancelTrackingOnMainThread();
            resetDrawerImmediate();
            refreshAll();
        }
    }

    /** Immediately hides the cover swipe-down top bar if currently revealed. */
    public static void dismissCoverHeaderIfRevealed() {
        if (coverHeaderRevealed) {
            coverHeaderRevealed = false;
            LocketJsChannel.emit("header", "0", 0.0d);
        }
    }

    /** Clears touch tracking references on Activity pause/destroy to avoid View pinning. */
    public static void clearTouchTracking() {
        coverSwipeTracking = false;
        coverSwipeCanReveal = false;
        coverSwipeConsumed = false;
        coverSwipeViewRef.clear();
        cancelTrackingOnMainThread();
    }

    private static void cancelTrackingOnMainThread() {
        if (isMainThreadSafe()) {
            cancelTracking();
            return;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                new Handler(main).post(LocketGridDrawable::cancelTracking);
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit test without Android Looper.
        }
    }

    private static boolean isMainThreadSafe() {
        try {
            Looper main = Looper.getMainLooper();
            return main != null && Looper.myLooper() == main;
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static void setDrawerExpanded(final View view, final LocketGridDrawable drawable, boolean expanded) {
        if (drawerExpanded == expanded && drawerAnimStartMs == 0L) {
            return;
        }
        if (!areAnimatorsEnabledSafe()) {
            drawerExpanded = expanded;
            drawerAnimFrom = expanded ? 1f : 0f;
            drawerAnimTo = expanded ? 1f : 0f;
            drawerProgress = drawerAnimTo;
            drawerAnimStartMs = 0L;
            if (view != null && drawable != null) {
                drawable.setBounds(0, 0, view.getWidth(), view.getHeight());
                drawable.invalidateSelf();
                view.invalidate();
            }
            return;
        }
        float cur = computeCurrentDrawerProgress();
        drawerExpanded = expanded;
        drawerAnimFrom = cur;
        drawerAnimTo = expanded ? 1f : 0f;
        drawerAnimStartMs = SystemClock.uptimeMillis();
        if (view != null && drawable != null) {
            scheduleDrawerAnimTick(view, drawable);
        }
    }

    private static float computeCurrentDrawerProgress() {
        long start = drawerAnimStartMs;
        if (start <= 0L) {
            return drawerExpanded ? 1f : 0f;
        }
        long elapsed = SystemClock.uptimeMillis() - start;
        if (elapsed >= DRAWER_ANIM_MS) {
            drawerAnimStartMs = 0L;
            drawerProgress = drawerAnimTo;
            return drawerProgress;
        }
        float t = Math.max(0f, Math.min(1f, (float) elapsed / (float) DRAWER_ANIM_MS));
        // Cubic ease-out: 1 - (1 - t)^3
        float inv = 1f - t;
        float eased = 1f - inv * inv * inv;
        drawerProgress = drawerAnimFrom + (drawerAnimTo - drawerAnimFrom) * eased;
        return drawerProgress;
    }

    private static void scheduleDrawerAnimTick(final View v, final LocketGridDrawable d) {
        Runnable tick = d.getOrCreateDrawerAnimTick();
        v.removeCallbacks(tick);
        v.postOnAnimation(tick);
    }

    /**
     * Starts a live self-timer countdown HUD over every attached viewfinder ({@code seconds <= 0}
     * cancels any active countdown). Works even when the composition grid itself is OFF.
     */
    public static void startTimerCountdown(int seconds) {
        if (seconds <= 0) {
            cancelTimerCountdown();
            return;
        }
        int clamped = Math.min(seconds, 60);
        timerDurationMs = clamped * 1000L;
        timerStartMs = SystemClock.uptimeMillis();
        scheduleTimerTickAll();
    }

    /** Immediately clears any active self-timer countdown overlay. */
    public static void cancelTimerCountdown() {
        timerStartMs = 0L;
        timerDurationMs = 0L;
        refreshAll();
    }

    /**
     * Computes countdown display state {@code [remainingSecondsInt, progressFraction0to1]} for
     * {@code nowMs}, or empty array when inactive/expired. Pure helper for deterministic unit tests.
     */
    public static float[] computeCountdownState(long startMs, long durationMs, long nowMs) {
        if (startMs <= 0L || durationMs <= 0L) {
            return new float[0];
        }
        long elapsed = nowMs - startMs;
        if (elapsed < 0L) {
            elapsed = 0L;
        }
        long remaining = durationMs - elapsed;
        if (remaining <= 0L) {
            return new float[0];
        }
        int secCeil = (int) ((remaining + 999L) / 1000L);
        float fraction = (float) remaining / (float) durationMs;
        return new float[]{(float) secCeil, Math.max(0f, Math.min(1f, fraction))};
    }

    private static boolean isTimerActiveNow() {
        long start = timerStartMs;
        long dur = timerDurationMs;
        if (start <= 0L || dur <= 0L) {
            return false;
        }
        long elapsed = SystemClock.uptimeMillis() - start;
        if (elapsed >= dur) {
            timerStartMs = 0L;
            timerDurationMs = 0L;
            return false;
        }
        return true;
    }

    private static void scheduleTimerTickAll() {
        List<View> views;
        List<LocketGridDrawable> drawables;
        synchronized (LOCK) {
            if (ATTACHED.isEmpty()) {
                return;
            }
            views = new ArrayList<>(ATTACHED.size());
            drawables = new ArrayList<>(ATTACHED.size());
            for (WeakHashMap.Entry<View, Attachment> entry : ATTACHED.entrySet()) {
                View v = entry.getKey();
                Attachment att = entry.getValue();
                if (v != null && att != null) {
                    views.add(v);
                    drawables.add(att.drawable);
                }
            }
        }
        for (int i = 0; i < views.size(); i++) {
            final View v = views.get(i);
            final LocketGridDrawable d = drawables.get(i);
            Runnable tick = d.getOrCreateTimerAnimTick();
            v.removeCallbacks(tick);
            v.postOnAnimation(tick);
        }
    }

    /**
     * Returns the ordered list of custom viewfinder icon IDs enabled right now
     * (Exposure, Grid, Timer, Mic, Drafts).
     * Empty when master Pause is ON, master Viewfinder icons is OFF, or every icon toggle is OFF.
     */
    private static int[] resolveVisibleIcons() {
        if (captureStage != STAGE_PRECAPTURE
                || LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.isViewfinderIconsVisible()) {
            return new int[0];
        }
        boolean showExposure = isExposureButtonVisible();
        boolean showGrid = isGridButtonVisible();
        boolean showTimer = isTimerButtonVisible();
        boolean showMic = isMicButtonVisible();
        boolean showDrafts = isDraftsButtonVisible();
        int count = (showExposure ? 1 : 0) + (showGrid ? 1 : 0)
                + (showTimer ? 1 : 0) + (showMic ? 1 : 0) + (showDrafts ? 1 : 0);
        if (count == 0) {
            return new int[0];
        }
        int[] icons = new int[count];
        int idx = 0;
        // Ordered bottom-to-top from the thumb handle: Exposure, Grid, Timer, Mic, Drafts.
        if (showExposure) {
            icons[idx++] = BTN_EXPOSURE;
        }
        if (showGrid) {
            icons[idx++] = BTN_GRID;
        }
        if (showTimer) {
            icons[idx++] = BTN_TIMER;
        }
        if (showMic) {
            icons[idx++] = BTN_MIC;
        }
        if (showDrafts) {
            icons[idx] = BTN_DRAFTS;
        }
        return icons;
    }

    private static boolean isExposureButtonVisible() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                && LocketPatchesSettings.isViewfinderIconsVisible()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.EXPOSURE_QUICK_TOGGLE);
    }

    private static boolean isGridButtonVisible() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                && !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isViewfinderIconsVisible()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.GRID_QUICK_TOGGLE);
    }

    private static boolean isTimerButtonVisible() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                && LocketPatchesSettings.isViewfinderIconsVisible()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TIMER_QUICK_TOGGLE);
    }

    private static boolean isMicButtonVisible() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                && !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isViewfinderIconsVisible()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.MIC_QUICK_TOGGLE);
    }

    private static boolean isDraftsButtonVisible() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.MOMENT_DRAFTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MOMENT_DRAFTS)
                && LocketPatchesSettings.isViewfinderIconsVisible()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DRAFTS_QUICK_TOGGLE);
    }

    private static boolean hasAnyActiveTool(int[] visibleIcons, Context context) {
        for (int icon : visibleIcons) {
            if (icon == BTN_EXPOSURE
                    && LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) != 0) {
                return true;
            }
            if (icon == BTN_GRID
                    && LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                    && LocketPatchesSettings.isEnabled(LocketPatchFeature.CAMERA_GRID_OVERLAY)) {
                return true;
            }
            if (icon == BTN_TIMER) {
                int sec = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC);
                if (sec > 0) {
                    return true;
                }
            }
            if (icon == BTN_MIC && LocketMicrophone.isEffectivelyEnabled(context)) {
                return true;
            }
            if (icon == BTN_DRAFTS && LocketDraftStore.getDraftCountFast() > 0) {
                return true;
            }
        }
        return false;
    }

    /** Triggers the animated golden Tap-to-Focus reticle using normalized 0..1 viewfinder coords. */
    public static void showFocusReticle(float normX, float normY) {
        showFocusReticle(normX, normY, false);
    }

    /** Triggers the animated golden Tap-to-Focus reticle using either React Native DP or normalized 0..1 coords. */
    public static void showFocusReticle(float x, float y, boolean isDp) {
        focusNormX = x;
        focusNormY = y;
        focusIsDp = isDp;
        focusStartMs = SystemClock.uptimeMillis();
        refreshAll();
    }

    /**
     * Returns the ordered list of top-center viewfinder quick-action pill icon IDs enabled right
     * now ({@link #BTN_PILL_BOOKMARKS}, {@link #BTN_PILL_SEARCH}).
     * Empty when master Pause is ON, master action pill is OFF, or every icon toggle is OFF.
     */
    public static int[] resolveTopPillIcons() {
        return resolveTopPillIcons(false);
    }

    static int[] resolveTopPillIcons(boolean coverModeActive) {
        if (coverModeActive
                || LocketPatchesSettings.isPaused()
                || !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SHOW_MOMENT_ACTION_PILL)) {
            return new int[0];
        }
        boolean showBookmarks = LocketPatchesSettings.isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.BOOKMARKS_VAULT)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PILL_SHOW_BOOKMARK_ICON);
        boolean showSearch = LocketPatchesSettings.isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HISTORY_SEARCH_FILTER)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.PILL_SHOW_SEARCH_ICON);
        int count = (showBookmarks ? 1 : 0) + (showSearch ? 1 : 0);
        if (count == 0) {
            return new int[0];
        }
        int[] icons = new int[count];
        int idx = 0;
        if (showBookmarks) {
            icons[idx++] = BTN_PILL_BOOKMARKS;
        }
        if (showSearch) {
            icons[idx] = BTN_PILL_SEARCH;
        }
        return icons;
    }

    private static boolean isTopPillButton(int button) {
        return button == BTN_PILL_BOOKMARKS || button == BTN_PILL_SEARCH;
    }

    /**
     * Intercepts taps/holds on the unified collapsible {@code <} viewfinder drawer and its expanded
     * icon list (plus the top-center quick-action pill) from {@code MainActivity.dispatchTouchEvent}
     * before {@code RNGestureHandlerRootView}.
     * Tapping outside an expanded drawer collapses it smoothly without consuming the touch.
     */
    public static boolean dispatchActivityTouch(Activity activity, MotionEvent event) {
        if (event == null) {
            return false;
        }
        // Run cover swipe-down top bar recognizer BEFORE the visibleIcons.length == 0 early return
        // so it works even when every viewfinder drawer icon is hidden. Never consumes touches.
        handleCoverHeaderSwipeTouch(activity, event);

        int action = event.getActionMasked();
        int[] visibleIcons = resolveVisibleIcons();
        int[] topPillIcons = captureStage != STAGE_MEDIA_SELECTED
                ? resolveTopPillIcons(isCoverModeActiveForPills(activity, null))
                : new int[0];
        if (visibleIcons.length == 0) {
            if (drawerExpanded || drawerProgress > 0f) {
                resetDrawerImmediate();
            }
            if (topPillIcons.length == 0) {
                if (trackingViewRef.get() != null) {
                    cancelTracking();
                }
                return false;
            }
            if (trackingViewRef.get() != null && !isTopPillButton(trackingButton)) {
                cancelTracking();
            }
        }

        float rawX = event.getRawX();
        float rawY = event.getRawY();

        if (action == MotionEvent.ACTION_DOWN) {
            cancelTracking();
            View hitView = null;
            LocketGridDrawable hitDrawable = null;
            int hitButton = BTN_NONE;
            View collapseView = null;
            LocketGridDrawable collapseDrawable = null;

            synchronized (LOCK) {
                if (topPillIcons.length > 0) {
                    for (WeakHashMap.Entry<View, Attachment> entry : ATTACHED.entrySet()) {
                        View v = entry.getKey();
                        Attachment att = entry.getValue();
                        if (v == null || att == null || !isViewLive(v)) {
                            continue;
                        }
                        float liveDensity = att.drawable.resolveLiveDensity(v);
                        float[] topCapsule = computeTopPillRect(
                                v.getWidth(), v.getHeight(), liveDensity, topPillIcons.length);
                        if (isPointInsideUnobstructedCapsule(v, att.drawable, topCapsule, rawX, rawY)) {
                            hitView = v;
                            hitDrawable = att.drawable;
                            hitButton = resolveTopPillHitButton(v, att.drawable, topPillIcons, rawX);
                            break;
                        }
                    }
                }
                if (hitView == null && visibleIcons.length > 0) {
                    for (WeakHashMap.Entry<View, Attachment> entry : ATTACHED.entrySet()) {
                        View v = entry.getKey();
                        Attachment att = entry.getValue();
                        if (v == null || att == null || !isViewLive(v)) {
                            continue;
                        }
                        float liveDensity = att.drawable.resolveLiveDensity(v);
                        if (!drawerExpanded) {
                            float[] anchor = computeDrawerAnchorRect(v.getWidth(), v.getHeight(), liveDensity);
                            if (isPointOnUnobstructedRect(v, att.drawable, anchor, BTN_HIT_HALF_DP, rawX, rawY)) {
                                hitView = v;
                                hitDrawable = att.drawable;
                                hitButton = BTN_DRAWER;
                                break;
                            }
                        } else {
                            float[] capsule = computeDrawerCapsuleRect(
                                    v.getWidth(), v.getHeight(), liveDensity, visibleIcons.length, 1f);
                            if (isPointInsideUnobstructedCapsule(v, att.drawable, capsule, rawX, rawY)) {
                                hitView = v;
                                hitDrawable = att.drawable;
                                hitButton = resolveExpandedHitButton(v, att.drawable, visibleIcons, rawY);
                                break;
                            } else if (collapseView == null) {
                                collapseView = v;
                                collapseDrawable = att.drawable;
                            }
                        }
                    }
                }
            }

            if (hitView == null || hitButton == BTN_NONE) {
                // Tapped outside the expanded capsule: collapse smoothly without consuming the touch!
                if (drawerExpanded && collapseView != null && collapseDrawable != null) {
                    setDrawerExpanded(collapseView, collapseDrawable, false);
                }
                return false;
            }

            final View targetView = hitView;
            final LocketGridDrawable targetDrawable = hitDrawable;
            final int targetButton = hitButton;
            trackingViewRef = new WeakReference<>(targetView);
            trackingDrawableRef = new WeakReference<>(targetDrawable);
            trackingButton = targetButton;
            downRawX = rawX;
            downRawY = rawY;
            longPressTriggered = false;
            targetDrawable.pressedButton = targetButton;
            targetDrawable.invalidateSelf();
            targetView.invalidate();

            if (targetButton == BTN_GRID || targetButton == BTN_TIMER || targetButton == BTN_EXPOSURE) {
                Runnable lp = () -> {
                    if (trackingViewRef.get() != targetView || targetDrawable.pressedButton != targetButton) {
                        return;
                    }
                    longPressTriggered = true;
                    if (targetButton == BTN_GRID) {
                        String current = LocketPatchesSettings.getOptionString(LocketPatchOption.GRID_STYLE);
                        String next = cycleNextStyle(current);
                        LocketPatchesSettings.setOptionString(targetView.getContext(), LocketPatchOption.GRID_STYLE, next);
                        if (!LocketPatchesSettings.isEnabled(LocketPatchFeature.CAMERA_GRID_OVERLAY)) {
                            LocketPatchesSettings.setEnabled(targetView.getContext(), LocketPatchFeature.CAMERA_GRID_OVERLAY, true);
                        }
                        LocketPatchesLogger.debug("Grid", "Viewfinder hold cycled grid style -> " + next);
                    } else if (targetButton == BTN_TIMER) {
                        LocketBridgeDispatcher.cancelTimerCountdown();
                        int current = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC);
                        int lastCustom = LocketPatchesSettings.getLastCustomTimerSec();
                        int next = current > 0 ? 0 : (lastCustom > 0 ? lastCustom : 3);
                        LocketPatchesSettings.setOptionInt(
                                targetView.getContext(), LocketPatchOption.CAMERA_SELF_TIMER_SEC, next);
                        LocketPatchesLogger.debug("Timer", "Viewfinder hold set self-timer -> " + next + "s");
                    } else if (targetButton == BTN_EXPOSURE) {
                        LocketPatchesSettings.setOptionInt(
                                targetView.getContext(),
                                LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS,
                                0);
                        showCustomHud(targetView, targetDrawable, LocketCameraProController.formatEvLabel(0));
                        LocketPatchesLogger.debug("CameraPro", "Viewfinder hold reset EV -> 0.0");
                    }
                    performSafeHaptic(targetView, HapticFeedbackConstants.LONG_PRESS);
                    targetDrawable.pressedButton = BTN_NONE;
                    targetDrawable.invalidateSelf();
                    targetView.invalidate();
                };
                pendingLongPress = lp;
                targetView.postDelayed(lp, LONG_PRESS_MS);
            }
            return true;
        }

        View trackedView = trackingViewRef.get();
        LocketGridDrawable trackedDrawable = trackingDrawableRef.get();
        if (trackedView == null || trackedDrawable == null || trackingButton == BTN_NONE) {
            return false;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            cancelTracking();
            return false;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            float slop = 12f * trackedDrawable.density;
            float dx = rawX - downRawX;
            float dy = rawY - downRawY;
            if ((dx * dx + dy * dy) > (slop * slop)
                    || !isStillInsideTrackedTarget(trackedView, trackedDrawable, trackingButton, visibleIcons, rawX, rawY)) {
                if (pendingLongPress != null) {
                    trackedView.removeCallbacks(pendingLongPress);
                    pendingLongPress = null;
                }
                if (trackedDrawable.pressedButton != BTN_NONE) {
                    trackedDrawable.pressedButton = BTN_NONE;
                    trackedDrawable.invalidateSelf();
                    trackedView.invalidate();
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP) {
            View v = trackedView;
            LocketGridDrawable d = trackedDrawable;
            int btn = trackingButton;
            boolean shouldTap = !longPressTriggered && d.pressedButton == btn
                    && isStillInsideTrackedTarget(v, d, btn, visibleIcons, rawX, rawY);
            cancelTracking();
            if (shouldTap) {
                if (btn == BTN_DRAWER) {
                    boolean nextExpanded = !drawerExpanded;
                    setDrawerExpanded(v, d, nextExpanded);
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    LocketPatchesLogger.debug("Drawer", "Viewfinder drawer -> " + (nextExpanded ? "expanded" : "collapsed"));
                } else if (btn == BTN_GRID) {
                    boolean nextEnabled = !LocketPatchesSettings.isEnabled(LocketPatchFeature.CAMERA_GRID_OVERLAY);
                    LocketPatchesSettings.setEnabled(v.getContext(), LocketPatchFeature.CAMERA_GRID_OVERLAY, nextEnabled);
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    LocketPatchesLogger.debug("Grid", "Viewfinder tap toggled grid -> " + nextEnabled);
                } else if (btn == BTN_TIMER) {
                    if (isTimerActiveNow() || LocketBridgeDispatcher.isTimerCountdownActive()) {
                        LocketBridgeDispatcher.cancelTimerCountdown();
                    }
                    int current = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC);
                    int custom = LocketPatchesSettings.getLastCustomTimerSec();
                    int next = cycleNextTimerSec(current, custom);
                    LocketPatchesSettings.setOptionInt(v.getContext(), LocketPatchOption.CAMERA_SELF_TIMER_SEC, next);
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    LocketPatchesLogger.debug("Timer", "Viewfinder tap cycled self-timer -> " + next + "s");
                } else if (btn == BTN_MIC) {
                    Context ctx = v.getContext();
                    Activity hostActivity = activity != null ? activity : LocketLifecycle.getResumedActivity();
                    Context permCtx = hostActivity != null ? hostActivity : ctx;
                    boolean currentlyEnabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.MICROPHONE_AUDIO);
                    boolean hasPerm = LocketMicrophone.hasPermission(permCtx);
                    if (!currentlyEnabled) {
                        LocketPatchesSettings.setEnabled(ctx, LocketPatchFeature.MICROPHONE_AUDIO, true);
                        LocketMicrophone.requestIfNeeded(hostActivity);
                        refreshAll();
                        showSafeToast(
                                ctx,
                                hasPerm
                                        ? "Mic ON \u2014 next video records audio"
                                        : "Grant Microphone permission to record audio"
                        );
                        LocketPatchesLogger.debug("Mic", "Viewfinder tap enabled mic (hasPerm=" + hasPerm + ")");
                    } else if (!hasPerm) {
                        LocketMicrophone.requestIfNeeded(hostActivity);
                        refreshAll();
                        showSafeToast(ctx, "Grant Microphone permission to record audio");
                        LocketPatchesLogger.debug("Mic", "Viewfinder tap requested RECORD_AUDIO permission");
                    } else {
                        LocketPatchesSettings.setEnabled(ctx, LocketPatchFeature.MICROPHONE_AUDIO, false);
                        refreshAll();
                        showSafeToast(ctx, "Mic OFF \u2014 next video is silent");
                        LocketPatchesLogger.debug("Mic", "Viewfinder tap disabled mic");
                    }
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                } else if (btn == BTN_EXPOSURE) {
                    int currentEv = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS);
                    int nextEv = LocketCameraProController.cycleNextExposureTenths(currentEv);
                    LocketPatchesSettings.setOptionInt(v.getContext(), LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS, nextEv);
                    showCustomHud(v, d, LocketCameraProController.formatEvLabel(nextEv));
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    LocketPatchesLogger.debug("CameraPro", "Viewfinder tap cycled EV -> " + nextEv);
                } else if (btn == BTN_DRAFTS) {
                    setDrawerExpanded(v, d, false);
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    Activity hostActivity = activity != null ? activity : LocketLifecycle.getResumedActivity();
                    if (hostActivity != null) {
                        LocketDraftDialog.show(hostActivity);
                    }
                    LocketPatchesLogger.debug("Drafts", "Viewfinder tap opened Saved Drafts");
                } else if (btn == BTN_PILL_BOOKMARKS) {
                    LocketBridgeDispatcher.dispatch("locket:open:bookmarks_mode");
                    refreshAll();
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    LocketPatchesLogger.debug("Pill", "Viewfinder top pill toggled Bookmarks feed mode");
                } else if (btn == BTN_PILL_SEARCH) {
                    LocketBridgeDispatcher.dispatch("locket:open:history_filter");
                    performSafeHaptic(v, HapticFeedbackConstants.KEYBOARD_TAP);
                    LocketPatchesLogger.debug("Pill", "Viewfinder top pill opened History search & filter");
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_CANCEL) {
            cancelTracking();
            return true;
        }

        return true;
    }

    private static void cancelTracking() {
        View trackedView = trackingViewRef.get();
        LocketGridDrawable trackedDrawable = trackingDrawableRef.get();
        if (trackedView != null && pendingLongPress != null) {
            trackedView.removeCallbacks(pendingLongPress);
        }
        pendingLongPress = null;
        if (trackedDrawable != null && trackedDrawable.pressedButton != BTN_NONE) {
            trackedDrawable.pressedButton = BTN_NONE;
            trackedDrawable.invalidateSelf();
            if (trackedView != null) {
                trackedView.invalidate();
            }
        }
        trackingViewRef.clear();
        trackingDrawableRef.clear();
        trackingButton = BTN_NONE;
        longPressTriggered = false;
    }

    static boolean isCoverLayoutEnabled() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.COVER_SCREEN_LAYOUT)
                && LocketPatchesSettings.isActive(LocketPatchFeature.COVER_SCREEN_LAYOUT);
    }

    private static boolean isCoverSwipeHeaderEnabled() {
        return isCoverLayoutEnabled()
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.COVER_SCREEN_SWIPE_DOWN_HEADER);
    }

    private static boolean isCoverModeActiveForPills(Activity activity, View fallbackView) {
        if (!isCoverLayoutEnabled()) {
            return false;
        }
        Activity hostActivity = activity != null ? activity : LocketLifecycle.getResumedActivity();
        return isActivityInCoverMode(hostActivity, fallbackView);
    }

    private static boolean isActivityInCoverMode(Activity activity, View fallbackView) {
        Context ctx = activity != null ? activity : (fallbackView != null ? fallbackView.getContext() : null);
        if (ctx == null || ctx.getResources() == null) {
            return false;
        }
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        float d = dm.density > 0f ? dm.density : 1f;
        float wPx = dm.widthPixels;
        float hPx = dm.heightPixels;
        if (activity != null && activity.getWindow() != null) {
            View decor = activity.getWindow().getDecorView();
            if (decor != null && decor.getWidth() > 0 && decor.getHeight() > 0) {
                wPx = decor.getWidth();
                hPx = decor.getHeight();
            }
        }
        String mode = LocketPatchesSettings.getOptionString(LocketPatchOption.COVER_SCREEN_MODE);
        return isCoverWindowMetrics(mode, wPx / d, hPx / d);
    }

    @SuppressWarnings("deprecation")
    private static float resolveStatusBarTopPx(Activity activity, float density) {
        if (activity == null || activity.getWindow() == null) {
            return 0f;
        }
        View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return 0f;
        }
        Rect frame = new Rect();
        decor.getWindowVisibleDisplayFrame(frame);
        int sysTop = 0;
        int cutoutTop = 0;
        WindowInsets rootInsets = decor.getRootWindowInsets();
        if (rootInsets != null) {
            sysTop = rootInsets.getSystemWindowInsetTop();
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout cutout = rootInsets.getDisplayCutout();
                if (cutout != null) {
                    cutoutTop = cutout.getSafeInsetTop();
                }
            }
        }
        return computeCoverStatusBarTopPx(frame.top, sysTop, cutoutTop, density);
    }

    /** Pure top-inset resolver combining visible frame, system window insets, and display cutout. */
    static float computeCoverStatusBarTopPx(int frameTop, int sysInsetTop, int cutoutTop, float density) {
        float d = density > 0f ? density : 1f;
        int cap = Math.round(96f * d);
        int best = 0;
        if (frameTop > best && frameTop < cap) {
            best = frameTop;
        }
        if (sysInsetTop > best && sysInsetTop < cap) {
            best = sysInsetTop;
        }
        if (cutoutTop > best && cutoutTop < cap) {
            best = cutoutTop;
        }
        return best;
    }

    /**
     * Pure gate deciding whether to track a touch for the cover swipe-down top bar:
     * revealing requires an unobstructed live PreviewView hit, while dismissal tracks anywhere on
     * screen so tapping History / right rail / outside area never leaves the header stuck open.
     */
    static boolean shouldTrackCoverHeaderTouch(boolean currentlyRevealed, boolean hitUnobstructedPreview) {
        return currentlyRevealed || hitUnobstructedPreview;
    }

    private static void handleCoverHeaderSwipeTouch(Activity activity, MotionEvent event) {
        int action = event.getActionMasked();
        float rawX = event.getRawX();
        float rawY = event.getRawY();

        if (action == MotionEvent.ACTION_DOWN) {
            coverSwipeTracking = false;
            coverSwipeCanReveal = false;
            coverSwipeConsumed = false;
            coverSwipeViewRef.clear();

            if (!isCoverSwipeHeaderEnabled() || captureStage != STAGE_PRECAPTURE) {
                dismissCoverHeaderIfRevealed();
                return;
            }

            View hitPreview = null;
            float liveDensity = 0f;
            synchronized (LOCK) {
                for (WeakHashMap.Entry<View, Attachment> entry : ATTACHED.entrySet()) {
                    View v = entry.getKey();
                    Attachment att = entry.getValue();
                    if (v == null || att == null || !isViewLive(v)) {
                        continue;
                    }
                    Rect vis = new Rect();
                    if (!v.getGlobalVisibleRect(vis) || !vis.contains(Math.round(rawX), Math.round(rawY))) {
                        continue;
                    }
                    if (isCoveredByHigherSibling(v, rawX, rawY)) {
                        continue;
                    }
                    hitPreview = v;
                    liveDensity = att.drawable.resolveLiveDensity(v);
                    break;
                }
            }

            if (!shouldTrackCoverHeaderTouch(coverHeaderRevealed, hitPreview != null)) {
                return;
            }
            if (!isActivityInCoverMode(activity, hitPreview)) {
                dismissCoverHeaderIfRevealed();
                return;
            }

            if (liveDensity <= 0f && activity != null && activity.getResources() != null) {
                liveDensity = activity.getResources().getDisplayMetrics().density;
            }

            coverSwipeTracking = true;
            coverSwipeCanReveal = (hitPreview != null);
            coverSwipeConsumed = false;
            coverSwipeDownX = rawX;
            coverSwipeDownY = rawY;
            coverSwipeDensity = liveDensity > 0f ? liveDensity : 1f;
            coverSwipeStatusTopPx = resolveStatusBarTopPx(activity, coverSwipeDensity);
            coverSwipeViewRef = new WeakReference<>(hitPreview);
            return;
        }

        if (!coverSwipeTracking) {
            return;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL) {
            coverSwipeTracking = false;
            coverSwipeCanReveal = false;
            coverSwipeConsumed = false;
            coverSwipeViewRef.clear();
            return;
        }

        if (action == MotionEvent.ACTION_MOVE && !coverSwipeConsumed) {
            float dxDp = (rawX - coverSwipeDownX) / coverSwipeDensity;
            float dyDp = (rawY - coverSwipeDownY) / coverSwipeDensity;
            int swipeAction = evaluateCoverHeaderSwipe(dxDp, dyDp, coverHeaderRevealed);
            if (swipeAction == COVER_SWIPE_ACTION_REVEAL && coverSwipeCanReveal) {
                coverSwipeConsumed = true;
                coverHeaderRevealed = true;
                LocketJsChannel.emit("header", "1", 1.0d);
                View target = coverSwipeViewRef.get();
                if (target != null) {
                    performSafeHaptic(target, HapticFeedbackConstants.KEYBOARD_TAP);
                }
                LocketPatchesLogger.debug("CoverHeader", "Swipe-down revealed cover top bar");
            } else if (swipeAction == COVER_SWIPE_ACTION_HIDE) {
                coverSwipeConsumed = true;
                coverHeaderRevealed = false;
                LocketJsChannel.emit("header", "0", 0.0d);
                LocketPatchesLogger.debug("CoverHeader", "Swipe dismissed cover top bar");
            }
            return;
        }

        if (action == MotionEvent.ACTION_UP) {
            if (!coverSwipeConsumed && shouldDismissCoverHeaderOnOutsideTap(
                    coverHeaderRevealed,
                    coverSwipeDownY,
                    rawY,
                    coverSwipeDownX,
                    rawX,
                    coverSwipeStatusTopPx,
                    coverSwipeDensity
            )) {
                coverHeaderRevealed = false;
                LocketJsChannel.emit("header", "0", 0.0d);
                LocketPatchesLogger.debug("CoverHeader", "Outside tap dismissed cover top bar");
            }
            coverSwipeTracking = false;
            coverSwipeCanReveal = false;
            coverSwipeConsumed = false;
            coverSwipeViewRef.clear();
        }
    }

    /** Pure cover-screen window classifier mirroring CoverScreenRewriter's useDimensions threshold. */
    static boolean isCoverWindowMetrics(String mode, float widthDp, float heightDp) {
        if ("off".equals(mode)) {
            return false;
        }
        if ("always".equals(mode)) {
            return true;
        }
        return widthDp > 0f && heightDp > 0f && ((heightDp / widthDp) < 1.35f || heightDp < 560f);
    }

    /**
     * Pure directional swipe classifier for the cover viewfinder top-bar reveal/dismiss gesture.
     * Downward drag > 44dp (vertical ratio > 1.4x) reveals; while revealed, either an upward drag
     * > 36dp (vertical ratio > 1.4x) or a horizontal pager swipe > 36dp (|dx| > |dy|) hides so
     * swiping left/right to Chat or Polls dismisses the static backdrop bar cleanly. Upward and
     * horizontal swipes when hidden never trigger so History, Chat, and Polls open natively.
     */
    static int evaluateCoverHeaderSwipe(float dxDp, float dyDp, boolean currentlyRevealed) {
        float absDx = Math.abs(dxDp);
        if (!currentlyRevealed) {
            if (dyDp > COVER_SWIPE_REVEAL_DP && dyDp > absDx * COVER_SWIPE_DIRECTION_RATIO) {
                return COVER_SWIPE_ACTION_REVEAL;
            }
            return COVER_SWIPE_ACTION_NONE;
        }
        float absDy = Math.abs(dyDp);
        if (dyDp < -COVER_SWIPE_HIDE_DP && absDy > absDx * COVER_SWIPE_DIRECTION_RATIO) {
            return COVER_SWIPE_ACTION_HIDE;
        }
        if (absDx > COVER_SWIPE_HIDE_DP && absDx > absDy) {
            return COVER_SWIPE_ACTION_HIDE;
        }
        return COVER_SWIPE_ACTION_NONE;
    }

    /** Pure outside-tap classifier: tapping below the revealed 64dp top bar dismisses it cleanly. */
    static boolean shouldDismissCoverHeaderOnOutsideTap(
            boolean currentlyRevealed,
            float downRawY,
            float upRawY,
            float downRawX,
            float upRawX,
            float statusBarTopPx,
            float density
    ) {
        if (!currentlyRevealed) {
            return false;
        }
        float d = density > 0f ? density : 1f;
        float barBottom = statusBarTopPx + COVER_HEADER_BAR_HEIGHT_DP * d;
        if (downRawY <= barBottom) {
            return false;
        }
        float dx = upRawX - downRawX;
        float dy = upRawY - downRawY;
        float slop = COVER_TAP_SLOP_DP * d;
        return (dx * dx + dy * dy) <= (slop * slop);
    }

    private static boolean isViewLive(View v) {
        return v.isAttachedToWindow() && v.isShown() && v.getWidth() > 0 && v.getHeight() > 0;
    }

    private static int resolveExpandedHitButton(
            View previewView,
            LocketGridDrawable drawable,
            int[] visibleIcons,
            float rawY
    ) {
        int[] loc = new int[2];
        previewView.getLocationOnScreen(loc);
        float localY = rawY - loc[1];
        float w = previewView.getWidth();
        float h = previewView.getHeight();
        float d = drawable.density;
        float s = computeDrawerLayoutScale(h, d, visibleIcons.length);

        float[] handleRect = computeDrawerHandleRect(w, h, d, visibleIcons.length, 1f);
        if (handleRect.length == 4 && localY >= handleRect[1] - DRAWER_DIVIDER_H_DP * 0.5f * d * s) {
            return BTN_DRAWER;
        }
        int bestBtn = BTN_DRAWER;
        float bestDist = Float.MAX_VALUE;
        for (int i = 0; i < visibleIcons.length; i++) {
            float[] r = computeDrawerIconRect(w, h, d, i, visibleIcons.length, 1f);
            if (r.length == 4) {
                float cy = (r[1] + r[3]) * 0.5f;
                float dist = Math.abs(localY - cy);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestBtn = visibleIcons[i];
                }
            }
        }
        return bestBtn;
    }

    private static int resolveTopPillHitButton(
            View previewView,
            LocketGridDrawable drawable,
            int[] topPillIcons,
            float rawX
    ) {
        int[] loc = new int[2];
        previewView.getLocationOnScreen(loc);
        float localX = rawX - loc[0];
        float w = previewView.getWidth();
        float h = previewView.getHeight();
        float d = drawable.density;
        int bestBtn = topPillIcons[0];
        float bestDist = Float.MAX_VALUE;
        for (int i = 0; i < topPillIcons.length; i++) {
            float[] r = computeTopPillIconRect(w, h, d, i, topPillIcons.length);
            if (r.length == 4) {
                float cx = (r[0] + r[2]) * 0.5f;
                float dist = Math.abs(localX - cx);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestBtn = topPillIcons[i];
                }
            }
        }
        return bestBtn;
    }

    private static boolean isStillInsideTrackedTarget(
            View previewView,
            LocketGridDrawable drawable,
            int button,
            int[] visibleIcons,
            float rawX,
            float rawY
    ) {
        int w = previewView.getWidth();
        int h = previewView.getHeight();
        if (w <= 0 || h <= 0) {
            return false;
        }
        int[] loc = new int[2];
        previewView.getLocationOnScreen(loc);
        float d = drawable.density;
        if (isTopPillButton(button)) {
            int[] topIcons = resolveTopPillIcons(isCoverModeActiveForPills(null, previewView));
            if (topIcons.length == 0) {
                return false;
            }
            float[] topCapsule = computeTopPillRect(w, h, d, topIcons.length);
            return isRawPointInRect(loc, topCapsule, CAPSULE_HIT_PAD_DP * d, rawX, rawY);
        }
        if (!drawerExpanded) {
            float[] anchor = computeDrawerAnchorRect(w, h, d);
            if (anchor.length < 4) {
                return false;
            }
            float cx = loc[0] + (anchor[0] + anchor[2]) * 0.5f;
            float cy = loc[1] + (anchor[1] + anchor[3]) * 0.5f;
            float half = BTN_HIT_HALF_DP * d;
            return Math.abs(rawX - cx) <= half && Math.abs(rawY - cy) <= half;
        }
        float[] capsule = computeDrawerCapsuleRect(w, h, d, visibleIcons.length, 1f);
        return isRawPointInRect(loc, capsule, CAPSULE_HIT_PAD_DP * d, rawX, rawY);
    }

    private static boolean isRawPointInRect(int[] loc, float[] rect, float pad, float rawX, float rawY) {
        if (rect.length < 4) {
            return false;
        }
        return rawX >= loc[0] + rect[0] - pad && rawX <= loc[0] + rect[2] + pad
                && rawY >= loc[1] + rect[1] - pad && rawY <= loc[1] + rect[3] + pad;
    }

    private static boolean isPointOnUnobstructedRect(
            View previewView,
            LocketGridDrawable drawable,
            float[] rect,
            float hitHalfDp,
            float rawX,
            float rawY
    ) {
        if (rect.length < 4) {
            return false;
        }
        int[] loc = new int[2];
        previewView.getLocationOnScreen(loc);
        float cxScreen = loc[0] + (rect[0] + rect[2]) * 0.5f;
        float cyScreen = loc[1] + (rect[1] + rect[3]) * 0.5f;
        float half = hitHalfDp * drawable.density;
        if (Math.abs(rawX - cxScreen) > half || Math.abs(rawY - cyScreen) > half) {
            return false;
        }
        Rect vis = new Rect();
        if (!previewView.getGlobalVisibleRect(vis) || !vis.contains(Math.round(cxScreen), Math.round(cyScreen))) {
            return false;
        }
        return !isCoveredByHigherSibling(previewView, cxScreen, cyScreen);
    }

    private static boolean isPointInsideUnobstructedCapsule(
            View previewView,
            LocketGridDrawable drawable,
            float[] capsule,
            float rawX,
            float rawY
    ) {
        if (capsule.length < 4) {
            return false;
        }
        int[] loc = new int[2];
        previewView.getLocationOnScreen(loc);
        float pad = CAPSULE_HIT_PAD_DP * drawable.density;
        if (rawX < loc[0] + capsule[0] - pad || rawX > loc[0] + capsule[2] + pad
                || rawY < loc[1] + capsule[1] - pad || rawY > loc[1] + capsule[3] + pad) {
            return false;
        }
        Rect vis = new Rect();
        if (!previewView.getGlobalVisibleRect(vis) || !vis.contains(Math.round(rawX), Math.round(rawY))) {
            return false;
        }
        return !isCoveredByHigherSibling(previewView, rawX, rawY);
    }

    private static void performSafeHaptic(View view, int feedbackConstant) {
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.DISABLE_HAPTICS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.DISABLE_HAPTICS)) {
            return;
        }
        try {
            view.performHapticFeedback(feedbackConstant);
        } catch (RuntimeException ignored) {
            // Haptics unavailable.
        }
    }

    private static void showSafeToast(Context context, String message) {
        if (context == null || message == null) {
            return;
        }
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (RuntimeException ignored) {
            // Toast unavailable (e.g. headless unit test).
        }
    }

    private Context resolveDrawableContext() {
        Context ctx = hostContextRef != null ? hostContextRef.get() : null;
        if (ctx != null) {
            return ctx;
        }
        ctx = LocketLifecycle.getResumedActivity();
        if (ctx != null) {
            return ctx;
        }
        return LocketJsChannel.resolveAppContext();
    }

    /**
     * Checks whether any visible sibling view painted *above* [previewView] in z-order renders an
     * opaque surface or media view (e.g. {@code PostcaptureMediaPreview} or an in-window sheet)
     * over {@code (screenX, screenY)}. Transparent overlay containers are ignored.
     */
    private static boolean isCoveredByHigherSibling(View previewView, float screenX, float screenY) {
        int[] loc = new int[2];
        View curr = previewView;
        ViewParent parent = curr.getParent();
        while (parent instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) parent;
            int idx = vg.indexOfChild(curr);
            int count = vg.getChildCount();
            for (int i = idx + 1; i < count; i++) {
                View sib = vg.getChildAt(i);
                if (sib != null && hasOpaqueCoverAt(sib, screenX, screenY, loc)) {
                    return true;
                }
            }
            curr = vg;
            parent = vg.getParent();
        }
        return false;
    }

    private static boolean hasOpaqueCoverAt(View view, float screenX, float screenY, int[] loc) {
        if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.05f
                || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return false;
        }
        view.getLocationOnScreen(loc);
        if (screenX < loc[0] || screenX > loc[0] + view.getWidth()
                || screenY < loc[1] || screenY > loc[1] + view.getHeight()) {
            return false;
        }
        if (view instanceof ImageView || view instanceof TextureView || view instanceof SurfaceView) {
            return true;
        }
        Drawable bg = view.getBackground();
        if (bg != null) {
            if (bg instanceof ColorDrawable) {
                int alpha = (((ColorDrawable) bg).getColor() >>> 24) & 0xff;
                if (alpha >= 40) {
                    return true;
                }
            } else if (bg.getAlpha() >= 40) {
                return true;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View child = vg.getChildAt(i);
                if (child != null && hasOpaqueCoverAt(child, screenX, screenY, loc)) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // Pure layout & cycling math helpers (deterministic unit tests)
    // =========================================================================

    private static boolean isCompactViewfinder(float height, float density) {
        float d = density > 0f ? density : 1f;
        return height > 0f && (height / d) <= COMPACT_VIEWFINDER_MAX_DP;
    }

    private static boolean isTightViewfinder(float height, float density) {
        float d = density > 0f ? density : 1f;
        return height > 0f && (height / d) <= TIGHT_VIEWFINDER_MAX_DP;
    }

    static float resolveDrawerRightDp(float height, float density) {
        if (isTightViewfinder(height, density)) {
            return TIGHT_DRAWER_RIGHT_DP;
        }
        return isCompactViewfinder(height, density) ? COMPACT_DRAWER_RIGHT_DP : DRAWER_RIGHT_DP;
    }

    static float resolveDrawerBottomDp(float height, float density) {
        return isCompactViewfinder(height, density) ? COMPACT_DRAWER_BOTTOM_DP : DRAWER_BOTTOM_DP;
    }

    static float resolveDrawerCollapsedSizeDp(float height, float density) {
        return isTightViewfinder(height, density) ? TIGHT_BTN_SIZE_DP : BTN_SIZE_DP;
    }

    /**
     * Computes the collapsed {@code ^} drawer anchor bounds {@code [left, top, right, bottom]}
     * in the bottom-right corner ({@code right: 24dp, bottom: 17dp, size: 34dp} on normal
     * viewfinders; {@code right: 14dp, bottom: 12dp, size: 34dp} on {@code 226..260dp} cover
     * viewfinders; and {@code right: 8dp, bottom: 12dp, size: 28dp} on {@code <= 225dp} tight
     * cover viewfinders so the collapsed pill stays clear of the centered Photo/Video toggle while
     * preserving the full {@code 48dp x 48dp} touch hit target).
     */
    public static float[] computeDrawerAnchorRect(float width, float height, float density) {
        float d = density > 0f ? density : 1f;
        float sizeDp = resolveDrawerCollapsedSizeDp(height, d);
        float size = sizeDp * d;
        float rightDp = resolveDrawerRightDp(height, d);
        float bottomDp = resolveDrawerBottomDp(height, d);
        float minH = (bottomDp + sizeDp + DRAWER_TOP_CLEARANCE_DP) * d;
        if (width < size * 2f || height < minH) {
            return new float[0];
        }
        float right = width - rightDp * d;
        float bottom = height - bottomDp * d;
        return new float[]{right - size, bottom - size, right, bottom};
    }

    /**
     * Computes the uniform vertical layout scale factor {@code s} ({@code 0.40f..1.0f} on compact
     * {@code <= 260dp} cover-screen viewfinders, {@code 0.55f..1.0f} above) applied to drawer
     * padding, icon slots, gaps, divider, and expanded handle slot so a multi-icon drawer fits
     * cleanly below Locket's top-right Zoom pill without clipping, while keeping {@code >= 356dp}
     * geometry 100% unchanged.
     */
    public static float computeDrawerLayoutScale(float height, float density, int iconCount) {
        if (iconCount <= 0) {
            return 1f;
        }
        float d = density > 0f ? density : 1f;
        float unscaledFullH = (DRAWER_PAD_V_DP * 2f
                + iconCount * DRAWER_ICON_SIZE_DP
                + Math.max(0, iconCount - 1) * DRAWER_ICON_GAP_DP
                + DRAWER_DIVIDER_H_DP
                + DRAWER_ICON_SIZE_DP) * d;
        float bottomDp = resolveDrawerBottomDp(height, d);
        float maxH = height - (bottomDp + DRAWER_TOP_CLEARANCE_DP) * d;
        if (unscaledFullH <= 0f || unscaledFullH <= maxH) {
            return 1f;
        }
        float minScale = isCompactViewfinder(height, d) ? DRAWER_COMPACT_MIN_SCALE : 0.55f;
        return Math.max(minScale, maxH / unscaledFullH);
    }

    /**
     * Computes the animated vertical drawer capsule bounds {@code [left, top, right, bottom]}
     * expanding upward from the bottom-right {@code ^} anchor as {@code progress} moves {@code 0 -> 1}.
     */
    public static float[] computeDrawerCapsuleRect(
            float width,
            float height,
            float density,
            int iconCount,
            float progress
    ) {
        if (iconCount <= 0) {
            return new float[0];
        }
        float[] anchor = computeDrawerAnchorRect(width, height, density);
        if (anchor.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float p = Math.max(0f, Math.min(1f, progress));
        float s = computeDrawerLayoutScale(height, d, iconCount);
        float collapsedW = resolveDrawerCollapsedSizeDp(height, d) * d;
        float collapsedH = collapsedW;
        float fullW = s < 0.999f
                ? Math.max(DRAWER_COMPACT_MIN_W_DP * d, DRAWER_CAPSULE_W_DP * d * s)
                : DRAWER_CAPSULE_W_DP * d;
        float padV = DRAWER_PAD_V_DP * d * s;
        float iconSize = DRAWER_ICON_SIZE_DP * d * s;
        float iconGap = DRAWER_ICON_GAP_DP * d * s;
        float dividerH = DRAWER_DIVIDER_H_DP * d * s;
        float fullH = Math.max(
                collapsedH,
                padV * 2f
                        + iconCount * iconSize
                        + Math.max(0, iconCount - 1) * iconGap
                        + dividerH
                        + iconSize
        );

        float curW = collapsedW + (fullW - collapsedW) * p;
        float curH = collapsedH + (fullH - collapsedH) * p;
        float cx = (anchor[0] + anchor[2]) * 0.5f;
        float maxRight = width - DRAWER_EDGE_MIN_MARGIN_DP * d;
        if (cx + curW * 0.5f > maxRight) {
            cx = maxRight - curW * 0.5f;
        }
        float bottom = anchor[3];
        return new float[]{cx - curW * 0.5f, bottom - curH, cx + curW * 0.5f, bottom};
    }

    /**
     * Computes the {@code iconIndex}-th custom icon slot rect {@code [left, top, right, bottom]}
     * inside the expanded vertical drawer capsule ({@code iconIndex = 0} sits directly above the
     * bottom {@code v} handle; higher indices stack upward toward the top of the capsule).
     */
    public static float[] computeDrawerIconRect(
            float width,
            float height,
            float density,
            int iconIndex,
            int iconCount,
            float progress
    ) {
        if (iconIndex < 0 || iconIndex >= iconCount) {
            return new float[0];
        }
        float[] capsule = computeDrawerCapsuleRect(width, height, density, iconCount, progress);
        if (capsule.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float s = computeDrawerLayoutScale(height, d, iconCount);
        float padV = DRAWER_PAD_V_DP * d * s;
        float iconSize = DRAWER_ICON_SIZE_DP * d * s;
        float iconGap = DRAWER_ICON_GAP_DP * d * s;
        int distFromTopIdx = (iconCount - 1) - iconIndex;
        float top = capsule[1] + padV + distFromTopIdx * (iconSize + iconGap);
        float cx = (capsule[0] + capsule[2]) * 0.5f;
        return new float[]{cx - iconSize * 0.5f, top, cx + iconSize * 0.5f, top + iconSize};
    }

    /** Computes the bottom {@code ^} / {@code v} collapse handle slot inside the vertical capsule. */
    static float[] computeDrawerHandleRect(
            float width,
            float height,
            float density,
            int iconCount,
            float progress
    ) {
        float[] capsule = computeDrawerCapsuleRect(width, height, density, iconCount, progress);
        if (capsule.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float p = Math.max(0f, Math.min(1f, progress));
        float s = computeDrawerLayoutScale(height, d, iconCount);
        float collapsedSize = resolveDrawerCollapsedSizeDp(height, d) * d;
        float expandedSize = DRAWER_ICON_SIZE_DP * d * s;
        float size = collapsedSize + (expandedSize - collapsedSize) * p;
        float padB = DRAWER_PAD_V_DP * d * s * p;
        float bottom = capsule[3] - padB;
        float cx = (capsule[0] + capsule[2]) * 0.5f;
        return new float[]{cx - size * 0.5f, bottom - size, cx + size * 0.5f, bottom};
    }

    /**
     * Computes the top-center viewfinder quick-action pill capsule bounds
     * {@code [left, top, right, bottom]} centered horizontally at {@code width * 0.5f} and
     * {@code top = 24dp} (34dp tall, matching Flash & Zoom alignment), clamped within {@code [8dp, width - 8dp]}.
     */
    static float[] computeTopPillRect(float width, float height, float density, int iconCount) {
        if (width <= 0f || height <= 0f || iconCount <= 0) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float iconSize = TOP_PILL_ICON_SIZE_DP * d;
        float gap = TOP_PILL_GAP_DP * d;
        float padH = TOP_PILL_PAD_H_DP * d;
        float padV = TOP_PILL_PAD_V_DP * d;
        float pillW = padH * 2f + iconCount * iconSize + Math.max(0, iconCount - 1) * gap;
        float pillH = padV * 2f + iconSize;
        float margin = TOP_PILL_MARGIN_DP * d;
        float left = width * 0.5f - pillW * 0.5f;
        float right = left + pillW;
        if (pillW > width - 2f * margin) {
            left = Math.max(0f, (width - pillW) * 0.5f);
            right = Math.min(width, left + pillW);
        } else if (left < margin) {
            left = margin;
            right = left + pillW;
        } else if (right > width - margin) {
            right = width - margin;
            left = right - pillW;
        }
        float top = TOP_PILL_TOP_DP * d;
        return new float[]{left, top, right, top + pillH};
    }

    /**
     * Computes the {@code index}-th icon slot bounds {@code [left, top, right, bottom]} inside the
     * top-center viewfinder quick-action pill.
     */
    static float[] computeTopPillIconRect(
            float width,
            float height,
            float density,
            int index,
            int iconCount
    ) {
        if (index < 0 || index >= iconCount) {
            return new float[0];
        }
        float[] pill = computeTopPillRect(width, height, density, iconCount);
        if (pill.length < 4) {
            return new float[0];
        }
        float d = density > 0f ? density : 1f;
        float padH = TOP_PILL_PAD_H_DP * d;
        float padV = TOP_PILL_PAD_V_DP * d;
        float iconSize = TOP_PILL_ICON_SIZE_DP * d;
        float gap = TOP_PILL_GAP_DP * d;
        float left = pill[0] + padH + index * (iconSize + gap);
        float top = pill[1] + padV;
        return new float[]{left, top, left + iconSize, top + iconSize};
    }

    /** Legacy bottom-right single-button geometry helper retained for unit-test compatibility. */
    public static float[] computeQuickButtonRect(float width, float height, float density) {
        float d = density > 0f ? density : 1f;
        float size = BTN_SIZE_DP * d;
        if (width < size * 2f || height < size * 2f) {
            return new float[0];
        }
        float right = width - BTN_RIGHT_DP * d;
        float bottom = height - BTN_BOTTOM_DP * d;
        return new float[]{right - size, bottom - size, right, bottom};
    }

    /** Legacy bottom-left single-button geometry helper retained for unit-test compatibility. */
    public static float[] computeTimerButtonRect(float width, float height, float density) {
        float d = density > 0f ? density : 1f;
        float size = BTN_SIZE_DP * d;
        if (width < size * 4f || height < size * 2f) {
            return new float[0];
        }
        float left = BTN_LEFT_DP * d;
        float bottom = height - BTN_BOTTOM_DP * d;
        return new float[]{left, bottom - size, left + size, bottom};
    }

    /**
     * Cycles self-timer durations across {@code 0 -> 3 -> 5 -> 10} merged in ascending order with
     * an optional custom duration {@code customSec} ({@code 1..60}), wrapping back to {@code 0}.
     */
    public static int cycleNextTimerSec(int current, int customSec) {
        int clampedCurrent = Math.max(0, Math.min(current, 60));
        int clampedCustom = (customSec > 0 && customSec <= 60
                && customSec != 3 && customSec != 5 && customSec != 10)
                ? customSec : 0;

        int[] stops;
        if (clampedCustom > 0) {
            stops = new int[TIMER_BASE_STOPS.length + 1];
            int idx = 0;
            boolean inserted = false;
            for (int base : TIMER_BASE_STOPS) {
                if (!inserted && clampedCustom < base) {
                    stops[idx++] = clampedCustom;
                    inserted = true;
                }
                stops[idx++] = base;
            }
            if (!inserted) {
                stops[idx] = clampedCustom;
            }
        } else {
            stops = TIMER_BASE_STOPS;
        }

        for (int stop : stops) {
            if (stop > clampedCurrent) {
                return stop;
            }
        }
        return 0;
    }

    /** Cycles self-timer presets in order: {@code 0 -> 3 -> 5 -> 10 -> 0}. */
    public static String cycleNextTimerSec(String current) {
        return Integer.toString(cycleNextTimerSec(normalizeTimerSecInt(current), 0));
    }

    public static int normalizeTimerSecInt(String raw) {
        if (raw == null) {
            return 0;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return Math.max(0, Math.min(val, 60));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static String normalizeTimerSec(String raw) {
        return Integer.toString(normalizeTimerSecInt(raw));
    }

    /** Cycles composition grid styles in order: {@code thirds -> grid4 -> golden -> crosshair -> thirds}. */
    public static String cycleNextStyle(String current) {
        String normalized = normalizeStyle(current);
        for (int i = 0; i < STYLE_ORDER.length; i++) {
            if (STYLE_ORDER[i].equals(normalized)) {
                return STYLE_ORDER[(i + 1) % STYLE_ORDER.length];
            }
        }
        return STYLE_THIRDS;
    }

    /**
     * Computes line segment endpoints {@code [x0, y0, x1, y1, ...]} for [style] inside a
     * {@code width x height} viewport. Pure math helper for deterministic unit testing.
     */
    public static float[] computeGuideSegments(String style, float width, float height) {
        if (width <= 0f || height <= 0f) {
            return new float[0];
        }
        String resolved = normalizeStyle(style);
        if (STYLE_GRID4.equals(resolved)) {
            return new float[]{
                    width * 0.25f, 0f, width * 0.25f, height,
                    width * 0.50f, 0f, width * 0.50f, height,
                    width * 0.75f, 0f, width * 0.75f, height,
                    0f, height * 0.25f, width, height * 0.25f,
                    0f, height * 0.50f, width, height * 0.50f,
                    0f, height * 0.75f, width, height * 0.75f,
            };
        }
        if (STYLE_GOLDEN.equals(resolved)) {
            float x1 = width * GOLDEN_LOWER;
            float x2 = width * GOLDEN_UPPER;
            float y1 = height * GOLDEN_LOWER;
            float y2 = height * GOLDEN_UPPER;
            return new float[]{
                    x1, 0f, x1, height,
                    x2, 0f, x2, height,
                    0f, y1, width, y1,
                    0f, y2, width, y2,
            };
        }
        if (STYLE_CROSSHAIR.equals(resolved)) {
            float cx = width * 0.5f;
            float cy = height * 0.5f;
            float arm = Math.min(width, height) * 0.14f;
            float gap = Math.min(width, height) * 0.025f;
            return new float[]{
                    cx - arm, cy, cx - gap, cy,
                    cx + gap, cy, cx + arm, cy,
                    cx, cy - arm, cx, cy - gap,
                    cx, cy + gap, cx, cy + arm,
            };
        }
        // Default: Rule of thirds (3x3)
        float x1 = width / 3f;
        float x2 = width * 2f / 3f;
        float y1 = height / 3f;
        float y2 = height * 2f / 3f;
        return new float[]{
                x1, 0f, x1, height,
                x2, 0f, x2, height,
                0f, y1, width, y1,
                0f, y2, width, y2,
        };
    }

    public static String normalizeStyle(String raw) {
        if (STYLE_GRID4.equals(raw) || STYLE_GOLDEN.equals(raw) || STYLE_CROSSHAIR.equals(raw)) {
            return raw;
        }
        return STYLE_THIRDS;
    }

    // =========================================================================
    // Rendering
    // =========================================================================

    @Override
    public void draw(Canvas canvas) {
        View host = hostViewRef != null ? hostViewRef.get() : null;
        resolveLiveDensity(host);
        if (LocketPatchesSettings.isPaused() || captureStage == STAGE_MEDIA_SELECTED) {
            return;
        }
        Rect bounds = getBounds();
        int w = bounds.width();
        int h = bounds.height();
        if (w <= 0 || h <= 0) {
            return;
        }

        boolean gridApplied = LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY);
        boolean gridEnabled = gridApplied
                && LocketPatchesSettings.isEnabled(LocketPatchFeature.CAMERA_GRID_OVERLAY);
        int[] visibleIcons = resolveVisibleIcons();
        boolean showDrawer = visibleIcons.length > 0;
        int[] topPillIcons = resolveTopPillIcons(isCoverModeActiveForPills(null, host));
        boolean showTopPill = topPillIcons.length > 0;
        long nowMs = SystemClock.uptimeMillis();
        float[] timerState = computeCountdownState(timerStartMs, timerDurationMs, nowMs);
        boolean showCountdown = timerState.length == 2;
        boolean showHudPill = hudPillText != null && nowMs < hudPillUntilMs;
        long focusElapsed = focusStartMs > 0L ? (nowMs - focusStartMs) : Long.MAX_VALUE;
        boolean showFocus = focusNormX >= 0f && focusNormY >= 0f
                && focusElapsed >= 0L && focusElapsed < FOCUS_RETICLE_DURATION_MS;
        if (!gridEnabled && !showDrawer && !showTopPill && !showCountdown && !showHudPill && !showFocus) {
            return;
        }

        String style = gridApplied
                ? LocketPatchesSettings.getOptionString(LocketPatchOption.GRID_STYLE)
                : STYLE_THIRDS;

        canvas.save();
        canvas.translate(bounds.left, bounds.top);

        if (gridEnabled) {
            int opacityPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.GRID_OPACITY_PCT);
            int whiteAlpha = Math.max(20, Math.min(255, Math.round(opacityPct * 2.55f)));
            int shadowAlpha = Math.max(12, Math.round(whiteAlpha * 0.45f));

            float[] lines = computeGuideSegments(style, (float) w, (float) h);
            if (lines.length >= 4) {
                shadowPaint.setColor((shadowAlpha << 24));
                shadowPaint.setStrokeWidth(Math.max(2f, 2.0f * density));
                linePaint.setColor((whiteAlpha << 24) | 0x00FFFFFF);
                linePaint.setStrokeWidth(Math.max(1f, 1.0f * density));
                canvas.drawLines(lines, shadowPaint);
                canvas.drawLines(lines, linePaint);
            }
        }

        if (showDrawer) {
            drawCollapsibleDrawer(canvas, (float) w, (float) h, visibleIcons, gridEnabled, style);
        }

        if (showCountdown) {
            drawTimerCountdown(canvas, (float) w, (float) h, Math.round(timerState[0]), timerState[1]);
        }

        if (showTopPill) {
            drawTopPill(canvas, (float) w, (float) h, topPillIcons);
        }

        if (showFocus) {
            drawFocusReticle(canvas, (float) w, (float) h, focusElapsed, host);
        }

        if (showHudPill) {
            drawHudPill(canvas, (float) w, hudPillText, hudPillUntilMs - nowMs, showTopPill);
        }

        canvas.restore();
    }

    private void drawCollapsibleDrawer(
            Canvas canvas,
            float width,
            float height,
            int[] visibleIcons,
            boolean gridEnabled,
            String style
    ) {
        float progress = computeCurrentDrawerProgress();
        float[] capsule = computeDrawerCapsuleRect(width, height, density, visibleIcons.length, progress);
        if (capsule.length < 4) {
            return;
        }
        float radius = (capsule[2] - capsule[0]) * 0.5f;
        float[] handleRect = computeDrawerHandleRect(width, height, density, visibleIcons.length, progress);
        float handleCx = (handleRect[0] + handleRect[2]) * 0.5f;
        float handleCy = (handleRect[1] + handleRect[3]) * 0.5f;
        Context drawableContext = resolveDrawableContext();
        boolean anyActive = hasAnyActiveTool(visibleIcons, drawableContext);

        canvas.save();
        if (pressedButton == BTN_DRAWER && progress < 0.05f) {
            canvas.scale(0.90f, 0.90f, handleCx, handleCy);
        }

        // Capsule background + hairline border (collapsed inactive matches native Flash/Zoom BLACK20 with no ring)
        scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
        int collapsedAlpha = COLOR_DRAWER_BG_COLLAPSED >>> 24;
        int expandedAlpha = COLOR_DRAWER_BG_EXPANDED >>> 24;
        int bgAlpha = Math.round(collapsedAlpha + (expandedAlpha - collapsedAlpha) * progress);
        capsuleFillPaint.setColor(bgAlpha << 24);
        canvas.drawRoundRect(scratchRectF, radius, radius, capsuleFillPaint);

        boolean goldRimCollapsed = anyActive && progress < 0.5f;
        if (goldRimCollapsed || progress > 0.01f) {
            float strokeW = (goldRimCollapsed ? 1.15f : 1.0f) * density;
            capsuleStrokePaint.setStrokeWidth(strokeW);
            capsuleStrokePaint.setColor(goldRimCollapsed
                    ? COLOR_BTN_STROKE_ON
                    : withAlpha(COLOR_DRAWER_STROKE, progress));
            float halfStroke = strokeW * 0.5f;
            scratchRectF.set(
                    capsule[0] + halfStroke,
                    capsule[1] + halfStroke,
                    capsule[2] - halfStroke,
                    capsule[3] - halfStroke
            );
            canvas.drawRoundRect(scratchRectF, radius - halfStroke, radius - halfStroke, capsuleStrokePaint);
        }

        // Clip interior icons smoothly inside the expanding capsule
        if (progress > 0.05f) {
            float iconAlpha = Math.max(0f, Math.min(1f, (progress - 0.12f) / 0.88f));
            canvas.save();
            clipPath.reset();
            scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
            clipPath.addRoundRect(scratchRectF, radius, radius, Path.Direction.CW);
            canvas.clipPath(clipPath);

            int timerSec = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC);
            boolean micEffectiveOn = LocketMicrophone.isEffectivelyEnabled(drawableContext);
            int draftCount = LocketDraftStore.getDraftCountFast();
            for (int i = 0; i < visibleIcons.length; i++) {
                float[] slot = computeDrawerIconRect(width, height, density, i, visibleIcons.length, progress);
                if (slot.length == 4) {
                    int iconId = visibleIcons[i];
                    if (iconId == BTN_EXPOSURE) {
                        int evTenths = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS);
                        drawDrawerExposureItem(canvas, slot, evTenths, iconAlpha);
                    } else if (iconId == BTN_GRID) {
                        drawDrawerGridItem(canvas, slot, gridEnabled, style, iconAlpha);
                    } else if (iconId == BTN_TIMER) {
                        drawDrawerTimerItem(canvas, slot, timerSec, iconAlpha);
                    } else if (iconId == BTN_MIC) {
                        drawDrawerMicItem(canvas, slot, micEffectiveOn, iconAlpha);
                    } else if (iconId == BTN_DRAFTS) {
                        drawDrawerDraftsItem(canvas, slot, draftCount, iconAlpha);
                    }
                }
            }

            // Hairline horizontal divider between stacked custom icons and bottom 'v' collapse handle
            float s = computeDrawerLayoutScale(height, density, visibleIcons.length);
            float divY = capsule[3] - (DRAWER_PAD_V_DP + DRAWER_ICON_SIZE_DP + DRAWER_DIVIDER_H_DP * 0.5f) * density * s;
            float divHalfW = 8.5f * density * s;
            dividerPaint.setStrokeWidth(1.0f * density);
            dividerPaint.setAlpha(Math.round(0x2E * iconAlpha));
            canvas.drawLine(handleCx - divHalfW, divY, handleCx + divHalfW, divY, dividerPaint);

            canvas.restore();
        }

        // Morphing '^' -> 'v' chevron handle (rotates 180 deg smoothly with progress)
        canvas.save();
        float collapsedScale = resolveDrawerCollapsedSizeDp(height, density) / BTN_SIZE_DP;
        float expandedScale = computeDrawerLayoutScale(height, density, visibleIcons.length);
        float chevLayoutScale = collapsedScale + (expandedScale - collapsedScale) * progress;
        if (pressedButton == BTN_DRAWER && progress >= 0.05f) {
            canvas.scale(0.86f * chevLayoutScale, 0.86f * chevLayoutScale, handleCx, handleCy);
        } else if (chevLayoutScale < 0.999f) {
            canvas.scale(chevLayoutScale, chevLayoutScale, handleCx, handleCy);
        }
        canvas.rotate(180f * progress, handleCx, handleCy);
        btnIconPaint.setColor(COLOR_CHEVRON);
        btnIconPaint.setStrokeWidth(1.85f * density);
        float chevW = 5.2f * density;
        float chevH = 3.2f * density;
        // Upward-pointing '^' centered around (handleCx, handleCy)
        canvas.drawLine(handleCx - chevW, handleCy + chevH * 0.5f, handleCx, handleCy - chevH * 0.7f, btnIconPaint);
        canvas.drawLine(handleCx, handleCy - chevH * 0.7f, handleCx + chevW, handleCy + chevH * 0.5f, btnIconPaint);
        canvas.restore();

        // Active gold dot indicator on collapsed '<' rim so active Grid / Timer stays visible at a glance
        if (anyActive && progress < 0.35f) {
            float dotAlpha = 1f - (progress / 0.35f);
            float dotR = 3.0f * density * collapsedScale;
            float dotOffset = 5.5f * density * collapsedScale;
            float dotCx = capsule[0] + dotOffset;
            float dotCy = capsule[1] + dotOffset;
            dotRingPaint.setStrokeWidth(1.4f * density);
            dotRingPaint.setAlpha(Math.round(0xD9 * dotAlpha));
            dotFillPaint.setAlpha(Math.round(0xFF * dotAlpha));
            canvas.drawCircle(dotCx, dotCy, dotR + 0.7f * density, dotRingPaint);
            canvas.drawCircle(dotCx, dotCy, dotR, dotFillPaint);
        }

        canvas.restore();
    }

    private void drawDrawerGridItem(
            Canvas canvas,
            float[] rect,
            boolean gridEnabled,
            String style,
            float alphaFactor
    ) {
        float cx = (rect[0] + rect[2]) * 0.5f;
        float cy = (rect[1] + rect[3]) * 0.5f;
        float radius = (rect[2] - rect[0]) * 0.5f;

        canvas.save();
        float scale = (0.86f + 0.14f * alphaFactor) * (pressedButton == BTN_GRID ? 0.90f : 1.0f);
        canvas.scale(scale, scale, cx, cy);

        btnFillPaint.setColor(withAlpha(gridEnabled ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
        canvas.drawCircle(cx, cy, radius, btnFillPaint);

        btnStrokePaint.setColor(withAlpha(gridEnabled ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
        btnStrokePaint.setStrokeWidth((gridEnabled ? 1.15f : 0.9f) * density);
        canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
        scaleDrawerGlyphToSlot(canvas, rect, cx, cy);

        float halfIcon = 6.6f * density;
        float left = cx - halfIcon;
        float top = cy - halfIcon;
        float right = cx + halfIcon;
        float bottom = cy + halfIcon;

        btnIconPaint.setColor(withAlpha(gridEnabled ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
        btnIconPaint.setStrokeWidth(1.3f * density);

        String resolved = normalizeStyle(style);
        if (STYLE_CROSSHAIR.equals(resolved)) {
            float gap = 2.0f * density;
            canvas.drawLine(left, cy, cx - gap, cy, btnIconPaint);
            canvas.drawLine(cx + gap, cy, right, cy, btnIconPaint);
            canvas.drawLine(cx, top, cx, cy - gap, btnIconPaint);
            canvas.drawLine(cx, cy + gap, cx, bottom, btnIconPaint);
        } else {
            float r = 2.0f * density;
            scratchRectF.set(left, top, right, bottom);
            canvas.drawRoundRect(scratchRectF, r, r, btnIconPaint);
            float span = right - left;
            if (STYLE_GRID4.equals(resolved)) {
                for (int i = 1; i <= 3; i++) {
                    float f = i * 0.25f;
                    canvas.drawLine(left + span * f, top, left + span * f, bottom, btnIconPaint);
                    canvas.drawLine(left, top + span * f, right, top + span * f, btnIconPaint);
                }
            } else if (STYLE_GOLDEN.equals(resolved)) {
                float p1 = GOLDEN_LOWER;
                float p2 = GOLDEN_UPPER;
                canvas.drawLine(left + span * p1, top, left + span * p1, bottom, btnIconPaint);
                canvas.drawLine(left + span * p2, top, left + span * p2, bottom, btnIconPaint);
                canvas.drawLine(left, top + span * p1, right, top + span * p1, btnIconPaint);
                canvas.drawLine(left, top + span * p2, right, top + span * p2, btnIconPaint);
            } else {
                float t1 = span / 3f;
                float t2 = span * 2f / 3f;
                canvas.drawLine(left + t1, top, left + t1, bottom, btnIconPaint);
                canvas.drawLine(left + t2, top, left + t2, bottom, btnIconPaint);
                canvas.drawLine(left, top + t1, right, top + t1, btnIconPaint);
                canvas.drawLine(left, top + t2, right, top + t2, btnIconPaint);
            }
        }

        canvas.restore();
    }

    private void drawDrawerTimerItem(
            Canvas canvas,
            float[] rect,
            int timerSec,
            float alphaFactor
    ) {
        float cx = (rect[0] + rect[2]) * 0.5f;
        float cy = (rect[1] + rect[3]) * 0.5f;
        float radius = (rect[2] - rect[0]) * 0.5f;
        boolean active = timerSec > 0;

        canvas.save();
        float scale = (0.86f + 0.14f * alphaFactor) * (pressedButton == BTN_TIMER ? 0.90f : 1.0f);
        canvas.scale(scale, scale, cx, cy);

        btnFillPaint.setColor(withAlpha(active ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
        canvas.drawCircle(cx, cy, radius, btnFillPaint);

        btnStrokePaint.setColor(withAlpha(active ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
        btnStrokePaint.setStrokeWidth((active ? 1.15f : 0.9f) * density);
        canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
        scaleDrawerGlyphToSlot(canvas, rect, cx, cy);

        if (active) {
            String label = timerSec + "s";
            btnTextPaint.setColor(withAlpha(COLOR_BTN_ICON_ON, alphaFactor));
            btnTextPaint.setTextSize(spToPx(label.length() >= 3 ? 10.0f : 11.0f, 1.15f));
            Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
            float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(label, cx, baseline, btnTextPaint);
        } else {
            btnIconPaint.setColor(withAlpha(COLOR_BTN_ICON_OFF, alphaFactor));
            btnIconPaint.setStrokeWidth(1.4f * density);
            float faceR = 5.7f * density;
            float faceCy = cy + 1.0f * density;
            canvas.drawCircle(cx, faceCy, faceR, btnIconPaint);
            float crownY = faceCy - faceR - 2.2f * density;
            canvas.drawLine(cx - 2.1f * density, crownY, cx + 2.1f * density, crownY, btnIconPaint);
            canvas.drawLine(cx, crownY, cx, faceCy - faceR, btnIconPaint);
            canvas.drawLine(cx, faceCy, cx + 2.8f * density, faceCy - 2.4f * density, btnIconPaint);
        }

        canvas.restore();
    }

    private void drawDrawerMicItem(
            Canvas canvas,
            float[] rect,
            boolean micEnabled,
            float alphaFactor
    ) {
        float cx = (rect[0] + rect[2]) * 0.5f;
        float cy = (rect[1] + rect[3]) * 0.5f;
        float radius = (rect[2] - rect[0]) * 0.5f;

        canvas.save();
        float scale = (0.86f + 0.14f * alphaFactor) * (pressedButton == BTN_MIC ? 0.90f : 1.0f);
        canvas.scale(scale, scale, cx, cy);

        btnFillPaint.setColor(withAlpha(micEnabled ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
        canvas.drawCircle(cx, cy, radius, btnFillPaint);

        btnStrokePaint.setColor(withAlpha(micEnabled ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
        btnStrokePaint.setStrokeWidth((micEnabled ? 1.15f : 0.9f) * density);
        canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
        scaleDrawerGlyphToSlot(canvas, rect, cx, cy);

        btnIconPaint.setColor(withAlpha(micEnabled ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
        btnIconPaint.setStrokeWidth(1.35f * density);

        // Microphone capsule
        float capHalfW = 2.3f * density;
        float capTop = cy - 6.2f * density;
        float capBottom = cy + 0.8f * density;
        scratchRectF.set(cx - capHalfW, capTop, cx + capHalfW, capBottom);
        canvas.drawRoundRect(scratchRectF, capHalfW, capHalfW, btnIconPaint);

        // U-shaped cradle arc around lower capsule
        float arcHalfW = 4.4f * density;
        float arcTop = cy - 3.6f * density;
        float arcBottom = cy + 3.2f * density;
        scratchRectF.set(cx - arcHalfW, arcTop, cx + arcHalfW, arcBottom);
        canvas.drawArc(scratchRectF, 0f, 180f, false, btnIconPaint);

        // Stand stem and base foot
        float footY = cy + 6.0f * density;
        canvas.drawLine(cx, arcBottom, cx, footY, btnIconPaint);
        canvas.drawLine(cx - 2.5f * density, footY, cx + 2.5f * density, footY, btnIconPaint);

        // Diagonal slash when muted or missing RECORD_AUDIO permission
        if (!micEnabled) {
            btnIconPaint.setStrokeWidth(1.45f * density);
            float slash = 5.6f * density;
            canvas.drawLine(cx - slash, cy - slash, cx + slash, cy + slash, btnIconPaint);
        }

        canvas.restore();
    }

    private void scaleDrawerGlyphToSlot(Canvas canvas, float[] rect, float cx, float cy) {
        float glyphScale = (rect[2] - rect[0]) / (DRAWER_ICON_SIZE_DP * density);
        if (glyphScale > 0f && glyphScale < 0.999f) {
            canvas.scale(glyphScale, glyphScale, cx, cy);
        }
    }

    private static int withAlpha(int argb, float factor) {
        int baseAlpha = (argb >>> 24) & 0xff;
        int scaled = Math.max(0, Math.min(255, Math.round(baseAlpha * factor)));
        return (scaled << 24) | (argb & 0x00FFFFFF);
    }

    private static void showCustomHud(final View view, final LocketGridDrawable drawable, String label) {
        hudPillText = label;
        hudPillUntilMs = SystemClock.uptimeMillis() + HUD_PILL_DURATION_MS;
        if (view != null && drawable != null) {
            drawable.invalidateSelf();
            view.invalidate();
            long fadeStartDelayMs = Math.max(0L, HUD_PILL_DURATION_MS - 280L);
            view.postDelayed(() -> {
                drawable.invalidateSelf();
                view.invalidate();
            }, fadeStartDelayMs);
            view.postDelayed(() -> {
                drawable.invalidateSelf();
                view.invalidate();
            }, HUD_PILL_DURATION_MS + 40L);
        }
    }

    private void drawDrawerExposureItem(
            Canvas canvas,
            float[] rect,
            int evTenths,
            float alphaFactor
    ) {
        float cx = (rect[0] + rect[2]) * 0.5f;
        float cy = (rect[1] + rect[3]) * 0.5f;
        float radius = (rect[2] - rect[0]) * 0.5f;
        boolean active = evTenths != 0;

        canvas.save();
        float scale = (0.86f + 0.14f * alphaFactor) * (pressedButton == BTN_EXPOSURE ? 0.90f : 1.0f);
        canvas.scale(scale, scale, cx, cy);

        btnFillPaint.setColor(withAlpha(active ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
        canvas.drawCircle(cx, cy, radius, btnFillPaint);

        btnStrokePaint.setColor(withAlpha(active ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
        btnStrokePaint.setStrokeWidth((active ? 1.15f : 0.9f) * density);
        canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
        scaleDrawerGlyphToSlot(canvas, rect, cx, cy);

        String label = LocketCameraProController.formatEvCompact(evTenths);
        btnTextPaint.setColor(withAlpha(active ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
        btnTextPaint.setTextSize(spToPx(label.length() >= 4 ? 9.2f : 10.5f, 1.15f));
        Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, cx, baseline, btnTextPaint);

        canvas.restore();
    }

    private void drawDrawerDraftsItem(
            Canvas canvas,
            float[] rect,
            int draftCount,
            float alphaFactor
    ) {
        float cx = (rect[0] + rect[2]) * 0.5f;
        float cy = (rect[1] + rect[3]) * 0.5f;
        float radius = (rect[2] - rect[0]) * 0.5f;
        boolean active = draftCount > 0;

        canvas.save();
        float scale = (0.86f + 0.14f * alphaFactor) * (pressedButton == BTN_DRAFTS ? 0.90f : 1.0f);
        canvas.scale(scale, scale, cx, cy);

        btnFillPaint.setColor(withAlpha(active ? COLOR_BTN_BG_ON : COLOR_BTN_BG_OFF, alphaFactor));
        canvas.drawCircle(cx, cy, radius, btnFillPaint);

        btnStrokePaint.setColor(withAlpha(active ? COLOR_BTN_STROKE_ON : COLOR_BTN_STROKE_OFF, alphaFactor));
        btnStrokePaint.setStrokeWidth((active ? 1.15f : 0.9f) * density);
        canvas.drawCircle(cx, cy, radius - btnStrokePaint.getStrokeWidth() * 0.5f, btnStrokePaint);
        scaleDrawerGlyphToSlot(canvas, rect, cx, cy);

        // Crisp document/draft tray glyph
        btnIconPaint.setColor(withAlpha(active ? COLOR_BTN_ICON_ON : COLOR_BTN_ICON_OFF, alphaFactor));
        btnIconPaint.setStrokeWidth(1.35f * density);
        float docHalfW = 4.9f * density;
        float docHalfH = 5.8f * density;
        scratchRectF.set(cx - docHalfW, cy - docHalfH, cx + docHalfW, cy + docHalfH);
        canvas.drawRoundRect(scratchRectF, 1.8f * density, 1.8f * density, btnIconPaint);
        float lineL = cx - 2.6f * density;
        float lineR = cx + 2.6f * density;
        canvas.drawLine(lineL, cy - 1.9f * density, lineR, cy - 1.9f * density, btnIconPaint);
        canvas.drawLine(lineL, cy + 0.6f * density, lineR, cy + 0.6f * density, btnIconPaint);
        canvas.drawLine(lineL, cy + 3.1f * density, cx + 0.8f * density, cy + 3.1f * density, btnIconPaint);

        // Gold count pill badge when drafts are saved
        if (active) {
            String badgeLabel = draftCount > 99 ? "99+" : Integer.toString(draftCount);
            btnTextPaint.setTextSize(spToPx(7.6f, 1.15f));
            float textW = btnTextPaint.measureText(badgeLabel);
            float badgeH = 10.8f * density;
            float badgeW = Math.max(badgeH, textW + 4.8f * density);
            float badgeCx = cx + 9.4f * density;
            float badgeCy = cy - 9.2f * density;
            float badgeR = badgeH * 0.5f;

            scratchRectF.set(
                    badgeCx - badgeW * 0.5f,
                    badgeCy - badgeH * 0.5f,
                    badgeCx + badgeW * 0.5f,
                    badgeCy + badgeH * 0.5f
            );
            dotFillPaint.setColor(withAlpha(COLOR_BTN_ICON_ON, alphaFactor));
            canvas.drawRoundRect(scratchRectF, badgeR, badgeR, dotFillPaint);

            dotRingPaint.setStrokeWidth(1.0f * density);
            dotRingPaint.setAlpha(Math.round(0xD9 * alphaFactor));
            canvas.drawRoundRect(scratchRectF, badgeR, badgeR, dotRingPaint);

            btnTextPaint.setColor(withAlpha(0xFF171717, alphaFactor));
            Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
            float baseline = badgeCy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(badgeLabel, badgeCx, baseline, btnTextPaint);
        }

        canvas.restore();
    }

    private void drawFocusReticle(Canvas canvas, float width, float height, long elapsedMs, final View host) {
        // Snappy iOS spring-in scale (1.28x -> 1.0x in first 160ms) + smooth fade-out after 750ms.
        float scale = elapsedMs < 160L ? (1.28f - 0.28f * (elapsedMs / 160f)) : 1.0f;
        float alpha = elapsedMs < 750L ? 1.0f : Math.max(0f, 1.0f - ((elapsedMs - 750f) / 450f));
        // VisionCamera's createMeteringPoint stores React Native DP coordinates in getRelativeX/Y;
        // scale DP -> PreviewView pixels via `density` so the golden reticle aligns dead-center.
        float cx = focusIsDp
                ? Math.max(0f, Math.min(width, focusNormX * density))
                : (focusNormX * width);
        float cy = focusIsDp
                ? Math.max(0f, Math.min(height, focusNormY * density))
                : (focusNormY * height);
        float half = 34f * density * scale;
        float tick = 6f * density;

        btnIconPaint.setColor(withAlpha(0xFFFFC933, alpha));
        btnIconPaint.setStrokeWidth(1.8f * density);
        scratchRectF.set(cx - half, cy - half, cx + half, cy + half);
        canvas.drawRoundRect(scratchRectF, 4f * density, 4f * density, btnIconPaint);
        // 4 inward calibration ticks
        canvas.drawLine(cx, cy - half, cx, cy - half + tick, btnIconPaint);
        canvas.drawLine(cx, cy + half, cx, cy + half - tick, btnIconPaint);
        canvas.drawLine(cx - half, cy, cx - half + tick, cy, btnIconPaint);
        canvas.drawLine(cx + half, cy, cx + half - tick, cy, btnIconPaint);

        if (host != null && elapsedMs < FOCUS_RETICLE_DURATION_MS && host.isAttachedToWindow()) {
            scheduleFocusTick(host);
        }
    }

    private void drawTopPill(Canvas canvas, float width, float height, int[] topPillIcons) {
        float[] capsule = computeTopPillRect(width, height, density, topPillIcons.length);
        if (capsule.length < 4) {
            return;
        }
        float radius = (capsule[3] - capsule[1]) * 0.5f;
        scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
        capsuleFillPaint.setColor(COLOR_TOP_PILL_BG);
        canvas.drawRoundRect(scratchRectF, radius, radius, capsuleFillPaint);

        if (LocketHistoryFilterDialog.isBookmarksModeActive() || LocketHistoryFilterDialog.isSearchModeActive()) {
            float strokeW = 1.15f * density;
            float halfStroke = strokeW * 0.5f;
            capsuleStrokePaint.setStrokeWidth(strokeW);
            capsuleStrokePaint.setColor(COLOR_TOP_PILL_STROKE);
            scratchRectF.set(
                    capsule[0] + halfStroke,
                    capsule[1] + halfStroke,
                    capsule[2] - halfStroke,
                    capsule[3] - halfStroke
            );
            canvas.drawRoundRect(scratchRectF, Math.max(0f, radius - halfStroke), Math.max(0f, radius - halfStroke), capsuleStrokePaint);
        }

        for (int i = 0; i < topPillIcons.length; i++) {
            float[] slot = computeTopPillIconRect(width, height, density, i, topPillIcons.length);
            if (slot.length < 4) {
                continue;
            }
            int iconId = topPillIcons[i];
            float cx = (slot[0] + slot[2]) * 0.5f;
            float cy = (slot[1] + slot[3]) * 0.5f;

            canvas.save();
            if (pressedButton == iconId) {
                canvas.scale(0.90f, 0.90f, cx, cy);
            }
            if (iconId == BTN_PILL_BOOKMARKS) {
                boolean active = LocketHistoryFilterDialog.isBookmarksModeActive();
                int tint = active ? COLOR_TOP_PILL_ICON_ON : COLOR_TOP_PILL_ICON_OFF;
                float bw = 5.0f * density;
                float bh = 6.5f * density;
                float notch = 3.2f * density;
                clipPath.reset();
                clipPath.moveTo(cx - bw, cy - bh);
                clipPath.lineTo(cx + bw, cy - bh);
                clipPath.lineTo(cx + bw, cy + bh);
                clipPath.lineTo(cx, cy + bh - notch);
                clipPath.lineTo(cx - bw, cy + bh);
                clipPath.close();
                if (active) {
                    btnFillPaint.setColor(tint);
                    canvas.drawPath(clipPath, btnFillPaint);
                } else {
                    btnIconPaint.setColor(tint);
                    btnIconPaint.setStrokeWidth(1.6f * density);
                    canvas.drawPath(clipPath, btnIconPaint);
                }
            } else if (iconId == BTN_PILL_SEARCH) {
                boolean active = LocketHistoryFilterDialog.isSearchModeActive();
                int tint = active ? COLOR_TOP_PILL_ICON_ON : COLOR_TOP_PILL_ICON_OFF;
                btnIconPaint.setColor(tint);
                btnIconPaint.setStrokeWidth(1.65f * density);
                float lensR = 4.5f * density;
                float lensCx = cx - 1.3f * density;
                float lensCy = cy - 1.3f * density;
                canvas.drawCircle(lensCx, lensCy, lensR, btnIconPaint);
                float diag = lensR * 0.7071f;
                canvas.drawLine(
                        lensCx + diag,
                        lensCy + diag,
                        cx + 6.0f * density,
                        cy + 6.0f * density,
                        btnIconPaint
                );
            }
            canvas.restore();
        }
    }

    private void drawHudPill(Canvas canvas, float width, String label, long remainingMs, boolean topPillVisible) {
        if (label == null || label.isEmpty()) {
            return;
        }
        float alpha = remainingMs < 280L ? Math.max(0f, remainingMs / 280f) : 1f;
        btnTextPaint.setTextSize(spToPx(12.5f, 1.35f));
        float textW = btnTextPaint.measureText(label);
        float padH = 14f * density;
        float pillW = textW + padH * 2f;
        float pillH = 28f * density;
        float cx = width * 0.5f;
        float top = (topPillVisible ? 66f : 16f) * density;
        float left = cx - pillW * 0.5f;
        float r = pillH * 0.5f;

        scratchRectF.set(left, top, left + pillW, top + pillH);
        capsuleFillPaint.setColor(withAlpha(0xB8000000, alpha));
        canvas.drawRoundRect(scratchRectF, r, r, capsuleFillPaint);

        capsuleStrokePaint.setStrokeWidth(1.0f * density);
        capsuleStrokePaint.setColor(withAlpha(COLOR_BTN_STROKE_ON, alpha * 0.85f));
        canvas.drawRoundRect(scratchRectF, r, r, capsuleStrokePaint);

        btnTextPaint.setColor(withAlpha(0xFFFFFFFF, alpha));
        Paint.FontMetrics fm = btnTextPaint.getFontMetrics();
        float baseline = (top + pillH * 0.5f) - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, cx, baseline, btnTextPaint);

        if (remainingMs > 0L && remainingMs < 280L) {
            View host = hostViewRef != null ? hostViewRef.get() : null;
            if (host != null && host.isAttachedToWindow()) {
                scheduleHudTick(host);
            }
        }
    }

    private void drawTimerCountdown(
            Canvas canvas,
            float width,
            float height,
            int remainingSec,
            float fraction
    ) {
        float cx = width * 0.5f;
        float cy = height * 0.5f;
        float radius = Math.min(Math.min(width, height) * 0.20f, 54f * density);
        float stroke = Math.max(3.5f * density, radius * 0.11f);

        canvas.drawCircle(cx, cy, radius, timerBgPaint);

        scratchRectF.set(
                cx - radius + stroke * 0.5f,
                cy - radius + stroke * 0.5f,
                cx + radius - stroke * 0.5f,
                cy + radius - stroke * 0.5f
        );
        timerTrackPaint.setStrokeWidth(stroke);
        canvas.drawOval(scratchRectF, timerTrackPaint);

        timerRingPaint.setStrokeWidth(stroke);
        canvas.drawArc(scratchRectF, -90f, 360f * fraction, false, timerRingPaint);

        String label = Integer.toString(Math.max(1, remainingSec));
        float timerSp = (radius * 1.05f) / Math.max(1f, density);
        float textSize = spToPx(timerSp, 1.1f);
        timerTextPaint.setTextSize(textSize);
        timerTextShadowPaint.setTextSize(textSize);
        Paint.FontMetrics fm = timerTextPaint.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, cx, baseline + 2f * density, timerTextShadowPaint);
        canvas.drawText(label, cx, baseline, timerTextPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        // Opacity is controlled live by LocketPatchOption.GRID_OPACITY_PCT.
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        linePaint.setColorFilter(colorFilter);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
