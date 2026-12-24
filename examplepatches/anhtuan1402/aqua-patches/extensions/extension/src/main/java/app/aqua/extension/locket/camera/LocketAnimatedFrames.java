package app.aqua.extension.locket.camera;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

/**
 * Five smooth 4-second looping animated camera themes ("Khung động"):
 * - Trăng Opal (iridescent crescent moon + stardust & shooting star)
 * - Sakura (cherry blossom pink gradient + drifting sakura petals)
 * - Volt (electric cyan-violet plasma sweep + sparks & HUD corners)
 * - An Nhiên (warm sage-gold botanical border + glowing fireflies)
 * - Thủy Triều (ocean teal-aqua shimmer + water ripples & bubbles)
 *
 * Renders live on the viewfinder via AnimatedFrameView and composites identically
 * onto captured photos with optional custom signature text.
 */
@SuppressWarnings("unused")
public final class LocketAnimatedFrames {

    public static final String NONE_ID = "none";
    private static final long LOOP_DURATION_MS = 4000L;

    public static final class Theme {
        public final String id;
        public final String label;
        public final int primaryColor;
        public final int secondaryColor;
        public final int accentColor;
        public final String badgeText;

        Theme(String id, String label, int primaryColor, int secondaryColor, int accentColor, String badgeText) {
            this.id = id;
            this.label = label;
            this.primaryColor = primaryColor;
            this.secondaryColor = secondaryColor;
            this.accentColor = accentColor;
            this.badgeText = badgeText;
        }
    }

    public static final Theme[] THEMES = {
        new Theme("anim_opal", "Trăng Opal", 0xFFE6D5FF, 0xFFFFD8A8, 0xFF9EE8FF, "☾ OPAL"),
        new Theme("anim_sakura", "Sakura", 0xFFFFB7D5, 0xFFFFE4F0, 0xFFFF6EA6, "✿ SAKURA"),
        new Theme("anim_volt", "Volt", 0xFF00F0FF, 0xFF8B5CF6, 0xFFC4FF3D, "⚡ VOLT"),
        new Theme("anim_annhien", "An Nhiên", 0xFF9ED5A2, 0xFFFFE8A3, 0xFF4F8A64, "❀ AN NHIÊN"),
        new Theme("anim_thuytrieu", "Thủy Triều", 0xFF38BDF8, 0xFF2DD4BF, 0xFFE0F2FE, "〰 THỦY TRIỀU"),
    };

    private LocketAnimatedFrames() { }

    public static boolean isActive(String id) {
        return findById(id) != null;
    }

    public static Theme findById(String id) {
        if (id == null || id.isEmpty() || NONE_ID.equals(id)) return null;
        for (Theme t : THEMES) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }

    public static String labelFor(String id) {
        Theme t = findById(id);
        return t != null ? t.label : "Tắt";
    }

    public static float currentPhase01() {
        return (SystemClock.uptimeMillis() % LOOP_DURATION_MS) / (float) LOOP_DURATION_MS;
    }

    /**
     * Composites the active animated theme and optional signature onto a captured photo.
     */
    public static Bitmap compositeOnBitmap(Bitmap photo, String themeId, String signature) {
        if (photo == null || photo.isRecycled() || !isActive(themeId)) {
            return photo;
        }
        try {
            int w = photo.getWidth();
            int h = photo.getHeight();
            if (w <= 0 || h <= 0) return photo;
            Bitmap out;
            if (photo.isMutable() && photo.getConfig() == Bitmap.Config.ARGB_8888) {
                out = photo;
            } else {
                out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                new Canvas(out).drawBitmap(photo, 0f, 0f, null);
            }
            Canvas canvas = new Canvas(out);
            drawFrame(canvas, w, h, themeId, currentPhase01(), signature);
            return out;
        } catch (Throwable ignored) {
            return photo;
        }
    }

    public static View createThumbView(Context ctx, Theme theme, boolean selected) {
        return new ThemeThumbView(ctx, theme, selected);
    }

