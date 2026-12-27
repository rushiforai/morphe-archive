package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.MorpheSettingsMenu;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

import java.util.Locale;

import cv.nguoiquanli.nqlpatches.extension.soundcloud.PatchStrings;

/**
 * 10-band vertical graphic equalizer with translucent logarithmic FFT spectrum.
 */
final class EqualizerGraphView extends View {

    interface Listener {
        void onBandsChanged(float[] bandsDb);
    }

    private static final float MIN_DB = -12f;
    private static final float MAX_DB = 12f;
    private final int ACCENT;
    private static final int BANDS = AudioSettingsSnapshot.NUM_BANDS;

    private final float density;
    private final int touchSlop;
    private final String dbUnit;
    private final String[] freqLabels;

    private final float[] bandsDb = new float[BANDS];
    private final float[] targetVisual = new float[BANDS];
    private final float[] displayBands = new float[BANDS];
    private final float[] startBands = new float[BANDS];
    private final float[] sliderX = new float[BANDS];
    private final float[] sliderY = new float[BANDS];
    private final float[] spectrum = new float[FftSpectrumTap.SPECTRUM_POINTS];

    private boolean adjacentBands;
    private boolean spectrumActive;
    private Listener listener;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint zeroGridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dbLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint freqLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fftFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fftStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint eqCurvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activeTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbOuterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbInnerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path fftPath = new Path();
    private final Path fftStrokePath = new Path();
    private final Path eqCurvePath = new Path();
    private final RectF badgeRect = new RectF();

    private float plotLeft, plotRight, plotTop, plotBottom, plotH;
    private float thumbRadius;
    private int activeBand = -1;
    private boolean moved;
    private float downX, downY;
    private float lastNotifiedRounded;
    private long lastTapUpAt;
    private int lastTapBand = -1;
    private long lastHapticAt;
    private boolean animating;
    private boolean bandsNeedAnim;

    private final Runnable animRunnable = new Runnable() {
        @Override
        public void run() {
            if (!animating) return;

            boolean hasEnergy = false;
            if (spectrumActive) {
                hasEnergy = FftSpectrumTap.sampleLogSpectrum(spectrum);
            }

            boolean movingBands = false;
            float rate = activeBand >= 0 ? 0.55f : 0.25f;
            for (int i = 0; i < BANDS; i++) {
                float d = targetVisual[i] - displayBands[i];
                if (Math.abs(d) > 0.02f) {
                    displayBands[i] += d * rate;
                    movingBands = true;
                } else {
                    displayBands[i] = targetVisual[i];
                }
            }
            bandsNeedAnim = movingBands;

            invalidate();

            if (hasEnergy || bandsNeedAnim) {
                postOnAnimation(this);
            } else if (spectrumActive) {
                postDelayed(this, 120L);
            } else {
                animating = false;
            }
        }
    };

