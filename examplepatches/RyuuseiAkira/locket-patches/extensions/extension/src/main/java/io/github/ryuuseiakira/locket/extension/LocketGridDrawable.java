// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketGridDrawable.java
// Java / Android API 26+ / ViewOverlay composition grid, self-timer countdown HUD & collapsible '<' viewfinder drawer

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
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
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;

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
    static final float DRAWER_TOP_CLEARANCE_DP = 68f; // 24dp top + 34dp Zoom pill + 10dp gap
    static final float DRAWER_CAPSULE_W_DP = 40f;
    static final float DRAWER_ICON_SIZE_DP = 32f;
    static final float DRAWER_ICON_GAP_DP = 6f;
    static final float DRAWER_PAD_V_DP = 4f;
    static final float DRAWER_DIVIDER_H_DP = 9f;
    static final float BTN_HIT_HALF_DP = 24f; // 48dp x 48dp touch target for collapsed anchor
    static final float CAPSULE_HIT_PAD_DP = 6f;
    private static final long LONG_PRESS_MS = 450L;
    private static final long DRAWER_ANIM_MS = 200L;

    private static final int COLOR_DRAWER_BG_COLLAPSED = 0x8A000000;
    private static final int COLOR_DRAWER_BG_EXPANDED = 0xB3000000;
    private static final int COLOR_DRAWER_STROKE = 0x3DFFFFFF;
    private static final int COLOR_DRAWER_DIVIDER = 0x2EFFFFFF;
    private static final int COLOR_BTN_BG_OFF = 0x26FFFFFF;
    private static final int COLOR_BTN_STROKE_OFF = 0x26FFFFFF;
    private static final int COLOR_BTN_ICON_OFF = 0xE0FFFFFF;
    private static final int COLOR_BTN_BG_ON = 0x45FFB800;
    private static final int COLOR_BTN_STROKE_ON = 0xFFFFB800;
    private static final int COLOR_BTN_ICON_ON = 0xFFFFB800;
    private static final int COLOR_CHEVRON = 0xEBFFFFFF;

    private static final Object LOCK = new Object();
    private static final WeakHashMap<View, Attachment> ATTACHED = new WeakHashMap<>();

    // UI-thread touch & drawer expansion state.
    private static View trackingView;
    private static LocketGridDrawable trackingDrawable;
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

    // Self-timer countdown HUD state (monotonic uptimeMillis; 0 = inactive).
    private static volatile long timerStartMs;
    private static volatile long timerDurationMs;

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
    private final float density;
    private volatile int pressedButton = BTN_NONE;

    private static final class Attachment {
        final LocketGridDrawable drawable;
        final View.OnLayoutChangeListener layoutListener;

        Attachment(LocketGridDrawable drawable, View.OnLayoutChangeListener layoutListener) {
            this.drawable = drawable;
            this.layoutListener = layoutListener;
        }
    }

    LocketGridDrawable(float density) {
        this.density = density > 0f ? density : 1f;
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
            if (ATTACHED.containsKey(previewView)) {
                return;
            }
            float density = previewView.getResources() != null
                    ? previewView.getResources().getDisplayMetrics().density
                    : 1f;
            final LocketGridDrawable drawable = new LocketGridDrawable(density);
            drawable.setBounds(0, 0, previewView.getWidth(), previewView.getHeight());
            View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or_, ob) -> {
                drawable.setBounds(0, 0, Math.max(0, r - l), Math.max(0, b - t));
                drawable.invalidateSelf();
            };
            previewView.addOnLayoutChangeListener(listener);
            previewView.getOverlay().add(drawable);
            ATTACHED.put(previewView, new Attachment(drawable, listener));
            LocketPatchesLogger.debug("Grid", "Attached LocketGridDrawable to PreviewView");
        }
    }

    /**
     * Reverse path: removes the overlay and layout listener when React Native drops the view.
     * Called from {@code HybridPreviewViewManager.onDropViewInstance}.
     */
    public static void detach(View previewView) {
        if (previewView == null) {
            return;
        }
        if (trackingView == previewView) {
            cancelTracking();
        }
        Attachment removed;
        boolean becameEmpty;
        synchronized (LOCK) {
            removed = ATTACHED.remove(previewView);
            becameEmpty = ATTACHED.isEmpty();
            if (becameEmpty) {
                resetDrawerImmediate();
            }
        }
        if (becameEmpty) {
            LocketBridgeDispatcher.cancelTimerCountdown();
        }
        if (removed != null) {
            previewView.removeOnLayoutChangeListener(removed.layoutListener);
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

    private static void setDrawerExpanded(final View view, final LocketGridDrawable drawable, boolean expanded) {
        if (drawerExpanded == expanded && drawerAnimStartMs == 0L) {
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
        v.postOnAnimation(new Runnable() {
            @Override
            public void run() {
                computeCurrentDrawerProgress();
                d.setBounds(0, 0, v.getWidth(), v.getHeight());
                d.invalidateSelf();
                v.invalidate();
                if (drawerAnimStartMs > 0L && v.isAttachedToWindow()) {
                    v.postOnAnimation(this);
                }
            }
        });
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

    static boolean isTimerActive() {
        return isTimerActiveNow();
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
            v.postOnAnimation(new Runnable() {
                @Override
                public void run() {
                    d.setBounds(0, 0, v.getWidth(), v.getHeight());
                    d.invalidateSelf();
                    v.invalidate();
                    if (isTimerActiveNow() && v.isAttachedToWindow()) {
                        v.postOnAnimation(this);
                    }
                }
            });
        }
    }

    /**
     * Returns the ordered list of custom viewfinder icon IDs enabled right now (Timer, Grid, ...).
     * Empty when master Pause is ON, master Viewfinder icons is OFF, or every icon toggle is OFF.
     */
    private static int[] resolveVisibleIcons() {
        if (LocketPatchesSettings.isPaused() || !LocketPatchesSettings.isViewfinderIconsVisible()) {
            return new int[0];
        }
        boolean showTimer = isTimerButtonVisible();
        boolean showGrid = isGridButtonVisible();
        int count = (showTimer ? 1 : 0) + (showGrid ? 1 : 0);
        if (count == 0) {
            return new int[0];
        }
        int[] icons = new int[count];
        int idx = 0;
        // Ordered bottom-to-top from the thumb handle: Grid nearest thumb, Timer directly above it.
        if (showGrid) {
            icons[idx++] = BTN_GRID;
        }
        if (showTimer) {
            icons[idx] = BTN_TIMER;
        }
        return icons;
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

    private static boolean hasAnyActiveTool(int[] visibleIcons) {
        for (int icon : visibleIcons) {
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
        }
        return false;
    }

    /**
     * Intercepts taps/holds on the unified collapsible {@code <} viewfinder drawer and its expanded
     * icon list from {@code MainActivity.dispatchTouchEvent} before {@code RNGestureHandlerRootView}.
     * Tapping outside an expanded drawer collapses it smoothly without consuming the touch.
     */
    public static boolean dispatchActivityTouch(Activity activity, MotionEvent event) {
        if (event == null) {
            return false;
        }
        int action = event.getActionMasked();
        int[] visibleIcons = resolveVisibleIcons();
        if (visibleIcons.length == 0) {
            if (trackingView != null) {
                cancelTracking();
            }
            if (drawerExpanded || drawerProgress > 0f) {
                resetDrawerImmediate();
            }
            return false;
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
                for (WeakHashMap.Entry<View, Attachment> entry : ATTACHED.entrySet()) {
                    View v = entry.getKey();
                    Attachment att = entry.getValue();
                    if (v == null || att == null || !isViewLive(v)) {
                        continue;
                    }
                    if (!drawerExpanded) {
                        float[] anchor = computeDrawerAnchorRect(v.getWidth(), v.getHeight(), att.drawable.density);
                        if (isPointOnUnobstructedRect(v, att.drawable, anchor, BTN_HIT_HALF_DP, rawX, rawY)) {
                            hitView = v;
                            hitDrawable = att.drawable;
                            hitButton = BTN_DRAWER;
                            break;
                        }
                    } else {
                        float[] capsule = computeDrawerCapsuleRect(
                                v.getWidth(), v.getHeight(), att.drawable.density, visibleIcons.length, 1f);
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
            trackingView = targetView;
            trackingDrawable = targetDrawable;
            trackingButton = targetButton;
            downRawX = rawX;
            downRawY = rawY;
            longPressTriggered = false;
            targetDrawable.pressedButton = targetButton;
            targetDrawable.invalidateSelf();
            targetView.invalidate();

            if (targetButton == BTN_GRID || targetButton == BTN_TIMER) {
                Runnable lp = () -> {
                    if (trackingView != targetView || targetDrawable.pressedButton != targetButton) {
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

        if (trackingView == null || trackingDrawable == null || trackingButton == BTN_NONE) {
            return false;
        }

        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            cancelTracking();
            return false;
        }

        if (action == MotionEvent.ACTION_MOVE) {
            float slop = 12f * trackingDrawable.density;
            float dx = rawX - downRawX;
            float dy = rawY - downRawY;
            if ((dx * dx + dy * dy) > (slop * slop)
                    || !isStillInsideTrackedTarget(trackingView, trackingDrawable, trackingButton, visibleIcons, rawX, rawY)) {
                if (pendingLongPress != null) {
                    trackingView.removeCallbacks(pendingLongPress);
                    pendingLongPress = null;
                }
                if (trackingDrawable.pressedButton != BTN_NONE) {
                    trackingDrawable.pressedButton = BTN_NONE;
                    trackingDrawable.invalidateSelf();
                    trackingView.invalidate();
                }
            }
            return true;
        }

        if (action == MotionEvent.ACTION_UP) {
            View v = trackingView;
            LocketGridDrawable d = trackingDrawable;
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
        if (trackingView != null && pendingLongPress != null) {
            trackingView.removeCallbacks(pendingLongPress);
        }
        pendingLongPress = null;
        if (trackingDrawable != null && trackingDrawable.pressedButton != BTN_NONE) {
            trackingDrawable.pressedButton = BTN_NONE;
            trackingDrawable.invalidateSelf();
            if (trackingView != null) {
                trackingView.invalidate();
            }
        }
        trackingView = null;
        trackingDrawable = null;
        trackingButton = BTN_NONE;
        longPressTriggered = false;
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

        float[] handleRect = computeDrawerHandleRect(w, h, d, visibleIcons.length, 1f);
        if (handleRect.length == 4 && localY >= handleRect[1] - DRAWER_DIVIDER_H_DP * 0.5f * d) {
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
        if (capsule.length < 4) {
            return false;
        }
        float pad = CAPSULE_HIT_PAD_DP * d;
        return rawX >= loc[0] + capsule[0] - pad && rawX <= loc[0] + capsule[2] + pad
                && rawY >= loc[1] + capsule[1] - pad && rawY <= loc[1] + capsule[3] + pad;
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
        float cxScreen = loc[0] + (capsule[0] + capsule[2]) * 0.5f;
        float cyScreen = loc[1] + (capsule[1] + capsule[3]) * 0.5f;
        Rect vis = new Rect();
        if (!previewView.getGlobalVisibleRect(vis) || !vis.contains(Math.round(rawX), Math.round(rawY))) {
            return false;
        }
        return !isCoveredByHigherSibling(previewView, cxScreen, cyScreen);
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

    /**
     * Computes the collapsed {@code ^} drawer anchor bounds {@code [left, top, right, bottom]}
     * in the bottom-right corner ({@code right: 24dp, bottom: 17dp}).
     */
    public static float[] computeDrawerAnchorRect(float width, float height, float density) {
        float d = density > 0f ? density : 1f;
        float size = BTN_SIZE_DP * d;
        float minH = (DRAWER_BOTTOM_DP + BTN_SIZE_DP + DRAWER_TOP_CLEARANCE_DP) * d;
        if (width < size * 2f || height < minH) {
            return new float[0];
        }
        float right = width - DRAWER_RIGHT_DP * d;
        float bottom = height - DRAWER_BOTTOM_DP * d;
        return new float[]{right - size, bottom - size, right, bottom};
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
        float collapsedW = BTN_SIZE_DP * d;
        float collapsedH = BTN_SIZE_DP * d;
        float fullW = DRAWER_CAPSULE_W_DP * d;
        float fullH = (DRAWER_PAD_V_DP * 2f
                + iconCount * DRAWER_ICON_SIZE_DP
                + Math.max(0, iconCount - 1) * DRAWER_ICON_GAP_DP
                + DRAWER_DIVIDER_H_DP
                + DRAWER_ICON_SIZE_DP) * d;
        float maxH = height - (DRAWER_BOTTOM_DP + DRAWER_TOP_CLEARANCE_DP) * d;
        if (fullH > maxH) {
            fullH = Math.max(collapsedH, maxH);
        }

        float curW = collapsedW + (fullW - collapsedW) * p;
        float curH = collapsedH + (fullH - collapsedH) * p;
        float cx = (anchor[0] + anchor[2]) * 0.5f;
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
        float iconSize = DRAWER_ICON_SIZE_DP * d;
        int distFromTopIdx = (iconCount - 1) - iconIndex;
        float top = capsule[1]
                + (DRAWER_PAD_V_DP + distFromTopIdx * (DRAWER_ICON_SIZE_DP + DRAWER_ICON_GAP_DP)) * d;
        float cx = (capsule[0] + capsule[2]) * 0.5f;
        return new float[]{cx - iconSize * 0.5f, top, cx + iconSize * 0.5f, top + iconSize};
    }

    /** Computes the bottom {@code ^} / {@code v} collapse handle slot inside the vertical capsule. */
    private static float[] computeDrawerHandleRect(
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
        float size = (BTN_SIZE_DP + (DRAWER_ICON_SIZE_DP - BTN_SIZE_DP) * p) * d;
        float padB = DRAWER_PAD_V_DP * d * p;
        float bottom = capsule[3] - padB;
        float cx = (capsule[0] + capsule[2]) * 0.5f;
        return new float[]{cx - size * 0.5f, bottom - size, cx + size * 0.5f, bottom};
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
        if (LocketPatchesSettings.isPaused()) {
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
        float[] timerState = computeCountdownState(timerStartMs, timerDurationMs, SystemClock.uptimeMillis());
        boolean showCountdown = timerState.length == 2;
        if (!gridEnabled && !showDrawer && !showCountdown) {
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
        boolean anyActive = hasAnyActiveTool(visibleIcons);

        canvas.save();
        if (pressedButton == BTN_DRAWER && progress < 0.05f) {
            canvas.scale(0.90f, 0.90f, handleCx, handleCy);
        }

        // Capsule background + hairline border
        scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
        int bgAlpha = Math.round(0x8A + (0xB3 - 0x8A) * progress);
        capsuleFillPaint.setColor((bgAlpha << 24));
        canvas.drawRoundRect(scratchRectF, radius, radius, capsuleFillPaint);

        boolean goldRimCollapsed = anyActive && progress < 0.5f;
        float strokeW = (goldRimCollapsed ? 1.15f : 1.0f) * density;
        capsuleStrokePaint.setStrokeWidth(strokeW);
        capsuleStrokePaint.setColor(goldRimCollapsed ? COLOR_BTN_STROKE_ON : COLOR_DRAWER_STROKE);
        float halfStroke = strokeW * 0.5f;
        scratchRectF.set(
                capsule[0] + halfStroke,
                capsule[1] + halfStroke,
                capsule[2] - halfStroke,
                capsule[3] - halfStroke
        );
        canvas.drawRoundRect(scratchRectF, radius - halfStroke, radius - halfStroke, capsuleStrokePaint);

        // Clip interior icons smoothly inside the expanding capsule
        if (progress > 0.05f) {
            float iconAlpha = Math.max(0f, Math.min(1f, (progress - 0.12f) / 0.88f));
            canvas.save();
            clipPath.reset();
            scratchRectF.set(capsule[0], capsule[1], capsule[2], capsule[3]);
            clipPath.addRoundRect(scratchRectF, radius, radius, Path.Direction.CW);
            canvas.clipPath(clipPath);

            int timerSec = LocketPatchesSettings.getOptionInt(LocketPatchOption.CAMERA_SELF_TIMER_SEC);
            for (int i = 0; i < visibleIcons.length; i++) {
                float[] slot = computeDrawerIconRect(width, height, density, i, visibleIcons.length, progress);
                if (slot.length == 4) {
                    int iconId = visibleIcons[i];
                    if (iconId == BTN_GRID) {
                        drawDrawerGridItem(canvas, slot, gridEnabled, style, iconAlpha);
                    } else if (iconId == BTN_TIMER) {
                        drawDrawerTimerItem(canvas, slot, timerSec, iconAlpha);
                    }
                }
            }

            // Hairline horizontal divider between stacked custom icons and bottom 'v' collapse handle
            float divY = capsule[3] - (DRAWER_PAD_V_DP + DRAWER_ICON_SIZE_DP + DRAWER_DIVIDER_H_DP * 0.5f) * density;
            float divHalfW = 8.5f * density;
            dividerPaint.setStrokeWidth(1.0f * density);
            dividerPaint.setAlpha(Math.round(0x2E * iconAlpha));
            canvas.drawLine(handleCx - divHalfW, divY, handleCx + divHalfW, divY, dividerPaint);

            canvas.restore();
        }

        // Morphing '^' -> 'v' chevron handle (rotates 180 deg smoothly with progress)
        canvas.save();
        if (pressedButton == BTN_DRAWER && progress >= 0.05f) {
            canvas.scale(0.86f, 0.86f, handleCx, handleCy);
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
            float dotR = 3.0f * density;
            float dotCx = capsule[0] + 5.5f * density;
            float dotCy = capsule[1] + 5.5f * density;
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

        if (active) {
            String label = timerSec + "s";
            btnTextPaint.setColor(withAlpha(COLOR_BTN_ICON_ON, alphaFactor));
            btnTextPaint.setTextSize((label.length() >= 3 ? 10.0f : 11.0f) * density);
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

    private static int withAlpha(int argb, float factor) {
        int baseAlpha = (argb >>> 24) & 0xff;
        int scaled = Math.max(0, Math.min(255, Math.round(baseAlpha * factor)));
        return (scaled << 24) | (argb & 0x00FFFFFF);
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
        float textSize = radius * 1.05f;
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
