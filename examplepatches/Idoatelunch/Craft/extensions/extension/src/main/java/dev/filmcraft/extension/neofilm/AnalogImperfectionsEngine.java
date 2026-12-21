package dev.filmcraft.extension.neofilm;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Shader;

import java.util.Random;

/**
 * Creative post-processing pass that reuses NeoFilm's bitmap rendering pipeline
 * (prior to frame/border compositing) to add subtle, organic 35mm analog film
 * imperfections:
 *   1. Shot-to-shot emulsion color drift (warm/cool/magenta-green cast variation)
 *   2. Asymmetric aged-film edge patina / micro light-seal bleed
 *   3. Subtle off-center vintage rangefinder optical corner falloff
 *   4. Resolution-scaled organic micro-dust, cellulose fibers, and hairline specks
 *
 * Reads live runtime toggles and intensity from {@link NeoFilmPrefs} so changes
 * made in FilmCraft Settings apply immediately on the next captured photo or
 * Darkroom render.
 */
@SuppressWarnings("unused")
public final class AnalogImperfectionsEngine {
    private AnalogImperfectionsEngine() {
    }

    public static boolean isEnabled() {
        return NeoFilmPrefs.isAnalogEnabled();
    }

    public static int getIntensity() {
        return NeoFilmPrefs.getAnalogIntensity();
    }

    public static boolean isColorDriftEnabled() {
        return NeoFilmPrefs.isAnalogColorDriftEnabled();
    }

    public static boolean isOrganicDustEnabled() {
        return NeoFilmPrefs.isAnalogOrganicDustEnabled();
    }

    public static boolean isEdgePatinaEnabled() {
        return NeoFilmPrefs.isAnalogEdgePatinaEnabled();
    }

    public static boolean isOpticalVignetteEnabled() {
        return NeoFilmPrefs.isAnalogOpticalVignetteEnabled();
    }

    public static boolean isRandomizeEveryRender() {
        return NeoFilmPrefs.isAnalogRandomizeEveryRender();
    }

