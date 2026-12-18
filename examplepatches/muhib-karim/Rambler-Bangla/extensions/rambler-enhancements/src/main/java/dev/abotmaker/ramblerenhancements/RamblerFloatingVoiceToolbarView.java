package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import java.util.Locale;

/**
 * Unified GPU-friendly custom {@link View} for the Rambler Bangla Floating Voice Toolbar
 * (Vertical/Horizontal Material 3 / AMOLED pill) and Shrinkable Circular Rambler+ Orb,
 * with live perimeter waveform borders and zero per-frame allocations in {@link #onDraw(Canvas)}.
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
    public static final int BTN_SETTINGS = 8;

    public static final int[] DEFAULT_BUTTON_ORDER = {
            BTN_MIC, BTN_BACKSPACE, BTN_ENTER, BTN_LANGUAGE,
            BTN_SETTINGS, BTN_FLIP_ORIENTATION, BTN_SHRINK, BTN_KEYBOARD
    };

    public static final float AURA_MARGIN_DP = 7f;
    public static final float ORB_DIAMETER_DP = 58f;
    public static final float ORB_TOTAL_SIZE_DP = ORB_DIAMETER_DP + AURA_MARGIN_DP * 2f;
    public static final float PILL_THICKNESS_DP = 54f;

    public static final int EDGE_DOCK_NONE = 0;
    public static final int EDGE_DOCK_LEFT = -1;
    public static final int EDGE_DOCK_RIGHT = 1;

    public static final long LONG_PRESS_DELAY_MS = 185L;
    public static final long BACKSPACE_INITIAL_DELAY_MS = 380L;
    public static final long BACKSPACE_REPEAT_INTERVAL_MS = 55L;
    public static final long REORDER_HOLD_DELAY_MS = 420L;
    public static final long REORDER_IDLE_TIMEOUT_MS = 4500L;
    static final float EDGE_DOCK_PUSH_DP = 16f;
    static final float EDGE_DOCK_MAX_OVERSCROLL_DP = 28f;
    static final float EDGE_DOCK_FLING_DP_PER_SEC = 1200f;
    static final float EDGE_DOCK_FLING_NEAR_EDGE_DP = 36f;
    static final float EDGE_DOCK_FLING_MIN_DX_DP = 48f;

    private static final int BANGLA_MODE_TINT = 0xFF10B981;
    private static final int MIXED_MODE_TINT = 0xFFF59E0B;
    private static final long SETTINGS_REFRESH_TTL_MS = 500L;

    public interface Listener {
        void onMicClicked();
        void onBackspaceDeleteOne();
        void onEnterClicked();
        void onFullKeyboardClicked();
        void onLanguageCycleClicked();
        void onFlipOrientationClicked();
        void onShrinkToOrbClicked();
        default void onSettingsClicked() {}
        default void onButtonOrderChanged(int[] newOrder) {}
        default void onReorderModeChanged(boolean active) {}
        boolean onOpenRadialWheel(int mode, float anchorOverlayX, float anchorOverlayY, float pointerOverlayX, float pointerOverlayY);
        void onUpdateRadialWheelPointer(float overlayX, float overlayY);
        void onCommitRadialWheel();
        void onCancelRadialWheel();
        void onDragStarted();
        void onDragFinished(int finalLeftPx, int finalTopPx, boolean isShrunkOrb);
        void onEdgeDockRequested(int side, int centerYPx, boolean isShrunkOrb);
        default void onInteractionCancelled() {}
    }

    private final float density;
    private final int touchSlop;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final RamblerBorderWaveformRenderer borderRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator orbBrandAnimator =
            new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();

    private final Paint shadowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint surfacePaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint idleRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint buttonBgPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint iconFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint badgeBgPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint badgeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint handlePaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint.FontMetrics fmScratch = new Paint.FontMetrics();

    private final RectF contourRect = new RectF(), tempRect = new RectF(), dragBounds = new RectF();
    private final Path iconPath = new Path();
    private final RectF[] buttonRects = new RectF[9];
    private final int[] buttonOrder = DEFAULT_BUTTON_ORDER.clone();
    private final int[] sizeScratch = new int[2];

    private boolean shrunk, vertical = true, darkMode = true, reduceMotion, sideDockEnabled = true;
    private int voiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE, speechLevel;
    private String activeLanguageBadge = "US";
    private int currentImeAction = EditorInfo.IME_ACTION_NONE;
    private RamblerKeyboardThemeSampler.KeyboardPalette keyboardPalette;
    private RamblerWaveformSettings.SettingsSnapshot cachedWaveformSettings;
    private long waveformSettingsFetchedMs = Long.MIN_VALUE, lastFrameNanos;
    private boolean cachedOfflineVoiceMode;
    private long offlineModeFetchedMs = Long.MIN_VALUE;

    private Listener listener;
    private boolean touchActive, dragging, wheelOpen, backspaceRepeated, orbPressed, reorderMode;
    private int pressedButton = BTN_NONE, edgeDockPreviewSide = EDGE_DOCK_NONE, reorderDraggedButton = BTN_NONE;
    private float downRawX, downRawY, lastRawX, lastRawY, downOverlayX, downOverlayY;
    private float prevMoveRawX, prevMoveRawY, dragVxPxPerSec, dragVyPxPerSec, reorderDragOffsetPx;
    private long prevMoveTimeMs;
    // Exact field name asserted reflectively by RamblerUiAndSystemAuditFixesTest
    private boolean reorderOrderDirty = false;

    private final Runnable reorderHoldRunnable = () -> {
        if (touchActive && !dragging && !wheelOpen && !shrunk && !reorderMode && isReorderHoldTriggerButton(pressedButton)) {
            enterReorderModeInternal(pressedButton == BTN_DRAG_HANDLE ? BTN_NONE : pressedButton);
        }
    };
    private final Runnable reorderIdleExitRunnable = () -> {
        if (reorderMode && reorderDraggedButton == BTN_NONE) exitReorderMode();
    };
    private final Runnable orbWheelRunnable = () -> openWheelOnHold(true);
    private final Runnable langWheelRunnable = () -> openWheelOnHold(false);
    private final Runnable backspaceRepeatRunnable = new Runnable() {
        @Override
        public void run() {
            if (!touchActive || dragging || wheelOpen || shrunk || pressedButton != BTN_BACKSPACE) return;
            backspaceRepeated = true;
            if (listener != null) listener.onBackspaceDeleteOne();
            mainHandler.postDelayed(this, BACKSPACE_REPEAT_INTERVAL_MS);
        }
    };

    public RamblerFloatingVoiceToolbarView(Context context) {
        super(context);
        this.density = RamblerWaveformPrimitives.densityOrDefault(context, 2.0f);
        int slop = Math.round(8f * density);
        if (context != null) {
            try { slop = ViewConfiguration.get(context).getScaledTouchSlop(); } catch (Throwable ignored) {}
        }
        this.touchSlop = Math.max(8, slop);
        for (int i = 0; i < buttonRects.length; i++) buttonRects[i] = new RectF();

        idleRimPaint.setStyle(Paint.Style.STROKE);
        idleRimPaint.setStrokeWidth(dp(1.1f));
        badgeBorderPaint.setStyle(Paint.Style.STROKE);
        badgeBorderPaint.setStrokeWidth(dp(0.9f));
        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        setClickable(true);
        setFocusable(true);
        refreshTheme();
        updateContentDescription();
    }

    private void openWheelOnHold(boolean forOrb) {
        if (!touchActive || dragging || wheelOpen || shrunk != forOrb || (!forOrb && pressedButton != BTN_LANGUAGE)) {
            return;
        }
        Listener current = listener;
        if (current == null) return;
        float anchorX = currentBaseLeft() + (forOrb ? currentEffectiveWidth() * 0.5f : buttonRects[BTN_LANGUAGE].centerX());
        float anchorY = currentBaseTop() + (forOrb ? currentEffectiveHeight() * 0.5f : buttonRects[BTN_LANGUAGE].centerY());
        int mode = forOrb ? RamblerRadialWheelView.MODE_ORB_WHEEL : RamblerRadialWheelView.MODE_LANGUAGES_ONLY;
        if (!current.onOpenRadialWheel(mode, anchorX, anchorY, downOverlayX + (lastRawX - downRawX), downOverlayY + (lastRawY - downRawY))) {
            return;
        }
        wheelOpen = true;
        if (forOrb) orbPressed = false;
        haptic(HapticFeedbackConstants.LONG_PRESS);
        invalidate();
    }

    public void setListener(Listener listener) { this.listener = listener; }
    public void setDragBounds(RectF bounds) { if (bounds != null) dragBounds.set(bounds); else dragBounds.setEmpty(); }
    public void setSideDockEnabled(boolean enabled) {
        sideDockEnabled = enabled;
        if (!enabled && edgeDockPreviewSide != EDGE_DOCK_NONE) { edgeDockPreviewSide = EDGE_DOCK_NONE; setAlpha(1.0f); }
    }
    public boolean isShrunk() { return shrunk; }
    public boolean isVertical() { return vertical; }
    public int getVoiceStage() { return voiceStage; }
    public int getSpeechLevel() { return speechLevel; }
    public String getActiveLanguageBadge() { return activeLanguageBadge; }
    public int getTouchSlopForTesting() { return touchSlop; }
    public int[] getButtonOrder() { return buttonOrder.clone(); }
    public boolean isReorderMode() { return reorderMode; }
    public boolean isWheelOpenForTesting() { return wheelOpen; }
    public boolean isTouchActive() { return touchActive; }
    public RamblerKeyboardThemeSampler.KeyboardPalette getKeyboardPaletteForTesting() { return keyboardPalette; }

    public RectF getButtonBoundsForTesting(int buttonId) {
        return (buttonId < 0 || buttonId >= buttonRects.length) ? new RectF() : new RectF(buttonRects[buttonId]);
    }

    public void setButtonOrder(int[] order) {
        int[] sanitized = sanitizeButtonOrder(order);
        boolean changed = false;
        for (int i = 0; i < buttonOrder.length; i++) {
            if (buttonOrder[i] != sanitized[i]) { buttonOrder[i] = sanitized[i]; changed = true; }
        }
        if (changed) {
            layoutContourAndButtons(getWidth() > 0 ? getWidth() : getMeasuredWidth(),
                    getHeight() > 0 ? getHeight() : getMeasuredHeight());
            invalidate();
        }
    }

    public void exitReorderMode() {
        mainHandler.removeCallbacks(reorderIdleExitRunnable);
        if (!reorderMode) return;
        reorderMode = false;
        reorderDraggedButton = BTN_NONE;
        reorderDragOffsetPx = 0f;
        reorderOrderDirty = false;
        if (listener != null) listener.onReorderModeChanged(false);
        invalidate();
    }

    private void enterReorderModeInternal(int grabbedButton) {
        if (shrunk) return;
        cancelPendingRunnables();
        boolean wasReorder = reorderMode;
        reorderMode = true;
        reorderDraggedButton = isReorderableButton(grabbedButton) ? grabbedButton : BTN_NONE;
        reorderDragOffsetPx = 0f;
        reorderOrderDirty = false;
        pressedButton = BTN_NONE;
        haptic(HapticFeedbackConstants.LONG_PRESS);
        if (!wasReorder && listener != null) listener.onReorderModeChanged(true);
        if (reorderDraggedButton == BTN_NONE) scheduleReorderIdleExit();
        invalidate();
    }

    private void scheduleReorderIdleExit() {
        mainHandler.removeCallbacks(reorderIdleExitRunnable);
        if (reorderMode) mainHandler.postDelayed(reorderIdleExitRunnable, REORDER_IDLE_TIMEOUT_MS);
    }

    private static boolean isReorderableButton(int id) { return id >= BTN_MIC && id <= BTN_SETTINGS; }
    private static boolean isReorderHoldTriggerButton(int id) {
        return id == BTN_DRAG_HANDLE || (isReorderableButton(id) && id != BTN_BACKSPACE && id != BTN_LANGUAGE);
    }

    private static int[] sanitizeButtonOrder(int[] raw) {
        int[] out = new int[DEFAULT_BUTTON_ORDER.length];
        boolean[] used = new boolean[9];
        int count = 0;
        if (raw != null) {
            for (int id : raw) {
                if (isReorderableButton(id) && !used[id] && count < out.length) { used[id] = true; out[count++] = id; }
            }
        }
        for (int def : DEFAULT_BUTTON_ORDER) {
            if (!used[def] && count < out.length) { used[def] = true; out[count++] = def; }
        }
        return out;
    }

    public void setMode(boolean shrunkMode, boolean verticalMode) {
        if (shrunk == shrunkMode && vertical == verticalMode) return;
        cancelTransientInteractions();
        shrunk = shrunkMode;
        vertical = verticalMode;
        updateContentDescription();
        requestLayout();
        invalidate();
    }

    public void setActiveLanguageBadge(String badge) {
        String clean = (badge == null || badge.trim().isEmpty()) ? "US" : badge.trim();
        if (!clean.equals(activeLanguageBadge)) { activeLanguageBadge = clean; invalidate(); }
    }

    public void setCurrentImeAction(int imeAction) {
        if (currentImeAction != imeAction) { currentImeAction = imeAction; invalidate(); }
    }

    public void setVoiceStage(int stage) {
        int clamped = (stage == RamblerBorderWaveformRenderer.STAGE_LISTENING
                || stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING)
                ? stage : RamblerBorderWaveformRenderer.STAGE_IDLE;
        if (voiceStage == clamped) return;
        voiceStage = clamped;
        if (clamped == RamblerBorderWaveformRenderer.STAGE_IDLE) {
            speechLevel = 0;
            orbBrandAnimator.reset();
        }
        lastFrameNanos = 0L;
        invalidate();
        if (clamped != RamblerBorderWaveformRenderer.STAGE_IDLE) postInvalidateOnAnimation();
    }

    public void setSpeechLevel(int level) {
        int clamped = RamblerWaveformPrimitives.clampInt(level, 0, 100), prev = speechLevel;
        speechLevel = clamped;
        if (voiceStage == RamblerBorderWaveformRenderer.STAGE_LISTENING) {
            if (reduceMotion) { if (clamped != prev) invalidate(); } else { postInvalidateOnAnimation(); }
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
        orbBrandAnimator.reset();
        invalidate();
    }

    public void refreshTheme() { refreshTheme(null); }

    public void refreshTheme(Boolean forcedDarkMode) {
        applyKeyboardPalette(RamblerKeyboardThemeSampler.fallbackPalette(getContext(), forcedDarkMode));
    }

    public void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        Context ctx = getContext();
        RamblerKeyboardThemeSampler.KeyboardPalette resolved =
                palette != null ? palette : RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
        keyboardPalette = resolved;
        darkMode = resolved.dark;
        reduceMotion = RamblerWaveformPrimitives.isReduceMotion(ctx);
        waveformSettingsFetchedMs = Long.MIN_VALUE;
        offlineModeFetchedMs = Long.MIN_VALUE;
        invalidate();
    }

    private void resetInteractionFields() {
        cancelPendingRunnables();
        mainHandler.removeCallbacks(reorderIdleExitRunnable);
        touchActive = dragging = wheelOpen = backspaceRepeated = orbPressed = reorderMode = reorderOrderDirty = false;
        pressedButton = reorderDraggedButton = BTN_NONE;
        edgeDockPreviewSide = EDGE_DOCK_NONE;
        reorderDragOffsetPx = dragVxPxPerSec = dragVyPxPerSec = 0f;
    }

    public void cancelTransientInteractions() {
        boolean wasWheel = wheelOpen, wasReorder = reorderMode, wasOrderDirty = reorderOrderDirty;
        resetInteractionFields();
        setAlpha(1.0f);
        setTranslationX(0f);
        setTranslationY(0f);
        if (wasWheel && listener != null) listener.onCancelRadialWheel();
        if (wasOrderDirty && listener != null) listener.onButtonOrderChanged(getButtonOrder());
        if (wasReorder && listener != null) listener.onReorderModeChanged(false);
        invalidate();
    }

    public void computePreferredSizePx(int[] outWidthHeight) {
        if (outWidthHeight == null || outWidthHeight.length < 2) return;
        if (shrunk) {
            outWidthHeight[0] = outWidthHeight[1] = Math.round(dp(ORB_TOTAL_SIZE_DP));
            return;
        }
        float aura2 = dp(AURA_MARGIN_DP * 2f), slotsSumDp = 26f;
        for (int id : buttonOrder) slotsSumDp += buttonSlotSpanDp(id, vertical);
        float thick = dp(PILL_THICKNESS_DP) + aura2, length = dp(slotsSumDp) + aura2;
        outWidthHeight[0] = Math.round(vertical ? thick : length);
        outWidthHeight[1] = Math.round(vertical ? length : thick);
    }

    private static float buttonSlotSpanDp(int buttonId, boolean verticalMode) {
        switch (buttonId) {
            case BTN_MIC: return 42f;
            case BTN_LANGUAGE: return verticalMode ? 34f : 40f;
            case BTN_BACKSPACE:
            case BTN_ENTER:
            case BTN_KEYBOARD: return 34f;
            default: return 32f;
        }
    }

    public void getContourBoundsInView(RectF out) {
        if (out == null) return;
        float aura = dp(AURA_MARGIN_DP);
        float w = getWidth() > 0 ? getWidth() : getMeasuredWidth();
        float h = getHeight() > 0 ? getHeight() : getMeasuredHeight();
        out.set(aura, aura, Math.max(aura, w - aura), Math.max(aura, h - aura));
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        computePreferredSizePx(sizeScratch);
        int w = resolveSize(sizeScratch[0], widthMeasureSpec), h = resolveSize(sizeScratch[1], heightMeasureSpec);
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
        resetInteractionFields();
    }

    private void layoutContourAndButtons(int width, int height) {
        float aura = dp(AURA_MARGIN_DP);
        contourRect.set(aura, aura, Math.max(aura, width - aura), Math.max(aura, height - aura));
        for (RectF r : buttonRects) r.setEmpty();
        if (shrunk) {
            buttonRects[BTN_MIC].set(0f, 0f, width, height);
            return;
        }
        float cursor = (vertical ? contourRect.top : contourRect.left) + dp(6f);
        cursor = placeSlot(BTN_DRAG_HANDLE, cursor, dp(14f));
        for (int id : buttonOrder) cursor = placeSlot(id, cursor, dp(buttonSlotSpanDp(id, vertical)));
    }

    private float placeSlot(int id, float pos, float span) {
        if (vertical) buttonRects[id].set(contourRect.left, pos, contourRect.right, pos + span);
        else buttonRects[id].set(pos, contourRect.top, pos + span, contourRect.bottom);
        return pos + span;
    }

    private int hitTestToolbarButton(float x, float y) {
        for (int i = 0; i < buttonRects.length; i++) {
            if (buttonRects[i].contains(x, y)) return i;
        }
        return BTN_NONE;
    }

    @Override public boolean performClick() { return super.performClick(); }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event == null) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: return handleActionDown(event);
            case MotionEvent.ACTION_MOVE: return handleActionMove(event);
            case MotionEvent.ACTION_UP: return handleActionUp(event);
            case MotionEvent.ACTION_CANCEL: return handleActionCancel();
            default: return touchActive;
        }
    }

    private boolean handleActionDown(MotionEvent event) {
        cancelPendingRunnables();
        animate().cancel();
        if (getAlpha() != 1.0f) setAlpha(1.0f);
        touchActive = true;
        dragging = wheelOpen = backspaceRepeated = false;
        downRawX = lastRawX = prevMoveRawX = event.getRawX();
        downRawY = lastRawY = prevMoveRawY = event.getRawY();
        prevMoveTimeMs = event.getEventTime();
        dragVxPxPerSec = dragVyPxPerSec = 0f;
        edgeDockPreviewSide = EDGE_DOCK_NONE;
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
        if (reorderMode) {
            mainHandler.removeCallbacks(reorderIdleExitRunnable);
            if (pressedButton == BTN_DRAG_HANDLE) {
                reorderDraggedButton = BTN_NONE;
                reorderDragOffsetPx = 0f;
            } else if (isReorderableButton(pressedButton)) {
                reorderDraggedButton = pressedButton;
                reorderDragOffsetPx = 0f;
                reorderOrderDirty = false;
                haptic(HapticFeedbackConstants.CLOCK_TICK);
            }
            invalidate();
            return true;
        }
        if (pressedButton == BTN_BACKSPACE) mainHandler.postDelayed(backspaceRepeatRunnable, BACKSPACE_INITIAL_DELAY_MS);
        else if (pressedButton == BTN_LANGUAGE) mainHandler.postDelayed(langWheelRunnable, LONG_PRESS_DELAY_MS);
        else if (isReorderHoldTriggerButton(pressedButton)) mainHandler.postDelayed(reorderHoldRunnable, REORDER_HOLD_DELAY_MS);
        invalidate();
        return true;
    }

    private boolean handleActionMove(MotionEvent event) {
        if (!touchActive) return false;
        lastRawX = event.getRawX();
        lastRawY = event.getRawY();
        long eventTimeMs = event.getEventTime(), dtMs = eventTimeMs - prevMoveTimeMs;
        if (dtMs > 0L) {
            float instVx = (lastRawX - prevMoveRawX) * 1000f / dtMs;
            float instVy = (lastRawY - prevMoveRawY) * 1000f / dtMs;
            dragVxPxPerSec = dragVxPxPerSec == 0f ? instVx : (dragVxPxPerSec * 0.45f + instVx * 0.55f);
            dragVyPxPerSec = dragVyPxPerSec == 0f ? instVy : (dragVyPxPerSec * 0.45f + instVy * 0.55f);
            prevMoveRawX = lastRawX;
            prevMoveRawY = lastRawY;
            prevMoveTimeMs = eventTimeMs;
        }
        float dx = lastRawX - downRawX, dy = lastRawY - downRawY;
        if (wheelOpen) {
            if (listener != null) listener.onUpdateRadialWheelPointer(downOverlayX + dx, downOverlayY + dy);
            return true;
        }
        if (reorderMode) {
            if (reorderDraggedButton != BTN_NONE) handleReorderDragMove(event.getX(), event.getY());
            return true;
        }
        if (!dragging) {
            float slop = (!shrunk && pressedButton == BTN_DRAG_HANDLE) ? Math.max(4f, touchSlop * 0.5f) : touchSlop;
            if (dx * dx + dy * dy >= slop * slop) {
                cancelPendingRunnables();
                dragging = true;
                orbPressed = false;
                pressedButton = BTN_NONE;
                invalidate();
                if (listener != null) listener.onDragStarted();
            }
        }
        if (dragging) applyClampedDragTranslation(dx, dy);
        return true;
    }

    private boolean handleActionUp(MotionEvent event) {
        if (!touchActive) return false;
        cancelPendingRunnables();
        touchActive = false;

        if (wheelOpen) {
            wheelOpen = orbPressed = false;
            pressedButton = BTN_NONE;
            invalidate();
            if (listener != null) listener.onCommitRadialWheel();
            return true;
        }
        if (reorderMode) {
            int tapped = pressedButton;
            boolean dirty = reorderOrderDirty;
            reorderDraggedButton = pressedButton = BTN_NONE;
            reorderDragOffsetPx = 0f;
            reorderOrderDirty = false;
            if (tapped == BTN_DRAG_HANDLE) { exitReorderMode(); return true; }
            if (dirty && listener != null) listener.onButtonOrderChanged(getButtonOrder());
            scheduleReorderIdleExit();
            invalidate();
            return true;
        }
        if (dragging) {
            dragging = orbPressed = false;
            pressedButton = BTN_NONE;
            float rawDx = event.getRawX() - downRawX;
            int effW = currentEffectiveWidth(), effH = currentEffectiveHeight();
            int finalLeft = Math.round(currentBaseLeft() + getTranslationX());
            int finalTop = Math.round(currentBaseTop() + getTranslationY());
            int dockSide = resolveEdgeDockSide(currentBaseLeft() + rawDx, effW, rawDx);
            edgeDockPreviewSide = EDGE_DOCK_NONE;
            dragVxPxPerSec = dragVyPxPerSec = 0f;
            setAlpha(1.0f);
            invalidate();
            if (listener != null) {
                if (dockSide != EDGE_DOCK_NONE) listener.onEdgeDockRequested(dockSide, Math.round(finalTop + effH * 0.5f), shrunk);
                else listener.onDragFinished(finalLeft, finalTop, shrunk);
            }
            return true;
        }

        int targetButton = shrunk ? BTN_MIC : pressedButton;
        boolean didRepeat = backspaceRepeated;
        orbPressed = backspaceRepeated = false;
        pressedButton = BTN_NONE;
        invalidate();
        performClick();
        dispatchButtonTap(targetButton, didRepeat);
        return true;
    }

    private boolean handleActionCancel() {
        if (!touchActive) return false;
        cancelTransientInteractions();
        if (listener != null) listener.onInteractionCancelled();
        return true;
    }

    private void dispatchButtonTap(int buttonId, boolean didRepeatBackspace) {
        Listener current = listener;
        if (current == null || buttonId == BTN_NONE || buttonId == BTN_DRAG_HANDLE) return;
        switch (buttonId) {
            case BTN_MIC: current.onMicClicked(); break;
            case BTN_BACKSPACE: if (!didRepeatBackspace) current.onBackspaceDeleteOne(); break;
            case BTN_ENTER: current.onEnterClicked(); break;
            case BTN_KEYBOARD: current.onFullKeyboardClicked(); break;
            case BTN_LANGUAGE: current.onLanguageCycleClicked(); break;
            case BTN_FLIP_ORIENTATION: current.onFlipOrientationClicked(); break;
            case BTN_SHRINK: current.onShrinkToOrbClicked(); break;
            case BTN_SETTINGS: current.onSettingsClicked(); break;
            default: break;
        }
    }

    private float axisCenter(int buttonId) { return vertical ? buttonRects[buttonId].centerY() : buttonRects[buttonId].centerX(); }

    private void handleReorderDragMove(float localX, float localY) {
        int draggedId = reorderDraggedButton, curIndex = -1;
        for (int i = 0; i < buttonOrder.length; i++) {
            if (buttonOrder[i] == draggedId) { curIndex = i; break; }
        }
        if (curIndex < 0) return;
        float fingerAxis = vertical ? localY : localX;
        updateReorderOffset(draggedId, fingerAxis);

        while (curIndex > 0 && fingerAxis < axisCenter(buttonOrder[curIndex - 1])) {
            swapReorderSlots(draggedId, curIndex, curIndex - 1, fingerAxis);
            curIndex--;
        }
        while (curIndex < buttonOrder.length - 1 && fingerAxis > axisCenter(buttonOrder[curIndex + 1])) {
            swapReorderSlots(draggedId, curIndex, curIndex + 1, fingerAxis);
            curIndex++;
        }
        invalidate();
    }

    private void swapReorderSlots(int draggedId, int curIndex, int neighborIndex, float fingerAxis) {
        buttonOrder[curIndex] = buttonOrder[neighborIndex];
        buttonOrder[neighborIndex] = draggedId;
        reorderOrderDirty = true;
        layoutContourAndButtons(getWidth() > 0 ? getWidth() : getMeasuredWidth(),
                getHeight() > 0 ? getHeight() : getMeasuredHeight());
        updateReorderOffset(draggedId, fingerAxis);
        haptic(HapticFeedbackConstants.CLOCK_TICK);
    }

    private void updateReorderOffset(int draggedId, float fingerAxis) {
        float first = axisCenter(buttonOrder[0]), last = axisCenter(buttonOrder[buttonOrder.length - 1]);
        reorderDragOffsetPx = RamblerWaveformPrimitives.clamp(fingerAxis, first, last) - axisCenter(draggedId);
    }

    private void applyClampedDragTranslation(float rawDx, float rawDy) {
        int baseLeft = currentBaseLeft(), baseTop = currentBaseTop();
        float rawTargetLeft = baseLeft + rawDx, targetLeft = rawTargetLeft, targetTop = baseTop + rawDy;
        int nextDockPreview = EDGE_DOCK_NONE;
        if (!dragBounds.isEmpty()) {
            float maxLeft = Math.max(dragBounds.left, dragBounds.right - currentEffectiveWidth());
            float maxTop = Math.max(dragBounds.top, dragBounds.bottom - currentEffectiveHeight());
            if (sideDockEnabled) {
                float pushPx = dp(EDGE_DOCK_PUSH_DP), maxOverPx = dp(EDGE_DOCK_MAX_OVERSCROLL_DP);
                if (rawTargetLeft < dragBounds.left) {
                    float over = dragBounds.left - rawTargetLeft;
                    targetLeft = dragBounds.left - Math.min(maxOverPx, over * 0.55f);
                    if (over >= pushPx) nextDockPreview = EDGE_DOCK_LEFT;
                } else if (rawTargetLeft > maxLeft) {
                    float over = rawTargetLeft - maxLeft;
                    targetLeft = maxLeft + Math.min(maxOverPx, over * 0.55f);
                    if (over >= pushPx) nextDockPreview = EDGE_DOCK_RIGHT;
                }
            } else {
                targetLeft = RamblerWaveformPrimitives.clamp(targetLeft, dragBounds.left, maxLeft);
            }
            targetTop = RamblerWaveformPrimitives.clamp(targetTop, dragBounds.top, maxTop);
        }
        if (nextDockPreview != edgeDockPreviewSide) {
            edgeDockPreviewSide = nextDockPreview;
            setAlpha(nextDockPreview != EDGE_DOCK_NONE ? 0.78f : 1.0f);
            if (nextDockPreview != EDGE_DOCK_NONE) haptic(HapticFeedbackConstants.CLOCK_TICK);
        }
        setTranslationX(targetLeft - baseLeft);
        setTranslationY(targetTop - baseTop);
    }

    private int resolveEdgeDockSide(float rawTargetLeft, int effW, float rawDx) {
        if (!sideDockEnabled || dragBounds.isEmpty()) return EDGE_DOCK_NONE;
        if (edgeDockPreviewSide != EDGE_DOCK_NONE) return edgeDockPreviewSide;
        float pushPx = dp(EDGE_DOCK_PUSH_DP);
        float maxLeft = Math.max(dragBounds.left, dragBounds.right - effW);
        if (rawTargetLeft <= dragBounds.left - pushPx) return EDGE_DOCK_LEFT;
        if (rawTargetLeft >= maxLeft + pushPx) return EDGE_DOCK_RIGHT;
        if (Math.abs(dragVxPxPerSec) >= dp(EDGE_DOCK_FLING_DP_PER_SEC)
                && Math.abs(dragVxPxPerSec) > Math.abs(dragVyPxPerSec) * 1.5f
                && Math.abs(rawDx) >= dp(EDGE_DOCK_FLING_MIN_DX_DP)) {
            float near = dp(EDGE_DOCK_FLING_NEAR_EDGE_DP);
            if (dragVxPxPerSec < 0f && rawTargetLeft <= dragBounds.left + near) return EDGE_DOCK_LEFT;
            if (dragVxPxPerSec > 0f && rawTargetLeft >= maxLeft - near) return EDGE_DOCK_RIGHT;
        }
        return EDGE_DOCK_NONE;
    }

    private int currentBaseLeft() {
        ViewGroup.LayoutParams lp = getLayoutParams();
        return (lp instanceof ViewGroup.MarginLayoutParams mlp && (isLayoutRequested() || (getLeft() == 0 && mlp.leftMargin != 0)))
                ? mlp.leftMargin : getLeft();
    }

    private int currentBaseTop() {
        ViewGroup.LayoutParams lp = getLayoutParams();
        return (lp instanceof ViewGroup.MarginLayoutParams mlp && (isLayoutRequested() || (getTop() == 0 && mlp.topMargin != 0)))
                ? mlp.topMargin : getTop();
    }

    private int currentEffectiveWidth() {
        if (!isLayoutRequested() && getWidth() > 0) return getWidth();
        computePreferredSizePx(sizeScratch);
        return sizeScratch[0];
    }

    private int currentEffectiveHeight() {
        if (!isLayoutRequested() && getHeight() > 0) return getHeight();
        computePreferredSizePx(sizeScratch);
        return sizeScratch[1];
    }

    private void cancelPendingRunnables() {
        mainHandler.removeCallbacks(orbWheelRunnable);
        mainHandler.removeCallbacks(langWheelRunnable);
        mainHandler.removeCallbacks(backspaceRepeatRunnable);
        mainHandler.removeCallbacks(reorderHoldRunnable);
    }

    private void haptic(int constant) {
        try { performHapticFeedback(constant); } catch (Throwable ignored) {}
    }

    // ---- Rendering ----

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (contourRect.width() <= 0f || contourRect.height() <= 0f) return;

        RamblerKeyboardThemeSampler.KeyboardPalette palette = resolveActivePalette();
        float cornerRadius = Math.min(contourRect.width(), contourRect.height()) * 0.5f;

        shadowPaint.setColor(palette.dark ? 0x5C000000 : 0x26000000);
        tempRect.set(contourRect.left - dp(1f), contourRect.top + dp(2.2f),
                contourRect.right + dp(1f), contourRect.bottom + dp(3.2f));
        canvas.drawRoundRect(tempRect, cornerRadius + dp(1f), cornerRadius + dp(1f), shadowPaint);

        surfacePaint.setColor((shrunk && orbPressed)
                ? RamblerWaveformPrimitives.blendColor(palette.surface, palette.accent, 0.22f) : palette.surface);
        canvas.drawRoundRect(contourRect, cornerRadius, cornerRadius, surfacePaint);

        long nowUptimeMs = SystemClock.uptimeMillis();
        RamblerWaveformSettings.SettingsSnapshot settings = resolveWaveformSettingsCached(nowUptimeMs);
        boolean offlineMode = resolveOfflineVoiceModeCached(nowUptimeMs);
        int idleBrandAccent = shrunk ? RamblerAiBrandWaveformRenderer.OrbBrandAnimator.resolveIdleBrandAccentArgb(settings, palette.dark) : 0;
        idleRimPaint.setColor(reorderMode ? palette.accent
                : (idleBrandAccent != 0 ? RamblerWaveformPrimitives.applyAlpha(idleBrandAccent, palette.dark ? 0.56f : 0.44f) : palette.border));
        idleRimPaint.setStrokeWidth(reorderMode ? dp(1.8f) : (idleBrandAccent != 0 ? dp(1.35f) : dp(1.1f)));
        canvas.drawRoundRect(contourRect, cornerRadius, cornerRadius, idleRimPaint);

        boolean needsBorder = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE || borderRenderer.isAnimating(voiceStage, nowUptimeMs);
        float frameDt = needsBorder ? computeFrameDtSeconds() : 0f;

        if (shrunk) {
            drawShrunkOrbContent(canvas, palette, settings, frameDt, offlineMode);
        } else {
            if (voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE && settings.isFullBarGlowEnabled()) {
                orbBrandAnimator.drawActiveToolbarSurface(canvas, contourRect, cornerRadius, density,
                        palette.dark, palette.accent, settings, voiceStage, frameDt, speechLevel / 100f, reduceMotion);
            }
            drawFullToolbarControls(canvas, palette, offlineMode);
        }

        if (needsBorder) {
            if (borderRenderer.drawBorder(canvas, contourRect, cornerRadius, density, palette.dark, palette.accent,
                    settings, voiceStage, frameDt, speechLevel / 100f, reduceMotion, nowUptimeMs)
                    && getVisibility() == View.VISIBLE) {
                postInvalidateOnAnimation();
            }
        } else {
            lastFrameNanos = 0L;
        }
    }

    private RamblerKeyboardThemeSampler.KeyboardPalette resolveActivePalette() {
        if (keyboardPalette == null) keyboardPalette = RamblerKeyboardThemeSampler.fallbackPalette(getContext(), darkMode);
        return keyboardPalette;
    }

    private void drawShrunkOrbContent(
            Canvas canvas, RamblerKeyboardThemeSampler.KeyboardPalette palette,
            RamblerWaveformSettings.SettingsSnapshot waveformSettings, float dtSeconds, boolean offlineMode) {
        float cx = contourRect.centerX(), cy = contourRect.centerY();
        boolean activeVoice = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE;

        boolean drewBrandHero = activeVoice && orbBrandAnimator.drawActiveOrbCenterpiece(
                canvas, contourRect, density, palette.dark, palette.accent,
                waveformSettings, voiceStage, dtSeconds, speechLevel / 100f, reduceMotion);
        if (!drewBrandHero) {
            if (activeVoice) {
                buttonBgPaint.setColor(RamblerWaveformPrimitives.applyAlpha(palette.accent, palette.dark ? 0.24f : 0.16f));
                canvas.drawCircle(cx, cy, contourRect.width() * 0.44f, buttonBgPaint);
            }
            int idleBrandAccent = RamblerAiBrandWaveformRenderer.OrbBrandAnimator.resolveIdleBrandAccentArgb(waveformSettings, palette.dark);
            int iconColor;
            if (activeVoice) {
                int preferred = palette.dark ? Color.WHITE : palette.accent;
                iconColor = RamblerKeyboardThemeSampler.contrastRatio(preferred, palette.surface) >= (palette.dark ? 4.5 : 3.0)
                        ? preferred : palette.foreground;
            } else if (idleBrandAccent != 0 && RamblerKeyboardThemeSampler.contrastRatio(idleBrandAccent, palette.surface) >= 3.0) {
                iconColor = idleBrandAccent;
            } else {
                iconColor = palette.foreground;
            }
            float size = dp(12f);
            float strokeW = Math.max(dp(1.5f), size * 0.145f);
            if (offlineMode) {
                drawOfflineHexMicIcon(canvas, cx, cy - dp(4.5f), size, strokeW, iconColor);
            } else {
                RamblerWaveformPrimitives.drawRamblerMicSparkleIcon(canvas, cx, cy - dp(4.5f), size,
                        strokeW, iconColor, iconFillPaint, iconStrokePaint, tempRect, iconPath);
            }
        }

        String compactBadge = compactOrbBadge(activeLanguageBadge);
        float maxPillW = contourRect.width() * 0.78f;
        float textW = fitBadgeTextSize(compactBadge, dp(compactBadge.length() >= 4 ? 7.8f : 8.6f), dp(6.4f), Math.max(dp(14f), maxPillW - dp(8f)));
        float pillW = RamblerWaveformPrimitives.clamp(textW + dp(10f), dp(26f), maxPillW);
        float pillH = dp(13.5f), pillCy = contourRect.bottom - dp(9.5f);
        tempRect.set(cx - pillW * 0.5f, pillCy - pillH * 0.5f, cx + pillW * 0.5f, pillCy + pillH * 0.5f);

        int modeTint = resolveLanguageModeTint(activeLanguageBadge);
        int pillBg = modeTint != 0 ? RamblerWaveformPrimitives.blendColor(palette.badgeBg, modeTint, palette.dark ? 0.28f : 0.20f) : palette.badgeBg;
        int pillBorder = activeVoice ? RamblerWaveformPrimitives.applyAlpha(palette.accent, 0.75f)
                : (modeTint != 0 ? RamblerWaveformPrimitives.applyAlpha(modeTint, palette.dark ? 0.78f : 0.68f) : palette.border);
        badgeBgPaint.setColor(pillBg);
        canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, badgeBgPaint);
        badgeBorderPaint.setColor(pillBorder);
        canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, badgeBorderPaint);

        int pillTextColor = palette.badgeFg;
        if (modeTint != 0 && RamblerKeyboardThemeSampler.contrastRatio(pillTextColor, pillBg) < 4.5) {
            pillTextColor = palette.dark ? 0xFFF8FAFC : 0xFF0F172A;
        }
        badgeTextPaint.setColor(pillTextColor);
        badgeTextPaint.getFontMetrics(fmScratch);
        canvas.drawText(compactBadge, cx, pillCy - (fmScratch.ascent + fmScratch.descent) * 0.5f, badgeTextPaint);
    }

    private float fitBadgeTextSize(String text, float desiredPx, float minPx, float maxW) {
        badgeTextPaint.setTextSize(desiredPx);
        float measured = badgeTextPaint.measureText(text);
        if (measured > maxW && measured > 0f) {
            badgeTextPaint.setTextSize(Math.max(minPx, desiredPx * (maxW / measured)));
            measured = badgeTextPaint.measureText(text);
        }
        return measured;
    }

    private void drawFullToolbarControls(
            Canvas canvas, RamblerKeyboardThemeSampler.KeyboardPalette palette, boolean offlineMode) {
        int pressedBg = RamblerWaveformPrimitives.applyAlpha(palette.foreground, palette.dark ? 0.18f : 0.12f);
        boolean activeVoice = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE;

        RectF handleRect = buttonRects[BTN_DRAG_HANDLE];
        if (reorderMode) {
            iconStrokePaint.setColor(palette.accent);
            iconStrokePaint.setStrokeWidth(dp(2.0f));
            float hcx = handleRect.centerX(), hcy = handleRect.centerY();
            iconPath.reset();
            iconPath.moveTo(hcx - dp(4.5f), hcy + dp(0.2f));
            iconPath.lineTo(hcx - dp(1.2f), hcy + dp(3.4f));
            iconPath.lineTo(hcx + dp(5.0f), hcy - dp(3.0f));
            canvas.drawPath(iconPath, iconStrokePaint);
        } else {
            handlePaint.setColor(RamblerWaveformPrimitives.applyAlpha(palette.foreground, palette.dark ? 0.34f : 0.24f));
            float hw = dp(vertical ? 18f : 3.2f), hh = dp(vertical ? 3.2f : 18f);
            float rad = Math.min(hw, hh) * 0.5f;
            tempRect.set(handleRect.centerX() - hw * 0.5f, handleRect.centerY() - hh * 0.5f,
                    handleRect.centerX() + hw * 0.5f, handleRect.centerY() + hh * 0.5f);
            canvas.drawRoundRect(tempRect, rad, rad, handlePaint);
        }

        for (int pass = 0; pass < 2; pass++) {
            boolean drawDraggedPass = pass == 1;
            for (int id : buttonOrder) {
                boolean isDragged = reorderMode && id == reorderDraggedButton;
                if (isDragged != drawDraggedPass) continue;
                canvas.save();
                RectF r = buttonRects[id];
                if (isDragged) {
                    canvas.translate(vertical ? 0f : reorderDragOffsetPx, vertical ? reorderDragOffsetPx : 0f);
                    buttonBgPaint.setColor(RamblerWaveformPrimitives.applyAlpha(palette.accent, palette.dark ? 0.28f : 0.20f));
                    canvas.drawCircle(r.centerX(), r.centerY(), dp(17.5f), buttonBgPaint);
                } else if (reorderMode) {
                    buttonBgPaint.setColor(RamblerWaveformPrimitives.applyAlpha(palette.foreground, palette.dark ? 0.08f : 0.06f));
                    canvas.drawCircle(r.centerX(), r.centerY(), dp(14.5f), buttonBgPaint);
                }
                drawToolbarButtonById(canvas, id, r, palette, pressedBg, activeVoice, offlineMode);
                canvas.restore();
            }
        }
    }

    private void drawToolbarButtonById(
            Canvas canvas, int buttonId, RectF r, RamblerKeyboardThemeSampler.KeyboardPalette palette,
            int pressedBg, boolean activeVoice, boolean offlineMode) {
        float cx = r.centerX(), cy = r.centerY();
        if (buttonId == BTN_MIC) {
            int heroFill = activeVoice ? palette.accent
                    : (pressedButton == BTN_MIC ? RamblerWaveformPrimitives.blendColor(palette.surfaceElevated, palette.accent, 0.25f) : palette.surfaceElevated);
            buttonBgPaint.setColor(heroFill);
            canvas.drawCircle(cx, cy, dp(18.5f), buttonBgPaint);
            float size = dp(10.5f);
            float strokeW = Math.max(dp(1.5f), size * 0.145f);
            int iconColor = activeVoice ? palette.onAccent : palette.foreground;
            if (offlineMode) {
                drawOfflineHexMicIcon(canvas, cx, cy, size, strokeW, iconColor);
            } else {
                RamblerWaveformPrimitives.drawRamblerMicSparkleIcon(canvas, cx, cy, size, strokeW,
                        iconColor, iconFillPaint, iconStrokePaint, tempRect, iconPath);
            }
            return;
        }
        if (buttonId == BTN_LANGUAGE) {
            drawLanguageButton(canvas, r, pressedButton == BTN_LANGUAGE, palette);
            return;
        }
        if (pressedButton == buttonId) {
            buttonBgPaint.setColor(pressedBg);
            canvas.drawCircle(cx, cy, dp(16.5f), buttonBgPaint);
        }
        switch (buttonId) {
            case BTN_BACKSPACE:
                RamblerWaveformPrimitives.drawBackspaceIcon(canvas, cx, cy, dp(9.2f), dp(1.65f), 0.62f, 0.26f,
                        palette.foreground, iconStrokePaint, iconPath);
                break;
            case BTN_ENTER:
                RamblerWaveformPrimitives.drawEnterOrSearchIcon(canvas, cx, cy, dp(9.2f), dp(1.75f),
                        currentImeAction == EditorInfo.IME_ACTION_SEARCH, palette.foreground, iconStrokePaint, iconPath);
                break;
            case BTN_SETTINGS:
                RamblerWaveformPrimitives.drawSettingsGearIcon(canvas, cx, cy, dp(8.5f), dp(1.55f), palette.foregroundMuted, iconStrokePaint);
                break;
            case BTN_FLIP_ORIENTATION:
                drawOrientationFlipIcon(canvas, cx, cy, dp(8.3f), palette.foregroundMuted);
                break;
            case BTN_SHRINK:
                iconStrokePaint.setColor(palette.foregroundMuted);
                iconStrokePaint.setStrokeWidth(dp(1.55f));
                iconFillPaint.setColor(palette.foregroundMuted);
                canvas.drawCircle(cx, cy, dp(8.3f) * 0.72f, iconStrokePaint);
                canvas.drawCircle(cx, cy, dp(8.3f) * 0.28f, iconFillPaint);
                break;
            case BTN_KEYBOARD:
                RamblerWaveformPrimitives.drawKeyboardIcon(canvas, cx, cy, dp(9.2f) * 0.96f, dp(9.2f) * 0.68f,
                        dp(2.3f), dp(1.05f), dp(1.55f), palette.foreground, iconFillPaint, iconStrokePaint, tempRect);
                break;
            default: break;
        }
    }

    private void drawLanguageButton(
            Canvas canvas, RectF rect, boolean pressed, RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        float chipW = Math.min(rect.width() - dp(4f), dp(44f)), chipH = dp(24f);
        tempRect.set(rect.centerX() - chipW * 0.5f, rect.centerY() - chipH * 0.5f,
                rect.centerX() + chipW * 0.5f, rect.centerY() + chipH * 0.5f);
        badgeBgPaint.setColor(pressed ? RamblerWaveformPrimitives.blendColor(palette.badgeBg, palette.accent, 0.25f) : palette.badgeBg);
        canvas.drawRoundRect(tempRect, chipH * 0.5f, chipH * 0.5f, badgeBgPaint);
        badgeBorderPaint.setColor(palette.border);
        canvas.drawRoundRect(tempRect, chipH * 0.5f, chipH * 0.5f, badgeBorderPaint);

        String label = activeLanguageBadge;
        float desired = dp(label.length() >= 6 ? 8.8f : (label.length() >= 4 ? 9.8f : 10.8f));
        fitBadgeTextSize(label, desired, dp(6.8f), Math.max(dp(12f), chipW - dp(6f)));
        badgeTextPaint.setColor(palette.badgeFg);
        badgeTextPaint.getFontMetrics(fmScratch);
        canvas.drawText(label, rect.centerX(), rect.centerY() - (fmScratch.ascent + fmScratch.descent) * 0.5f, badgeTextPaint);
    }

    private void drawOrientationFlipIcon(Canvas canvas, float cx, float cy, float size, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.65f));
        float span = size * 0.78f, head = size * 0.34f;
        iconPath.reset();
        if (vertical) {
            canvas.drawLine(cx - span, cy, cx + span, cy, iconStrokePaint);
            iconPath.moveTo(cx - span + head, cy - head); iconPath.lineTo(cx - span, cy); iconPath.lineTo(cx - span + head, cy + head);
            iconPath.moveTo(cx + span - head, cy - head); iconPath.lineTo(cx + span, cy); iconPath.lineTo(cx + span - head, cy + head);
        } else {
            canvas.drawLine(cx, cy - span, cx, cy + span, iconStrokePaint);
            iconPath.moveTo(cx - head, cy - span + head); iconPath.lineTo(cx, cy - span); iconPath.lineTo(cx + head, cy - span + head);
            iconPath.moveTo(cx - head, cy + span - head); iconPath.lineTo(cx, cy + span); iconPath.lineTo(cx + head, cy + span - head);
        }
        canvas.drawPath(iconPath, iconStrokePaint);
    }

    static String compactOrbBadge(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "EN";
        String trimmed = raw.trim();
        if (isMixedBadge(trimmed)) return "MIX";
        if (trimmed.length() <= 5 || trimmed.codePointCount(0, trimmed.length()) <= 4) return trimmed;
        return trimmed.substring(0, trimmed.offsetByCodePoints(0, 4));
    }

    static boolean isMixedBadge(String raw) {
        if (raw == null) return false;
        String t = raw.trim();
        return t.contains("\u2192") || "mix".equalsIgnoreCase(t) || "mixed".equalsIgnoreCase(t)
                || t.toLowerCase(Locale.US).startsWith("abc");
    }

    static boolean isPureBanglaBadge(String raw) { return raw != null && !isMixedBadge(raw) && raw.contains("\u09ac\u09be\u0982"); }

    static int resolveLanguageModeTint(String raw) {
        return isMixedBadge(raw) ? MIXED_MODE_TINT : (isPureBanglaBadge(raw) ? BANGLA_MODE_TINT : 0);
    }

    private float computeFrameDtSeconds() {
        long nowNanos = SystemClock.elapsedRealtimeNanos();
        float dt = RamblerWaveformPrimitives.stepDtSeconds(nowNanos, lastFrameNanos, 0.06f);
        lastFrameNanos = nowNanos;
        return dt;
    }

    private void drawOfflineHexMicIcon(
            Canvas canvas, float cx, float cy, float size, float strokeWidth, int color) {
        iconFillPaint.setColor(color);
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(strokeWidth);

        float mx = cx - size * 0.16f;
        float capW = size * 0.44f;
        float capH = size * 0.86f;
        float capTop = cy - size * 0.68f;
        tempRect.set(mx - capW * 0.5f, capTop, mx + capW * 0.5f, capTop + capH);
        canvas.drawRoundRect(tempRect, capW * 0.5f, capW * 0.5f, iconFillPaint);

        float cradleR = size * 0.46f;
        float cradleCy = capTop + capH - capW * 0.45f;
        tempRect.set(mx - cradleR, cradleCy - cradleR, mx + cradleR, cradleCy + cradleR);
        canvas.drawArc(tempRect, 12f, 156f, false, iconStrokePaint);

        float stemTop = cradleCy + cradleR;
        float stemBot = stemTop + size * 0.30f;
        canvas.drawLine(mx, stemTop, mx, stemBot, iconStrokePaint);
        canvas.drawLine(mx - size * 0.28f, stemBot, mx + size * 0.28f, stemBot, iconStrokePaint);

        float hx = cx + size * 0.54f;
        float hy = cy - size * 0.42f;
        float hr = size * 0.36f;
        float dx = hr * 0.8660254f;
        float dy = hr * 0.5f;
        iconPath.reset();
        iconPath.moveTo(hx, hy - hr);
        iconPath.lineTo(hx + dx, hy - dy);
        iconPath.lineTo(hx + dx, hy + dy);
        iconPath.lineTo(hx, hy + hr);
        iconPath.lineTo(hx - dx, hy + dy);
        iconPath.lineTo(hx - dx, hy - dy);
        iconPath.close();
        iconStrokePaint.setStrokeWidth(Math.max(dp(1.1f), strokeWidth * 0.72f));
        canvas.drawPath(iconPath, iconStrokePaint);

        float ir = hr * 0.42f;
        float idx = ir * 0.8660254f;
        float idy = ir * 0.5f;
        iconPath.reset();
        iconPath.moveTo(hx, hy - ir);
        iconPath.lineTo(hx + idx, hy - idy);
        iconPath.lineTo(hx + idx, hy + idy);
        iconPath.lineTo(hx, hy + ir);
        iconPath.lineTo(hx - idx, hy + idy);
        iconPath.lineTo(hx - idx, hy - idy);
        iconPath.close();
        canvas.drawPath(iconPath, iconFillPaint);
        iconStrokePaint.setStrokeWidth(strokeWidth);
    }

    private RamblerWaveformSettings.SettingsSnapshot resolveWaveformSettingsCached(long nowMs) {
        RamblerWaveformSettings.SettingsSnapshot current = cachedWaveformSettings;
        if (current != null && waveformSettingsFetchedMs != Long.MIN_VALUE) {
            long age = nowMs - waveformSettingsFetchedMs;
            if (age >= 0L && age < SETTINGS_REFRESH_TTL_MS) return current;
        }
        cachedWaveformSettings = RamblerWaveformSettings.orbBorderSnapshot(getContext());
        waveformSettingsFetchedMs = nowMs;
        return cachedWaveformSettings;
    }

    private boolean resolveOfflineVoiceModeCached(long nowMs) {
        if (offlineModeFetchedMs != Long.MIN_VALUE) {
            long age = nowMs - offlineModeFetchedMs;
            if (age >= 0L && age < SETTINGS_REFRESH_TTL_MS) return cachedOfflineVoiceMode;
        }
        cachedOfflineVoiceMode = RamblerEnhancementsSettings.isOfflineVoiceMode(getContext());
        offlineModeFetchedMs = nowMs;
        return cachedOfflineVoiceMode;
    }

    private void updateContentDescription() {
        setContentDescription(shrunk
                ? "Rambler Voice Orb. Tap to dictate, drag to move anywhere, hold for languages and expand."
                : "Rambler Floating Voice Toolbar. Drag anywhere to reposition.");
    }

    private float dp(float value) { return value * density; }
}
