package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.EditorInfo;

/**
 * Unified GPU-friendly custom {@link View} for the Rambler Bangla v40.1.0:
 * <ul>
 *   <li><b>Full Floating Voice Toolbar</b> (Vertical or Horizontal Material 3 / AMOLED pill) with
 *       Drag Handle, Hero Rambler+ Mic, Backspace (with hold-repeat), context-aware Enter/Send/Search,
 *       Language badge (tap to cycle / hold 220ms for GTA 5 language wheel), Orientation Flip,
 *       Shrink-to-Orb, and Full Keyboard.</li>
 *   <li><b>Shrinkable Circular Rambler+ Orb</b> (58dp circular orb inside a 72dp aura box) with
 *       0ms tap-to-dictate, free 2D drag anywhere on screen, and 220ms hold-to-open GTA 5 radial
 *       selection wheel (12 o'clock Expand Toolbar, 6 o'clock Full Keyboard, Left/Right Languages).</li>
 *   <li><b>Live Perimeter Waveform Border</b> rendered cleanly around BOTH the pill and circle
 *       contours via {@link RamblerBorderWaveformRenderer} with zero idle CPU usage.</li>
 * </ul>
 */
public final class RamblerFloatingVoiceToolbarView extends View {
    public static final int BTN_NONE = -1;
    public static final int BTN_DRAG_HANDLE = 0;
    public static final int BTN_MIC = 1;
    public static final int BTN_BACKSPACE = 2;
    public static final int BTN_ENTER = 3;
    public static final int BTN_KEYBOARD = 4;
    public static final int BTN_LANGUAGE = 5;
    public static final int BTN_FLIP_ORIENTATION = 6;
    public static final int BTN_SHRINK = 7;

    public static final float AURA_MARGIN_DP = 7f;
    public static final float ORB_DIAMETER_DP = 58f;
    public static final float ORB_TOTAL_SIZE_DP = ORB_DIAMETER_DP + AURA_MARGIN_DP * 2f; // 72dp
    public static final float PILL_THICKNESS_DP = 54f;

    public static final long LONG_PRESS_DELAY_MS = 220L;
    public static final long BACKSPACE_INITIAL_DELAY_MS = 380L;
    public static final long BACKSPACE_REPEAT_INTERVAL_MS = 55L;

    private static final int DEFAULT_ACCENT = 0xFF4285F4;
    private static final long SETTINGS_REFRESH_TTL_MS = 500L;

    /** Callbacks emitted by the floating toolbar &amp; circular orb interactions. */
    public interface Listener {
        void onMicClicked();

        void onBackspaceDeleteOne();

        void onEnterClicked();

        void onFullKeyboardClicked();

        void onLanguageCycleClicked();

        void onFlipOrientationClicked();

        void onShrinkToOrbClicked();

        boolean onOpenRadialWheel(
                int mode,
                float anchorOverlayX,
                float anchorOverlayY,
                float pointerOverlayX,
                float pointerOverlayY);

        void onUpdateRadialWheelPointer(float overlayX, float overlayY);

        void onCommitRadialWheel();

        void onCancelRadialWheel();

        void onDragStarted();

        void onDragFinished(int finalLeftPx, int finalTopPx, boolean isShrunkOrb);
    }

    private final float density;
    private final int touchSlop;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final RamblerBorderWaveformRenderer borderRenderer = new RamblerBorderWaveformRenderer();

    // Pre-allocated paints & geometry (zero per-frame heap allocations in onDraw)
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint idleRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint buttonBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF contourRect = new RectF();
    private final RectF tempRect = new RectF();
    private final Path iconPath = new Path();
    private final RectF dragBounds = new RectF();

    // Button hit rects indexed by BTN_* constants (0..7)
    private final RectF[] buttonRects = new RectF[8];

    // Visual & layout state
    private boolean shrunk = false;
    private boolean vertical = true;
    private int voiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
    private int speechLevel = 0;
    private String activeLanguageBadge = "US";
    private int currentImeAction = EditorInfo.IME_ACTION_NONE;
    private boolean darkMode = true;
    private boolean amoledMode = false;
    private int themeAccent = DEFAULT_ACCENT;
    private boolean reduceMotion = false;
    private RamblerWaveformSettings.SettingsSnapshot cachedWaveformSettings;
    private long waveformSettingsFetchedMs = Long.MIN_VALUE;
    private long lastFrameNanos = 0L;

    // Touch state machine
    private Listener listener;
    private boolean touchActive = false;
    private boolean dragging = false;
    private boolean wheelOpen = false;
    private boolean backspaceRepeated = false;
    private int pressedButton = BTN_NONE;
    private boolean orbPressed = false;
    private float downRawX = 0f;
    private float downRawY = 0f;
    private float lastRawX = 0f;
    private float lastRawY = 0f;
    private float downOverlayX = 0f;
    private float downOverlayY = 0f;

    private final Runnable orbWheelRunnable = new Runnable() {
        @Override
        public void run() {
            if (!touchActive || dragging || wheelOpen || !shrunk) {
                return;
            }
            Listener current = listener;
            if (current == null) {
                return;
            }
            float anchorX = currentBaseLeft() + currentEffectiveWidth() * 0.5f;
            float anchorY = currentBaseTop() + currentEffectiveHeight() * 0.5f;
            float ptrX = downOverlayX + (lastRawX - downRawX);
            float ptrY = downOverlayY + (lastRawY - downRawY);
            if (!current.onOpenRadialWheel(
                    RamblerRadialWheelView.MODE_ORB_WHEEL, anchorX, anchorY, ptrX, ptrY)) {
                return;
            }
            wheelOpen = true;
            orbPressed = false;
            try {
                performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            } catch (Throwable ignored) {
                // Haptics optional.
            }
            invalidate();
        }
    };

