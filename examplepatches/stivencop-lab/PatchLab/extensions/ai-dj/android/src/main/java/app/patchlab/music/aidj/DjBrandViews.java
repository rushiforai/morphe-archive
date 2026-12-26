package app.patchlab.music.aidj;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/**
 * Custom native Canvas studio branding, palette tokens, and crisp vector icons for PatchLab AI DJ
 * matching the refined Slate + Mint redesign (#0B1116 / #131B22 / #1C2731 / #10D9A0).
 */
final class DjBrandViews {

    // Redesign Slate + Mint Palette
    static final int SURFACE_BASE = 0xFF0B1116;
    static final int SURFACE_CARD = 0xFF131B22;
    static final int SURFACE_CONTROL = 0xFF1C2731;
    static final int SURFACE_HOVER = 0xFF23313D;
    static final int BORDER_SUBTLE = 0x16FFFFFF;
    static final int DIVIDER_SUBTLE = 0x10FFFFFF;
    static final int MINT = 0xFF10D9A0;
    static final int MINT_DARK = 0xFF0BAE80;
    static final int MINT_SOFT = 0x2410D9A0;
    static final int MINT_BORDER = 0x6610D9A0;
    static final int DANGER = 0xFFF87171;
    static final int TEXT_PRIMARY = 0xFFF1F5F9;
    static final int TEXT_SLATE = 0xFF94A3B8;
    static final int TEXT_MUTED = 0xFF64748B;

    // Backward-compatible aliases
    static final int OBSIDIAN_BG = SURFACE_BASE;
    static final int BORDER_DARK = 0xFF22303C;
    static final int TEXT_LIGHT = TEXT_PRIMARY;
    static final int TURQUOISE = MINT;
    static final int TURQUOISE_DEEP = MINT_DARK;
    static final int AMBER_PAUSED = 0xFFCBD5E1;

    private DjBrandViews() {}