    public static void drawFrame(
        Canvas canvas,
        int w,
        int h,
        String themeId,
        float phase01,
        String signature
    ) {
        Theme theme = findById(themeId);
        if (theme == null || w <= 0 || h <= 0) return;

        float minDim = Math.min(w, h);
        float borderW = Math.max(4f, minDim * 0.022f);
        float cornerR = minDim * 0.135f;
        float inset = borderW * 0.55f;
        RectF outerRect = new RectF(inset, inset, w - inset, h - inset);

        // 1. Animated rotating sweep gradient glowing border
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(borderW);
        int[] sweepColors = {
            theme.primaryColor,
            theme.secondaryColor,
            theme.accentColor,
            theme.primaryColor
        };
        SweepGradient sweep = new SweepGradient(w * 0.5f, h * 0.5f, sweepColors, null);
        Matrix rot = new Matrix();
        rot.setRotate(phase01 * 360f, w * 0.5f, h * 0.5f);
        sweep.setLocalMatrix(rot);
        borderPaint.setShader(sweep);
        canvas.drawRoundRect(outerRect, cornerR, cornerR, borderPaint);

        // Soft inner hairline
        Paint innerLine = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerLine.setStyle(Paint.Style.STROKE);
        innerLine.setStrokeWidth(Math.max(1.5f, minDim * 0.003f));
        innerLine.setColor(0x66FFFFFF);
        float innerInset = borderW * 1.15f;
        canvas.drawRoundRect(
            new RectF(innerInset, innerInset, w - innerInset, h - innerInset),
            Math.max(4f, cornerR - borderW * 0.6f),
            Math.max(4f, cornerR - borderW * 0.6f),
            innerLine
        );

        // 2. Theme-specific animated motion elements
        if ("anim_opal".equals(themeId)) {
            drawOpalDecor(canvas, w, h, minDim, phase01);
        } else if ("anim_sakura".equals(themeId)) {
            drawSakuraDecor(canvas, w, h, minDim, phase01);
        } else if ("anim_volt".equals(themeId)) {
            drawVoltDecor(canvas, w, h, minDim, phase01);
        } else if ("anim_annhien".equals(themeId)) {
            drawAnNhienDecor(canvas, w, h, minDim, phase01);
        } else if ("anim_thuytrieu".equals(themeId)) {
            drawThuyTrieuDecor(canvas, w, h, minDim, phase01);
        }

        // 3. Optional configurable signature badge at bottom center (compact so HUD stays clear)
        if (signature != null && !signature.trim().isEmpty() && minDim >= 240f) {
            drawSignaturePill(canvas, w, h, minDim, signature.trim(), theme);
        }
    }

    private static void drawOpalDecor(Canvas canvas, int w, int h, float minDim, float p) {
        // Soft opal corner glow
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setShader(new RadialGradient(
            w * 0.16f, h * 0.14f, minDim * 0.24f,
            0x44E6D5FF, 0x00E6D5FF, Shader.TileMode.CLAMP));
        canvas.drawCircle(w * 0.16f, h * 0.14f, minDim * 0.24f, glow);

        // Twinkling 4-point opal stars
        float[][] stars = {
            {0.12f, 0.22f, 0.018f, 0.0f},
            {0.88f, 0.18f, 0.022f, 0.25f},
            {0.84f, 0.80f, 0.016f, 0.50f},
            {0.15f, 0.78f, 0.020f, 0.75f},
            {0.76f, 0.12f, 0.014f, 0.40f},
        };
        for (float[] s : stars) {
            float pulse = 0.55f + 0.45f * (float) Math.sin((p + s[3]) * Math.PI * 2.0);
            int alpha = Math.round(130 + 125 * pulse);
            drawSparkStar(canvas, w * s[0], h * s[1], minDim * s[2] * (0.75f + 0.35f * pulse),
                Color.argb(alpha, 255, 245, 220));
        }

        // Shooting star gliding across upper edge
        float sx = w * (0.15f + 0.70f * p);
        float sy = h * (0.08f + 0.06f * (float) Math.sin(p * Math.PI * 2.0));
        float tail = minDim * 0.12f;
        Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
        trail.setStrokeWidth(Math.max(2f, minDim * 0.005f));
        trail.setStrokeCap(Paint.Cap.ROUND);
        trail.setShader(new LinearGradient(sx - tail, sy - tail * 0.18f, sx, sy,
            0x00FFFFFF, 0xEEFFF5D6, Shader.TileMode.CLAMP));
        canvas.drawLine(sx - tail, sy - tail * 0.18f, sx, sy, trail);
        drawSparkStar(canvas, sx, sy, minDim * 0.016f, 0xFFFFFFFF);
    }

