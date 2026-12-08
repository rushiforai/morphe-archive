package dev.materialtidal.extension.tidal.navbar;

import android.graphics.Path;
import android.view.animation.PathInterpolator;

/**
 * Material 3 Expressive standby shape library and zero-allocation Catmull-Rom morphing engine
 * for the mini-player album artwork.
 *
 * <p>All shapes are parameterized as {@value #SAMPLE_COUNT}-point closed polar curves
 * ({@code r(theta) in [0, 1]}), guaranteeing smooth {@code C1} cubic Bezier interpolation between
 * any pair of shapes with zero self-intersections and zero per-frame allocations.
 */
public final class ExpressiveCoverShapes {

    static final int SAMPLE_COUNT = 72;

    public static final int SHAPE_CIRCLE = 0;
    public static final int SHAPE_SQUIRCLE = 1;
    public static final int SHAPE_CLOVER_4 = 2;
    public static final int SHAPE_COOKIE_6 = 3;
    public static final int SHAPE_PUFFY_DIAMOND = 4;
    public static final int SHAPE_COOKIE_8 = 5;
    public static final int SHAPE_SOFT_BURST = 6;

    /** Ordered standby sequence cycled while a track is actively playing. */
    public static final int[] STANDBY_SEQUENCE = {
            SHAPE_SQUIRCLE,
            SHAPE_CLOVER_4,
            SHAPE_COOKIE_6,
            SHAPE_PUFFY_DIAMOND,
            SHAPE_COOKIE_8,
            SHAPE_SOFT_BURST
    };

    public static final float HOLD_DURATION_SEC = 2.1f;
    public static final float MORPH_DURATION_SEC = 0.85f;
    public static final float ROTATION_DEG_PER_SEC = 10f;

    private static final float[] COS_TABLE = new float[SAMPLE_COUNT];
    private static final float[] SIN_TABLE = new float[SAMPLE_COUNT];
    private static final float[][] SHAPE_RADII = new float[7][SAMPLE_COUNT];

    /** M3 Expressive spatial overshoot curve for organic shape-to-shape transitions. */
    private static final PathInterpolator MORPH_INTERPOLATOR =
            new PathInterpolator(0.38f, 1.22f, 0.22f, 1f);