    private final Runnable langWheelRunnable = new Runnable() {
        @Override
        public void run() {
            if (!touchActive || dragging || wheelOpen || shrunk || pressedButton != BTN_LANGUAGE) {
                return;
            }
            Listener current = listener;
            if (current == null) {
                return;
            }
            RectF langRect = buttonRects[BTN_LANGUAGE];
            float anchorX = currentBaseLeft() + langRect.centerX();
            float anchorY = currentBaseTop() + langRect.centerY();
            float ptrX = downOverlayX + (lastRawX - downRawX);
            float ptrY = downOverlayY + (lastRawY - downRawY);
            if (!current.onOpenRadialWheel(
                    RamblerRadialWheelView.MODE_LANGUAGES_ONLY, anchorX, anchorY, ptrX, ptrY)) {
                return;
            }
            wheelOpen = true;
            try {
                performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            } catch (Throwable ignored) {
                // Haptics optional.
            }
            invalidate();
        }
    };

    private final Runnable backspaceRepeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (!touchActive || dragging || wheelOpen || shrunk || pressedButton != BTN_BACKSPACE) {
                return;
            }
            backspaceRepeated = true;
            Listener current = listener;
            if (current != null) {
                current.onBackspaceDeleteOne();
            }
            mainHandler.postDelayed(this, BACKSPACE_REPEAT_INTERVAL_MS);
        }
    };

    public RamblerFloatingVoiceToolbarView(Context context) {
        super(context);
        float d = (context != null && context.getResources() != null)
                ? context.getResources().getDisplayMetrics().density
                : 2.0f;
        this.density = d > 0f ? d : 2.0f;
        int slop = Math.round(8f * this.density);
        if (context != null) {
            try {
                slop = ViewConfiguration.get(context).getScaledTouchSlop();
            } catch (Throwable ignored) {
                // Keep density fallback.
            }
        }
        this.touchSlop = Math.max(8, slop);

        for (int i = 0; i < buttonRects.length; i++) {
            buttonRects[i] = new RectF();
        }

        setClickable(true);
        setFocusable(true);
        initPaints();
        refreshTheme();
        updateContentDescription();
    }

    private void initPaints() {
        shadowPaint.setStyle(Paint.Style.FILL);
        surfacePaint.setStyle(Paint.Style.FILL);

        idleRimPaint.setStyle(Paint.Style.STROKE);
        idleRimPaint.setStrokeWidth(dp(1.1f));

        buttonBgPaint.setStyle(Paint.Style.FILL);

        iconFillPaint.setStyle(Paint.Style.FILL);
        iconStrokePaint.setStyle(Paint.Style.STROKE);
        iconStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        iconStrokePaint.setStrokeJoin(Paint.Join.ROUND);

        badgeBgPaint.setStyle(Paint.Style.FILL);
        badgeBorderPaint.setStyle(Paint.Style.STROKE);
        badgeBorderPaint.setStrokeWidth(dp(0.9f));

        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        handlePaint.setStyle(Paint.Style.FILL);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setDragBounds(RectF bounds) {
        if (bounds != null) {
            dragBounds.set(bounds);
        } else {
            dragBounds.setEmpty();
        }
    }

    public boolean isShrunk() {
        return shrunk;
    }

    public boolean isVertical() {
        return vertical;
    }

    public int getVoiceStage() {
        return voiceStage;
    }

    public int getSpeechLevel() {
        return speechLevel;
    }

    public String getActiveLanguageBadge() {
        return activeLanguageBadge;
    }

    public int getTouchSlopForTesting() {
        return touchSlop;
    }

    public RectF getButtonBoundsForTesting(int buttonId) {
        if (buttonId < 0 || buttonId >= buttonRects.length) {
            return new RectF();
        }
        return new RectF(buttonRects[buttonId]);
    }

    public void setMode(boolean shrunkMode, boolean verticalMode) {
        if (this.shrunk == shrunkMode && this.vertical == verticalMode) {
            return;
        }
        cancelTransientInteractions();
        this.shrunk = shrunkMode;
        this.vertical = verticalMode;
        updateContentDescription();
        requestLayout();
        invalidate();
    }

    public void setActiveLanguageBadge(String badge) {
        String clean = (badge == null || badge.trim().isEmpty()) ? "US" : badge.trim();
        if (!clean.equals(this.activeLanguageBadge)) {
            this.activeLanguageBadge = clean;
            invalidate();
        }
    }

    public void setCurrentImeAction(int imeAction) {
        if (this.currentImeAction != imeAction) {
            this.currentImeAction = imeAction;
            invalidate();
        }
    }

    public void setVoiceStage(int stage) {
        int clamped = (stage == RamblerBorderWaveformRenderer.STAGE_LISTENING
                || stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING)
                ? stage
                : RamblerBorderWaveformRenderer.STAGE_IDLE;
        if (this.voiceStage == clamped) {
            return;
        }
        this.voiceStage = clamped;
        if (clamped == RamblerBorderWaveformRenderer.STAGE_IDLE) {
            this.speechLevel = 0;
        }
        lastFrameNanos = 0L;
        invalidate();
        if (clamped != RamblerBorderWaveformRenderer.STAGE_IDLE) {
            postInvalidateOnAnimation();
        }
    }

    public boolean isWheelOpenForTesting() {
        return wheelOpen;
    }

    public void setSpeechLevel(int level) {
        int clamped = Math.max(0, Math.min(100, level));
        int prev = this.speechLevel;
        this.speechLevel = clamped;
        if (voiceStage == RamblerBorderWaveformRenderer.STAGE_LISTENING) {
            if (reduceMotion) {
                if (clamped != prev) {
                    invalidate();
                }
            } else {
                postInvalidateOnAnimation();
            }
        }
    }

    public void triggerCommitSweep() {
        borderRenderer.triggerCommitSweep(SystemClock.uptimeMillis());
        lastFrameNanos = 0L;
        invalidate();
        postInvalidateOnAnimation();
    }

    public void resetVoiceBorder() {
        voiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE;
        speechLevel = 0;
        lastFrameNanos = 0L;
        borderRenderer.reset();
        invalidate();
    }

    public void refreshTheme() {
        refreshTheme(null);
    }

    public void refreshTheme(Boolean forcedDarkMode) {
        Context ctx = getContext();
        darkMode = forcedDarkMode != null ? forcedDarkMode.booleanValue() : isDarkMode(ctx);
        amoledMode = darkMode && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
        themeAccent = resolveThemeAccent(ctx);
        reduceMotion = readReduceMotion(ctx);
        waveformSettingsFetchedMs = Long.MIN_VALUE;
        invalidate();
    }

    public void cancelTransientInteractions() {
        cancelPendingRunnables();
        boolean wasWheel = wheelOpen;
        touchActive = false;
        dragging = false;
        wheelOpen = false;
        backspaceRepeated = false;
        pressedButton = BTN_NONE;
        orbPressed = false;
        setTranslationX(0f);
        setTranslationY(0f);
        if (wasWheel && listener != null) {
            listener.onCancelRadialWheel();
        }
        invalidate();
    }

    /** Computes desired pixel dimensions for the current mode (shrunk orb / vertical / horizontal). */
    public void computePreferredSizePx(int[] outWidthHeight) {
        if (outWidthHeight == null || outWidthHeight.length < 2) {
            return;
        }
        if (shrunk) {
            int size = Math.round(dp(ORB_TOTAL_SIZE_DP));
            outWidthHeight[0] = size;
            outWidthHeight[1] = size;
            return;
        }
        float aura2 = dp(AURA_MARGIN_DP * 2f);
        if (vertical) {
            float pillW = dp(PILL_THICKNESS_DP);
            float pillH = dp(6f + 14f + 44f + 38f + 38f + 36f + 34f + 34f + 38f + 6f); // 288dp
            outWidthHeight[0] = Math.round(pillW + aura2);
            outWidthHeight[1] = Math.round(pillH + aura2);
        } else {
            float pillW = dp(6f + 14f + 38f + 46f + 44f + 38f + 38f + 34f + 34f + 6f); // 298dp
            float pillH = dp(PILL_THICKNESS_DP);
            outWidthHeight[0] = Math.round(pillW + aura2);
            outWidthHeight[1] = Math.round(pillH + aura2);
        }
    }

    /** Copies the live contour rect (pill or circle, inset by aura margin) into {@code out}. */
    public void getContourBoundsInView(RectF out) {
        if (out == null) {
            return;
        }
        float aura = dp(AURA_MARGIN_DP);
        float w = getWidth() > 0 ? getWidth() : getMeasuredWidth();
        float h = getHeight() > 0 ? getHeight() : getMeasuredHeight();
        out.set(aura, aura, Math.max(aura, w - aura), Math.max(aura, h - aura));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int[] pref = new int[2];
        computePreferredSizePx(pref);
        int w = resolveSize(pref[0], widthMeasureSpec);
        int h = resolveSize(pref[1], heightMeasureSpec);
        setMeasuredDimension(w, h);
        layoutContourAndButtons(w, h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutContourAndButtons(w, h);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        cancelPendingRunnables();
        touchActive = false;
        dragging = false;
        wheelOpen = false;
        pressedButton = BTN_NONE;
        orbPressed = false;
    }

    private void layoutContourAndButtons(int width, int height) {
        float aura = dp(AURA_MARGIN_DP);
        contourRect.set(aura, aura, Math.max(aura, width - aura), Math.max(aura, height - aura));
        for (int i = 0; i < buttonRects.length; i++) {
            buttonRects[i].setEmpty();
        }
        if (shrunk) {
            buttonRects[BTN_MIC].set(0f, 0f, width, height);
            return;
        }

        float pad = dp(6f);
        if (vertical) {
            float left = contourRect.left;
            float right = contourRect.right;
            float y = contourRect.top + pad;
            y = placeVerticalSlot(BTN_DRAG_HANDLE, left, right, y, dp(14f));
            y = placeVerticalSlot(BTN_MIC, left, right, y, dp(44f));
            y = placeVerticalSlot(BTN_BACKSPACE, left, right, y, dp(38f));
            y = placeVerticalSlot(BTN_ENTER, left, right, y, dp(38f));
            y = placeVerticalSlot(BTN_LANGUAGE, left, right, y, dp(36f));
            y = placeVerticalSlot(BTN_FLIP_ORIENTATION, left, right, y, dp(34f));
            y = placeVerticalSlot(BTN_SHRINK, left, right, y, dp(34f));
            placeVerticalSlot(BTN_KEYBOARD, left, right, y, dp(38f));
        } else {
            float top = contourRect.top;
            float bottom = contourRect.bottom;
            float x = contourRect.left + pad;
            x = placeHorizontalSlot(BTN_DRAG_HANDLE, top, bottom, x, dp(14f));
            x = placeHorizontalSlot(BTN_KEYBOARD, top, bottom, x, dp(38f));
            x = placeHorizontalSlot(BTN_LANGUAGE, top, bottom, x, dp(46f));
            x = placeHorizontalSlot(BTN_MIC, top, bottom, x, dp(44f));
            x = placeHorizontalSlot(BTN_BACKSPACE, top, bottom, x, dp(38f));
            x = placeHorizontalSlot(BTN_ENTER, top, bottom, x, dp(38f));
            x = placeHorizontalSlot(BTN_FLIP_ORIENTATION, top, bottom, x, dp(34f));
            placeHorizontalSlot(BTN_SHRINK, top, bottom, x, dp(34f));
        }
    }

    private float placeVerticalSlot(int id, float left, float right, float top, float height) {
        buttonRects[id].set(left, top, right, top + height);
        return top + height;
    }

    private float placeHorizontalSlot(int id, float top, float bottom, float left, float width) {
        buttonRects[id].set(left, top, left + width, bottom);
        return left + width;
    }

    private int hitTestToolbarButton(float x, float y) {
        for (int i = 0; i < buttonRects.length; i++) {
            if (buttonRects[i].contains(x, y)) {
                return i;
            }
        }
        return BTN_NONE;
    }

    // ---- Touch State Machine (0ms Tap, 120fps Drag Anywhere, 220ms GTA 5 Radial Wheel) ----

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event == null) {
            return false;
        }
        int action = event.getActionMasked();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                return handleActionDown(event);
            case MotionEvent.ACTION_MOVE:
                return handleActionMove(event);
            case MotionEvent.ACTION_UP:
                return handleActionUp(event);
            case MotionEvent.ACTION_CANCEL:
                return handleActionCancel();
            default:
                return touchActive;
        }
    }

    private boolean handleActionDown(MotionEvent event) {
        cancelPendingRunnables();
        touchActive = true;
        dragging = false;
        wheelOpen = false;
        backspaceRepeated = false;
        downRawX = event.getRawX();
        downRawY = event.getRawY();
        lastRawX = downRawX;
        lastRawY = downRawY;
        downOverlayX = currentBaseLeft() + event.getX();
        downOverlayY = currentBaseTop() + event.getY();

        if (shrunk) {
            orbPressed = true;
            pressedButton = BTN_MIC;
            mainHandler.postDelayed(orbWheelRunnable, LONG_PRESS_DELAY_MS);
            invalidate();
            return true;
        }

        orbPressed = false;
        pressedButton = hitTestToolbarButton(event.getX(), event.getY());
        if (pressedButton == BTN_BACKSPACE) {
            mainHandler.postDelayed(backspaceRepeatRunnable, BACKSPACE_INITIAL_DELAY_MS);
        } else if (pressedButton == BTN_LANGUAGE) {
            mainHandler.postDelayed(langWheelRunnable, LONG_PRESS_DELAY_MS);
        }
        invalidate();
        return true;
    }

    private boolean handleActionMove(MotionEvent event) {
        if (!touchActive) {
            return false;
        }
        lastRawX = event.getRawX();
        lastRawY = event.getRawY();
        float dx = lastRawX - downRawX;
        float dy = lastRawY - downRawY;

        if (wheelOpen) {
            Listener current = listener;
            if (current != null) {
                current.onUpdateRadialWheelPointer(downOverlayX + dx, downOverlayY + dy);
            }
            return true;
        }

        if (!dragging) {
            float slopThreshold = (!shrunk && pressedButton == BTN_DRAG_HANDLE)
                    ? Math.max(4f, touchSlop * 0.5f)
                    : touchSlop;
            if (dx * dx + dy * dy >= slopThreshold * slopThreshold) {
                cancelPendingRunnables();
                dragging = true;
                orbPressed = false;
                pressedButton = BTN_NONE;
                invalidate();
                Listener current = listener;
                if (current != null) {
                    current.onDragStarted();
                }
            }
        }

        if (dragging) {
            applyClampedDragTranslation(dx, dy);
        }
        return true;
    }

    private boolean handleActionUp(MotionEvent event) {
        if (!touchActive) {
            return false;
        }
        cancelPendingRunnables();
        touchActive = false;

        if (wheelOpen) {
            wheelOpen = false;
            orbPressed = false;
            pressedButton = BTN_NONE;
            invalidate();
            Listener current = listener;
            if (current != null) {
                current.onCommitRadialWheel();
            }
            return true;
        }

        if (dragging) {
            dragging = false;
            int finalLeft = Math.round(currentBaseLeft() + getTranslationX());
            int finalTop = Math.round(currentBaseTop() + getTranslationY());
            orbPressed = false;
            pressedButton = BTN_NONE;
            invalidate();
            Listener current = listener;
            if (current != null) {
                current.onDragFinished(finalLeft, finalTop, shrunk);
            }
            return true;
        }

        int targetButton = shrunk ? BTN_MIC : pressedButton;
        boolean didRepeatBackspace = backspaceRepeated;
        orbPressed = false;
        pressedButton = BTN_NONE;
        backspaceRepeated = false;
        invalidate();

        performClick();
        dispatchButtonTap(targetButton, didRepeatBackspace);
        return true;
    }

    private boolean handleActionCancel() {
        if (!touchActive) {
            return false;
        }
        cancelTransientInteractions();
        return true;
    }

    private void dispatchButtonTap(int buttonId, boolean didRepeatBackspace) {
        Listener current = listener;
        if (current == null || buttonId == BTN_NONE || buttonId == BTN_DRAG_HANDLE) {
            return;
        }
        switch (buttonId) {
            case BTN_MIC:
                current.onMicClicked();
                break;
            case BTN_BACKSPACE:
                if (!didRepeatBackspace) {
                    current.onBackspaceDeleteOne();
                }
                break;
            case BTN_ENTER:
                current.onEnterClicked();
                break;
            case BTN_KEYBOARD:
                current.onFullKeyboardClicked();
                break;
            case BTN_LANGUAGE:
                current.onLanguageCycleClicked();
                break;
            case BTN_FLIP_ORIENTATION:
                current.onFlipOrientationClicked();
                break;
            case BTN_SHRINK:
                current.onShrinkToOrbClicked();
                break;
            default:
                break;
        }
    }

    private void applyClampedDragTranslation(float rawDx, float rawDy) {
        int baseLeft = currentBaseLeft();
        int baseTop = currentBaseTop();
        float targetLeft = baseLeft + rawDx;
        float targetTop = baseTop + rawDy;
        if (!dragBounds.isEmpty()) {
            int effW = currentEffectiveWidth();
            int effH = currentEffectiveHeight();
            float maxLeft = Math.max(dragBounds.left, dragBounds.right - effW);
            float maxTop = Math.max(dragBounds.top, dragBounds.bottom - effH);
            targetLeft = clamp(targetLeft, dragBounds.left, maxLeft);
            targetTop = clamp(targetTop, dragBounds.top, maxTop);
        }
        setTranslationX(targetLeft - baseLeft);
        setTranslationY(targetTop - baseTop);
    }

    private int currentBaseLeft() {
        android.view.ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp instanceof android.view.ViewGroup.MarginLayoutParams mlp
                && (isLayoutRequested() || (getLeft() == 0 && mlp.leftMargin != 0))) {
            return mlp.leftMargin;
        }
        return getLeft();
    }

    private int currentBaseTop() {
        android.view.ViewGroup.LayoutParams lp = getLayoutParams();
        if (lp instanceof android.view.ViewGroup.MarginLayoutParams mlp
                && (isLayoutRequested() || (getTop() == 0 && mlp.topMargin != 0))) {
            return mlp.topMargin;
        }
        return getTop();
    }

    private int currentEffectiveWidth() {
        if (!isLayoutRequested() && getWidth() > 0) {
            return getWidth();
        }
        int[] pref = new int[2];
        computePreferredSizePx(pref);
        return pref[0];
    }

    private int currentEffectiveHeight() {
        if (!isLayoutRequested() && getHeight() > 0) {
            return getHeight();
        }
        int[] pref = new int[2];
        computePreferredSizePx(pref);
        return pref[1];
    }

    private void cancelPendingRunnables() {
        mainHandler.removeCallbacks(orbWheelRunnable);
        mainHandler.removeCallbacks(langWheelRunnable);
        mainHandler.removeCallbacks(backspaceRepeatRunnable);
    }

    // ---- Rendering ----

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (contourRect.width() <= 0f || contourRect.height() <= 0f) {
            return;
        }

        float cornerRadius = shrunk
                ? Math.min(contourRect.width(), contourRect.height()) * 0.5f
                : Math.min(contourRect.width(), contourRect.height()) * 0.5f;

        // 1. Soft elevation drop shadow
        int shadowColor = darkMode ? 0x5C000000 : 0x26000000;
        shadowPaint.setColor(shadowColor);
        tempRect.set(
                contourRect.left - dp(1f),
                contourRect.top + dp(2.2f),
                contourRect.right + dp(1f),
                contourRect.bottom + dp(3.2f));
        canvas.drawRoundRect(tempRect, cornerRadius + dp(1f), cornerRadius + dp(1f), shadowPaint);

        // 2. Material 3 / AMOLED sleek surface fill
        int surfaceColor = amoledMode
                ? 0xFF000000
                : (darkMode ? 0xFF1E2025 : 0xFFF4F6FA);
        if (shrunk && orbPressed) {
            surfaceColor = blendColor(surfaceColor, themeAccent, 0.22f);
        }
        surfacePaint.setColor(surfaceColor);
        canvas.drawRoundRect(contourRect, cornerRadius, cornerRadius, surfacePaint);

        // 3. Subtle hairline border when idle (crisp contrast on AMOLED & Light screens)
        int rimColor = amoledMode
                ? 0x3DFFFFFF
                : (darkMode ? 0x26FFFFFF : 0x1A000000);
        idleRimPaint.setColor(rimColor);
        canvas.drawRoundRect(contourRect, cornerRadius, cornerRadius, idleRimPaint);

        // 4. Content (Circular Orb OR Full Floating Toolbar controls)
        if (shrunk) {
            drawShrunkOrbContent(canvas);
        } else {
            drawFullToolbarControls(canvas);
        }

        // 5. Live Animated Perimeter Waveform Border (Listening / Processing / 280ms Commit Sweep)
        long nowUptimeMs = SystemClock.uptimeMillis();
        boolean needsBorder = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE
                || borderRenderer.isAnimating(voiceStage, nowUptimeMs);
        if (needsBorder) {
            float dt = computeFrameDtSeconds();
            RamblerWaveformSettings.SettingsSnapshot settings = resolveWaveformSettingsCached(nowUptimeMs);
            boolean keepDrawing = borderRenderer.drawBorder(
                    canvas,
                    contourRect,
                    cornerRadius,
                    density,
                    darkMode,
                    themeAccent,
                    settings,
                    voiceStage,
                    dt,
                    speechLevel / 100f,
                    reduceMotion,
                    nowUptimeMs);
            if (keepDrawing && getVisibility() == View.VISIBLE) {
                postInvalidateOnAnimation();
            }
        } else {
            lastFrameNanos = 0L;
        }
    }

    private void drawShrunkOrbContent(Canvas canvas) {
        float cx = contourRect.centerX();
        float cy = contourRect.centerY();
        boolean activeVoice = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE;

        // Subtle inner active glow wash while Listening / Processing
        if (activeVoice) {
            int wash = applyAlpha(themeAccent, darkMode ? 0.24f : 0.16f);
            buttonBgPaint.setColor(wash);
            canvas.drawCircle(cx, cy, contourRect.width() * 0.44f, buttonBgPaint);
        }

        // Rambler+ Mic + 4-point AI Sparkle shifted gently up to make room for micro-badge
        int iconColor = activeVoice
                ? (darkMode ? Color.WHITE : themeAccent)
                : (darkMode ? 0xFFF1F3F6 : 0xFF1E222A);
        drawRamblerMicSparkleIcon(canvas, cx, cy - dp(4.5f), dp(12f), iconColor);

        // Sleek bottom-rim language micro-badge pill ("US" / "বাং" / "abc")
        String compactBadge = compactOrbBadge(activeLanguageBadge);
        badgeTextPaint.setTextSize(dp(compactBadge.length() >= 4 ? 7.8f : 8.6f));
        float textW = badgeTextPaint.measureText(compactBadge);
        float pillW = clamp(textW + dp(10f), dp(24f), contourRect.width() * 0.72f);
        float pillH = dp(13.5f);
        float pillCy = contourRect.bottom - dp(9.5f);
        tempRect.set(cx - pillW * 0.5f, pillCy - pillH * 0.5f, cx + pillW * 0.5f, pillCy + pillH * 0.5f);

        int badgeBg = amoledMode
                ? 0xFF14161B
                : (darkMode ? 0xFF2B2F39 : 0xFFE3E8F2);
        badgeBgPaint.setColor(badgeBg);
        canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, badgeBgPaint);

        badgeBorderPaint.setColor(activeVoice
                ? applyAlpha(themeAccent, 0.75f)
                : (darkMode ? 0x33FFFFFF : 0x1F000000));
        canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, badgeBorderPaint);

        badgeTextPaint.setColor(darkMode ? 0xFFE8EAED : 0xFF1F2329);
        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        float textBaseline = pillCy - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(compactBadge, cx, textBaseline, badgeTextPaint);
    }

    private void drawFullToolbarControls(Canvas canvas) {
        int fgNormal = darkMode ? 0xFFE8EAED : 0xFF1E222A;
        int fgMuted = darkMode ? 0xB8E8EAED : 0xB31E222A;
        int pressedBg = darkMode ? 0x2EFFFFFF : 0x1C000000;
        boolean activeVoice = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE;

        // 1. Drag Handle
        RectF handleRect = buttonRects[BTN_DRAG_HANDLE];
        handlePaint.setColor(darkMode ? 0x55FFFFFF : 0x3D000000);
        if (vertical) {
            float hw = dp(18f);
            float hh = dp(3.2f);
            tempRect.set(
                    handleRect.centerX() - hw * 0.5f,
                    handleRect.centerY() - hh * 0.5f,
                    handleRect.centerX() + hw * 0.5f,
                    handleRect.centerY() + hh * 0.5f);
            canvas.drawRoundRect(tempRect, hh * 0.5f, hh * 0.5f, handlePaint);
        } else {
            float hw = dp(3.2f);
            float hh = dp(18f);
            tempRect.set(
                    handleRect.centerX() - hw * 0.5f,
                    handleRect.centerY() - hh * 0.5f,
                    handleRect.centerX() + hw * 0.5f,
                    handleRect.centerY() + hh * 0.5f);
            canvas.drawRoundRect(tempRect, hw * 0.5f, hw * 0.5f, handlePaint);
        }

        // 2. Hero Rambler+ Mic button
        RectF micRect = buttonRects[BTN_MIC];
        float micR = dp(19.5f);
        int heroFill;
        int heroFg;
        if (activeVoice) {
            heroFill = themeAccent;
            heroFg = isLightColor(themeAccent) ? 0xFF121418 : Color.WHITE;
        } else if (pressedButton == BTN_MIC) {
            heroFill = blendColor(darkMode ? 0xFF2E323D : 0xFFDDE3EE, themeAccent, 0.25f);
            heroFg = fgNormal;
        } else {
            heroFill = amoledMode ? 0xFF181B22 : (darkMode ? 0xFF2C303A : 0xFFE3E8F2);
            heroFg = fgNormal;
        }
        buttonBgPaint.setColor(heroFill);
        canvas.drawCircle(micRect.centerX(), micRect.centerY(), micR, buttonBgPaint);
        drawRamblerMicSparkleIcon(canvas, micRect.centerX(), micRect.centerY(), dp(10.8f), heroFg);

        // 3. Backspace
        drawButtonPressCircle(canvas, BTN_BACKSPACE, pressedBg);
        drawBackspaceIcon(canvas, buttonRects[BTN_BACKSPACE].centerX(), buttonRects[BTN_BACKSPACE].centerY(), dp(9.5f), fgNormal);

        // 4. Enter / IME Action
        drawButtonPressCircle(canvas, BTN_ENTER, pressedBg);
        drawEnterActionIcon(canvas, buttonRects[BTN_ENTER].centerX(), buttonRects[BTN_ENTER].centerY(), dp(9.5f), fgNormal);

        // 5. Language badge chip
        drawLanguageButton(canvas, buttonRects[BTN_LANGUAGE], pressedButton == BTN_LANGUAGE);

        // 6. Orientation Flip
        drawButtonPressCircle(canvas, BTN_FLIP_ORIENTATION, pressedBg);
        drawOrientationFlipIcon(
                canvas,
                buttonRects[BTN_FLIP_ORIENTATION].centerX(),
                buttonRects[BTN_FLIP_ORIENTATION].centerY(),
                dp(8.5f),
                fgMuted);

        // 7. Shrink to Circular Orb
        drawButtonPressCircle(canvas, BTN_SHRINK, pressedBg);
        drawShrinkOrbIcon(
                canvas,
                buttonRects[BTN_SHRINK].centerX(),
                buttonRects[BTN_SHRINK].centerY(),
                dp(8.5f),
                fgMuted);

        // 8. Full Keyboard
        drawButtonPressCircle(canvas, BTN_KEYBOARD, pressedBg);
        drawKeyboardIcon(
                canvas,
                buttonRects[BTN_KEYBOARD].centerX(),
                buttonRects[BTN_KEYBOARD].centerY(),
                dp(9.5f),
                fgNormal);
    }

    private void drawButtonPressCircle(Canvas canvas, int buttonId, int pressedBg) {
        if (pressedButton != buttonId) {
            return;
        }
        RectF r = buttonRects[buttonId];
        buttonBgPaint.setColor(pressedBg);
        canvas.drawCircle(r.centerX(), r.centerY(), dp(16.5f), buttonBgPaint);
    }

    private void drawLanguageButton(Canvas canvas, RectF rect, boolean pressed) {
        float chipW = Math.min(rect.width() - dp(4f), dp(44f));
        float chipH = dp(24f);
        tempRect.set(
                rect.centerX() - chipW * 0.5f,
                rect.centerY() - chipH * 0.5f,
                rect.centerX() + chipW * 0.5f,
                rect.centerY() + chipH * 0.5f);
        int bg = pressed
                ? blendColor(darkMode ? 0xFF343844 : 0xFFD5DCE8, themeAccent, 0.25f)
                : (amoledMode ? 0xFF161820 : (darkMode ? 0xFF2A2E38 : 0xFFE4E9F2));
        badgeBgPaint.setColor(bg);
        canvas.drawRoundRect(tempRect, chipH * 0.5f, chipH * 0.5f, badgeBgPaint);

        badgeBorderPaint.setColor(darkMode ? 0x2EFFFFFF : 0x18000000);
        canvas.drawRoundRect(tempRect, chipH * 0.5f, chipH * 0.5f, badgeBorderPaint);

        String label = activeLanguageBadge;
        float textSizeDp = label.length() >= 6 ? 8.8f : (label.length() >= 4 ? 9.8f : 10.8f);
        float maxTextW = Math.max(dp(12f), chipW - dp(6f));
        badgeTextPaint.setTextSize(dp(textSizeDp));
        float measured = badgeTextPaint.measureText(label);
        if (measured > maxTextW && measured > 0f) {
            float fittedPx = Math.max(dp(6.8f), badgeTextPaint.getTextSize() * (maxTextW / measured));
            badgeTextPaint.setTextSize(fittedPx);
        }
        badgeTextPaint.setColor(darkMode ? 0xFFF1F3F6 : 0xFF1E222A);
        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        float baseline = rect.centerY() - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(label, rect.centerX(), baseline, badgeTextPaint);
    }

    // ---- Crisp Custom Canvas Vector Icons (ZERO broken Unicode glyphs) ----

    private void drawRamblerMicSparkleIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconFillPaint.setColor(color);
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(Math.max(dp(1.5f), size * 0.145f));

        // Slightly shift mic left so 4-point Rambler+ AI sparkle balances cleanly on upper-right
        float mx = cx - size * 0.14f;
        float capW = size * 0.44f;
        float capH = size * 0.86f;
        float capTop = cy - size * 0.68f;
        tempRect.set(mx - capW * 0.5f, capTop, mx + capW * 0.5f, capTop + capH);
        canvas.drawRoundRect(tempRect, capW * 0.5f, capW * 0.5f, iconFillPaint);

        // Cradle arc
        float cradleR = size * 0.46f;
        float cradleCy = capTop + capH - capW * 0.45f;
        tempRect.set(mx - cradleR, cradleCy - cradleR, mx + cradleR, cradleCy + cradleR);
        canvas.drawArc(tempRect, 12f, 156f, false, iconStrokePaint);

        // Stem + foot
        float stemTop = cradleCy + cradleR;
        float stemBot = stemTop + size * 0.30f;
        canvas.drawLine(mx, stemTop, mx, stemBot, iconStrokePaint);
        canvas.drawLine(mx - size * 0.28f, stemBot, mx + size * 0.28f, stemBot, iconStrokePaint);

        // 4-point Rambler+ AI sparkle at upper-right
        float sx = cx + size * 0.56f;
        float sy = cy - size * 0.46f;
        float outerR = size * 0.34f;
        float innerR = outerR * 0.32f;
        iconPath.reset();
        iconPath.moveTo(sx, sy - outerR);
        iconPath.lineTo(sx + innerR, sy - innerR);
        iconPath.lineTo(sx + outerR, sy);
        iconPath.lineTo(sx + innerR, sy + innerR);
        iconPath.lineTo(sx, sy + outerR);
        iconPath.lineTo(sx - innerR, sy + innerR);
        iconPath.lineTo(sx - outerR, sy);
        iconPath.lineTo(sx - innerR, sy - innerR);
        iconPath.close();
        canvas.drawPath(iconPath, iconFillPaint);
    }

    private void drawBackspaceIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.65f));

        float left = cx - size * 0.92f;
        float midLeft = cx - size * 0.38f;
        float right = cx + size * 0.88f;
        float top = cy - size * 0.62f;
        float bot = cy + size * 0.62f;

        iconPath.reset();
        iconPath.moveTo(midLeft, top);
        iconPath.lineTo(right, top);
        iconPath.lineTo(right, bot);
        iconPath.lineTo(midLeft, bot);
        iconPath.lineTo(left, cy);
        iconPath.close();
        canvas.drawPath(iconPath, iconStrokePaint);

        // Crisp inner 'X'
        float xCx = cx + size * 0.22f;
        float xr = size * 0.26f;
        canvas.drawLine(xCx - xr, cy - xr, xCx + xr, cy + xr, iconStrokePaint);
        canvas.drawLine(xCx + xr, cy - xr, xCx - xr, cy + xr, iconStrokePaint);
    }

    private void drawEnterActionIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.75f));

        if (currentImeAction == EditorInfo.IME_ACTION_SEARCH) {
            float r = size * 0.52f;
            float gx = cx - size * 0.16f;
            float gy = cy - size * 0.16f;
            canvas.drawCircle(gx, gy, r, iconStrokePaint);
            canvas.drawLine(
                    gx + r * 0.72f, gy + r * 0.72f,
                    cx + size * 0.78f, cy + size * 0.78f,
                    iconStrokePaint);
            return;
        }
        if (currentImeAction == EditorInfo.IME_ACTION_SEND) {
            iconPath.reset();
            iconPath.moveTo(cx - size * 0.75f, cy - size * 0.65f);
            iconPath.lineTo(cx + size * 0.82f, cy);
            iconPath.lineTo(cx - size * 0.75f, cy + size * 0.65f);
            iconPath.lineTo(cx - size * 0.42f, cy);
            iconPath.close();
            canvas.drawPath(iconPath, iconStrokePaint);
            return;
        }

        // Standard Enter return arrow
        float right = cx + size * 0.68f;
        float left = cx - size * 0.68f;
        float top = cy - size * 0.52f;
        float midY = cy + size * 0.16f;
        float head = size * 0.34f;

        iconPath.reset();
        iconPath.moveTo(right, top);
        iconPath.lineTo(right, midY);
        iconPath.lineTo(left, midY);
        canvas.drawPath(iconPath, iconStrokePaint);

        iconPath.reset();
        iconPath.moveTo(left + head, midY - head);
        iconPath.lineTo(left, midY);
        iconPath.lineTo(left + head, midY + head);
        canvas.drawPath(iconPath, iconStrokePaint);
    }

    private void drawKeyboardIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.55f));
        iconFillPaint.setColor(color);

        float w = size * 0.96f;
        float h = size * 0.68f;
        tempRect.set(cx - w, cy - h, cx + w, cy + h);
        canvas.drawRoundRect(tempRect, dp(2.3f), dp(2.3f), iconStrokePaint);

        float dotR = dp(1.05f);
        float row1Y = cy - h * 0.34f;
        float row2Y = cy + h * 0.04f;
        for (int col = -2; col <= 2; col++) {
            float kx = cx + col * (w * 0.34f);
            canvas.drawCircle(kx, row1Y, dotR, iconFillPaint);
            if (col >= -1 && col <= 1) {
                canvas.drawCircle(kx, row2Y, dotR, iconFillPaint);
            }
        }
        float spaceY = cy + h * 0.48f;
        canvas.drawLine(cx - w * 0.42f, spaceY, cx + w * 0.42f, spaceY, iconStrokePaint);
    }

    private void drawOrientationFlipIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.65f));
        float span = size * 0.78f;
        float head = size * 0.34f;

        if (vertical) {
            // Double horizontal arrow <-> (switch to Horizontal)
            canvas.drawLine(cx - span, cy, cx + span, cy, iconStrokePaint);
            iconPath.reset();
            iconPath.moveTo(cx - span + head, cy - head);
            iconPath.lineTo(cx - span, cy);
            iconPath.lineTo(cx - span + head, cy + head);
            iconPath.moveTo(cx + span - head, cy - head);
            iconPath.lineTo(cx + span, cy);
            iconPath.lineTo(cx + span - head, cy + head);
            canvas.drawPath(iconPath, iconStrokePaint);
        } else {
            // Double vertical arrow (switch to Vertical)
            canvas.drawLine(cx, cy - span, cx, cy + span, iconStrokePaint);
            iconPath.reset();
            iconPath.moveTo(cx - head, cy - span + head);
            iconPath.lineTo(cx, cy - span);
            iconPath.lineTo(cx + head, cy - span + head);
            iconPath.moveTo(cx - head, cy + span - head);
            iconPath.lineTo(cx, cy + span);
            iconPath.lineTo(cx + head, cy + span - head);
            canvas.drawPath(iconPath, iconStrokePaint);
        }
    }

    private void drawShrinkOrbIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.55f));
        iconFillPaint.setColor(color);

        // Outer circular orb ring + centered solid core dot (shrink to Circular Orb)
        canvas.drawCircle(cx, cy, size * 0.72f, iconStrokePaint);
        canvas.drawCircle(cx, cy, size * 0.28f, iconFillPaint);
    }

    private static String compactOrbBadge(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "US";
        }
        String trimmed = raw.trim();
        if (trimmed.contains("\u2192")) {
            return "abc";
        }
        if (trimmed.length() <= 5) {
            return trimmed;
        }
        return trimmed.substring(0, 4);
    }

    private float computeFrameDtSeconds() {
        long nowNanos = SystemClock.elapsedRealtimeNanos();
        float dt;
        if (lastFrameNanos == 0L) {
            dt = 1f / 60f;
        } else {
            dt = (nowNanos - lastFrameNanos) * 1e-9f;
            if (dt <= 0f || dt > 0.06f) {
                dt = 1f / 60f;
            }
        }
        lastFrameNanos = nowNanos;
        return dt;
    }

    private RamblerWaveformSettings.SettingsSnapshot resolveWaveformSettingsCached(long nowMs) {
        RamblerWaveformSettings.SettingsSnapshot current = cachedWaveformSettings;
        if (current != null && waveformSettingsFetchedMs != Long.MIN_VALUE) {
            long age = nowMs - waveformSettingsFetchedMs;
            if (age >= 0L && age < SETTINGS_REFRESH_TTL_MS) {
                return current;
            }
        }
        RamblerWaveformSettings.SettingsSnapshot fresh =
                RamblerWaveformSettings.snapshot(getContext());
        cachedWaveformSettings = fresh;
        waveformSettingsFetchedMs = nowMs;
        return fresh;
    }

    private void updateContentDescription() {
        if (shrunk) {
            setContentDescription(
                    "Rambler Voice Orb. Tap to dictate, drag to move anywhere, hold for languages and expand.");
        } else {
            setContentDescription("Rambler Floating Voice Toolbar. Drag anywhere to reposition.");
        }
    }

    private float dp(float value) {
        return value * density;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int applyAlpha(int color, float factor) {
        int a = Math.round(Color.alpha(color) * clamp(factor, 0f, 1f));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int blendColor(int base, int overlay, float ratio) {
        float t = clamp(ratio, 0f, 1f);
        int a = Color.alpha(base);
        int r = Math.round(Color.red(base) * (1f - t) + Color.red(overlay) * t);
        int g = Math.round(Color.green(base) * (1f - t) + Color.green(overlay) * t);
        int b = Math.round(Color.blue(base) * (1f - t) + Color.blue(overlay) * t);
        return Color.argb(a, r, g, b);
    }

    private static boolean isLightColor(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return (0.299f * r + 0.587f * g + 0.114f * b) > 175f;
    }

    private static boolean isDarkMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int resolveThemeAccent(Context context) {
        if (context == null) {
            return DEFAULT_ACCENT;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return context.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignored) {
                // Fall back to theme attribute.
            }
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return out.data;
            }
        } catch (Throwable ignored) {
            // Fall back to default accent.
        }
        return DEFAULT_ACCENT;
    }

    private static boolean readReduceMotion(Context context) {
        if (context == null) {
            return false;
        }
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