    private static void drawSakuraDecor(Canvas canvas, int w, int h, float minDim, float p) {
        // Drifting cherry blossom petals around edges
        Paint petal = new Paint(Paint.ANTI_ALIAS_FLAG);
        float[][] seeds = {
            {0.14f, 0.10f, 0.0f},
            {0.86f, 0.08f, 0.22f},
            {0.90f, 0.42f, 0.48f},
            {0.10f, 0.54f, 0.65f},
            {0.24f, 0.86f, 0.80f},
            {0.78f, 0.84f, 0.35f},
        };
        float r = minDim * 0.018f;
        for (int i = 0; i < seeds.length; i++) {
            float t = (p + seeds[i][2]) % 1.0f;
            float cx = w * seeds[i][0] + (float) Math.sin(t * Math.PI * 2.0) * minDim * 0.03f;
            float cy = h * ((seeds[i][1] + t * 0.18f) % 0.94f);
            int save = canvas.save();
            canvas.translate(cx, cy);
            canvas.rotate(t * 360f + i * 45f);
            petal.setColor(i % 2 == 0 ? 0xDDFFB7D5 : 0xDDFFE0EE);
            canvas.drawOval(new RectF(-r, -r * 0.55f, r, r * 0.55f), petal);
            petal.setColor(0xAAFF6EA6);
            canvas.drawCircle(-r * 0.35f, 0f, r * 0.22f, petal);
            canvas.restoreToCount(save);
        }

        // Top-right & bottom-left subtle sakura blossom icon
        drawBlossom(canvas, w * 0.88f, h * 0.12f, minDim * 0.028f, p * 45f);
        drawBlossom(canvas, w * 0.12f, h * 0.88f, minDim * 0.024f, -p * 45f);
    }

    private static void drawVoltDecor(Canvas canvas, int w, int h, float minDim, float p) {
        // Glowing HUD corner brackets
        Paint bracket = new Paint(Paint.ANTI_ALIAS_FLAG);
        bracket.setStyle(Paint.Style.STROKE);
        bracket.setStrokeWidth(Math.max(2.5f, minDim * 0.008f));
        bracket.setStrokeCap(Paint.Cap.SQUARE);
        float pulse = 0.65f + 0.35f * (float) Math.sin(p * Math.PI * 4.0);
        bracket.setColor(Color.argb(Math.round(170 + 85 * pulse), 0, 240, 255));

        float m = minDim * 0.055f;
        float len = minDim * 0.07f;
        // Top-left
        canvas.drawLine(m, m + len, m, m, bracket);
        canvas.drawLine(m, m, m + len, m, bracket);
        // Top-right
        canvas.drawLine(w - m - len, m, w - m, m, bracket);
        canvas.drawLine(w - m, m, w - m, m + len, bracket);
        // Bottom-left
        canvas.drawLine(m, h - m - len, m, h - m, bracket);
        canvas.drawLine(m, h - m, m + len, h - m, bracket);
        // Bottom-right
        canvas.drawLine(w - m - len, h - m, w - m, h - m, bracket);
        canvas.drawLine(w - m, h - m - len, w - m, h - m, bracket);

        // Moving electric pulse dot along top edge
        float ex = w * (0.12f + 0.76f * p);
        Paint spark = new Paint(Paint.ANTI_ALIAS_FLAG);
        spark.setColor(0xFFC4FF3D);
        canvas.drawCircle(ex, m * 0.55f, minDim * 0.009f, spark);
        drawSparkStar(canvas, w - ex, h - m * 0.55f, minDim * 0.015f, 0xFF00F0FF);
    }

