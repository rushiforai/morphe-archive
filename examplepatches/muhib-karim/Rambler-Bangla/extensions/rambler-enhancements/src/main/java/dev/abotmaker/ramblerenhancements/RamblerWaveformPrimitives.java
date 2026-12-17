package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;

/**
 * Shared zero-allocation Canvas, shader-cache, math, contour-sampling, palette, and vector-icon
 * primitives used across the Voice Orb, Floating Toolbar, Radial Wheel, and 56 Waveform Renderers.
 */
final class RamblerWaveformPrimitives {
    static final float TAU = HexDotScopeSimulation.TAU;
    static final float PI = (float) Math.PI;
    static final int DEFAULT_ACCENT = 0xFF4285F4;

    static final int GLIF_BLUE = 0xFF4285F4;
    static final int GLIF_RED = 0xFFEA4335;
    static final int GLIF_YELLOW = 0xFFFBBC05;
    static final int GLIF_GREEN = 0xFF34A853;

    static final float[] POS_3 = {0.0f, 0.48f, 1.0f};
    static final float[] POS_4_GAUSS = {0.0f, 0.32f, 0.68f, 1.0f};
    static final float[] POS_5_EVEN = {0.0f, 0.25f, 0.50f, 0.75f, 1.0f};
    static final float[] POS_5_AURORA = {0.0f, 0.24f, 0.50f, 0.76f, 1.0f};
    static final float[] POS_5_BEAM = {0.0f, 0.26f, 0.50f, 0.74f, 1.0f};
    static final float[] POS_6_EVEN = {0.0f, 0.20f, 0.40f, 0.60f, 0.80f, 1.0f};
    static final float[] POS_7_PRISM = {0.0f, 0.16f, 0.34f, 0.50f, 0.68f, 0.84f, 1.0f};

    static final int GRAD_NONE = 0;
    static final int GRAD_GLIF = 1;
    static final int GRAD_AURORA = 2;
    static final int GRAD_PRISM = 3;
    static final int GRAD_GEMINI = 4;
    static final int GRAD_CLAUDE = 5;
    static final int GRAD_PERPLEXITY = 6;
    static final int GRAD_SIRI = 7;
    static final int GRAD_CUSTOM = 8;

    private RamblerWaveformPrimitives() {
    }

    // -------------------------------------------------------------------------
    // Math, Color & Timing Helpers
    // -------------------------------------------------------------------------

    static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    static boolean isFinitePositive(float v) {
        return Float.isFinite(v) && v > 0.0f;
    }

    static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp((x - edge0) / Math.max(edge1 - edge0, 1e-6f), 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    static float positiveMod(float value, float modulus) {
        float m = value % modulus;
        return m < 0.0f ? (m + modulus) : m;
    }

    static float wrapPhase(float value, float limit) {
        return value > limit ? (value - limit) : value;
    }

    static float moveToward(float current, float target, float maxDelta) {
        return current < target
                ? Math.min(target, current + maxDelta)
                : Math.max(target, current - maxDelta);
    }

    static float stepDtSeconds(long nowNanos, long prevNanos, float maxDt) {
        if (prevNanos == 0L) {
            return 1.0f / 60.0f;
        }
        float dt = (nowNanos - prevNanos) * 1e-9f;
        return (dt <= 0.0f || dt > maxDt) ? (1.0f / 60.0f) : dt;
    }

    static int toAlphaByte(float alpha, float maxAlpha) {
        return Math.round(255.0f * clamp(alpha, 0.0f, maxAlpha));
    }

    static int withAlpha(int color, int alphaByte) {
        return (clampInt(alphaByte, 0, 255) << 24) | (color & 0x00FFFFFF);
    }

    static int applyAlpha(int color, float factor) {
        int a = Math.round(Color.alpha(color) * clamp(factor, 0.0f, 1.0f));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    static int blendColor(int base, int overlay, float ratio) {
        float t = clamp(ratio, 0.0f, 1.0f);
        return Color.argb(
                Color.alpha(base),
                Math.round(Color.red(base) * (1.0f - t) + Color.red(overlay) * t),
                Math.round(Color.green(base) * (1.0f - t) + Color.green(overlay) * t),
                Math.round(Color.blue(base) * (1.0f - t) + Color.blue(overlay) * t));
    }

    static boolean isLightColor(int color) {
        return (0.299f * Color.red(color) + 0.587f * Color.green(color) + 0.114f * Color.blue(color)) > 175.0f;
    }

    static int lerpRgb(float[] a, float[] b, float t) {
        float f = clamp(t, 0.0f, 1.0f);
        return HexDotScopeRenderer.packRgb(
                a[0] + (b[0] - a[0]) * f,
                a[1] + (b[1] - a[1]) * f,
                a[2] + (b[2] - a[2]) * f);
    }

    static void unpackRgb24(int rgb24, float[] outRgb) {
        outRgb[0] = ((rgb24 >> 16) & 0xFF) / 255.0f;
        outRgb[1] = ((rgb24 >> 8) & 0xFF) / 255.0f;
        outRgb[2] = (rgb24 & 0xFF) / 255.0f;
    }

    static int shiftHsv(
            int argb, float deltaHueDeg, float satScale, float valScale,
            float lowSatFloor, float minSat, float maxSat, float minVal, float maxVal,
            float[] hsvScratch) {
        Color.colorToHSV(argb, hsvScratch);
        hsvScratch[0] = positiveMod(hsvScratch[0] + deltaHueDeg, 360.0f);
        float baseSat = hsvScratch[1] < 0.14f ? lowSatFloor : hsvScratch[1];
        hsvScratch[1] = clamp(baseSat * satScale, minSat, maxSat);
        hsvScratch[2] = clamp(hsvScratch[2] * valScale, minVal, maxVal);
        return Color.HSVToColor(0xFF, hsvScratch);
    }

    static int shiftHarmonic(int argb, float deltaHue, float satScale, float valScale, float[] hsv) {
        return shiftHsv(argb, deltaHue, satScale, valScale, 0.20f, 0.16f, 0.92f, 0.24f, 0.98f, hsv);
    }

    static int shiftBorderHue(int argb, float deltaHue, float satScale, float valScale, float[] hsv) {
        return shiftHsv(argb, deltaHue, satScale, valScale, 0.24f, 0.18f, 1.0f, 0.22f, 1.0f, hsv);
    }

    // -------------------------------------------------------------------------
    // Context / Theme / Safe Logging Helpers
    // -------------------------------------------------------------------------

    static float densityOrDefault(Context context, float fallback) {
        if (context != null && context.getResources() != null) {
            float d = context.getResources().getDisplayMetrics().density;
            if (d > 0.0f) {
                return d;
            }
        }
        return fallback;
    }

    static boolean isDarkMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    static int resolveThemeAccent(Context context) {
        if (context == null) {
            return DEFAULT_ACCENT;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return context.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignored) {
                // Fall back to theme attribute lookup.
            }
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return out.data;
            }
        } catch (Throwable ignored) {
            // Fall back to default accent.
        }
        return DEFAULT_ACCENT;
    }

