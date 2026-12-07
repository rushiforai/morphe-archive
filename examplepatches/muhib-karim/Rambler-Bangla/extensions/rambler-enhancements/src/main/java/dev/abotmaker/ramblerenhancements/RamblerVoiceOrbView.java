package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.SweepGradient;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Custom Android {@link View} rendering the circular audio-reactive Rambler Voice Orb together
 * with an inline Hold-and-Swipe Language Picker strip above the orb.
 *
 * <p>Key design invariants:</p>
 * <ul>
 *   <li>Zero animation ticks / CPU usage while {@link #STATE_IDLE}.</li>
 *   <li>Smooth 60fps envelope follower &amp; 24-bar circular radial spectrum during
 *       {@link #STATE_LISTENING}; rotating sweep-gradient arc during {@link #STATE_PROCESSING}.</li>
 *   <li>Respects {@link Settings.Global#ANIMATOR_DURATION_SCALE} reduced motion.</li>
 *   <li>Single-thumb hold (&gt;= 220ms) &rarr; swipe &rarr; release language switcher with
 *       generous vertical hit zones and orb-core cancel state.</li>
 * </ul>
 */
public final class RamblerVoiceOrbView extends View {
    public static final int STATE_IDLE = 0;
    public static final int STATE_LISTENING = 1;
    public static final int STATE_PROCESSING = 2;

    public static final long LONG_PRESS_DELAY_MS = 220L;

    static final float COMPACT_HEIGHT_DP = 104f;
    static final float EXPANDED_HEIGHT_DP = 164f;
    static final float ORB_BOTTOM_OFFSET_DP = 52f;
    static final float ORB_CORE_RADIUS_DP = 28f;
    static final float ORB_HIT_RADIUS_DP = 38f;

    private static final int RADIAL_BAR_COUNT = 24;
    private static final float ENVELOPE_ATTACK = 0.35f;
    private static final float ENVELOPE_DECAY = 0.14f;
    private static final int DEFAULT_ACCENT = 0xFF4285F4;
    private static final int DEFAULT_PROCESSING_ACCENT = 0xFF7FA6E8;
    private static final long REDUCE_MOTION_CACHE_TTL_MS = 500L;

    /** Callbacks emitted by the Voice Orb gesture state machine. */
    public interface Listener {
        void onToggleDictation();

        void onSelectLanguage(RamblerVoiceOrbLanguageBridge.LanguageOption option);

        void onLanguagePickerVisibilityChanged(boolean visible);
    }

    private final float density;
    private final int touchSlop;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Pre-allocated drawing tools (zero allocations in onDraw hot path)
    private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint auraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glyphStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint processingArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pickerTrayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pickerPillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pickerTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hintTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF tempRect = new RectF();
    private final RectF arcRect = new RectF();
    private final Path micPath = new Path();
    private final Matrix sweepMatrix = new Matrix();

    private SweepGradient cachedSweepGradient;
    private int cachedSweepColor;
    private float cachedSweepCx = Float.NaN;
    private float cachedSweepCy = Float.NaN;

    // Theme & motion state
    private boolean darkMode;
    private boolean amoledMode;
    private int listeningColor = DEFAULT_ACCENT;
    private int processingColor = DEFAULT_PROCESSING_ACCENT;
    private int idleCoreColor = DEFAULT_ACCENT;
    private boolean cachedReduceMotion;
    private long lastReduceMotionCheckMs = Long.MIN_VALUE;

    // Animation state
    private int orbState = STATE_IDLE;
    private float targetLevel = 0f;
    private float smoothedLevel = 0f;
    private float wavePhase = 0f;
    private float processingAngle = 0f;
    private long lastFrameNanos = 0L;

    // Language options & inline picker state
    private List<RamblerVoiceOrbLanguageBridge.LanguageOption> options = Collections.emptyList();
    private String activeBadge = "\u09ac\u09be\u0982\u09b2\u09be";
    private final List<RectF> pillRects = new ArrayList<RectF>();
    private boolean pickerOpen = false;
    private boolean pickerHasInteracted = false;
    private int hoveredIndex = -1;

    // Touch gesture state
    private Listener listener;
    private boolean touchActive = false;
    private boolean pressed = false;
    private boolean movedTooFar = false;
    private float downX = 0f;
    private float downY = 0f;
    private long downTimeMs = 0L;

    private final Runnable longPressRunnable = new Runnable() {
        @Override
        public void run() {
            if (!touchActive || movedTooFar || pickerOpen) {
                return;
            }
            pickerOpen = true;
            pickerHasInteracted = false;
            hoveredIndex = findDefaultHighlightIndex();
            layoutPillRects(getWidth());
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            requestLayout();
            invalidate();
            Listener current = listener;
            if (current != null) {
                current.onLanguagePickerVisibilityChanged(true);
            }
        }
    };

    public RamblerVoiceOrbView(Context context) {
        super(context);
        float d = (context != null && context.getResources() != null)
                ? context.getResources().getDisplayMetrics().density
                : 2.0f;
        this.density = d > 0f ? d : 2.0f;
        int slop = 24;
        if (context != null) {
            try {
                slop = ViewConfiguration.get(context).getScaledTouchSlop();
            } catch (Throwable ignored) {
                slop = Math.round(8f * this.density);
            }
        }
        this.touchSlop = Math.max(8, slop);

        setClickable(true);
        setFocusable(true);
        setContentDescription("Rambler Voice Orb. Tap to dictate, hold and slide to switch language.");

        initPaints();
        refreshTheme();
    }

    private void initPaints() {
        corePaint.setStyle(Paint.Style.FILL);

        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setStrokeWidth(dp(1.25f));

        auraPaint.setStyle(Paint.Style.FILL);

        barPaint.setStyle(Paint.Style.STROKE);
        barPaint.setStrokeCap(Paint.Cap.ROUND);
        barPaint.setStrokeWidth(dp(2.6f));

        glyphPaint.setStyle(Paint.Style.FILL);

        glyphStrokePaint.setStyle(Paint.Style.STROKE);
        glyphStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        glyphStrokePaint.setStrokeJoin(Paint.Join.ROUND);

        badgeBgPaint.setStyle(Paint.Style.FILL);
        badgeBorderPaint.setStyle(Paint.Style.STROKE);
        badgeBorderPaint.setStrokeWidth(dp(1.0f));

        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTextSize(dp(10.5f));
        badgeTextPaint.setFakeBoldText(true);

        processingArcPaint.setStyle(Paint.Style.STROKE);
        processingArcPaint.setStrokeCap(Paint.Cap.ROUND);
        processingArcPaint.setStrokeWidth(dp(3.4f));

        pickerTrayPaint.setStyle(Paint.Style.FILL);
        pickerPillPaint.setStyle(Paint.Style.FILL);

        pickerTextPaint.setTextAlign(Paint.Align.CENTER);
        pickerTextPaint.setTextSize(dp(12.5f));
        pickerTextPaint.setFakeBoldText(true);

        hintTextPaint.setTextAlign(Paint.Align.CENTER);
        hintTextPaint.setTextSize(dp(11f));
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setLanguageOptions(List<RamblerVoiceOrbLanguageBridge.LanguageOption> newOptions) {
        if (newOptions == null || newOptions.isEmpty()) {
            this.options = Collections.emptyList();
        } else {
            this.options = Collections.unmodifiableList(
                    new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(newOptions));
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : this.options) {
                if (opt.active && !opt.badge.isEmpty()) {
                    this.activeBadge = opt.badge;
                    break;
                }
            }
            if ((activeBadge == null || activeBadge.isEmpty()) && !this.options.isEmpty()) {
                this.activeBadge = this.options.get(0).badge;
            }
        }
        if (hoveredIndex >= this.options.size()) {
            hoveredIndex = this.options.isEmpty() ? -1 : this.options.size() - 1;
        }
        layoutPillRects(getWidth());
        invalidate();
    }

    public void setActiveBadge(String badge) {
        if (badge != null && !badge.trim().isEmpty()) {
            this.activeBadge = badge.trim();
            invalidate();
        }
    }

    public void setOrbState(int state) {
        int normalized = (state == STATE_LISTENING || state == STATE_PROCESSING)
                ? state
                : STATE_IDLE;
        refreshReduceMotionNow();
        boolean wasActive = this.orbState != STATE_IDLE;
        this.orbState = normalized;
        if (normalized == STATE_IDLE) {
            this.targetLevel = 0f;
            this.smoothedLevel = 0f;
            this.lastFrameNanos = 0L;
            invalidate();
        } else {
            if (!wasActive) {
                this.lastFrameNanos = 0L;
            }
            if (cachedReduceMotion) {
                invalidate();
            } else {
                postInvalidateOnAnimation();
            }
        }
    }

    public void setSpeechLevel(int level) {
        int clamped = Math.max(0, Math.min(100, level));
        this.targetLevel = clamped / 100f;
        if (orbState == STATE_LISTENING) {
            if (cachedReduceMotion) {
                this.smoothedLevel = this.targetLevel;
                invalidate();
            } else {
                postInvalidateOnAnimation();
            }
        }
    }

    public void collapsePicker() {
        mainHandler.removeCallbacks(longPressRunnable);
        boolean wasOpen = pickerOpen;
        touchActive = false;
        pressed = false;
        movedTooFar = false;
        pickerOpen = false;
        pickerHasInteracted = false;
        hoveredIndex = -1;
        if (wasOpen) {
            requestLayout();
            invalidate();
            Listener current = listener;
            if (current != null) {
                current.onLanguagePickerVisibilityChanged(false);
            }
        } else {
            invalidate();
        }
    }

    public void refreshTheme() {
        Context ctx = getContext();
        darkMode = isDarkMode(ctx);
        amoledMode = darkMode && ctx != null
                && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
        int themeAccent = resolveThemeAccent(ctx);
        RamblerWaveformSettings.SettingsSnapshot snap = RamblerWaveformSettings.snapshot(ctx);

        listeningColor = resolvePaletteColor(
                snap != null ? snap.getListeningColorValue() : RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                themeAccent,
                darkMode ? 0xFF7FA6E8 : themeAccent);
        processingColor = resolvePaletteColor(
                snap != null ? snap.getProcessingColorValue() : RamblerWaveformSettings.COLOR_HEX_DEFAULT,
                themeAccent,
                DEFAULT_PROCESSING_ACCENT);
        idleCoreColor = listeningColor;
        cachedSweepGradient = null;
        refreshReduceMotionNow();
        invalidate();
    }

    // ---- Public test helpers ----

    public void setLanguageOptionsForTesting(
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> newOptions) {
        setLanguageOptions(newOptions);
    }

    public boolean isPickerOpenForTesting() {
        return pickerOpen;
    }

    public int getHoveredIndexForTesting() {
        return hoveredIndex;
    }

    public int getOrbStateForTesting() {
        return orbState;
    }

    public float getSmoothedLevelForTesting() {
        return smoothedLevel;
    }

    public float getOrbCenterXForTesting() {
        return getOrbCenterX();
    }

    public float getOrbCenterYForTesting() {
        return getOrbCenterY();
    }

    public float getPillCenterXForTesting(int index) {
        layoutPillRects(getWidth());
        if (index < 0 || index >= pillRects.size()) {
            return getOrbCenterX();
        }
        return pillRects.get(index).centerX();
    }

    public float getPillCenterYForTesting() {
        layoutPillRects(getWidth());
        if (!pillRects.isEmpty()) {
            return pillRects.get(0).centerY();
        }
        return dp(24f);
    }

    // ---- Lifecycle & Measurement ----

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refreshTheme();
    }

    @Override
    protected void onDetachedFromWindow() {
        mainHandler.removeCallbacks(longPressRunnable);
        touchActive = false;
        pressed = false;
        movedTooFar = false;
        pickerOpen = false;
        pickerHasInteracted = false;
        hoveredIndex = -1;
        lastFrameNanos = 0L;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredWidth = Math.round(dp(320f));
        int desiredHeight = Math.round(dp(pickerOpen ? EXPANDED_HEIGHT_DP : COMPACT_HEIGHT_DP));
        int measuredW = resolveSize(desiredWidth, widthMeasureSpec);
        int measuredH = resolveSize(desiredHeight, heightMeasureSpec);
        setMeasuredDimension(measuredW, measuredH);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutPillRects(w);
        cachedSweepGradient = null;
    }

    // ---- Touch Gesture State Machine ----

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event == null) {
            return false;
        }
        int action = event.getActionMasked();
        float x = event.getX();
        float y = event.getY();

        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                float cx = getOrbCenterX();
                float cy = getOrbCenterY();
                float dx = x - cx;
                float dy = y - cy;
                float hitRadius = dp(ORB_HIT_RADIUS_DP);
                if (dx * dx + dy * dy > hitRadius * hitRadius) {
                    return false;
                }
                downX = x;
                downY = y;
                downTimeMs = event.getEventTime();
                touchActive = true;
                pressed = true;
                movedTooFar = false;
                pickerHasInteracted = false;
                mainHandler.removeCallbacks(longPressRunnable);
                mainHandler.postDelayed(longPressRunnable, LONG_PRESS_DELAY_MS);
                invalidate();
                return true;
            }

            case MotionEvent.ACTION_MOVE: {
                if (!touchActive) {
                    return false;
                }
                if (!pickerOpen) {
                    double dist = Math.hypot(x - downX, y - downY);
                    if (dist > touchSlop) {
                        movedTooFar = true;
                        pressed = false;
                        mainHandler.removeCallbacks(longPressRunnable);
                        invalidate();
                    }
                    return true;
                }
                // Picker is open: ignore slight sub-core thumb jitter until finger leaves orb center,
                // then track generous horizontal pill hit zones and allow returning to orb core to cancel.
                float cx = getOrbCenterX();
                float cy = getOrbCenterY();
                float coreR = dp(ORB_CORE_RADIUS_DP);
                if (!pickerHasInteracted) {
                    double distFromCore = Math.hypot(x - cx, y - cy);
                    if (distFromCore <= coreR * 0.65f) {
                        return true;
                    }
                    pickerHasInteracted = true;
                }
                int nextHovered = resolveHoveredPillIndex(x, y);
                if (nextHovered != hoveredIndex) {
                    hoveredIndex = nextHovered;
                    if (nextHovered >= 0) {
                        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    }
                    invalidate();
                }
                return true;
            }

            case MotionEvent.ACTION_UP: {
                mainHandler.removeCallbacks(longPressRunnable);
                boolean wasPickerOpen = pickerOpen;
                int selectedIdx = hoveredIndex;
                boolean wasTap = touchActive && !movedTooFar;

                touchActive = false;
                pressed = false;
                movedTooFar = false;
                pickerHasInteracted = false;

                if (wasPickerOpen) {
                    pickerOpen = false;
                    hoveredIndex = -1;
                    requestLayout();
                    invalidate();
                    Listener current = listener;
                    if (current != null) {
                        current.onLanguagePickerVisibilityChanged(false);
                    }
                    if (selectedIdx >= 0 && selectedIdx < options.size()) {
                        performConfirmHaptic();
                        if (current != null) {
                            current.onSelectLanguage(options.get(selectedIdx));
                        }
                    }
                } else if (wasTap) {
                    invalidate();
                    performConfirmHaptic();
                    Listener current = listener;
                    if (current != null) {
                        current.onToggleDictation();
                    }
                } else {
                    invalidate();
                }
                return true;
            }

            case MotionEvent.ACTION_CANCEL: {
                mainHandler.removeCallbacks(longPressRunnable);
                boolean wasPickerOpen = pickerOpen;
                touchActive = false;
                pressed = false;
                movedTooFar = false;
                pickerOpen = false;
                pickerHasInteracted = false;
                hoveredIndex = -1;
                if (wasPickerOpen) {
                    requestLayout();
                    Listener current = listener;
                    if (current != null) {
                        current.onLanguagePickerVisibilityChanged(false);
                    }
                }
                invalidate();
                return true;
            }

            default:
                return touchActive;
        }
    }

    private int findDefaultHighlightIndex() {
        if (options.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).active) {
                return i;
            }
        }
        return 0;
    }

    private int resolveHoveredPillIndex(float x, float y) {
        int count = options.size();
        if (count == 0) {
            return -1;
        }
        int viewW = getWidth();
        int viewH = getHeight();
        if (x < -dp(28f) || x > viewW + dp(28f) || y < -dp(72f) || y > viewH + dp(36f)) {
            return -1;
        }
        float cx = getOrbCenterX();
        float cy = getOrbCenterY();
        float coreR = dp(ORB_CORE_RADIUS_DP);
        float dx = x - cx;
        float dy = y - cy;
        // Sliding back over the bottom orb core (or well below orb center) cancels selection.
        if (y >= cy - coreR * 0.25f && (dx * dx + dy * dy) <= (coreR * 1.05f) * (coreR * 1.05f)) {
            return -1;
        }
        if (y > cy + coreR * 0.55f) {
            return -1;
        }

        layoutPillRects(viewW);
        if (pillRects.size() != count) {
            return -1;
        }
        float edgeSlack = dp(24f);
        for (int i = 0; i < count; i++) {
            float leftBound = (i == 0)
                    ? (pillRects.get(0).left - edgeSlack)
                    : 0.5f * (pillRects.get(i - 1).right + pillRects.get(i).left);
            float rightBound = (i == count - 1)
                    ? (pillRects.get(count - 1).right + edgeSlack)
                    : 0.5f * (pillRects.get(i).right + pillRects.get(i + 1).left);
            if (x >= leftBound && x <= rightBound) {
                return i;
            }
        }
        return -1;
    }

    private void layoutPillRects(int width) {
        int count = options.size();
        while (pillRects.size() < count) {
            pillRects.add(new RectF());
        }
        while (pillRects.size() > count) {
            pillRects.remove(pillRects.size() - 1);
        }
        if (count == 0) {
            return;
        }
        float effectiveW = width > 0 ? width : dp(320f);
        float sidePadding = dp(12f);
        float gap = dp(6f);
        float pillHeight = dp(32f);
        float stripTop = dp(8f);
        float available = Math.max(dp(120f), effectiveW - 2f * sidePadding);

        float totalNatural = 0f;
        float[] widths = new float[count];
        for (int i = 0; i < count; i++) {
            String label = options.get(i).badge;
            float textW = pickerTextPaint.measureText(label);
            float w = Math.max(dp(56f), Math.min(dp(104f), textW + dp(22f)));
            widths[i] = w;
            totalNatural += w;
        }
        totalNatural += gap * Math.max(0, count - 1);

        float scale = totalNatural > available ? (available / totalNatural) : 1f;
        float totalFinal = totalNatural * scale;
        float cursorX = 0.5f * (effectiveW - totalFinal);
        float scaledGap = gap * scale;

        for (int i = 0; i < count; i++) {
            float w = widths[i] * scale;
            pillRects.get(i).set(cursorX, stripTop, cursorX + w, stripTop + pillHeight);
            cursorX += w + scaledGap;
        }
    }

    // ---- Rendering & Animation ----

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (canvas == null) {
            return;
        }
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        boolean reduceMotion = isReduceMotionCached();
        if (orbState != STATE_IDLE) {
            stepAnimation(reduceMotion);
        }

        float cx = getOrbCenterX();
        float cy = getOrbCenterY();
        float baseR = Math.min(dp(ORB_CORE_RADIUS_DP), Math.min(w, h) * 0.36f);

        // 1. State-specific circular outer layers
        if (orbState == STATE_LISTENING) {
            drawListeningLayers(canvas, cx, cy, baseR, reduceMotion);
        } else if (orbState == STATE_PROCESSING) {
            drawProcessingArc(canvas, cx, cy, baseR, reduceMotion);
        } else {
            drawIdleHalo(canvas, cx, cy, baseR);
        }

        // 2. Elevated circular core with breathing + press scale
        float breatheScale = (orbState == STATE_LISTENING && !reduceMotion)
                ? (1.0f + 0.09f * smoothedLevel)
                : 1.0f;
        float pressScale = pressed ? 0.94f : 1.0f;
        float coreR = baseR * breatheScale * pressScale;
        drawCore(canvas, cx, cy, coreR);

        // 3. Crisp vector center glyph (mic / stop / processing dots)
        drawCenterGlyph(canvas, cx, cy, coreR, reduceMotion);

        // 4. Compact bottom language pill badge (hidden while expanded picker covers selection)
        if (!pickerOpen) {
            drawBottomBadge(canvas, cx, cy + baseR * 0.92f);
        } else {
            drawLanguagePickerStrip(canvas, w);
        }

        // 5. Schedule next frame ONLY while actively listening/processing & motion enabled
        if ((orbState == STATE_LISTENING || orbState == STATE_PROCESSING) && !reduceMotion) {
            postInvalidateOnAnimation();
        }
    }

    private void stepAnimation(boolean reduceMotion) {
        if (reduceMotion) {
            smoothedLevel = orbState == STATE_LISTENING ? targetLevel : 0f;
            lastFrameNanos = 0L;
            return;
        }
        long nowNanos = SystemClock.elapsedRealtimeNanos();
        float dt;
        if (lastFrameNanos == 0L) {
            dt = 1f / 60f;
        } else {
            dt = (nowNanos - lastFrameNanos) * 1e-9f;
            if (dt < 1f / 120f || dt > 0.05f) {
                dt = 1f / 60f;
            }
        }
        lastFrameNanos = nowNanos;

        if (orbState == STATE_LISTENING) {
            float rate = targetLevel > smoothedLevel ? ENVELOPE_ATTACK : ENVELOPE_DECAY;
            float alpha = 1f - (float) Math.pow(1f - rate, dt * 60f);
            smoothedLevel += (targetLevel - smoothedLevel) * alpha;
            if (smoothedLevel < 0.001f && targetLevel <= 0.001f) {
                smoothedLevel = 0f;
            }
            wavePhase += dt * (2.6f + 3.8f * smoothedLevel);
            if (wavePhase > (float) (Math.PI * 200.0)) {
                wavePhase -= (float) (Math.PI * 200.0);
            }
        } else if (orbState == STATE_PROCESSING) {
            smoothedLevel *= (1f - 0.12f * dt * 60f);
            processingAngle = (processingAngle + dt * 260f) % 360f;
        }
    }

    private void drawIdleHalo(Canvas canvas, float cx, float cy, float baseR) {
        auraPaint.setColor(withAlpha(idleCoreColor, darkMode ? 28 : 22));
        canvas.drawCircle(cx, cy, baseR * 1.18f, auraPaint);
    }

    private void drawListeningLayers(
            Canvas canvas, float cx, float cy, float baseR, boolean reduceMotion) {
        int accent = listeningColor;
        if (reduceMotion) {
            // Static subtle concentric rings with zero oscillation/spin
            auraPaint.setColor(withAlpha(accent, 34));
            canvas.drawCircle(cx, cy, baseR * 1.32f, auraPaint);
            rimPaint.setColor(withAlpha(accent, 140));
            canvas.drawCircle(cx, cy, baseR * 1.18f, rimPaint);
            return;
        }

        float intensity = Math.max(0.08f, smoothedLevel);

        // Layer 1: Outer soft pulsing radial aura
        float outerAuraR = baseR * (1.36f + 0.36f * intensity);
        int outerAlpha = Math.round(24f + 42f * intensity);
        auraPaint.setColor(withAlpha(accent, outerAlpha));
        canvas.drawCircle(cx, cy, outerAuraR, auraPaint);

        float innerAuraR = baseR * (1.18f + 0.18f * intensity);
        int innerAlpha = Math.round(38f + 56f * intensity);
        auraPaint.setColor(withAlpha(accent, innerAlpha));
        canvas.drawCircle(cx, cy, innerAuraR, auraPaint);

        // Layer 2: 24-bar circular radial spectrum wave around the orb perimeter
        float innerBarR = baseR * 1.14f;
        float minBarLen = dp(3.0f);
        float maxExtraLen = dp(13.0f);
        for (int i = 0; i < RADIAL_BAR_COUNT; i++) {
            float angle = (float) (i * (2.0 * Math.PI / RADIAL_BAR_COUNT));
            float h1 = (float) Math.sin(angle * 3.0f + wavePhase);
            float h2 = (float) Math.cos(angle * 2.0f - wavePhase * 0.72f);
            float harmonic = 0.48f + 0.52f * (0.5f + 0.5f * (h1 * 0.65f + h2 * 0.35f));
            float barLen = minBarLen + maxExtraLen * intensity * harmonic;

            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            float x0 = cx + cos * innerBarR;
            float y0 = cy + sin * innerBarR;
            float x1 = cx + cos * (innerBarR + barLen);
            float y1 = cy + sin * (innerBarR + barLen);

            int barAlpha = Math.round(115f + 135f * Math.min(1f, intensity * harmonic + 0.15f));
            barPaint.setColor(withAlpha(accent, barAlpha));
            canvas.drawLine(x0, y0, x1, y1, barPaint);
        }
    }

    private void drawProcessingArc(
            Canvas canvas, float cx, float cy, float baseR, boolean reduceMotion) {
        float ringR = baseR * 1.24f;
        arcRect.set(cx - ringR, cy - ringR, cx + ringR, cy + ringR);

        if (reduceMotion) {
            processingArcPaint.setShader(null);
            processingArcPaint.setColor(withAlpha(processingColor, 175));
            canvas.drawCircle(cx, cy, ringR, processingArcPaint);
            return;
        }

        if (cachedSweepGradient == null
                || cachedSweepColor != processingColor
                || cachedSweepCx != cx
                || cachedSweepCy != cy) {
            int[] colors = new int[] {
                    withAlpha(processingColor, 16),
                    withAlpha(processingColor, 130),
                    withAlpha(processingColor, 255),
                    withAlpha(processingColor, 16)
            };
            float[] stops = new float[] { 0.0f, 0.45f, 0.78f, 1.0f };
            cachedSweepGradient = new SweepGradient(cx, cy, colors, stops);
            cachedSweepColor = processingColor;
            cachedSweepCx = cx;
            cachedSweepCy = cy;
        }
        sweepMatrix.setRotate(processingAngle, cx, cy);
        cachedSweepGradient.setLocalMatrix(sweepMatrix);
        processingArcPaint.setShader(cachedSweepGradient);
        canvas.drawArc(arcRect, processingAngle, 245f, false, processingArcPaint);
        processingArcPaint.setShader(null);
    }

    private void drawCore(Canvas canvas, float cx, float cy, float coreR) {
        int coreColor = orbState == STATE_PROCESSING ? processingColor : idleCoreColor;

        // Subtle elevation shadow ring
        auraPaint.setColor(darkMode ? 0x55000000 : 0x26000000);
        canvas.drawCircle(cx, cy + dp(2.0f), coreR * 1.02f, auraPaint);

        corePaint.setColor(coreColor);
        canvas.drawCircle(cx, cy, coreR, corePaint);

        // Specular outer rim for crisp separation on dark/AMOLED & light backgrounds
        rimPaint.setColor(darkMode ? 0x3DFFFFFF : 0x28FFFFFF);
        canvas.drawCircle(cx, cy, coreR - dp(0.6f), rimPaint);
    }

    private void drawCenterGlyph(
            Canvas canvas, float cx, float cy, float coreR, boolean reduceMotion) {
        int coreColor = orbState == STATE_PROCESSING ? processingColor : idleCoreColor;
        int glyphColor = isLightColor(coreColor) ? 0xFF111318 : Color.WHITE;
        glyphPaint.setColor(glyphColor);
        glyphStrokePaint.setColor(glyphColor);

        if (orbState == STATE_LISTENING) {
            // Crisp stop square + faint active ring
            float half = coreR * 0.27f;
            float corner = coreR * 0.11f;
            tempRect.set(cx - half, cy - half, cx + half, cy + half);
            canvas.drawRoundRect(tempRect, corner, corner, glyphPaint);
            glyphStrokePaint.setStrokeWidth(dp(1.6f));
            glyphStrokePaint.setColor(withAlpha(glyphColor, 90));
            canvas.drawCircle(cx, cy, coreR * 0.62f, glyphStrokePaint);
            return;
        }

        if (orbState == STATE_PROCESSING) {
            float dotR = coreR * 0.095f;
            float spacing = coreR * 0.28f;
            for (int i = -1; i <= 1; i++) {
                float dx = i * spacing;
                float bounce = reduceMotion
                        ? 0f
                        : (float) Math.sin(Math.toRadians(processingAngle * 1.6f - i * 65f))
                                * coreR * 0.08f;
                canvas.drawCircle(cx + dx, cy + bounce, dotR, glyphPaint);
            }
            return;
        }

        // STATE_IDLE: Crisp vector microphone glyph (zero bitmap dependencies)
        float s = coreR / 28f;
        float capHalfW = 4.5f * s;
        float capTop = cy - 11.0f * s;
        float capBottom = cy + 2.5f * s;
        tempRect.set(cx - capHalfW, capTop, cx + capHalfW, capBottom);
        canvas.drawRoundRect(tempRect, capHalfW, capHalfW, glyphPaint);

        // U-shaped cradle arc
        glyphStrokePaint.setStrokeWidth(2.1f * s);
        float cradleR = 8.4f * s;
        tempRect.set(cx - cradleR, cy - 8.2f * s, cx + cradleR, cy + 6.4f * s);
        micPath.reset();
        micPath.addArc(tempRect, 12f, 156f);
        canvas.drawPath(micPath, glyphStrokePaint);

        // Stem + base foot
        float stemTop = cy + 6.4f * s;
        float stemBottom = cy + 11.0f * s;
        canvas.drawLine(cx, stemTop, cx, stemBottom, glyphStrokePaint);
        canvas.drawLine(cx - 4.4f * s, stemBottom, cx + 4.4f * s, stemBottom, glyphStrokePaint);
    }

    private void drawBottomBadge(Canvas canvas, float cx, float cy) {
        String label = (activeBadge == null || activeBadge.isEmpty()) ? "EN" : activeBadge;
        float textW = badgeTextPaint.measureText(label);
        float pillW = Math.max(dp(36f), textW + dp(14f));
        float pillH = dp(18f);
        float halfW = pillW * 0.5f;
        float halfH = pillH * 0.5f;

        tempRect.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH);

        int bg = amoledMode ? 0xFF14161A : (darkMode ? 0xFF282B30 : 0xFFFFFFFF);
        int border = darkMode ? 0x38FFFFFF : 0x24000000;
        int fg = darkMode ? 0xFFF1F3F4 : 0xFF1F2329;

        badgeBgPaint.setColor(bg);
        badgeBorderPaint.setColor(border);
        badgeTextPaint.setColor(fg);

        canvas.drawRoundRect(tempRect, halfH, halfH, badgeBgPaint);
        canvas.drawRoundRect(tempRect, halfH, halfH, badgeBorderPaint);

        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        float textBaseline = cy - 0.5f * (fm.ascent + fm.descent);
        canvas.drawText(label, cx, textBaseline, badgeTextPaint);
    }

    private void drawLanguagePickerStrip(Canvas canvas, int width) {
        layoutPillRects(width);
        int count = options.size();

        int trayColor = amoledMode ? 0xEE121418 : (darkMode ? 0xEE22252A : 0xF2FFFFFF);
        int trayBorder = darkMode ? 0x30FFFFFF : 0x1F000000;

        if (count == 0) {
            float pillW = dp(92f);
            float pillH = dp(32f);
            float cx = width * 0.5f;
            float top = dp(8f);
            tempRect.set(cx - pillW * 0.5f, top, cx + pillW * 0.5f, top + pillH);
            pickerTrayPaint.setColor(trayColor);
            badgeBorderPaint.setColor(trayBorder);
            canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, pickerTrayPaint);
            canvas.drawRoundRect(tempRect, pillH * 0.5f, pillH * 0.5f, badgeBorderPaint);
            pickerTextPaint.setColor(darkMode ? 0xFFE8EAED : 0xFF202124);
            Paint.FontMetrics fm = pickerTextPaint.getFontMetrics();
            canvas.drawText(
                    activeBadge,
                    cx,
                    tempRect.centerY() - 0.5f * (fm.ascent + fm.descent),
                    pickerTextPaint);
            return;
        }

        // Frosted background tray behind the language pills
        float trayPadX = dp(6f);
        float trayPadY = dp(4f);
        float trayLeft = pillRects.get(0).left - trayPadX;
        float trayRight = pillRects.get(count - 1).right + trayPadX;
        float trayTop = pillRects.get(0).top - trayPadY;
        float trayBottom = pillRects.get(0).bottom + trayPadY;
        tempRect.set(trayLeft, trayTop, trayRight, trayBottom);
        float trayRadius = (trayBottom - trayTop) * 0.5f;
        pickerTrayPaint.setColor(trayColor);
        badgeBorderPaint.setColor(trayBorder);
        canvas.drawRoundRect(tempRect, trayRadius, trayRadius, pickerTrayPaint);
        canvas.drawRoundRect(tempRect, trayRadius, trayRadius, badgeBorderPaint);

        int highlightFill = listeningColor;
        int highlightText = isLightColor(highlightFill) ? 0xFF111318 : Color.WHITE;
        int normalFill = darkMode ? 0xFF2F333A : 0xFFE8ECF2;
        int normalText = darkMode ? 0xFFE8EAED : 0xFF202124;

        Paint.FontMetrics fm = pickerTextPaint.getFontMetrics();
        for (int i = 0; i < count; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = options.get(i);
            RectF r = pillRects.get(i);
            boolean hovered = (i == hoveredIndex);
            float expand = hovered ? dp(1.5f) : 0f;
            tempRect.set(r.left - expand, r.top - expand, r.right + expand, r.bottom + expand);
            float radius = tempRect.height() * 0.5f;

            pickerPillPaint.setColor(hovered ? highlightFill : normalFill);
            canvas.drawRoundRect(tempRect, radius, radius, pickerPillPaint);

            if (opt.active && !hovered) {
                badgeBorderPaint.setColor(withAlpha(highlightFill, 200));
                canvas.drawRoundRect(tempRect, radius, radius, badgeBorderPaint);
            }

            pickerTextPaint.setColor(hovered ? highlightText : normalText);
            float baseline = tempRect.centerY() - 0.5f * (fm.ascent + fm.descent);
            canvas.drawText(opt.badge, tempRect.centerX(), baseline, pickerTextPaint);
        }

        // Caption directly below the pill strip: hovered language name or "Release to cancel"
        String caption;
        if (hoveredIndex >= 0 && hoveredIndex < count) {
            caption = options.get(hoveredIndex).displayName;
            hintTextPaint.setColor(darkMode ? 0xD9E8EAED : 0xD9202124);
        } else {
            caption = "Release to cancel";
            hintTextPaint.setColor(darkMode ? 0x99E8EAED : 0x995F6368);
        }
        float captionY = trayBottom + dp(14f);
        canvas.drawText(caption, width * 0.5f, captionY, hintTextPaint);
    }

    // ---- Geometry & Utility Helpers ----

    private float getOrbCenterX() {
        return getWidth() * 0.5f;
    }

    private float getOrbCenterY() {
        int h = getHeight();
        float bottomOffset = dp(ORB_BOTTOM_OFFSET_DP);
        if (h >= bottomOffset * 1.6f) {
            return h - bottomOffset;
        }
        return h * 0.54f;
    }

    private void performConfirmHaptic() {
        int constant = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? HapticFeedbackConstants.CONFIRM
                : HapticFeedbackConstants.VIRTUAL_KEY;
        performHapticFeedback(constant);
    }

    private void refreshReduceMotionNow() {
        cachedReduceMotion = readReduceMotion(getContext());
        lastReduceMotionCheckMs = SystemClock.uptimeMillis();
    }

    private boolean isReduceMotionCached() {
        long now = SystemClock.uptimeMillis();
        if (lastReduceMotionCheckMs == Long.MIN_VALUE
                || (now - lastReduceMotionCheckMs) >= REDUCE_MOTION_CACHE_TTL_MS
                || (now - lastReduceMotionCheckMs) < 0L) {
            cachedReduceMotion = readReduceMotion(getContext());
            lastReduceMotionCheckMs = now;
        }
        return cachedReduceMotion;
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

    private static boolean isDarkMode(Context context) {
        if (context == null) {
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
                // Fall back to theme attribute lookup.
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

    private static int resolvePaletteColor(String colorValue, int themeAccent, int defaultColor) {
        if (colorValue == null || RamblerWaveformSettings.isHexDefault(colorValue)) {
            return defaultColor;
        }
        if (RamblerWaveformSettings.isThemeAuto(colorValue)) {
            return themeAccent;
        }
        Integer parsed = RamblerWaveformSettings.tryParseArgb(colorValue);
        return parsed != null ? parsed.intValue() : defaultColor;
    }

    private static int withAlpha(int argb, int alpha) {
        int clamped = Math.max(0, Math.min(255, alpha));
        return (argb & 0x00FFFFFF) | (clamped << 24);
    }

    private static boolean isLightColor(int argb) {
        int r = Color.red(argb);
        int g = Color.green(argb);
        int b = Color.blue(argb);
        double luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
        return luminance > 0.68;
    }

    private float dp(float value) {
        return value * density;
    }
}
