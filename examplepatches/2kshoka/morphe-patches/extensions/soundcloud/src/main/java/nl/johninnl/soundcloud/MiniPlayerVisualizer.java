package nl.johninnl.soundcloud;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Renders the real-time filled-wave visualizer inside Liquid Glass mini-player capsules.
 * Zero per-frame heap allocations during steady playback.
 */
final class MiniPlayerVisualizer {

    private static final int NUM_BARS = RealtimeAudioAnalyzer.NUM_BARS; // 40
    private static final float MAX_HEIGHT_DP = 48.0f;
    private static final float MIN_HEIGHT_DP = 2.0f;
    private static final float PEAK_DROP_SPEED = 0.015f;
    private static final float BLOOM_RADIUS_DP = 8.0f;
    private static final int BLOOM_ALPHA = 120;
    private static final float BEAT_STRENGTH = 0.5f;

    // Smooth fade-in / fade-out & silence gating
    private static final double RISE_ENV_TAU_SEC = 0.095;
    private static final double FALL_ENV_TAU_SEC = 0.150;
    private static final double BAR_RELEASE_TAU_SEC = 0.090;
    private static final float SILENCE_THRESHOLD = 0.005f;
    private static final float SILENCE_HOLD_SEC = 0.35f;

    // BeatDetector constants for SRC_BASS (source = 0)
    private static final double BEAT_LAG_TAU_SEC = 0.07;
    private static final double BEAT_AVG_TAU_SEC = 0.6;
    private static final float BEAT_MIN_RISE = 0.035f;
    private static final float BEAT_DEV_RISE = 0.7f;
    private static final long BEAT_MIN_INTERVAL_NANOS = 140_000_000L;

    private final float[] rawBars = new float[NUM_BARS];
    private final float[] bars = new float[NUM_BARS];
    private final float[] peaks = new float[NUM_BARS];
    private final int[] gradColors = new int[3];

    private final Path wavePath = new Path();
    private final Path peakPath = new Path();
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint peakPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pulsePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF pulseRect = new RectF();

    private Shader cachedShader;
    private float shaderLeft;
    private float shaderBottom;
    private float shaderMaxH;
    private int shaderColorHash;

    // Envelope & beat detector state
    private float activityEnv;
    private float silentSec;
    private boolean beatPrimed;
    private boolean beatArmed;
    private float beatLag;
    private float beatAvg;
    private float beatDev = 0.05f;
    private long lastBeatNanos;
    private float pulse;
    private long lastDrawNanos;

    MiniPlayerVisualizer() {
        wavePaint.setStyle(Paint.Style.FILL);
        peakPaint.setStyle(Paint.Style.STROKE);
        peakPaint.setStrokeCap(Paint.Cap.ROUND);
        peakPaint.setStrokeJoin(Paint.Join.ROUND);
        pulsePaint.setStyle(Paint.Style.STROKE);
    }

