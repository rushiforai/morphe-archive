package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Live animated Hex waveform preview strip embedded inside settings and picker dialogs. */
final class RamblerWaveformPreviewView extends View {
    private static final String TAG = "RamblerWaveform";

    private final RamblerWaveformEngine engine = new RamblerWaveformEngine();
    private final Paint cardPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect drawBounds = new Rect();
    private final RectF cardRect = new RectF();
    private final float density;

    private RamblerWaveformSettings.SettingsSnapshot snapshot = RamblerWaveformSettings.defaultSnapshot();
    private HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;
    private long lastNanos;
    private float demoTime;
    private boolean animating;

    private final Runnable frameTicker = new Runnable() {
        @Override
        public void run() {
            if (!animating || !isEffectivelyVisible()) {
                animating = false;
                return;
            }
            invalidate();
            postOnAnimation(this);
        }
    };

    RamblerWaveformPreviewView(Context context) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1.0f, density));
        setMinimumHeight(dp(56));
    }

    void setPreviewState(RamblerWaveformSettings.SettingsSnapshot nextSnapshot, HexDotScopeSimulation.Stage stage) {
        String prevListening = snapshot.getListeningStyle();
        String prevProcessing = snapshot.getProcessingStyle();
        if (nextSnapshot != null) {
            snapshot = nextSnapshot;
        }
        if (stage != null) {
            previewStage = stage;
        }
        engine.resetForPreviewChange(prevListening, snapshot.getListeningStyle(),
                prevProcessing, snapshot.getProcessingStyle(), previewStage);
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(resolveSize(dp(300), widthMeasureSpec), resolveSize(dp(56), heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 8 && h > 8) {
            engine.configureDotScopeIfPresent(w, h, density, snapshot.getDotSpacingDp());
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateAnimationState();
    }

    @Override
    protected void onDetachedFromWindow() {
        stopAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != View.VISIBLE || !isShown()) { stopAnimation(); } else { updateAnimationState(); }
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility != View.VISIBLE || !isShown()) { stopAnimation(); } else { updateAnimationState(); }
    }

    private boolean isEffectivelyVisible() {
        return isAttachedToWindow() && getWindowVisibility() == View.VISIBLE
                && getVisibility() == View.VISIBLE && isShown();
    }

    private void stopAnimation() {
        animating = false;
        removeCallbacks(frameTicker);
    }

    private void updateAnimationState() {
        if (isEffectivelyVisible()) {
            if (!animating) {
                animating = true;
                lastNanos = SystemClock.elapsedRealtimeNanos();
                removeCallbacks(frameTicker);
                postOnAnimation(frameTicker);
            }
        } else {
            stopAnimation();
        }
    }

    boolean isAnimatingForTesting() { return animating; }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            int w = getWidth(), h = getHeight();
            if (w <= 8 || h <= 8) {
                return;
            }
            boolean isDark = RamblerWaveformPrimitives.isDarkMode(getContext());
            float cornerPx = dp(16);

            cardRect.set(0.0f, 0.0f, w, h);
            cardPaint.setColor(isDark ? 0xFF111216 : 0xFFF4F2EE);
            canvas.drawRoundRect(cardRect, cornerPx, cornerPx, cardPaint);
            borderPaint.setColor(isDark ? 0x1FFFFFFF : 0x1A0F172A);
            canvas.drawRoundRect(cardRect, cornerPx, cornerPx, borderPaint);

            long now = SystemClock.elapsedRealtimeNanos();
            float dt = lastNanos == 0L ? (1.0f / 60.0f) : Math.min(0.05f, Math.max(0.0f, (now - lastNanos) * 1e-9f));
            lastNanos = now;
            demoTime += dt;

            drawBounds.set(0, 0, w, h);
            boolean recording = previewStage == HexDotScopeSimulation.Stage.RECORDING;
            engine.drawFrame(canvas, drawBounds, density, cornerPx, 12.0f, 12.0f, 22.0f,
                    isDark, RamblerWaveformPrimitives.resolveThemeAccent(getContext()), snapshot, previewStage,
                    dt, recording ? HexDotScopeSimulation.demoLevel(demoTime) : 0.55f,
                    recording ? HexDotScopeSimulation.demoLoudness(demoTime) : -80.0f, 1.0f, false, 0.0f);
        } catch (Throwable throwable) {
            RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to draw waveform preview", throwable);
        }
    }

    static boolean usesGboardDefaultBar(RamblerWaveformSettings.SettingsSnapshot snap) {
        return snap != null && snap.isGboardDefault();
    }

    private int dp(int value) { return Math.round(value * density); }
}
