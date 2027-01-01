package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.view.animation.AccelerateDecelerateInterpolator;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Zero-allocation-per-frame procedural Canvas renderer for Rambler Live Themes & Effects.
 * Renders 18 background scenes (KliKey Koi Pond, Sakura, Fireflies, Monsoon, Sky Lanterns, Saturn,
 * Skyline, Liquid Glass, Spectrum Bars, Neon Drive, Lumen RGB, Bitpop Arcade, Hi-Fi Amp, Lo-Fi Room,
 * Kalimba, Vector HUD, Gelato Jelly), 10 foreground tap effects (including One4Keys Paw Prints & Koi
 * Water Ripples), tapered swipe glow trails, and 3 interactive buddies (Neko Cat, Bengal Cub, Tok).
 */
public final class RamblerLiveThemeRenderer {
    private static final int KEYCODE_SPACE = 62;
    private static final int KEYCODE_DEL = 67;
    private static final int KEYCODE_ENTER = 66;
    private static final int KEYCODE_ACTION = -10018;

    private static final int MAX_KOI = 6;
    private static final int MAX_PADS = 4;
    private static final int MAX_PARTICLES = 22;
    private static final int MAX_TAPS = 32;
    private static final int MAX_TRAIL = 16;
    private static final int SPECTRUM_BARS = 20;
    private static final long SLEEP_IDLE_MS = 3500L;
    private static final long PAW_REACH_DURATION_MS = 340L;
    private static final long TOK_HOP_MS = 280L;
    private static final long TOK_WINCE_MS = 240L;
    private static final long TRAIL_LIFE_MS = 360L;

    // Pre-allocated drawing tools (zero GC churn per frame)
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float[] hsvTmp = new float[3];
    private final AccelerateDecelerateInterpolator ease = new AccelerateDecelerateInterpolator();

    // Cached gradients per (scene, w, h)
    private String cachedBgScene;
    private int cachedBgW, cachedBgH;
    private Shader cachedBgShader;

    // Optional API 33+ AGSL shader for liquid_glass
    private boolean agslAttempted;
    private Object agslShader;
    private Method agslSetFloat2;
    private Method agslSetFloat1;

    // World dimensions & simulation clock
    private int worldW, worldH;
    private boolean initialized;
    private long lastTickMs;
    private long startMs;

    // Koi fish simulation state
    private final float[] koiX = new float[MAX_KOI];
    private final float[] koiY = new float[MAX_KOI];
    private final float[] koiVx = new float[MAX_KOI];
    private final float[] koiVy = new float[MAX_KOI];
    private final float[] koiAngle = new float[MAX_KOI];
    private final float[] koiPhase = new float[MAX_KOI];
    private final float[] koiScale = new float[MAX_KOI];
    private final int[] koiBodyColor = new int[MAX_KOI];
    private final int[] koiSpotColor = new int[MAX_KOI];
    private final float[] padX = new float[MAX_PADS];
    private final float[] padY = new float[MAX_PADS];
    private final float[] padR = new float[MAX_PADS];
    private final float[] padRot = new float[MAX_PADS];

    // Generic ambient particle pool (sakura petals, fireflies, lanterns, stars, dust, jelly blobs, rain)
    private final float[] pX = new float[MAX_PARTICLES];
    private final float[] pY = new float[MAX_PARTICLES];
    private final float[] pVx = new float[MAX_PARTICLES];
    private final float[] pVy = new float[MAX_PARTICLES];
    private final float[] pPhase = new float[MAX_PARTICLES];
    private final float[] pSize = new float[MAX_PARTICLES];
    private final int[] pColor = new int[MAX_PARTICLES];

    // Tap effect ring buffer
    private final boolean[] tapActive = new boolean[MAX_TAPS];
    private final float[] tapX = new float[MAX_TAPS];
    private final float[] tapY = new float[MAX_TAPS];
    private final long[] tapTime = new long[MAX_TAPS];
    private final int[] tapKeyCode = new int[MAX_TAPS];
    private final float[] tapRot = new float[MAX_TAPS];
    private final int[] tapColor = new int[MAX_TAPS];
    private int tapWriteIdx;

    // Swipe trail ring buffer
    private final float[] trX = new float[MAX_TRAIL];
    private final float[] trY = new float[MAX_TRAIL];
    private final long[] trTime = new long[MAX_TRAIL];
    private int trWriteIdx, trCount;

    // Spectrum / skyline / VU meter reactive state
    private final float[] specLevels = new float[SPECTRUM_BARS];
    private final float[] specPeaks = new float[SPECTRUM_BARS];
    private float vuEnergy;
    private float lightningAlpha;
    private float shootingStarProg = -1f;
    private float shootingStarX, shootingStarY;
    private int lumenColor = Color.rgb(0x38, 0xBD, 0xF8);

    // Interactive cursor / buddy state
    private boolean hasTapTarget;
    private float lastTapX, lastTapY;
    private long lastTapMs = -10_000L;
    private int tapCounter;
    private long pawReachStartMs = -10_000L;
    private float pawTargetX, pawTargetY;
    private long tokHopStartMs = -10_000L;
    private long tokWinceStartMs = -10_000L;
    private final RectF spacebarRect = new RectF();
    private boolean hasSpacebarRect;
    private float density = 2.75f;

    public RamblerLiveThemeRenderer() {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
        textPaint.setStyle(Paint.Style.FILL);
        textPaint.setFakeBoldText(true);
    }

    public void setDensity(float density) {
        this.density = Math.max(1.0f, Math.min(4.5f, density));
    }

    public void setSpacebarRect(RectF r) {
        if (r == null || r.isEmpty()) {
            hasSpacebarRect = false;
            return;
        }
        spacebarRect.set(r);
        hasSpacebarRect = true;
    }

    public void onTap(float x, float y, int keyCode, long nowMs) {
        if (startMs == 0L) startMs = nowMs;
        lastTapX = x;
        lastTapY = y;
        lastTapMs = nowMs;
        hasTapTarget = true;
        tapCounter++;

        int idx = tapWriteIdx;
        tapWriteIdx = (tapWriteIdx + 1) % MAX_TAPS;
        tapActive[idx] = true;
        tapX[idx] = x;
        tapY[idx] = y;
        tapTime[idx] = nowMs;
        tapKeyCode[idx] = keyCode;
        tapRot[idx] = ((tapCounter * 37) % 44) - 22f;
        tapColor[idx] = hueForKey(keyCode, x);

        lumenColor = tapColor[idx];
        vuEnergy = Math.min(1.0f, vuEnergy + 0.42f);

        // Boost spectrum equalizer bars near tap X
        if (worldW > 0) {
            float norm = Math.max(0f, Math.min(1f, x / worldW));
            int center = Math.round(norm * (SPECTRUM_BARS - 1));
            for (int i = 0; i < SPECTRUM_BARS; i++) {
                int dist = Math.abs(i - center);
                if (dist <= 3) {
                    float boost = (1.0f - dist * 0.24f) * (keyCode == KEYCODE_ENTER || keyCode == KEYCODE_ACTION ? 1.0f : 0.78f);
                    specLevels[i] = Math.min(1.0f, Math.max(specLevels[i], boost));
                    if (specLevels[i] > specPeaks[i]) specPeaks[i] = specLevels[i];
                }
            }
        }

        boolean isEnter = keyCode == KEYCODE_ENTER || keyCode == KEYCODE_ACTION;
        boolean isDel = keyCode == KEYCODE_DEL;
        boolean isSpace = keyCode == KEYCODE_SPACE;
        if (isEnter || (tapCounter % 4 == 0)) {
            lightningAlpha = Math.max(lightningAlpha, isEnter ? 0.55f : 0.22f);
            shootingStarProg = 0f;
            shootingStarX = x;
            shootingStarY = Math.max(12f * density, y * 0.3f);
        }

        // Buddy reactions
        if (isEnter) tokHopStartMs = nowMs;
        else if (isDel) tokWinceStartMs = nowMs;

        if ((isEnter || isSpace || tapCounter % 3 == 0) && (nowMs - pawReachStartMs) > PAW_REACH_DURATION_MS + 140L) {
            pawReachStartMs = nowMs;
            pawTargetX = x;
            pawTargetY = y;
        }
    }

    public void onSwipeMove(float x, float y, long nowMs) {
        if (startMs == 0L) startMs = nowMs;
        trX[trWriteIdx] = x;
        trY[trWriteIdx] = y;
        trTime[trWriteIdx] = nowMs;
        trWriteIdx = (trWriteIdx + 1) % MAX_TRAIL;
        if (trCount < MAX_TRAIL) trCount++;
        lastTapX = x;
        lastTapY = y;
        lastTapMs = nowMs;
        hasTapTarget = true;
    }

    public void clearTransientEffects() {
        for (int i = 0; i < MAX_TAPS; i++) tapActive[i] = false;
        trCount = 0;
        trWriteIdx = 0;
        vuEnergy = 0f;
        lightningAlpha = 0f;
        shootingStarProg = -1f;
        for (int i = 0; i < SPECTRUM_BARS; i++) specLevels[i] = specPeaks[i] = 0f;
    }

    public boolean hasActiveTransientAnimations(long nowMs, RamblerLiveThemesSettings.Config cfg) {
        if (cfg == null) return false;
        if ((nowMs - pawReachStartMs) < PAW_REACH_DURATION_MS) return true;
        if ((nowMs - tokHopStartMs) < TOK_HOP_MS) return true;
        if ((nowMs - tokWinceStartMs) < TOK_WINCE_MS) return true;
        if (lightningAlpha > 0.02f || shootingStarProg >= 0f || vuEnergy > 0.03f) return true;
        for (int i = 0; i < MAX_TAPS; i++) {
            if (tapActive[i] && (nowMs - tapTime[i]) < tapDurationMs(cfg.tapEffect)) return true;
        }
        if (cfg.swipeTrail && trCount > 0) {
            int latest = (trWriteIdx - 1 + MAX_TRAIL) % MAX_TRAIL;
            if ((nowMs - trTime[latest]) < TRAIL_LIFE_MS) return true;
        }
        for (int i = 0; i < SPECTRUM_BARS; i++) {
            if (specLevels[i] > 0.02f || specPeaks[i] > 0.02f) return true;
        }
        return false;
    }

    /**
     * Returns next frame delay in ms, or -1 if the frame loop can sleep (0% CPU drain).
     */
    public long recommendedFrameDelayMs(long nowMs, RamblerLiveThemesSettings.Config cfg,
            boolean powerSave, boolean reducedMotion) {
        if (cfg == null || !cfg.enabled || !cfg.hasVisualLayer()) return -1L;
        boolean transients = hasActiveTransientAnimations(nowMs, cfg);
        if ("reduced_static".equals(cfg.perfMode) || reducedMotion) {
            return transients ? 33L : -1L;
        }
        long idleMs = nowMs - lastTapMs;
        if (!cfg.hasAnimatedScene() && "none".equals(cfg.buddy) && !transients) return -1L;
        if (!cfg.hasAnimatedScene() && !"none".equals(cfg.buddy) && !transients && idleMs > SLEEP_IDLE_MS + 1200L) {
            return 220L; // gentle sleepy Zzz drift
        }
        if ("battery_30".equals(cfg.perfMode) || powerSave) {
            return transients ? 33L : 50L;
        }
        if (transients || idleMs < 2200L) return 16L; // smooth 60fps during active typing
        if (idleMs < 6000L) return 33L;
        return 66L; // calm ambient motion when idle
    }

