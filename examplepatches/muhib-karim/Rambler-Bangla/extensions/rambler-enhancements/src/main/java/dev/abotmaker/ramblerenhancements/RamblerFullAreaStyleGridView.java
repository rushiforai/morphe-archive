package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

/** 3x5 live-animated Full-Area Studio gallery (LED Matrix, Luminous Plasma, 3D Particle Sphere). */
public final class RamblerFullAreaStyleGridView extends RamblerWaveformPrimitives.BaseStyleGridView {
    public interface OnStyleSelectedListener { void onStyleSelected(String style); }

    public static final int ROWS = 3, COLS = 5;

    private final RamblerFullAreaWaveformRenderer renderer = new RamblerFullAreaWaveformRenderer();
    private final Paint dividerPaint = RamblerWaveformPrimitives.newStrokePaint(Math.max(1f, 0.85f * density));
    private boolean isProcessing;
    private float frameDemoLevel = 0.55f;

    public RamblerFullAreaStyleGridView(Context context) {
        super(context, RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES, COLS, 9f, 14f, 38f, 0f, "Full-Area Studio animation style grid");
    }

    public void setSelectionState(String selectedStyle, String colorSpec, boolean isProcessing) {
        this.selectedStyle = selectedStyle;
        this.colorSpec = RamblerWaveformSettings.normalizeColorValue(colorSpec);
        this.isProcessing = isProcessing;
        invalidate();
    }

    @Override
    void onBeforeTilesDrawn(Canvas canvas, float startX, float startY, float tileSize) {
        dividerPaint.setColor(0x18FFFFFF);
        float gridW = COLS * tileSize + (COLS - 1) * colGapPx;
        for (int r = 0; r < ROWS - 1; r++) {
            float divY = startY + (r + 1) * tileSize + r * rowGapPx + rowGapPx * 0.5f;
            canvas.drawLine(startX, divY, startX + gridW, divY, dividerPaint);
        }
    }

    @Override float tileInsetPx(String style, float tileSize) { return RamblerWaveformSettings.isMatrixStyle(style) ? tileSize * 0.11f : tileSize * 0.06f; }

    @Override
    void drawTileContent(Canvas canvas, int idx, String style) {
        renderer.drawSquareThumbnail(canvas, innerRect, density, true, cachedAccent, style, colorSpec, demoTime, frameDemoLevel, isProcessing, cachedReduceMotion);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        if (w <= 16 || h <= 16) return;
        stepDemoClock(!cachedReduceMotion);
        frameDemoLevel = isProcessing ? 0.55f : (cachedReduceMotion ? 0.65f : HexDotScopeSimulation.demoLevel(demoTime));
        drawGridFrame(canvas, w, h);
    }
}
