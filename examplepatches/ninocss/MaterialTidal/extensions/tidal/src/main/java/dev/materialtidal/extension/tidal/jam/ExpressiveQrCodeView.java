package dev.materialtidal.extension.tidal.jam;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.Build;
import android.provider.Settings;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator.QrLayout;
import dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator.QrPrimitive;
import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Android 16 Material 3 Expressive QR Code View inspired by the "Share Wi-Fi" design:
 * <ul>
 *     <li>Organic 4-lobe wavy pastel backdrop (no stroke border) that breathes smoothly while the
 *         QR module grid remains 100% locked for instant camera scanning.</li>
 *     <li>Subtle rounded-square mosaic dots on empty QR cells + fading perimeter confetti pixels
 *         bleeding into the 4 wavy blob lobes (clipped strictly inside the blob path).</li>
 *     <li>3 thick circular finder rings in deep Monet {@code primary} with distinct M3 center
 *         shapes: <b>8-lobe cookie</b> (TL), <b>rounded hexagon</b> (TR), <b>solid circle</b> (BL).</li>
 *     <li>Expressive 2×2 blocks (4-leaf clover, rounded hexagon, 8-lobe cookie, circle), capsule
 *         pills, and single dots in a 3-tone Monet harmony ({@code primaryDeep}, plum-blended
 *         {@code secondaryDeep}, and vivid {@code tertiaryDeep} accent dots).</li>
 *     <li>Choreographed 820ms entrance + continuous 60fps zero-allocation ambient loop (gentle
 *         blob breathing, seamless counter-rotating finder centers, ±7° block sway, and soft
 *         confetti twinkle). Respects reduced motion and pauses when detached/hidden.</li>
 * </ul>
 */
public final class ExpressiveQrCodeView extends View {

    public static final int PRIM_SINGLE_CIRCLE = JamQrCodeGenerator.PRIM_SINGLE_CIRCLE;
    public static final int PRIM_SINGLE_SQUIRCLE = JamQrCodeGenerator.PRIM_SINGLE_SQUIRCLE;
    public static final int PRIM_SINGLE_TEARDROP = JamQrCodeGenerator.PRIM_SINGLE_TEARDROP;
    public static final int PRIM_PILL_H = JamQrCodeGenerator.PRIM_PILL_H;
    public static final int PRIM_PILL_V = JamQrCodeGenerator.PRIM_PILL_V;
    public static final int PRIM_BLOCK_COOKIE_8 = JamQrCodeGenerator.PRIM_BLOCK_COOKIE_8;
    public static final int PRIM_BLOCK_COOKIE_6 = JamQrCodeGenerator.PRIM_BLOCK_COOKIE_6;
    public static final int PRIM_BLOCK_CLOVER_4 = JamQrCodeGenerator.PRIM_BLOCK_CLOVER_4;
    public static final int PRIM_BLOCK_CIRCLE = JamQrCodeGenerator.PRIM_BLOCK_CIRCLE;

    public static boolean isInFinderArea(int x, int y, int n) {
        return JamQrCodeGenerator.isInFinderArea(x, y, n);
    }

    public static QrLayout decomposeDataPrimitives(boolean[][] matrix) {
        return JamQrCodeGenerator.decomposeDataPrimitives(matrix);
    }

    private static int cellHash(int x, int y, int salt) {
        return JamQrCodeGenerator.cellHash(x, y, salt);
    }

    private static final int BLOB_SAMPLES = 96;
    private static final int HEX_SAMPLES = 48;
    private static final long DRAW_ON_DURATION_MS = 820L;
    private static final long AMBIENT_CYCLE_MS = 6400L;

    private static final PathInterpolator SPRING_POP = new PathInterpolator(0.30f, 1.32f, 0.44f, 1.0f);
    private static final PathInterpolator EASE_OUT = new PathInterpolator(0.18f, 0.85f, 0.25f, 1.0f);