    public void drawBackground(Canvas canvas, int w, int h, long nowMs, RamblerLiveThemesSettings.Config cfg) {
        if (canvas == null || w <= 0 || h <= 0 || cfg == null) return;
        ensureWorld(w, h, nowMs);
        float dt = computeDt(nowMs);
        stepSimulation(dt, nowMs, cfg);

        String scene = cfg.scene;
        if ("none".equals(scene)) {
            int deckColor = 0;
            if ("matte_3d_dark".equals(cfg.surface)) deckColor = Color.rgb(0x14, 0x14, 0x17);
            else if ("matte_3d_light".equals(cfg.surface)) deckColor = Color.rgb(0xE9, 0xE7, 0xE3);
            else if ("brushed_metal".equals(cfg.surface)) deckColor = Color.rgb(0x17, 0x1A, 0x1F);
            else if ("retro_bevel".equals(cfg.surface)) deckColor = Color.rgb(0xD8, 0xD5, 0xCE);
            if (deckColor != 0) {
                bgPaint.setShader(null);
                bgPaint.setStyle(Paint.Style.FILL);
                bgPaint.setColor(deckColor);
                canvas.drawRect(0f, 0f, w, h, bgPaint);
            }
            return;
        }

        ensureBackgroundShader(scene, w, h);
        bgPaint.setShader(cachedBgShader);
        canvas.drawRect(0f, 0f, w, h, bgPaint);

        float t = (nowMs - startMs) * 0.001f;
        int accent = cfg.resolvedAccentArgb();
        switch (scene) {
            case "koi" -> drawKoiPond(canvas, w, h, t);
            case "sakura" -> drawSakuraScene(canvas, w, h, t);
            case "fireflies" -> drawFirefliesScene(canvas, w, h, t);
            case "monsoon" -> drawMonsoonScene(canvas, w, h, t);
            case "lanterns" -> drawLanternsScene(canvas, w, h, t);
            case "saturn" -> drawSaturnScene(canvas, w, h, t);
            case "skyline" -> drawSkylineScene(canvas, w, h, t, accent);
            case "liquid_glass" -> drawLiquidGlassScene(canvas, w, h, t, accent);
            case "spectrum" -> drawSpectrumScene(canvas, w, h, accent);
            case "neon_drive" -> drawNeonDriveScene(canvas, w, h, t);
            case "lumen" -> drawLumenScene(canvas, w, h);
            case "bitpop" -> drawBitpopScene(canvas, w, h, t, accent);
            case "hifi" -> drawHiFiScene(canvas, w, h, accent);
            case "lofi" -> drawLoFiScene(canvas, w, h, t);
            case "kalimba" -> drawKalimbaScene(canvas, w, h);
            case "vector_hud" -> drawVectorHudScene(canvas, w, h, t, accent);
            case "jelly" -> drawJellyScene(canvas, w, h, t);
            case "aurora" -> drawAuroraScene(canvas, w, h, t);
            case "matrix" -> drawMatrixScene(canvas, w, h, t, accent);
            case "cyber_rain" -> drawCyberRainScene(canvas, w, h, t);
            case "jellyfish" -> drawJellyfishScene(canvas, w, h, t);
            case "nothing_dot" -> drawNothingDotScene(canvas, w, h, t, accent);
            case "magma" -> drawMagmaScene(canvas, w, h, t);
            case "snowfall" -> drawSnowfallScene(canvas, w, h, t);
            case "dune" -> drawDuneScene(canvas, w, h, t);
            case "walnut" -> drawWalnutScene(canvas, w, h);
            case "titanium" -> drawTitaniumScene(canvas, w, h, t, accent);
            case "circuit" -> drawCircuitScene(canvas, w, h, t, accent);
            case "porcelain" -> drawPorcelainScene(canvas, w, h, t);
            case "sakura_day" -> drawSakuraDayScene(canvas, w, h, t);
            case "matcha_paper" -> drawMatchaPaperScene(canvas, w, h, t);
            case "win98" -> drawWin98Scene(canvas, w, h, t);
            default -> {}
        }
    }

    public void drawForeground(Canvas canvas, int w, int h, long nowMs, RamblerLiveThemesSettings.Config cfg) {
        if (canvas == null || w <= 0 || h <= 0 || cfg == null || !cfg.enabled) return;
        ensureWorld(w, h, nowMs);
        int accent = cfg.resolvedAccentArgb();

        if (cfg.swipeTrail) drawSwipeTrail(canvas, nowMs, accent);
        if (!"none".equals(cfg.tapEffect)) drawTapEffects(canvas, nowMs, cfg.tapEffect, accent);
        if (!"none".equals(cfg.buddy)) drawBuddy(canvas, w, h, nowMs, cfg.buddy, accent);
    }

    private void ensureWorld(int w, int h, long nowMs) {
        if (startMs == 0L) startMs = nowMs;
        if (initialized && worldW == w && worldH == h) return;
        boolean firstInit = !initialized;
        worldW = w;
        worldH = h;
        lastTickMs = nowMs;

        if (firstInit) {
            int[] bodyColors = {
                Color.rgb(0xF5, 0xF3, 0xEF), Color.rgb(0xF0, 0x8A, 0x35), Color.rgb(0xF7, 0xC9, 0x5C),
                Color.rgb(0xEA, 0x52, 0x3B), Color.rgb(0xF8, 0xF1, 0xE6), Color.rgb(0xF3, 0x9C, 0x4A)
            };
            int[] spotColors = {
                Color.rgb(0xEA, 0x58, 0x2F), Color.rgb(0x1E, 0x24, 0x28), Color.rgb(0xE8, 0x62, 0x2A),
                Color.rgb(0xFA, 0xF7, 0xF2), Color.rgb(0xD8, 0x3E, 0x30), Color.rgb(0xFA, 0xF5, 0xEA)
            };
            float[] scales = {1.05f, 0.88f, 0.96f, 0.80f, 1.12f, 0.84f};
            for (int i = 0; i < MAX_KOI; i++) {
                float fracX = 0.14f + (i * 0.145f);
                float fracY = (i % 2 == 0) ? 0.30f + (i * 0.08f) : 0.72f - (i * 0.06f);
                koiX[i] = w * fracX;
                koiY[i] = h * Math.max(0.18f, Math.min(0.82f, fracY));
                double a = (i * 1.17) + 0.3;
                float spd = (24f + (i % 3) * 8f) * density * 0.38f;
                koiVx[i] = (float) Math.cos(a) * spd;
                koiVy[i] = (float) Math.sin(a) * spd;
                koiAngle[i] = (float) a;
                koiPhase[i] = i * 1.3f;
                koiScale[i] = scales[i];
                koiBodyColor[i] = bodyColors[i];
                koiSpotColor[i] = spotColors[i];
            }

            padX[0] = w * 0.09f; padY[0] = h * 0.22f; padR[0] = Math.min(w, h) * 0.15f; padRot[0] = 0.4f;
            padX[1] = w * 0.90f; padY[1] = h * 0.18f; padR[1] = Math.min(w, h) * 0.13f; padRot[1] = 2.6f;
            padX[2] = w * 0.86f; padY[2] = h * 0.82f; padR[2] = Math.min(w, h) * 0.17f; padRot[2] = 3.8f;
            padX[3] = w * 0.16f; padY[3] = h * 0.84f; padR[3] = Math.min(w, h) * 0.11f; padRot[3] = 5.1f;

            int[] jellyColors = {
                Color.argb(145, 0xFF, 0x99, 0xB8), Color.argb(140, 0x9E, 0xE6, 0xCF),
                Color.argb(145, 0x9D, 0xC6, 0xFF), Color.argb(140, 0xFF, 0xD2, 0x8F),
                Color.argb(140, 0xD1, 0xA8, 0xFF), Color.argb(135, 0xFF, 0xAE, 0x98),
                Color.argb(135, 0x92, 0xE2, 0xF0)
            };
            for (int i = 0; i < MAX_PARTICLES; i++) {
                float r1 = hash01(i * 17 + 3);
                float r2 = hash01(i * 31 + 11);
                float r3 = hash01(i * 47 + 23);
                pX[i] = r1 * w;
                pY[i] = r2 * h;
                pVx[i] = (r3 - 0.5f) * 26f;
                pVy[i] = (0.35f + r1 * 0.65f) * 28f;
                pPhase[i] = r2 * 6.28318f;
                pSize[i] = 0.55f + r3 * 0.9f;
                pColor[i] = jellyColors[i % jellyColors.length];
            }
            initialized = true;
        } else {
            padX[0] = w * 0.09f; padY[0] = h * 0.22f; padR[0] = Math.min(w, h) * 0.15f;
            padX[1] = w * 0.90f; padY[1] = h * 0.18f; padR[1] = Math.min(w, h) * 0.13f;
            padX[2] = w * 0.86f; padY[2] = h * 0.82f; padR[2] = Math.min(w, h) * 0.17f;
            padX[3] = w * 0.16f; padY[3] = h * 0.84f; padR[3] = Math.min(w, h) * 0.11f;
            for (int i = 0; i < MAX_KOI; i++) {
                koiX[i] = Math.max(20f, Math.min(w - 20f, koiX[i]));
                koiY[i] = Math.max(20f, Math.min(h - 20f, koiY[i]));
            }
        }
        cachedBgScene = null;
    }

    private float computeDt(long nowMs) {
        if (lastTickMs == 0L || nowMs <= lastTickMs) {
            lastTickMs = nowMs;
            return 0.016f;
        }
        float dt = Math.min(0.06f, (nowMs - lastTickMs) * 0.001f);
        lastTickMs = nowMs;
        return dt;
    }

    private void stepSimulation(float dt, long nowMs, RamblerLiveThemesSettings.Config cfg) {
        boolean attract = hasTapTarget && (nowMs - lastTapMs) < 3200L;
        if ("koi".equals(cfg.scene)) {
            float margin = 20f * density;
            float baseSpeed = 42f * density * 0.48f;
            for (int i = 0; i < MAX_KOI; i++) {
                float ax = 0f, ay = 0f;
                if (attract) {
                    float dx = lastTapX - koiX[i];
                    float dy = lastTapY - koiY[i];
                    float d = (float) Math.hypot(dx, dy);
                    if (d > 24f * density) {
                        float pull = (i < 4 ? 1.0f : 0.45f) * 32f * density * 0.5f;
                        ax += (dx / d) * pull;
                        ay += (dy / d) * pull;
                    } else {
                        // Gentle swirl around tap point so fish don't pile up on top of each other
                        ax += (-dy / Math.max(1f, d)) * 18f * density * 0.4f;
                        ay += (dx / Math.max(1f, d)) * 18f * density * 0.4f;
                    }
                }
                // Soft separation between koi
                for (int j = 0; j < MAX_KOI; j++) {
                    if (i == j) continue;
                    float dx = koiX[i] - koiX[j];
                    float dy = koiY[i] - koiY[j];
                    float d = (float) Math.hypot(dx, dy);
                    float minSep = 36f * density;
                    if (d > 1f && d < minSep) {
                        float push = (minSep - d) * 1.4f;
                        ax += (dx / d) * push;
                        ay += (dy / d) * push;
                    }
                }
                // Soft wall turn
                if (koiX[i] < margin) ax += 60f;
                else if (koiX[i] > worldW - margin) ax -= 60f;
                if (koiY[i] < margin) ay += 60f;
                else if (koiY[i] > worldH - margin) ay -= 60f;

                // Subtle organic meandering
                float wander = (float) Math.sin(koiPhase[i] * 0.42f + i) * 14f;
                ax += (float) Math.cos(koiAngle[i] + 1.57f) * wander;
                ay += (float) Math.sin(koiAngle[i] + 1.57f) * wander;

                koiVx[i] += ax * dt;
                koiVy[i] += ay * dt;
                float spd = (float) Math.hypot(koiVx[i], koiVy[i]);
                float targetSpd = baseSpeed * (attract ? 1.28f : 0.82f) * (0.86f + (i % 3) * 0.12f);
                if (spd > 1f) {
                    float blended = spd + (targetSpd - spd) * Math.min(1f, dt * 2.5f);
                    koiVx[i] = (koiVx[i] / spd) * blended;
                    koiVy[i] = (koiVy[i] / spd) * blended;
                }
                koiX[i] += koiVx[i] * dt;
                koiY[i] += koiVy[i] * dt;
                float desired = (float) Math.atan2(koiVy[i], koiVx[i]);
                float diff = wrapAngle(desired - koiAngle[i]);
                koiAngle[i] += diff * Math.min(1f, dt * 5.2f);
                koiPhase[i] += dt * (4.2f + (attract ? 2.4f : 0f));
            }
        } else if ("sakura".equals(cfg.scene)) {
            for (int i = 0; i < 18; i++) {
                pX[i] += (18f + (float) Math.sin(nowMs * 0.001f + pPhase[i]) * 18f) * dt;
                pY[i] += (22f + pSize[i] * 20f) * dt;
                if (pY[i] > worldH + 14f) { pY[i] = -12f; pX[i] = hash01(i * 19 + (int) (nowMs & 255)) * worldW; }
                if (pX[i] > worldW + 14f) pX[i] = -12f;
            }
        } else if ("fireflies".equals(cfg.scene)) {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                float dx = (float) Math.cos(nowMs * 0.0008f + pPhase[i]) * 14f;
                float dy = (float) Math.sin(nowMs * 0.0011f + pPhase[i] * 1.4f) * 12f;
                if (attract && i < 10) {
                    dx += (lastTapX - pX[i]) * 0.35f;
                    dy += (lastTapY - pY[i]) * 0.35f;
                }
                pX[i] = (pX[i] + dx * dt + worldW) % Math.max(1, worldW);
                pY[i] = (pY[i] + dy * dt + worldH) % Math.max(1, worldH);
            }
        } else if ("lanterns".equals(cfg.scene)) {
            for (int i = 0; i < 10; i++) {
                pY[i] -= (10f + pSize[i] * 14f) * dt;
                pX[i] += (float) Math.sin(nowMs * 0.0007f + pPhase[i]) * 9f * dt;
                if (pY[i] < -28f) { pY[i] = worldH + 24f; pX[i] = worldW * (0.08f + hash01(i * 41 + 7) * 0.84f); }
            }
        } else if ("monsoon".equals(cfg.scene)) {
            for (int i = 0; i < MAX_PARTICLES; i++) {
                pX[i] -= 115f * dt;
                pY[i] += 360f * dt;
                if (pY[i] > worldH + 20f || pX[i] < -20f) {
                    pY[i] = -20f - hash01(i * 13 + (int) (nowMs & 63)) * 50f;
                    pX[i] = hash01(i * 29 + (int) (nowMs & 127)) * (worldW + 90f);
                }
            }
        } else if ("jelly".equals(cfg.scene)) {
            for (int i = 0; i < 7; i++) {
                pX[i] += (float) Math.sin(nowMs * 0.0006f + pPhase[i]) * 12f * dt;
                pY[i] += (float) Math.cos(nowMs * 0.0005f + pPhase[i] * 1.3f) * 10f * dt;
            }
        }