    /**
     * Clean 3-bar animated equalizer matching the HTML redesign:
     * - MODE_PAUSED (0): flat idle bars
     * - MODE_LIVE (1): gentle ambient breathing
     * - MODE_SPEAKING (2): energetic live speaking pulse
     */
    static final class DjEqualizerBarsView extends View {
        static final int MODE_PAUSED = 0;
        static final int MODE_LIVE = 1;
        static final int MODE_SPEAKING = 2;

        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private int mode = MODE_PAUSED;
        private int barColor = MINT;
        private float phase = 0f;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (mode == MODE_PAUSED || !isAttachedToWindow()) return;
                phase += (mode == MODE_SPEAKING ? 0.42f : 0.14f);
                if (phase > 628f) phase = 0f;
                invalidate();
                postDelayed(this, mode == MODE_SPEAKING ? 55L : 95L);
            }
        };

        DjEqualizerBarsView(Context ctx) {
            super(ctx);
            barPaint.setStyle(Paint.Style.FILL);
        }

        void setBarColor(int color) {
            if (this.barColor != color) {
                this.barColor = color;
                invalidate();
            }
        }

        void setMode(int newMode) {
            if (this.mode == newMode) return;
            this.mode = newMode;
            removeCallbacks(tick);
            if (newMode != MODE_PAUSED && isAttachedToWindow()) {
                post(tick);
            } else {
                invalidate();
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (mode != MODE_PAUSED) {
                removeCallbacks(tick);
                post(tick);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(tick);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float gap = Math.max(1.5f, w * 0.16f);
            float bw = Math.max(2f, (w - 2f * gap) / 3f);
            float totalW = 3f * bw + 2f * gap;
            float startX = (w - totalW) * 0.5f;

            float[] ratios;
            if (mode == MODE_SPEAKING) {
                ratios = new float[] {
                        0.28f + 0.72f * (0.5f + 0.5f * (float) Math.sin(phase)),
                        0.32f + 0.68f * (0.5f + 0.5f * (float) Math.sin(phase * 1.22f + 1.5f)),
                        0.26f + 0.72f * (0.5f + 0.5f * (float) Math.sin(phase * 0.92f + 3.1f))
                };
            } else if (mode == MODE_LIVE) {
                ratios = new float[] {
                        0.36f + 0.38f * (0.5f + 0.5f * (float) Math.sin(phase)),
                        0.42f + 0.40f * (0.5f + 0.5f * (float) Math.sin(phase + 1.6f)),
                        0.34f + 0.36f * (0.5f + 0.5f * (float) Math.sin(phase + 3.2f))
                };
            } else {
                ratios = new float[] { 0.32f, 0.36f, 0.30f };
            }

            barPaint.setColor(barColor);
            for (int i = 0; i < 3; i++) {
                float bh = Math.max(bw, h * ratios[i]);
                float x = startX + i * (bw + gap);
                barRect.set(x, h - bh, x + bw, h);
                canvas.drawRoundRect(barRect, bw * 0.5f, bw * 0.5f, barPaint);
            }
        }
    }

    /**
     * Crisp vector Canvas icons (Heroicons style, zero external drawable resources needed).
     */
    enum IconType {
        SETTINGS, CLOSE, MIC, SLIDERS, SPARKLES, BOLT, CLOUD, MOON, FLAME, MAP,
        TARGET, CLOCK, STOP, INFO, COPY, EXTERNAL, CHEVRON_DOWN
    }

    static final class DjIconView extends View {
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF rf = new RectF();
        private IconType type;
        private int tintColor;

        DjIconView(Context ctx, IconType type, int tintColor) {
            super(ctx);
            this.type = type;
            this.tintColor = tintColor;
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            fill.setStyle(Paint.Style.FILL);
        }

        void setIconType(IconType newType) {
            if (newType != null && this.type != newType) {
                this.type = newType;
                invalidate();
            }
        }

        void setTintColor(int color) {
            if (this.tintColor != color) {
                this.tintColor = color;
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float s = Math.min(w, h);
            float ox = (w - s) * 0.5f;
            float oy = (h - s) * 0.5f;
            stroke.setColor(tintColor);
            fill.setColor(tintColor);
            stroke.setStrokeWidth(Math.max(1.5f, s * 0.095f));
            path.reset();

            switch (type) {
                case CLOSE: {
                    float m = s * 0.24f;
                    canvas.drawLine(ox + m, oy + m, ox + s - m, oy + s - m, stroke);
                    canvas.drawLine(ox + s - m, oy + m, ox + m, oy + s - m, stroke);
                    break;
                }
                case CHEVRON_DOWN: {
                    path.moveTo(ox + s * 0.24f, oy + s * 0.38f);
                    path.lineTo(ox + s * 0.50f, oy + s * 0.64f);
                    path.lineTo(ox + s * 0.76f, oy + s * 0.38f);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case SETTINGS: {
                    float cx = ox + s * 0.5f, cy = oy + s * 0.5f;
                    canvas.drawCircle(cx, cy, s * 0.16f, stroke);
                    canvas.drawCircle(cx, cy, s * 0.32f, stroke);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4.0;
                        float x1 = cx + (float) Math.cos(a) * s * 0.32f;
                        float y1 = cy + (float) Math.sin(a) * s * 0.32f;
                        float x2 = cx + (float) Math.cos(a) * s * 0.43f;
                        float y2 = cy + (float) Math.sin(a) * s * 0.43f;
                        canvas.drawLine(x1, y1, x2, y2, stroke);
                    }
                    break;
                }
                case MIC: {
                    rf.set(ox + s * 0.36f, oy + s * 0.14f, ox + s * 0.64f, oy + s * 0.56f);
                    canvas.drawRoundRect(rf, s * 0.14f, s * 0.14f, stroke);
                    rf.set(ox + s * 0.22f, oy + s * 0.32f, ox + s * 0.78f, oy + s * 0.72f);
                    canvas.drawArc(rf, 0f, 180f, false, stroke);
                    canvas.drawLine(ox + s * 0.5f, oy + s * 0.72f, ox + s * 0.5f, oy + s * 0.88f, stroke);
                    canvas.drawLine(ox + s * 0.34f, oy + s * 0.88f, ox + s * 0.66f, oy + s * 0.88f, stroke);
                    break;
                }
                case SLIDERS: {
                    float[] xs = { 0.25f, 0.50f, 0.75f };
                    float[] ks = { 0.62f, 0.34f, 0.56f };
                    for (int i = 0; i < 3; i++) {
                        float x = ox + s * xs[i];
                        float ky = oy + s * ks[i];
                        canvas.drawLine(x, oy + s * 0.16f, x, ky - s * 0.10f, stroke);
                        canvas.drawLine(x, ky + s * 0.10f, x, oy + s * 0.84f, stroke);
                        canvas.drawCircle(x, ky, s * 0.085f, stroke);
                    }
                    break;
                }
                case SPARKLES: {
                    float cx = ox + s * 0.54f, cy = oy + s * 0.50f, r = s * 0.30f;
                    path.moveTo(cx, cy - r);
                    path.quadTo(cx, cy, cx + r, cy);
                    path.quadTo(cx, cy, cx, cy + r);
                    path.quadTo(cx, cy, cx - r, cy);
                    path.quadTo(cx, cy, cx, cy - r);
                    path.close();
                    canvas.drawPath(path, stroke);
                    float sx = ox + s * 0.24f, sy = oy + s * 0.24f, sr = s * 0.10f;
                    canvas.drawLine(sx, sy - sr, sx, sy + sr, stroke);
                    canvas.drawLine(sx - sr, sy, sx + sr, sy, stroke);
                    break;
                }
                case BOLT: {
                    path.moveTo(ox + s * 0.56f, oy + s * 0.14f);
                    path.lineTo(ox + s * 0.22f, oy + s * 0.54f);
                    path.lineTo(ox + s * 0.48f, oy + s * 0.54f);
                    path.lineTo(ox + s * 0.42f, oy + s * 0.86f);
                    path.lineTo(ox + s * 0.78f, oy + s * 0.44f);
                    path.lineTo(ox + s * 0.52f, oy + s * 0.44f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                }
                case CLOUD: {
                    path.moveTo(ox + s * 0.28f, oy + s * 0.74f);
                    path.lineTo(ox + s * 0.72f, oy + s * 0.74f);
                    rf.set(ox + s * 0.58f, oy + s * 0.44f, ox + s * 0.86f, oy + s * 0.74f);
                    path.arcTo(rf, 90f, -180f, false);
                    rf.set(ox + s * 0.28f, oy + s * 0.26f, ox + s * 0.68f, oy + s * 0.64f);
                    path.arcTo(rf, 0f, -170f, false);
                    rf.set(ox + s * 0.14f, oy + s * 0.46f, ox + s * 0.42f, oy + s * 0.74f);
                    path.arcTo(rf, 240f, -150f, false);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                }
                case MOON: {
                    rf.set(ox + s * 0.18f, oy + s * 0.18f, ox + s * 0.82f, oy + s * 0.82f);
                    path.arcTo(rf, 35f, 245f, false);
                    rf.set(ox + s * 0.34f, oy + s * 0.14f, ox + s * 0.88f, oy + s * 0.68f);
                    path.arcTo(rf, 240f, -165f, false);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                }
                case FLAME: {
                    path.moveTo(ox + s * 0.50f, oy + s * 0.14f);
                    path.quadTo(ox + s * 0.84f, oy + s * 0.46f, ox + s * 0.70f, oy + s * 0.74f);
                    path.quadTo(ox + s * 0.50f, oy + s * 0.92f, ox + s * 0.30f, oy + s * 0.74f);
                    path.quadTo(ox + s * 0.18f, oy + s * 0.52f, ox + s * 0.36f, oy + s * 0.34f);
                    path.quadTo(ox + s * 0.40f, oy + s * 0.48f, ox + s * 0.50f, oy + s * 0.14f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    break;
                }
                case MAP: {
                    path.moveTo(ox + s * 0.16f, oy + s * 0.28f);
                    path.lineTo(ox + s * 0.38f, oy + s * 0.20f);
                    path.lineTo(ox + s * 0.62f, oy + s * 0.30f);
                    path.lineTo(ox + s * 0.84f, oy + s * 0.22f);
                    path.lineTo(ox + s * 0.84f, oy + s * 0.74f);
                    path.lineTo(ox + s * 0.62f, oy + s * 0.82f);
                    path.lineTo(ox + s * 0.38f, oy + s * 0.72f);
                    path.lineTo(ox + s * 0.16f, oy + s * 0.80f);
                    path.close();
                    canvas.drawPath(path, stroke);
                    canvas.drawLine(ox + s * 0.38f, oy + s * 0.20f, ox + s * 0.38f, oy + s * 0.72f, stroke);
                    canvas.drawLine(ox + s * 0.62f, oy + s * 0.30f, ox + s * 0.62f, oy + s * 0.82f, stroke);
                    break;
                }
                case TARGET: {
                    float cx = ox + s * 0.5f, cy = oy + s * 0.5f;
                    canvas.drawCircle(cx, cy, s * 0.36f, stroke);
                    canvas.drawCircle(cx, cy, s * 0.19f, stroke);
                    canvas.drawCircle(cx, cy, Math.max(1.5f, s * 0.055f), fill);
                    break;
                }
                case CLOCK: {
                    float cx = ox + s * 0.5f, cy = oy + s * 0.5f;
                    canvas.drawCircle(cx, cy, s * 0.36f, stroke);
                    canvas.drawLine(cx, cy, cx, oy + s * 0.28f, stroke);
                    canvas.drawLine(cx, cy, ox + s * 0.68f, cy + s * 0.08f, stroke);
                    break;
                }
                case STOP: {
                    rf.set(ox + s * 0.24f, oy + s * 0.24f, ox + s * 0.76f, oy + s * 0.76f);
                    canvas.drawRoundRect(rf, s * 0.10f, s * 0.10f, fill);
                    break;
                }
                case INFO: {
                    canvas.drawCircle(ox + s * 0.5f, oy + s * 0.5f, s * 0.38f, stroke);
                    canvas.drawLine(ox + s * 0.5f, oy + s * 0.46f, ox + s * 0.5f, oy + s * 0.70f, stroke);
                    canvas.drawCircle(ox + s * 0.5f, oy + s * 0.32f, Math.max(1.2f, s * 0.045f), fill);
                    break;
                }
                case COPY: {
                    rf.set(ox + s * 0.34f, oy + s * 0.34f, ox + s * 0.80f, oy + s * 0.82f);
                    canvas.drawRoundRect(rf, s * 0.08f, s * 0.08f, stroke);
                    path.moveTo(ox + s * 0.34f, oy + s * 0.66f);
                    path.lineTo(ox + s * 0.20f, oy + s * 0.66f);
                    path.lineTo(ox + s * 0.20f, oy + s * 0.20f);
                    path.lineTo(ox + s * 0.64f, oy + s * 0.20f);
                    path.lineTo(ox + s * 0.64f, oy + s * 0.34f);
                    canvas.drawPath(path, stroke);
                    break;
                }
                case EXTERNAL: {
                    canvas.drawLine(ox + s * 0.28f, oy + s * 0.72f, ox + s * 0.74f, oy + s * 0.26f, stroke);
                    path.moveTo(ox + s * 0.36f, oy + s * 0.26f);
                    path.lineTo(ox + s * 0.74f, oy + s * 0.26f);
                    path.lineTo(ox + s * 0.74f, oy + s * 0.64f);
                    canvas.drawPath(path, stroke);
                    break;
                }
            }
        }
    }

    /**
     * Legacy medallion alias retained for any existing call site.
     */
    static final class DjSignatureLogoView extends View {
        private final DjEqualizerBarsView eq;
        DjSignatureLogoView(Context ctx) {
            super(ctx);
            eq = new DjEqualizerBarsView(ctx);
        }
        void setAccentColor(int color) { eq.setBarColor(color); invalidate(); }
        void setLivePulse(boolean active) { eq.setMode(active ? DjEqualizerBarsView.MODE_SPEAKING : DjEqualizerBarsView.MODE_LIVE); invalidate(); }
        @Override protected void onDraw(Canvas canvas) {
            eq.layout(0, 0, getWidth(), getHeight());
            eq.draw(canvas);
        }
    }

    /**
     * Dynamic cover art view:
     * - onAirMode = true: vivid "DJ · AIRE" animated studio artwork when speaking
     * - onAirMode = false: sleek slate vinyl placeholder when track artwork is missing
     */
    static final class DjOnAirArtworkView extends View {
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF arcRect = new RectF();

        private boolean onAirMode = false;
        private float phase = 0f;
        private int lastW = 0;
        private int lastH = 0;
        private Shader onAirShader;
        private Shader idleShader;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!onAirMode || !isAttachedToWindow()) return;
                phase += 0.30f;
                if (phase > 628f) phase = 0f;
                invalidate();
                postDelayed(this, 55L);
            }
        };

        DjOnAirArtworkView(Context ctx) {
            super(ctx);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeCap(Paint.Cap.ROUND);
            barPaint.setStyle(Paint.Style.FILL);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
        }

        void setOnAirMode(boolean speaking) {
            if (this.onAirMode == speaking) return;
            this.onAirMode = speaking;
            removeCallbacks(tick);
            if (speaking && isAttachedToWindow()) {
                post(tick);
            } else {
                invalidate();
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (onAirMode) {
                removeCallbacks(tick);
                post(tick);
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(tick);
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            if (w != lastW || h != lastH) {
                lastW = w;
                lastH = h;
                onAirShader = new RadialGradient(
                        w * 0.5f, h * 0.44f, Math.max(w, h) * 0.72f,
                        new int[] { 0xFF103F3B, 0xFF0D2028, SURFACE_BASE },
                        new float[] { 0f, 0.55f, 1f },
                        Shader.TileMode.CLAMP
                );
                idleShader = new LinearGradient(
                        0f, 0f, w, h,
                        0xFF222D37, SURFACE_BASE,
                        Shader.TileMode.CLAMP
                );
            }

            float radius = Math.min(w, h) * 0.22f;
            rect.set(1f, 1f, w - 1f, h - 1f);
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setShader(onAirMode ? onAirShader : idleShader);
            canvas.drawRoundRect(rect, radius, radius, bgPaint);
            bgPaint.setShader(null);

            ringPaint.setStrokeWidth(Math.max(1.5f, w * 0.026f));
            ringPaint.setColor(onAirMode ? MINT : 0x22FFFFFF);
            canvas.drawRoundRect(rect, radius, radius, ringPaint);

            float cx = w * 0.5f;
            float cy = h * (onAirMode ? 0.45f : 0.50f);

            if (onAirMode) {
                float wave = 0.5f + 0.5f * (float) Math.sin(phase);
                ringPaint.setStrokeWidth(Math.max(1.2f, w * 0.022f));
                ringPaint.setColor(0x5510D9A0);
                canvas.drawCircle(cx, cy, w * (0.28f + 0.06f * wave), ringPaint);

                float hr = w * 0.30f;
                arcRect.set(cx - hr, cy - hr, cx + hr, cy + hr);
                ringPaint.setStrokeWidth(Math.max(2f, w * 0.045f));
                ringPaint.setColor(MINT);
                canvas.drawArc(arcRect, 195f, 150f, false, ringPaint);

                float totalW = w * 0.50f;
                float gap = w * 0.036f;
                float bw = (totalW - 4f * gap) / 5f;
                float startX = cx - totalW * 0.5f;
                float maxH = h * 0.34f;
                float baseY = cy + maxH * 0.52f;
                barPaint.setColor(MINT);
                for (int i = 0; i < 5; i++) {
                    float factor = 0.30f + 0.65f * (0.5f + 0.5f * (float) Math.sin(phase * 1.15f + i * 1.25f));
                    float bh = Math.max(bw, maxH * factor);
                    float x = startX + i * (bw + gap);
                    rect.set(x, baseY - bh, x + bw, baseY);
                    canvas.drawRoundRect(rect, bw * 0.5f, bw * 0.5f, barPaint);
                }

                float pillH = h * 0.21f;
                float pillW = w * 0.72f;
                rect.set(cx - pillW * 0.5f, h - pillH - h * 0.07f, cx + pillW * 0.5f, h - h * 0.07f);
                barPaint.setColor(MINT);
                canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, barPaint);
                textPaint.setColor(SURFACE_BASE);
                textPaint.setTextSize(pillH * 0.62f);
                canvas.drawText("DJ · AIRE", cx, rect.bottom - pillH * 0.25f, textPaint);
            } else {
                float bw = w * 0.09f;
                float gap = w * 0.06f;
                float tw = 3f * bw + 2f * gap;
                float x0 = cx - tw * 0.5f;
                float by = cy + h * 0.16f;
                float[] hs = new float[] { h * 0.18f, h * 0.32f, h * 0.24f };
                barPaint.setColor(MINT);
                for (int i = 0; i < 3; i++) {
                    float x = x0 + i * (bw + gap);
                    rect.set(x, by - hs[i], x + bw, by);
                    canvas.drawRoundRect(rect, bw * 0.5f, bw * 0.5f, barPaint);
                }
            }
        }
    }
}
