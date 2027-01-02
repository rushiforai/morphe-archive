package dev.electroundead.gboardvoice;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

/**
 * Modern 60fps glowing recording indicators for {@link VoiceDictationOverlay},
 * synchronized with SwiftKey Reborn:
 * <ul>
 *   <li>{@link VoicePanelConfig#INDICATOR_CAPSULE}: ElevenLabs / shadcn Live Capsule with radial ambient glow,
 *       pulsing status dot, edge-faded waveform, and tap-to-pause hint.</li>
 *   <li>{@link VoicePanelConfig#INDICATOR_MINIMAL}: shadcn / Vercel Minimal Bar with 1px graphite border,
 *       compact recording badge, crisp center waveform, and embedded mini pause button.</li>
 *   <li>{@link VoicePanelConfig#INDICATOR_AURORA}: Apple Intelligence style edge-glow strip paired with
 *       a frameless gradient waveform.</li>
 * </ul>
 */
final class VoicePanelIndicator {

    private VoicePanelIndicator() {}

    static int withAlpha(int color, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    static int blend(int c1, int c2, float ratio) {
        float t = Math.max(0f, Math.min(1f, ratio));
        int a = Math.round(Color.alpha(c1) * (1f - t) + Color.alpha(c2) * t);
        int r = Math.round(Color.red(c1) * (1f - t) + Color.red(c2) * t);
        int g = Math.round(Color.green(c1) * (1f - t) + Color.green(c2) * t);
        int b = Math.round(Color.blue(c1) * (1f - t) + Color.blue(c2) * t);
        return Color.argb(a, r, g, b);
    }

    /**
     * Top-edge glowing aurora strip for {@link VoicePanelConfig#INDICATOR_AURORA}.
     * Sits flush against the top edge of the overlay card without shifting layout bounds.
     */
    static final class AuroraEdgeView extends View {
        private final float d;
        private final int accentColor;
        private final int secondaryColor;
        private final boolean dark;
        private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF glowRect = new RectF();
        private float pulse = 0.5f;
        private float phase = 0f;
        private float energy = 0.25f;
        private boolean pausedState = false;
        private boolean animRunning = false;
        private long animStartMs = 0L;

        private final Runnable frameTick = new Runnable() {
            @Override
            public void run() {
                if (!animRunning || pausedState || !isAttachedToWindow()) {
                    animRunning = false;
                    return;
                }
                long elapsed = SystemClock.uptimeMillis() - animStartMs;
                phase = (elapsed % 2800L) / 2800f;
                pulse = 0.5f + 0.5f * (float) Math.sin((elapsed / 1900.0) * Math.PI * 2.0);
                energy = Math.max(0.18f, energy * 0.94f);
                invalidate();
                postOnAnimation(this);
            }
        };

        AuroraEdgeView(Context ctx, int accentColor, boolean dark, boolean isPreview) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            this.accentColor = accentColor;
            this.secondaryColor = dark
                    ? blend(accentColor, 0xFFC084FC, 0.45f)
                    : blend(accentColor, 0xFF60A5FA, 0.45f);
            this.dark = dark;
            setClickable(false);
            setFocusable(false);
            if (isPreview) {
                this.pulse = 0.85f;
                this.energy = 0.65f;
            }
        }

        void setPaused(boolean paused) {
            this.pausedState = paused;
            if (paused) {
                stopPulse();
            } else if (isAttachedToWindow()) {
                startPulse();
            }
            invalidate();
        }

        void pushEnergy(float lvl) {
            float clamped = Math.max(0f, Math.min(1f, lvl));
            this.energy = clamped > this.energy
                    ? (this.energy * 0.40f + clamped * 0.60f)
                    : (this.energy * 0.82f + clamped * 0.18f);
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!pausedState) startPulse();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopPulse();
            super.onDetachedFromWindow();
        }

        private void startPulse() {
            if (animRunning) return;
            animRunning = true;
            animStartMs = SystemClock.uptimeMillis();
            postOnAnimation(frameTick);
        }