        // Decay reactive meters
        for (int i = 0; i < SPECTRUM_BARS; i++) {
            specLevels[i] = Math.max(0f, specLevels[i] - dt * 1.85f);
            specPeaks[i] = Math.max(specLevels[i], specPeaks[i] - dt * 0.55f);
        }
        vuEnergy = Math.max(0f, vuEnergy - dt * 1.9f);
        lightningAlpha = Math.max(0f, lightningAlpha - dt * 2.6f);
        if (shootingStarProg >= 0f) {
            shootingStarProg += dt * 1.8f;
            if (shootingStarProg >= 1.0f) shootingStarProg = -1f;
        }
    }

    private void ensureBackgroundShader(String scene, int w, int h) {
        if (scene.equals(cachedBgScene) && cachedBgW == w && cachedBgH == h && cachedBgShader != null) return;
        cachedBgScene = scene;
        cachedBgW = w;
        cachedBgH = h;
        int cTop, cBot;
        switch (scene) {
            case "koi" -> { cTop = Color.rgb(0x06, 0x26, 0x2B); cBot = Color.rgb(0x0A, 0x3D, 0x3F); }
            case "sakura" -> { cTop = Color.rgb(0x1C, 0x13, 0x29); cBot = Color.rgb(0x3E, 0x21, 0x42); }
            case "fireflies" -> { cTop = Color.rgb(0x09, 0x14, 0x23); cBot = Color.rgb(0x0E, 0x2B, 0x2A); }
            case "monsoon" -> { cTop = Color.rgb(0x0C, 0x16, 0x24); cBot = Color.rgb(0x1A, 0x2A, 0x3B); }
            case "lanterns" -> { cTop = Color.rgb(0x0D, 0x12, 0x2B); cBot = Color.rgb(0x28, 0x1B, 0x3D); }
            case "saturn" -> { cTop = Color.rgb(0x09, 0x0A, 0x1E); cBot = Color.rgb(0x1B, 0x16, 0x3B); }
            case "skyline" -> { cTop = Color.rgb(0x12, 0x14, 0x31); cBot = Color.rgb(0x31, 0x1F, 0x43); }
            case "liquid_glass" -> { cTop = Color.rgb(0x0A, 0x1D, 0x30); cBot = Color.rgb(0x10, 0x32, 0x44); }
            case "spectrum" -> { cTop = Color.rgb(0x0E, 0x0E, 0x18); cBot = Color.rgb(0x1C, 0x12, 0x2E); }
            case "neon_drive" -> { cTop = Color.rgb(0x13, 0x08, 0x29); cBot = Color.rgb(0x35, 0x0E, 0x42); }
            case "lumen" -> { cTop = Color.rgb(0x0B, 0x0C, 0x10); cBot = Color.rgb(0x14, 0x15, 0x1D); }
            case "bitpop" -> { cTop = Color.rgb(0x0B, 0x10, 0x22); cBot = Color.rgb(0x16, 0x1E, 0x3A); }
            case "hifi" -> { cTop = Color.rgb(0x1F, 0x20, 0x23); cBot = Color.rgb(0x14, 0x15, 0x17); }
            case "lofi" -> { cTop = Color.rgb(0x19, 0x16, 0x2A); cBot = Color.rgb(0x36, 0x24, 0x2E); }
            case "kalimba" -> { cTop = Color.rgb(0x31, 0x20, 0x14); cBot = Color.rgb(0x1E, 0x13, 0x0B); }
            case "vector_hud" -> { cTop = Color.rgb(0x07, 0x15, 0x1C); cBot = Color.rgb(0x0B, 0x22, 0x2A); }
            case "jelly" -> { cTop = Color.rgb(0xF6, 0xE6, 0xEE); cBot = Color.rgb(0xDF, 0xEE, 0xF8); }
            case "aurora" -> { cTop = Color.rgb(0x06, 0x0F, 0x1F); cBot = Color.rgb(0x0D, 0x2B, 0x2C); }
            case "matrix" -> { cTop = Color.rgb(0x04, 0x0B, 0x06); cBot = Color.rgb(0x06, 0x1A, 0x0D); }
            case "cyber_rain" -> { cTop = Color.rgb(0x14, 0x09, 0x24); cBot = Color.rgb(0x0B, 0x1F, 0x35); }
            case "jellyfish" -> { cTop = Color.rgb(0x03, 0x0B, 0x1C); cBot = Color.rgb(0x06, 0x23, 0x3B); }
            case "nothing_dot" -> { cTop = Color.rgb(0x0C, 0x0C, 0x0D); cBot = Color.rgb(0x14, 0x14, 0x16); }
            case "magma" -> { cTop = Color.rgb(0x14, 0x09, 0x0A); cBot = Color.rgb(0x2F, 0x10, 0x0A); }
            case "snowfall" -> { cTop = Color.rgb(0x0C, 0x18, 0x2A); cBot = Color.rgb(0x1D, 0x31, 0x4A); }
            case "dune" -> { cTop = Color.rgb(0x2E, 0x16, 0x24); cBot = Color.rgb(0x7B, 0x3B, 0x20); }
            case "walnut" -> { cTop = Color.rgb(0x2A, 0x1B, 0x12); cBot = Color.rgb(0x1B, 0x11, 0x0B); }
            case "titanium" -> { cTop = Color.rgb(0x1F, 0x23, 0x2B); cBot = Color.rgb(0x11, 0x14, 0x19); }
            case "circuit" -> { cTop = Color.rgb(0x0C, 0x13, 0x16); cBot = Color.rgb(0x16, 0x20, 0x22); }
            case "porcelain" -> { cTop = Color.rgb(0xF3, 0xF5, 0xF7); cBot = Color.rgb(0xE0, 0xE7, 0xEE); }
            case "sakura_day" -> { cTop = Color.rgb(0xFD, 0xEE, 0xF3); cBot = Color.rgb(0xF7, 0xDC, 0xE6); }
            case "matcha_paper" -> { cTop = Color.rgb(0xEC, 0xF2, 0xE6); cBot = Color.rgb(0xD8, 0xE3, 0xCE); }
            case "win98" -> { cTop = Color.rgb(0x00, 0x7A, 0x7A); cBot = Color.rgb(0x00, 0x62, 0x66); }
            default -> { cTop = Color.rgb(0x12, 0x12, 0x15); cBot = Color.rgb(0x1A, 0x1A, 0x1F); }
        }
        cachedBgShader = new LinearGradient(0f, 0f, 0f, h, cTop, cBot, Shader.TileMode.CLAMP);
    }

    private void drawKoiPond(Canvas canvas, int w, int h, float t) {
        // Subtle caustic pond shimmer lines
        strokePaint.setColor(Color.argb(26, 0x7A, 0xE8, 0xE2));
        strokePaint.setStrokeWidth(1.5f * density);
        for (int i = 0; i < 4; i++) {
            float cy = h * (0.22f + i * 0.21f);
            path.reset();
            path.moveTo(0f, cy);
            for (int s = 1; s <= 6; s++) {
                float sx = (w * s) / 6f;
                float sy = cy + (float) Math.sin(t * 1.1f + s * 1.1f + i * 2.0f) * (5f * density);
                path.lineTo(sx, sy);
            }
            canvas.drawPath(path, strokePaint);
        }

        // Articulated koi fish swimming beneath lily pads
        for (int i = 0; i < MAX_KOI; i++) {
            drawSingleKoi(canvas, i);
        }
        // Deep-water glaze so koi sit authentically submerged beneath glass keys & crisp labels
        canvas.drawColor(Color.argb(64, 0x06, 0x26, 0x2B));

        // Floating lily pads along corners with notch & radial veins
        for (int i = 0; i < MAX_PADS; i++) {
            canvas.save();
            canvas.translate(padX[i], padY[i] + (float) Math.sin(t * 0.8f + i) * 1.6f * density);
            canvas.rotate((float) Math.toDegrees(padRot[i] + Math.sin(t * 0.35f + i) * 0.04));
            float r = padR[i];
            fillPaint.setColor(Color.argb(46, 0, 0, 0));
            rect.set(-r + 3f, -r + 4f, r + 3f, r + 4f);
            canvas.drawArc(rect, 18f, 326f, true, fillPaint);

            fillPaint.setColor(Color.argb(145, 0x1E, 0x5E, 0x45));
            rect.set(-r, -r, r, r);
            canvas.drawArc(rect, 18f, 326f, true, fillPaint);

            strokePaint.setColor(Color.argb(90, 0x4D, 0xA8, 0x7A));
            strokePaint.setStrokeWidth(1.0f * density);
            for (int v = 0; v < 5; v++) {
                double va = Math.toRadians(60 + v * 60);
                canvas.drawLine(0f, 0f, (float) Math.cos(va) * r * 0.88f, (float) Math.sin(va) * r * 0.88f, strokePaint);
            }
            canvas.restore();
        }
    }

    private void drawSingleKoi(Canvas canvas, int i) {
        float sc = koiScale[i] * density;
        float sway = (float) Math.sin(koiPhase[i]) * 0.22f;
        canvas.save();
        canvas.translate(koiX[i], koiY[i]);
        canvas.rotate((float) Math.toDegrees(koiAngle[i]));

        // Soft underwater drop shadow
        fillPaint.setColor(Color.argb(58, 0, 10, 12));
        rect.set(-18f * sc, -6f * sc + 5f * density, 14f * sc, 7f * sc + 5f * density);
        canvas.drawOval(rect, fillPaint);

        // Pectoral fins
        fillPaint.setColor(Color.argb(165, 0xFA, 0xF5, 0xEC));
        canvas.save();
        canvas.translate(4f * sc, -5.5f * sc);
        canvas.rotate(-28f + sway * 24f);
        rect.set(-6f * sc, -3.5f * sc, 4f * sc, 1.8f * sc);
        canvas.drawOval(rect, fillPaint);
        canvas.restore();

        canvas.save();
        canvas.translate(4f * sc, 5.5f * sc);
        canvas.rotate(28f - sway * 24f);
        rect.set(-6f * sc, -1.8f * sc, 4f * sc, 3.5f * sc);
        canvas.drawOval(rect, fillPaint);
        canvas.restore();

        // Undulating tail fin
        float tailTipY = sway * 16f * sc;
        path.reset();
        path.moveTo(-12f * sc, 0f);
        path.quadTo(-20f * sc, tailTipY * 0.55f - 6.5f * sc, -25f * sc, tailTipY - 7.5f * sc);
        path.quadTo(-19f * sc, tailTipY, -25f * sc, tailTipY + 7.5f * sc);
        path.quadTo(-20f * sc, tailTipY * 0.55f + 6.5f * sc, -12f * sc, 0f);
        path.close();
        fillPaint.setColor(Color.argb(200, 0xF8, 0xEB, 0xDD));
        canvas.drawPath(path, fillPaint);

        // Multi-segment tapered body
        fillPaint.setColor(koiBodyColor[i]);
        rect.set(-16f * sc, -3.8f * sc + sway * 3.5f * sc, -5f * sc, 3.8f * sc + sway * 3.5f * sc);
        canvas.drawOval(rect, fillPaint);
        rect.set(-9f * sc, -5.8f * sc, 11f * sc, 5.8f * sc);
        canvas.drawOval(rect, fillPaint);
        rect.set(4f * sc, -5.0f * sc, 15.5f * sc, 5.0f * sc);
        canvas.drawOval(rect, fillPaint);

        // Calico markings
        fillPaint.setColor(koiSpotColor[i]);
        rect.set(-4f * sc, -4.0f * sc, 4f * sc, 3.6f * sc);
        canvas.drawOval(rect, fillPaint);
        canvas.drawCircle(9.5f * sc, -1.2f * sc, 2.8f * sc, fillPaint);
        canvas.drawCircle(-10f * sc, sway * 2.2f * sc, 2.2f * sc, fillPaint);

        // Tiny dark eyes
        fillPaint.setColor(Color.rgb(0x16, 0x16, 0x1A));
        canvas.drawCircle(11.8f * sc, -2.9f * sc, 0.9f * sc, fillPaint);
        canvas.drawCircle(11.8f * sc, 2.9f * sc, 0.9f * sc, fillPaint);
        canvas.restore();
    }

    private void drawSakuraScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 18; i++) {
            canvas.save();
            canvas.translate(pX[i], pY[i]);
            canvas.rotate((t * 48f + i * 37f) % 360f);
            float sz = (4.5f + pSize[i] * 5f) * density;
            fillPaint.setColor(Color.argb(175, 0xFF, 0xB7, 0xD0));
            rect.set(-sz, -sz * 0.52f, sz, sz * 0.52f);
            canvas.drawOval(rect, fillPaint);
            fillPaint.setColor(Color.argb(120, 0xFF, 0xE6, 0xEF));
            canvas.drawCircle(-sz * 0.25f, 0f, sz * 0.24f, fillPaint);
            canvas.restore();
        }
    }

    private void drawFirefliesScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            float pulse = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(t * (2.2f + pSize[i]) + pPhase[i]));
            float r = (3f + pSize[i] * 3.5f) * density;
            fillPaint.setColor(Color.argb(Math.round(pulse * 55f), 0xFA, 0xDA, 0x5E));
            canvas.drawCircle(pX[i], pY[i], r * 2.4f, fillPaint);
            fillPaint.setColor(Color.argb(Math.round(pulse * 225f), 0xFF, 0xF3, 0xB0));
            canvas.drawCircle(pX[i], pY[i], r * 0.62f, fillPaint);
        }
    }

    private void drawMonsoonScene(Canvas canvas, int w, int h, float t) {
        strokePaint.setColor(Color.argb(105, 0xB8, 0xDA, 0xF2));
        strokePaint.setStrokeWidth(1.1f * density);
        for (int i = 0; i < MAX_PARTICLES; i++) {
            float len = (10f + pSize[i] * 14f) * density;
            canvas.drawLine(pX[i], pY[i], pX[i] - len * 0.32f, pY[i] + len, strokePaint);
        }
        // Ambient puddle rings
        strokePaint.setColor(Color.argb(55, 0x8F, 0xD0, 0xF5));
        for (int i = 0; i < 4; i++) {
            float p = (t * 0.65f + i * 0.25f) % 1.0f;
            float rx = w * (0.15f + i * 0.24f);
            float ry = h * (0.35f + (i % 2) * 0.38f);
            strokePaint.setAlpha(Math.round((1f - p) * 65f));
            canvas.drawOval(rx - p * 36f * density, ry - p * 18f * density, rx + p * 36f * density, ry + p * 18f * density, strokePaint);
        }
        if (lightningAlpha > 0.01f) {
            canvas.drawColor(Color.argb(Math.round(lightningAlpha * 110f), 0xD8, 0xEC, 0xFF));
        }
    }

    private void drawLanternsScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 10; i++) {
            float lx = pX[i], ly = pY[i], s = (7f + pSize[i] * 9f) * density;
            fillPaint.setColor(Color.argb(38, 0xFF, 0xB3, 0x47));
            canvas.drawCircle(lx, ly, s * 2.2f, fillPaint);
            fillPaint.setColor(Color.argb(220, 0xFF, 0xA8, 0x3D));
            rect.set(lx - s * 0.58f, ly - s * 0.85f, lx + s * 0.58f, ly + s * 0.72f);
            canvas.drawRoundRect(rect, s * 0.35f, s * 0.35f, fillPaint);
            fillPaint.setColor(Color.argb(240, 0xFF, 0xEA, 0x9C));
            canvas.drawCircle(lx, ly + s * 0.25f, s * 0.28f, fillPaint);
        }
    }

    private void drawSaturnScene(Canvas canvas, int w, int h, float t) {
        // Twinkling stars
        for (int i = 0; i < MAX_PARTICLES; i++) {
            float tw = 0.4f + 0.6f * (0.5f + 0.5f * (float) Math.sin(t * 2.5f + pPhase[i]));
            fillPaint.setColor(Color.argb(Math.round(tw * 210f), 0xEE, 0xF2, 0xFF));
            canvas.drawCircle(pX[i], pY[i], (0.9f + pSize[i] * 1.1f) * density, fillPaint);
        }
        // Tilted ringed Saturn
        float sx = w * 0.74f, sy = h * 0.36f, r = Math.min(w, h) * 0.19f;
        canvas.save();
        canvas.translate(sx, sy);
        canvas.rotate(-18f);
        strokePaint.setColor(Color.argb(120, 0xD8, 0xC6, 0xFF));
        strokePaint.setStrokeWidth(6f * density);
        rect.set(-r * 2.05f, -r * 0.42f, r * 2.05f, r * 0.42f);
        canvas.drawArc(rect, 180f, 180f, false, strokePaint);
        fillPaint.setColor(Color.rgb(0x8C, 0x72, 0xBE));
        canvas.drawCircle(0f, 0f, r, fillPaint);
        fillPaint.setColor(Color.argb(95, 0xF5, 0xD4, 0x91));
        canvas.drawCircle(-r * 0.25f, -r * 0.2f, r * 0.65f, fillPaint);
        strokePaint.setColor(Color.argb(180, 0xF0, 0xDF, 0xFF));
        canvas.drawArc(rect, 0f, 180f, false, strokePaint);
        canvas.restore();

        if (shootingStarProg >= 0f) {
            float sx0 = shootingStarX + shootingStarProg * 160f * density;
            float sy0 = shootingStarY + shootingStarProg * 72f * density;
            strokePaint.setColor(Color.argb(Math.round((1f - shootingStarProg) * 235f), 0xFF, 0xFF, 0xFF));
            strokePaint.setStrokeWidth(2.2f * density);
            canvas.drawLine(sx0 - 52f * density, sy0 - 22f * density, sx0, sy0, strokePaint);
        }
    }

    private void drawSkylineScene(Canvas canvas, int w, int h, float t, int accent) {
        fillPaint.setColor(Color.argb(215, 0x0C, 0x0E, 0x1E));
        int cols = 10;
        float bw = w / (float) cols;
        for (int i = 0; i < cols; i++) {
            float bh = h * (0.28f + hash01(i * 13 + 5) * 0.56f);
            float x0 = i * bw;
            float y0 = h - bh;
            canvas.drawRect(x0 + 2f, y0, x0 + bw - 2f, h, fillPaint);
            // Warm flickering windows
            for (int r = 0; r < 5; r++) {
                float wy = y0 + 12f * density + r * 15f * density;
                if (wy > h - 8f * density) break;
                for (int c = 0; c < 3; c++) {
                    float lit = hash01(i * 37 + r * 11 + c * 7);
                    boolean active = lit > (0.58f - vuEnergy * 0.35f);
                    if (!active) continue;
                    fillPaint.setColor(lit > 0.85f ? accent : Color.argb(175, 0xFF, 0xD2, 0x7A));
                    canvas.drawRect(x0 + 6f * density + c * (bw * 0.27f), wy,
                            x0 + 13f * density + c * (bw * 0.27f), wy + 6f * density, fillPaint);
                }
            }
            fillPaint.setColor(Color.argb(215, 0x0C, 0x0E, 0x1E));
        }
    }

    private void drawLiquidGlassScene(Canvas canvas, int w, int h, float t, int accent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && canvas.isHardwareAccelerated()) {
            if (tryDrawLiquidAgsl(canvas, w, h, t)) return;
        }
        float cx = hasTapTarget ? lastTapX : w * (0.5f + 0.28f * (float) Math.sin(t * 0.65f));
        float cy = hasTapTarget ? lastTapY : h * 0.48f;
        fillPaint.setColor(Color.argb(65, Color.red(accent), Color.green(accent), Color.blue(accent)));
        canvas.drawCircle(cx, cy, Math.min(w, h) * 0.56f, fillPaint);
        for (int i = 0; i < 4; i++) {
            float off = (float) Math.sin(t * 0.7f + i * 1.4f) * (w * 0.16f);
            strokePaint.setStrokeWidth((18f + i * 6f) * density);
            strokePaint.setColor(Color.argb(24, 0xE0, 0xF7, 0xFF));
            canvas.drawLine(w * (0.1f + i * 0.26f) + off, -20f, w * (0.3f + i * 0.22f) - off, h + 20f, strokePaint);
        }
    }

    private boolean tryDrawLiquidAgsl(Canvas canvas, int w, int h, float t) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false;
        try {
            if (!agslAttempted) {
                agslAttempted = true;
                Class<?> rsCls = Class.forName("android.graphics.RuntimeShader");
                Constructor<?> ctor = rsCls.getConstructor(String.class);
                String agsl = "uniform float2 uRes; uniform float uTime; uniform float2 uTap;"
                        + "half4 main(float2 p) {"
                        + " float2 uv = p / uRes;"
                        + " float w1 = sin(uv.x * 7.0 + uTime * 1.1) * cos(uv.y * 5.0 - uTime * 0.8);"
                        + " float d = length(p - uTap) / max(1.0, uRes.x * 0.4);"
                        + " float glow = exp(-d * 2.2) * 0.45;"
                        + " half3 col = half3(0.05, 0.16, 0.26) + half3(0.08, 0.24, 0.30) * (0.5 + 0.5 * w1) + half3(0.20, 0.75, 0.85) * glow;"
                        + " return half4(col, 1.0); }";
                agslShader = ctor.newInstance(agsl);
                agslSetFloat2 = rsCls.getMethod("setFloatUniform", String.class, float.class, float.class);
                agslSetFloat1 = rsCls.getMethod("setFloatUniform", String.class, float.class);
            }
            if (agslShader == null) return false;
            agslSetFloat2.invoke(agslShader, "uRes", (float) w, (float) h);
            agslSetFloat1.invoke(agslShader, "uTime", t);
            agslSetFloat2.invoke(agslShader, "uTap", hasTapTarget ? lastTapX : w * 0.5f, hasTapTarget ? lastTapY : h * 0.5f);
            bgPaint.setShader((Shader) agslShader);
            canvas.drawRect(0f, 0f, w, h, bgPaint);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void drawSpectrumScene(Canvas canvas, int w, int h, int accent) {
        float gap = 3f * density;
        float barW = (w - gap * (SPECTRUM_BARS + 1)) / SPECTRUM_BARS;
        float baseH = h * 0.14f;
        for (int i = 0; i < SPECTRUM_BARS; i++) {
            float x0 = gap + i * (barW + gap);
            float level = Math.max(0.05f, specLevels[i]);
            float bh = baseH + level * (h * 0.68f);
            float frac = i / (float) (SPECTRUM_BARS - 1);
            hsvTmp[0] = (205f + frac * 115f) % 360f;
            hsvTmp[1] = 0.72f;
            hsvTmp[2] = 0.96f;
            fillPaint.setColor(Color.HSVToColor(165, hsvTmp));
            rect.set(x0, h - bh, x0 + barW, h - 2f);
            canvas.drawRoundRect(rect, 3f * density, 3f * density, fillPaint);

            float peakY = h - (baseH + specPeaks[i] * (h * 0.68f)) - 4f * density;
            fillPaint.setColor(Color.argb(230, 0xFF, 0xFF, 0xFF));
            canvas.drawRect(x0, Math.max(4f, peakY), x0 + barW, Math.max(6f, peakY + 2.5f * density), fillPaint);
        }
    }

    private void drawNeonDriveScene(Canvas canvas, int w, int h, float t) {
        float horizonY = h * 0.44f;
        float sunR = Math.min(w, h) * 0.24f;
        fillPaint.setColor(Color.argb(215, 0xFF, 0x5E, 0x9C));
        canvas.drawCircle(w * 0.5f, horizonY - sunR * 0.28f, sunR, fillPaint);
        // Retro sun stripes
        fillPaint.setColor(Color.rgb(0x1D, 0x0B, 0x33));
        for (int s = 0; s < 4; s++) {
            float sy = horizonY - sunR * (0.04f + s * 0.14f);
            canvas.drawRect(w * 0.5f - sunR, sy, w * 0.5f + sunR, sy + (2.5f + s * 0.8f) * density, fillPaint);
        }
        // Perspective scrolling neon grid
        strokePaint.setColor(Color.argb(145, 0x22, 0xD3, 0xEE));
        strokePaint.setStrokeWidth(1.2f * density);
        float scroll = (t * 0.9f) % 1.0f;
        for (int i = 0; i < 6; i++) {
            float p = (i + scroll) / 6f;
            float gy = horizonY + (p * p) * (h - horizonY);
            canvas.drawLine(0f, gy, w, gy, strokePaint);
        }
        strokePaint.setColor(Color.argb(110, 0xF4, 0x72, 0xB6));
        for (int i = -4; i <= 4; i++) {
            canvas.drawLine(w * 0.5f + i * (w * 0.04f), horizonY, w * 0.5f + i * (w * 0.24f), h, strokePaint);
        }
    }

    private void drawLumenScene(Canvas canvas, int w, int h) {
        float cx = hasTapTarget ? lastTapX : w * 0.5f;
        float cy = hasTapTarget ? lastTapY : h * 0.5f;
        fillPaint.setColor(Color.argb(72, Color.red(lumenColor), Color.green(lumenColor), Color.blue(lumenColor)));
        canvas.drawCircle(cx, cy, Math.min(w, h) * 0.65f, fillPaint);
    }

    private void drawBitpopScene(Canvas canvas, int w, int h, float t, int accent) {
        strokePaint.setColor(Color.argb(40, 0x38, 0xBD, 0xF8));
        strokePaint.setStrokeWidth(1f * density);
        float step = 22f * density;
        for (float x = 0f; x < w; x += step) canvas.drawLine(x, 0f, x, h, strokePaint);
        for (float y = 0f; y < h; y += step) canvas.drawLine(0f, y, w, y, strokePaint);
        for (int i = 0; i < 8; i++) {
            float bx = pX[i], by = (pY[i] + t * 26f * (0.7f + (i % 3) * 0.3f)) % h;
            fillPaint.setColor(i % 2 == 0 ? Color.argb(140, 0x38, 0xBD, 0xF8) : Color.argb(140, Color.red(accent), Color.green(accent), Color.blue(accent)));
            float sz = 6f * density;
            canvas.drawRect(bx - sz * 0.5f, by - sz * 0.5f, bx + sz * 0.5f, by + sz * 0.5f, fillPaint);
        }
    }

    private void drawHiFiScene(Canvas canvas, int w, int h, int accent) {
        // Dual analog VU meter arcs
        float r = Math.min(w * 0.16f, h * 0.42f);
        for (int m = 0; m < 2; m++) {
            float cx = w * (m == 0 ? 0.28f : 0.72f);
            float cy = h * 0.68f;
            fillPaint.setColor(Color.argb(135, 0x29, 0x22, 0x18));
            canvas.drawCircle(cx, cy, r, fillPaint);
            strokePaint.setColor(Color.argb(165, 0xF2, 0xA9, 0x3B));
            strokePaint.setStrokeWidth(2.0f * density);
            rect.set(cx - r * 0.8f, cy - r * 0.8f, cx + r * 0.8f, cy + r * 0.8f);
            canvas.drawArc(rect, 210f, 120f, false, strokePaint);
            double ang = Math.toRadians(220.0 + Math.min(1.0f, vuEnergy * (m == 0 ? 1.0f : 0.88f)) * 100.0);
            strokePaint.setColor(accent);
            strokePaint.setStrokeWidth(1.8f * density);
            canvas.drawLine(cx, cy, cx + (float) Math.cos(ang) * r * 0.72f, cy + (float) Math.sin(ang) * r * 0.72f, strokePaint);
        }
    }

    private void drawLoFiScene(Canvas canvas, int w, int h, float t) {
        // Warm angled window light shafts + floating dust motes
        fillPaint.setColor(Color.argb(26, 0xFF, 0xCF, 0x8A));
        path.reset();
        path.moveTo(w * 0.08f, 0f);
        path.lineTo(w * 0.36f, 0f);
        path.lineTo(w * 0.66f, h);
        path.lineTo(w * 0.28f, h);
        path.close();
        canvas.drawPath(path, fillPaint);
        for (int i = 0; i < 14; i++) {
            float dx = (pX[i] + t * 5f) % Math.max(1, w);
            float dy = (pY[i] + (float) Math.sin(t + pPhase[i]) * 8f + h) % Math.max(1, h);
            fillPaint.setColor(Color.argb(90, 0xFF, 0xE6, 0xBA));
            canvas.drawCircle(dx, dy, 1.8f * density, fillPaint);
        }
    }

    private void drawKalimbaScene(Canvas canvas, int w, int h) {
        // Warm wood grain lines + metallic tines at bottom
        strokePaint.setColor(Color.argb(28, 0xD6, 0xA8, 0x7A));
        strokePaint.setStrokeWidth(1.6f * density);
        for (int i = 0; i < 8; i++) {
            float y = h * (0.1f + i * 0.12f);
            canvas.drawLine(0f, y, w, y + (i % 2 == 0 ? 4f : -4f) * density, strokePaint);
        }
        int tines = 9;
        float tw = 8f * density;
        for (int i = 0; i < tines; i++) {
            float tx = w * (0.1f + i * 0.1f);
            float th = h * (0.28f + (1f - Math.abs(i - 4) / 4f) * 0.22f);
            fillPaint.setColor(Color.argb(72, 0xDC, 0xE2, 0xEA));
            rect.set(tx - tw * 0.5f, h - th, tx + tw * 0.5f, h);
            canvas.drawRoundRect(rect, tw * 0.4f, tw * 0.4f, fillPaint);
        }
    }

    private void drawVectorHudScene(Canvas canvas, int w, int h, float t, int accent) {
        strokePaint.setColor(Color.argb(38, Color.red(accent), Color.green(accent), Color.blue(accent)));
        strokePaint.setStrokeWidth(1f * density);
        float step = 30f * density;
        for (float x = 0f; x < w; x += step) canvas.drawLine(x, 0f, x, h, strokePaint);
        for (float y = 0f; y < h; y += step) canvas.drawLine(0f, y, w, y, strokePaint);
        float cx = w * 0.5f, cy = h * 0.5f, r = Math.min(w, h) * 0.38f;
        canvas.drawCircle(cx, cy, r, strokePaint);
        strokePaint.setColor(Color.argb(120, Color.red(accent), Color.green(accent), Color.blue(accent)));
        strokePaint.setStrokeWidth(2.2f * density);
        rect.set(cx - r, cy - r, cx + r, cy + r);
        canvas.drawArc(rect, (t * 85f) % 360f, 44f, false, strokePaint);
    }

    private void drawJellyScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 7; i++) {
            float r = (24f + pSize[i] * 26f) * density;
            fillPaint.setColor(pColor[i]);
            canvas.drawCircle(pX[i], pY[i], r, fillPaint);
            fillPaint.setColor(Color.argb(115, 0xFF, 0xFF, 0xFF));
            canvas.drawCircle(pX[i] - r * 0.3f, pY[i] - r * 0.3f, r * 0.24f, fillPaint);
        }
    }

    private void drawAuroraScene(Canvas canvas, int w, int h, float t) {
        int[] cols = {Color.argb(56, 0x2E, 0xE6, 0xA6), Color.argb(48, 0x38, 0xBD, 0xF8), Color.argb(44, 0xA7, 0x8B, 0xFA)};
        for (int b = 0; b < 3; b++) {
            path.reset();
            float baseY = h * (0.24f + b * 0.22f);
            path.moveTo(0f, baseY);
            for (int s = 1; s <= 8; s++) {
                float sx = (w * s) / 8f;
                float sy = baseY + (float) Math.sin(t * (0.55f + b * 0.16f) + s * 0.9f + b * 2.1f) * 26f * density;
                path.lineTo(sx, sy);
            }
            path.lineTo(w, baseY + 52f * density);
            path.lineTo(0f, baseY + 52f * density);
            path.close();
            fillPaint.setColor(cols[b]);
            canvas.drawPath(path, fillPaint);
        }
        fillPaint.setColor(Color.argb(150, 0xE2, 0xF3, 0xFF));
        for (int i = 0; i < 16; i++) {
            float sx = (pX[i] + w) % Math.max(1, w);
            float sy = (pY[i] * 0.6f) % Math.max(1, h);
            float tw = 0.35f + 0.65f * (0.5f + 0.5f * (float) Math.sin(t * 1.9f + pPhase[i]));
            fillPaint.setAlpha(Math.round(tw * 165f));
            canvas.drawCircle(sx, sy, 1.3f * density, fillPaint);
        }
    }

    private void drawMatrixScene(Canvas canvas, int w, int h, float t, int accent) {
        textPaint.setTextSize(10f * density);
        int cols = 14;
        float colW = w / (float) cols;
        for (int c = 0; c < cols; c++) {
            float speed = 42f + (c % 5) * 18f;
            float headY = ((t * speed + c * 67f) % (h + 110f * density)) - 30f * density;
            float x = c * colW + colW * 0.35f;
            for (int r = 0; r < 6; r++) {
                float y = headY - r * 14f * density;
                if (y < -12f || y > h + 12f) continue;
                int a = Math.max(18, 210 - r * 34);
                textPaint.setColor(r == 0 ? Color.argb(a, 0xD8, 0xFF, 0xE4) : Color.argb(a, 0x22, 0xC5, 0x5E));
                String ch = ((c + r + (int) (t * 4f)) & 1) == 0 ? "1" : "0";
                canvas.drawText(ch, x, y, textPaint);
            }
        }
    }

    private void drawCyberRainScene(Canvas canvas, int w, int h, float t) {
        strokePaint.setStrokeWidth(1.3f * density);
        for (int i = 0; i < MAX_PARTICLES; i++) {
            float rx = (pX[i] - t * 68f + w * 4f) % Math.max(1, w);
            float ry = (pY[i] + t * (210f + pSize[i] * 140f)) % Math.max(1, h);
            strokePaint.setColor(i % 2 == 0 ? Color.argb(115, 0xF4, 0x72, 0xB6) : Color.argb(115, 0x22, 0xD3, 0xEE));
            canvas.drawLine(rx, ry, rx - 5f * density, ry + 15f * density, strokePaint);
        }
        // Subtle neon reflection floor glow
        fillPaint.setColor(Color.argb(38, 0xF4, 0x72, 0xB6));
        canvas.drawRect(0f, h * 0.78f, w, h, fillPaint);
    }

    private void drawJellyfishScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 4; i++) {
            float jx = w * (0.18f + i * 0.22f) + (float) Math.sin(t * 0.5f + i * 1.7f) * 18f * density;
            float jy = h * (0.34f + (i % 2) * 0.24f) + (float) Math.cos(t * 0.8f + i * 1.3f) * 14f * density;
            float r = (14f + (i % 2) * 5f) * density;
            fillPaint.setColor(Color.argb(34, 0x38, 0xBD, 0xF8));
            canvas.drawCircle(jx, jy, r * 1.9f, fillPaint);
            strokePaint.setColor(Color.argb(145, 0x7D, 0xE2, 0xFF));
            strokePaint.setStrokeWidth(1.2f * density);
            for (int k = -1; k <= 1; k++) {
                float tx = jx + k * r * 0.35f;
                float sway = (float) Math.sin(t * 2.2f + i + k) * 6f * density;
                canvas.drawLine(tx, jy + r * 0.2f, tx + sway, jy + r * 1.9f, strokePaint);
            }
            fillPaint.setColor(Color.argb(115, 0x5C, 0xD6, 0xFF));
            rect.set(jx - r, jy - r * 0.7f, jx + r, jy + r * 0.5f);
            canvas.drawArc(rect, 180f, 180f, true, fillPaint);
        }
    }

    private void drawNothingDotScene(Canvas canvas, int w, int h, float t, int accent) {
        float step = 14f * density;
        for (float y = step * 0.5f; y < h; y += step) {
            for (float x = step * 0.5f; x < w; x += step) {
                float dist = (float) Math.hypot(x - lastTapX, y - lastTapY);
                float wave = hasTapTarget && dist < 96f * density ? (1f - dist / (96f * density)) * vuEnergy : 0f;
                fillPaint.setColor(wave > 0.28f
                        ? Color.argb(Math.round(110 + wave * 130), Color.red(accent), Color.green(accent), Color.blue(accent))
                        : Color.argb(34, 0xE5, 0xE7, 0xEB));
                canvas.drawCircle(x, y, (1.1f + wave * 1.3f) * density, fillPaint);
            }
        }
    }

    private void drawMagmaScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 6; i++) {
            float mx = w * (0.12f + i * 0.16f) + (float) Math.sin(t * 0.4f + i) * 14f * density;
            float my = h * (0.62f + (i % 2) * 0.20f);
            float r = (36f + (i % 3) * 14f) * density;
            fillPaint.setColor(Color.argb(36, 0xF9, 0x73, 0x16));
            canvas.drawCircle(mx, my, r, fillPaint);
        }
        for (int i = 0; i < 16; i++) {
            float ex = (pX[i] + (float) Math.sin(t + pPhase[i]) * 12f + w) % Math.max(1, w);
            float ey = (pY[i] - t * (18f + pSize[i] * 26f) + h * 10f) % Math.max(1, h);
            fillPaint.setColor(Color.argb(175, 0xFB, 0x92, 0x3C));
            canvas.drawCircle(ex, ey, (1.2f + pSize[i] * 1.8f) * density, fillPaint);
        }
    }

    private void drawSnowfallScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < MAX_PARTICLES; i++) {
            float sx = (pX[i] + (float) Math.sin(t * 0.9f + pPhase[i]) * 20f + w * 2f) % Math.max(1, w);
            float sy = (pY[i] + t * (22f + pSize[i] * 24f)) % Math.max(1, h);
            fillPaint.setColor(Color.argb(135 + (i % 4) * 22, 0xE8, 0xF4, 0xFF));
            canvas.drawCircle(sx, sy, (1.4f + pSize[i] * 2.2f) * density, fillPaint);
        }
    }

    private void drawDuneScene(Canvas canvas, int w, int h, float t) {
        // Warm low sun orb + layered desert silhouettes
        fillPaint.setColor(Color.argb(95, 0xFB, 0xBF, 0x24));
        canvas.drawCircle(w * 0.72f, h * 0.34f, Math.min(w, h) * 0.16f, fillPaint);
        int[] layers = {Color.argb(135, 0x6D, 0x2D, 0x28), Color.argb(165, 0x4A, 0x1E, 0x1A)};
        for (int l = 0; l < 2; l++) {
            path.reset();
            float by = h * (0.56f + l * 0.16f);
            path.moveTo(0f, h);
            path.lineTo(0f, by);
            for (int s = 1; s <= 6; s++) {
                float sx = (w * s) / 6f;
                float sy = by + (float) Math.sin(s * 1.15f + l * 2.2f + t * 0.08f) * 16f * density;
                path.lineTo(sx, sy);
            }
            path.lineTo(w, h);
            path.close();
            fillPaint.setColor(layers[l]);
            canvas.drawPath(path, fillPaint);
        }
    }

    private void drawWalnutScene(Canvas canvas, int w, int h) {
        strokePaint.setStrokeWidth(1.8f * density);
        for (int i = 0; i < 14; i++) {
            float y = (h * i) / 13f;
            strokePaint.setColor(i % 2 == 0 ? Color.argb(38, 0x8B, 0x5A, 0x2B) : Color.argb(26, 0x12, 0x0A, 0x06));
            canvas.drawLine(0f, y, w, y + ((i % 3) - 1) * 5f * density, strokePaint);
        }
    }

    private void drawTitaniumScene(Canvas canvas, int w, int h, float t, int accent) {
        strokePaint.setStrokeWidth(0.9f * density);
        for (int i = 0; i < 20; i++) {
            float y = (h * i) / 19f;
            strokePaint.setColor(i % 2 == 0 ? Color.argb(22, 0xFF, 0xFF, 0xFF) : Color.argb(24, 0, 0, 0));
            canvas.drawLine(0f, y, w, y, strokePaint);
        }
        float sweepX = ((t * 48f) % (w + 180f * density)) - 90f * density;
        fillPaint.setColor(Color.argb(18, Color.red(accent), Color.green(accent), Color.blue(accent)));
        canvas.drawRect(sweepX, 0f, sweepX + 46f * density, h, fillPaint);
    }

    private void drawCircuitScene(Canvas canvas, int w, int h, float t, int accent) {
        strokePaint.setColor(Color.argb(46, Color.red(accent), Color.green(accent), Color.blue(accent)));
        strokePaint.setStrokeWidth(1.4f * density);
        for (int i = 0; i < 6; i++) {
            float y = h * (0.16f + i * 0.14f);
            float bend = w * (0.20f + (i % 3) * 0.24f);
            canvas.drawLine(0f, y, bend, y, strokePaint);
            canvas.drawLine(bend, y, bend + 22f * density, y + 18f * density, strokePaint);
            canvas.drawLine(bend + 22f * density, y + 18f * density, w, y + 18f * density, strokePaint);
            fillPaint.setColor(Color.argb(95, Color.red(accent), Color.green(accent), Color.blue(accent)));
            canvas.drawCircle(bend, y, 2.8f * density, fillPaint);
        }
    }

    private void drawPorcelainScene(Canvas canvas, int w, int h, float t) {
        strokePaint.setColor(Color.argb(38, 0x28, 0x9C, 0xA8));
        strokePaint.setStrokeWidth(1.2f * density);
        for (int i = 0; i < 3; i++) {
            float p = (t * 0.22f + i * 0.33f) % 1.0f;
            float cx = w * (0.24f + i * 0.26f), cy = h * 0.52f;
            strokePaint.setAlpha(Math.round((1f - p) * 52f));
            canvas.drawCircle(cx, cy, (20f + p * 82f) * density, strokePaint);
        }
    }

    private void drawSakuraDayScene(Canvas canvas, int w, int h, float t) {
        for (int i = 0; i < 16; i++) {
            float px = (pX[i] + t * 14f) % Math.max(1, w);
            float py = (pY[i] + t * (16f + pSize[i] * 14f)) % Math.max(1, h);
            canvas.save();
            canvas.translate(px, py);
            canvas.rotate((t * 38f + i * 33f) % 360f);
            float sz = (4f + pSize[i] * 4.2f) * density;
            fillPaint.setColor(Color.argb(145, 0xEC, 0x7A, 0xA4));
            rect.set(-sz, -sz * 0.5f, sz, sz * 0.5f);
            canvas.drawOval(rect, fillPaint);
            canvas.restore();
        }
    }

    private void drawMatchaPaperScene(Canvas canvas, int w, int h, float t) {
        fillPaint.setColor(Color.argb(26, 0x4D, 0x7C, 0x4F));
        for (int i = 0; i < 10; i++) {
            float cx = (pX[i] + (float) Math.sin(t * 0.2f + i) * 8f + w) % Math.max(1, w);
            float cy = (pY[i] + h) % Math.max(1, h);
            canvas.drawCircle(cx, cy, (18f + pSize[i] * 22f) * density, fillPaint);
        }
    }

    private void drawWin98Scene(Canvas canvas, int w, int h, float t) {
        // Classic retro teal grid desktop + crisp pixel corner glint
        strokePaint.setColor(Color.argb(28, 0xE0, 0xFF, 0xFF));
        strokePaint.setStrokeWidth(1.0f);
        float step = 28f * density;
        for (float x = 0; x < w; x += step) canvas.drawLine(x, 0f, x, h, strokePaint);
        for (float y = 0; y < h; y += step) canvas.drawLine(0f, y, w, y, strokePaint);
    }

    private void drawSwipeTrail(Canvas canvas, long nowMs, int accent) {
        if (trCount < 2) return;
        int start = (trWriteIdx - trCount + MAX_TRAIL) % MAX_TRAIL;
        for (int k = 1; k < trCount; k++) {
            int i0 = (start + k - 1) % MAX_TRAIL;
            int i1 = (start + k) % MAX_TRAIL;
            long age = nowMs - trTime[i1];
            if (age < 0L || age >= TRAIL_LIFE_MS) continue;
            float alpha = 1f - age / (float) TRAIL_LIFE_MS;
            strokePaint.setColor(Color.argb(Math.round(alpha * 200f), Color.red(accent), Color.green(accent), Color.blue(accent)));
            strokePaint.setStrokeWidth((1.5f + alpha * 6.5f) * density);
            canvas.drawLine(trX[i0], trY[i0], trX[i1], trY[i1], strokePaint);
        }
    }

    private void drawTapEffects(Canvas canvas, long nowMs, String tapEffect, int accent) {
        long dur = tapDurationMs(tapEffect);
        for (int i = 0; i < MAX_TAPS; i++) {
            if (!tapActive[i]) continue;
            long age = nowMs - tapTime[i];
            if (age < 0L || age >= dur) {
                tapActive[i] = false;
                continue;
            }
            float p = age / (float) dur;
            float inv = 1f - p;
            float x = tapX[i], y = tapY[i];
            switch (tapEffect) {
                case "water_ripple" -> {
                    for (int ring = 0; ring < 2; ring++) {
                        float rp = Math.max(0f, p - ring * 0.22f);
                        if (rp <= 0f) continue;
                        float rad = (8f + rp * 54f) * density;
                        strokePaint.setColor(Color.argb(Math.round((1f - rp) * 190f), 0xB8, 0xF2, 0xEE));
                        strokePaint.setStrokeWidth((2.2f - rp * 1.3f) * density);
                        canvas.drawCircle(x, y, rad, strokePaint);
                    }
                }
                case "paw_print" -> drawPawPrint(canvas, x, y, tapRot[i], inv, 1.0f + (1f - inv) * 0.14f,
                        Color.rgb(0xFF, 0xB8, 0xC6));
                case "sakura_burst" -> {
                    for (int b = 0; b < 6; b++) {
                        double ang = Math.toRadians(b * 60 + tapRot[i]);
                        float d = (6f + p * 34f) * density;
                        canvas.save();
                        canvas.translate(x + (float) Math.cos(ang) * d, y + (float) Math.sin(ang) * d);
                        canvas.rotate(p * 140f + b * 40f);
                        fillPaint.setColor(Color.argb(Math.round(inv * 230f), 0xFF, 0xB6, 0xCD));
                        canvas.drawOval(-4f * density, -2f * density, 4f * density, 2f * density, fillPaint);
                        canvas.restore();
                    }
                }
                case "pixel_sparks" -> {
                    float sz = 4.2f * density * inv;
                    for (int b = 0; b < 8; b++) {
                        double ang = Math.toRadians(b * 45 + tapRot[i]);
                        float d = (5f + p * 36f) * density;
                        fillPaint.setColor(Color.argb(Math.round(inv * 240f),
                                b % 2 == 0 ? 0x38 : Color.red(accent),
                                b % 2 == 0 ? 0xBD : Color.green(accent),
                                b % 2 == 0 ? 0xF8 : Color.blue(accent)));
                        canvas.drawRect(x + (float) Math.cos(ang) * d - sz, y + (float) Math.sin(ang) * d - sz,
                                x + (float) Math.cos(ang) * d + sz, y + (float) Math.sin(ang) * d + sz, fillPaint);
                    }
                }
                case "neon_wave" -> {
                    float rad = (8f + p * 48f) * density;
                    strokePaint.setColor(Color.argb(Math.round(inv * 210f), 0xF4, 0x72, 0xB6));
                    strokePaint.setStrokeWidth(3.2f * density * inv);
                    canvas.drawCircle(x, y, rad, strokePaint);
                    strokePaint.setColor(Color.argb(Math.round(inv * 220f), 0x22, 0xD3, 0xEE));
                    strokePaint.setStrokeWidth(1.6f * density * inv);
                    canvas.drawCircle(x, y, rad * 0.78f, strokePaint);
                }
                case "lumen_glow" -> {
                    int c = tapColor[i];
                    fillPaint.setColor(Color.argb(Math.round(inv * 140f), Color.red(c), Color.green(c), Color.blue(c)));
                    canvas.drawCircle(x, y, (14f + p * 34f) * density, fillPaint);
                }
                case "hud_lock" -> {
                    float rad = (24f - p * 8f) * density;
                    strokePaint.setColor(Color.argb(Math.round(inv * 230f), Color.red(accent), Color.green(accent), Color.blue(accent)));
                    strokePaint.setStrokeWidth(1.8f * density);
                    canvas.save();
                    canvas.translate(x, y);
                    canvas.rotate(p * 90f);
                    rect.set(-rad, -rad, rad, rad);
                    canvas.drawArc(rect, 0f, 55f, false, strokePaint);
                    canvas.drawArc(rect, 90f, 55f, false, strokePaint);
                    canvas.drawArc(rect, 180f, 55f, false, strokePaint);
                    canvas.drawArc(rect, 270f, 55f, false, strokePaint);
                    canvas.restore();
                }
                case "sound_rings" -> {
                    float rad = (10f + p * 44f) * density;
                    strokePaint.setColor(Color.argb(Math.round(inv * 185f), Color.red(accent), Color.green(accent), Color.blue(accent)));
                    strokePaint.setStrokeWidth(2.4f * density * inv);
                    canvas.drawCircle(x, y, rad, strokePaint);
                }
                case "jelly_wobble" -> {
                    float rx = (18f + (float) Math.sin(p * 12f) * 6f * inv + p * 22f) * density;
                    float ry = (18f - (float) Math.sin(p * 12f) * 6f * inv + p * 22f) * density;
                    strokePaint.setColor(Color.argb(Math.round(inv * 210f), Color.red(accent), Color.green(accent), Color.blue(accent)));
                    strokePaint.setStrokeWidth(3.0f * density * inv);
                    canvas.drawOval(x - rx, y - ry, x + rx, y + ry, strokePaint);
                }
                case "ember_sparks" -> {
                    for (int b = 0; b < 7; b++) {
                        double ang = Math.toRadians(-140 + b * 22 + tapRot[i] * 0.5f);
                        float d = (6f + p * 40f) * density;
                        float ey = y + (float) Math.sin(ang) * d - p * 12f * density;
                        float ex = x + (float) Math.cos(ang) * d;
                        fillPaint.setColor(Color.argb(Math.round(inv * 235f), 0xFB, b % 2 == 0 ? 0x92 : 0xBF, 0x24));
                        canvas.drawCircle(ex, ey, (2.6f * inv + 0.8f) * density, fillPaint);
                    }
                }
                case "frost_crystal" -> {
                    float arm = (8f + p * 32f) * density;
                    strokePaint.setColor(Color.argb(Math.round(inv * 210f), 0xBA, 0xE6, 0xFD));
                    strokePaint.setStrokeWidth(1.6f * density);
                    for (int b = 0; b < 6; b++) {
                        double ang = Math.toRadians(b * 60 + p * 35f);
                        float ex = x + (float) Math.cos(ang) * arm;
                        float ey = y + (float) Math.sin(ang) * arm;
                        canvas.drawLine(x, y, ex, ey, strokePaint);
                    }
                }
                case "matrix_glyph" -> {
                    textPaint.setTextSize(12f * density);
                    for (int b = 0; b < 4; b++) {
                        float gy = y - p * (14f + b * 12f) * density;
                        float gx = x + (b - 1.5f) * 9f * density;
                        textPaint.setColor(Color.argb(Math.round(inv * 230f), 0x34, 0xD3, 0x99));
                        canvas.drawText((b & 1) == 0 ? "1" : "0", gx, gy, textPaint);
                    }
                }
                case "prism_ring" -> {
                    float rad = (10f + p * 46f) * density;
                    strokePaint.setStrokeWidth(2.4f * density * inv);
                    strokePaint.setColor(Color.argb(Math.round(inv * 200f), 0x38, 0xBD, 0xF8));
                    canvas.drawCircle(x, y, rad, strokePaint);
                    strokePaint.setColor(Color.argb(Math.round(inv * 185f), 0xF4, 0x72, 0xB6));
                    canvas.drawCircle(x + 2f * density, y, rad * 0.88f, strokePaint);
                    strokePaint.setColor(Color.argb(Math.round(inv * 175f), 0x34, 0xD3, 0x99));
                    canvas.drawCircle(x - 2f * density, y, rad * 0.76f, strokePaint);
                }
                default -> {}
            }
        }
    }

    private void drawPawPrint(Canvas canvas, float x, float y, float rotDeg, float alpha, float scale, int color) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 225f)));
        if (a <= 0) return;
        float s = density * scale;
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(rotDeg);
        fillPaint.setColor(Color.argb(a, Color.red(color), Color.green(color), Color.blue(color)));
        rect.set(-6.5f * s, -2.5f * s, 6.5f * s, 7.2f * s);
        canvas.drawOval(rect, fillPaint);
        canvas.drawCircle(-7.2f * s, -4.2f * s, 3.0f * s, fillPaint);
        canvas.drawCircle(-2.6f * s, -7.8f * s, 3.1f * s, fillPaint);
        canvas.drawCircle(2.6f * s, -7.8f * s, 3.1f * s, fillPaint);
        canvas.drawCircle(7.2f * s, -4.2f * s, 3.0f * s, fillPaint);
        canvas.restore();
    }

    private void drawBuddy(Canvas canvas, int w, int h, long nowMs, String buddy, int accent) {
        boolean sleeping = (nowMs - lastTapMs) > SLEEP_IDLE_MS;
        switch (buddy) {
            case "tok_spacebar" -> drawTokSpacebarBuddy(canvas, w, h, nowMs, sleeping, accent);
            case "shiba_pup" -> drawShibaBuddy(canvas, w, h, nowMs, sleeping);
            case "android_bot" -> drawAndroidBotBuddy(canvas, w, h, nowMs, sleeping, accent);
            default -> drawCornerCatOrTiger(canvas, w, h, nowMs, sleeping, "bengal_cub".equals(buddy));
        }
    }

    private void drawCornerCatOrTiger(Canvas canvas, int w, int h, long nowMs, boolean sleeping, boolean tiger) {
        float bx = Math.max(24f * density, w - 66f * density);
        float by = 17f * density;
        float r = 10.5f * density;

        // Draw reaching paw FIRST (under head) if active
        long reachAge = nowMs - pawReachStartMs;
        if (reachAge >= 0L && reachAge < PAW_REACH_DURATION_MS) {
            float raw = reachAge / (float) PAW_REACH_DURATION_MS;
            float reach = raw < 0.42f ? ease.getInterpolation(raw / 0.42f) : (1f - ease.getInterpolation((raw - 0.42f) / 0.58f));
            float px = bx + (pawTargetX - bx) * reach;
            float py = by + (pawTargetY - by) * reach;
            strokePaint.setColor(tiger ? Color.rgb(0xE8, 0x8A, 0x2E) : Color.rgb(0xF4, 0xF1, 0xEA));
            strokePaint.setStrokeWidth(7.5f * density);
            canvas.drawLine(bx - 4f * density, by + 6f * density, px, py, strokePaint);
            strokePaint.setColor(tiger ? Color.rgb(0x23, 0x18, 0x12) : Color.rgb(0x23, 0x23, 0x28));
            strokePaint.setStrokeWidth(2.0f * density);
            canvas.drawLine(bx - 4f * density, by + 6f * density, px, py, strokePaint);
            // Cute reaching paw tip with pink pad
            fillPaint.setColor(tiger ? Color.rgb(0xE8, 0x8A, 0x2E) : Color.rgb(0xF4, 0xF1, 0xEA));
            canvas.drawCircle(px, py, 6.5f * density, fillPaint);
            drawPawPrint(canvas, px, py, 0f, 0.92f, 0.45f, Color.rgb(0xFF, 0xA8, 0xB8));
        }

        canvas.save();
        canvas.translate(bx, by);
        // Ears
        path.reset();
        path.moveTo(-r * 0.78f, -r * 0.35f);
        path.lineTo(-r * 0.62f, -r * 1.18f);
        path.lineTo(-r * 0.14f, -r * 0.78f);
        path.close();
        path.moveTo(r * 0.78f, -r * 0.35f);
        path.lineTo(r * 0.62f, -r * 1.18f);
        path.lineTo(r * 0.14f, -r * 0.78f);
        path.close();
        int bodyFill = tiger ? Color.rgb(0xEA, 0x8E, 0x2F) : Color.rgb(0x1E, 0x1F, 0x24);
        int outline = tiger ? Color.rgb(0x2B, 0x1B, 0x10) : Color.rgb(0xF2, 0xEE, 0xEA);
        fillPaint.setColor(bodyFill);
        canvas.drawPath(path, fillPaint);
        strokePaint.setColor(outline);
        strokePaint.setStrokeWidth(1.5f * density);
        canvas.drawPath(path, strokePaint);

        // Pink inner ears
        fillPaint.setColor(Color.rgb(0xFF, 0xA8, 0xB8));
        canvas.drawCircle(-r * 0.48f, -r * 0.76f, r * 0.18f, fillPaint);
        canvas.drawCircle(r * 0.48f, -r * 0.76f, r * 0.18f, fillPaint);

        // Head circle
        fillPaint.setColor(bodyFill);
        canvas.drawOval(-r, -r * 0.85f, r, r * 0.82f, fillPaint);
        canvas.drawOval(-r, -r * 0.85f, r, r * 0.82f, strokePaint);

        if (tiger) {
            // Forehead & cheek stripes + cream muzzle
            strokePaint.setColor(Color.rgb(0x28, 0x18, 0x0E));
            strokePaint.setStrokeWidth(1.5f * density);
            canvas.drawLine(-r * 0.18f, -r * 0.78f, -r * 0.08f, -r * 0.42f, strokePaint);
            canvas.drawLine(r * 0.18f, -r * 0.78f, r * 0.08f, -r * 0.42f, strokePaint);
            canvas.drawLine(0f, -r * 0.80f, 0f, -r * 0.45f, strokePaint);
            fillPaint.setColor(Color.rgb(0xFA, 0xEB, 0xD2));
            canvas.drawOval(-r * 0.48f, r * 0.04f, r * 0.48f, r * 0.60f, fillPaint);
        }

        if (sleeping) {
            // Shut smiling eyes
            strokePaint.setColor(tiger ? Color.rgb(0x28, 0x18, 0x0E) : Color.rgb(0xF6, 0xF4, 0xF0));
            strokePaint.setStrokeWidth(1.5f * density);
            canvas.drawArc(-r * 0.56f, -r * 0.12f, -r * 0.14f, r * 0.18f, 15f, 150f, false, strokePaint);
            canvas.drawArc(r * 0.14f, -r * 0.12f, r * 0.56f, r * 0.18f, 15f, 150f, false, strokePaint);
            // Floating animated Zzz
            float drift = ((nowMs % 2400L) / 2400f);
            textPaint.setTextSize(8.5f * density);
            textPaint.setColor(Color.argb(Math.round((1f - drift) * 215f), 0xE8, 0xEC, 0xFF));
            canvas.drawText("z", -r * 1.35f - drift * 4f * density, -r * 0.6f - drift * 10f * density, textPaint);
            textPaint.setTextSize(6.5f * density);
            canvas.drawText("z", -r * 0.95f - drift * 2f * density, -r * 0.95f - drift * 6f * density, textPaint);
        } else {
            // Awake eyes tracking lastTapX / lastTapY
            float lookX = hasTapTarget ? Math.max(-1f, Math.min(1f, (lastTapX - bx) / Math.max(1f, worldW * 0.6f))) : 0f;
            float lookY = hasTapTarget ? Math.max(-1f, Math.min(1f, (lastTapY - by) / Math.max(1f, worldH * 0.6f))) : 0f;
            fillPaint.setColor(Color.rgb(0xFF, 0xFF, 0xFF));
            canvas.drawCircle(-r * 0.36f, -r * 0.06f, r * 0.22f, fillPaint);
            canvas.drawCircle(r * 0.36f, -r * 0.06f, r * 0.22f, fillPaint);
            fillPaint.setColor(Color.rgb(0x18, 0x18, 0x20));
            canvas.drawCircle(-r * 0.36f + lookX * r * 0.08f, -r * 0.06f + lookY * r * 0.08f, r * 0.11f, fillPaint);
            canvas.drawCircle(r * 0.36f + lookX * r * 0.08f, -r * 0.06f + lookY * r * 0.08f, r * 0.11f, fillPaint);
        }

        // Cute pink nose
        fillPaint.setColor(Color.rgb(0xFF, 0x99, 0xAE));
        canvas.drawCircle(0f, r * 0.20f, r * 0.11f, fillPaint);

        // Whiskers
        strokePaint.setColor(Color.argb(180, Color.red(outline), Color.green(outline), Color.blue(outline)));
        strokePaint.setStrokeWidth(0.9f * density);
        canvas.drawLine(-r * 0.56f, r * 0.18f, -r * 1.18f, r * 0.08f, strokePaint);
        canvas.drawLine(-r * 0.56f, r * 0.30f, -r * 1.18f, r * 0.34f, strokePaint);
        canvas.drawLine(r * 0.56f, r * 0.18f, r * 1.18f, r * 0.08f, strokePaint);
        canvas.drawLine(r * 0.56f, r * 0.30f, r * 1.18f, r * 0.34f, strokePaint);
        canvas.restore();
    }

    private void drawTokSpacebarBuddy(Canvas canvas, int w, int h, long nowMs, boolean sleeping, int accent) {
        float cx = hasSpacebarRect ? (spacebarRect.left + 28f * density) : (w * 0.5f - 54f * density);
        float cy = hasSpacebarRect ? spacebarRect.centerY() : (h - 24f * density);
        if (hasSpacebarRect && spacebarRect.width() > 40f * density) {
            cx = Math.max(spacebarRect.left + 16f * density, Math.min(spacebarRect.right - 16f * density, cx));
        }
        float sz = 11.5f * density;
        float hopY = 0f, shakeX = 0f, scaleX = 1f, scaleY = 1f;
        boolean happy = false, wincing = false;

        long hopAge = nowMs - tokHopStartMs;
        if (hopAge >= 0L && hopAge < TOK_HOP_MS) {
            float p = hopAge / (float) TOK_HOP_MS;
            hopY = -(float) Math.sin(p * Math.PI) * 14f * density;
            scaleX = 0.90f + 0.18f * (float) Math.sin(p * Math.PI);
            scaleY = 1.12f - 0.18f * (float) Math.sin(p * Math.PI);
            happy = true;
        }
        long winceAge = nowMs - tokWinceStartMs;
        if (winceAge >= 0L && winceAge < TOK_WINCE_MS) {
            float p = winceAge / (float) TOK_WINCE_MS;
            shakeX = (float) Math.sin(p * Math.PI * 5f) * 3.5f * density * (1f - p);
            wincing = true;
        }

        canvas.save();
        canvas.translate(cx + shakeX, cy + hopY);
        canvas.scale(scaleX, scaleY);
        fillPaint.setColor(Color.rgb(0xFC, 0xF7, 0xF0));
        rect.set(-sz, -sz * 0.88f, sz, sz * 0.88f);
        canvas.drawRoundRect(rect, 5.5f * density, 5.5f * density, fillPaint);
        strokePaint.setColor(accent);
        strokePaint.setStrokeWidth(1.4f * density);
        canvas.drawRoundRect(rect, 5.5f * density, 5.5f * density, strokePaint);

        // Little rosy cheeks
        fillPaint.setColor(Color.argb(135, 0xFF, 0x99, 0xAE));
        canvas.drawCircle(-sz * 0.52f, sz * 0.18f, 2.2f * density, fillPaint);
        canvas.drawCircle(sz * 0.52f, sz * 0.18f, 2.2f * density, fillPaint);

        strokePaint.setColor(Color.rgb(0x23, 0x22, 0x28));
        strokePaint.setStrokeWidth(1.5f * density);
        if (wincing) {
            canvas.drawLine(-sz * 0.45f, -sz * 0.22f, -sz * 0.20f, -sz * 0.06f, strokePaint);
            canvas.drawLine(-sz * 0.45f, sz * 0.08f, -sz * 0.20f, -sz * 0.06f, strokePaint);
            canvas.drawLine(sz * 0.45f, -sz * 0.22f, sz * 0.20f, -sz * 0.06f, strokePaint);
            canvas.drawLine(sz * 0.45f, sz * 0.08f, sz * 0.20f, -sz * 0.06f, strokePaint);
        } else if (happy) {
            canvas.drawArc(-sz * 0.52f, -sz * 0.26f, -sz * 0.14f, sz * 0.12f, 200f, 140f, false, strokePaint);
            canvas.drawArc(sz * 0.14f, -sz * 0.26f, sz * 0.52f, sz * 0.12f, 200f, 140f, false, strokePaint);
        } else if (sleeping) {
            canvas.drawLine(-sz * 0.48f, -sz * 0.08f, -sz * 0.18f, -sz * 0.08f, strokePaint);
            canvas.drawLine(sz * 0.18f, -sz * 0.08f, sz * 0.48f, -sz * 0.08f, strokePaint);
            float drift = (nowMs % 2000L) / 2000f;
            textPaint.setTextSize(7f * density);
            textPaint.setColor(Color.argb(Math.round((1f - drift) * 210f), 0xE8, 0xEC, 0xFF));
            canvas.drawText("z", sz * 0.9f, -sz * 0.7f - drift * 8f * density, textPaint);
        } else {
            float lookX = hasTapTarget ? Math.max(-1f, Math.min(1f, (lastTapX - cx) / Math.max(1f, worldW * 0.6f))) : 0f;
            fillPaint.setColor(Color.rgb(0x23, 0x22, 0x28));
            canvas.drawCircle(-sz * 0.34f + lookX * 1.6f * density, -sz * 0.08f, 1.9f * density, fillPaint);
            canvas.drawCircle(sz * 0.34f + lookX * 1.6f * density, -sz * 0.08f, 1.9f * density, fillPaint);
        }
        // Smile
        canvas.drawArc(-sz * 0.22f, sz * 0.06f, sz * 0.22f, sz * 0.36f, 20f, 140f, false, strokePaint);
        canvas.restore();
    }

    private void drawShibaBuddy(Canvas canvas, int w, int h, long nowMs, boolean sleeping) {
        float bx = Math.max(24f * density, w - 66f * density);
        float by = 17f * density;
        float r = 10.5f * density;
        long reachAge = nowMs - pawReachStartMs;
        if (reachAge >= 0L && reachAge < PAW_REACH_DURATION_MS) {
            float raw = reachAge / (float) PAW_REACH_DURATION_MS;
            float reach = raw < 0.42f ? ease.getInterpolation(raw / 0.42f) : (1f - ease.getInterpolation((raw - 0.42f) / 0.58f));
            float px = bx + (pawTargetX - bx) * reach, py = by + (pawTargetY - by) * reach;
            strokePaint.setColor(Color.rgb(0xE0, 0x9F, 0x45));
            strokePaint.setStrokeWidth(7f * density);
            canvas.drawLine(bx - 3f * density, by + 5f * density, px, py, strokePaint);
            fillPaint.setColor(Color.rgb(0xFC, 0xF3, 0xDF));
            canvas.drawCircle(px, py, 5.8f * density, fillPaint);
            drawPawPrint(canvas, px, py, 0f, 0.9f, 0.40f, Color.rgb(0xFF, 0xA8, 0xB8));
        }
        canvas.save();
        canvas.translate(bx, by);
        path.reset();
        path.moveTo(-r * 0.85f, -r * 0.22f); path.lineTo(-r * 0.65f, -r * 1.15f); path.lineTo(-r * 0.16f, -r * 0.72f); path.close();
        path.moveTo(r * 0.85f, -r * 0.22f); path.lineTo(r * 0.65f, -r * 1.15f); path.lineTo(r * 0.16f, -r * 0.72f); path.close();
        fillPaint.setColor(Color.rgb(0xE0, 0x9F, 0x45));
        canvas.drawPath(path, fillPaint);
        canvas.drawOval(-r, -r * 0.82f, r, r * 0.82f, fillPaint);
        // Cream Shiba cheeks & muzzle
        fillPaint.setColor(Color.rgb(0xFC, 0xF3, 0xDF));
        canvas.drawOval(-r * 0.78f, r * 0.02f, r * 0.78f, r * 0.76f, fillPaint);
        canvas.drawCircle(-r * 0.34f, -r * 0.36f, r * 0.14f, fillPaint);
        canvas.drawCircle(r * 0.34f, -r * 0.36f, r * 0.14f, fillPaint);
        if (sleeping) {
            strokePaint.setColor(Color.rgb(0x3B, 0x24, 0x10)); strokePaint.setStrokeWidth(1.4f * density);
            canvas.drawArc(-r * 0.52f, -r * 0.14f, -r * 0.14f, r * 0.12f, 15f, 150f, false, strokePaint);
            canvas.drawArc(r * 0.14f, -r * 0.14f, r * 0.52f, r * 0.12f, 15f, 150f, false, strokePaint);
        } else {
            float lx = hasTapTarget ? Math.max(-1f, Math.min(1f, (lastTapX - bx) / Math.max(1f, worldW * 0.6f))) : 0f;
            fillPaint.setColor(Color.rgb(0x2B, 0x1B, 0x10));
            canvas.drawCircle(-r * 0.34f + lx * 1.4f * density, -r * 0.08f, r * 0.13f, fillPaint);
            canvas.drawCircle(r * 0.34f + lx * 1.4f * density, -r * 0.08f, r * 0.13f, fillPaint);
        }
        fillPaint.setColor(Color.rgb(0x2B, 0x1B, 0x10));
        canvas.drawOval(-r * 0.14f, r * 0.10f, r * 0.14f, r * 0.28f, fillPaint);
        canvas.restore();
    }

    private void drawAndroidBotBuddy(Canvas canvas, int w, int h, long nowMs, boolean sleeping, int accent) {
        float bx = Math.max(24f * density, w - 66f * density);
        float by = 18f * density;
        float r = 10.5f * density;
        float bob = sleeping ? 0f : (float) Math.sin(nowMs * 0.004f) * 1.6f * density;
        canvas.save();
        canvas.translate(bx, by + bob);
        strokePaint.setColor(Color.rgb(0x3D, 0xDC, 0x84));
        strokePaint.setStrokeWidth(1.8f * density);
        canvas.drawLine(-r * 0.45f, -r * 0.68f, -r * 0.72f, -r * 1.12f, strokePaint);
        canvas.drawLine(r * 0.45f, -r * 0.68f, r * 0.72f, -r * 1.12f, strokePaint);
        fillPaint.setColor(Color.rgb(0x3D, 0xDC, 0x84));
        rect.set(-r, -r * 0.85f, r, r * 0.78f);
        canvas.drawArc(rect, 180f, 180f, true, fillPaint);
        canvas.drawRect(-r, 0f, r, r * 0.42f, fillPaint);
        if (sleeping) {
            strokePaint.setColor(Color.rgb(0x0B, 0x26, 0x19)); strokePaint.setStrokeWidth(1.4f * density);
            canvas.drawLine(-r * 0.48f, -r * 0.18f, -r * 0.22f, -r * 0.18f, strokePaint);
            canvas.drawLine(r * 0.22f, -r * 0.18f, r * 0.48f, -r * 0.18f, strokePaint);
        } else {
            float lx = hasTapTarget ? Math.max(-1f, Math.min(1f, (lastTapX - bx) / Math.max(1f, worldW * 0.6f))) : 0f;
            fillPaint.setColor(Color.WHITE);
            canvas.drawCircle(-r * 0.36f + lx * 1.4f * density, -r * 0.22f, r * 0.14f, fillPaint);
            canvas.drawCircle(r * 0.36f + lx * 1.4f * density, -r * 0.22f, r * 0.14f, fillPaint);
        }
        canvas.restore();
    }

    private static long tapDurationMs(String effect) {
        return switch (effect) {
            case "water_ripple", "sound_rings", "prism_ring" -> 860L;
            case "paw_print" -> 680L;
            case "sakura_burst", "frost_crystal" -> 760L;
            case "neon_wave", "jelly_wobble", "ember_sparks" -> 620L;
            default -> 540L;
        };
    }

    private int hueForKey(int keyCode, float x) {
        float h = (Math.abs(keyCode * 47 + Math.round(x * 0.5f))) % 360;
        hsvTmp[0] = h;
        hsvTmp[1] = 0.78f;
        hsvTmp[2] = 0.98f;
        return Color.HSVToColor(hsvTmp);
    }

    private static float wrapAngle(float a) {
        while (a > Math.PI) a -= (float) (Math.PI * 2.0);
        while (a < -Math.PI) a += (float) (Math.PI * 2.0);
        return a;
    }

    private static float hash01(int n) {
        int x = (n ^ 61) ^ (n >>> 16);
        x += (x << 3);
        x ^= (x >>> 4);
        x *= 0x27d4eb2d;
        x ^= (x >>> 15);
        return (x & 0xFFFF) / 65535f;
    }
}