    public static void apply(Bitmap bitmap, Long timestamp, int grainSeed) {
        if (!isEnabled()) {
            return;
        }
        if (bitmap == null || bitmap.isRecycled() || !bitmap.isMutable()) {
            return;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        // Skip small UI thumbnails / preset swatches to keep the picker crisp.
        if (width < 160 || height < 160) {
            return;
        }

        int rawIntensity = getIntensity();
        if (rawIntensity <= 0) {
            return;
        }
        float strength = Math.max(0.05f, Math.min(1.0f, rawIntensity / 100.0f));

        try {
            long seed = computeSeed(timestamp, grainSeed, width, height);
            Random rng = new Random(seed);
            Canvas canvas = new Canvas(bitmap);

            float drift = NeoFilmPrefs.AgingEffect.DRIFT.strength(strength);
            if (isColorDriftEnabled() && drift > 0f) {
                applyEmulsionColorDrift(canvas, width, height, drift, rng);
            }
            float vignette = NeoFilmPrefs.AgingEffect.VIGNETTE.strength(strength);
            if (isOpticalVignetteEnabled() && vignette > 0f) {
                applyVintageOpticalVignette(canvas, width, height, vignette, rng);
            }
            float patina = NeoFilmPrefs.AgingEffect.PATINA.strength(strength);
            if (isEdgePatinaEnabled() && patina > 0f) {
                applyAgedEdgePatina(canvas, width, height, patina, rng);
            }
            float dust = NeoFilmPrefs.AgingEffect.DUST.strength(strength);
            if (isOrganicDustEnabled() && dust > 0f) {
                applyOrganicDustAndFibers(canvas, width, height, dust, rng);
            }
        } catch (Exception ignored) {
            // Never allow an optional creative effect to break photo rendering or saving.
        }
    }

    private static long computeSeed(Long timestamp, int grainSeed, int width, int height) {
        long base = 0x5DEECE66DL;
        if (timestamp != null && timestamp.longValue() > 0L) {
            base ^= timestamp.longValue() * 6364136223846793005L;
        } else {
            base ^= (long) (width * 31 + height) * 1442695040888963407L;
        }
        base ^= ((long) grainSeed) * 2862933555777941757L;
        if (isRandomizeEveryRender()) {
            base ^= System.nanoTime();
        }
        // Final avalanche mix (SplitMix64)
        base ^= (base >>> 30);
        base *= 0xBF58476D1CE4E5B9L;
        base ^= (base >>> 27);
        base *= 0x94D049BB133111EBL;
        return base ^ (base >>> 31);
    }

    private static void applyEmulsionColorDrift(Canvas canvas, float w, float h, float strength, Random rng) {
        int profile = rng.nextInt(4);
        int r, g, b;
        switch (profile) {
            case 0: // Warm tungsten / aged Kodak amber
                r = 255; g = 224; b = 178;
                break;
            case 1: // Cool morning / slightly expired Fuji cyan-green
                r = 186; g = 232; b = 226;
                break;
            case 2: // Soft rose-magenta base shift
                r = 242; g = 204; b = 224;
                break;
            default: // Subtle warm sepia / archival paper tint
                r = 238; g = 226; b = 198;
                break;
        }

        float jitter = 0.65f + rng.nextFloat() * 0.7f;
        int alpha = clampInt(Math.round(18f * strength * jitter), 3, strength <= 1f ? 28 : 118);
        Paint wash = new Paint(Paint.ANTI_ALIAS_FLAG);
        wash.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.OVERLAY));
        wash.setColor(Color.argb(alpha, r, g, b));
        canvas.drawRect(0f, 0f, w, h, wash);
    }

    private static void applyVintageOpticalVignette(Canvas canvas, float w, float h, float strength, Random rng) {
        float cx = w * (0.5f + (rng.nextFloat() - 0.5f) * 0.07f);
        float cy = h * (0.5f + (rng.nextFloat() - 0.5f) * 0.07f);
        float radius = (float) Math.hypot(w * 0.5f, h * 0.5f) * (1.06f + rng.nextFloat() * 0.12f);

        int outerAlpha = clampInt(Math.round(92f * strength), 10, strength <= 1f ? 115 : 205);
        int midAlpha = clampInt(Math.round(28f * strength), 3, strength <= 1f ? 40 : 115);

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setShader(new RadialGradient(
            cx, cy, Math.max(radius, 1f),
            new int[] {
                Color.argb(0, 12, 10, 8),
                Color.argb(0, 12, 10, 8),
                Color.argb(midAlpha, 16, 13, 10),
                Color.argb(outerAlpha, 10, 8, 6)
            },
            new float[] { 0.0f, 0.54f, 0.80f, 1.0f },
            Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0f, 0f, w, h, paint);
    }

    private static void applyAgedEdgePatina(Canvas canvas, float w, float h, float strength, Random rng) {
        int edge = rng.nextInt(4);
        float depth = (0.14f + rng.nextFloat() * 0.14f);
        int peakAlpha = clampInt(Math.round((26f + rng.nextFloat() * 26f) * strength), 6, strength <= 1f ? 68 : 190);
        int midAlpha = clampInt(Math.round(peakAlpha * 0.42f), 2, strength <= 1f ? 32 : 90);

        int c0 = Color.argb(peakAlpha, 248, 152, 64);
        int c1 = Color.argb(midAlpha, 224, 92, 36);
        int c2 = Color.argb(0, 180, 50, 20);

        float x0, y0, x1, y1;
        switch (edge) {
            case 0:
                x0 = 0f; y0 = 0f; x1 = w * depth; y1 = h * (rng.nextFloat() * 0.12f);
                break;
            case 1:
                x0 = w; y0 = 0f; x1 = w * (1f - depth); y1 = h * (rng.nextFloat() * 0.12f);
                break;
            case 2:
                x0 = 0f; y0 = 0f; x1 = w * (rng.nextFloat() * 0.12f); y1 = h * depth;
                break;
            default:
                x0 = 0f; y0 = h; x1 = w * (rng.nextFloat() * 0.12f); y1 = h * (1f - depth);
                break;
        }

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
        paint.setShader(new LinearGradient(
            x0, y0, x1, y1,
            new int[] { c0, c1, c2 },
            new float[] { 0.0f, 0.42f, 1.0f },
            Shader.TileMode.CLAMP
        ));
        canvas.drawRect(0f, 0f, w, h, paint);
    }

    private static void applyOrganicDustAndFibers(Canvas canvas, float w, float h, float strength, Random rng) {
        float scale = Math.max(0.6f, Math.min(4.0f, Math.min(w, h) / 1000.0f));

        int speckCount = clampInt(Math.round((10f + 26f * strength) * Math.min(scale, 2.2f)), 4, strength <= 1f ? 64 : 150);
        Paint speckPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        speckPaint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < speckCount; i++) {
            float x = rng.nextFloat() * w;
            float y = rng.nextFloat() * h;
            float r = (0.45f + rng.nextFloat() * 1.15f) * scale;
            boolean darkMote = rng.nextFloat() < 0.35f;
            int alpha = clampInt(Math.round((32f + rng.nextInt(78)) * strength), 10, strength <= 1f ? 125 : 215);
            if (darkMote) {
                speckPaint.setColor(Color.argb(alpha, 26, 22, 18));
            } else {
                speckPaint.setColor(Color.argb(alpha, 246, 241, 230));
            }
            canvas.drawCircle(x, y, r, speckPaint);
        }

        int fiberCount = clampInt(Math.round(1.5f + 3.5f * strength), 1, strength <= 1f ? 6 : 13);
        Paint fiberPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fiberPaint.setStyle(Paint.Style.STROKE);
        fiberPaint.setStrokeCap(Paint.Cap.ROUND);
        Path path = new Path();

        for (int i = 0; i < fiberCount; i++) {
            float x1 = rng.nextFloat() * w;
            float y1 = rng.nextFloat() * h;
            float len = (6.0f + rng.nextFloat() * 14.0f) * scale;
            double angle = rng.nextFloat() * Math.PI * 2.0;
            float x2 = x1 + (float) Math.cos(angle) * len;
            float y2 = y1 + (float) Math.sin(angle) * len;
            float cx = (x1 + x2) * 0.5f + (rng.nextFloat() - 0.5f) * len * 0.75f;
            float cy = (y1 + y2) * 0.5f + (rng.nextFloat() - 0.5f) * len * 0.75f;

            fiberPaint.setStrokeWidth((0.55f + rng.nextFloat() * 0.4f) * scale);
            int alpha = clampInt(Math.round((45f + rng.nextInt(65)) * strength), 14, strength <= 1f ? 115 : 190);
            fiberPaint.setColor(rng.nextFloat() < 0.25f
                ? Color.argb(alpha, 30, 26, 22)
                : Color.argb(alpha, 242, 238, 228));

            path.reset();
            path.moveTo(x1, y1);
            path.quadTo(cx, cy, x2, y2);
            canvas.drawPath(path, fiberPaint);
        }

        if (strength >= 0.45f && rng.nextFloat() < 0.65f) {
            Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            linePaint.setStyle(Paint.Style.STROKE);
            linePaint.setStrokeWidth(0.55f * scale);
            int alpha = clampInt(Math.round(34f * strength), 8, strength <= 1f ? 42 : 130);
            linePaint.setColor(Color.argb(alpha, 250, 246, 238));
            float xTop = (0.08f + rng.nextFloat() * 0.84f) * w;
            float xBot = xTop + (rng.nextFloat() - 0.5f) * 4.0f * scale;
            canvas.drawLine(xTop, 0f, xBot, h, linePaint);
        }
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