    /**
     * Draws the visualizer inside the clipped capsule {@code rect}.
     * Returns true if another animation frame is required.
     */
    boolean draw(Canvas canvas, View page, RectF rect, float radius, float density) {
        if (!RealtimeAudioAnalyzer.isEnabled()) return false;
        if (rect.width() <= 0f || rect.height() <= 0f) return false;

        long nowNanos = System.nanoTime();
        float dtSec = lastDrawNanos == 0L
                ? (1f / 60f)
                : Math.min(0.15f, Math.max(0.0001f, (nowNanos - lastDrawNanos) / 1_000_000_000f));
        lastDrawNanos = nowNanos;

        boolean hasAudio = RealtimeAudioAnalyzer.sampleBands(rawBars);
        float maxRaw = 0f;
        if (hasAudio) {
            for (int i = 0; i < NUM_BARS; i++) {
                float v = Math.max(0f, Math.min(1f, rawBars[i]));
                rawBars[i] = v;
                if (v > maxRaw) maxRaw = v;
            }
            if (maxRaw < SILENCE_THRESHOLD) {
                silentSec += dtSec;
            } else {
                silentSec = 0f;
            }
        } else {
            silentSec += dtSec;
        }

        boolean audible = hasAudio && silentSec < SILENCE_HOLD_SEC;
        float targetEnv = audible ? 1.0f : 0.0f;
        double envTau = audible ? RISE_ENV_TAU_SEC : FALL_ENV_TAU_SEC;
        float envAlpha = (float) (1.0 - Math.exp(-dtSec / envTau));
        activityEnv += (targetEnv - activityEnv) * envAlpha;
        if (activityEnv < 0.004f && targetEnv == 0f) {
            activityEnv = 0f;
        }

        if (hasAudio) {
            // Gentle 3-tap spatial smoothing [0.15, 0.70, 0.15] to prevent spiky adjacent jitter
            for (int i = 0; i < NUM_BARS; i++) {
                float leftV = rawBars[Math.max(0, i - 1)];
                float centerV = rawBars[i];
                float rightV = rawBars[Math.min(NUM_BARS - 1, i + 1)];
                float smoothed = 0.15f * leftV + 0.70f * centerV + 0.15f * rightV;
                bars[i] = smoothed * activityEnv;
            }
            if (audible) {
                float bass = RealtimeAudioAnalyzer.getBassLevel() * activityEnv;
                if (updateBassBeat(bass, dtSec, nowNanos)) {
                    pulse = 1.0f;
                }
            } else {
                beatPrimed = false;
            }
        } else {
            float decay = (float) Math.exp(-dtSec / BAR_RELEASE_TAU_SEC);
            for (int i = 0; i < NUM_BARS; i++) {
                bars[i] *= decay;
                if (bars[i] < 0.002f) bars[i] = 0f;
            }
            beatPrimed = false;
        }

        // Decay beat pulse
        pulse *= (float) Math.exp(-dtSec / 0.16);
        if (pulse < 0.01f) pulse = 0f;

        // Update peak-hold envelope
        float drop = PEAK_DROP_SPEED * dtSec * 60.0f;
        boolean hasPeaks = false;
        for (int i = 0; i < NUM_BARS; i++) {
            float clamped = Math.max(0f, Math.min(1f, bars[i]));
            bars[i] = clamped;
            peaks[i] = Math.max(0f, Math.max(clamped, peaks[i] - drop));
            if (peaks[i] > 0.002f) hasPeaks = true;
        }

        // Completely settled & invisible -> stop redrawing until playback resumes
        if (activityEnv <= 0f && !hasPeaks && pulse <= 0f) {
            return RealtimeAudioAnalyzer.isPlaying();
        }

        WidgetPaletteExtractor.PaletteColors palette = CoverPaletteTracker.resolveForPage(page);

        float maxHPx = Math.min(rect.height(), MAX_HEIGHT_DP * density);
        float minHPx = Math.min(maxHPx, MIN_HEIGHT_DP * density * activityEnv);
        float spanHPx = Math.max(0f, maxHPx - minHPx);
        float baseY = rect.bottom;

        // Vertical gradient by volume ("по громкости") using cover colors
        updateGradientShader(rect, maxHPx, palette);
        wavePaint.setShader(cachedShader);
        wavePaint.setAlpha(Math.max(0, Math.min(255, Math.round(255f * activityEnv))));

        // Colored bloom ("цвет полос", radius=8.0dp, alpha=120) fading smoothly with activityEnv
        float glowR = (BLOOM_RADIUS_DP * (1.0f + 0.8f * pulse * BEAT_STRENGTH)) * density;
        int bloomAlpha = Math.round(BLOOM_ALPHA * activityEnv);
        if (glowR > 0.5f && bloomAlpha > 0) {
            wavePaint.setShadowLayer(glowR, 0f, 0f,
                    WidgetPaletteExtractor.withAlpha(palette.primaryAccent, bloomAlpha));
        } else {
            wavePaint.clearShadowLayer();
        }

        buildWavePaths(rect.left, rect.width(), baseY, minHPx, spanHPx);

        // 1. Filled wave
        canvas.drawPath(wavePath, wavePaint);

        // 2. Peak-hold glowing envelope above wave (fades out cleanly with straight baseline)
        int peakAlpha = Math.round(185f * activityEnv);
        if (peakAlpha > 1) {
            peakPaint.setStrokeWidth(Math.max(1f, 1.3f * density));
            peakPaint.setColor(WidgetPaletteExtractor.withAlpha(palette.likedTint, peakAlpha));
            int peakShadowAlpha = Math.round(100f * activityEnv);
            if (glowR > 0.5f && peakShadowAlpha > 0) {
                peakPaint.setShadowLayer(glowR * 0.6f, 0f, 0f,
                        WidgetPaletteExtractor.withAlpha(palette.primaryAccent, peakShadowAlpha));
            } else {
                peakPaint.clearShadowLayer();
            }
            canvas.drawPath(peakPath, peakPaint);
        }

        // 3. Bass beat pulse around the inside of the glass capsule
        if (pulse > 0.01f && activityEnv > 0.02f) {
            float p = Math.min(1f, pulse * BEAT_STRENGTH * activityEnv);
            int pAlpha = Math.round(p * 255f);
            int pColor = WidgetPaletteExtractor.withAlpha(palette.primaryAccent, pAlpha);
            float strokeW = (1.5f + 1.5f * p) * density;
            pulsePaint.setStrokeWidth(strokeW);
            pulsePaint.setColor(pColor);
            pulsePaint.setShadowLayer(10f * density * p, 0f, 0f, pColor);
            float inset = strokeW * 0.5f;
            pulseRect.set(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset);
            float r = Math.max(0f, radius - inset);
            canvas.drawRoundRect(pulseRect, r, r, pulsePaint);
        }

        return RealtimeAudioAnalyzer.isPlaying()
                || activityEnv > 0f
                || hasPeaks
                || pulse > 0f
                || CoverPaletteTracker.isFading();
    }