        private void stopPulse() {
            animRunning = false;
            removeCallbacks(frameTick);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float intensity = pausedState ? 0.18f : (0.52f + 0.28f * pulse + 0.28f * energy);
            intensity = Math.min(1f, intensity);

            // Soft downward wash from top edge
            int washAlpha = Math.round((dark ? 125 : 88) * intensity);
            glowPaint.setShader(new LinearGradient(
                    0, 0, 0, h,
                    new int[]{withAlpha(accentColor, washAlpha), withAlpha(secondaryColor, washAlpha / 3), Color.TRANSPARENT},
                    new float[]{0f, 0.48f, 1f},
                    Shader.TileMode.CLAMP));
            glowRect.set(0, 0, w, h);
            canvas.drawRect(glowRect, glowPaint);

            // Traveling luminous neon filament along top rim
            int rimAlpha = Math.round(240 * intensity);
            int hiCol = withAlpha(blend(secondaryColor, Color.WHITE, 0.35f), rimAlpha);
            int midCol = withAlpha(secondaryColor, rimAlpha);
            int edgeCol = withAlpha(accentColor, Math.round(rimAlpha * 0.85f));
            float travel = pausedState ? 0.5f : (0.24f + 0.52f * (0.5f + 0.5f * (float) Math.sin(phase * Math.PI * 2.0)));
            float p1 = Math.max(0.10f, travel - 0.18f);
            float p2 = travel;
            float p3 = Math.min(0.90f, travel + 0.18f);
            linePaint.setShader(new LinearGradient(
                    w * 0.04f, 0, w * 0.96f, 0,
                    new int[]{Color.TRANSPARENT, edgeCol, hiCol, midCol, Color.TRANSPARENT},
                    new float[]{0f, p1, p2, p3, 1f},
                    Shader.TileMode.CLAMP));
            float barH = Math.max(2f, (pausedState ? 1.5f : (2.4f + 0.8f * energy)) * d);
            canvas.drawRoundRect(w * 0.04f, 0f, w * 0.96f, barH, barH / 2f, barH / 2f, linePaint);
        }
    }

    /**
     * Unified self-contained live recording indicator for Capsule (Glow), Minimal (shadcn),
     * and Aurora center waveform modes. Strictly honors layout bounds so it never overlaps buttons.
     */
    static final class LiveIndicatorView extends View {
        private static final int BARS = 16;

        private final float d;
        private final String mode;
        private final boolean dark;
        private final int accentCol;
        private final int pausedCol;
        private final int fgCol;
        private final int subCol;
        private final boolean showWaveform;

        private final float[] levels = new float[BARS];
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF boxRect = new RectF();
        private final RectF barRect = new RectF();
        private final RectF miniBtnRect = new RectF();
        private final Path playPath = new Path();

        private float pulse = 0.6f;
        private float wavePhase = 0f;
        private float energy = 0.25f;
        private boolean pausedState = false;
        private boolean animRunning = false;
        private long animStartMs = 0L;

        private final Runnable frameTick = new Runnable() {
            @Override
            public void run() {
                if (!animRunning || pausedState || !isAttachedToWindow()) {
                    animRunning = false;
                    return;
                }
                long elapsed = SystemClock.uptimeMillis() - animStartMs;
                wavePhase = (elapsed / 1000f) * 4.4f;
                pulse = 0.5f + 0.5f * (float) Math.sin((elapsed / 1500.0) * Math.PI * 2.0);
                energy = Math.max(0.18f, energy * 0.93f);
                invalidate();
                postOnAnimation(this);
            }
        };

        LiveIndicatorView(
                Context ctx,
                String mode,
                VoicePanelTheme.Palette pal,
                boolean showWaveform,
                boolean initialPaused,
                boolean isPreview) {
            super(ctx);
            this.d = ctx.getResources().getDisplayMetrics().density;
            this.mode = mode;
            this.dark = pal.dark;
            this.accentCol = pal.accentFill;
            this.pausedCol = 0xFF10B981;
            this.fgCol = pal.fgCol;
            this.subCol = pal.subCol;
            this.showWaveform = showWaveform;
            this.pausedState = initialPaused;

            strokePaint.setStyle(Paint.Style.STROKE);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            iconPaint.setStyle(Paint.Style.FILL);

            for (int i = 0; i < BARS; i++) levels[i] = 0.16f;
            if (isPreview) {
                setPreviewBars();
                this.pulse = 0.8f;
                this.energy = 0.55f;
            }
            setClickable(true);
            setFocusable(false);
        }

        void setPreviewBars() {
            float[] demo = {
                    0.22f, 0.42f, 0.68f, 0.50f, 0.88f, 0.64f, 0.44f, 0.94f,
                    0.78f, 0.58f, 0.84f, 0.52f, 0.66f, 0.46f, 0.34f, 0.20f
            };
            System.arraycopy(demo, 0, levels, 0, Math.min(demo.length, BARS));
            invalidate();
        }

        void setPaused(boolean paused) {
            this.pausedState = paused;
            if (paused) {
                stopPulse();
                for (int i = 0; i < BARS; i++) levels[i] = 0.12f;
            } else if (isAttachedToWindow()) {
                startPulse();
            }
            invalidate();
        }

        void pushLevel(float lvl) {
            float clamped = Math.max(0.12f, Math.min(1f, lvl));
            System.arraycopy(levels, 1, levels, 0, BARS - 1);
            levels[BARS - 1] = clamped;
            energy = clamped > energy
                    ? (energy * 0.42f + clamped * 0.58f)
                    : (energy * 0.80f + clamped * 0.20f);
            invalidate();
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (!pausedState) startPulse();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopPulse();
            super.onDetachedFromWindow();
        }

        private void startPulse() {
            if (animRunning) return;
            animRunning = true;
            animStartMs = SystemClock.uptimeMillis();
            postOnAnimation(frameTick);
        }

        private void stopPulse() {
            animRunning = false;
            removeCallbacks(frameTick);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int desiredH = Math.round((VoicePanelConfig.INDICATOR_CAPSULE.equals(mode) ? 42f
                    : (VoicePanelConfig.INDICATOR_MINIMAL.equals(mode) ? 38f : 36f)) * d);
            int w = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                    ? Math.round(220f * d) : MeasureSpec.getSize(widthMeasureSpec);
            int hMode = MeasureSpec.getMode(heightMeasureSpec);
            int hSize = MeasureSpec.getSize(heightMeasureSpec);
            int h;
            if (hMode == MeasureSpec.EXACTLY) {
                h = Math.max(Math.round(20f * d), hSize);
            } else if (hMode == MeasureSpec.AT_MOST) {
                h = Math.max(Math.min(hSize, Math.round(24f * d)), Math.min(desiredH, hSize));
            } else {
                h = desiredH;
            }
            setMeasuredDimension(w, h);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            if (VoicePanelConfig.INDICATOR_MINIMAL.equals(mode)) {
                drawMinimalShadcn(canvas, w, h);
            } else if (VoicePanelConfig.INDICATOR_AURORA.equals(mode)) {
                drawAuroraWave(canvas, w, h);
            } else {
                drawLiveCapsule(canvas, w, h);
            }
        }

        /** Variant A: ElevenLabs / shadcn Live Capsule with radial glow and edge-faded bars. */
        private void drawLiveCapsule(Canvas canvas, int w, int h) {
            float inset = 1.5f * d;
            boxRect.set(inset, inset, w - inset, h - inset);
            float radius = boxRect.height() / 2f;

            int liveCol = pausedState ? pausedCol : accentCol;
            float glowStrength = pausedState ? 0.16f : (0.18f + 0.14f * pulse + 0.12f * energy);

            bgPaint.setShader(null);
            bgPaint.setColor(dark ? 0xCC141720 : 0xEBFFFFFF);
            canvas.drawRoundRect(boxRect, radius, radius, bgPaint);

            int centerAlpha = Math.round(255 * Math.min(0.45f, glowStrength));
            int edgeAlpha = Math.round(centerAlpha * 0.20f);
            bgPaint.setShader(new RadialGradient(
                    w / 2f, h / 2f, Math.max(w * 0.55f, h),
                    new int[]{withAlpha(liveCol, centerAlpha), withAlpha(liveCol, edgeAlpha)},
                    new float[]{0f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(boxRect, radius, radius, bgPaint);
            bgPaint.setShader(null);

            int rimAlpha = pausedState ? (dark ? 115 : 130) : Math.round(135 + 85 * pulse);
            strokePaint.setStrokeWidth(Math.max(1.5f, 1.15f * d));
            strokePaint.setColor(withAlpha(liveCol, rimAlpha));
            canvas.drawRoundRect(boxRect, radius, radius, strokePaint);

            float cy = h / 2f;
            float dotX = boxRect.left + 15f * d;
            float dotR = (pausedState ? 3.5f : (3.4f + 0.9f * pulse)) * d;
            if (!pausedState) {
                dotPaint.setColor(withAlpha(liveCol, Math.round(70 + 60 * pulse)));
                canvas.drawCircle(dotX, cy, dotR * 2.15f, dotPaint);
            }
            dotPaint.setColor(liveCol);
            canvas.drawCircle(dotX, cy, dotR, dotPaint);

            boolean compactRight = w < 225f * d;
            float rightReserve;
            if (compactRight) {
                rightReserve = 30f * d;
                float ix = boxRect.right - 15f * d;
                drawMiniPlayPauseGlyph(canvas, ix, cy, 9.5f * d, withAlpha(fgCol, 155), pausedState);
            } else {
                String hint = pausedState ? "старт" : "пауза";
                textPaint.setTextSize(10f * d);
                textPaint.setColor(withAlpha(pausedState ? pausedCol : fgCol, pausedState ? 225 : 135));
                textPaint.setTextAlign(Paint.Align.RIGHT);
                float tw = textPaint.measureText(hint);
                rightReserve = tw + 22f * d;
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float baseline = cy - (fm.ascent + fm.descent) / 2f;
                canvas.drawText(hint, boxRect.right - 14f * d, baseline, textPaint);
            }

            float waveLeft = dotX + 14f * d;
            float waveRight = boxRect.right - rightReserve;
            if (showWaveform && waveRight - waveLeft >= 48f * d) {
                drawEdgeFadedBars(canvas, waveLeft, waveRight, cy, h * 0.56f, liveCol, 16, pausedState);
            } else if (!showWaveform && waveRight - waveLeft >= 44f * d) {
                String lbl = pausedState ? "На паузе" : "Слушаю…";
                textPaint.setTextSize(11f * d);
                textPaint.setColor(withAlpha(fgCol, 200));
                textPaint.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                canvas.drawText(lbl, (waveLeft + waveRight) / 2f, cy - (fm.ascent + fm.descent) / 2f, textPaint);
            }
        }

        /** Variant C: shadcn / Vercel Minimal Bar with 1px zinc border & embedded mini pause button. */
        private void drawMinimalShadcn(Canvas canvas, int w, int h) {
            float inset = 1f * d;
            boxRect.set(inset, inset, w - inset, h - inset);
            float radius = 11f * d;

            bgPaint.setShader(null);
            bgPaint.setColor(dark ? 0xFF121215 : 0xFFFFFFFF);
            canvas.drawRoundRect(boxRect, radius, radius, bgPaint);

            strokePaint.setStrokeWidth(Math.max(1.2f, 1f * d));
            strokePaint.setColor(dark ? 0xFF27272A : 0xFFD4D4D8);
            canvas.drawRoundRect(boxRect, radius, radius, strokePaint);

            float cy = h / 2f;
            int dotCol = pausedState ? pausedCol : accentCol;

            float dotX = boxRect.left + 13f * d;
            float dotR = 3.5f * d;
            if (!pausedState) {
                dotPaint.setColor(withAlpha(dotCol, Math.round(55 + 55 * pulse)));
                canvas.drawCircle(dotX, cy, dotR * 2.0f, dotPaint);
            }
            dotPaint.setColor(dotCol);
            canvas.drawCircle(dotX, cy, dotR, dotPaint);

            boolean ultraNarrow = w < 215f * d;
            float leftEnd = dotX + 10f * d;
            if (!ultraNarrow) {
                String tag = pausedState ? "Пауза" : "Запись";
                textPaint.setTextSize(10.8f * d);
                textPaint.setColor(dark ? 0xFFF4F4F5 : 0xFF18181B);
                textPaint.setTextAlign(Paint.Align.LEFT);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float baseline = cy - (fm.ascent + fm.descent) / 2f;
                float tx = dotX + 8.5f * d;
                canvas.drawText(tag, tx, baseline, textPaint);
                leftEnd = tx + textPaint.measureText(tag) + 10f * d;
            }

            float btnSide = Math.max(18f * d, Math.min(26f * d, h - 8f * d));
            float btnRight = boxRect.right - 7f * d;
            miniBtnRect.set(btnRight - btnSide, cy - btnSide / 2f, btnRight, cy + btnSide / 2f);
            bgPaint.setColor(dark ? 0xFF27272A : 0xFFF4F4F5);
            canvas.drawRoundRect(miniBtnRect, 7f * d, 7f * d, bgPaint);
            strokePaint.setStrokeWidth(Math.max(1f, 0.9f * d));
            strokePaint.setColor(dark ? 0xFF3F3F46 : 0xFFD4D4D8);
            canvas.drawRoundRect(miniBtnRect, 7f * d, 7f * d, strokePaint);
            drawMiniPlayPauseGlyph(canvas, miniBtnRect.centerX(), miniBtnRect.centerY(),
                    btnSide * 0.42f, dark ? 0xFFFAFAFA : 0xFF18181B, pausedState);

            float waveRight = miniBtnRect.left - 10f * d;
            if (showWaveform && waveRight - leftEnd >= 44f * d) {
                int barCol = dark ? 0xFFE4E4E7 : 0xFF27272A;
                drawEdgeFadedBars(canvas, leftEnd, waveRight, cy, h * 0.52f, barCol, 12, pausedState);
            } else if (!showWaveform && waveRight - leftEnd >= 44f * d) {
                String lbl = pausedState ? "На паузе" : "Слушаю…";
                textPaint.setTextSize(10.5f * d);
                textPaint.setColor(withAlpha(fgCol, 175));
                textPaint.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                canvas.drawText(lbl, (leftEnd + waveRight) / 2f, cy - (fm.ascent + fm.descent) / 2f, textPaint);
            }
        }

        /** Variant B center: frameless luminous waveform paired with AuroraEdgeView at top. */
        private void drawAuroraWave(Canvas canvas, int w, int h) {
            float cy = h / 2f;
            float pad = Math.max(18f * d, w * 0.12f);
            int waveCol = pausedState ? subCol : blend(accentCol, dark ? 0xFFC084FC : 0xFF2563EB, 0.35f);
            if (showWaveform && w - 2 * pad >= 56f * d) {
                drawEdgeFadedBars(canvas, pad, w - pad, cy, h * 0.68f, waveCol, 16, pausedState);
            } else {
                String lbl = pausedState ? "На паузе · нажмите" : "Слушаю…";
                textPaint.setTextSize(11.5f * d);
                textPaint.setColor(fgCol);
                textPaint.setTextAlign(Paint.Align.CENTER);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                canvas.drawText(lbl, w / 2f, cy - (fm.ascent + fm.descent) / 2f, textPaint);
            }
        }

        private void drawEdgeFadedBars(
                Canvas canvas,
                float left,
                float right,
                float cy,
                float maxH,
                int color,
                int count,
                boolean flat) {
            float avail = right - left;
            float slot = avail / count;
            float barW = Math.max(2.4f * d, Math.min(3.6f * d, slot * 0.50f));
            float r = barW / 2f;
            int offset = Math.max(0, BARS - count);

            for (int i = 0; i < count; i++) {
                float normPos = count <= 1 ? 0.5f : (float) i / (count - 1);
                float edgeFade = (float) Math.sin(normPos * Math.PI);
                float alphaFactor = 0.24f + 0.76f * (float) Math.pow(edgeFade, 0.55);
                if (flat) alphaFactor *= 0.45f;

                float lvl;
                if (flat) {
                    lvl = 0.14f;
                } else {
                    float raw = levels[offset + i];
                    float s1 = 0.5f + 0.5f * (float) Math.sin(wavePhase + i * 0.68f);
                    float s2 = 0.5f + 0.5f * (float) Math.sin(wavePhase * 1.65f - i * 0.45f);
                    float ambient = 0.22f + 0.26f * (0.62f * s1 + 0.38f * s2);
                    float voiceBoost = Math.max(raw, energy * (0.55f + 0.45f * s1));
                    lvl = Math.max(ambient, Math.min(1f, voiceBoost));
                }
                float env = 0.48f + 0.52f * edgeFade;
                float bh = Math.max(barW * 1.15f, maxH * lvl * env);
                float cx = left + i * slot + slot / 2f;
                barRect.set(cx - barW / 2f, cy - bh / 2f, cx + barW / 2f, cy + bh / 2f);
                barPaint.setColor(withAlpha(color, Math.round(255 * alphaFactor)));
                canvas.drawRoundRect(barRect, r, r, barPaint);
            }
        }

        private void drawMiniPlayPauseGlyph(Canvas canvas, float cx, float cy, float size, int color, boolean showPlay) {
            iconPaint.setColor(color);
            if (!showPlay) {
                float bw = Math.max(2f, size * 0.25f);
                float bh = size;
                float gap = bw * 1.1f;
                float cr = bw / 2f;
                barRect.set(cx - gap / 2f - bw, cy - bh / 2f, cx - gap / 2f, cy + bh / 2f);
                canvas.drawRoundRect(barRect, cr, cr, iconPaint);
                barRect.set(cx + gap / 2f, cy - bh / 2f, cx + gap / 2f + bw, cy + bh / 2f);
                canvas.drawRoundRect(barRect, cr, cr, iconPaint);
            } else {
                float halfH = size * 0.52f;
                float halfW = size * 0.46f;
                float ox = size * 0.08f;
                playPath.reset();
                playPath.moveTo(cx - halfW + ox, cy - halfH);
                playPath.lineTo(cx + halfW + ox, cy);
                playPath.lineTo(cx - halfW + ox, cy + halfH);
                playPath.close();
                canvas.drawPath(playPath, iconPaint);
            }
        }
    }
}
