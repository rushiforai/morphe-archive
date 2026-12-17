package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Single lightweight custom {@link View} rendering a live animated visual tile gallery for AI Themes,
 * Classic styles, and Stock Gboard presets. Driven by one {@code postOnAnimation} loop with zero
 * per-frame heap allocations.
 */
public final class RamblerVisualStyleGridView extends View {
    private static final float TAU = RamblerWaveformPrimitives.TAU;
    private static final float PI = RamblerWaveformPrimitives.PI;
    private static final float REDUCE_MOTION_TIME = 1.35f;

    private static final int[] GLIF_COLORS = {0xFF4285F4, 0xFFEA4335, 0xFFFBBC05, 0xFF34A353};
    private static final float[] CLAWD_LEG_OFFSETS = {-2.55f, -0.95f, 0.95f, 2.55f};

    private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache =
            new RamblerWaveformPrimitives.GaussianCloudCache();
    private final Paint cardPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint cardBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tileBgPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint glowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint selectedGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint.FontMetrics labelFm = new Paint.FontMetrics();

    private final RectF cardRect = new RectF();
    private final RectF tileRect = new RectF();
    private final RectF innerRect = new RectF();
    private final RectF scratchRect = new RectF();
    private final Path wavePath = new Path();
    private final Path auxPath = new Path();
    private final Path clipPath = new Path();
    private final Matrix shaderMatrix = new Matrix();
    private final float[] baseRgb = new float[3];
    private final float[] coreRgb = new float[3];
    private final float[] hsvScratch = new float[3];

    private final String[] styles;
    private final String[] shortLabels;
    private final int columns;
    private final int rows;
    private final boolean isProcessing;
    private final float density;
    private final float touchSlop;

    private String selectedStyle;
    private String colorSpec = RamblerWaveformSettings.COLOR_HEX_DEFAULT;
    private boolean attached;
    private boolean animating;
    private boolean cachedReduceMotion;
    private int cachedAccent = 0xFF3B82F6;
    private long lastNanos;
    private float demoTime;

    private int downTileIdx = -1;
    private float downX;
    private float downY;
    private boolean tapCancelled;
    private RamblerFullAreaStyleGridView.OnStyleSelectedListener listener;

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

    public RamblerVisualStyleGridView(
            Context context, String[] styles, String[] shortLabels, int columns,
            boolean isProcessing, String contentDesc) {
        super(context);
        this.styles = styles != null ? styles.clone() : new String[0];
        this.shortLabels = shortLabels != null ? shortLabels.clone() : new String[0];
        this.columns = Math.max(1, columns);
        this.rows = Math.max(1, (this.styles.length + this.columns - 1) / this.columns);
        this.isProcessing = isProcessing;
        this.density = RamblerWaveformPrimitives.densityOrDefault(context, 2.0f);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        cardBorderPaint.setStyle(Paint.Style.STROKE);
        cardBorderPaint.setStrokeWidth(Math.max(1.0f, density));
        selectedGlowPaint.setStyle(Paint.Style.STROKE);
        selectedGlowPaint.setStrokeWidth(5.5f * density);
        selectedRingPaint.setStyle(Paint.Style.STROKE);
        selectedRingPaint.setStrokeWidth(2.4f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        float labelPx = context != null && context.getResources() != null
                ? TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 9.5f, context.getResources().getDisplayMetrics())
                : (9.5f * density);
        labelPaint.setTextSize(labelPx);
        labelPaint.getFontMetrics(labelFm);

        setClickable(true);
        setFocusable(true);
        setContentDescription(contentDesc == null ? "Animation style visual selector" : contentDesc);
        refreshThemeCache();
    }

    public void setOnStyleSelectedListener(RamblerFullAreaStyleGridView.OnStyleSelectedListener listener) {
        this.listener = listener;
    }

    public void setSelectionState(String selectedStyle, String colorSpec) {
        this.selectedStyle = selectedStyle;
        this.colorSpec = RamblerWaveformSettings.normalizeColorValue(colorSpec);
        invalidate();
    }

    String getSelectedStyle() {
        return selectedStyle;
    }

    boolean isAnimatingForTesting() {
        return animating;
    }

    private void refreshThemeCache() {
        Context ctx = getContext();
        cachedReduceMotion = RamblerWaveformPrimitives.isReduceMotion(ctx);
        cachedAccent = RamblerWaveformPrimitives.resolveThemeAccent(ctx);
    }

    private float computeTileSize(float w) {
        float outerPad = dp(12.0f);
        float colGap = dp(8.0f);
        float raw = (w - outerPad * 2.0f - colGap * (columns - 1)) / columns;
        return Math.max(dp(36.0f), raw);
    }