    private void updateGradientShader(RectF rect, float maxHPx, WidgetPaletteExtractor.PaletteColors pal) {
        int hash = pal.cacheHash();
        if (cachedShader == null
                || shaderColorHash != hash
                || shaderLeft != rect.left
                || shaderBottom != rect.bottom
                || shaderMaxH != maxHPx) {
            gradColors[0] = WidgetPaletteExtractor.withAlpha(pal.secondaryAccent, 190);
            gradColors[1] = WidgetPaletteExtractor.withAlpha(pal.primaryAccent, 225);
            gradColors[2] = WidgetPaletteExtractor.withAlpha(pal.likedTint, 245);
            float cx = rect.centerX();
            cachedShader = new LinearGradient(
                    cx, rect.bottom, cx, rect.bottom - maxHPx,
                    gradColors, null, Shader.TileMode.CLAMP);
            shaderColorHash = hash;
            shaderLeft = rect.left;
            shaderBottom = rect.bottom;
            shaderMaxH = maxHPx;
        }
    }

    private void buildWavePaths(float left, float width, float baseY, float minHPx, float spanHPx) {
        wavePath.reset();
        peakPath.reset();

        // Span exact [left .. left + width] so wave & peak lines never clip abruptly inside the pill
        float stepX = width / Math.max(1, NUM_BARS - 1);

        float prevX = left;
        float prevY = baseY;
        float prevPeakY = baseY;

        for (int i = 0; i < NUM_BARS; i++) {
            float x = (i == NUM_BARS - 1) ? (left + width) : (left + i * stepX);
            float y = baseY - (minHPx + bars[i] * spanHPx);
            float py = baseY - (minHPx + peaks[i] * spanHPx);

            if (i == 0) {
                wavePath.moveTo(left, baseY);
                wavePath.lineTo(x, y);
                peakPath.moveTo(x, py);
            } else if (i == NUM_BARS - 1) {
                wavePath.quadTo(prevX, prevY, x, y);
                peakPath.quadTo(prevX, prevPeakY, x, py);
            } else {
                float midX = (prevX + x) * 0.5f;
                wavePath.quadTo(prevX, prevY, midX, (prevY + y) * 0.5f);
                peakPath.quadTo(prevX, prevPeakY, midX, (prevPeakY + py) * 0.5f);
            }
            prevX = x;
            prevY = y;
            prevPeakY = py;
        }

        wavePath.lineTo(left + width, baseY);
        wavePath.lineTo(left, baseY);
        wavePath.close();
    }

    private boolean updateBassBeat(float level, float dtSec, long nowNanos) {
        if (!beatPrimed) {
            beatLag = level;
            beatAvg = level;
            beatDev = 0.05f;
            beatPrimed = true;
            beatArmed = false;
            lastBeatNanos = nowNanos;
            return false;
        }
        float thresh = Math.max(BEAT_MIN_RISE, BEAT_DEV_RISE * beatDev);
        float rise = level - beatLag;
        boolean triggered = false;
        if (beatArmed && rise > thresh && level > beatAvg && (nowNanos - lastBeatNanos) > BEAT_MIN_INTERVAL_NANOS) {
            beatArmed = false;
            lastBeatNanos = nowNanos;
            triggered = true;
        } else if (!beatArmed && rise < thresh * 0.5f) {
            beatArmed = true;
        }
        float avgAlpha = (float) (1.0 - Math.exp(-dtSec / BEAT_AVG_TAU_SEC));
        float lagAlpha = (float) (1.0 - Math.exp(-dtSec / BEAT_LAG_TAU_SEC));
        beatLag += (level - beatLag) * lagAlpha;
        beatAvg += (level - beatAvg) * avgAlpha;
        beatDev += (Math.abs(level - beatAvg) - beatDev) * avgAlpha;
        return triggered;
    }
}