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
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;

/**
 * Shared zero-allocation Canvas, shader-cache, math, contour-sampling, palette, animated-view, and
 * vector-icon primitives used across the Voice Orb, Floating Toolbar, Radial Wheel, and Renderers.
 */
final class RamblerWaveformPrimitives {
    static final float TAU = HexDotScopeSimulation.TAU, PI = (float) Math.PI;
    static final int DEFAULT_ACCENT = 0xFF4285F4, GLIF_BLUE = 0xFF4285F4, GLIF_RED = 0xFFEA4335, GLIF_YELLOW = 0xFFFBBC05, GLIF_GREEN = 0xFF34A853;
    static final float[] POS_3 = {0f, 0.48f, 1f}, POS_4_GAUSS = {0f, 0.32f, 0.68f, 1f}, POS_5_EVEN = {0f, 0.25f, 0.50f, 0.75f, 1f},
            POS_5_AURORA = {0f, 0.24f, 0.50f, 0.76f, 1f}, POS_5_BEAM = {0f, 0.26f, 0.50f, 0.74f, 1f}, POS_6_EVEN = {0f, 0.20f, 0.40f, 0.60f, 0.80f, 1f},
            POS_7_PRISM = {0f, 0.16f, 0.34f, 0.50f, 0.68f, 0.84f, 1f};
    static final int GRAD_NONE = 0, GRAD_GLIF = 1, GRAD_AURORA = 2, GRAD_PRISM = 3,
            GRAD_GEMINI = 4, GRAD_CLAUDE = 5, GRAD_PERPLEXITY = 6, GRAD_SIRI = 7, GRAD_CUSTOM = 8;

    private RamblerWaveformPrimitives() {}

    static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
    static int clampInt(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
    static boolean isFinitePositive(float v) { return Float.isFinite(v) && v > 0f; }
    static float positiveMod(float v, float mod) { float m = v % mod; return m < 0f ? (m + mod) : m; }
    static float wrapPhase(float v, float limit) { return v > limit ? (v - limit) : v; }
    static float moveToward(float cur, float target, float maxDelta) { return cur < target ? Math.min(target, cur + maxDelta) : Math.max(target, cur - maxDelta); }
    static float expApproach(float cur, float target, float rate, float dt) { return cur + (target - cur) * (1f - (float) Math.exp(-rate * dt)); }
    static int toAlphaByte(float alpha, float maxAlpha) { return Math.round(255f * clamp(alpha, 0f, maxAlpha)); }
    static int withAlpha(int color, int alphaByte) { return (clampInt(alphaByte, 0, 255) << 24) | (color & 0x00FFFFFF); }
    static int applyAlpha(int color, float factor) { return (color & 0x00FFFFFF) | (Math.round(Color.alpha(color) * clamp(factor, 0f, 1f)) << 24); }
    static boolean isLightColor(int c) { return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) > 175f; }
    static float smoothstep(float e0, float e1, float x) { float t = clamp((x - e0) / Math.max(e1 - e0, 1e-6f), 0f, 1f); return t * t * (3f - 2f * t); }
    static float bellWindow(float u, float k, float win) { float c = (u - 0.5f) * 2f; return (float) Math.exp(-c * c * k) * win; }
    static float stepDtSeconds(long nowNanos, long prevNanos, float maxDt) {
        if (prevNanos == 0L) return 1f / 60f;
        float dt = (nowNanos - prevNanos) * 1e-9f;
        return (dt <= 0f || dt > maxDt) ? (1f / 60f) : dt;
    }

    static int blendColor(int base, int overlay, float ratio) {
        float t = clamp(ratio, 0f, 1f), inv = 1f - t;
        return Color.argb(Color.alpha(base), Math.round(Color.red(base) * inv + Color.red(overlay) * t),
                Math.round(Color.green(base) * inv + Color.green(overlay) * t), Math.round(Color.blue(base) * inv + Color.blue(overlay) * t));
    }

    static int lerpRgb(float[] a, float[] b, float t) {
        float f = clamp(t, 0f, 1f);
        return HexDotScopeRenderer.packRgb(a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f, a[2] + (b[2] - a[2]) * f);
    }

    static void unpackRgb24(int rgb24, float[] outRgb) {
        outRgb[0] = ((rgb24 >> 16) & 0xFF) / 255f; outRgb[1] = ((rgb24 >> 8) & 0xFF) / 255f; outRgb[2] = (rgb24 & 0xFF) / 255f;
    }

    static int shiftHsv(int argb, float deltaHueDeg, float satScale, float valScale,
            float lowSatFloor, float minSat, float maxSat, float minVal, float maxVal, float[] hsv) {
        Color.colorToHSV(argb, hsv);
        hsv[0] = positiveMod(hsv[0] + deltaHueDeg, 360f);
        hsv[1] = clamp((hsv[1] < 0.14f ? lowSatFloor : hsv[1]) * satScale, minSat, maxSat);
        hsv[2] = clamp(hsv[2] * valScale, minVal, maxVal);
        return Color.HSVToColor(0xFF, hsv);
    }

    static int shiftHarmonic(int argb, float dHue, float s, float v, float[] hsv) { return shiftHsv(argb, dHue, s, v, 0.20f, 0.16f, 0.92f, 0.24f, 0.98f, hsv); }
    static int shiftBorderHue(int argb, float dHue, float s, float v, float[] hsv) { return shiftHsv(argb, dHue, s, v, 0.24f, 0.18f, 1f, 0.22f, 1f, hsv); }

    static float densityOrDefault(Context ctx, float fallback) {
        float d = (ctx != null && ctx.getResources() != null) ? ctx.getResources().getDisplayMetrics().density : 0f;
        return d > 0f ? d : fallback;
    }

    static boolean isDarkMode(Context ctx) {
        if (ctx == null || ctx.getResources() == null) return true;
        try { return (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES; }
        catch (Throwable ignored) { return true; }
    }

    static int resolveThemeAccent(Context ctx) {
        if (ctx == null) return DEFAULT_ACCENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) try { return ctx.getColor(android.R.color.system_accent1_500); } catch (Throwable ignored) {}
        try {
            TypedValue out = new TypedValue();
            if (ctx.getTheme() != null && ctx.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) return out.data;
        } catch (Throwable ignored) {}
        return DEFAULT_ACCENT;
    }

    static boolean isReduceMotion(Context ctx) {
        if (ctx == null) return false;
        try { return Settings.Global.getFloat(ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) <= 0.01f; }
        catch (Throwable ignored) { return false; }
    }