    private static final float[] BLOB_COS = new float[BLOB_SAMPLES];
    private static final float[] BLOB_SIN = new float[BLOB_SAMPLES];
    private static final float[] BLOB_BASE_R = new float[BLOB_SAMPLES];
    private static final float[] BLOB_SIN4 = new float[BLOB_SAMPLES];
    private static final float[] BLOB_COS4 = new float[BLOB_SAMPLES];
    private static final float[] BLOB_COS2 = new float[BLOB_SAMPLES];
    private static final float[] BLOB_SIN2 = new float[BLOB_SAMPLES];

    static {
        for (int i = 0; i < BLOB_SAMPLES; i++) {
            double theta = (2.0 * Math.PI * i) / BLOB_SAMPLES;
            BLOB_COS[i] = (float) Math.cos(theta);
            BLOB_SIN[i] = (float) Math.sin(theta);
            // Soft pinched waists at 0/90/180/270 deg, plump lobes at 45/135/225/315 deg
            BLOB_BASE_R[i] = (float) (0.916 - 0.084 * Math.cos(4.0 * theta));
            BLOB_SIN4[i] = (float) Math.sin(4.0 * theta);
            BLOB_COS4[i] = (float) Math.cos(4.0 * theta);
            BLOB_COS2[i] = (float) Math.cos(2.0 * theta);
            BLOB_SIN2[i] = (float) Math.sin(2.0 * theta);
        }
    }

    private static final class ConfettiPixel {
        final float gx; // grid coordinate (can be < 0 or >= n)
        final float gy;
        final float sizeFrac; // fraction of cell width
        final int colorSlot;
        final int baseAlpha;
        final float delay;
        final float twinklePhase;
        final float twinkleFreq;

        ConfettiPixel(
                float gx,
                float gy,
                float sizeFrac,
                int colorSlot,
                int baseAlpha,
                float delay,
                float twinklePhase,
                float twinkleFreq
        ) {
            this.gx = gx;
            this.gy = gy;
            this.sizeFrac = sizeFrac;
            this.colorSlot = colorSlot;
            this.baseAlpha = baseAlpha;
            this.delay = delay;
            this.twinklePhase = twinklePhase;
            this.twinkleFreq = twinkleFreq;
        }
    }

    private final Paint blobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint confettiPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyCellPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path blobPath = new Path();
    private final Path finderCookie8Path = new Path();
    private final Path finderHexagonPath = new Path();
    private final Path blockClover4Path = new Path();
    private final Path blockCookie8Path = new Path();
    private final Path blockHexagonPath = new Path();
    private final RectF tempRect = new RectF();
    private final ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();

    private final float[] blobPtsX = new float[BLOB_SAMPLES];
    private final float[] blobPtsY = new float[BLOB_SAMPLES];
    private final float[] hexPtsX = new float[HEX_SAMPLES];
    private final float[] hexPtsY = new float[HEX_SAMPLES];

    private boolean[][] matrix;
    private QrLayout layout;
    private float[] primDelays = new float[0];
    private float[] primPhases = new float[0];
    private ConfettiPixel[] confetti = new ConfettiPixel[0];

    // 3-tone Monet harmony (soft pastel backdrop + high-contrast deep ink tones)
    private int blobColor = 0xFFFBE1F1;
    private int emptyCellColor = 0x1A7B3B78;
    private int primaryDeep = 0xFFA30058;
    private int secondaryDeep = 0xFF7D2E6F;
    private int tertiaryDeep = 0xFF3355B8;

    private float lastGeomW = -1f;
    private float lastGeomH = -1f;
    private int lastGeomN = -1;
    private float ox;
    private float oy;
    private float cell;
    private float blobR;

    private float animProgress = 1f;
    private float ambientPhase = 0f;
    private ValueAnimator drawAnimator;
    private ValueAnimator ambientAnimator;
    private boolean hasPlayedOnce;

    public ExpressiveQrCodeView(Context context) {
        super(context);
        blobPaint.setStyle(Paint.Style.FILL);
        confettiPaint.setStyle(Paint.Style.FILL);
        emptyCellPaint.setStyle(Paint.Style.FILL);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);

        refreshPaletteColors();