    static boolean isReduceMotion(Context context) {
        if (context == null) {
            return false;
        }
        try {
            return Settings.Global.getFloat(
                    context.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f) <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void logWarningSafely(String tag, String message, Throwable err) {
        try {
            Log.w(tag, message, err);
        } catch (Throwable ignored) {
            // Hooks and previews must never throw.
        }
    }

    // -------------------------------------------------------------------------
    // Zero-Alloc Paint, Path & Canvas Helpers
    // -------------------------------------------------------------------------

    static Paint newFillPaint() {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);
        return p;
    }

    static Paint newRoundStrokePaint() {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        return p;
    }

    static void drawStrokePath(
            Canvas canvas, Paint paint, Path path, int rgb, float alpha, float maxAlpha, float widthPx) {
        int a = toAlphaByte(alpha, maxAlpha);
        if (a >= 2) {
            paint.setColor((a << 24) | (rgb & 0xFFFFFF));
            paint.setStrokeWidth(widthPx);
            canvas.drawPath(path, paint);
        }
    }

    static void drawFillCircle(
            Canvas canvas, Paint paint, float cx, float cy, float r, int rgb, float alpha, float maxAlpha) {
        int a = toAlphaByte(alpha, maxAlpha);
        if (a >= 2) {
            paint.setColor((a << 24) | (rgb & 0xFFFFFF));
            canvas.drawCircle(cx, cy, r, paint);
        }
    }

    static void drawStrokeLine(
            Canvas canvas, Paint paint, float x0, float y0, float x1, float y1,
            int rgb, float alpha, float maxAlpha, float widthPx) {
        int a = toAlphaByte(alpha, maxAlpha);
        if (a >= 2) {
            paint.setColor((a << 24) | (rgb & 0xFFFFFF));
            paint.setStrokeWidth(widthPx);
            canvas.drawLine(x0, y0, x1, y1, paint);
        }
    }

    static void drawFillRoundRect(
            Canvas canvas, Paint paint, RectF rect, float rx, float ry,
            int rgb, float alpha, float maxAlpha) {
        int a = toAlphaByte(alpha, maxAlpha);
        if (a >= 2) {
            paint.setColor((a << 24) | (rgb & 0xFFFFFF));
            canvas.drawRoundRect(rect, rx, ry, paint);
        }
    }

    static void buildOpenMidpointSpline(Path out, float[] xs, float[] ys, int count) {
        out.rewind();
        out.moveTo(xs[0], ys[0]);
        for (int i = 1; i < count; i++) {
            out.quadTo(xs[i - 1], ys[i - 1], (xs[i - 1] + xs[i]) * 0.5f, (ys[i - 1] + ys[i]) * 0.5f);
        }
        out.lineTo(xs[count - 1], ys[count - 1]);
    }

    static void buildClosedMidpointSpline(Path out, float[] xs, float[] ys, int count) {
        out.rewind();
        out.moveTo((xs[count - 1] + xs[0]) * 0.5f, (ys[count - 1] + ys[0]) * 0.5f);
        for (int i = 0; i < count; i++) {
            int next = (i + 1) % count;
            out.quadTo(xs[i], ys[i], (xs[i] + xs[next]) * 0.5f, (ys[i] + ys[next]) * 0.5f);
        }
        out.close();
    }

    // -------------------------------------------------------------------------
    // Curated AI Brand Palette Table (Single Source of Truth)
    // -------------------------------------------------------------------------

    static final class BrandSpec {
        final String id;
        final int gradKind;
        final int darkBase, darkProc, darkCore, lightBase, lightCore;
        final int idleDarkArgb, idleLightArgb;
        final int[] chord5;
        final int[] loopStops;
        final float[] loopPositions;
        final int[] swatchColors;

        BrandSpec(
                String id, int gradKind,
                int darkBase, int darkProc, int darkCore, int lightBase, int lightCore,
                int idleDarkArgb, int idleLightArgb,
                int[] chord5, int[] loopStops, float[] loopPositions, int[] swatchColors) {
            this.id = id;
            this.gradKind = gradKind;
            this.darkBase = darkBase;
            this.darkProc = darkProc;
            this.darkCore = darkCore;
            this.lightBase = lightBase;
            this.lightCore = lightCore;
            this.idleDarkArgb = idleDarkArgb;
            this.idleLightArgb = idleLightArgb;
            this.chord5 = chord5;
            this.loopStops = loopStops;
            this.loopPositions = loopPositions;
            this.swatchColors = swatchColors;
        }
    }

    static final BrandSpec BRAND_GEMINI = new BrandSpec(
            RamblerWaveformSettings.THEME_PACK_GEMINI, GRAD_GEMINI,
            0x4285F4, 0x8B6CE8, 0xEEF4FF, 0x2F6FE0, 0x4C39B8,
            0xFF669DF6, 0xFF4285F4,
            new int[]{0xFF4285F4, 0xFF669DF6, 0xFF8B6CE8, 0xFFC96B8C, 0xFF5EC8F8},
            new int[]{0xFF4285F4, 0xFF669DF6, 0xFF8B6CE8, 0xFFC96B8C, 0xFF5EC8F8, 0xFF4285F4},
            POS_6_EVEN,
            new int[]{0xFF4285F4, 0xFF8B6CE8, 0xFFC96B8C, 0xFF5EC8F8});

    static final BrandSpec BRAND_CLAUDE = new BrandSpec(
            RamblerWaveformSettings.THEME_PACK_CLAUDE, GRAD_CLAUDE,
            0xD97757, 0xE5946B, 0xFDEBD6, 0xC25B3A, 0x7C2D12,
            0xFFD97757, 0xFFC25B3A,
            new int[]{0xFFB85537, 0xFFD97757, 0xFFE8A07A, 0xFFFDEBD6, 0xFFD97757},
            new int[]{0xFFB85537, 0xFFD97757, 0xFFFDEBD6, 0xFFE8A07A, 0xFFB85537},
            POS_5_EVEN,
            new int[]{0xFFB85537, 0xFFD97757, 0xFFE8A07A, 0xFFFDEBD6});

    static final BrandSpec BRAND_PERPLEXITY = new BrandSpec(
            RamblerWaveformSettings.THEME_PACK_PERPLEXITY, GRAD_PERPLEXITY,
            0x1FB8CD, 0x22D3EE, 0xE2FDFF, 0x0E7490, 0x094A59,
            0xFF20D4E0, 0xFF0E7490,
            new int[]{0xFF0A4F5E, 0xFF1FB8CD, 0xFF5CEEE6, 0xFFECFEFF, 0xFF1FB8CD},
            new int[]{0xFF0A4F5E, 0xFF1FB8CD, 0xFFECFEFF, 0xFF5CEEE6, 0xFF0A4F5E},
            POS_5_EVEN,
            new int[]{0xFF0A4F5E, 0xFF1FB8CD, 0xFF5CEEE6});

    static final BrandSpec BRAND_SIRI = new BrandSpec(
            RamblerWaveformSettings.THEME_PACK_SIRI, GRAD_SIRI,
            0x7C9BFF, 0xB47CFF, 0xFFF7F0, 0x5A6CF0, 0x6B21A8,
            0xFFA855F7, 0xFF6366F1,
            new int[]{0xFF60A5FA, 0xFFA855F7, 0xFFF472B6, 0xFFFB923C, 0xFFFFF8F1},
            new int[]{0xFF60A5FA, 0xFFA855F7, 0xFFF472B6, 0xFFFB923C, 0xFFFFF8F1, 0xFF60A5FA},
            POS_6_EVEN,
            new int[]{0xFF60A5FA, 0xFFA855F7, 0xFFF472B6, 0xFFFB923C});

    static BrandSpec brandSpecOrNull(String brandId) {
        if (brandId == null) {
            return null;
        }
        switch (brandId) {
            case RamblerWaveformSettings.THEME_PACK_GEMINI: return BRAND_GEMINI;
            case RamblerWaveformSettings.THEME_PACK_CLAUDE: return BRAND_CLAUDE;
            case RamblerWaveformSettings.THEME_PACK_PERPLEXITY: return BRAND_PERPLEXITY;
            case RamblerWaveformSettings.THEME_PACK_SIRI: return BRAND_SIRI;
            default: return null;
        }
    }

    static BrandSpec brandSpecOrGemini(String brandId) {
        BrandSpec spec = brandSpecOrNull(brandId);
        return spec != null ? spec : BRAND_GEMINI;
    }

    private static final int[] MATRIX_DARK_CHORD = {0xFF1D355E, 0xFF3B6FD8, 0xFF6BA6FF, 0xFF9EC9FF, 0xFFEAF4FF};
    private static final int[] MATRIX_LIGHT_CHORD = {0xFFBFDBFE, 0xFF60A5FA, 0xFF2563EB, 0xFF1D4ED8, 0xFF1E3A8A};
    private static final int[] PLASMA_DARK_CHORD = {0xFF4F6BF8, 0xFF7B85FF, 0xFFA48EFF, 0xFFD0A8FF, 0xFFF7F5FF};
    private static final int[] PLASMA_LIGHT_CHORD = {0xFF4338CA, 0xFF6366F1, 0xFF8B5CF6, 0xFFA855F7, 0xFF312E81};
    private static final int[] SPHERE_DARK_CHORD = {0xFF1E3A8A, 0xFF2563EB, 0xFF4F8EF7, 0xFF7CB4FF, 0xFFDBEAFE};
    private static final int[] SPHERE_LIGHT_CHORD = {0xFF93C5FD, 0xFF3B82F6, 0xFF2563EB, 0xFF1D4ED8, 0xFF1E3A8A};

    static float resolveEffectiveSlotPalette(
            String style, String colorSpec, boolean isDark, int themeAccent, boolean isProcessing,
            float[] outBase, float[] outCore, float[] hsvScratch) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorSpec);
        if (effectiveBrand != null) {
            BrandSpec spec = brandSpecOrGemini(effectiveBrand);
            unpackRgb24(isDark ? (isProcessing ? spec.darkProc : spec.darkBase) : spec.lightBase, outBase);
            unpackRgb24(isDark ? spec.darkCore : spec.lightCore, outCore);
            return 1.0f;
        }
        int fullAreaFamily = RamblerWaveformSettings.isHexDefault(colorSpec)
                ? RamblerWaveformSettings.fullAreaFamilyOf(style) : 0;
        if (fullAreaFamily == 1) {
            unpackRgb24(isDark ? (isProcessing ? 0x6CA8FF : 0x5B9BFF) : 0x2563EB, outBase);
            unpackRgb24(isDark ? 0xE6F2FF : 0x1D4ED8, outCore);
            return 1.0f;
        } else if (fullAreaFamily == 2) {
            unpackRgb24(isDark ? (isProcessing ? 0x9B7EFF : 0x7C83FF) : 0x5B4CE6, outBase);
            unpackRgb24(isDark ? 0xF5F3FF : 0x3730A3, outCore);
            return 1.0f;
        } else if (fullAreaFamily == 3) {
            unpackRgb24(isDark ? (isProcessing ? 0x60A5FA : 0x4F8EF7) : 0x1D4ED8, outBase);
            unpackRgb24(isDark ? 0xDBEAFE : 0x1E3A8A, outCore);
            return 1.0f;
        }
        return HexDotScopeRenderer.resolveSlotColors(
                colorSpec, isDark, themeAccent, isProcessing, outBase, outCore, hsvScratch);
    }

    static void resolveFullAreaChord5(
            int family, String colorSpec, boolean isDark, int baseRgb24, int coreRgb24,
            int[] out5, float[] hsvScratch) {
        if (RamblerWaveformSettings.isHexDefault(colorSpec)) {
            int[] src = family == 1 ? (isDark ? MATRIX_DARK_CHORD : MATRIX_LIGHT_CHORD)
                    : family == 2 ? (isDark ? PLASMA_DARK_CHORD : PLASMA_LIGHT_CHORD)
                    : (isDark ? SPHERE_DARK_CHORD : SPHERE_LIGHT_CHORD);
            System.arraycopy(src, 0, out5, 0, 5);
            return;
        }
        resolveChord5(RamblerWaveformSettings.brandIdForColor(colorSpec), isDark, baseRgb24, coreRgb24, out5, hsvScratch);
    }

    static void resolveChord5(
            String effectiveBrand, boolean isDark, int baseRgb24, int coreRgb24,
            int[] out5, float[] hsvScratch) {
        BrandSpec spec = brandSpecOrNull(effectiveBrand);
        if (spec != null) {
            System.arraycopy(spec.chord5, 0, out5, 0, 5);
            return;
        }
        int baseArgb = 0xFF000000 | (baseRgb24 & 0xFFFFFF);
        int coreArgb = 0xFF000000 | (coreRgb24 & 0xFFFFFF);
        out5[0] = shiftHarmonic(baseArgb, -22.0f, 1.06f, isDark ? 0.78f : 0.86f, hsvScratch);
        out5[1] = baseArgb;
        out5[2] = shiftHarmonic(baseArgb, 24.0f, 1.08f, isDark ? 1.08f : 0.96f, hsvScratch);
        out5[3] = coreArgb;
        out5[4] = shiftHarmonic(baseArgb, -12.0f, 0.92f, isDark ? 1.12f : 1.02f, hsvScratch);
    }

    static int resolveGradKind(String effectiveBrand, int defaultKind) {
        BrandSpec spec = brandSpecOrNull(effectiveBrand);
        if (spec != null) {
            return spec.gradKind;
        }
        return effectiveBrand == null ? GRAD_CUSTOM : defaultKind;
    }

    // -------------------------------------------------------------------------
    // Zero-Alloc Shader Caches (Gaussian Cloud, Linear, Beam, Vertical, Symmetric, Sweep)
    // -------------------------------------------------------------------------

    static final class GaussianCloudCache {
        private static final int SLOTS = 6;
        private final RadialGradient[] grads = new RadialGradient[SLOTS];
        private final int[] keys = {-1, -1, -1, -1, -1, -1};
        private final int[] colors4 = new int[4];
        private int nextSlot = 0;

        void drawCloud(
                Canvas canvas, Paint paint, Matrix matrix, RectF scratchRect,
                float cx, float cy, float rx, float ry, int rgb, float alpha01) {
            if (!Float.isFinite(cx) || !Float.isFinite(cy) || !isFinitePositive(rx) || !isFinitePositive(ry)
                    || rx <= 1.0f || ry <= 1.0f) {
                return;
            }
            int alphaByte = toAlphaByte(alpha01, 1.0f);
            if (alphaByte < 2) {
                return;
            }
            RadialGradient grad = getOrCreate(rgb & 0xFFFFFF);
            matrix.reset();
            matrix.setScale(rx, ry);
            matrix.postTranslate(cx, cy);
            grad.setLocalMatrix(matrix);
            paint.setShader(grad);
            paint.setAlpha(alphaByte);
            scratchRect.set(cx - rx, cy - ry, cx + rx, cy + ry);
            canvas.drawOval(scratchRect, paint);
            paint.setShader(null);
            paint.setAlpha(255);
        }

        private RadialGradient getOrCreate(int rgb24) {
            for (int i = 0; i < SLOTS; i++) {
                if (keys[i] == rgb24 && grads[i] != null) {
                    return grads[i];
                }
            }
            colors4[0] = (0xFF << 24) | rgb24;
            colors4[1] = (0x85 << 24) | rgb24;
            colors4[2] = (0x24 << 24) | rgb24;
            colors4[3] = 0x00000000;
            RadialGradient created = new RadialGradient(
                    0.0f, 0.0f, 1.0f, colors4, POS_4_GAUSS, Shader.TileMode.CLAMP);
            int idx = nextSlot;
            nextSlot = (nextSlot + 1) % SLOTS;
            keys[idx] = rgb24;
            grads[idx] = created;
            return created;
        }
    }

    static final class BrandLinearCache {
        private final int[] colors5 = new int[5];
        private final float[] hsv = new float[3];
        private LinearGradient cached;
        private int cachedKind = GRAD_NONE;
        private int keyA = -1, keyB = -1;

        LinearGradient get(String effectiveBrand, int defaultKind, int baseRgb, int coreRgb) {
            int kind = resolveGradKind(effectiveBrand, defaultKind);
            if (cached != null && cachedKind == kind
                    && (kind != GRAD_CUSTOM || (keyA == baseRgb && keyB == coreRgb))) {
                return cached;
            }
            BrandSpec spec = kind == GRAD_GEMINI ? BRAND_GEMINI
                    : kind == GRAD_CLAUDE ? BRAND_CLAUDE
                    : kind == GRAD_PERPLEXITY ? BRAND_PERPLEXITY
                    : kind == GRAD_SIRI ? BRAND_SIRI : null;
            if (spec != null) {
                cached = new LinearGradient(0f, 0f, 1f, 0f, spec.loopStops, spec.loopPositions, Shader.TileMode.REPEAT);
            } else {
                int baseArgb = 0xFF000000 | baseRgb;
                int coreArgb = 0xFF000000 | coreRgb;
                colors5[0] = shiftHarmonic(baseArgb, -22.0f, 1.04f, 0.90f, hsv);
                colors5[1] = baseArgb;
                colors5[2] = coreArgb;
                colors5[3] = shiftHarmonic(baseArgb, 24.0f, 1.06f, 1.04f, hsv);
                colors5[4] = colors5[0];
                cached = new LinearGradient(0f, 0f, 1f, 0f, colors5, POS_5_EVEN, Shader.TileMode.REPEAT);
            }
            cachedKind = kind;
            keyA = baseRgb;
            keyB = coreRgb;
            return cached;
        }
    }

    static final class BeamLinearCache {
        private final int[] colors5 = new int[5];
        private LinearGradient cached;
        private int keyA = -1, keyB = -1;
        private final int midAlphaHex, peakAlphaHex;

        BeamLinearCache(int midAlphaHex, int peakAlphaHex) {
            this.midAlphaHex = midAlphaHex;
            this.peakAlphaHex = peakAlphaHex;
        }

        LinearGradient get(int baseRgb, int highlightRgb) {
            if (cached != null && keyA == baseRgb && keyB == highlightRgb) {
                return cached;
            }
            colors5[0] = 0x00000000;
            colors5[1] = (midAlphaHex << 24) | (baseRgb & 0xFFFFFF);
            colors5[2] = (peakAlphaHex << 24) | (highlightRgb & 0xFFFFFF);
            colors5[3] = colors5[1];
            colors5[4] = 0x00000000;
            cached = new LinearGradient(0f, 0f, 1f, 0f, colors5, POS_5_BEAM, Shader.TileMode.CLAMP);
            keyA = baseRgb;
            keyB = highlightRgb;
            return cached;
        }
    }

    static final class VertLinearCache {
        private final LinearGradient[] grads;
        private final int[] keyA, keyB, keyC;
        private final int[] colors3 = new int[3];
        private int nextSlot = 0;

        VertLinearCache(int slots) {
            grads = new LinearGradient[slots];
            keyA = new int[slots];
            keyB = new int[slots];
            keyC = new int[slots];
        }

        LinearGradient get(int c0, int c1, int c2) {
            for (int i = 0; i < grads.length; i++) {
                if (grads[i] != null && keyA[i] == c0 && keyB[i] == c1 && keyC[i] == c2) {
                    return grads[i];
                }
            }
            colors3[0] = c0;
            colors3[1] = c1;
            colors3[2] = c2;
            LinearGradient created = new LinearGradient(0f, 0f, 0f, 1f, colors3, POS_3, Shader.TileMode.CLAMP);
            int idx = nextSlot;
            nextSlot = (nextSlot + 1) % grads.length;
            grads[idx] = created;
            keyA[idx] = c0;
            keyB[idx] = c1;
            keyC[idx] = c2;
            return created;
        }
    }

    /** 5-stop symmetric feathered horizontal LinearGradient cache: 0 -> mid -> core -> mid -> 0. */
    static final class SymmetricLinearCache {
        private final float[] positions;
        private final float midAlphaRatio;
        private final int[] colors = new int[5];
        private LinearGradient cached;
        private int cachedBase = -1, cachedCore = -1, cachedAlpha = -1;

        SymmetricLinearCache(float[] positions, float midAlphaRatio) {
            this.positions = positions;
            this.midAlphaRatio = midAlphaRatio;
        }

        LinearGradient get(int baseRgb, int coreRgb, int alphaByte) {
            if (cached != null && cachedBase == baseRgb && cachedCore == coreRgb && cachedAlpha == alphaByte) {
                return cached;
            }
            int midA = Math.round(alphaByte * midAlphaRatio);
            colors[0] = baseRgb;
            colors[1] = (midA << 24) | baseRgb;
            colors[2] = (alphaByte << 24) | coreRgb;
            colors[3] = (midA << 24) | baseRgb;
            colors[4] = baseRgb;
            cached = new LinearGradient(0f, 0f, 1f, 0f, colors, positions, Shader.TileMode.CLAMP);
            cachedBase = baseRgb;
            cachedCore = coreRgb;
            cachedAlpha = alphaByte;
            return cached;
        }
    }

    static final class SweepGradientCache {
        private static final int[] GLIF_LOOP = {GLIF_BLUE, GLIF_RED, GLIF_YELLOW, GLIF_GREEN, GLIF_BLUE};
        private final int[] colors5 = new int[5];
        private final int[] colors7 = new int[7];
        private final float[] hsv = new float[3];

        private SweepGradient cached;
        private int cachedKind = GRAD_NONE;
        private int keyA = -1, keyB = -1;
        private float cachedCx = Float.NaN, cachedCy = Float.NaN;
        int rebuildCount = 0;

        SweepGradient get(int kind, int baseRgb, int coreRgb, float cx, float cy) {
            BrandSpec brand = kind == GRAD_GEMINI ? BRAND_GEMINI
                    : kind == GRAD_CLAUDE ? BRAND_CLAUDE
                    : kind == GRAD_PERPLEXITY ? BRAND_PERPLEXITY
                    : kind == GRAD_SIRI ? BRAND_SIRI : null;
            int kA = kind == GRAD_GLIF ? GLIF_BLUE : (brand != null ? brand.loopStops[0] : baseRgb);
            int kB = kind == GRAD_GLIF ? GLIF_GREEN : (brand != null ? brand.loopStops[2] : coreRgb);
            if (cached != null && cachedKind == kind && keyA == kA && keyB == kB
                    && Math.abs(cx - cachedCx) < 0.05f && Math.abs(cy - cachedCy) < 0.05f) {
                return cached;
            }
            if (kind == GRAD_GLIF) {
                cached = new SweepGradient(cx, cy, GLIF_LOOP, POS_5_EVEN);
            } else if (brand != null) {
                cached = new SweepGradient(cx, cy, brand.loopStops, brand.loopPositions);
            } else if (kind == GRAD_PRISM) {
                int baseArgb = 0xFF000000 | baseRgb;
                colors7[0] = shiftBorderHue(baseArgb, -44.0f, 1.12f, 1.02f, hsv);
                colors7[1] = shiftBorderHue(baseArgb, -16.0f, 1.04f, 1.04f, hsv);
                colors7[2] = 0xFF000000 | coreRgb;
                colors7[3] = shiftBorderHue(baseArgb, 24.0f, 1.10f, 1.05f, hsv);
                colors7[4] = shiftBorderHue(baseArgb, 56.0f, 1.14f, 1.02f, hsv);
                colors7[5] = shiftBorderHue(baseArgb, 18.0f, 1.02f, 1.00f, hsv);
                colors7[6] = colors7[0];
                cached = new SweepGradient(cx, cy, colors7, POS_7_PRISM);
            } else {
                int baseArgb = 0xFF000000 | baseRgb;
                int coreArgb = 0xFF000000 | coreRgb;
                boolean aurora = kind == GRAD_AURORA;
                colors5[0] = shiftBorderHue(baseArgb, aurora ? -28.0f : -22.0f, aurora ? 1.08f : 1.04f, aurora ? 1.0f : 0.90f, hsv);
                colors5[1] = baseArgb;
                colors5[2] = coreArgb;
                colors5[3] = shiftBorderHue(baseArgb, aurora ? 34.0f : 24.0f, aurora ? 1.12f : 1.06f, 1.04f, hsv);
                colors5[4] = colors5[0];
                cached = new SweepGradient(cx, cy, colors5, aurora ? POS_5_AURORA : POS_5_EVEN);
            }
            cachedKind = kind;
            keyA = kA;
            keyB = kB;
            cachedCx = cx;
            cachedCy = cy;
            rebuildCount++;
            return cached;
        }

        SweepGradient getForBrandOrHarmonic(String effectiveBrand, int baseRgb, int coreRgb, float cx, float cy) {
            BrandSpec spec = brandSpecOrNull(effectiveBrand);
            return get(spec != null ? spec.gradKind : GRAD_CUSTOM, baseRgb, coreRgb, cx, cy);
        }
    }

    // -------------------------------------------------------------------------
    // Zero-Alloc Header Strip Render Context (Shared by All Bar Renderers)
    // -------------------------------------------------------------------------

    static final class HeaderFrame {
        final Paint glowPaint = newFillPaint();
        final Path clipPath = new Path();
        final RectF clipRect = new RectF();
        final float[] clipRadii = new float[8];
        final float[] baseRgb = new float[3];
        final float[] coreRgb = new float[3];
        final float[] hsvScratch = new float[3];
        final float[] lobeScratch = new float[3];

        Rect bounds;
        int widthPx, heightPx;
        float density, widthDp, heightDp, halfW, halfH, radiusDp;
        float leadingInsetDp, trailingInsetDp, windowFadeDp;
        float spacingNorm, glowScale, effectiveOpacity, dt, level, response;
        float startX, endX, spanX, centerY;
        int baseColor, coreColor;
        boolean clipped;
        int saveCount;

        boolean prepare(
                Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx,
                float leadingInsetDp, float trailingInsetDp, float windowFadeDp,
                boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
                float dtSeconds, float level01, float externalOpacity,
                boolean isProcessing, boolean useEffectiveBrand) {
            if (canvas == null || bounds == null || settings == null) {
                return false;
            }
            int w = bounds.width();
            int h = bounds.height();
            if (w <= 8 || h <= 8) {
                return false;
            }
            this.bounds = bounds;
            this.widthPx = w;
            this.heightPx = h;
            this.density = (Float.isFinite(rawDensity) && rawDensity > 0.5f) ? rawDensity : 1.0f;
            if (this.density < 1.0f && !useEffectiveBrand) {
                this.density = 1.0f;
            }

            String colorSpec = isProcessing
                    ? settings.getProcessingColorValue()
                    : settings.getListeningColorValue();
            float slotAlpha;
            if (useEffectiveBrand) {
                String style = isProcessing ? settings.getProcessingStyle() : settings.getListeningStyle();
                slotAlpha = resolveEffectiveSlotPalette(
                        style, colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
            } else {
                slotAlpha = HexDotScopeRenderer.resolveSlotColors(
                        colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
            }
            this.effectiveOpacity = clamp(externalOpacity, 0.0f, 1.0f) * slotAlpha;
            if (this.effectiveOpacity <= 0.002f) {
                return false;
            }

            float safeDt = (Float.isFinite(dtSeconds) && dtSeconds > 0.0f) ? dtSeconds : 0.0f;
            this.dt = clamp(safeDt, 0.0f, 0.05f);
            float rawLevel = Float.isFinite(level01) ? level01 : 0.0f;
            this.level = isProcessing ? 0.0f : clamp(rawLevel, 0.0f, 1.0f);
            this.response = settings.getVoiceResponse();
            this.widthDp = w / density;
            this.heightDp = h / density;
            this.halfW = widthDp * 0.5f;
            this.halfH = heightDp * 0.5f;
            this.radiusDp = useEffectiveBrand
                    ? clamp(cornerRadiusPx / density, 0.0f, halfH)
                    : (cornerRadiusPx / density);
            this.leadingInsetDp = leadingInsetDp;
            this.trailingInsetDp = trailingInsetDp;
            this.windowFadeDp = windowFadeDp;
            this.spacingNorm = (settings.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP)
                    / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
            this.glowScale = settings.getGlowIntensity();
            this.baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]);
            this.coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);

            float sx = bounds.left + Math.max(0.0f, leadingInsetDp) * density;
            float ex = bounds.right - Math.max(0.0f, trailingInsetDp) * density;
            if (ex <= sx + 8.0f) {
                sx = bounds.left;
                ex = bounds.right;
            }
            this.startX = sx;
            this.endX = ex;
            this.spanX = ex - sx;
            this.centerY = bounds.top + h * 0.5f;
            this.clipped = cornerRadiusPx > 0.5f;
            this.saveCount = 0;
            return true;
        }

        void beginClipAndHalo(
                Canvas canvas, float cornerRadiusPx, boolean isDark,
                RamblerWaveformSettings.SettingsSnapshot settings,
                float simGlow, float live, float cool, float glowMultiplier) {
            if (clipped) {
                saveCount = HexDotScopeRenderer.clipBottomRoundedCorners(
                        canvas, bounds, cornerRadiusPx, clipPath, clipRect, clipRadii);
            }
            if (settings.isIosHaloGlow() && glowScale > 0.01f) {
                HexDotScopeRenderer.drawIosEdgeLobes(
                        canvas, bounds, density, widthDp, heightDp,
                        leadingInsetDp, trailingInsetDp, isDark,
                        simGlow, live, cool, glowScale * glowMultiplier, effectiveOpacity,
                        baseRgb, coreRgb, lobeScratch, glowPaint);
            }
        }

        void endClip(Canvas canvas) {
            if (clipped) {
                canvas.restoreToCount(saveCount);
            }
        }

        float scopeWindowAtPx(float xPx, float yPx) {
            float pxDp = (xPx - bounds.left) / density - halfW;
            float pyDp = yPx == Float.MIN_VALUE ? 0.0f : ((yPx - bounds.top) / density - halfH);
            return HexDotScopeRenderer.scopeWindow(
                    pxDp, pyDp, halfW, halfH, radiusDp, leadingInsetDp, trailingInsetDp, windowFadeDp);
        }
    }

    // -------------------------------------------------------------------------
    // Zero-Alloc Closed Rounded-Rect / Circle Perimeter Sampler
    // -------------------------------------------------------------------------

    static final class ContourCache {
        final Path path = new Path();
        final PathMeasure measure = new PathMeasure();
        final RectF rect = new RectF();
        private final float[] tanScratch = new float[2];

        boolean valid = false;
        boolean isCircle = false;
        boolean useAnalytical = false;
        float left = Float.NaN, top = Float.NaN, width = Float.NaN, height = Float.NaN, rawCorner = Float.NaN;
        float clampedRadius = 0.0f, circleRadius = 0.0f, cx = 0.0f, cy = 0.0f, perimeterLength = 0.0f;
        int rebuildCount = 0;

        boolean ensure(RectF bounds, float cornerRadiusPx) {
            float l = bounds.left, t = bounds.top, w = bounds.width(), h = bounds.height();
            if (valid && Math.abs(l - left) < 0.01f && Math.abs(t - top) < 0.01f
                    && Math.abs(w - width) < 0.01f && Math.abs(h - height) < 0.01f
                    && Math.abs(cornerRadiusPx - rawCorner) < 0.01f) {
                return perimeterLength > 1.0f;
            }
            left = l;
            top = t;
            width = w;
            height = h;
            rawCorner = cornerRadiusPx;
            rect.set(l, t, l + w, t + h);
            cx = l + w * 0.5f;
            cy = t + h * 0.5f;
            float maxR = Math.min(w, h) * 0.5f;
            clampedRadius = clamp(cornerRadiusPx, 0.0f, maxR);
            isCircle = Math.abs(w - h) <= 0.5f && cornerRadiusPx >= maxR - 0.5f;
            circleRadius = maxR;

            path.rewind();
            if (isCircle) {
                path.addCircle(cx, cy, circleRadius, Path.Direction.CW);
            } else {
                path.addRoundRect(rect, clampedRadius, clampedRadius, Path.Direction.CW);
            }
            measure.setPath(path, true);
            float measured = measure.getLength();
            if (Float.isFinite(measured) && measured > 1.0f) {
                useAnalytical = false;
                perimeterLength = measured;
            } else {
                useAnalytical = true;
                perimeterLength = isCircle
                        ? TAU * maxR
                        : (2.0f * Math.max(0f, w - 2f * clampedRadius)
                                + 2.0f * Math.max(0f, h - 2f * clampedRadius)
                                + TAU * clampedRadius);
            }
            valid = perimeterLength > 1.0f;
            rebuildCount++;
            return valid;
        }

        void drawParallel(Canvas canvas, float outwardOffsetPx, Paint paint, RectF scratchRect) {
            if (Math.abs(outwardOffsetPx) < 0.05f) {
                canvas.drawPath(path, paint);
            } else if (isCircle) {
                canvas.drawCircle(cx, cy, Math.max(0.5f, circleRadius + outwardOffsetPx), paint);
            } else {
                scratchRect.set(rect.left - outwardOffsetPx, rect.top - outwardOffsetPx,
                        rect.right + outwardOffsetPx, rect.bottom + outwardOffsetPx);
                float r = Math.max(0.0f, clampedRadius + outwardOffsetPx);
                canvas.drawRoundRect(scratchRect, r, r, paint);
            }
        }

        void sample(float distancePx, float[] outPos, float[] outNormal) {
            float d = positiveMod(distancePx, perimeterLength);
            if (useAnalytical || !measure.getPosTan(d, outPos, tanScratch)) {
                sampleAnalytical(d, outPos, tanScratch);
            }
            computeOutwardNormal(outPos[0], outPos[1], tanScratch[0], tanScratch[1], cx, cy, outNormal);
        }

        void sampleAnalytical(float d, float[] outPos, float[] outTan) {
            if (isCircle) {
                float r = Math.max(0.5f, circleRadius);
                sampleArc(cx, cy, r, d / r, outPos, outTan);
                return;
            }
            float l = rect.left, t = rect.top, rEdge = rect.right, b = rect.bottom, rad = clampedRadius;
            float sh = Math.max(0.0f, width - 2.0f * rad);
            float sv = Math.max(0.0f, height - 2.0f * rad);
            float qa = (PI * 0.5f) * rad;

            if (d < sh) {
                setLine(l + rad + d, t, 1f, 0f, outPos, outTan);
            } else if ((d -= sh) < qa && rad > 1e-4f) {
                sampleArc(rEdge - rad, t + rad, rad, -PI * 0.5f + d / rad, outPos, outTan);
            } else if ((d -= qa) < sv) {
                setLine(rEdge, t + rad + d, 0f, 1f, outPos, outTan);
            } else if ((d -= sv) < qa && rad > 1e-4f) {
                sampleArc(rEdge - rad, b - rad, rad, d / rad, outPos, outTan);
            } else if ((d -= qa) < sh) {
                setLine(rEdge - rad - d, b, -1f, 0f, outPos, outTan);
            } else if ((d -= sh) < qa && rad > 1e-4f) {
                sampleArc(l + rad, b - rad, rad, PI * 0.5f + d / rad, outPos, outTan);
            } else if ((d -= qa) < sv) {
                setLine(l, b - rad - d, 0f, -1f, outPos, outTan);
            } else if (rad > 1e-4f) {
                sampleArc(l + rad, t + rad, rad, PI + clamp(d - sv, 0.0f, qa) / rad, outPos, outTan);
            } else {
                setLine(l, t, 1f, 0f, outPos, outTan);
            }
        }

        private static void setLine(float x, float y, float tx, float ty, float[] pos, float[] tan) {
            pos[0] = x;
            pos[1] = y;
            tan[0] = tx;
            tan[1] = ty;
        }

        private static void sampleArc(float acx, float acy, float r, float angle, float[] pos, float[] tan) {
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);
            pos[0] = acx + r * cos;
            pos[1] = acy + r * sin;
            tan[0] = -sin;
            tan[1] = cos;
        }

        boolean extractWrappedSegment(float startDistPx, float lengthPx, Path outPath, float[] posScratch) {
            outPath.rewind();
            if (perimeterLength <= 1.0f || lengthPx <= 0.5f) {
                return false;
            }
            float len = Math.min(lengthPx, perimeterLength);
            float start = positiveMod(startDistPx, perimeterLength);
            if (useAnalytical) {
                int steps = clampInt((int) Math.ceil(len / 8.0f), 8, 32);
                for (int i = 0; i <= steps; i++) {
                    sampleAnalytical(positiveMod(start + (len * i) / steps, perimeterLength), posScratch, tanScratch);
                    if (i == 0) {
                        outPath.moveTo(posScratch[0], posScratch[1]);
                    } else {
                        outPath.lineTo(posScratch[0], posScratch[1]);
                    }
                }
                return true;
            }
            if (perimeterLength - start < 0.25f) {
                start = 0.0f;
            }
            if (start + len <= perimeterLength) {
                return measure.getSegment(start, start + len, outPath, true);
            }
            boolean first = measure.getSegment(start, perimeterLength, outPath, true);
            float rem = (start + len) - perimeterLength;
            return rem > 0.25f ? (first | measure.getSegment(0.0f, rem, outPath, !first)) : first;
        }

        static void computeOutwardNormal(
                float px, float py, float tanX, float tanY,
                float centerX, float centerY, float[] outNormal) {
            float nx = tanY;
            float ny = -tanX;
            float lenSq = nx * nx + ny * ny;
            float rx = px - centerX;
            float ry = py - centerY;
            if (lenSq > 1e-10f) {
                float inv = 1.0f / (float) Math.sqrt(lenSq);
                nx *= inv;
                ny *= inv;
                if (nx * rx + ny * ry < 0.0f) {
                    nx = -nx;
                    ny = -ny;
                }
            } else {
                float rSq = rx * rx + ry * ry;
                if (rSq > 1e-10f) {
                    float invR = 1.0f / (float) Math.sqrt(rSq);
                    nx = rx * invR;
                    ny = ry * invR;
                } else {
                    nx = 0.0f;
                    ny = -1.0f;
                }
            }
            outNormal[0] = nx;
            outNormal[1] = ny;
        }
    }

    // -------------------------------------------------------------------------
    // Shared Crisp Zero-Alloc Canvas Vector Icons (Toolbar, Radial Wheel, Preview, Chips)
    // -------------------------------------------------------------------------

    static void drawRamblerMicSparkleIcon(
            Canvas canvas, float cx, float cy, float size, float strokeWidth, int color,
            Paint fillPaint, Paint strokePaint, RectF rect, Path path) {
        fillPaint.setColor(color);
        strokePaint.setColor(color);
        strokePaint.setStrokeWidth(strokeWidth);

        float mx = cx - size * 0.14f;
        float capW = size * 0.44f;
        float capH = size * 0.86f;
        float capTop = cy - size * 0.68f;
        rect.set(mx - capW * 0.5f, capTop, mx + capW * 0.5f, capTop + capH);
        canvas.drawRoundRect(rect, capW * 0.5f, capW * 0.5f, fillPaint);

        float cradleR = size * 0.46f;
        float cradleCy = capTop + capH - capW * 0.45f;
        rect.set(mx - cradleR, cradleCy - cradleR, mx + cradleR, cradleCy + cradleR);
        canvas.drawArc(rect, 12f, 156f, false, strokePaint);

        float stemTop = cradleCy + cradleR;
        float stemBot = stemTop + size * 0.30f;
        canvas.drawLine(mx, stemTop, mx, stemBot, strokePaint);
        canvas.drawLine(mx - size * 0.28f, stemBot, mx + size * 0.28f, stemBot, strokePaint);

        float sx = cx + size * 0.56f;
        float sy = cy - size * 0.46f;
        float outerR = size * 0.34f;
        float innerR = outerR * 0.32f;
        path.reset();
        path.moveTo(sx, sy - outerR);
        path.lineTo(sx + innerR, sy - innerR);
        path.lineTo(sx + outerR, sy);
        path.lineTo(sx + innerR, sy + innerR);
        path.lineTo(sx, sy + outerR);
        path.lineTo(sx - innerR, sy + innerR);
        path.lineTo(sx - outerR, sy);
        path.lineTo(sx - innerR, sy - innerR);
        path.close();
        canvas.drawPath(path, fillPaint);
    }

    static void drawBackspaceIcon(
            Canvas canvas, float cx, float cy, float size, float strokeWidth,
            float halfHScale, float xRadiusScale, int color, Paint strokePaint, Path path) {
        strokePaint.setColor(color);
        strokePaint.setStrokeWidth(strokeWidth);
        float left = cx - size * 0.92f;
        float midLeft = cx - size * 0.38f;
        float right = cx + size * 0.88f;
        float top = cy - size * halfHScale;
        float bot = cy + size * halfHScale;
        path.reset();
        path.moveTo(midLeft, top);
        path.lineTo(right, top);
        path.lineTo(right, bot);
        path.lineTo(midLeft, bot);
        path.lineTo(left, cy);
        path.close();
        canvas.drawPath(path, strokePaint);

        float xCx = cx + size * 0.22f;
        float xr = size * xRadiusScale;
        canvas.drawLine(xCx - xr, cy - xr, xCx + xr, cy + xr, strokePaint);
        canvas.drawLine(xCx + xr, cy - xr, xCx - xr, cy + xr, strokePaint);
    }

    static void drawEnterOrSearchIcon(
            Canvas canvas, float cx, float cy, float size, float strokeWidth,
            boolean isSearch, int color, Paint strokePaint, Path path) {
        strokePaint.setColor(color);
        strokePaint.setStrokeWidth(strokeWidth);
        if (isSearch) {
            float r = size * 0.50f;
            float gx = cx - size * 0.15f;
            float gy = cy - size * 0.15f;
            canvas.drawCircle(gx, gy, r, strokePaint);
            canvas.drawLine(gx + r * 0.72f, gy + r * 0.72f, cx + size * 0.75f, cy + size * 0.75f, strokePaint);
            return;
        }
        float right = cx + size * 0.68f;
        float left = cx - size * 0.68f;
        float top = cy - size * 0.50f;
        float midY = cy + size * 0.16f;
        float head = size * 0.34f;
        path.reset();
        path.moveTo(right, top);
        path.lineTo(right, midY);
        path.lineTo(left, midY);
        canvas.drawPath(path, strokePaint);
        path.reset();
        path.moveTo(left + head, midY - head);
        path.lineTo(left, midY);
        path.lineTo(left + head, midY + head);
        canvas.drawPath(path, strokePaint);
    }

    static void drawKeyboardIcon(
            Canvas canvas, float cx, float cy, float w, float h, float cornerR,
            float dotR, float strokeWidth, int color, Paint fillPaint, Paint strokePaint, RectF rect) {
        strokePaint.setColor(color);
        strokePaint.setStrokeWidth(strokeWidth);
        fillPaint.setColor(color);
        rect.set(cx - w, cy - h, cx + w, cy + h);
        canvas.drawRoundRect(rect, cornerR, cornerR, strokePaint);
        float row1Y = cy - h * 0.34f;
        float row2Y = cy + h * 0.04f;
        for (int col = -2; col <= 2; col++) {
            float kx = cx + col * (w * 0.34f);
            canvas.drawCircle(kx, row1Y, dotR, fillPaint);
            if (col >= -1 && col <= 1) {
                canvas.drawCircle(kx, row2Y, dotR, fillPaint);
            }
        }
        float spaceY = cy + h * 0.48f;
        canvas.drawLine(cx - w * 0.43f, spaceY, cx + w * 0.43f, spaceY, strokePaint);
    }

    static void drawSettingsGearIcon(
            Canvas canvas, float cx, float cy, float size, float strokeWidth, int color, Paint strokePaint) {
        strokePaint.setColor(color);
        strokePaint.setStrokeWidth(strokeWidth);
        float outerR = size * 0.63f;
        float toothIn = size * 0.57f;
        float toothOut = size * 0.89f;
        canvas.drawCircle(cx, cy, outerR * 0.47f, strokePaint);
        canvas.drawCircle(cx, cy, outerR, strokePaint);
        for (int i = 0; i < 8; i++) {
            double rad = i * (Math.PI * 0.25);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            canvas.drawLine(cx + cos * toothIn, cy + sin * toothIn,
                    cx + cos * toothOut, cy + sin * toothOut, strokePaint);
        }
    }
}