    static {
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            double theta = (2.0 * Math.PI * i) / SAMPLE_COUNT;
            COS_TABLE[i] = (float) Math.cos(theta);
            SIN_TABLE[i] = (float) Math.sin(theta);

            // 0. Circle (Paused resting state)
            SHAPE_RADII[SHAPE_CIRCLE][i] = 0.96f;

            // 1. Squircle (Superellipse p = 3.8, normalized so corners hit 1.00)
            double c = Math.abs(COS_TABLE[i]);
            double s = Math.abs(SIN_TABLE[i]);
            double p = 3.8;
            double superR = Math.pow(Math.pow(c, p) + Math.pow(s, p), -1.0 / p);
            double superNorm = Math.pow(2.0, 0.5 - 1.0 / p); // corner peak ~1.178
            SHAPE_RADII[SHAPE_SQUIRCLE][i] = (float) (superR / superNorm);

            // 2. 4-Leaf Clover (Plump rounded lobes at 45, 135, 225, 315 deg)
            double gClover = -0.82 * Math.cos(4.0 * theta) - 0.18 * Math.cos(8.0 * theta);
            SHAPE_RADII[SHAPE_CLOVER_4][i] = (float) (0.83 + 0.17 * ((gClover + 1.0) / 1.64));

            // 3. 6-Sided Cookie (Soft scalloped 6-lobe badge)
            double gCookie6 = 0.84 * Math.cos(6.0 * theta) - 0.16 * Math.cos(12.0 * theta);
            SHAPE_RADII[SHAPE_COOKIE_6][i] = (float) (0.865 + 0.135 * ((gCookie6 + 1.0) / 1.68));

            // 4. Puffy Diamond / 4-Corner Gem (Lobes at 0, 90, 180, 270 deg)
            double gDiamond = 0.78 * Math.cos(4.0 * theta) - 0.22 * Math.cos(8.0 * theta);
            SHAPE_RADII[SHAPE_PUFFY_DIAMOND][i] = (float) (0.835 + 0.165 * ((gDiamond + 1.0) / 1.56));

            // 5. 8-Sided Scallop / Flower
            double gCookie8 = 0.85 * Math.cos(8.0 * theta) - 0.15 * Math.cos(16.0 * theta);
            SHAPE_RADII[SHAPE_COOKIE_8][i] = (float) (0.885 + 0.115 * ((gCookie8 + 1.0) / 1.70));

            // 6. 12-Sided Soft Burst / Sunny
            double gBurst = 0.88 * Math.cos(12.0 * theta) - 0.12 * Math.cos(24.0 * theta);
            SHAPE_RADII[SHAPE_SOFT_BURST][i] = (float) (0.915 + 0.085 * ((gBurst + 1.0) / 1.76));
        }
    }

    /** Scratch buffers owned by a single View instance to avoid per-frame allocations. */
    public static final class Scratch {
        final float[] ptsX = new float[SAMPLE_COUNT];
        final float[] ptsY = new float[SAMPLE_COUNT];

        public Scratch() {
        }
    }

    private ExpressiveCoverShapes() {
    }

    /**
     * Populates {@code outPath} with a static closed cubic-Bezier contour for {@code shapeIndex}
     * centered at {@code (cx, cy)} with outer radius {@code maxRadiusPx}.
     */
    public static void buildStaticShapePath(
            Path outPath,
            Scratch scratch,
            float cx,
            float cy,
            float maxRadiusPx,
            int shapeIndex
    ) {
        buildMorphedPath(outPath, scratch, cx, cy, maxRadiusPx, 1f, shapeIndex, shapeIndex, 0f);
    }

    public static float evaluateMorphCurve(float linearProgress) {
        float clamped = Math.max(0f, Math.min(1f, linearProgress));
        return MORPH_INTERPOLATOR.getInterpolation(clamped);
    }

    /** Deterministically selects an expressive standby shape from an arbitrary integer seed. */
    public static int pickExpressiveShape(int seed) {
        int idx = (seed & 0x7FFFFFFF) % STANDBY_SEQUENCE.length;
        return STANDBY_SEQUENCE[idx];
    }

    /** Deterministically selects an expressive standby shape from a title or media key. */
    public static int pickExpressiveShape(String key) {
        if (key == null) {
            return SHAPE_SQUIRCLE;
        }
        String trimmed = key.trim();
        if (trimmed.isEmpty()) {
            return SHAPE_SQUIRCLE;
        }
        int h = trimmed.hashCode();
        h ^= (h >>> 16);
        h *= 0x85ebca6b;
        h ^= (h >>> 13);
        return pickExpressiveShape(h);
    }

    /** Returns true when width and height form an approximately square cover thumbnail. */
    public static boolean isApproximatelySquare(float w, float h) {
        if (w <= 4f || h <= 4f) {
            return false;
        }
        float ratio = w / h;
        return ratio >= 0.85f && ratio <= 1.18f;
    }

    /**
     * Populates {@code outPath} with a smooth closed cubic-Bezier contour centered at
     * {@code (cx, cy)} with outer radius {@code maxRadiusPx}, blending from {@code SHAPE_CIRCLE}
     * (when {@code playMorph == 0}) into the active standby morph between {@code fromShape} and
     * {@code toShape}.
     */
    public static void buildMorphedPath(
            Path outPath,
            Scratch scratch,
            float cx,
            float cy,
            float maxRadiusPx,
            float playMorph,
            int fromShape,
            int toShape,
            float morphT
    ) {
        buildRestingToStandbyPath(
                outPath,
                scratch,
                cx,
                cy,
                maxRadiusPx,
                SHAPE_CIRCLE,
                playMorph,
                fromShape,
                toShape,
                morphT);
    }

    /**
     * Populates {@code outPath} with a smooth closed cubic-Bezier contour centered at
     * {@code (cx, cy)} with outer radius {@code maxRadiusPx}, blending from {@code restingShape}
     * (when {@code playMorph == 0}) into the active standby morph between {@code fromShape} and
     * {@code toShape}.
     */
    public static void buildRestingToStandbyPath(
            Path outPath,
            Scratch scratch,
            float cx,
            float cy,
            float maxRadiusPx,
            int restingShape,
            float playMorph,
            int fromShape,
            int toShape,
            float morphT
    ) {
        float[] restR = SHAPE_RADII[clampShapeIndex(restingShape)];
        float[] fromR = SHAPE_RADII[clampShapeIndex(fromShape)];
        float[] toR = SHAPE_RADII[clampShapeIndex(toShape)];
        float[] px = scratch.ptsX;
        float[] py = scratch.ptsY;

        for (int i = 0; i < SAMPLE_COUNT; i++) {
            float standbyR = fromR[i] + (toR[i] - fromR[i]) * morphT;
            float rNorm = restR[i] + (standbyR - restR[i]) * playMorph;
            float r = maxRadiusPx * Math.max(0.5f, rNorm);
            px[i] = cx + r * COS_TABLE[i];
            py[i] = cy + r * SIN_TABLE[i];
        }

        outPath.reset();
        outPath.moveTo(px[0], py[0]);
        final float alpha = 1f / 6f;
        for (int i = 0; i < SAMPLE_COUNT; i++) {
            int p0 = (i - 1 + SAMPLE_COUNT) % SAMPLE_COUNT;
            int p1 = i;
            int p2 = (i + 1) % SAMPLE_COUNT;
            int p3 = (i + 2) % SAMPLE_COUNT;

            float cp1x = px[p1] + (px[p2] - px[p0]) * alpha;
            float cp1y = py[p1] + (py[p2] - py[p0]) * alpha;
            float cp2x = px[p2] - (px[p3] - px[p1]) * alpha;
            float cp2y = py[p2] - (py[p3] - py[p1]) * alpha;
            outPath.cubicTo(cp1x, cp1y, cp2x, cp2y, px[p2], py[p2]);
        }
        outPath.close();
    }

    private static int clampShapeIndex(int shape) {
        if (shape < 0 || shape >= SHAPE_RADII.length) {
            return SHAPE_SQUIRCLE;
        }
        return shape;
    }
}
