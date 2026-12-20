package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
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

/** Unified Floating Voice Toolbar and Shrinkable Circular Orb with zero-alloc {@link #onDraw}. */
public final class RamblerFloatingVoiceToolbarView extends View {
    public static final int BTN_NONE = -1, BTN_DRAG_HANDLE = 0, BTN_MIC = 1, BTN_BACKSPACE = 2, BTN_ENTER = 3,
            BTN_KEYBOARD = 4, BTN_LANGUAGE = 5, BTN_FLIP_ORIENTATION = 6, BTN_SHRINK = 7, BTN_SETTINGS = 8;
    public static final int[] DEFAULT_BUTTON_ORDER = { BTN_MIC, BTN_BACKSPACE, BTN_ENTER, BTN_LANGUAGE, BTN_SETTINGS, BTN_FLIP_ORIENTATION, BTN_SHRINK, BTN_KEYBOARD };
    public static final float AURA_MARGIN_DP = 7f, ORB_DIAMETER_DP = 58f, ORB_TOTAL_SIZE_DP = ORB_DIAMETER_DP + AURA_MARGIN_DP * 2f, PILL_THICKNESS_DP = 54f;
    public static final int EDGE_DOCK_NONE = 0, EDGE_DOCK_LEFT = -1, EDGE_DOCK_RIGHT = 1;
    public static final long LONG_PRESS_DELAY_MS = 185L, BACKSPACE_INITIAL_DELAY_MS = 380L, BACKSPACE_REPEAT_INTERVAL_MS = 55L, REORDER_HOLD_DELAY_MS = 420L, REORDER_IDLE_TIMEOUT_MS = 4500L;
    static final float EDGE_DOCK_PUSH_DP = 16f, EDGE_DOCK_MAX_OVERSCROLL_DP = 28f, EDGE_DOCK_FLING_DP_PER_SEC = 1200f, EDGE_DOCK_FLING_NEAR_EDGE_DP = 36f, EDGE_DOCK_FLING_MIN_DX_DP = 48f;
    private static final int BANGLA_MODE_TINT = 0xFF10B981, MIXED_MODE_TINT = 0xFFF59E0B;
    private static final long SETTINGS_REFRESH_TTL_MS = 500L;

    public interface Listener {
        void onMicClicked(); void onBackspaceDeleteOne(); void onEnterClicked(); void onFullKeyboardClicked();
        void onLanguageCycleClicked(); void onFlipOrientationClicked(); void onShrinkToOrbClicked();
        default void onSettingsClicked() {} default void onButtonOrderChanged(int[] newOrder) {} default void onReorderModeChanged(boolean active) {}
        boolean onOpenRadialWheel(int mode, float anchorOverlayX, float anchorOverlayY, float pointerOverlayX, float pointerOverlayY);
        void onUpdateRadialWheelPointer(float overlayX, float overlayY); void onCommitRadialWheel(); void onCancelRadialWheel();
        void onDragStarted(); void onDragFinished(int finalLeftPx, int finalTopPx, boolean isShrunkOrb);
        void onEdgeDockRequested(int side, int centerYPx, boolean isShrunkOrb); default void onInteractionCancelled() {}
    }

