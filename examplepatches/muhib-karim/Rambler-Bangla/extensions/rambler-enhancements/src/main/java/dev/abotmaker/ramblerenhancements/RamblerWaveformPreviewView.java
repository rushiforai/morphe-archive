package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

/** Live animated Hex waveform preview strip embedded inside settings and picker dialogs. */
final class RamblerWaveformPreviewView extends RamblerWaveformPrimitives.TickerView {
    private static final String TAG = "RamblerWaveform";

    private final RamblerWaveformEngine engine = new RamblerWaveformEngine();
    private final Paint cardPaint = RamblerWaveformPrimitives.newFillPaint(), borderPaint = RamblerWaveformPrimitives.newStrokePaint(Math.max(1f, density));
    private final Rect drawBounds = new Rect();
    private final RectF cardRect = new RectF();
    private RamblerWaveformSettings.SettingsSnapshot snapshot = RamblerWaveformSettings.defaultSnapshot();
    private HexDotScopeSimulation.Stage previewStage = HexDotScopeSimulation.Stage.RECORDING;

    RamblerWaveformPreviewView(Context context) {
        super(context, true, false);
        setMinimumHeight(Math.round(dp(56f)));
    }

    void setPreviewState(RamblerWaveformSettings.SettingsSnapshot next, HexDotScopeSimulation.Stage stage) {
        String prevL = snapshot.getListeningStyle(), prevP = snapshot.getProcessingStyle();
        if (next != null) snapshot = next;
        if (stage != null) previewStage = stage;
        engine.resetForPreviewChange(prevL, snapshot.getListeningStyle(), prevP, snapshot.getProcessingStyle(), previewStage);
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) { setMeasuredDimension(resolveSize(Math.round(dp(300f)), wSpec), resolveSize(Math.round(dp(56f)), hSpec)); }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 8 && h > 8) engine.configureDotScopeIfPresent(w, h, density, snapshot.getDotSpacingDp());
    }

    @Override
    protected void onDraw(Canvas canvas) {
        try {
            int w = getWidth(), h = getHeight();
            if (w <= 8 || h <= 8) return;
            float cornerPx = Math.round(16 * density);
            cardRect.set(0f, 0f, w, h);
            RamblerWaveformPrimitives.drawCard(canvas, cardRect, cornerPx, cardPaint, cachedDarkMode ? 0xFF111216 : 0xFFF4F2EE,
                    borderPaint, cachedDarkMode ? 0x1FFFFFFF : 0x1A0F172A);
            float dt = stepDemoClock(true);
            drawBounds.set(0, 0, w, h);
            boolean rec = previewStage == HexDotScopeSimulation.Stage.RECORDING;
            engine.drawFrame(canvas, drawBounds, density, cornerPx, 12f, 12f, 22f, cachedDarkMode, cachedAccent, snapshot, previewStage,
                    dt, rec ? HexDotScopeSimulation.demoLevel(demoTime) : 0.55f, rec ? HexDotScopeSimulation.demoLoudness(demoTime) : -80f, 1f, false, 0f);
        } catch (Throwable err) { RamblerWaveformPrimitives.logWarningSafely(TAG, "Failed to draw waveform preview", err); }
    }

    static boolean usesGboardDefaultBar(RamblerWaveformSettings.SettingsSnapshot snap) { return snap != null && snap.isGboardDefault(); }
}