    static void logWarningSafely(String tag, String message, Throwable err) { try { Log.w(tag, message, err); } catch (Throwable ignored) {} }
    static Paint newFillPaint() { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.FILL); return p; }
    static Paint newStrokePaint(float w) { Paint p = new Paint(Paint.ANTI_ALIAS_FLAG); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(w); return p; }
    static Paint newRoundStrokePaint() { Paint p = newStrokePaint(0f); p.setStrokeCap(Paint.Cap.ROUND); p.setStrokeJoin(Paint.Join.ROUND); return p; }

    static void drawStrokePath(Canvas c, Paint p, Path path, int rgb, float alpha, float maxAlpha, float widthPx) {
        int a = toAlphaByte(alpha, maxAlpha);
        if (a >= 2) { p.setColor((a << 24) | (rgb & 0xFFFFFF)); p.setStrokeWidth(widthPx); c.drawPath(path, p); }
    }

    static void drawDualStroke(Canvas c, Paint p, Path path, int glowRgb, int coreRgb,
            float glowAlpha, float glowMax, float glowW, float coreAlpha, float coreW) {
        if (glowAlpha > 0.005f) drawStrokePath(c, p, path, glowRgb, glowAlpha, glowMax, glowW);
        drawStrokePath(c, p, path, coreRgb, coreAlpha, 1f, coreW);
    }

    static void drawFillCircle(Canvas c, Paint p, float cx, float cy, float r, int rgb, float alpha, float maxAlpha) {
        int a = toAlphaByte(alpha, maxAlpha); if (a >= 2) { p.setColor((a << 24) | (rgb & 0xFFFFFF)); c.drawCircle(cx, cy, r, p); }
    }

    static void drawStrokeLine(Canvas c, Paint p, float x0, float y0, float x1, float y1, int rgb, float alpha, float maxAlpha, float w) {
        int a = toAlphaByte(alpha, maxAlpha); if (a >= 2) { p.setColor((a << 24) | (rgb & 0xFFFFFF)); p.setStrokeWidth(w); c.drawLine(x0, y0, x1, y1, p); }
    }

    static void drawFillRoundRect(Canvas c, Paint p, RectF r, float rx, float ry, int rgb, float alpha, float maxAlpha) {
        int a = toAlphaByte(alpha, maxAlpha); if (a >= 2) { p.setColor((a << 24) | (rgb & 0xFFFFFF)); c.drawRoundRect(r, rx, ry, p); }
    }

    static void drawCard(Canvas c, RectF rect, float corner, Paint fill, int bg, Paint stroke, int border) {
        fill.setColor(bg); c.drawRoundRect(rect, corner, corner, fill);
        stroke.setColor(border); c.drawRoundRect(rect, corner, corner, stroke);
    }

    static void buildOpenMidpointSpline(Path out, float[] xs, float[] ys, int count) {
        out.rewind(); out.moveTo(xs[0], ys[0]);
        for (int i = 1; i < count; i++) out.quadTo(xs[i - 1], ys[i - 1], (xs[i - 1] + xs[i]) * 0.5f, (ys[i - 1] + ys[i]) * 0.5f);
        out.lineTo(xs[count - 1], ys[count - 1]);
    }

    static void buildClosedMidpointSpline(Path out, float[] xs, float[] ys, int count) {
        out.rewind(); out.moveTo((xs[count - 1] + xs[0]) * 0.5f, (ys[count - 1] + ys[0]) * 0.5f);
        for (int i = 0; i < count; i++) {
            int next = (i + 1) % count;
            out.quadTo(xs[i], ys[i], (xs[i] + xs[next]) * 0.5f, (ys[i] + ys[next]) * 0.5f);
        }
        out.close();
    }

    /** Pre-allocated animation clock shared by full-area and AI-brand renderers. */
    static final class WaveformClock {
        float time, phase, envelope, slowEnvelope;
        WaveformClock(float initEnv) { envelope = slowEnvelope = initEnv; }
        void reset(float initEnv) { time = phase = 0f; envelope = slowEnvelope = initEnv; }
        void step(float dtSeconds, float level01, float response, boolean isProc, boolean reduceMotion,
                float procTarget, float minEnv, float maxEnv, float riseRate, float procPhaseRate, float listenPhaseBase, float listenPhaseSlope) {
            float dt = clamp((Float.isFinite(dtSeconds) && dtSeconds > 0f) ? dtSeconds : 0f, 0f, 0.05f);
            float level = isProc ? 0f : clamp(Float.isFinite(level01) ? level01 : 0f, 0f, 1f);
            float target = isProc ? procTarget : clamp(minEnv + level * 0.92f * response, minEnv - 0.02f, maxEnv);
            if (reduceMotion) { envelope = slowEnvelope = target; return; }
            envelope = expApproach(envelope, target, target > envelope ? riseRate * response : 5.4f, dt);
            slowEnvelope = expApproach(slowEnvelope, envelope, 3.2f, dt);
            time = wrapPhase(time + dt, 3600f);
            phase = wrapPhase(phase + dt * (isProc ? procPhaseRate : (listenPhaseBase + listenPhaseSlope * envelope)), TAU * 64f);
        }
    }

    static final class BrandSpec {
        final String id;
        final int gradKind, darkBase, darkProc, darkCore, lightBase, lightCore, idleDarkArgb, idleLightArgb;
        final int[] chord5, loopStops, swatchColors;
        final float[] loopPositions;
        BrandSpec(String id, int gk, int db, int dp, int dc, int lb, int lc, int idD, int idL, int[] c5, int[] ls, float[] lp, int[] sw) {
            this.id = id; gradKind = gk; darkBase = db; darkProc = dp; darkCore = dc; lightBase = lb; lightCore = lc;
            idleDarkArgb = idD; idleLightArgb = idL; chord5 = c5; loopStops = ls; loopPositions = lp; swatchColors = sw;
        }
    }

    static final BrandSpec BRAND_GEMINI = new BrandSpec(RamblerWaveformSettings.THEME_PACK_GEMINI, GRAD_GEMINI, 0x4285F4, 0x8B6CE8, 0xEEF4FF, 0x2F6FE0, 0x4C39B8, 0xFF669DF6, 0xFF4285F4,
            new int[]{0xFF4285F4, 0xFF669DF6, 0xFF8B6CE8, 0xFFC96B8C, 0xFF5EC8F8}, new int[]{0xFF4285F4, 0xFF669DF6, 0xFF8B6CE8, 0xFFC96B8C, 0xFF5EC8F8, 0xFF4285F4}, POS_6_EVEN, new int[]{0xFF4285F4, 0xFF8B6CE8, 0xFFC96B8C, 0xFF5EC8F8});
    static final BrandSpec BRAND_CLAUDE = new BrandSpec(RamblerWaveformSettings.THEME_PACK_CLAUDE, GRAD_CLAUDE, 0xD97757, 0xE5946B, 0xFDEBD6, 0xC25B3A, 0x7C2D12, 0xFFD97757, 0xFFC25B3A,
            new int[]{0xFFB85537, 0xFFD97757, 0xFFE8A07A, 0xFFFDEBD6, 0xFFD97757}, new int[]{0xFFB85537, 0xFFD97757, 0xFFFDEBD6, 0xFFE8A07A, 0xFFB85537}, POS_5_EVEN, new int[]{0xFFB85537, 0xFFD97757, 0xFFE8A07A, 0xFFFDEBD6});
    static final BrandSpec BRAND_PERPLEXITY = new BrandSpec(RamblerWaveformSettings.THEME_PACK_PERPLEXITY, GRAD_PERPLEXITY, 0x1FB8CD, 0x22D3EE, 0xE2FDFF, 0x0E7490, 0x094A59, 0xFF20D4E0, 0xFF0E7490,
            new int[]{0xFF0A4F5E, 0xFF1FB8CD, 0xFF5CEEE6, 0xFFECFEFF, 0xFF1FB8CD}, new int[]{0xFF0A4F5E, 0xFF1FB8CD, 0xFFECFEFF, 0xFF5CEEE6, 0xFF0A4F5E}, POS_5_EVEN, new int[]{0xFF0A4F5E, 0xFF1FB8CD, 0xFF5CEEE6});
    static final BrandSpec BRAND_SIRI = new BrandSpec(RamblerWaveformSettings.THEME_PACK_SIRI, GRAD_SIRI, 0x7C9BFF, 0xB47CFF, 0xFFF7F0, 0x5A6CF0, 0x6B21A8, 0xFFA855F7, 0xFF6366F1,
            new int[]{0xFF60A5FA, 0xFFA855F7, 0xFFF472B6, 0xFFFB923C, 0xFFFFF8F1}, new int[]{0xFF60A5FA, 0xFFA855F7, 0xFFF472B6, 0xFFFB923C, 0xFFFFF8F1, 0xFF60A5FA}, POS_6_EVEN, new int[]{0xFF60A5FA, 0xFFA855F7, 0xFFF472B6, 0xFFFB923C});
    private static final BrandSpec[] BRANDS = {BRAND_GEMINI, BRAND_CLAUDE, BRAND_PERPLEXITY, BRAND_SIRI};

    static BrandSpec brandSpecOrNull(String brandId) { if (brandId != null) for (BrandSpec b : BRANDS) if (b.id.equals(brandId)) return b; return null; }
    static BrandSpec brandSpecOrGemini(String brandId) { BrandSpec b = brandSpecOrNull(brandId); return b != null ? b : BRAND_GEMINI; }
    private static BrandSpec brandByGradKind(int kind) { for (BrandSpec b : BRANDS) if (b.gradKind == kind) return b; return null; }

    private static final int[][] FULL_AREA_CHORDS = {
            {0xFF1D355E, 0xFF3B6FD8, 0xFF6BA6FF, 0xFF9EC9FF, 0xFFEAF4FF}, {0xFFBFDBFE, 0xFF60A5FA, 0xFF2563EB, 0xFF1D4ED8, 0xFF1E3A8A},
            {0xFF4F6BF8, 0xFF7B85FF, 0xFFA48EFF, 0xFFD0A8FF, 0xFFF7F5FF}, {0xFF4338CA, 0xFF6366F1, 0xFF8B5CF6, 0xFFA855F7, 0xFF312E81},
            {0xFF1E3A8A, 0xFF2563EB, 0xFF4F8EF7, 0xFF7CB4FF, 0xFFDBEAFE}, {0xFF93C5FD, 0xFF3B82F6, 0xFF2563EB, 0xFF1D4ED8, 0xFF1E3A8A},
    };
    private static final int[][] FAMILY_SLOTS = {
            {0x6CA8FF, 0x5B9BFF, 0x2563EB, 0xE6F2FF, 0x1D4ED8},
            {0x9B7EFF, 0x7C83FF, 0x5B4CE6, 0xF5F3FF, 0x3730A3},
            {0x60A5FA, 0x4F8EF7, 0x1D4ED8, 0xDBEAFE, 0x1E3A8A},
    };

    static float resolveEffectiveSlotPalette(String style, String colorSpec, boolean isDark, int themeAccent,
            boolean isProcessing, float[] outBase, float[] outCore, float[] hsvScratch) {
        String effectiveBrand = RamblerWaveformSettings.resolveEffectiveBrand(style, colorSpec);
        if (effectiveBrand != null) {
            BrandSpec spec = brandSpecOrGemini(effectiveBrand);
            unpackRgb24(isDark ? (isProcessing ? spec.darkProc : spec.darkBase) : spec.lightBase, outBase);
            unpackRgb24(isDark ? spec.darkCore : spec.lightCore, outCore);
            return 1f;
        }
        int family = RamblerWaveformSettings.isHexDefault(colorSpec) ? RamblerWaveformSettings.fullAreaFamilyOf(style) : 0;
        if (family >= 1 && family <= 3) {
            int[] f = FAMILY_SLOTS[family - 1];
            unpackRgb24(isDark ? (isProcessing ? f[0] : f[1]) : f[2], outBase);
            unpackRgb24(isDark ? f[3] : f[4], outCore);
            return 1f;
        }
        return HexDotScopeRenderer.resolveSlotColors(colorSpec, isDark, themeAccent, isProcessing, outBase, outCore, hsvScratch);
    }

    static void resolveFullAreaChord5(int family, String colorSpec, boolean isDark, int baseRgb24, int coreRgb24, int[] out5, float[] hsvScratch) {
        if (RamblerWaveformSettings.isHexDefault(colorSpec)) {
            int idx = clampInt((family - 1) * 2 + (isDark ? 0 : 1), 0, FULL_AREA_CHORDS.length - 1);
            System.arraycopy(FULL_AREA_CHORDS[idx], 0, out5, 0, 5);
            return;
        }
        resolveChord5(RamblerWaveformSettings.brandIdForColor(colorSpec), isDark, baseRgb24, coreRgb24, out5, hsvScratch);
    }

    static void resolveChord5(String effectiveBrand, boolean isDark, int baseRgb24, int coreRgb24, int[] out5, float[] hsv) {
        BrandSpec spec = brandSpecOrNull(effectiveBrand);
        if (spec != null) { System.arraycopy(spec.chord5, 0, out5, 0, 5); return; }
        int baseArgb = 0xFF000000 | (baseRgb24 & 0xFFFFFF), coreArgb = 0xFF000000 | (coreRgb24 & 0xFFFFFF);
        out5[0] = shiftHarmonic(baseArgb, -22f, 1.06f, isDark ? 0.78f : 0.86f, hsv); out5[1] = baseArgb;
        out5[2] = shiftHarmonic(baseArgb, 24f, 1.08f, isDark ? 1.08f : 0.96f, hsv); out5[3] = coreArgb;
        out5[4] = shiftHarmonic(baseArgb, -12f, 0.92f, isDark ? 1.12f : 1.02f, hsv);
    }

    static int resolveGradKind(String effectiveBrand, int defaultKind) {
        BrandSpec spec = brandSpecOrNull(effectiveBrand);
        return spec != null ? spec.gradKind : (effectiveBrand == null ? GRAD_CUSTOM : defaultKind);
    }

    private static void fillHarmonic5Stops(int[] out5, int baseArgb, int coreArgb, boolean aurora, float[] hsv, boolean borderHue) {
        float d0 = aurora ? -28f : -22f, s0 = aurora ? 1.08f : 1.04f, v0 = aurora ? 1f : 0.90f, d3 = aurora ? 34f : 24f, s3 = aurora ? 1.12f : 1.06f;
        out5[0] = borderHue ? shiftBorderHue(baseArgb, d0, s0, v0, hsv) : shiftHarmonic(baseArgb, d0, s0, v0, hsv);
        out5[1] = baseArgb; out5[2] = coreArgb;
        out5[3] = borderHue ? shiftBorderHue(baseArgb, d3, s3, 1.04f, hsv) : shiftHarmonic(baseArgb, d3, s3, 1.04f, hsv);
        out5[4] = out5[0];
    }

    static final class GaussianCloudCache {
        private static final int SLOTS = 6;
        private final RadialGradient[] grads = new RadialGradient[SLOTS];
        private final int[] keys = {-1, -1, -1, -1, -1, -1}, colors4 = new int[4];
        private int nextSlot;

        void drawCloud(Canvas c, Paint paint, Matrix m, RectF rect, float cx, float cy, float rx, float ry, int rgb, float alpha01) {
            if (!Float.isFinite(cx) || !Float.isFinite(cy) || !Float.isFinite(rx) || !Float.isFinite(ry) || rx <= 1f || ry <= 1f) return;
            int a = toAlphaByte(alpha01, 1f); if (a < 2) return;
            RadialGradient grad = getOrCreate(rgb & 0xFFFFFF);
            m.reset(); m.setScale(rx, ry); m.postTranslate(cx, cy); grad.setLocalMatrix(m);
            paint.setShader(grad); paint.setAlpha(a); rect.set(cx - rx, cy - ry, cx + rx, cy + ry);
            c.drawOval(rect, paint); paint.setShader(null); paint.setAlpha(255);
        }

        private RadialGradient getOrCreate(int rgb24) {
            for (int i = 0; i < SLOTS; i++) if (keys[i] == rgb24 && grads[i] != null) return grads[i];
            colors4[0] = (0xFF << 24) | rgb24; colors4[1] = (0x85 << 24) | rgb24; colors4[2] = (0x24 << 24) | rgb24; colors4[3] = 0;
            RadialGradient created = new RadialGradient(0f, 0f, 1f, colors4, POS_4_GAUSS, Shader.TileMode.CLAMP);
            keys[nextSlot] = rgb24; grads[nextSlot] = created; nextSlot = (nextSlot + 1) % SLOTS;
            return created;
        }
    }

    static final class BrandLinearCache {
        private final int[] colors5 = new int[5];
        private final float[] hsv = new float[3];
        private LinearGradient cached;
        private int cachedKind = GRAD_NONE, keyA = -1, keyB = -1;

        LinearGradient get(String effectiveBrand, int defaultKind, int baseRgb, int coreRgb) {
            int kind = resolveGradKind(effectiveBrand, defaultKind);
            if (cached != null && cachedKind == kind && (kind != GRAD_CUSTOM || (keyA == baseRgb && keyB == coreRgb))) return cached;
            BrandSpec spec = brandByGradKind(kind);
            if (spec != null) cached = new LinearGradient(0f, 0f, 1f, 0f, spec.loopStops, spec.loopPositions, Shader.TileMode.REPEAT);
            else {
                fillHarmonic5Stops(colors5, 0xFF000000 | baseRgb, 0xFF000000 | coreRgb, false, hsv, false);
                cached = new LinearGradient(0f, 0f, 1f, 0f, colors5, POS_5_EVEN, Shader.TileMode.REPEAT);
            }
            cachedKind = kind; keyA = baseRgb; keyB = coreRgb;
            return cached;
        }
    }

    static final class BeamLinearCache {
        private final int[] colors5 = new int[5];
        private final int midAlphaHex, peakAlphaHex;
        private LinearGradient cached;
        private int keyA = -1, keyB = -1;
        BeamLinearCache(int midAlphaHex, int peakAlphaHex) { this.midAlphaHex = midAlphaHex; this.peakAlphaHex = peakAlphaHex; }

        LinearGradient get(int baseRgb, int hiRgb) {
            if (cached != null && keyA == baseRgb && keyB == hiRgb) return cached;
            colors5[0] = colors5[4] = 0; colors5[1] = colors5[3] = (midAlphaHex << 24) | (baseRgb & 0xFFFFFF);
            colors5[2] = (peakAlphaHex << 24) | (hiRgb & 0xFFFFFF);
            cached = new LinearGradient(0f, 0f, 1f, 0f, colors5, POS_5_BEAM, Shader.TileMode.CLAMP);
            keyA = baseRgb; keyB = hiRgb; return cached;
        }
    }

    static final class VertLinearCache {
        private final LinearGradient[] grads;
        private final int[] keyA, keyB, keyC, colors3 = new int[3];
        private int nextSlot;
        VertLinearCache(int slots) { grads = new LinearGradient[slots]; keyA = new int[slots]; keyB = new int[slots]; keyC = new int[slots]; }

        LinearGradient get(int c0, int c1, int c2) {
            for (int i = 0; i < grads.length; i++) if (grads[i] != null && keyA[i] == c0 && keyB[i] == c1 && keyC[i] == c2) return grads[i];
            colors3[0] = c0; colors3[1] = c1; colors3[2] = c2;
            LinearGradient created = new LinearGradient(0f, 0f, 0f, 1f, colors3, POS_3, Shader.TileMode.CLAMP);
            grads[nextSlot] = created; keyA[nextSlot] = c0; keyB[nextSlot] = c1; keyC[nextSlot] = c2; nextSlot = (nextSlot + 1) % grads.length;
            return created;
        }
    }

    static final class SymmetricLinearCache {
        private final float[] positions;
        private final float midAlphaRatio;
        private final int[] colors = new int[5];
        private LinearGradient cached;
        private int cachedBase = -1, cachedCore = -1, cachedAlpha = -1;
        SymmetricLinearCache(float[] positions, float midAlphaRatio) { this.positions = positions; this.midAlphaRatio = midAlphaRatio; }

        LinearGradient get(int baseRgb, int coreRgb, int alphaByte) {
            if (cached != null && cachedBase == baseRgb && cachedCore == coreRgb && cachedAlpha == alphaByte) return cached;
            colors[0] = colors[4] = baseRgb; colors[1] = colors[3] = (Math.round(alphaByte * midAlphaRatio) << 24) | baseRgb;
            colors[2] = (alphaByte << 24) | coreRgb;
            cached = new LinearGradient(0f, 0f, 1f, 0f, colors, positions, Shader.TileMode.CLAMP);
            cachedBase = baseRgb; cachedCore = coreRgb; cachedAlpha = alphaByte; return cached;
        }
    }

    static final class SweepGradientCache {
        private static final int[] GLIF_LOOP = {GLIF_BLUE, GLIF_RED, GLIF_YELLOW, GLIF_GREEN, GLIF_BLUE};
        private final int[] colors5 = new int[5], colors7 = new int[7];
        private final float[] hsv = new float[3];
        private SweepGradient cached;
        private int cachedKind = GRAD_NONE, keyA = -1, keyB = -1;
        private float cachedCx = Float.NaN, cachedCy = Float.NaN;
        int rebuildCount;

        SweepGradient get(int kind, int baseRgb, int coreRgb, float cx, float cy) {
            BrandSpec brand = brandByGradKind(kind);
            int kA = kind == GRAD_GLIF ? GLIF_BLUE : (brand != null ? brand.loopStops[0] : baseRgb);
            int kB = kind == GRAD_GLIF ? GLIF_GREEN : (brand != null ? brand.loopStops[2] : coreRgb);
            if (cached != null && cachedKind == kind && keyA == kA && keyB == kB && Math.abs(cx - cachedCx) < 0.05f && Math.abs(cy - cachedCy) < 0.05f) return cached;
            if (kind == GRAD_GLIF) cached = new SweepGradient(cx, cy, GLIF_LOOP, POS_5_EVEN);
            else if (brand != null) cached = new SweepGradient(cx, cy, brand.loopStops, brand.loopPositions);
            else if (kind == GRAD_PRISM) {
                int baseArgb = 0xFF000000 | baseRgb;
                colors7[0] = colors7[6] = shiftBorderHue(baseArgb, -44f, 1.12f, 1.02f, hsv); colors7[1] = shiftBorderHue(baseArgb, -16f, 1.04f, 1.04f, hsv);
                colors7[2] = 0xFF000000 | coreRgb; colors7[3] = shiftBorderHue(baseArgb, 24f, 1.10f, 1.05f, hsv);
                colors7[4] = shiftBorderHue(baseArgb, 56f, 1.14f, 1.02f, hsv); colors7[5] = shiftBorderHue(baseArgb, 18f, 1.02f, 1f, hsv);
                cached = new SweepGradient(cx, cy, colors7, POS_7_PRISM);
            } else {
                boolean aurora = kind == GRAD_AURORA;
                fillHarmonic5Stops(colors5, 0xFF000000 | baseRgb, 0xFF000000 | coreRgb, aurora, hsv, true);
                cached = new SweepGradient(cx, cy, colors5, aurora ? POS_5_AURORA : POS_5_EVEN);
            }
            cachedKind = kind; keyA = kA; keyB = kB; cachedCx = cx; cachedCy = cy; rebuildCount++; return cached;
        }

        SweepGradient getForBrandOrHarmonic(String effectiveBrand, int baseRgb, int coreRgb, float cx, float cy) {
            BrandSpec spec = brandSpecOrNull(effectiveBrand);
            return get(spec != null ? spec.gradKind : GRAD_CUSTOM, baseRgb, coreRgb, cx, cy);
        }
    }

    static final class HeaderFrame {
        final Paint glowPaint = newFillPaint();
        final Path clipPath = new Path();
        final RectF clipRect = new RectF();
        final float[] clipRadii = new float[8], baseRgb = new float[3], coreRgb = new float[3], hsvScratch = new float[3], lobeScratch = new float[3];
        Rect bounds;
        int widthPx, heightPx, baseColor, coreColor, saveCount;
        float density, widthDp, heightDp, halfW, halfH, radiusDp, leadingInsetDp, trailingInsetDp, windowFadeDp;
        float spacingNorm, glowScale, effectiveOpacity, dt, level, response, startX, endX, spanX, centerY;
        boolean clipped;

        boolean prepare(Canvas canvas, Rect bounds, float rawDensity, float cornerRadiusPx, float leadingInsetDp, float trailingInsetDp,
                float windowFadeDp, boolean isDark, int themeAccent, RamblerWaveformSettings.SettingsSnapshot settings,
                float dtSeconds, float level01, float externalOpacity, boolean isProcessing, boolean useEffectiveBrand) {
            if (canvas == null || bounds == null || settings == null) return false;
            int w = bounds.width(), h = bounds.height(); if (w <= 8 || h <= 8) return false;
            this.bounds = bounds; widthPx = w; heightPx = h;
            density = (Float.isFinite(rawDensity) && rawDensity > 0.5f) ? rawDensity : 1f;
            if (density < 1f && !useEffectiveBrand) density = 1f;
            String colorSpec = isProcessing ? settings.getProcessingColorValue() : settings.getListeningColorValue();
            float slotAlpha = useEffectiveBrand
                    ? resolveEffectiveSlotPalette(isProcessing ? settings.getProcessingStyle() : settings.getListeningStyle(),
                            colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch)
                    : HexDotScopeRenderer.resolveSlotColors(colorSpec, isDark, themeAccent, isProcessing, baseRgb, coreRgb, hsvScratch);
            effectiveOpacity = clamp(externalOpacity, 0f, 1f) * slotAlpha;
            if (effectiveOpacity <= 0.002f) return false;
            dt = clamp((Float.isFinite(dtSeconds) && dtSeconds > 0f) ? dtSeconds : 0f, 0f, 0.05f);
            level = isProcessing ? 0f : clamp(Float.isFinite(level01) ? level01 : 0f, 0f, 1f);
            response = settings.getVoiceResponse(); widthDp = w / density; heightDp = h / density; halfW = widthDp * 0.5f; halfH = heightDp * 0.5f;
            radiusDp = useEffectiveBrand ? clamp(cornerRadiusPx / density, 0f, halfH) : (cornerRadiusPx / density);
            this.leadingInsetDp = leadingInsetDp; this.trailingInsetDp = trailingInsetDp; this.windowFadeDp = windowFadeDp;
            spacingNorm = (settings.getDotSpacingDp() - RamblerWaveformSettings.MIN_DOT_SPACING_DP) / (RamblerWaveformSettings.MAX_DOT_SPACING_DP - RamblerWaveformSettings.MIN_DOT_SPACING_DP);
            glowScale = settings.getGlowIntensity();
            baseColor = HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]); coreColor = HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]);
            float sx = bounds.left + Math.max(0f, leadingInsetDp) * density, ex = bounds.right - Math.max(0f, trailingInsetDp) * density;
            if (ex <= sx + 8f) { sx = bounds.left; ex = bounds.right; }
            startX = sx; endX = ex; spanX = ex - sx; centerY = bounds.top + h * 0.5f; clipped = cornerRadiusPx > 0.5f; saveCount = 0;
            return true;
        }

        void beginClipAndHalo(Canvas canvas, float cornerRadiusPx, boolean isDark, RamblerWaveformSettings.SettingsSnapshot settings,
                float simGlow, float live, float cool, float glowMultiplier) {
            if (clipped) saveCount = HexDotScopeRenderer.clipBottomRoundedCorners(canvas, bounds, cornerRadiusPx, clipPath, clipRect, clipRadii);
            if (settings.isIosHaloGlow() && glowScale > 0.01f) {
                HexDotScopeRenderer.drawIosEdgeLobes(canvas, bounds, density, widthDp, heightDp, leadingInsetDp, trailingInsetDp,
                        isDark, simGlow, live, cool, glowScale * glowMultiplier, effectiveOpacity, baseRgb, coreRgb, lobeScratch, glowPaint);
            }
        }

        void endClip(Canvas canvas) { if (clipped) canvas.restoreToCount(saveCount); }

        float scopeWindowAtPx(float xPx, float yPx) {
            return HexDotScopeRenderer.scopeWindow((xPx - bounds.left) / density - halfW,
                    yPx == Float.MIN_VALUE ? 0f : ((yPx - bounds.top) / density - halfH),
                    halfW, halfH, radiusDp, leadingInsetDp, trailingInsetDp, windowFadeDp);
        }
    }

    static final class ContourCache {
        final Path path = new Path();
        final PathMeasure measure = new PathMeasure();
        final RectF rect = new RectF();
        private final float[] tanScratch = new float[2];
        boolean valid, isCircle, useAnalytical;
        float left = Float.NaN, top = Float.NaN, width = Float.NaN, height = Float.NaN, rawCorner = Float.NaN;
        float clampedRadius, circleRadius, cx, cy, perimeterLength;
        int rebuildCount;

        boolean ensure(RectF b, float cornerRadiusPx) {
            float l = b.left, t = b.top, w = b.width(), h = b.height();
            if (valid && Math.abs(l - left) < 0.01f && Math.abs(t - top) < 0.01f && Math.abs(w - width) < 0.01f
                    && Math.abs(h - height) < 0.01f && Math.abs(cornerRadiusPx - rawCorner) < 0.01f) return perimeterLength > 1f;
            left = l; top = t; width = w; height = h; rawCorner = cornerRadiusPx;
            rect.set(l, t, l + w, t + h); cx = l + w * 0.5f; cy = t + h * 0.5f;
            float maxR = Math.min(w, h) * 0.5f; clampedRadius = clamp(cornerRadiusPx, 0f, maxR);
            isCircle = Math.abs(w - h) <= 0.5f && cornerRadiusPx >= maxR - 0.5f; circleRadius = maxR;
            path.rewind();
            if (isCircle) path.addCircle(cx, cy, circleRadius, Path.Direction.CW);
            else path.addRoundRect(rect, clampedRadius, clampedRadius, Path.Direction.CW);
            measure.setPath(path, true);
            float measured = measure.getLength();
            if (Float.isFinite(measured) && measured > 1f) { useAnalytical = false; perimeterLength = measured; }
            else {
                useAnalytical = true;
                perimeterLength = isCircle ? TAU * maxR : (2f * Math.max(0f, w - 2f * clampedRadius) + 2f * Math.max(0f, h - 2f * clampedRadius) + TAU * clampedRadius);
            }
            valid = perimeterLength > 1f; rebuildCount++; return valid;
        }

        void drawParallel(Canvas canvas, float offPx, Paint paint, RectF scratchRect) {
            if (Math.abs(offPx) < 0.05f) canvas.drawPath(path, paint);
            else if (isCircle) canvas.drawCircle(cx, cy, Math.max(0.5f, circleRadius + offPx), paint);
            else {
                scratchRect.set(rect.left - offPx, rect.top - offPx, rect.right + offPx, rect.bottom + offPx);
                float r = Math.max(0f, clampedRadius + offPx); canvas.drawRoundRect(scratchRect, r, r, paint);
            }
        }

        void sample(float distancePx, float[] outPos, float[] outNormal) {
            float d = positiveMod(distancePx, perimeterLength);
            if (useAnalytical || !measure.getPosTan(d, outPos, tanScratch)) sampleAnalytical(d, outPos, tanScratch);
            computeOutwardNormal(outPos[0], outPos[1], tanScratch[0], tanScratch[1], cx, cy, outNormal);
        }

        void sampleAnalytical(float d, float[] p, float[] t) {
            if (isCircle) { float r = Math.max(0.5f, circleRadius); sampleArc(cx, cy, r, d / r, p, t); return; }
            float l = rect.left, tp = rect.top, re = rect.right, b = rect.bottom, rad = clampedRadius;
            float sh = Math.max(0f, width - 2f * rad), sv = Math.max(0f, height - 2f * rad), qa = (PI * 0.5f) * rad;
            if (d < sh) setLine(l + rad + d, tp, 1f, 0f, p, t);
            else if ((d -= sh) < qa && rad > 1e-4f) sampleArc(re - rad, tp + rad, rad, -PI * 0.5f + d / rad, p, t);
            else if ((d -= qa) < sv) setLine(re, tp + rad + d, 0f, 1f, p, t);
            else if ((d -= sv) < qa && rad > 1e-4f) sampleArc(re - rad, b - rad, rad, d / rad, p, t);
            else if ((d -= qa) < sh) setLine(re - rad - d, b, -1f, 0f, p, t);
            else if ((d -= sh) < qa && rad > 1e-4f) sampleArc(l + rad, b - rad, rad, PI * 0.5f + d / rad, p, t);
            else if ((d -= qa) < sv) setLine(l, b - rad - d, 0f, -1f, p, t);
            else if (rad > 1e-4f) sampleArc(l + rad, tp + rad, rad, PI + clamp(d - sv, 0f, qa) / rad, p, t);
            else setLine(l, tp, 1f, 0f, p, t);
        }

        private static void setLine(float x, float y, float tx, float ty, float[] p, float[] t) { p[0] = x; p[1] = y; t[0] = tx; t[1] = ty; }
        private static void sampleArc(float acx, float acy, float r, float angle, float[] p, float[] t) {
            float cos = (float) Math.cos(angle), sin = (float) Math.sin(angle); p[0] = acx + r * cos; p[1] = acy + r * sin; t[0] = -sin; t[1] = cos;
        }

        boolean extractWrappedSegment(float startDistPx, float lengthPx, Path outPath, float[] posScratch) {
            outPath.rewind(); if (perimeterLength <= 1f || lengthPx <= 0.5f) return false;
            float len = Math.min(lengthPx, perimeterLength), start = positiveMod(startDistPx, perimeterLength);
            if (useAnalytical) {
                int steps = clampInt((int) Math.ceil(len / 8f), 8, 32);
                for (int i = 0; i <= steps; i++) {
                    sampleAnalytical(positiveMod(start + (len * i) / steps, perimeterLength), posScratch, tanScratch);
                    if (i == 0) outPath.moveTo(posScratch[0], posScratch[1]); else outPath.lineTo(posScratch[0], posScratch[1]);
                }
                return true;
            }
            if (perimeterLength - start < 0.25f) start = 0f;
            if (start + len <= perimeterLength) return measure.getSegment(start, start + len, outPath, true);
            boolean first = measure.getSegment(start, perimeterLength, outPath, true); float rem = (start + len) - perimeterLength;
            return rem > 0.25f ? (first | measure.getSegment(0f, rem, outPath, !first)) : first;
        }

        static void computeOutwardNormal(float px, float py, float tanX, float tanY, float cx, float cy, float[] out) {
            float nx = tanY, ny = -tanX, lenSq = nx * nx + ny * ny, rx = px - cx, ry = py - cy;
            if (lenSq > 1e-10f) {
                float inv = 1f / (float) Math.sqrt(lenSq); nx *= inv; ny *= inv;
                if (nx * rx + ny * ry < 0f) { nx = -nx; ny = -ny; }
            } else {
                float rSq = rx * rx + ry * ry;
                if (rSq > 1e-10f) { float invR = 1f / (float) Math.sqrt(rSq); nx = rx * invR; ny = ry * invR; } else { nx = 0f; ny = -1f; }
            }
            out[0] = nx; out[1] = ny;
        }
    }

    static void drawRamblerMicSparkleIcon(Canvas c, float cx, float cy, float sz, float sw, int col, Paint fill, Paint stroke, RectF r, Path p) {
        drawMicWithBadge(c, cx, cy, sz, sw, col, fill, stroke, r, p, true);
    }

    static void drawMicWithBadge(Canvas c, float cx, float cy, float sz, float sw, int col, Paint fill, Paint stroke, RectF r, Path p, boolean sparkle) {
        fill.setColor(col); stroke.setColor(col); stroke.setStrokeWidth(sw);
        float mx = cx - (sparkle ? sz * 0.14f : sz * 0.12f), capW = sz * 0.44f, capH = sz * 0.86f, capTop = cy - sz * 0.68f;
        r.set(mx - capW * 0.5f, capTop, mx + capW * 0.5f, capTop + capH); c.drawRoundRect(r, capW * 0.5f, capW * 0.5f, fill);
        float cradleR = sz * 0.46f, cradleCy = capTop + capH - capW * 0.45f;
        r.set(mx - cradleR, cradleCy - cradleR, mx + cradleR, cradleCy + cradleR); c.drawArc(r, 12f, 156f, false, stroke);
        float stemTop = cradleCy + cradleR, stemBot = stemTop + sz * 0.30f;
        c.drawLine(mx, stemTop, mx, stemBot, stroke); c.drawLine(mx - sz * 0.28f, stemBot, mx + sz * 0.28f, stemBot, stroke);
        if (sparkle) {
            float sx = cx + sz * 0.56f, sy = cy - sz * 0.46f, oR = sz * 0.34f, iR = oR * 0.32f;
            p.reset(); p.moveTo(sx, sy - oR); p.lineTo(sx + iR, sy - iR); p.lineTo(sx + oR, sy); p.lineTo(sx + iR, sy + iR);
            p.lineTo(sx, sy + oR); p.lineTo(sx - iR, sy + iR); p.lineTo(sx - oR, sy); p.lineTo(sx - iR, sy - iR); p.close(); c.drawPath(p, fill);
        } else drawHexBadge(c, cx + sz * 0.54f, cy - sz * 0.46f, sz * 0.31f, stroke, p);
    }

    static void drawHexBadge(Canvas c, float cx, float cy, float r, Paint stroke, Path p) {
        p.reset();
        for (int i = 0; i < 6; i++) {
            double rad = Math.toRadians(60.0 * i - 30.0); float px = cx + (float) Math.cos(rad) * r, py = cy + (float) Math.sin(rad) * r;
            if (i == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.close(); c.drawPath(p, stroke);
    }

    static void drawBackspaceIcon(Canvas c, float cx, float cy, float sz, float sw, float halfHScale, float xRadScale, int col, Paint stroke, Path p) {
        stroke.setColor(col); stroke.setStrokeWidth(sw);
        float left = cx - sz * 0.92f, midLeft = cx - sz * 0.38f, right = cx + sz * 0.88f, top = cy - sz * halfHScale, bot = cy + sz * halfHScale;
        p.reset(); p.moveTo(midLeft, top); p.lineTo(right, top); p.lineTo(right, bot); p.lineTo(midLeft, bot); p.lineTo(left, cy); p.close(); c.drawPath(p, stroke);
        float xCx = cx + sz * 0.22f, xr = sz * xRadScale;
        c.drawLine(xCx - xr, cy - xr, xCx + xr, cy + xr, stroke); c.drawLine(xCx + xr, cy - xr, xCx - xr, cy + xr, stroke);
    }

    static void drawEnterOrSearchIcon(Canvas c, float cx, float cy, float sz, float sw, boolean isSearch, int col, Paint stroke, Path p) {
        stroke.setColor(col); stroke.setStrokeWidth(sw);
        if (isSearch) { float r = sz * 0.50f, gx = cx - sz * 0.15f, gy = cy - sz * 0.15f; c.drawCircle(gx, gy, r, stroke); c.drawLine(gx + r * 0.72f, gy + r * 0.72f, cx + sz * 0.75f, cy + sz * 0.75f, stroke); return; }
        float right = cx + sz * 0.68f, left = cx - sz * 0.68f, top = cy - sz * 0.50f, midY = cy + sz * 0.16f, head = sz * 0.34f;
        p.reset(); p.moveTo(right, top); p.lineTo(right, midY); p.lineTo(left, midY); c.drawPath(p, stroke);
        p.reset(); p.moveTo(left + head, midY - head); p.lineTo(left, midY); p.lineTo(left + head, midY + head); c.drawPath(p, stroke);
    }

    static void drawKeyboardIcon(Canvas c, float cx, float cy, float w, float h, float cr, float dotR, float sw, int col, Paint fill, Paint stroke, RectF rect) {
        stroke.setColor(col); stroke.setStrokeWidth(sw); fill.setColor(col);
        rect.set(cx - w, cy - h, cx + w, cy + h); c.drawRoundRect(rect, cr, cr, stroke);
        for (int colIdx = -2; colIdx <= 2; colIdx++) {
            float kx = cx + colIdx * (w * 0.34f); c.drawCircle(kx, cy - h * 0.34f, dotR, fill);
            if (colIdx >= -1 && colIdx <= 1) c.drawCircle(kx, cy + h * 0.04f, dotR, fill);
        }
        c.drawLine(cx - w * 0.43f, cy + h * 0.48f, cx + w * 0.43f, cy + h * 0.48f, stroke);
    }

    static void drawSettingsGearIcon(Canvas c, float cx, float cy, float sz, float sw, int col, Paint stroke) {
        stroke.setColor(col); stroke.setStrokeWidth(sw);
        float outerR = sz * 0.63f, toothIn = sz * 0.57f, toothOut = sz * 0.89f;
        c.drawCircle(cx, cy, outerR * 0.47f, stroke); c.drawCircle(cx, cy, outerR, stroke);
        for (int i = 0; i < 8; i++) { double rad = i * (Math.PI * 0.25); float cos = (float) Math.cos(rad), sin = (float) Math.sin(rad); c.drawLine(cx + cos * toothIn, cy + sin * toothIn, cx + cos * toothOut, cy + sin * toothOut, stroke); }
    }

    /** Shared zero-alloc animated custom View base for live preview strips and animated style grids. */
    static abstract class TickerView extends View {
        final float density;
        boolean attached, animating, cachedDarkMode = true, cachedAmoledMode, cachedReduceMotion;
        int cachedAccent = DEFAULT_ACCENT;
        long lastNanos;
        float demoTime;
        private final boolean continuousLoop, stopWhenReduceMotion;
        private final Runnable frameTicker = new Runnable() {
            @Override public void run() {
                if (!isEffectivelyVisible() || (continuousLoop && !animating)) { animating = false; return; }
                invalidate(); if (continuousLoop) postOnAnimation(this);
            }
        };

        TickerView(Context ctx, boolean continuousLoop, boolean stopWhenReduceMotion) {
            super(ctx); density = densityOrDefault(ctx, 2f);
            this.continuousLoop = continuousLoop; this.stopWhenReduceMotion = stopWhenReduceMotion; refreshThemeCache();
        }

        void refreshThemeCache() {
            Context ctx = getContext(); cachedDarkMode = isDarkMode(ctx);
            cachedAmoledMode = cachedDarkMode && RamblerEnhancementsSettings.readAmoledDarkKeyboardEnabled(ctx);
            cachedReduceMotion = isReduceMotion(ctx); cachedAccent = resolveThemeAccent(ctx);
        }

        final float dp(float v) { return v * density; }
        final boolean isAnimatingForTesting() { return animating; }
        final boolean isEffectivelyVisible() { return isAttachedToWindow() && getWindowVisibility() == VISIBLE && getVisibility() == VISIBLE && isShown(); }
        final float stepDemoClock(boolean advanceTime) {
            long now = SystemClock.elapsedRealtimeNanos(); float dt = stepDtSeconds(now, lastNanos, 0.05f);
            lastNanos = now; if (advanceTime) demoTime = wrapPhase(demoTime + dt, 3600f); return dt;
        }
        final void stopAnimation() { animating = false; removeCallbacks(frameTicker); }
        final void scheduleFrameIfVisible() {
            if (stopWhenReduceMotion && cachedReduceMotion) { stopAnimation(); invalidate(); return; }
            if (isEffectivelyVisible()) {
                if (!animating || !continuousLoop) {
                    animating = true; if (lastNanos == 0L) lastNanos = SystemClock.elapsedRealtimeNanos();
                    removeCallbacks(frameTicker); postOnAnimation(frameTicker);
                }
            } else stopAnimation();
        }
        private void handleVisibility(int v) { if (v != VISIBLE || !isShown()) stopAnimation(); else { lastNanos = SystemClock.elapsedRealtimeNanos(); scheduleFrameIfVisible(); } }
        @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); attached = true; refreshThemeCache(); lastNanos = SystemClock.elapsedRealtimeNanos(); scheduleFrameIfVisible(); }
        @Override protected void onConfigurationChanged(Configuration c) { super.onConfigurationChanged(c); refreshThemeCache(); invalidate(); }
        @Override protected void onDetachedFromWindow() { attached = false; stopAnimation(); super.onDetachedFromWindow(); }
        @Override protected void onWindowVisibilityChanged(int v) { super.onWindowVisibilityChanged(v); handleVisibility(v); }
        @Override protected void onVisibilityChanged(View ch, int v) { super.onVisibilityChanged(ch, v); handleVisibility(v); }
    }

    /** Shared zero-alloc dark rounded card + tile touch-hit-test grid base for style pickers. */
    static abstract class BaseStyleGridView extends TickerView {
        final Paint cardPaint = newFillPaint(), cardBorderPaint = newStrokePaint(Math.max(1f, density)),
                tileBgPaint = newFillPaint(), selectedGlowPaint = newStrokePaint(5.5f * density), selectedRingPaint = newStrokePaint(2.4f * density);
        final RectF cardRect = new RectF(), tileRect = new RectF(), innerRect = new RectF();
        final Path clipPath = new Path();
        final String[] styles;
        final int columns, rows;
        final float touchSlop, colGapPx, rowGapPx, minTilePx, labelBandPx;
        String selectedStyle, colorSpec = RamblerWaveformSettings.COLOR_HEX_DEFAULT;
        RamblerFullAreaStyleGridView.OnStyleSelectedListener listener;
        private int downTileIdx = -1;
        private float downX, downY;
        private boolean tapCancelled;

        BaseStyleGridView(Context ctx, String[] styles, int columns, float colGapDp, float rowGapDp, float minTileDp, float labelBandDp, String desc) {
            super(ctx, true, true); this.styles = styles != null ? styles.clone() : new String[0];
            this.columns = Math.max(1, columns); this.rows = Math.max(1, (this.styles.length + this.columns - 1) / this.columns);
            touchSlop = ViewConfiguration.get(ctx).getScaledTouchSlop();
            colGapPx = dp(colGapDp); rowGapPx = dp(rowGapDp); minTilePx = dp(minTileDp); labelBandPx = dp(labelBandDp);
            setClickable(true); setFocusable(true); setContentDescription(desc);
        }

        public final void setOnStyleSelectedListener(RamblerFullAreaStyleGridView.OnStyleSelectedListener l) { listener = l; }
        final String getSelectedStyle() { return selectedStyle; }
        final float computeTileSize(float w, float h) {
            float pad = dp(12f), byW = (w - pad * 2f - colGapPx * (columns - 1)) / columns;
            return (labelBandPx > 0f || h <= 0f) ? Math.max(minTilePx, byW) : Math.max(8f, Math.min(byW, (h - pad * 2f - rowGapPx * (rows - 1)) / rows));
        }
        final float gridStartX(float w, float ts) { return (w - (columns * ts + (columns - 1) * colGapPx)) * 0.5f; }
        final float gridStartY(float h, float ts) { return (h - (rows * (ts + labelBandPx) + (rows - 1) * rowGapPx)) * 0.5f; }
        @Override protected void onMeasure(int wSpec, int hSpec) {
            int w = resolveSize(Math.round(dp(340f)), wSpec); float ts = computeTileSize(w, 0f);
            setMeasuredDimension(w, resolveSize(Math.round(dp(labelBandPx > 0f ? 22f : 24f) + rows * (ts + labelBandPx) + (rows - 1) * rowGapPx), hSpec));
        }
        final int hitTestTileIndex(float x, float y) {
            int w = getWidth(), h = getHeight(); if (w <= 16 || h <= 16 || styles.length == 0) return -1;
            float ts = computeTileSize(w, h), sx = gridStartX(w, ts), sy = gridStartY(h, ts), rp = ts + labelBandPx, slop = dp(3f);
            for (int i = 0; i < styles.length; i++) {
                float l = sx + (i % columns) * (ts + colGapPx), t = sy + (i / columns) * (rp + rowGapPx);
                if (x >= l - slop && x <= l + ts + slop && y >= t - slop && y <= t + rp + slop) return i;
            }
            return -1;
        }
        @Override public boolean onTouchEvent(MotionEvent ev) {
            if (!isEnabled()) return false;
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> { downTileIdx = hitTestTileIndex(ev.getX(), ev.getY()); downX = ev.getX(); downY = ev.getY(); tapCancelled = downTileIdx < 0; return downTileIdx >= 0 || super.onTouchEvent(ev); }
                case MotionEvent.ACTION_MOVE -> { if (!tapCancelled && (ev.getX() - downX) * (ev.getX() - downX) + (ev.getY() - downY) * (ev.getY() - downY) > touchSlop * touchSlop) tapCancelled = true; return !tapCancelled; }
                case MotionEvent.ACTION_UP -> {
                    if (!tapCancelled && downTileIdx >= 0 && hitTestTileIndex(ev.getX(), ev.getY()) == downTileIdx && downTileIdx < styles.length) {
                        selectedStyle = styles[downTileIdx]; invalidate(); performClick();
                        if (listener != null) listener.onStyleSelected(styles[downTileIdx]);
                    }
                    downTileIdx = -1; tapCancelled = false; return true;
                }
                case MotionEvent.ACTION_CANCEL -> { downTileIdx = -1; tapCancelled = false; return true; }
                default -> { return super.onTouchEvent(ev); }
            }
        }
        @Override public boolean performClick() { return super.performClick(); }
        final void drawGridFrame(Canvas canvas, int w, int h) {
            float ci = dp(1f), ts = computeTileSize(w, h), sx = gridStartX(w, ts), sy = gridStartY(h, ts), rp = ts + labelBandPx, tc = ts * 0.24f;
            cardRect.set(ci, ci, w - ci, h - ci); drawCard(canvas, cardRect, dp(20f), cardPaint, 0xFF1D1E22, cardBorderPaint, 0x28FFFFFF);
            onBeforeTilesDrawn(canvas, sx, sy, ts); selectedRingPaint.setColor(0xFF3B82F6); selectedGlowPaint.setColor(0x403B82F6); tileBgPaint.setColor(0xFF282A30);
            for (int i = 0; i < styles.length; i++) {
                float l = sx + (i % columns) * (ts + colGapPx), t = sy + (i / columns) * (rp + rowGapPx);
                tileRect.set(l, t, l + ts, t + ts); canvas.drawRoundRect(tileRect, tc, tc, tileBgPaint);
                String style = styles[i]; float inset = tileInsetPx(style, ts);
                innerRect.set(tileRect.left + inset, tileRect.top + inset, tileRect.right - inset, tileRect.bottom - inset);
                int save = canvas.save(); clipPath.rewind(); clipPath.addRoundRect(tileRect, tc, tc, Path.Direction.CW); canvas.clipPath(clipPath);
                try { drawTileContent(canvas, i, style); } finally { canvas.restoreToCount(save); }
                boolean selected = style.equals(selectedStyle);
                if (selected) { canvas.drawRoundRect(tileRect, tc, tc, selectedGlowPaint); canvas.drawRoundRect(tileRect, tc, tc, selectedRingPaint); }
                onAfterTileDrawn(canvas, i, style, selected);
            }
        }
        void onBeforeTilesDrawn(Canvas c, float sx, float sy, float ts) {}
        float tileInsetPx(String style, float tileSize) { return tileSize * 0.08f; }
        abstract void drawTileContent(Canvas c, int idx, String style);
        void onAfterTileDrawn(Canvas c, int idx, String style, boolean selected) {}
    }
}
