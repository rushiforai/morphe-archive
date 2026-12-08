package app.patchlab.music.aidj;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

/**
 * Custom native Canvas studio branding views for PatchLab AI DJ:
 * 1. DjSignatureLogoView: vinyl + headphones + 3-bar equalizer emblem with subtle live pulse.
 * 2. DjOnAirArtworkView: dynamic "DJ On Air" cover art shown while the DJ is speaking,
 *    plus an obsidian vinyl placeholder mode when a song lacks embedded cover art.
 */
final class DjBrandViews {

    static final int OBSIDIAN_BG = 0xFF0A0D12;
    static final int SURFACE_CARD = 0xFF121720;
    static final int SURFACE_CONTROL = 0xFF1A222E;
    static final int BORDER_DARK = 0xFF202B3A;
    static final int TEXT_LIGHT = 0xFFF4F7FA;
    static final int TEXT_SLATE = 0xFF8E9CAE;
    static final int TURQUOISE = 0xFF1DE9B6;
    static final int TURQUOISE_DEEP = 0xFF00BFA5;
    static final int AMBER_PAUSED = 0xFFFFB74D;

    private DjBrandViews() {}

    /**
     * Signature DJ medallion logo: obsidian vinyl disc + headphones arc + 3-bar soundwave core.
     * Animates subtly ONLY when setLivePulse(true) is active (speech or real track transition).
     */
    static final class DjSignatureLogoView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();
        private final RectF barRect = new RectF();

