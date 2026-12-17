package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Single lightweight custom {@link View} displaying the 3 rows x 5 columns (15 live-animated tiles)
 * Full-Area Studio gallery matching the LED Matrix, Luminous Plasma, and 3D Particle Sphere
 * families. Driven by a single animation loop and zero per-frame allocations.
 */
public final class RamblerFullAreaStyleGridView extends View {
    public interface OnStyleSelectedListener {
        void onStyleSelected(String style);
    }

    public static final int ROWS = 3;
    public static final int COLS = 5;

    private final RamblerFullAreaWaveformRenderer renderer = new RamblerFullAreaWaveformRenderer();
    private final Paint cardPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint cardBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tileBgPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint selectedGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF cardRect = new RectF();
    private final RectF tileRect = new RectF();
    private final RectF innerRect = new RectF();
    private final Path clipPath = new Path();
    private final float density;
    private final float touchSlop;

    private String selectedStyle;
    private String colorSpec = RamblerWaveformSettings.COLOR_HEX_DEFAULT;
    private boolean isProcessing;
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
    private OnStyleSelectedListener listener;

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

    public RamblerFullAreaStyleGridView(Context context) {
        super(context);
        this.density = RamblerWaveformPrimitives.densityOrDefault(context, 2.0f);
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        cardBorderPaint.setStyle(Paint.Style.STROKE);
        cardBorderPaint.setStrokeWidth(Math.max(1.0f, density));
        selectedGlowPaint.setStyle(Paint.Style.STROKE);
        selectedGlowPaint.setStrokeWidth(5.5f * density);
        selectedRingPaint.setStyle(Paint.Style.STROKE);
        selectedRingPaint.setStrokeWidth(2.4f * density);
        dividerPaint.setStrokeWidth(Math.max(1.0f, 0.85f * density));
        setClickable(true);
        setFocusable(true);
        setContentDescription("Full-Area Studio animation style grid");
        refreshThemeCache();
    }

    public void setOnStyleSelectedListener(OnStyleSelectedListener listener) {
        this.listener = listener;
    }

    public void setSelectionState(String selectedStyle, String colorSpec, boolean isProcessing) {
        this.selectedStyle = selectedStyle;
        this.colorSpec = RamblerWaveformSettings.normalizeColorValue(colorSpec);
        this.isProcessing = isProcessing;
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

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = resolveSize(Math.round(dp(340.0f)), widthMeasureSpec);
        float tileSize = Math.max(dp(38.0f), (w - dp(24.0f) - dp(40.0f)) / COLS);
        int desiredH = Math.round(dp(24.0f) + ROWS * tileSize + (ROWS - 1) * dp(14.0f));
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

    private float computeTileSize(float w, float h) {
        float outerPad = dp(12.0f);
        float colGap = dp(9.0f);
        float rowGap = dp(14.0f);
        float byW = (w - outerPad * 2.0f - colGap * (COLS - 1)) / COLS;
        float byH = (h - outerPad * 2.0f - rowGap * (ROWS - 1)) / ROWS;
        return Math.max(8.0f, Math.min(byW, byH));
    }

    private float gridStartX(float w, float tileSize) {
        float gridW = COLS * tileSize + (COLS - 1) * dp(9.0f);
        return (w - gridW) * 0.5f;
    }

    private float gridStartY(float h, float tileSize) {
        float gridH = ROWS * tileSize + (ROWS - 1) * dp(14.0f);
        return (h - gridH) * 0.5f;
    }

    int hitTestTileIndex(float x, float y) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 16 || h <= 16) {
            return -1;
        }
        float tileSize = computeTileSize(w, h);
        float colGap = dp(9.0f);
        float rowGap = dp(14.0f);
        float startX = gridStartX(w, tileSize);
        float startY = gridStartY(h, tileSize);
        float slopPad = dp(3.0f);