    private final float density;
    private final int touchSlop;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final RamblerBorderWaveformRenderer borderRenderer = new RamblerBorderWaveformRenderer();
    private final RamblerAiBrandWaveformRenderer.OrbBrandAnimator orbBrandAnimator = new RamblerAiBrandWaveformRenderer.OrbBrandAnimator();
    private final Paint shadowPaint = RamblerWaveformPrimitives.newFillPaint(), surfacePaint = RamblerWaveformPrimitives.newFillPaint(),
            idleRimPaint = RamblerWaveformPrimitives.newStrokePaint(0f), buttonBgPaint = RamblerWaveformPrimitives.newFillPaint(),
            iconFillPaint = RamblerWaveformPrimitives.newFillPaint(), iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
            badgeBgPaint = RamblerWaveformPrimitives.newFillPaint(), badgeBorderPaint = RamblerWaveformPrimitives.newStrokePaint(0f),
            badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG), handlePaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint.FontMetrics fmScratch = new Paint.FontMetrics();
    private final RectF contourRect = new RectF(), tempRect = new RectF(), dragBounds = new RectF();
    private final Path iconPath = new Path();
    private final RectF[] buttonRects = new RectF[9];
    private final int[] buttonOrder = DEFAULT_BUTTON_ORDER.clone(), sizeScratch = new int[2];

    private boolean shrunk, vertical = true, darkMode = true, reduceMotion, sideDockEnabled = true,
            touchActive, dragging, wheelOpen, backspaceRepeated, orbPressed, reorderMode, cachedOfflineVoiceMode;
    private int voiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE, speechLevel, currentImeAction = EditorInfo.IME_ACTION_NONE,
            pressedButton = BTN_NONE, edgeDockPreviewSide = EDGE_DOCK_NONE, reorderDraggedButton = BTN_NONE;
    private String activeLanguageBadge = "US", cachedCompactBadgeSrc = "US", cachedCompactBadge = "EN";
    private RamblerKeyboardThemeSampler.KeyboardPalette keyboardPalette;
    private RamblerWaveformSettings.SettingsSnapshot cachedWaveformSettings;
    private long waveformSettingsFetchedMs = Long.MIN_VALUE, offlineModeFetchedMs = Long.MIN_VALUE, lastFrameNanos, prevMoveTimeMs;
    private Listener listener;
    private float downRawX, downRawY, lastRawX, lastRawY, downOverlayX, downOverlayY, prevMoveRawX, prevMoveRawY, dragVxPxPerSec, dragVyPxPerSec, reorderDragOffsetPx;
    // Exact field name asserted reflectively by RamblerUiAndSystemAuditFixesTest
    private boolean reorderOrderDirty = false;

    private final Runnable reorderHoldRunnable = () -> { if (touchActive && !dragging && !wheelOpen && !shrunk && !reorderMode && isReorderHoldTriggerButton(pressedButton)) enterReorderModeInternal(pressedButton == BTN_DRAG_HANDLE ? BTN_NONE : pressedButton); };
    private final Runnable reorderIdleExitRunnable = () -> { if (reorderMode && reorderDraggedButton == BTN_NONE) exitReorderMode(); };
    private final Runnable orbWheelRunnable = () -> openWheelFor(RamblerRadialWheelView.MODE_ORB_WHEEL),
            langWheelRunnable = () -> openWheelFor(RamblerRadialWheelView.MODE_LANGUAGES_ONLY),
            micWheelRunnable = () -> openWheelFor(RamblerRadialWheelView.MODE_MIC_VOICE_WHEEL);
    private final Runnable backspaceRepeatRunnable = new Runnable() { @Override public void run() { if (touchActive && !dragging && !wheelOpen && !shrunk && pressedButton == BTN_BACKSPACE) { backspaceRepeated = true; if (listener != null) listener.onBackspaceDeleteOne(); mainHandler.postDelayed(this, BACKSPACE_REPEAT_INTERVAL_MS); } } };

    public RamblerFloatingVoiceToolbarView(Context ctx) {
        super(ctx); density = RamblerWaveformPrimitives.densityOrDefault(ctx, 2f);
        int slop = Math.round(8f * density); if (ctx != null) try { slop = ViewConfiguration.get(ctx).getScaledTouchSlop(); } catch (Throwable ignored) {}
        touchSlop = Math.max(8, slop); for (int i = 0; i < buttonRects.length; i++) buttonRects[i] = new RectF();
        idleRimPaint.setStrokeWidth(dp(1.1f)); badgeBorderPaint.setStrokeWidth(dp(0.9f));
        badgeTextPaint.setTextAlign(Paint.Align.CENTER); badgeTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        setClickable(true); setFocusable(true); refreshTheme(); updateContentDescription();
    }

    private void openWheelFor(int mode) {
        boolean forOrb = mode == RamblerRadialWheelView.MODE_ORB_WHEEL, forLang = mode == RamblerRadialWheelView.MODE_LANGUAGES_ONLY, forMic = mode == RamblerRadialWheelView.MODE_MIC_VOICE_WHEEL;
        if (!touchActive || dragging || wheelOpen || shrunk != forOrb || (forLang && pressedButton != BTN_LANGUAGE) || (forMic && pressedButton != BTN_MIC) || listener == null) return;
        RectF btnRect = forLang ? buttonRects[BTN_LANGUAGE] : buttonRects[BTN_MIC];
        float ax = currentBaseCoord(true) + (forOrb ? currentEffectiveDim(true) * 0.5f : btnRect.centerX());
        float ay = currentBaseCoord(false) + (forOrb ? currentEffectiveDim(false) * 0.5f : btnRect.centerY());
        if (!listener.onOpenRadialWheel(mode, ax, ay, downOverlayX + (lastRawX - downRawX), downOverlayY + (lastRawY - downRawY))) return;
        wheelOpen = true; if (forOrb) orbPressed = false; haptic(HapticFeedbackConstants.LONG_PRESS); invalidate();
    }

    public void setListener(Listener l) { listener = l; }
    public void setDragBounds(RectF b) { if (b != null) dragBounds.set(b); else dragBounds.setEmpty(); }
    public void setSideDockEnabled(boolean en) { sideDockEnabled = en; if (!en && edgeDockPreviewSide != EDGE_DOCK_NONE) { edgeDockPreviewSide = EDGE_DOCK_NONE; setAlpha(1f); } }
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
    public RectF getButtonBoundsForTesting(int id) { return (id < 0 || id >= buttonRects.length) ? new RectF() : new RectF(buttonRects[id]); }

    public void setButtonOrder(int[] order) {
        int[] san = sanitizeButtonOrder(order); boolean chg = false;
        for (int i = 0; i < buttonOrder.length; i++) if (buttonOrder[i] != san[i]) { buttonOrder[i] = san[i]; chg = true; }
        if (chg) { layoutContourAndButtons(viewSize(true), viewSize(false)); invalidate(); }
    }
    public void exitReorderMode() { mainHandler.removeCallbacks(reorderIdleExitRunnable); if (!reorderMode) return; reorderMode = reorderOrderDirty = false; reorderDraggedButton = BTN_NONE; reorderDragOffsetPx = 0f; if (listener != null) listener.onReorderModeChanged(false); invalidate(); }
    private void enterReorderModeInternal(int grabbed) {
        if (shrunk) return; cancelPendingRunnables(); boolean was = reorderMode; reorderMode = true;
        reorderDraggedButton = isReorderableButton(grabbed) ? grabbed : BTN_NONE; reorderDragOffsetPx = 0f; reorderOrderDirty = false; pressedButton = BTN_NONE;
        haptic(HapticFeedbackConstants.LONG_PRESS); if (!was && listener != null) listener.onReorderModeChanged(true);
        if (reorderDraggedButton == BTN_NONE) scheduleReorderIdleExit(); invalidate();
    }
    private void scheduleReorderIdleExit() { mainHandler.removeCallbacks(reorderIdleExitRunnable); if (reorderMode) mainHandler.postDelayed(reorderIdleExitRunnable, REORDER_IDLE_TIMEOUT_MS); }
    private static boolean isReorderableButton(int id) { return id >= BTN_MIC && id <= BTN_SETTINGS; }
    private static boolean isReorderHoldTriggerButton(int id) { return id == BTN_DRAG_HANDLE || (isReorderableButton(id) && id != BTN_BACKSPACE && id != BTN_LANGUAGE && id != BTN_MIC); }
    private static int[] sanitizeButtonOrder(int[] raw) {
        int[] out = new int[DEFAULT_BUTTON_ORDER.length]; boolean[] used = new boolean[9]; int n = 0;
        if (raw != null) for (int id : raw) if (isReorderableButton(id) && !used[id] && n < out.length) { used[id] = true; out[n++] = id; }
        for (int def : DEFAULT_BUTTON_ORDER) if (!used[def] && n < out.length) { used[def] = true; out[n++] = def; }
        return out;
    }

    public void setMode(boolean shrunkMode, boolean verticalMode) {
        if (shrunk == shrunkMode && vertical == verticalMode) return;
        cancelTransientInteractions(); shrunk = shrunkMode; vertical = verticalMode; updateContentDescription(); requestLayout(); invalidate();
    }
    public void setActiveLanguageBadge(String b) { String cl = (b == null || b.trim().isEmpty()) ? "US" : b.trim(); if (!cl.equals(activeLanguageBadge)) { activeLanguageBadge = cl; cachedCompactBadgeSrc = cl; cachedCompactBadge = compactOrbBadge(cl); invalidate(); } }
    public void setCurrentImeAction(int a) { if (currentImeAction != a) { currentImeAction = a; invalidate(); } }
    public void setVoiceStage(int stage) {
        int cl = (stage == RamblerBorderWaveformRenderer.STAGE_LISTENING || stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING) ? stage : RamblerBorderWaveformRenderer.STAGE_IDLE;
        if (voiceStage == cl) return; voiceStage = cl; if (cl == RamblerBorderWaveformRenderer.STAGE_IDLE) { speechLevel = 0; orbBrandAnimator.reset(); }
        lastFrameNanos = 0L; invalidate(); if (cl != RamblerBorderWaveformRenderer.STAGE_IDLE) postInvalidateOnAnimation();
    }
    public void setSpeechLevel(int lvl) {
        int cl = RamblerWaveformPrimitives.clampInt(lvl, 0, 100), prev = speechLevel; speechLevel = cl;
        if (voiceStage == RamblerBorderWaveformRenderer.STAGE_LISTENING) { if (reduceMotion) { if (cl != prev) invalidate(); } else postInvalidateOnAnimation(); }
    }
    public void triggerCommitSweep() { borderRenderer.triggerCommitSweep(SystemClock.uptimeMillis()); lastFrameNanos = 0L; invalidate(); postInvalidateOnAnimation(); }
    public void resetVoiceBorder() { voiceStage = RamblerBorderWaveformRenderer.STAGE_IDLE; speechLevel = 0; lastFrameNanos = 0L; borderRenderer.reset(); orbBrandAnimator.reset(); invalidate(); }
    public void refreshTheme() { refreshTheme(null); }
    public void refreshTheme(Boolean d) { applyKeyboardPalette(RamblerKeyboardThemeSampler.fallbackPalette(getContext(), d)); }
    public void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette p) {
        Context ctx = getContext(); RamblerKeyboardThemeSampler.KeyboardPalette res = p != null ? p : RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
        keyboardPalette = res; darkMode = res.dark; reduceMotion = RamblerWaveformPrimitives.isReduceMotion(ctx); waveformSettingsFetchedMs = offlineModeFetchedMs = Long.MIN_VALUE; invalidate();
    }
    private void resetInteractionFields() {
        cancelPendingRunnables(); mainHandler.removeCallbacks(reorderIdleExitRunnable);
        touchActive = dragging = wheelOpen = backspaceRepeated = orbPressed = reorderMode = reorderOrderDirty = false;
        pressedButton = reorderDraggedButton = BTN_NONE; edgeDockPreviewSide = EDGE_DOCK_NONE; reorderDragOffsetPx = dragVxPxPerSec = dragVyPxPerSec = 0f;
    }
    public void cancelTransientInteractions() {
        boolean w = wheelOpen, r = reorderMode, d = reorderOrderDirty; resetInteractionFields(); setAlpha(1f); setTranslationX(0f); setTranslationY(0f);
        if (w && listener != null) listener.onCancelRadialWheel();
        if (d && listener != null) listener.onButtonOrderChanged(getButtonOrder());
        if (r && listener != null) listener.onReorderModeChanged(false);
        invalidate();
    }
    public void computePreferredSizePx(int[] out) {
        if (out == null || out.length < 2) return;
        if (shrunk) { out[0] = out[1] = Math.round(dp(ORB_TOTAL_SIZE_DP)); return; }
        float aura2 = dp(AURA_MARGIN_DP * 2f), sum = 26f; for (int id : buttonOrder) sum += buttonSlotSpanDp(id, vertical);
        float thick = dp(PILL_THICKNESS_DP) + aura2, len = dp(sum) + aura2;
        out[0] = Math.round(vertical ? thick : len); out[1] = Math.round(vertical ? len : thick);
    }
    private static float buttonSlotSpanDp(int id, boolean v) { return id == BTN_MIC ? 42f : (id == BTN_LANGUAGE ? (v ? 34f : 40f) : ((id >= BTN_BACKSPACE && id <= BTN_KEYBOARD) ? 34f : 32f)); }
    public void getContourBoundsInView(RectF out) { if (out == null) return; float a = dp(AURA_MARGIN_DP); out.set(a, a, Math.max(a, viewSize(true) - a), Math.max(a, viewSize(false) - a)); }
    @Override protected void onMeasure(int ws, int hs) { computePreferredSizePx(sizeScratch); int w = resolveSize(sizeScratch[0], ws), h = resolveSize(sizeScratch[1], hs); setMeasuredDimension(w, h); layoutContourAndButtons(w, h); }
    @Override protected void onSizeChanged(int w, int h, int ow, int oh) { super.onSizeChanged(w, h, ow, oh); layoutContourAndButtons(w, h); }
    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); resetInteractionFields(); }

    private void layoutContourAndButtons(int width, int height) {
        float aura = dp(AURA_MARGIN_DP); contourRect.set(aura, aura, Math.max(aura, width - aura), Math.max(aura, height - aura));
        for (RectF r : buttonRects) r.setEmpty();
        if (shrunk) { buttonRects[BTN_MIC].set(0f, 0f, width, height); return; }
        float cur = (vertical ? contourRect.top : contourRect.left) + dp(6f); cur = placeSlot(BTN_DRAG_HANDLE, cur, dp(14f));
        for (int id : buttonOrder) cur = placeSlot(id, cur, dp(buttonSlotSpanDp(id, vertical)));
    }
    private float placeSlot(int id, float pos, float span) { if (vertical) buttonRects[id].set(contourRect.left, pos, contourRect.right, pos + span); else buttonRects[id].set(pos, contourRect.top, pos + span, contourRect.bottom); return pos + span; }

    @Override public boolean performClick() { return super.performClick(); }
    @Override public boolean onTouchEvent(MotionEvent ev) {
        if (ev == null) return false;
        return switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> handleActionDown(ev);
            case MotionEvent.ACTION_MOVE -> handleActionMove(ev);
            case MotionEvent.ACTION_UP -> handleActionUp(ev);
            case MotionEvent.ACTION_CANCEL -> { if (!touchActive) yield false; cancelTransientInteractions(); if (listener != null) listener.onInteractionCancelled(); yield true; }
            default -> touchActive;
        };
    }

    private boolean handleActionDown(MotionEvent ev) {
        cancelPendingRunnables(); animate().cancel(); if (getAlpha() != 1f) setAlpha(1f);
        touchActive = true; dragging = wheelOpen = backspaceRepeated = false;
        downRawX = lastRawX = prevMoveRawX = ev.getRawX(); downRawY = lastRawY = prevMoveRawY = ev.getRawY();
        prevMoveTimeMs = ev.getEventTime(); dragVxPxPerSec = dragVyPxPerSec = 0f; edgeDockPreviewSide = EDGE_DOCK_NONE;
        downOverlayX = currentBaseCoord(true) + ev.getX(); downOverlayY = currentBaseCoord(false) + ev.getY();
        if (shrunk) { orbPressed = true; pressedButton = BTN_MIC; mainHandler.postDelayed(orbWheelRunnable, LONG_PRESS_DELAY_MS); invalidate(); return true; }
        orbPressed = false; pressedButton = BTN_NONE;
        for (int i = 0; i < buttonRects.length; i++) if (buttonRects[i].contains(ev.getX(), ev.getY())) { pressedButton = i; break; }
        if (reorderMode) {
            mainHandler.removeCallbacks(reorderIdleExitRunnable);
            if (pressedButton == BTN_DRAG_HANDLE) { reorderDraggedButton = BTN_NONE; reorderDragOffsetPx = 0f; }
            else if (isReorderableButton(pressedButton)) { reorderDraggedButton = pressedButton; reorderDragOffsetPx = 0f; reorderOrderDirty = false; haptic(HapticFeedbackConstants.CLOCK_TICK); }
            invalidate(); return true;
        }
        if (pressedButton == BTN_BACKSPACE) mainHandler.postDelayed(backspaceRepeatRunnable, BACKSPACE_INITIAL_DELAY_MS);
        else if (pressedButton == BTN_LANGUAGE) mainHandler.postDelayed(langWheelRunnable, LONG_PRESS_DELAY_MS);
        else if (pressedButton == BTN_MIC) mainHandler.postDelayed(micWheelRunnable, LONG_PRESS_DELAY_MS);
        else if (isReorderHoldTriggerButton(pressedButton)) mainHandler.postDelayed(reorderHoldRunnable, REORDER_HOLD_DELAY_MS);
        invalidate(); return true;
    }

    private boolean handleActionMove(MotionEvent ev) {
        if (!touchActive) return false; lastRawX = ev.getRawX(); lastRawY = ev.getRawY();
        long t = ev.getEventTime(), dt = t - prevMoveTimeMs;
        if (dt > 0L) {
            float vx = (lastRawX - prevMoveRawX) * 1000f / dt, vy = (lastRawY - prevMoveRawY) * 1000f / dt;
            dragVxPxPerSec = dragVxPxPerSec == 0f ? vx : (dragVxPxPerSec * 0.45f + vx * 0.55f); dragVyPxPerSec = dragVyPxPerSec == 0f ? vy : (dragVyPxPerSec * 0.45f + vy * 0.55f);
            prevMoveRawX = lastRawX; prevMoveRawY = lastRawY; prevMoveTimeMs = t;
        }
        float dx = lastRawX - downRawX, dy = lastRawY - downRawY;
        if (wheelOpen) { if (listener != null) listener.onUpdateRadialWheelPointer(downOverlayX + dx, downOverlayY + dy); return true; }
        if (reorderMode) { if (reorderDraggedButton != BTN_NONE) handleReorderDragMove(ev.getX(), ev.getY()); return true; }
        if (!dragging) {
            float slop = (!shrunk && pressedButton == BTN_DRAG_HANDLE) ? Math.max(4f, touchSlop * 0.5f) : touchSlop;
            if (dx * dx + dy * dy >= slop * slop) { cancelPendingRunnables(); dragging = true; orbPressed = false; pressedButton = BTN_NONE; invalidate(); if (listener != null) listener.onDragStarted(); }
        }
        if (dragging) applyClampedDragTranslation(dx, dy);
        return true;
    }

    private boolean handleActionUp(MotionEvent ev) {
        if (!touchActive) return false; cancelPendingRunnables(); touchActive = false;
        if (wheelOpen) { wheelOpen = orbPressed = false; pressedButton = BTN_NONE; invalidate(); if (listener != null) listener.onCommitRadialWheel(); return true; }
        if (reorderMode) {
            int tapped = pressedButton; boolean dirty = reorderOrderDirty; reorderDraggedButton = pressedButton = BTN_NONE; reorderDragOffsetPx = 0f; reorderOrderDirty = false;
            if (tapped == BTN_DRAG_HANDLE) { exitReorderMode(); return true; }
            if (dirty && listener != null) listener.onButtonOrderChanged(getButtonOrder());
            scheduleReorderIdleExit(); invalidate(); return true;
        }
        if (dragging) {
            dragging = orbPressed = false; pressedButton = BTN_NONE;
            float rawDx = ev.getRawX() - downRawX; int effW = currentEffectiveDim(true), effH = currentEffectiveDim(false);
            int fl = Math.round(currentBaseCoord(true) + getTranslationX()), ft = Math.round(currentBaseCoord(false) + getTranslationY());
            int dockSide = resolveEdgeDockSide(currentBaseCoord(true) + rawDx, effW, rawDx);
            edgeDockPreviewSide = EDGE_DOCK_NONE; dragVxPxPerSec = dragVyPxPerSec = 0f; setAlpha(1f); invalidate();
            if (listener != null) { if (dockSide != EDGE_DOCK_NONE) listener.onEdgeDockRequested(dockSide, Math.round(ft + effH * 0.5f), shrunk); else listener.onDragFinished(fl, ft, shrunk); }
            return true;
        }
        int target = shrunk ? BTN_MIC : pressedButton; boolean didRepeat = backspaceRepeated; orbPressed = backspaceRepeated = false; pressedButton = BTN_NONE; invalidate(); performClick();
        if (listener != null && target != BTN_NONE && target != BTN_DRAG_HANDLE) switch (target) {
            case BTN_MIC -> listener.onMicClicked();
            case BTN_BACKSPACE -> { if (!didRepeat) listener.onBackspaceDeleteOne(); }
            case BTN_ENTER -> listener.onEnterClicked();
            case BTN_KEYBOARD -> listener.onFullKeyboardClicked();
            case BTN_LANGUAGE -> listener.onLanguageCycleClicked();
            case BTN_FLIP_ORIENTATION -> listener.onFlipOrientationClicked();
            case BTN_SHRINK -> listener.onShrinkToOrbClicked();
            case BTN_SETTINGS -> listener.onSettingsClicked();
            default -> {}
        }
        return true;
    }

    private float axisCenter(int id) { return vertical ? buttonRects[id].centerY() : buttonRects[id].centerX(); }
    private void handleReorderDragMove(float lx, float ly) {
        int id = reorderDraggedButton, ci = -1; for (int i = 0; i < buttonOrder.length; i++) if (buttonOrder[i] == id) { ci = i; break; }
        if (ci < 0) return; float ax = vertical ? ly : lx; updateReorderOffset(id, ax);
        while (ci > 0 && ax < axisCenter(buttonOrder[ci - 1])) swapReorderSlots(id, ci, --ci, ax);
        while (ci < buttonOrder.length - 1 && ax > axisCenter(buttonOrder[ci + 1])) swapReorderSlots(id, ci, ++ci, ax);
        invalidate();
    }
    private void swapReorderSlots(int id, int ci, int ni, float ax) { buttonOrder[ci] = buttonOrder[ni]; buttonOrder[ni] = id; reorderOrderDirty = true; layoutContourAndButtons(viewSize(true), viewSize(false)); updateReorderOffset(id, ax); haptic(HapticFeedbackConstants.CLOCK_TICK); }
    private void updateReorderOffset(int id, float ax) { reorderDragOffsetPx = RamblerWaveformPrimitives.clamp(ax, axisCenter(buttonOrder[0]), axisCenter(buttonOrder[buttonOrder.length - 1])) - axisCenter(id); }

    private void applyClampedDragTranslation(float rawDx, float rawDy) {
        int bl = currentBaseCoord(true), bt = currentBaseCoord(false); float rawL = bl + rawDx, tL = rawL, tT = bt + rawDy; int nextDock = EDGE_DOCK_NONE;
        if (!dragBounds.isEmpty()) {
            float maxL = Math.max(dragBounds.left, dragBounds.right - currentEffectiveDim(true)), maxT = Math.max(dragBounds.top, dragBounds.bottom - currentEffectiveDim(false));
            if (sideDockEnabled) {
                float pushPx = dp(EDGE_DOCK_PUSH_DP), maxOv = dp(EDGE_DOCK_MAX_OVERSCROLL_DP);
                if (rawL < dragBounds.left) { float ov = dragBounds.left - rawL; tL = dragBounds.left - Math.min(maxOv, ov * 0.55f); if (ov >= pushPx) nextDock = EDGE_DOCK_LEFT; }
                else if (rawL > maxL) { float ov = rawL - maxL; tL = maxL + Math.min(maxOv, ov * 0.55f); if (ov >= pushPx) nextDock = EDGE_DOCK_RIGHT; }
            } else tL = RamblerWaveformPrimitives.clamp(tL, dragBounds.left, maxL);
            tT = RamblerWaveformPrimitives.clamp(tT, dragBounds.top, maxT);
        }
        if (nextDock != edgeDockPreviewSide) { edgeDockPreviewSide = nextDock; setAlpha(nextDock != EDGE_DOCK_NONE ? 0.78f : 1f); if (nextDock != EDGE_DOCK_NONE) haptic(HapticFeedbackConstants.CLOCK_TICK); }
        setTranslationX(tL - bl); setTranslationY(tT - bt);
    }

    private int resolveEdgeDockSide(float rawL, int effW, float rawDx) {
        if (!sideDockEnabled || dragBounds.isEmpty()) return EDGE_DOCK_NONE; if (edgeDockPreviewSide != EDGE_DOCK_NONE) return edgeDockPreviewSide;
        float push = dp(EDGE_DOCK_PUSH_DP), maxL = Math.max(dragBounds.left, dragBounds.right - effW);
        if (rawL <= dragBounds.left - push) return EDGE_DOCK_LEFT; if (rawL >= maxL + push) return EDGE_DOCK_RIGHT;
        if (Math.abs(dragVxPxPerSec) >= dp(EDGE_DOCK_FLING_DP_PER_SEC) && Math.abs(dragVxPxPerSec) > Math.abs(dragVyPxPerSec) * 1.5f && Math.abs(rawDx) >= dp(EDGE_DOCK_FLING_MIN_DX_DP)) {
            float near = dp(EDGE_DOCK_FLING_NEAR_EDGE_DP); if (dragVxPxPerSec < 0f && rawL <= dragBounds.left + near) return EDGE_DOCK_LEFT; if (dragVxPxPerSec > 0f && rawL >= maxL - near) return EDGE_DOCK_RIGHT;
        }
        return EDGE_DOCK_NONE;
    }

    private int viewSize(boolean w) { int v = w ? getWidth() : getHeight(); return v > 0 ? v : (w ? getMeasuredWidth() : getMeasuredHeight()); }
    private int currentBaseCoord(boolean xAxis) { int fb = xAxis ? getLeft() : getTop(); if (getLayoutParams() instanceof ViewGroup.MarginLayoutParams m) { int v = xAxis ? m.leftMargin : m.topMargin; if (isLayoutRequested() || (fb == 0 && v != 0)) return v; } return fb; }
    private int currentEffectiveDim(boolean w) { int c = w ? getWidth() : getHeight(); if (!isLayoutRequested() && c > 0) return c; computePreferredSizePx(sizeScratch); return sizeScratch[w ? 0 : 1]; }
    private void cancelPendingRunnables() { mainHandler.removeCallbacks(orbWheelRunnable); mainHandler.removeCallbacks(langWheelRunnable); mainHandler.removeCallbacks(micWheelRunnable); mainHandler.removeCallbacks(backspaceRepeatRunnable); mainHandler.removeCallbacks(reorderHoldRunnable); }
    private void haptic(int c) { try { performHapticFeedback(c); } catch (Throwable ignored) {} }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); if (contourRect.width() <= 0f || contourRect.height() <= 0f) return;
        RamblerKeyboardThemeSampler.KeyboardPalette p = keyboardPalette != null ? keyboardPalette : (keyboardPalette = RamblerKeyboardThemeSampler.fallbackPalette(getContext(), darkMode));
        float cr = Math.min(contourRect.width(), contourRect.height()) * 0.5f;
        shadowPaint.setColor(p.dark ? 0x5C000000 : 0x26000000); tempRect.set(contourRect.left - dp(1f), contourRect.top + dp(2.2f), contourRect.right + dp(1f), contourRect.bottom + dp(3.2f));
        c.drawRoundRect(tempRect, cr + dp(1f), cr + dp(1f), shadowPaint);
        surfacePaint.setColor((shrunk && orbPressed) ? RamblerWaveformPrimitives.blendColor(p.surface, p.accent, 0.22f) : p.surface); c.drawRoundRect(contourRect, cr, cr, surfacePaint);
        long nowMs = SystemClock.uptimeMillis(); RamblerWaveformSettings.SettingsSnapshot settings = resolveWaveformSettingsCached(nowMs); boolean offline = resolveOfflineVoiceModeCached(nowMs);
        int idleAcc = shrunk ? RamblerAiBrandWaveformRenderer.OrbBrandAnimator.resolveIdleBrandAccentArgb(settings, p.dark) : 0;
        idleRimPaint.setColor(reorderMode ? p.accent : (idleAcc != 0 ? RamblerWaveformPrimitives.applyAlpha(idleAcc, p.dark ? 0.56f : 0.44f) : p.border));
        idleRimPaint.setStrokeWidth(reorderMode ? dp(1.8f) : (idleAcc != 0 ? dp(1.35f) : dp(1.1f))); c.drawRoundRect(contourRect, cr, cr, idleRimPaint);
        boolean needsBorder = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE || borderRenderer.isAnimating(voiceStage, nowMs); float dt = needsBorder ? computeFrameDtSeconds() : 0f;
        if (shrunk) drawShrunkOrbContent(c, p, settings, dt, offline);
        else { if (voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE && settings.isFullBarGlowEnabled()) orbBrandAnimator.drawActiveToolbarSurface(c, contourRect, cr, density, p.dark, p.accent, settings, voiceStage, dt, speechLevel / 100f, reduceMotion); drawFullToolbarControls(c, p, offline); }
        if (needsBorder) { if (borderRenderer.drawBorder(c, contourRect, cr, density, p.dark, p.accent, settings, voiceStage, dt, speechLevel / 100f, reduceMotion, nowMs) && getVisibility() == View.VISIBLE) postInvalidateOnAnimation(); }
        else lastFrameNanos = 0L;
    }

    private void drawShrunkOrbContent(Canvas c, RamblerKeyboardThemeSampler.KeyboardPalette p, RamblerWaveformSettings.SettingsSnapshot ws, float dt, boolean offline) {
        float cx = contourRect.centerX(), cy = contourRect.centerY(); boolean act = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE;
        if (!act || !orbBrandAnimator.drawActiveOrbCenterpiece(c, contourRect, density, p.dark, p.accent, ws, voiceStage, dt, speechLevel / 100f, reduceMotion)) {
            if (act) { buttonBgPaint.setColor(RamblerWaveformPrimitives.applyAlpha(p.accent, p.dark ? 0.24f : 0.16f)); c.drawCircle(cx, cy, contourRect.width() * 0.44f, buttonBgPaint); }
            int idleAcc = RamblerAiBrandWaveformRenderer.OrbBrandAnimator.resolveIdleBrandAccentArgb(ws, p.dark), ic = p.foreground;
            if (act) { int pref = p.dark ? 0xFFFFFFFF : p.accent; if (RamblerKeyboardThemeSampler.contrastRatio(pref, p.surface) >= (p.dark ? 4.5 : 3.0)) ic = pref; }
            else if (idleAcc != 0 && RamblerKeyboardThemeSampler.contrastRatio(idleAcc, p.surface) >= 3.0) ic = idleAcc;
            float sz = dp(12f); RamblerWaveformPrimitives.drawMicWithBadge(c, cx, cy - dp(4.5f), sz, Math.max(dp(1.5f), sz * 0.145f), ic, iconFillPaint, iconStrokePaint, tempRect, iconPath, !offline);
        }
        if (!activeLanguageBadge.equals(cachedCompactBadgeSrc)) { cachedCompactBadgeSrc = activeLanguageBadge; cachedCompactBadge = compactOrbBadge(activeLanguageBadge); }
        String cb = cachedCompactBadge; float maxPW = contourRect.width() * 0.78f, tw = fitBadgeTextSize(cb, dp(cb.length() >= 4 ? 7.8f : 8.6f), dp(6.4f), Math.max(dp(14f), maxPW - dp(8f)));
        float pw = RamblerWaveformPrimitives.clamp(tw + dp(10f), dp(26f), maxPW), ph = dp(13.5f), pcy = contourRect.bottom - dp(9.5f); tempRect.set(cx - pw * 0.5f, pcy - ph * 0.5f, cx + pw * 0.5f, pcy + ph * 0.5f);
        int mt = resolveLanguageModeTint(activeLanguageBadge), pBg = mt != 0 ? RamblerWaveformPrimitives.blendColor(p.badgeBg, mt, p.dark ? 0.28f : 0.20f) : p.badgeBg;
        int pBd = act ? RamblerWaveformPrimitives.applyAlpha(p.accent, 0.75f) : (mt != 0 ? RamblerWaveformPrimitives.applyAlpha(mt, p.dark ? 0.78f : 0.68f) : p.border);
        drawBadgePillAndText(c, ph * 0.5f, pBg, pBd, cb, cx, pcy, (mt != 0 && RamblerKeyboardThemeSampler.contrastRatio(p.badgeFg, pBg) < 4.5) ? (p.dark ? 0xFFF8FAFC : 0xFF0F172A) : p.badgeFg);
    }

    private void drawBadgePillAndText(Canvas c, float rad, int bg, int bd, String lbl, float cx, float cy, int fg) {
        badgeBgPaint.setColor(bg); c.drawRoundRect(tempRect, rad, rad, badgeBgPaint); badgeBorderPaint.setColor(bd); c.drawRoundRect(tempRect, rad, rad, badgeBorderPaint);
        badgeTextPaint.setColor(fg); badgeTextPaint.getFontMetrics(fmScratch); c.drawText(lbl, cx, cy - (fmScratch.ascent + fmScratch.descent) * 0.5f, badgeTextPaint);
    }
    private float fitBadgeTextSize(String text, float des, float min, float maxW) { badgeTextPaint.setTextSize(des); float m = badgeTextPaint.measureText(text); if (m > maxW && m > 0f) { badgeTextPaint.setTextSize(Math.max(min, des * (maxW / m))); m = badgeTextPaint.measureText(text); } return m; }

    private void drawFullToolbarControls(Canvas c, RamblerKeyboardThemeSampler.KeyboardPalette p, boolean offline) {
        int pressedBg = RamblerWaveformPrimitives.applyAlpha(p.foreground, p.dark ? 0.18f : 0.12f); boolean act = voiceStage != RamblerBorderWaveformRenderer.STAGE_IDLE; RectF hr = buttonRects[BTN_DRAG_HANDLE];
        if (reorderMode) {
            iconStrokePaint.setColor(p.accent); iconStrokePaint.setStrokeWidth(dp(2f)); float hcx = hr.centerX(), hcy = hr.centerY();
            iconPath.reset(); iconPath.moveTo(hcx - dp(4.5f), hcy + dp(0.2f)); iconPath.lineTo(hcx - dp(1.2f), hcy + dp(3.4f)); iconPath.lineTo(hcx + dp(5f), hcy - dp(3f)); c.drawPath(iconPath, iconStrokePaint);
        } else {
            handlePaint.setColor(RamblerWaveformPrimitives.applyAlpha(p.foreground, p.dark ? 0.34f : 0.24f));
            float hw = dp(vertical ? 18f : 3.2f), hh = dp(vertical ? 3.2f : 18f), rad = Math.min(hw, hh) * 0.5f;
            tempRect.set(hr.centerX() - hw * 0.5f, hr.centerY() - hh * 0.5f, hr.centerX() + hw * 0.5f, hr.centerY() + hh * 0.5f); c.drawRoundRect(tempRect, rad, rad, handlePaint);
        }
        for (int pass = 0; pass < 2; pass++) for (int id : buttonOrder) {
            boolean dragged = reorderMode && id == reorderDraggedButton; if (dragged != (pass == 1)) continue;
            c.save(); RectF r = buttonRects[id];
            if (dragged) { c.translate(vertical ? 0f : reorderDragOffsetPx, vertical ? reorderDragOffsetPx : 0f); buttonBgPaint.setColor(RamblerWaveformPrimitives.applyAlpha(p.accent, p.dark ? 0.28f : 0.20f)); c.drawCircle(r.centerX(), r.centerY(), dp(17.5f), buttonBgPaint); }
            else if (reorderMode) { buttonBgPaint.setColor(RamblerWaveformPrimitives.applyAlpha(p.foreground, p.dark ? 0.08f : 0.06f)); c.drawCircle(r.centerX(), r.centerY(), dp(14.5f), buttonBgPaint); }
            drawToolbarButtonById(c, id, r, p, pressedBg, act, offline); c.restore();
        }
    }

    private void drawToolbarButtonById(Canvas c, int id, RectF r, RamblerKeyboardThemeSampler.KeyboardPalette p, int pressedBg, boolean act, boolean offline) {
        float cx = r.centerX(), cy = r.centerY();
        if (id == BTN_MIC) {
            buttonBgPaint.setColor(act ? p.accent : (pressedButton == BTN_MIC ? RamblerWaveformPrimitives.blendColor(p.surfaceElevated, p.accent, 0.25f) : p.surfaceElevated));
            c.drawCircle(cx, cy, dp(18.5f), buttonBgPaint); float sz = dp(10.5f);
            RamblerWaveformPrimitives.drawMicWithBadge(c, cx, cy, sz, Math.max(dp(1.5f), sz * 0.145f), act ? p.onAccent : p.foreground, iconFillPaint, iconStrokePaint, tempRect, iconPath, !offline); return;
        }
        if (id == BTN_LANGUAGE) {
            float cw = Math.min(r.width() - dp(4f), dp(44f)), ch = dp(24f); tempRect.set(cx - cw * 0.5f, cy - ch * 0.5f, cx + cw * 0.5f, cy + ch * 0.5f);
            fitBadgeTextSize(activeLanguageBadge, dp(activeLanguageBadge.length() >= 6 ? 8.8f : (activeLanguageBadge.length() >= 4 ? 9.8f : 10.8f)), dp(6.8f), Math.max(dp(12f), cw - dp(6f)));
            drawBadgePillAndText(c, ch * 0.5f, pressedButton == BTN_LANGUAGE ? RamblerWaveformPrimitives.blendColor(p.badgeBg, p.accent, 0.25f) : p.badgeBg, p.border, activeLanguageBadge, cx, cy, p.badgeFg); return;
        }
        if (pressedButton == id) { buttonBgPaint.setColor(pressedBg); c.drawCircle(cx, cy, dp(16.5f), buttonBgPaint); }
        switch (id) {
            case BTN_BACKSPACE -> RamblerWaveformPrimitives.drawBackspaceIcon(c, cx, cy, dp(9.2f), dp(1.65f), 0.62f, 0.26f, p.foreground, iconStrokePaint, iconPath);
            case BTN_ENTER -> RamblerWaveformPrimitives.drawEnterOrSearchIcon(c, cx, cy, dp(9.2f), dp(1.75f), currentImeAction == EditorInfo.IME_ACTION_SEARCH, p.foreground, iconStrokePaint, iconPath);
            case BTN_SETTINGS -> RamblerWaveformPrimitives.drawSettingsGearIcon(c, cx, cy, dp(8.5f), dp(1.55f), p.foregroundMuted, iconStrokePaint);
            case BTN_FLIP_ORIENTATION -> {
                iconStrokePaint.setColor(p.foregroundMuted); iconStrokePaint.setStrokeWidth(dp(1.65f)); float span = dp(8.3f) * 0.78f, hd = dp(8.3f) * 0.34f; iconPath.reset();
                for (int s = -1; s <= 1; s += 2) { float e = s * span, d = -s * hd; if (vertical) { if (s < 0) c.drawLine(cx - span, cy, cx + span, cy, iconStrokePaint); iconPath.moveTo(cx + e + d, cy - hd); iconPath.lineTo(cx + e, cy); iconPath.lineTo(cx + e + d, cy + hd); } else { if (s < 0) c.drawLine(cx, cy - span, cx, cy + span, iconStrokePaint); iconPath.moveTo(cx - hd, cy + e + d); iconPath.lineTo(cx, cy + e); iconPath.lineTo(cx + hd, cy + e + d); } }
                c.drawPath(iconPath, iconStrokePaint);
            }
            case BTN_SHRINK -> { iconStrokePaint.setColor(p.foregroundMuted); iconStrokePaint.setStrokeWidth(dp(1.55f)); iconFillPaint.setColor(p.foregroundMuted); c.drawCircle(cx, cy, dp(8.3f) * 0.72f, iconStrokePaint); c.drawCircle(cx, cy, dp(8.3f) * 0.28f, iconFillPaint); }
            case BTN_KEYBOARD -> RamblerWaveformPrimitives.drawKeyboardIcon(c, cx, cy, dp(9.2f) * 0.96f, dp(9.2f) * 0.68f, dp(2.3f), dp(1.05f), dp(1.55f), p.foreground, iconFillPaint, iconStrokePaint, tempRect);
            default -> {}
        }
    }

    static String compactOrbBadge(String raw) { if (raw == null || raw.trim().isEmpty()) return "EN"; String t = raw.trim(); if (isMixedBadge(t)) return "MIX"; return (t.length() <= 5 || t.codePointCount(0, t.length()) <= 4) ? t : t.substring(0, t.offsetByCodePoints(0, 4)); }
    static boolean isMixedBadge(String raw) { if (raw == null) return false; String t = raw.trim(); return t.contains("\u2192") || "mix".equalsIgnoreCase(t) || "mixed".equalsIgnoreCase(t) || t.toLowerCase(Locale.US).startsWith("abc"); }
    static boolean isPureBanglaBadge(String raw) { return raw != null && !isMixedBadge(raw) && raw.contains("\u09ac\u09be\u0982"); }
    static int resolveLanguageModeTint(String raw) { return isMixedBadge(raw) ? MIXED_MODE_TINT : (isPureBanglaBadge(raw) ? BANGLA_MODE_TINT : 0); }

    private float computeFrameDtSeconds() { long n = SystemClock.elapsedRealtimeNanos(); float dt = RamblerWaveformPrimitives.stepDtSeconds(n, lastFrameNanos, 0.06f); lastFrameNanos = n; return dt; }
    private boolean isFresh(long now, long fetched) { return fetched != Long.MIN_VALUE && now - fetched >= 0L && now - fetched < SETTINGS_REFRESH_TTL_MS; }
    private RamblerWaveformSettings.SettingsSnapshot resolveWaveformSettingsCached(long now) { if (cachedWaveformSettings != null && isFresh(now, waveformSettingsFetchedMs)) return cachedWaveformSettings; waveformSettingsFetchedMs = now; return cachedWaveformSettings = RamblerWaveformSettings.orbBorderSnapshot(getContext()); }
    private boolean resolveOfflineVoiceModeCached(long now) { if (isFresh(now, offlineModeFetchedMs)) return cachedOfflineVoiceMode; offlineModeFetchedMs = now; return cachedOfflineVoiceMode = RamblerEnhancementsSettings.isOfflineVoiceMode(getContext()); }
    private void updateContentDescription() { setContentDescription(shrunk ? "Rambler Voice Orb. Tap to dictate, drag to move anywhere, hold for languages and expand." : "Rambler Floating Voice Toolbar. Drag anywhere to reposition."); }
    private float dp(float v) { return v * density; }
}