    private static void drawAnNhienDecor(Canvas canvas, int w, int h, float minDim, float p) {
        // Warm floating fireflies around frame edges
        float[][] flies = {
            {0.11f, 0.25f, 0.0f},
            {0.89f, 0.32f, 0.20f},
            {0.14f, 0.72f, 0.45f},
            {0.86f, 0.76f, 0.70f},
            {0.50f, 0.09f, 0.85f},
        };
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint core = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (float[] f : flies) {
            float angle = (float) ((p + f[2]) * Math.PI * 2.0);
            float cx = w * f[0] + (float) Math.cos(angle) * minDim * 0.018f;
            float cy = h * f[1] + (float) Math.sin(angle * 2f) * minDim * 0.014f;
            float blink = 0.45f + 0.55f * (float) Math.sin(angle);
            float r = minDim * 0.026f;
            glow.setShader(new RadialGradient(cx, cy, r,
                Color.argb(Math.round(145 * blink), 255, 236, 150),
                0x00FFEC96, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, r, glow);
            core.setColor(Color.argb(Math.round(230 * blink), 255, 250, 210));
            canvas.drawCircle(cx, cy, minDim * 0.006f, core);
        }

        // Botanical corner leaf accent
        Paint leaf = new Paint(Paint.ANTI_ALIAS_FLAG);
        leaf.setColor(0xAA9ED5A2);
        int save = canvas.save();
        canvas.translate(w * 0.12f, h * 0.12f);
        canvas.rotate(-35f + 6f * (float) Math.sin(p * Math.PI * 2.0));
        canvas.drawOval(new RectF(-minDim * 0.024f, -minDim * 0.010f, minDim * 0.024f, minDim * 0.010f), leaf);
        canvas.restoreToCount(save);
    }

    private static void drawThuyTrieuDecor(Canvas canvas, int w, int h, float minDim, float p) {
        // Gentle animated ocean wave shimmer near bottom edge
        Paint wave = new Paint(Paint.ANTI_ALIAS_FLAG);
        wave.setStyle(Paint.Style.STROKE);
        wave.setStrokeWidth(Math.max(2f, minDim * 0.006f));
        wave.setColor(0xAA7DD3FC);

        Path path = new Path();
        float baseY = h * 0.91f;
        float amp = minDim * 0.010f;
        float startX = w * 0.14f;
        float endX = w * 0.86f;
        for (int i = 0; i <= 28; i++) {
            float frac = i / 28f;
            float x = startX + (endX - startX) * frac;
            float y = baseY + (float) Math.sin((frac * 3.0 + p * 2.0) * Math.PI) * amp;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        canvas.drawPath(path, wave);

        // Rising pearlescent ocean bubbles along sides
        Paint bubble = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubble.setStyle(Paint.Style.STROKE);
        bubble.setStrokeWidth(Math.max(1.5f, minDim * 0.004f));
        float[][] seeds = {{0.10f, 0.0f}, {0.14f, 0.45f}, {0.90f, 0.20f}, {0.86f, 0.70f}};
        for (float[] s : seeds) {
            float t = (p + s[1]) % 1.0f;
            float bx = w * s[0] + (float) Math.sin(t * Math.PI * 2.0) * minDim * 0.012f;
            float by = h * (0.86f - t * 0.65f);
            float br = minDim * (0.009f + 0.006f * (1f - t));
            bubble.setColor(Color.argb(Math.round(180 * (1f - Math.abs(t - 0.5f) * 1.4f)), 224, 242, 254));
            canvas.drawCircle(bx, by, br, bubble);
        }
    }

    private static void drawSignaturePill(
        Canvas canvas,
        int w,
        int h,
        float minDim,
        String signature,
        Theme theme
    ) {
        String text = "✦ " + signature;
        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setTextSize(minDim * 0.032f);
        tp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        tp.setColor(0xFFFDFDFF);
        tp.setTextAlign(Paint.Align.CENTER);

        float textW = tp.measureText(text);
        float padX = minDim * 0.035f;
        float pillH = minDim * 0.064f;
        float pillW = Math.min(w * 0.62f, textW + padX * 2f);
        float cy = h * 0.905f;
        RectF pill = new RectF(w * 0.5f - pillW * 0.5f, cy - pillH * 0.5f,
            w * 0.5f + pillW * 0.5f, cy + pillH * 0.5f);

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(0x8812121A);
        canvas.drawRoundRect(pill, pillH * 0.5f, pillH * 0.5f, bg);

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(1.5f, minDim * 0.003f));
        stroke.setColor(theme.primaryColor);
        canvas.drawRoundRect(pill, pillH * 0.5f, pillH * 0.5f, stroke);

        Paint.FontMetrics fm = tp.getFontMetrics();
        float baseline = cy - (fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(text, w * 0.5f, baseline, tp);
    }

    private static void drawSparkStar(Canvas canvas, float cx, float cy, float r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        Path star = new Path();
        float inner = r * 0.25f;
        star.moveTo(cx, cy - r);
        star.lineTo(cx + inner, cy - inner);
        star.lineTo(cx + r, cy);
        star.lineTo(cx + inner, cy + inner);
        star.lineTo(cx, cy + r);
        star.lineTo(cx - inner, cy + inner);
        star.lineTo(cx - r, cy);
        star.lineTo(cx - inner, cy - inner);
        star.close();
        canvas.drawPath(star, p);
    }

    private static void drawBlossom(Canvas canvas, float cx, float cy, float r, float rotDeg) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        int save = canvas.save();
        canvas.translate(cx, cy);
        canvas.rotate(rotDeg);
        p.setColor(0xDDFFD6E8);
        for (int i = 0; i < 5; i++) {
            canvas.rotate(72f);
            canvas.drawOval(new RectF(-r * 0.34f, -r, r * 0.34f, -r * 0.15f), p);
        }
        p.setColor(0xFFFFD166);
        canvas.drawCircle(0f, 0f, r * 0.24f, p);
        canvas.restoreToCount(save);
    }

    /**
     * Live viewfinder overlay View animating smoothly at ~30fps when visible and auto-pausing
     * whenever hidden or detached to keep battery impact negligible.
     */
    public static final class AnimatedFrameView extends View {
        private String themeId = NONE_ID;
        private String signature = "";
        private boolean running;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!running || !isAttachedToWindow() || getVisibility() != VISIBLE
                        || !isActive(themeId)) {
                    running = false;
                    return;
                }
                invalidate();
                postOnAnimationDelayed(this, 33L);
            }
        };

        public AnimatedFrameView(Context ctx) {
            super(ctx);
            setClickable(false);
            setFocusable(false);
        }

        public void setThemeAndSignature(String themeId, String signature) {
            this.themeId = themeId == null ? NONE_ID : themeId;
            this.signature = signature == null ? "" : signature;
            if (isActive(this.themeId) && getVisibility() == VISIBLE && isAttachedToWindow()) {
                startAnim();
            } else {
                stopAnim();
            }
            invalidate();
        }

        private void startAnim() {
            if (!running) {
                running = true;
                postOnAnimation(tick);
            }
        }

        private void stopAnim() {
            running = false;
            removeCallbacks(tick);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (getVisibility() == VISIBLE && isActive(themeId)) {
                startAnim();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            stopAnim();
            super.onDetachedFromWindow();
        }

        @Override
        public void setVisibility(int visibility) {
            super.setVisibility(visibility);
            if (visibility == VISIBLE && isAttachedToWindow() && isActive(themeId)) {
                startAnim();
            } else {
                stopAnim();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (!isActive(themeId)) return;
            drawFrame(canvas, getWidth(), getHeight(), themeId, currentPhase01(), signature);
        }
    }

    private static final class ThemeThumbView extends View {
        private final Theme theme;
        private final boolean selected;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        ThemeThumbView(Context ctx, Theme theme, boolean selected) {
            super(ctx);
            this.theme = theme;
            this.selected = selected;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float rad = Math.min(w, h) * 0.20f;
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setColor(0xFF1A1A22);
            canvas.drawRoundRect(new RectF(1, 1, w - 1, h - 1), rad, rad, bgPaint);

            drawFrame(canvas, w, h, theme.id, 0.22f, null);

            if (selected) {
                bgPaint.setStyle(Paint.Style.STROKE);
                bgPaint.setStrokeWidth(4f);
                bgPaint.setColor(0xFFFFB000);
                canvas.drawRoundRect(new RectF(2, 2, w - 2, h - 2), rad, rad, bgPaint);
            }
        }
    }
}