    EqualizerGraphView(Context context, boolean dark) {
        super(context);
        ACCENT = MorpheSettingsMenu.resolveAccentColor(context);
        this.dbUnit = PatchStrings.get(context, "morphe_audio_db_unit", "dB");
        String k = PatchStrings.get(context, "morphe_audio_k_suffix", "k");
        this.freqLabels = new String[]{
                "31", "62", "125", "250", "500", "1" + k, "2" + k, "4" + k, "8" + k, "16" + k
        };
        this.density = context.getResources().getDisplayMetrics().density;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        gridPaint.setStrokeWidth(Math.max(1f, 0.8f * density));
        gridPaint.setColor(dark ? 0x18FFFFFF : 0x16000000);

        zeroGridPaint.setStrokeWidth(Math.max(1f, 1.1f * density));
        zeroGridPaint.setColor(dark ? 0x35FFFFFF : 0x30000000);

        dbLabelPaint.setTextSize(9.5f * density);
        dbLabelPaint.setColor(dark ? 0x77FFFFFF : 0x77000000);
        dbLabelPaint.setTextAlign(Paint.Align.RIGHT);

        freqLabelPaint.setTextSize(10f * density);
        freqLabelPaint.setColor(dark ? 0xAAFFFFFF : 0x99000000);
        freqLabelPaint.setTextAlign(Paint.Align.CENTER);

        fftFillPaint.setStyle(Paint.Style.FILL);
        fftStrokePaint.setStyle(Paint.Style.STROKE);
        fftStrokePaint.setStrokeWidth(1.4f * density);
        fftStrokePaint.setColor(((ACCENT & 0xffffff) | 0x88000000));

        eqCurvePaint.setStyle(Paint.Style.STROKE);
        eqCurvePaint.setStrokeWidth(1.6f * density);
        eqCurvePaint.setColor(dark ? 0x55FFFFFF : 0x44000000);

        trackPaint.setStrokeWidth(2.6f * density);
        trackPaint.setStrokeCap(Paint.Cap.ROUND);
        trackPaint.setColor(dark ? 0x2EFFFFFF : 0x22000000);

        activeTrackPaint.setStrokeWidth(3.0f * density);
        activeTrackPaint.setStrokeCap(Paint.Cap.ROUND);
        activeTrackPaint.setColor(ACCENT);

        thumbGlowPaint.setStyle(Paint.Style.FILL);
        thumbGlowPaint.setColor(((ACCENT & 0xffffff) | 0x36000000));

        thumbOuterPaint.setStyle(Paint.Style.FILL);
        thumbOuterPaint.setColor(ACCENT);

        thumbInnerPaint.setStyle(Paint.Style.FILL);
        thumbInnerPaint.setColor(0xFFFFFFFF);

        badgeBgPaint.setStyle(Paint.Style.FILL);
        badgeBgPaint.setColor(dark ? 0xEE18181D : 0xEE1F1F24);

        badgeTextPaint.setTextAlign(Paint.Align.CENTER);
        badgeTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        badgeTextPaint.setTextSize(10.5f * density);
        badgeTextPaint.setColor(0xFFFFFFFF);

        setHapticFeedbackEnabled(true);
    }

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void setAdjacentBands(boolean enabled) {
        this.adjacentBands = enabled;
    }

    void setBands(float[] next) {
        if (next == null) return;
        for (int i = 0; i < BANDS && i < next.length; i++) {
            float c = clampDb(next[i]);
            bandsDb[i] = c;
            targetVisual[i] = c;
            if (!isAttachedToWindow()) {
                displayBands[i] = c;
            }
        }
        if (!isAttachedToWindow()) {
            invalidate();
        } else {
            bandsNeedAnim = true;
            ensureLoopRunning();
        }
    }

    void setSpectrumActive(boolean active) {
        this.spectrumActive = active;
        FftSpectrumTap.setVisualizerVisible(active);
        if (active) {
            ensureLoopRunning();
        } else if (!bandsNeedAnim) {
            animating = false;
            removeCallbacks(animRunnable);
            invalidate();
        }
    }