        for (int idx = 0; idx < RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES.length; idx++) {
            int row = idx / COLS;
            int col = idx % COLS;
            float left = startX + col * (tileSize + colGap);
            float top = startY + row * (tileSize + rowGap);
            if (x >= left - slopPad && x <= left + tileSize + slopPad
                    && y >= top - slopPad && y <= top + tileSize + slopPad) {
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
                    if (upIdx == downTileIdx && upIdx < RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES.length) {
                        String chosen = RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES[upIdx];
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
        if (w <= 16 || h <= 16) {
            return;
        }
        long now = SystemClock.elapsedRealtimeNanos();
        float dt = lastNanos == 0L ? (1.0f / 60.0f) : RamblerWaveformPrimitives.stepDtSeconds(now, lastNanos, 0.05f);
        lastNanos = now;
        if (!cachedReduceMotion) {
            demoTime = RamblerWaveformPrimitives.wrapPhase(demoTime + dt, 3600.0f);
        }
        float demoLevel = isProcessing ? 0.55f
                : (cachedReduceMotion ? 0.65f : HexDotScopeSimulation.demoLevel(demoTime));

        float cardCorner = dp(20.0f);
        float cardInset = dp(1.0f);
        cardRect.set(cardInset, cardInset, w - cardInset, h - cardInset);
        cardPaint.setColor(0xFF1D1E22);
        canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardPaint);
        cardBorderPaint.setColor(0x28FFFFFF);
        canvas.drawRoundRect(cardRect, cardCorner, cardCorner, cardBorderPaint);

        float tileSize = computeTileSize(w, h);
        float colGap = dp(9.0f);
        float rowGap = dp(14.0f);
        float startX = gridStartX(w, tileSize);
        float startY = gridStartY(h, tileSize);
        float gridW = COLS * tileSize + (COLS - 1) * colGap;
        float tileCorner = tileSize * 0.24f;

        dividerPaint.setColor(0x18FFFFFF);
        for (int r = 0; r < ROWS - 1; r++) {
            float divY = startY + (r + 1) * tileSize + r * rowGap + rowGap * 0.5f;
            canvas.drawLine(startX, divY, startX + gridW, divY, dividerPaint);
        }

        int ringColor = 0xFF3B82F6;
        selectedRingPaint.setColor(ringColor);
        selectedGlowPaint.setColor(0x403B82F6);
        tileBgPaint.setColor(0xFF282A30);

        String[] styles = RamblerWaveformSettings.FULL_AREA_STUDIO_STYLES;
        for (int idx = 0; idx < styles.length; idx++) {
            int row = idx / COLS;
            int col = idx % COLS;
            float left = startX + col * (tileSize + colGap);
            float top = startY + row * (tileSize + rowGap);
            tileRect.set(left, top, left + tileSize, top + tileSize);

            canvas.drawRoundRect(tileRect, tileCorner, tileCorner, tileBgPaint);

            String style = styles[idx];
            float inset = RamblerWaveformSettings.isMatrixStyle(style) ? (tileSize * 0.11f) : (tileSize * 0.06f);
            innerRect.set(tileRect.left + inset, tileRect.top + inset, tileRect.right - inset, tileRect.bottom - inset);

            int save = canvas.save();
            clipPath.rewind();
            clipPath.addRoundRect(tileRect, tileCorner, tileCorner, Path.Direction.CW);
            canvas.clipPath(clipPath);
            try {
                renderer.drawSquareThumbnail(canvas, innerRect, density, true, cachedAccent,
                        style, colorSpec, demoTime, demoLevel, isProcessing, cachedReduceMotion);
            } finally {
                canvas.restoreToCount(save);
            }

            if (style.equals(selectedStyle)) {
                canvas.drawRoundRect(tileRect, tileCorner, tileCorner, selectedGlowPaint);
                canvas.drawRoundRect(tileRect, tileCorner, tileCorner, selectedRingPaint);
            }
        }
    }

    private float dp(float value) {
        return value * density;
    }
}