        private int accentColor = TURQUOISE;
        private boolean livePulse = false;
        private float phase = 0f;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (!livePulse || !isAttachedToWindow()) return;
                phase += 0.28f;
                if (phase > 628f) phase = 0f;
                invalidate();
                postDelayed(this, 60L);
            }
        };

        DjSignatureLogoView(Context ctx) {
            super(ctx);
        }

        void setAccentColor(int color) {
            if (this.accentColor != color) {
                this.accentColor = color;
                invalidate();
            }
        }

        void setLivePulse(boolean active) {
            if (this.livePulse == active) return;
            this.livePulse = active;
            removeCallbacks(tick);
            if (active && isAttachedToWindow()) {
                post(tick);
            } else {
                invalidate();
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (livePulse) {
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

            float cx = w * 0.5f;
            float cy = h * 0.5f;
            float r = Math.min(w, h) * 0.46f;

            // Subtle radial halo when active/speaking
            float pulseAmt = livePulse ? (0.5f + 0.5f * (float) Math.sin(phase)) : 0.25f;
            int glowAlpha = livePulse ? (int) (46 + 44 * pulseAmt) : 28;
            glowPaint.setStyle(Paint.Style.FILL);
            glowPaint.setColor((glowAlpha << 24) | (accentColor & 0x00FFFFFF));
            canvas.drawCircle(cx, cy, r * (1.02f + 0.05f * pulseAmt), glowPaint);

            // Obsidian vinyl disc body
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(0xFF0E141D);
            canvas.drawCircle(cx, cy, r * 0.92f, fillPaint);

            // Inner subtle vinyl groove ring
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeWidth(Math.max(1f, r * 0.05f));
            strokePaint.setColor(0xFF1F2B3B);
            canvas.drawCircle(cx, cy, r * 0.72f, strokePaint);

            // Outer rim + stylized headphones top arc
            strokePaint.setStrokeWidth(Math.max(1.5f, r * 0.08f));
            strokePaint.setColor(0xFF28374A);
            canvas.drawCircle(cx, cy, r * 0.90f, strokePaint);

            // Glowing turquoise headphone headband arc (top 190 deg -> 350 deg)
            oval.set(cx - r * 0.88f, cy - r * 0.88f, cx + r * 0.88f, cy + r * 0.88f);
            strokePaint.setStrokeWidth(Math.max(2f, r * 0.11f));
            strokePaint.setColor(accentColor);
            canvas.drawArc(oval, 195f, 150f, false, strokePaint);

            // Tiny headphone ear-cups on left/right edges
            fillPaint.setColor(accentColor);
            float cupW = r * 0.16f;
            float cupH = r * 0.34f;
            barRect.set(cx - r * 0.94f, cy - cupH * 0.30f, cx - r * 0.94f + cupW, cy + cupH * 0.70f);
            canvas.drawRoundRect(barRect, cupW * 0.5f, cupW * 0.5f, fillPaint);
            barRect.set(cx + r * 0.94f - cupW, cy - cupH * 0.30f, cx + r * 0.94f, cy + cupH * 0.70f);
            canvas.drawRoundRect(barRect, cupW * 0.5f, cupW * 0.5f, fillPaint);

            // 3-bar neon soundwave core inside the vinyl
            float coreW = r * 0.86f;
            float coreH = r * 0.78f;
            float gap = coreW * 0.16f;
            float bw = (coreW - 2f * gap) / 3f;
            float startX = cx - coreW * 0.5f;
            float baseY = cy + coreH * 0.48f;

            float[] ratios = livePulse
                    ? new float[] {
                            0.38f + 0.52f * (0.5f + 0.5f * (float) Math.sin(phase)),
                            0.48f + 0.50f * (0.5f + 0.5f * (float) Math.sin(phase + 1.8f)),
                            0.35f + 0.54f * (0.5f + 0.5f * (float) Math.sin(phase + 3.5f))
                    }
                    : new float[] { 0.50f, 0.90f, 0.64f };

            for (int i = 0; i < 3; i++) {
                float x = startX + i * (bw + gap);
                float bh = Math.max(bw, coreH * ratios[i]);
                barRect.set(x, baseY - bh, x + bw, baseY);
                canvas.drawRoundRect(barRect, bw * 0.5f, bw * 0.5f, fillPaint);
            }
        }
    }

    /**
     * Dynamic cover art view:
     * - Mode A (onAirMode = true): Vivid "DJ EN EL AIRE" animated studio artwork (radial teal glow,
     *   pulsing soundwave rings, headphones silhouette, animated 5-bar voice spectrum, "DJ" badge).
     * - Mode B (onAirMode = false): Clean obsidian vinyl + subtle turquoise grooves placeholder
     *   for tracks without embedded album artwork.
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
                        new int[] { 0xFF103F3B, 0xFF0C1E26, 0xFF0A0D12 },
                        new float[] { 0f, 0.55f, 1f },
                        Shader.TileMode.CLAMP
                );
                idleShader = new LinearGradient(
                        0f, 0f, w, h,
                        0xFF171E29, 0xFF0D1118,
                        Shader.TileMode.CLAMP
                );
            }

            float radius = Math.min(w, h) * 0.20f;
            rect.set(1f, 1f, w - 1f, h - 1f);
            bgPaint.setStyle(Paint.Style.FILL);
            bgPaint.setShader(onAirMode ? onAirShader : idleShader);
            canvas.drawRoundRect(rect, radius, radius, bgPaint);
            bgPaint.setShader(null);

            // Border
            ringPaint.setStrokeWidth(Math.max(1.5f, w * 0.026f));
            ringPaint.setColor(onAirMode ? TURQUOISE : 0xFF283444);
            canvas.drawRoundRect(rect, radius, radius, ringPaint);

            float cx = w * 0.5f;
            float cy = h * (onAirMode ? 0.45f : 0.50f);

            if (onAirMode) {
                // Pulsing studio broadcast rings
                float wave = 0.5f + 0.5f * (float) Math.sin(phase);
                ringPaint.setStrokeWidth(Math.max(1.2f, w * 0.022f));
                ringPaint.setColor(0x551DE9B6);
                canvas.drawCircle(cx, cy, w * (0.28f + 0.06f * wave), ringPaint);
                ringPaint.setColor(0x281DE9B6);
                canvas.drawCircle(cx, cy, w * (0.37f + 0.05f * (1f - wave)), ringPaint);

                // Headphones arc framing the 5-bar live voice spectrum
                float hr = w * 0.30f;
                arcRect.set(cx - hr, cy - hr, cx + hr, cy + hr);
                ringPaint.setStrokeWidth(Math.max(2f, w * 0.045f));
                ringPaint.setColor(TURQUOISE);
                canvas.drawArc(arcRect, 195f, 150f, false, ringPaint);

                // Animated 5-bar live DJ voice waveform
                float totalW = w * 0.52f;
                float gap = w * 0.036f;
                float bw = (totalW - 4f * gap) / 5f;
                float startX = cx - totalW * 0.5f;
                float maxH = h * 0.34f;
                float baseY = cy + maxH * 0.52f;
                barPaint.setColor(TURQUOISE);
                for (int i = 0; i < 5; i++) {
                    float factor = 0.30f + 0.65f * (0.5f + 0.5f * (float) Math.sin(phase * 1.15f + i * 1.25f));
                    float bh = Math.max(bw, maxH * factor);
                    float x = startX + i * (bw + gap);
                    rect.set(x, baseY - bh, x + bw, baseY);
                    canvas.drawRoundRect(rect, bw * 0.5f, bw * 0.5f, barPaint);
                }

                // Bottom micro pill "EN AIRE"
                float pillH = h * 0.21f;
                float pillW = w * 0.72f;
                rect.set(cx - pillW * 0.5f, h - pillH - h * 0.07f, cx + pillW * 0.5f, h - h * 0.07f);
                barPaint.setColor(TURQUOISE);
                canvas.drawRoundRect(rect, pillH * 0.5f, pillH * 0.5f, barPaint);
                textPaint.setColor(0xFF041314);
                textPaint.setTextSize(pillH * 0.62f);
                canvas.drawText("DJ · AIRE", cx, rect.bottom - pillH * 0.25f, textPaint);
            } else {
                // Refined obsidian vinyl disc placeholder for songs without embedded artwork
                float vr = Math.min(w, h) * 0.34f;
                barPaint.setColor(0xFF0C1017);
                canvas.drawCircle(cx, cy, vr, barPaint);
                ringPaint.setStrokeWidth(Math.max(1.2f, w * 0.02f));
                ringPaint.setColor(0xFF263345);
                canvas.drawCircle(cx, cy, vr, ringPaint);
                ringPaint.setColor(0xFF1B2634);
                canvas.drawCircle(cx, cy, vr * 0.68f, ringPaint);

                // Subtle turquoise center spindle dot + mini 3-bar emblem
                float bw = w * 0.07f;
                float gap = w * 0.045f;
                float tw = 3f * bw + 2f * gap;
                float x0 = cx - tw * 0.5f;
                float by = cy + h * 0.14f;
                float[] hs = new float[] { h * 0.14f, h * 0.26f, h * 0.19f };
                barPaint.setColor(TURQUOISE);
                for (int i = 0; i < 3; i++) {
                    float x = x0 + i * (bw + gap);
                    rect.set(x, by - hs[i], x + bw, by);
                    canvas.drawRoundRect(rect, bw * 0.5f, bw * 0.5f, barPaint);
                }
            }
        }
    }
}