        boolean de = "de".equals(Locale.getDefault().getLanguage());
        setContentDescription(de
                ? "Animierter Jam-QR-Code zum Scannen. Tippen, um die Animation erneut abzuspielen."
                : "Animated scannable Jam QR code. Tap to replay animation.");
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            startDrawOnAnimation();
        });
    }

    public void setMatrix(boolean[][] newMatrix, boolean animate) {
        this.matrix = newMatrix;
        if (newMatrix != null && newMatrix.length > 0) {
            this.layout = decomposeDataPrimitives(newMatrix);
            int n = layout.size;
            int count = layout.primitives.size();
            this.primDelays = new float[count];
            this.primPhases = new float[count];
            float cx = n * 0.5f;
            float cy = n * 0.5f;
            float maxDist = Math.max(1f, (float) Math.hypot(cx, cy));
            for (int i = 0; i < count; i++) {
                QrPrimitive p = layout.primitives.get(i);
                float px = p.x + p.w * 0.5f;
                float py = p.y + p.h * 0.5f;
                float radial = (float) Math.hypot(px - cx, py - cy) / maxDist;
                float diag = (px + py) / Math.max(1f, 2f * n);
                float wave = radial * 0.52f + diag * 0.48f;
                primDelays[i] = 0.14f + wave * 0.50f;
                int h = cellHash(p.x, p.y, 173);
                primPhases[i] = ((h & 0xFF) / 255f) * (float) (2.0 * Math.PI);
            }
            buildConfettiGrid(n);
        } else {
            this.layout = null;
            this.primDelays = new float[0];
            this.primPhases = new float[0];
            this.confetti = new ConfettiPixel[0];
        }
        lastGeomN = -1;
        refreshPaletteColors();
        if (animate) {
            startDrawOnAnimation();
        } else {
            cancelDrawAnim();
            animProgress = 1f;
            invalidate();
        }
        updateAmbientState();
    }

    public void refreshPaletteColors() {
        int rawPrimary;
        int rawTertiary;
        try {
            rawPrimary = MaterialYouColorEngine.getPrimaryAccent();
            rawTertiary = MaterialYouColorEngine.getTertiaryAccent();
            if (rawPrimary == 0) rawPrimary = 0xFFAC0064;
            if (rawTertiary == 0) rawTertiary = 0xFF3155B0;
        } catch (Throwable ignored) {
            rawPrimary = 0xFFAC0064;
            rawTertiary = 0xFF3155B0;
        }

        int vibrantPrimary = ensureVibrantSeed(rawPrimary, 0.36f, 0.48f);
        int vibrantTertiary = ensureVibrantSeed(rawTertiary, 0.42f, 0.52f);

        // Soft high-luminance pastel backdrop (always readable by cameras even in Dark/AMOLED mode)
        blobColor = MaterialYouColorEngine.blendRgb(0xFFFFFFFF, vibrantPrimary, 0.16f);
        primaryDeep = ensureDarkContrast(vibrantPrimary, 0.14);
        int secSeed = MaterialYouColorEngine.blendRgb(primaryDeep, vibrantTertiary, 0.38f);
        secondaryDeep = ensureDarkContrast(secSeed, 0.15);
        tertiaryDeep = ensureDarkContrast(vibrantTertiary, 0.17);
        int mosaicTint = MaterialYouColorEngine.blendRgb(primaryDeep, tertiaryDeep, 0.45f);
        emptyCellColor = withAlpha(mosaicTint, 0x1A);
        invalidate();
    }

    private static int ensureVibrantSeed(int color, float minSat, float minVal) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        if (hsv[1] < minSat) {
            hsv[1] = Math.min(0.68f, minSat + 0.18f);
        }
        hsv[2] = Math.max(minVal, hsv[2]);
        return Color.HSVToColor(hsv);
    }

    private static int ensureDarkContrast(int color, double maxLum) {
        int c = color | 0xFF000000;
        for (int i = 0; i < 14; i++) {
            if (relativeLuminance(c) <= maxLum) {
                return c;
            }
            c = MaterialYouColorEngine.blendRgb(c, 0xFF09060E, 0.20f);
        }
        return 0xFF1A0E24;
    }

    private static double relativeLuminance(int argb) {
        double r = linearize(Color.red(argb) / 255.0);
        double g = linearize(Color.green(argb) / 255.0);
        double b = linearize(Color.blue(argb) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double v) {
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    /**
     * Generates deterministic fading rounded-square confetti pixels bleeding 1..4 cells outside
     * the QR perimeter into the 4 organic wavy blob lobes.
     */
    private void buildConfettiGrid(int n) {
        List<ConfettiPixel> list = new ArrayList<>(120);
        float half = n * 0.5f;
        for (int gy = -4; gy < n + 4; gy++) {
            for (int gx = -4; gx < n + 4; gx++) {
                if (gx >= 0 && gx < n && gy >= 0 && gy < n) {
                    continue; // Strictly outside QR matrix
                }
                int dx = gx < 0 ? (-gx) : (gx >= n ? (gx - n + 1) : 0);
                int dy = gy < 0 ? (-gy) : (gy >= n ? (gy - n + 1) : 0);
                float dist = Math.max(dx, dy) + Math.min(dx, dy) * 0.35f;
                if (dist > 4.6f) {
                    continue;
                }
                int h = cellHash(gx + 19, gy + 31, 313);
                int chance = (dist <= 1.5f) ? 46 : ((dist <= 2.6f) ? 32 : ((dist <= 3.6f) ? 20 : 12));
                if ((h % 100) >= chance) {
                    continue;
                }
                float normDist = Math.min(1f, (dist - 1f) / 3.5f);
                float sizeFrac = 0.78f - normDist * 0.34f + (((h >>> 8) & 0x0F) / 15f - 0.5f) * 0.10f;
                int baseAlpha = Math.round(0x34 - normDist * (0x34 - 0x10));
                int slotPick = (h >>> 12) % 10;
                int slot = (slotPick < 5) ? 0 : ((slotPick < 8) ? 1 : 2);
                float radial = (float) Math.hypot(gx + 0.5f - half, gy + 0.5f - half) / Math.max(1f, half * 1.4f);
                float delay = 0.36f + Math.min(0.42f, radial * 0.32f);
                float twinklePhase = (((h >>> 16) & 0xFF) / 255f) * (float) (2.0 * Math.PI);
                float twinkleFreq = ((h >>> 24) & 1) == 0 ? 1f : 2f;
                list.add(new ConfettiPixel(gx + 0.5f, gy + 0.5f, sizeFrac, slot, baseAlpha, delay, twinklePhase, twinkleFreq));
            }
        }
        this.confetti = list.toArray(new ConfettiPixel[0]);
    }

    public void startDrawOnAnimation() {
        cancelDrawAnim();
        if (isReducedMotion(getContext())) {
            animProgress = 1f;
            ambientPhase = 0f;
            hasPlayedOnce = true;
            invalidate();
            return;
        }
        hasPlayedOnce = true;
        animProgress = 0f;
        drawAnimator = ValueAnimator.ofFloat(0f, 1f);
        drawAnimator.setDuration(DRAW_ON_DURATION_MS);
        drawAnimator.addUpdateListener(a -> {
            animProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        drawAnimator.start();
        updateAmbientState();
    }

    private void updateAmbientState() {
        boolean shouldRun = isAttachedToWindow()
                && getVisibility() == VISIBLE
                && layout != null
                && !isReducedMotion(getContext());
        if (shouldRun) {
            if (ambientAnimator == null) {
                ambientAnimator = ValueAnimator.ofFloat(0f, (float) (2.0 * Math.PI));
                ambientAnimator.setDuration(AMBIENT_CYCLE_MS);
                ambientAnimator.setInterpolator(new LinearInterpolator());
                ambientAnimator.setRepeatCount(ValueAnimator.INFINITE);
                ambientAnimator.setRepeatMode(ValueAnimator.RESTART);
                ambientAnimator.addUpdateListener(a -> {
                    ambientPhase = (float) a.getAnimatedValue();
                    invalidate();
                });
                ambientAnimator.start();
            } else if (!ambientAnimator.isRunning()) {
                ambientAnimator.start();
            }
        } else {
            cancelAmbientAnim();
            ambientPhase = 0f;
        }
    }

    private void cancelDrawAnim() {
        if (drawAnimator != null) {
            drawAnimator.cancel();
            drawAnimator = null;
        }
    }

    private void cancelAmbientAnim() {
        if (ambientAnimator != null) {
            ambientAnimator.cancel();
            ambientAnimator = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (layout != null && !hasPlayedOnce) {
            post(this::startDrawOnAnimation);
        } else {
            updateAmbientState();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        cancelDrawAnim();
        cancelAmbientAnim();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        updateAmbientState();
    }

    private void ensureStaticGeometry(float w, float h) {
        int n = layout != null ? layout.size : 0;
        if (n <= 0 || (w == lastGeomW && h == lastGeomH && n == lastGeomN)) {
            return;
        }
        lastGeomW = w;
        lastGeomH = h;
        lastGeomN = n;

        float side = Math.min(w, h);
        float matrixSide = side * 0.71f;
        cell = matrixSide / n;
        ox = (w - matrixSide) * 0.5f;
        oy = (h - matrixSide) * 0.5f;
        blobR = side * 0.512f;

        // Prebuild centered unit paths (zero per-frame allocations in onDraw)
        ExpressiveCoverShapes.buildStaticShapePath(
                finderCookie8Path, scratch, 0f, 0f, cell * 1.54f, ExpressiveCoverShapes.SHAPE_COOKIE_8);
        buildRoundedHexagonPath(finderHexagonPath, cell * 1.54f);

        ExpressiveCoverShapes.buildStaticShapePath(
                blockClover4Path, scratch, 0f, 0f, cell * 1.04f, ExpressiveCoverShapes.SHAPE_CLOVER_4);
        ExpressiveCoverShapes.buildStaticShapePath(
                blockCookie8Path, scratch, 0f, 0f, cell * 1.04f, ExpressiveCoverShapes.SHAPE_COOKIE_8);
        buildRoundedHexagonPath(blockHexagonPath, cell * 1.05f);
    }

    private void buildRoundedHexagonPath(Path outPath, float outerRadiusPx) {
        for (int i = 0; i < HEX_SAMPLES; i++) {
            double theta = (2.0 * Math.PI * i) / HEX_SAMPLES;
            // Smooth 6-sided scalloped hexagon matching Android 16 M3 Expressive finder geometry
            float r = outerRadiusPx * (float) (0.915 + 0.085 * Math.cos(6.0 * theta) - 0.012 * Math.cos(12.0 * theta));
            hexPtsX[i] = r * (float) Math.cos(theta);
            hexPtsY[i] = r * (float) Math.sin(theta);
        }
        outPath.reset();
        outPath.moveTo(hexPtsX[0], hexPtsY[0]);
        final float inv6 = 1f / 6f;
        for (int i = 0; i < HEX_SAMPLES; i++) {
            int i0 = (i - 1 + HEX_SAMPLES) % HEX_SAMPLES;
            int i1 = i;
            int i2 = (i + 1) % HEX_SAMPLES;
            int i3 = (i + 2) % HEX_SAMPLES;
            float c1x = hexPtsX[i1] + (hexPtsX[i2] - hexPtsX[i0]) * inv6;
            float c1y = hexPtsY[i1] + (hexPtsY[i2] - hexPtsY[i0]) * inv6;
            float c2x = hexPtsX[i2] - (hexPtsX[i3] - hexPtsX[i1]) * inv6;
            float c2y = hexPtsY[i2] - (hexPtsY[i3] - hexPtsY[i1]) * inv6;
            outPath.cubicTo(c1x, c1y, c2x, c2y, hexPtsX[i2], hexPtsY[i2]);
        }
        outPath.close();
    }

    private void updateBlobPath(float cx, float cy, float phase, boolean liveMotion) {
        float cosP = liveMotion ? (float) Math.cos(phase) : 0f;
        float sinP = liveMotion ? (float) Math.sin(phase) : 0f;
        float cosP2 = liveMotion ? (float) Math.cos(phase * 1.0f) : 0f;
        float sinP2 = liveMotion ? (float) Math.sin(phase * 1.0f) : 0f;
        float ampBreath = liveMotion ? 0.016f : 0f;
        float ampDrift = liveMotion ? 0.011f : 0f;

        for (int i = 0; i < BLOB_SAMPLES; i++) {
            float wave = liveMotion
                    ? (ampBreath * (BLOB_SIN4[i] * cosP + BLOB_COS4[i] * sinP)
                    + ampDrift * (BLOB_COS2[i] * cosP2 + BLOB_SIN2[i] * sinP2))
                    : 0f;
            float r = blobR * (BLOB_BASE_R[i] + wave);
            blobPtsX[i] = cx + r * BLOB_COS[i];
            blobPtsY[i] = cy + r * BLOB_SIN[i];
        }

        blobPath.reset();
        blobPath.moveTo(blobPtsX[0], blobPtsY[0]);
        final float inv6 = 1f / 6f;
        for (int i = 0; i < BLOB_SAMPLES; i++) {
            int i0 = (i - 1 + BLOB_SAMPLES) % BLOB_SAMPLES;
            int i1 = i;
            int i2 = (i + 1) % BLOB_SAMPLES;
            int i3 = (i + 2) % BLOB_SAMPLES;
            float c1x = blobPtsX[i1] + (blobPtsX[i2] - blobPtsX[i0]) * inv6;
            float c1y = blobPtsY[i1] + (blobPtsY[i2] - blobPtsY[i0]) * inv6;
            float c2x = blobPtsX[i2] - (blobPtsX[i3] - blobPtsX[i1]) * inv6;
            float c2y = blobPtsY[i2] - (blobPtsY[i3] - blobPtsY[i1]) * inv6;
            blobPath.cubicTo(c1x, c1y, c2x, c2y, blobPtsX[i2], blobPtsY[i2]);
        }
        blobPath.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        if (w <= 0 || h <= 0 || layout == null || layout.size <= 0) {
            return;
        }
        ensureStaticGeometry(w, h);

        float cx = w * 0.5f;
        float cy = h * 0.5f;
        int n = layout.size;
        float t = animProgress;
        boolean liveMotion = ambientAnimator != null && ambientAnimator.isRunning();
        float phase = liveMotion ? ambientPhase : 0f;

        updateBlobPath(cx, cy, phase, liveMotion);

        // 1. Organic 4-lobe wavy pastel backdrop (no outer stroke border)
        float blobT = seg(t, 0.00f, 0.34f);
        if (blobT > 0f) {
            float scale = 0.80f + 0.20f * SPRING_POP.getInterpolation(blobT);
            float blobAlpha = EASE_OUT.getInterpolation(blobT);
            blobPaint.setColor(withAlpha(blobColor, Math.round(255f * blobAlpha)));
            canvas.save();
            canvas.scale(scale, scale, cx, cy);
            canvas.drawPath(blobPath, blobPaint);
            canvas.restore();

            // 2. Perimeter fading square confetti pixels clipped strictly inside the wavy blob
            if (confetti.length > 0) {
                canvas.save();
                canvas.scale(scale, scale, cx, cy);
                canvas.clipPath(blobPath);
                for (int i = 0; i < confetti.length; i++) {
                    ConfettiPixel cp = confetti[i];
                    float ct = seg(t, cp.delay, cp.delay + 0.22f);
                    if (ct <= 0f) continue;
                    float twinkle = liveMotion
                            ? (0.72f + 0.28f * (float) Math.sin(phase * cp.twinkleFreq + cp.twinklePhase))
                            : 1f;
                    float alpha = cp.baseAlpha * EASE_OUT.getInterpolation(ct) * twinkle;
                    float half = cell * cp.sizeFrac * 0.5f * Math.max(0f, SPRING_POP.getInterpolation(ct));
                    float px = ox + cp.gx * cell;
                    float py = oy + cp.gy * cell;
                    float cr = half * 0.34f;
                    confettiPaint.setColor(withAlpha(slotColor(cp.colorSlot), Math.round(alpha)));
                    tempRect.set(px - half, py - half, px + half, py + half);
                    canvas.drawRoundRect(tempRect, cr, cr, confettiPaint);
                }
                canvas.restore();
            }
        }

        // 3. Faint rounded-square mosaic dots across empty non-finder QR cells
        float bgT = seg(t, 0.14f, 0.48f);
        if (bgT > 0f && matrix != null) {
            int baseA = Color.alpha(emptyCellColor);
            emptyCellPaint.setColor(withAlpha(emptyCellColor, Math.round(baseA * EASE_OUT.getInterpolation(bgT))));
            float dotHalf = cell * 0.37f;
            float dotR = cell * 0.14f;
            for (int y = 0; y < n; y++) {
                boolean[] row = matrix[y];
                for (int x = 0; x < n; x++) {
                    if (isInFinderArea(x, y, n) || row[x]) continue;
                    float mx = ox + (x + 0.5f) * cell;
                    float my = oy + (y + 0.5f) * cell;
                    tempRect.set(mx - dotHalf, my - dotHalf, mx + dotHalf, my + dotHalf);
                    canvas.drawRoundRect(tempRect, dotR, dotR, emptyCellPaint);
                }
            }
        }

        // 4. Expressive data primitives (2x2 clovers/hexagons/cookies/circles, pills, single dots)
        List<QrPrimitive> prims = layout.primitives;
        for (int i = 0; i < prims.size(); i++) {
            float delay = primDelays[i];
            float pt = seg(t, delay, delay + 0.24f);
            if (pt <= 0f) continue;

            QrPrimitive p = prims.get(i);
            float ease = EASE_OUT.getInterpolation(pt);
            float pop = Math.max(0f, SPRING_POP.getInterpolation(pt));
            fillPaint.setColor(withAlpha(slotColor(p.colorSlot), Math.round(255f * ease)));

            switch (p.kind) {
                case PRIM_PILL_H: {
                    float fullW = p.w * cell - cell * 0.14f;
                    float thick = cell * 0.86f;
                    float curW = thick + (fullW - thick) * ease;
                    float left = ox + p.x * cell + cell * 0.07f;
                    float cyRow = oy + (p.y + 0.5f) * cell;
                    float r = thick * 0.5f;
                    tempRect.set(left, cyRow - r, left + curW, cyRow + r);
                    canvas.drawRoundRect(tempRect, r, r, fillPaint);
                    break;
                }
                case PRIM_PILL_V: {
                    float fullH = p.h * cell - cell * 0.14f;
                    float thick = cell * 0.86f;
                    float curH = thick + (fullH - thick) * ease;
                    float cxCol = ox + (p.x + 0.5f) * cell;
                    float top = oy + p.y * cell + cell * 0.07f;
                    float r = thick * 0.5f;
                    tempRect.set(cxCol - r, top, cxCol + r, top + curH);
                    canvas.drawRoundRect(tempRect, r, r, fillPaint);
                    break;
                }
                case PRIM_BLOCK_COOKIE_8:
                case PRIM_BLOCK_COOKIE_6:
                case PRIM_BLOCK_CLOVER_4:
                case PRIM_BLOCK_CIRCLE: {
                    float bx = ox + (p.x + 1f) * cell;
                    float by = oy + (p.y + 1f) * cell;
                    float swayDeg = liveMotion ? (7f * (float) Math.sin(phase + primPhases[i])) : 0f;
                    canvas.save();
                    canvas.translate(bx, by);
                    if (p.kind == PRIM_BLOCK_CIRCLE) {
                        float pulse = liveMotion ? (1f + 0.03f * (float) Math.sin(phase + primPhases[i])) : 1f;
                        canvas.drawCircle(0f, 0f, cell * 0.96f * pop * pulse, fillPaint);
                    } else {
                        if (swayDeg != 0f) {
                            canvas.rotate(swayDeg);
                        }
                        canvas.scale(pop, pop);
                        Path bp = p.kind == PRIM_BLOCK_COOKIE_8
                                ? blockCookie8Path
                                : (p.kind == PRIM_BLOCK_COOKIE_6 ? blockHexagonPath : blockClover4Path);
                        canvas.drawPath(bp, fillPaint);
                    }
                    canvas.restore();
                    break;
                }
                case PRIM_SINGLE_CIRCLE: {
                    float mx = ox + (p.x + 0.5f) * cell;
                    float my = oy + (p.y + 0.5f) * cell;
                    canvas.drawCircle(mx, my, cell * 0.43f * pop, fillPaint);
                    break;
                }
                case PRIM_SINGLE_SQUIRCLE:
                case PRIM_SINGLE_TEARDROP:
                default: {
                    float mx = ox + (p.x + 0.5f) * cell;
                    float my = oy + (p.y + 0.5f) * cell;
                    float half = cell * 0.43f * pop;
                    float cr = half * 0.46f;
                    tempRect.set(mx - half, my - half, mx + half, my + half);
                    canvas.drawRoundRect(tempRect, cr, cr, fillPaint);
                    break;
                }
            }
        }

        // 5. Three thick circular finder rings with DISTINCT M3 Expressive centers:
        //    TL = 8-lobe cookie (+90 deg / 6.4s = seamless 2-petal cycle)
        //    TR = rounded hexagon (-60 deg / 6.4s = seamless 1-face cycle)
        //    BL = solid circle (subtle breathing pulse)
        float normPhase = phase / (float) (2.0 * Math.PI);
        float tlRot = liveMotion ? (normPhase * 90f) : 0f;
        float trRot = liveMotion ? (-normPhase * 60f) : 0f;
        float blPulse = liveMotion ? (1f + 0.035f * (float) Math.sin(phase)) : 1f;

        drawFinder(canvas, 3.5f, 3.5f, t, 0.05f, 0, tlRot, 1f);
        drawFinder(canvas, n - 3.5f, 3.5f, t, 0.12f, 1, trRot, 1f);
        drawFinder(canvas, 3.5f, n - 3.5f, t, 0.19f, 2, 0f, blPulse);
    }

    private void drawFinder(
            Canvas canvas,
            float gx,
            float gy,
            float t,
            float startDelay,
            int centerKind,
            float ambientRotDeg,
            float ambientScale
    ) {
        float fx = ox + gx * cell;
        float fy = oy + gy * cell;

        float ringT = seg(t, startDelay, startDelay + 0.34f);
        if (ringT > 0f) {
            float sweep = 360f * EASE_OUT.getInterpolation(ringT);
            float ringR = cell * 3.0f;
            ringPaint.setStrokeWidth(cell * 1.0f);
            ringPaint.setColor(withAlpha(primaryDeep, Math.round(255f * Math.min(1f, ringT * 2.4f))));
            tempRect.set(fx - ringR, fy - ringR, fx + ringR, fy + ringR);
            canvas.drawArc(tempRect, -90f, sweep, false, ringPaint);
        }

        float centerT = seg(t, startDelay + 0.10f, startDelay + 0.40f);
        if (centerT > 0f) {
            float scale = Math.max(0f, SPRING_POP.getInterpolation(centerT)) * ambientScale;
            float entranceTwist = -26f * (1f - EASE_OUT.getInterpolation(centerT));
            fillPaint.setColor(withAlpha(primaryDeep, Math.round(255f * Math.min(1f, centerT * 2.5f))));
            canvas.save();
            canvas.translate(fx, fy);
            canvas.rotate(entranceTwist + ambientRotDeg);
            canvas.scale(scale, scale);
            if (centerKind == 0) {
                canvas.drawPath(finderCookie8Path, fillPaint);
            } else if (centerKind == 1) {
                canvas.drawPath(finderHexagonPath, fillPaint);
            } else {
                canvas.drawCircle(0f, 0f, cell * 1.44f, fillPaint);
            }
            canvas.restore();
        }
    }

    private int slotColor(int slot) {
        if (slot == 1) return secondaryDeep;
        if (slot == 2) return tertiaryDeep;
        return primaryDeep;
    }

    private static float seg(float t, float start, float end) {
        if (t <= start) return 0f;
        if (t >= end) return 1f;
        return (t - start) / Math.max(0.0001f, end - start);
    }

    private static boolean isReducedMotion(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !ValueAnimator.areAnimatorsEnabled()) {
            return true;
        }
        if (ctx != null) {
            try {
                float scale = Settings.Global.getFloat(
                        ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                return scale <= 0.01f;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static int withAlpha(int argb, int a) {
        return (argb & 0x00FFFFFF) | (Math.max(0, Math.min(255, a)) << 24);
    }
}