    private void ensureLoopRunning() {
        if (isAttachedToWindow() && !animating) {
            animating = true;
            postOnAnimation(animRunnable);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (spectrumActive || bandsNeedAnim) {
            ensureLoopRunning();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        animating = false;
        removeCallbacks(animRunnable);
        FftSpectrumTap.setVisualizerVisible(false);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int h = (int) (226f * density);
        setMeasuredDimension(w, resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        plotLeft = 32f * density;
        plotRight = w - 10f * density;
        plotTop = 16f * density;
        plotBottom = h - 24f * density;
        plotH = Math.max(1f, plotBottom - plotTop);
        thumbRadius = 7.5f * density;

        float innerLeft = plotLeft + 10f * density;
        float innerRight = plotRight - 10f * density;
        float span = Math.max(1f, innerRight - innerLeft);
        for (int i = 0; i < BANDS; i++) {
            sliderX[i] = innerLeft + (i / (float) (BANDS - 1)) * span;
        }

        fftFillPaint.setShader(new LinearGradient(
                0f, plotTop, 0f, plotBottom,
                new int[]{((ACCENT & 0xffffff) | 0x58000000), ((ACCENT & 0xffffff) | 0x26000000), ((ACCENT & 0xffffff) | 0x06000000)},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP
        ));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (plotH <= 1f) return;

        float[] gridDbs = {12f, 6f, 0f, -6f, -12f};
        String[] gridTxt = {"+12", "+6", "0", "-6", "-12"};
        for (int i = 0; i < gridDbs.length; i++) {
            float y = dbToY(gridDbs[i]);
            canvas.drawLine(plotLeft, y, plotRight, y, gridDbs[i] == 0f ? zeroGridPaint : gridPaint);
            canvas.drawText(gridTxt[i], plotLeft - 5f * density, y + 3.5f * density, dbLabelPaint);
        }

        if (spectrumActive) {
            buildFftPaths();
            canvas.drawPath(fftPath, fftFillPaint);
            canvas.drawPath(fftStrokePath, fftStrokePaint);
        }

        float zeroY = dbToY(0f);
        eqCurvePath.reset();
        for (int i = 0; i < BANDS; i++) {
            sliderY[i] = dbToY(displayBands[i]);
            if (i == 0) {
                eqCurvePath.moveTo(sliderX[0], sliderY[0]);
            } else {
                float midX = (sliderX[i - 1] + sliderX[i]) * 0.5f;
                eqCurvePath.cubicTo(midX, sliderY[i - 1], midX, sliderY[i], sliderX[i], sliderY[i]);
            }
        }
        canvas.drawPath(eqCurvePath, eqCurvePaint);

        for (int i = 0; i < BANDS; i++) {
            float x = sliderX[i];
            float y = sliderY[i];
            canvas.drawLine(x, plotTop, x, plotBottom, trackPaint);
            if (Math.abs(y - zeroY) > 1f) {
                canvas.drawLine(x, zeroY, x, y, activeTrackPaint);
            }
            float r = (i == activeBand) ? thumbRadius * 1.24f : thumbRadius;
            if (i == activeBand) {
                canvas.drawCircle(x, y, r * 1.55f, thumbGlowPaint);
            }
            canvas.drawCircle(x, y, r, thumbOuterPaint);
            canvas.drawCircle(x, y, r * 0.42f, thumbInnerPaint);

            canvas.drawText(freqLabels[i], x, plotBottom + 16f * density, freqLabelPaint);
        }

        if (activeBand >= 0 && activeBand < BANDS) {
            float bx = sliderX[activeBand];
            float by = Math.max(plotTop + 14f * density, sliderY[activeBand] - 18f * density);
            String txt = String.format(Locale.ROOT,
                    (bandsDb[activeBand] >= 0 ? "+%.1f " : "%.1f ") + dbUnit,
                    bandsDb[activeBand]);
            float tw = badgeTextPaint.measureText(txt) + 12f * density;
            float th = 19f * density;
            bx = Math.max(plotLeft + tw * 0.5f, Math.min(plotRight - tw * 0.5f, bx));
            badgeRect.set(bx - tw * 0.5f, by - th, bx + tw * 0.5f, by);
            canvas.drawRoundRect(badgeRect, 6f * density, 6f * density, badgeBgPaint);
            Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
            float textY = badgeRect.centerY() - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(txt, bx, textY, badgeTextPaint);
        }
    }

    private void buildFftPaths() {
        fftPath.reset();
        fftStrokePath.reset();

        float spanX = Math.max(1f, sliderX[BANDS - 1] - sliderX[0]);
        int n = FftSpectrumTap.SPECTRUM_POINTS;
        double u0 = FftSpectrumTap.LOG_START_U;
        double uSpan = FftSpectrumTap.LOG_END_U - u0;

        float prevX = plotLeft;
        float prevY = plotBottom;

        for (int i = 0; i < n; i++) {
            double u = u0 + (i / (double) (n - 1)) * uSpan;
            float x = (float) (sliderX[0] + u * spanX);
            x = Math.max(plotLeft, Math.min(plotRight, x));
            float mag = Math.max(0f, Math.min(1f, spectrum[i]));
            float y = plotBottom - mag * (plotH * 0.94f);

            if (i == 0) {
                fftPath.moveTo(x, plotBottom);
                fftPath.lineTo(x, y);
                fftStrokePath.moveTo(x, y);
            } else if (i == n - 1) {
                fftPath.quadTo(prevX, prevY, x, y);
                fftStrokePath.quadTo(prevX, prevY, x, y);
            } else {
                float mx = (prevX + x) * 0.5f;
                float my = (prevY + y) * 0.5f;
                fftPath.quadTo(prevX, prevY, mx, my);
                fftStrokePath.quadTo(prevX, prevY, mx, my);
            }
            prevX = x;
            prevY = y;
        }
        fftPath.lineTo(prevX, plotBottom);
        fftPath.close();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                downX = event.getX();
                downY = event.getY();
                activeBand = findNearestBand(downX);
                moved = false;
                System.arraycopy(bandsDb, 0, startBands, 0, BANDS);
                lastNotifiedRounded = Math.round(bandsDb[activeBand] * 2f) * 0.5f;
                ensureLoopRunning();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (activeBand < 0) return false;
                float dy = event.getY() - downY;
                if (!moved && Math.hypot(event.getX() - downX, dy) > touchSlop) {
                    moved = true;
                }
                if (moved) {
                    applyTouchPosition(event.getY());
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (activeBand < 0) return false;
                boolean wasMoved = moved;
                int band = activeBand;
                activeBand = -1;
                moved = false;
                if (!wasMoved && event.getActionMasked() == MotionEvent.ACTION_UP) {
                    long now = SystemClock.uptimeMillis();
                    if (lastTapBand == band && (now - lastTapUpAt) < 280L) {
                        lastTapUpAt = 0L;
                        lastTapBand = -1;
                        bandsDb[band] = 0f;
                        tick();
                        notifyChanged();
                    } else {
                        lastTapUpAt = now;
                        lastTapBand = band;
                        float tappedDb = yToDb(event.getY());
                        if (adjacentBands) {
                            applyAdjacentDelta(band, tappedDb - startBands[band]);
                        } else {
                            bandsDb[band] = snapHalfDb(tappedDb);
                        }
                        tick();
                        notifyChanged();
                    }
                }
                System.arraycopy(bandsDb, 0, targetVisual, 0, BANDS);
                bandsNeedAnim = true;
                ensureLoopRunning();
                return true;
            }
            default:
                return super.onTouchEvent(event);
        }
    }

    private void applyTouchPosition(float y) {
        float targetDb = yToDb(y);
        if (adjacentBands) {
            applyAdjacentDelta(activeBand, targetDb - startBands[activeBand]);
        } else {
            targetVisual[activeBand] = targetDb;
            bandsDb[activeBand] = snapTenthDb(targetDb);
        }

        float stepHalf = Math.round(bandsDb[activeBand] * 2f) * 0.5f;
        if (Math.abs(stepHalf - lastNotifiedRounded) >= 0.45f) {
            lastNotifiedRounded = stepHalf;
            tick();
        }
        notifyChanged();
        bandsNeedAnim = true;
        ensureLoopRunning();
    }

    private void applyAdjacentDelta(int center, float delta) {
        final float radius = 2.25f;
        for (int i = 0; i < BANDS; i++) {
            int d = Math.abs(i - center);
            if (d == 0) {
                float raw = clampDb(startBands[i] + delta);
                targetVisual[i] = raw;
                bandsDb[i] = snapTenthDb(raw);
            } else if (d <= 2) {
                float u = d / radius;
                float w = Math.max(0f, 1f - u * u);
                float raw = clampDb(startBands[i] + delta * w);
                targetVisual[i] = raw;
                bandsDb[i] = snapTenthDb(raw);
            } else {
                targetVisual[i] = startBands[i];
                bandsDb[i] = startBands[i];
            }
        }
    }

    private int findNearestBand(float x) {
        int best = 0;
        float bestDist = Float.MAX_VALUE;
        for (int i = 0; i < BANDS; i++) {
            float d = Math.abs(x - sliderX[i]);
            if (d < bestDist) {
                bestDist = d;
                best = i;
            }
        }
        return best;
    }

    private float dbToY(float db) {
        float norm = (MAX_DB - clampDb(db)) / (MAX_DB - MIN_DB);
        return plotTop + norm * plotH;
    }

    private float yToDb(float y) {
        float norm = Math.max(0f, Math.min(1f, (y - plotTop) / plotH));
        return clampDb(MAX_DB - norm * (MAX_DB - MIN_DB));
    }

    private static float clampDb(float db) {
        return Math.max(MIN_DB, Math.min(MAX_DB, db));
    }

    private static float snapTenthDb(float db) {
        return clampDb(Math.round(db * 10f) / 10f);
    }

    private static float snapHalfDb(float db) {
        return clampDb(Math.round(db * 2f) / 2f);
    }

    private void notifyChanged() {
        if (listener != null) {
            listener.onBandsChanged(bandsDb.clone());
        }
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        if (now - lastHapticAt < 28L) return;
        lastHapticAt = now;
        performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }
}