    private float labelBandHeight() {
        return dp(17.0f);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = resolveSize(Math.round(dp(340.0f)), widthMeasureSpec);
        float tileSize = computeTileSize(w);
        float rowPitch = tileSize + labelBandHeight();
        int desiredH = Math.round(dp(22.0f) + rows * rowPitch + (rows - 1) * dp(10.0f));
        setMeasuredDimension(w, resolveSize(desiredH, heightMeasureSpec));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        refreshThemeCache();
        updateAnimationState();
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        refreshThemeCache();
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        stopAnimation();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility != View.VISIBLE || !isShown()) {
            stopAnimation();
        } else {
            updateAnimationState();
        }
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        if (visibility != View.VISIBLE || !isShown()) {
            stopAnimation();
        } else {
            updateAnimationState();
        }
    }

    private boolean isEffectivelyVisible() {
        return attached && isAttachedToWindow() && getWindowVisibility() == View.VISIBLE
                && getVisibility() == View.VISIBLE && isShown();
    }

    private void stopAnimation() {
        animating = false;
        removeCallbacks(frameTicker);
    }

    private void updateAnimationState() {
        if (cachedReduceMotion) {
            stopAnimation();
            invalidate();
            return;
        }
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

    private float gridStartX(float w, float tileSize) {
        float gridW = columns * tileSize + (columns - 1) * dp(8.0f);
        return (w - gridW) * 0.5f;
    }

    private float gridStartY(float h, float tileSize) {
        float rowPitch = tileSize + labelBandHeight();
        float gridH = rows * rowPitch + (rows - 1) * dp(10.0f);
        return (h - gridH) * 0.5f;
    }

    int hitTestTileIndex(float x, float y) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 16 || h <= 16 || styles.length == 0) {
            return -1;
        }
        float tileSize = computeTileSize(w);
        float colGap = dp(8.0f);
        float rowGap = dp(10.0f);
        float rowPitch = tileSize + labelBandHeight();
        float startX = gridStartX(w, tileSize);
        float startY = gridStartY(h, tileSize);
        float slopPad = dp(3.0f);

        for (int idx = 0; idx < styles.length; idx++) {
            int r = idx / columns;
            int c = idx % columns;
            float left = startX + c * (tileSize + colGap);
            float top = startY + r * (rowPitch + rowGap);
            if (x >= left - slopPad && x <= left + tileSize + slopPad
                    && y >= top - slopPad && y <= top + rowPitch + slopPad) {
                return idx;
            }
        }
        return -1;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isEnabled()) {
            return false;
        }
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downTileIdx = hitTestTileIndex(event.getX(), event.getY());
                downX = event.getX();
                downY = event.getY();
                tapCancelled = downTileIdx < 0;
                return downTileIdx >= 0 || super.onTouchEvent(event);
            case MotionEvent.ACTION_MOVE:
                if (!tapCancelled) {
                    float dx = event.getX() - downX;
                    float dy = event.getY() - downY;
                    if (dx * dx + dy * dy > touchSlop * touchSlop) {
                        tapCancelled = true;
                    }
                }
                return !tapCancelled;
            case MotionEvent.ACTION_UP:
                if (!tapCancelled && downTileIdx >= 0) {
                    int upIdx = hitTestTileIndex(event.getX(), event.getY());
                    if (upIdx == downTileIdx && upIdx < styles.length) {
                        String chosen = styles[upIdx];
                        selectedStyle = chosen;
                        invalidate();
                        performClick();
                        if (listener != null) {
                            listener.onStyleSelected(chosen);
                        }
                    }
                }
                downTileIdx = -1;
                tapCancelled = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                downTileIdx = -1;
                tapCancelled = false;
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 16 || h <= 16 || styles.length == 0) {
            return;
        }

        long now = SystemClock.elapsedRealtimeNanos();
        float dt = lastNanos == 0L ? (1.0f / 60.0f) : RamblerWaveformPrimitives.stepDtSeconds(now, lastNanos, 0.05f);
        lastNanos = now;
        if (!cachedReduceMotion) {
            demoTime = RamblerWaveformPrimitives.wrapPhase(demoTime + dt, 3600.0f);
        }
        float t = cachedReduceMotion ? REDUCE_MOTION_TIME : demoTime;
        float ph = t * (isProcessing ? 2.40f : 3.20f);
        float level = isProcessing ? 0.56f
                : (cachedReduceMotion ? 0.65f : HexDotScopeSimulation.demoLevel(demoTime));

        float cardCorner = dp(20.0f);
        float cardInset = dp(1.0f);
        cardRect.set(cardInset, cardInset, w - cardInset, h - cardInset);
        cardPaint.setColor(0xFF1D1E22);
        canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardPaint);
        cardBorderPaint.setColor(0x28FFFFFF);
        canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBorderPaint);

        float tileSize = computeTileSize(w);
        float colGap = dp(8.0f);
        float rowGap = dp(10.0f);
        float rowPitch = tileSize + labelBandHeight();
        float startX = gridStartX(w, tileSize);
        float startY = gridStartY(h, tileSize);
        float tileCorner = tileSize * 0.24f;

        selectedRingPaint.setColor(0xFF3B82F6);
        selectedGlowPaint.setColor(0x403B82F6);
        tileBgPaint.setColor(0xFF282A30);

        String classicColorSpec = RamblerWaveformSettings.isBrandColor(colorSpec)
                ? RamblerWaveformSettings.COLOR_HEX_DEFAULT : colorSpec;
        float classicAlpha = HexDotScopeRenderer.resolveSlotColors(
                classicColorSpec, true, cachedAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
        int baseRgb24 = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
        int coreRgb24 = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

        for (int idx = 0; idx < styles.length; idx++) {
            int r = idx / columns;
            int c = idx % columns;
            float left = startX + c * (tileSize + colGap);
            float top = startY + r * (rowPitch + rowGap);
            tileRect.set(left, top, left + tileSize, top + tileSize);
            canvas.drawRoundRect(tileRect, tileCorner, tileCorner, tileBgPaint);

            String style = styles[idx];
            boolean isSelected = style.equals(selectedStyle);
            float inset = tileSize * 0.08f;
            innerRect.set(tileRect.left + inset, tileRect.top + inset, tileRect.right - inset, tileRect.bottom - inset);

            int save = canvas.save();
            clipPath.rewind();
            clipPath.addRoundRect(tileRect, tileCorner, tileCorner, Path.Direction.CW);
            canvas.clipPath(clipPath);
            try {
                drawTileMiniature(canvas, innerRect, style, t, ph, level, classicAlpha, baseRgb24, coreRgb24);
            } finally {
                canvas.restoreToCount(save);
            }

            if (isSelected) {
                canvas.drawRoundRect(tileRect, tileCorner, tileCorner, selectedGlowPaint);
                canvas.drawRoundRect(tileRect, tileCorner, tileCorner, selectedRingPaint);
            }

            String shortLabel = idx < shortLabels.length ? shortLabels[idx] : style;
            labelPaint.setColor(isSelected ? 0xFF93C5FD : 0xFFD1D5DB);
            labelPaint.setTypeface(isSelected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            float baselineY = tileRect.bottom + dp(3.0f) - labelFm.ascent;
            canvas.drawText(shortLabel, tileRect.centerX(), baselineY, labelPaint);
        }
    }

    private void drawTileMiniature(
            Canvas canvas, RectF box, String style, float t, float ph, float level,
            float eff, int baseRgb24, int coreRgb24) {
        float w = box.width();
        float h = box.height();
        float cx = box.centerX();
        float cy = box.centerY();
        float u = Math.max(0.8f, Math.min(w, h) / 64.0f);

        switch (style) {
            case RamblerWaveformSettings.LISTENING_PERPLEXITY_SONAR:
                drawPerplexityMini(canvas, box, cx, cy, w, h, u, t, ph);
                return;
            case RamblerWaveformSettings.LISTENING_CLAUDE_SPARK:
                drawClaudeMini(canvas, box, cx, cy, w, h, u, t, ph, level);
                return;
            case RamblerWaveformSettings.LISTENING_GEMINI_STARLIGHT:
                drawGeminiMini(canvas, box, cx, cy, w, h, u, t);
                return;
            case RamblerWaveformSettings.LISTENING_SIRI_AURA:
                drawSiriMini(canvas, cx, cy, w, h, t);
                return;
            case RamblerWaveformSettings.LISTENING_LIQUID_GLASS:
                drawLiquidGlassMini(canvas, box, cx, cy, w, h, u, t, ph);
                return;
            case RamblerWaveformSettings.LISTENING_STOCK:
                drawStockMini(canvas, cx, cy, w, h, level, false);
                return;
            case RamblerWaveformSettings.LISTENING_STOCK_GRADIENT:
                drawStockMini(canvas, cx, cy, w, h, level, true);
                return;
            case RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE:
            case RamblerWaveformSettings.PROCESSING_FLOW:
                drawDotScopeMini(canvas, box, w, h, t, ph, level, eff, baseRgb24, coreRgb24, false);
                return;
            case RamblerWaveformSettings.LISTENING_HEX_ANDROID_WAVE:
                drawDotWaveMini(canvas, box, w, h, ph, level, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.PROCESSING_PULSE:
                drawPulseMatrixMini(canvas, cx, cy, w, h, ph, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.PROCESSING_SWEEP:
                drawDotScopeMini(canvas, box, w, h, t, ph, level, eff, baseRgb24, coreRgb24, true);
                return;
            case RamblerWaveformSettings.LISTENING_LIQUID_RIBBON:
            case RamblerWaveformSettings.PROCESSING_THINKING_WAVE:
                drawRibbonMini(canvas, box, cy, w, h, u, ph, level, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.LISTENING_SPECTRUM_BARS:
            case RamblerWaveformSettings.PROCESSING_HARMONIC_RIPPLE:
                drawSpectrumBarsMini(canvas, box, cy, w, h, ph, level, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.LISTENING_AURORA_WAVE:
                drawAuroraMini(canvas, box, cy, w, h, u, ph, level, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.LISTENING_VOICE_FILAMENT:
                drawFilamentMini(canvas, box, cy, w, h, u, ph, level, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.LISTENING_PARTICLE_STREAM:
                drawParticleStreamMini(canvas, box, cx, cy, w, h, t, level, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.PROCESSING_COMET_ORBIT:
                drawCometOrbitMini(canvas, cx, cy, w, h, u, t, eff, baseRgb24, coreRgb24);
                return;
            case RamblerWaveformSettings.PROCESSING_PRISM_SHIMMER:
                drawPrismMini(canvas, cx, cy, w, h, u, t, eff, baseRgb24, coreRgb24);
                return;
            default:
                drawDotScopeMini(canvas, box, w, h, t, ph, level, eff, baseRgb24, coreRgb24, false);
        }
    }

    private void drawPerplexityMini(
            Canvas canvas, RectF box, float cx, float cy, float w, float h, float u, float t, float ph) {
        int deep = RamblerAiBrandWaveformRenderer.PERPLEXITY_DEEP_ARGB & 0xFFFFFF;
        int cyan = RamblerAiBrandWaveformRenderer.PERPLEXITY_CYAN_ARGB & 0xFFFFFF;
        int mint = RamblerAiBrandWaveformRenderer.PERPLEXITY_MINT_ARGB & 0xFFFFFF;
        int ice = RamblerAiBrandWaveformRenderer.PERPLEXITY_ICE_ARGB & 0xFFFFFF;

        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.56f, h * 0.56f, deep, 0.55f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.42f, h * 0.34f, cyan, 0.52f);

        wavePath.rewind();
        int pts = 22;
        for (int i = 0; i < pts; i++) {
            float v = i / (float) (pts - 1);
            float x = box.left + w * 0.06f + v * w * 0.88f;
            float edge = (float) Math.sin(v * PI);
            float y = cy + (0.65f * (float) Math.sin(v * TAU * 1.4f + ph)
                    + 0.35f * (float) Math.cos(v * TAU * 2.5f - ph * 0.7f)) * h * 0.22f * edge;
            if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, cyan, 0.45f, 0.7f, 4.0f * u);
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, mint, 0.88f, 0.96f, 1.5f * u);

        float orbR = Math.min(w, h) * 0.24f;
        for (int i = 0; i < 12; i++) {
            float a = t * 1.4f + i * (TAU / 12.0f);
            float z = (float) Math.sin(a);
            float px = cx + (float) Math.cos(a) * orbR;
            float py = cy + z * orbR * 0.48f;
            float depth01 = (z + 1.0f) * 0.5f;
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, px, py,
                    (1.1f + 0.9f * depth01) * u, depth01 > 0.6f ? ice : mint, 0.42f + 0.55f * depth01, 0.98f);
        }
    }

    private void drawClaudeMini(
            Canvas canvas, RectF box, float cx, float cy, float w, float h,
            float u, float t, float ph, float level) {
        int deep = RamblerAiBrandWaveformRenderer.CLAUDE_DEEP_ARGB & 0xFFFFFF;
        int terra = RamblerAiBrandWaveformRenderer.CLAUDE_TERRA_ARGB & 0xFFFFFF;
        int amber = RamblerAiBrandWaveformRenderer.CLAUDE_AMBER_ARGB & 0xFFFFFF;
        int cream = RamblerAiBrandWaveformRenderer.CLAUDE_CREAM_ARGB & 0xFFFFFF;

        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.55f, h * 0.52f, deep, 0.58f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.36f, h * 0.36f, terra, 0.48f);

        if (isProcessing) {
            float rot = t * 1.15f;
            float rOuter = Math.min(w, h) * 0.38f;
            for (int i = 0; i < 12; i++) {
                float a = rot + i * (TAU / 12.0f);
                float flicker = 0.65f + 0.35f * (float) Math.sin(ph + i * 1.3f);
                float len = rOuter * flicker;
                float x1 = cx + (float) Math.cos(a) * len;
                float y1 = cy + (float) Math.sin(a) * len;
                RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint, cx, cy, x1, y1,
                        (i & 1) == 0 ? cream : amber, 0.85f, 0.95f, 1.8f * u);
            }
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx, cy, 4.0f * u, terra, 0.98f, 1.0f);
            return;
        }

        // Cute Mini Clawd mascot perched on terracotta wave inside square tile
        wavePath.rewind();
        for (int i = 0; i < 20; i++) {
            float v = i / 19.0f;
            float x = box.left + w * 0.08f + v * w * 0.84f;
            float y = cy + h * 0.08f + (float) Math.sin(v * TAU * 1.8f + ph) * h * 0.14f * (float) Math.sin(v * PI);
            if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, cream, 0.72f, 0.9f, 1.6f * u);

        float unit = Math.min(w, h) * 0.048f;
        float bobY = cy - unit * (0.4f + 1.1f * level);
        scratchRect.set(cx - unit * 4.4f, bobY - unit * 3.0f, cx + unit * 4.4f, bobY + unit * 2.0f);
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, unit * 0.9f, unit * 0.9f, terra, 0.98f, 1.0f);
        // Ears
        scratchRect.set(cx - unit * 5.6f, bobY - unit * 1.4f, cx - unit * 4.0f, bobY + unit * 0.6f);
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, unit * 0.4f, unit * 0.4f, terra, 0.98f, 1.0f);
        scratchRect.set(cx + unit * 4.0f, bobY - unit * 1.4f, cx + unit * 5.6f, bobY + unit * 0.6f);
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, unit * 0.4f, unit * 0.4f, terra, 0.98f, 1.0f);
        // Legs
        for (float lx : CLAWD_LEG_OFFSETS) {
            scratchRect.set(cx + lx * unit - unit * 0.55f, bobY + unit * 1.8f,
                    cx + lx * unit + unit * 0.55f, bobY + unit * 3.6f);
            RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, unit * 0.3f, unit * 0.3f, terra, 0.98f, 1.0f);
        }
        // Dark eyes
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx - unit * 1.8f, bobY - unit * 0.7f, unit * 0.72f, 0x1F100A, 0.95f, 1.0f);
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, cx + unit * 1.8f, bobY - unit * 0.7f, unit * 0.72f, 0x1F100A, 0.95f, 1.0f);
    }

    private void drawGeminiMini(
            Canvas canvas, RectF box, float cx, float cy, float w, float h, float u, float t) {
        int blue = RamblerAiBrandWaveformRenderer.GEMINI_BLUE & 0xFFFFFF;
        int indigo = RamblerAiBrandWaveformRenderer.GEMINI_INDIGO & 0xFFFFFF;
        int violet = RamblerAiBrandWaveformRenderer.GEMINI_VIOLET & 0xFFFFFF;
        int cyan = RamblerAiBrandWaveformRenderer.GEMINI_CYAN & 0xFFFFFF;

        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                cx - w * 0.14f, cy + h * 0.08f, w * 0.48f, h * 0.48f, blue, 0.58f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                cx + w * 0.14f, cy - h * 0.08f, w * 0.44f, h * 0.44f, violet, 0.56f);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                cx, cy, w * 0.32f, h * 0.32f, cyan, 0.44f);

        float r = Math.min(w, h) * (0.28f + 0.05f * (float) Math.sin(t * 2.4f));
        float rot = t * 0.85f;
        auxPath.rewind();
        for (int i = 0; i < 8; i++) {
            float a = rot + i * (PI * 0.25f);
            float rad = (i & 1) == 0 ? r : (r * 0.28f);
            float px = cx + (float) Math.cos(a) * rad;
            float py = cy + (float) Math.sin(a) * rad;
            if (i == 0) auxPath.moveTo(px, py); else auxPath.lineTo(px, py);
        }
        auxPath.close();
        fillPaint.setColor(0xE8F2F7FF);
        canvas.drawPath(auxPath, fillPaint);
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, auxPath, indigo, 0.65f, 0.9f, 1.4f * u);
    }

    private void drawSiriMini(Canvas canvas, float cx, float cy, float w, float h, float t) {
        int peri = RamblerAiBrandWaveformRenderer.SIRI_PERIWINKLE_ARGB & 0xFFFFFF;
        int ame = RamblerAiBrandWaveformRenderer.SIRI_AMETHYST_ARGB & 0xFFFFFF;
        int rose = RamblerAiBrandWaveformRenderer.SIRI_ROSE_ARGB & 0xFFFFFF;
        int apr = RamblerAiBrandWaveformRenderer.SIRI_APRICOT_ARGB & 0xFFFFFF;
        int pearl = RamblerAiBrandWaveformRenderer.SIRI_PEARL_ARGB & 0xFFFFFF;

        float orbit = Math.min(w, h) * 0.16f;
        int[] cols = {peri, ame, rose, apr};
        for (int i = 0; i < 4; i++) {
            float a = t * 1.15f + i * (TAU * 0.25f);
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                    cx + (float) Math.cos(a) * orbit, cy + (float) Math.sin(a) * orbit,
                    w * 0.36f, h * 0.36f, cols[i], 0.56f);
        }
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.24f, h * 0.24f, pearl, 0.68f);
    }

    private void drawLiquidGlassMini(
            Canvas canvas, RectF box, float cx, float cy, float w, float h, float u, float t, float ph) {
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.52f, h * 0.42f, 0x94A3B8, 0.36f);
        scratchRect.set(box.left + w * 0.08f, cy - h * 0.22f, box.right - w * 0.08f, cy + h * 0.22f);
        float rx = scratchRect.height() * 0.5f;
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, rx, rx, 0xE2E8F0, 0.28f, 0.45f);
        strokePaint.setColor(0x9AE2E8F0);
        strokePaint.setStrokeWidth(1.3f * u);
        canvas.drawRoundRect(scratchRect, rx, rx, strokePaint);

        float specX = box.left + w * (0.20f + 0.60f * RamblerWaveformPrimitives.positiveMod(t * 0.45f, 1.0f));
        RamblerWaveformPrimitives.drawStrokeLine(canvas, strokePaint, specX - w * 0.08f, scratchRect.bottom,
                specX + w * 0.08f, scratchRect.top, 0xF8FAFC, 0.72f, 0.9f, 2.2f * u);

        wavePath.rewind();
        for (int i = 0; i < 16; i++) {
            float v = i / 15.0f;
            float x = box.left + w * 0.14f + v * w * 0.72f;
            float y = cy + (float) Math.sin(v * TAU * 1.6f - ph) * h * 0.10f * (float) Math.sin(v * PI);
            if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, 0xF8FAFC, 0.85f, 0.95f, 1.3f * u);
    }

    private void drawStockMini(Canvas canvas, float cx, float cy, float w, float h, float level, boolean gradient) {
        float barH = h * (0.14f + 0.08f * level);
        float totalW = w * (0.72f + 0.14f * level);
        float left = cx - totalW * 0.5f;
        if (!gradient) {
            scratchRect.set(left, cy - barH * 0.5f, left + totalW, cy + barH * 0.5f);
            RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, barH * 0.5f, barH * 0.5f,
                    0x4285F4, 0.92f, 1.0f);
            return;
        }
        float segW = totalW / 4.0f;
        for (int i = 0; i < 4; i++) {
            float l = left + i * segW;
            scratchRect.set(l, cy - barH * 0.5f, l + segW + (i < 3 ? 1.5f : 0.0f), cy + barH * 0.5f);
            RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, barH * 0.45f, barH * 0.45f,
                    GLIF_COLORS[i], 0.94f, 1.0f);
        }
    }

    private void drawDotScopeMini(
            Canvas canvas, RectF box, float w, float h, float t, float ph, float level,
            float eff, int baseRgb24, int coreRgb24, boolean sweepMode) {
        int cols = 9;
        int rows = 5;
        float dotMax = Math.min(w, h) * 0.056f;
        float sweepU = RamblerWaveformPrimitives.positiveMod(t * 0.55f, 1.0f);
        for (int c = 0; c < cols; c++) {
            float u = (c + 0.5f) / cols;
            float x = box.left + w * 0.08f + u * w * 0.84f;
            float yA = sweepMode ? 0.5f : (0.5f + 0.28f * (0.5f + 0.5f * level) * (float) Math.sin(u * TAU * 1.4f - ph));
            float yB = sweepMode ? 0.5f : (0.5f - 0.28f * (0.5f + 0.5f * level) * (float) Math.sin(u * TAU * 1.4f - ph * 0.9f + 0.7f));
            for (int r = 0; r < rows; r++) {
                float v = (r + 0.5f) / rows;
                float y = box.top + h * 0.16f + v * h * 0.68f;
                float energy;
                if (sweepMode) {
                    float beam = (float) Math.exp(-Math.pow((u - sweepU) * 4.5f, 2.0));
                    energy = r == 2 ? (0.35f + 0.65f * beam) : (0.12f * beam);
                } else {
                    float d = Math.min(Math.abs(v - yA), Math.abs(v - yB));
                    energy = RamblerWaveformPrimitives.clamp(1.0f - d * 3.6f, 0.10f, 1.0f);
                }
                int col = energy > 0.65f ? coreRgb24 : baseRgb24;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, y,
                        dotMax * (0.45f + 0.65f * energy), col, energy * eff, 0.98f);
            }
        }
    }

    private void drawDotWaveMini(
            Canvas canvas, RectF box, float w, float h, float ph, float level,
            float eff, int baseRgb24, int coreRgb24) {
        int cols = 9;
        int rows = 7;
        float dotR = Math.min(w, h) * 0.046f;
        for (int c = 0; c < cols; c++) {
            float u = (c + 0.5f) / cols;
            float x = box.left + w * 0.08f + u * w * 0.84f;
            float wave = (0.35f + 0.65f * level) * (0.55f + 0.45f * (float) Math.sin(u * TAU * 1.3f - ph));
            for (int r = 0; r < rows; r++) {
                float v = (r + 0.5f) / rows;
                float dist = Math.abs(v - 0.5f) * 2.0f;
                float energy = RamblerWaveformPrimitives.clamp((wave - dist + 0.25f) * 1.8f, 0.12f, 1.0f);
                float y = box.top + h * 0.14f + v * h * 0.72f;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, y, dotR,
                        energy > 0.7f ? coreRgb24 : baseRgb24, energy * eff, 0.98f);
            }
        }
    }

    private void drawPulseMatrixMini(
            Canvas canvas, float cx, float cy, float w, float h, float ph,
            float eff, int baseRgb24, int coreRgb24) {
        int n = 5;
        float span = Math.min(w, h) * 0.74f;
        float step = span / n;
        float dotR = step * 0.30f;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                float dx = (c - 2.0f) / 2.0f;
                float dy = (r - 2.0f) / 2.0f;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float pulse = 0.5f + 0.5f * (float) Math.cos(dist * 5.0f - ph * 1.5f);
                float x = cx + (c - 2.0f) * step;
                float y = cy + (r - 2.0f) * step;
                RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, y,
                        dotR * (0.55f + 0.50f * pulse), pulse > 0.68f ? coreRgb24 : baseRgb24, (0.20f + 0.78f * pulse) * eff, 0.98f);
            }
        }
    }

    private void drawRibbonMini(
            Canvas canvas, RectF box, float cy, float w, float h, float u, float ph, float level,
            float eff, int baseRgb24, int coreRgb24) {
        for (int s = 0; s < 3; s++) {
            wavePath.rewind();
            float sign = s == 0 ? 1.0f : (s == 1 ? -0.85f : 0.55f);
            for (int i = 0; i < 18; i++) {
                float v = i / 17.0f;
                float x = box.left + w * 0.06f + v * w * 0.88f;
                float y = cy + sign * (float) Math.sin(v * TAU * (1.2f + 0.35f * s) + ph * (s == 1 ? -0.9f : 1.1f))
                        * h * (0.16f + 0.14f * level) * (float) Math.sin(v * PI);
                if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
            }
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath,
                    s == 0 ? coreRgb24 : baseRgb24, (s == 0 ? 0.92f : 0.52f) * eff, 0.96f, (s == 0 ? 2.1f : 1.4f) * u);
        }
    }

    private void drawSpectrumBarsMini(
            Canvas canvas, RectF box, float cy, float w, float h, float ph, float level,
            float eff, int baseRgb24, int coreRgb24) {
        int bars = 7;
        float barW = (w * 0.82f) / (bars * 1.45f);
        float pitch = (w * 0.82f) / bars;
        for (int i = 0; i < bars; i++) {
            float v = i / (float) (bars - 1);
            float centerBell = 0.55f + 0.45f * (float) Math.sin(v * PI);
            float bh = h * (0.20f + 0.48f * (0.5f + 0.5f * level) * centerBell
                    * (0.55f + 0.45f * (float) Math.sin(ph * 1.3f + i * 0.95f)));
            float bx = box.left + w * 0.09f + i * pitch + (pitch - barW) * 0.5f;
            scratchRect.set(bx, cy - bh * 0.5f, bx + barW, cy + bh * 0.5f);
            RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, barW * 0.5f, barW * 0.5f,
                    i == 3 ? coreRgb24 : baseRgb24, 0.88f * eff, 0.96f);
        }
    }

    private void drawAuroraMini(
            Canvas canvas, RectF box, float cy, float w, float h, float u, float ph, float level,
            float eff, int baseRgb24, int coreRgb24) {
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                box.centerX(), cy - h * 0.08f, w * 0.44f, h * 0.34f, baseRgb24, 0.55f * eff);
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect,
                box.centerX() + w * 0.14f, cy + h * 0.06f, w * 0.34f, h * 0.28f, coreRgb24, 0.46f * eff);
        wavePath.rewind();
        for (int i = 0; i < 18; i++) {
            float v = i / 17.0f;
            float x = box.left + w * 0.06f + v * w * 0.88f;
            float y = cy + (float) Math.sin(v * TAU * 1.5f - ph) * h * (0.14f + 0.12f * level);
            if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, coreRgb24, 0.90f * eff, 0.96f, 1.8f * u);
    }

    private void drawFilamentMini(
            Canvas canvas, RectF box, float cy, float w, float h, float u, float ph, float level,
            float eff, int baseRgb24, int coreRgb24) {
        for (int pass = 0; pass < 2; pass++) {
            wavePath.rewind();
            float lag = pass == 0 ? 0.55f : 0.0f;
            for (int i = 0; i < 20; i++) {
                float v = i / 19.0f;
                float x = box.left + w * 0.06f + v * w * 0.88f;
                float edge = (float) Math.sin(v * PI);
                float y = cy + (float) Math.sin(v * TAU * 2.2f + ph - lag) * h * (0.20f + 0.14f * level) * edge;
                if (i == 0) wavePath.moveTo(x, y); else wavePath.lineTo(x, y);
            }
            RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath,
                    pass == 0 ? baseRgb24 : coreRgb24, (pass == 0 ? 0.36f : 0.94f) * eff, 0.98f, (pass == 0 ? 3.2f : 1.3f) * u);
        }
    }

    private void drawParticleStreamMini(
            Canvas canvas, RectF box, float cx, float cy, float w, float h, float t, float level,
            float eff, int baseRgb24, int coreRgb24) {
        cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.36f, h * 0.32f, baseRgb24, 0.42f * eff);
        float minDim = Math.min(w, h);
        for (int i = 0; i < 12; i++) {
            float p = RamblerWaveformPrimitives.positiveMod(t * 0.65f + (i / 12.0f), 1.0f);
            float dir = (i & 1) == 0 ? 1.0f : -1.0f;
            float spreadY = ((i % 5) - 2.0f) * h * 0.13f * (0.4f + 0.6f * p);
            float x = cx + dir * p * w * 0.42f;
            float y = cy + spreadY * (0.7f + 0.4f * level);
            float alpha = (1.0f - p) * eff;
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, x, y,
                    minDim * (0.045f - 0.02f * p), p < 0.4f ? coreRgb24 : baseRgb24, alpha, 0.96f);
        }
    }

    private void drawCometOrbitMini(
            Canvas canvas, float cx, float cy, float w, float h, float u, float t,
            float eff, int baseRgb24, int coreRgb24) {
        wavePath.rewind();
        for (int i = 0; i <= 32; i++) {
            float a = (i / 32.0f) * TAU;
            float px = cx + (float) Math.sin(a) * w * 0.38f;
            float py = cy + (float) Math.sin(a * 2.0f) * h * 0.24f;
            if (i == 0) wavePath.moveTo(px, py); else wavePath.lineTo(px, py);
        }
        RamblerWaveformPrimitives.drawStrokePath(canvas, strokePaint, wavePath, baseRgb24, 0.30f * eff, 0.5f, 1.3f * u);
        for (int k = 0; k < 3; k++) {
            float a = t * 1.9f + k * (TAU / 3.0f);
            float bx = cx + (float) Math.sin(a) * w * 0.38f;
            float by = cy + (float) Math.sin(a * 2.0f) * h * 0.24f;
            cloudCache.drawCloud(canvas, glowPaint, shaderMatrix, scratchRect, bx, by, w * 0.14f, h * 0.14f, baseRgb24, 0.48f * eff);
            RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, bx, by, 2.5f * u, coreRgb24, 0.94f * eff, 1.0f);
        }
    }

    private void drawPrismMini(
            Canvas canvas, float cx, float cy, float w, float h, float u, float t,
            float eff, int baseRgb24, int coreRgb24) {
        scratchRect.set(cx - w * 0.38f, cy - h * 0.17f, cx + w * 0.38f, cy + h * 0.17f);
        float r = scratchRect.height() * 0.5f;
        RamblerWaveformPrimitives.drawFillRoundRect(canvas, fillPaint, scratchRect, r, r, baseRgb24, 0.34f * eff, 0.52f);
        strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(0.75f * eff, 0.9f) << 24) | coreRgb24);
        strokePaint.setStrokeWidth(1.4f * u);
        canvas.drawRoundRect(scratchRect, r, r, strokePaint);

        float p = RamblerWaveformPrimitives.positiveMod(t * 0.55f, 1.0f);
        float s1 = scratchRect.left + p * scratchRect.width();
        float s2 = scratchRect.right - p * scratchRect.width();
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, s1, cy, r * 0.65f, coreRgb24, 0.65f * eff, 0.85f);
        RamblerWaveformPrimitives.drawFillCircle(canvas, fillPaint, s2, cy, r * 0.55f, coreRgb24, 0.50f * eff, 0.85f);
    }

    private float dp(float value) {
        return value * density;
    }
}
