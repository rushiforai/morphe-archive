/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Resolution-independent pure-Java vector drawables for the Zalo Call Recording chat-timeline UI
 * (phone handset with incoming/outgoing arrow, glossy Zalo-blue Play/Pause orb, soft-gradient
 * contact silhouette avatar, and crisp micro-action glyphs). Zero host drawable dependency,
 * Android API 26+.
 */
final class CallBubbleDrawables {

    static final int GLYPH_FILTER = 1;
    static final int GLYPH_CLOSE = 2;
    static final int GLYPH_VIEW = 3;
    static final int GLYPH_SHARE = 4;
    static final int GLYPH_NOTE = 5;
    static final int GLYPH_DELETE = 6;
    static final int GLYPH_MORE = 7;

    private CallBubbleDrawables() { }

    /**
     * Outlined phone handset with directional arrow in the upper-right crook:
     * incoming ({@code ↙} pointing toward handset) or outgoing ({@code ↗} pointing away).
     */
    static Drawable phoneDirectionIcon(boolean incoming, boolean outgoing, int color) {
        return new VectorDrawable() {
            private final Paint stroke = strokePaint(color);
            private final Path path = new Path();

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                if (s <= 0f) return;
                float ox = b.left + (b.width() - s) * 0.5f;
                float oy = b.top + (b.height() - s) * 0.5f;

                stroke.setStrokeWidth(Math.max(1.5f, s * 0.088f));
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);

                path.reset();
                path.moveTo(ox + s * 0.24f, oy + s * 0.16f);
                path.lineTo(ox + s * 0.36f, oy + s * 0.16f);
                path.quadTo(ox + s * 0.40f, oy + s * 0.16f, ox + s * 0.42f, oy + s * 0.22f);
                path.lineTo(ox + s * 0.45f, oy + s * 0.35f);
                path.quadTo(ox + s * 0.46f, oy + s * 0.40f, ox + s * 0.41f, oy + s * 0.43f);
                path.lineTo(ox + s * 0.36f, oy + s * 0.47f);
                path.quadTo(ox + s * 0.42f, oy + s * 0.58f, ox + s * 0.53f, oy + s * 0.64f);
                path.lineTo(ox + s * 0.57f, oy + s * 0.59f);
                path.quadTo(ox + s * 0.60f, oy + s * 0.54f, ox + s * 0.65f, oy + s * 0.55f);
                path.lineTo(ox + s * 0.78f, oy + s * 0.58f);
                path.quadTo(ox + s * 0.84f, oy + s * 0.60f, ox + s * 0.84f, oy + s * 0.64f);
                path.lineTo(ox + s * 0.84f, oy + s * 0.76f);
                path.quadTo(ox + s * 0.84f, oy + s * 0.86f, ox + s * 0.73f, oy + s * 0.86f);
                path.cubicTo(
                    ox + s * 0.40f, oy + s * 0.84f,
                    ox + s * 0.16f, oy + s * 0.60f,
                    ox + s * 0.14f, oy + s * 0.27f
                );
                path.quadTo(ox + s * 0.14f, oy + s * 0.16f, ox + s * 0.24f, oy + s * 0.16f);
                path.close();
                canvas.drawPath(path, stroke);

                if (incoming) {
                    float ax1 = ox + s * 0.86f;
                    float ay1 = oy + s * 0.14f;
                    float ax2 = ox + s * 0.60f;
                    float ay2 = oy + s * 0.40f;
                    canvas.drawLine(ax1, ay1, ax2, ay2, stroke);
                    canvas.drawLine(ax2, ay2, ax2 + s * 0.17f, ay2, stroke);
                    canvas.drawLine(ax2, ay2, ax2, ay2 - s * 0.17f, stroke);
                } else if (outgoing) {
                    float ax1 = ox + s * 0.59f;
                    float ay1 = oy + s * 0.41f;
                    float ax2 = ox + s * 0.85f;
                    float ay2 = oy + s * 0.15f;
                    canvas.drawLine(ax1, ay1, ax2, ay2, stroke);
                    canvas.drawLine(ax2, ay2, ax2 - s * 0.17f, ay2, stroke);
                    canvas.drawLine(ax2, ay2, ax2, ay2 + s * 0.17f, stroke);
                }
            }

            @Override
            public void setAlpha(int alpha) {
                stroke.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                stroke.setColorFilter(colorFilter);
            }
        };
    }

    /**
     * Luminous gradient Zalo-blue Play/Pause orb with subtle inner specular highlight
     * and optically centered rounded white Play triangle or twin Pause bars.
     */
    static Drawable playPauseCircle(boolean playing, boolean darkMode, int glyphColor) {
        final int topColor = darkMode ? 0xFF3B82F6 : 0xFF1A8BFF;
        final int bottomColor = darkMode ? 0xFF1D4ED8 : 0xFF005EEB;
        return new VectorDrawable() {
            private final Paint bg = fillPaint(bottomColor);
            private final Paint innerRim = strokePaint(0x2EFFFFFF);
            private final Paint fg = fillPaint(glyphColor);
            private final Path tri = new Path();
            private final RectF bar = new RectF();
            private float lastSize = -1f;

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                if (s <= 0f) return;
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float r = s * 0.5f;

                if (Math.abs(s - lastSize) > 0.5f) {
                    lastSize = s;
                    bg.setShader(new LinearGradient(
                        cx - r * 0.35f, cy - r, cx + r * 0.35f, cy + r,
                        topColor, bottomColor, Shader.TileMode.CLAMP));
                }
                canvas.drawCircle(cx, cy, r, bg);
                innerRim.setStrokeWidth(Math.max(1f, s * 0.025f));
                canvas.drawCircle(cx, cy, r - innerRim.getStrokeWidth() * 0.5f, innerRim);

                if (playing) {
                    float bw = s * 0.115f;
                    float bh = s * 0.35f;
                    float gap = s * 0.09f;
                    float cr = bw * 0.42f;
                    bar.set(cx - gap * 0.5f - bw, cy - bh * 0.5f, cx - gap * 0.5f, cy + bh * 0.5f);
                    canvas.drawRoundRect(bar, cr, cr, fg);
                    bar.set(cx + gap * 0.5f, cy - bh * 0.5f, cx + gap * 0.5f + bw, cy + bh * 0.5f);
                    canvas.drawRoundRect(bar, cr, cr, fg);
                } else {
                    float halfH = s * 0.21f;
                    float leftX = cx - s * 0.125f;
                    float rightX = cx + s * 0.235f;
                    tri.reset();
                    tri.moveTo(leftX, cy - halfH);
                    tri.lineTo(rightX, cy);
                    tri.lineTo(leftX, cy + halfH);
                    tri.close();
                    canvas.drawPath(tri, fg);
                }
            }

            @Override
            public void setAlpha(int alpha) {
                bg.setAlpha(alpha);
                fg.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                bg.setColorFilter(colorFilter);
                fg.setColorFilter(colorFilter);
            }
        };
    }

    /** Soft-gradient circular user silhouette avatar badge with clean crisp rim. */
    static Drawable avatarSilhouette(boolean darkMode) {
        final int topBg = darkMode ? 0xFF334155 : 0xFFE1E7F0;
        final int botBg = darkMode ? 0xFF1F2A3A : 0xFFCED6E2;
        final int fgColor = darkMode ? 0xFF94A3B8 : 0xFFFFFFFF;
        final int rimColor = darkMode ? 0x33FFFFFF : 0xCCFFFFFF;
        return new VectorDrawable() {
            private final Paint bg = fillPaint(botBg);
            private final Paint fg = fillPaint(fgColor);
            private final Paint rim = strokePaint(rimColor);
            private final Path clip = new Path();
            private final RectF shoulders = new RectF();
            private float lastSize = -1f;

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                if (s <= 0f) return;
                float cx = b.exactCenterX();
                float cy = b.exactCenterY();
                float r = s * 0.5f;

                if (Math.abs(s - lastSize) > 0.5f) {
                    lastSize = s;
                    bg.setShader(new LinearGradient(cx, cy - r, cx, cy + r,
                        topBg, botBg, Shader.TileMode.CLAMP));
                }
                canvas.drawCircle(cx, cy, r, bg);
                int save = canvas.save();
                clip.reset();
                clip.addCircle(cx, cy, r, Path.Direction.CW);
                canvas.clipPath(clip);

                canvas.drawCircle(cx, cy - s * 0.11f, s * 0.17f, fg);
                shoulders.set(cx - s * 0.34f, cy + s * 0.12f, cx + s * 0.34f, cy + s * 0.62f);
                canvas.drawRoundRect(shoulders, s * 0.26f, s * 0.26f, fg);
                canvas.restoreToCount(save);

                rim.setStrokeWidth(Math.max(1f, s * 0.04f));
                canvas.drawCircle(cx, cy, r - rim.getStrokeWidth() * 0.5f, rim);
            }

            @Override
            public void setAlpha(int alpha) {
                bg.setAlpha(alpha);
                fg.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                bg.setColorFilter(colorFilter);
                fg.setColorFilter(colorFilter);
            }
        };
    }

    /** Compact crisp vector glyph for header, side-floating Share orb, and contextual tray chips. */
    static Drawable actionGlyph(int kind, int color) {
        return new VectorDrawable() {
            private final Paint stroke = strokePaint(color);
            private final Paint fill = fillPaint(color);
            private final Path path = new Path();

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                float s = Math.min(b.width(), b.height());
                if (s <= 0f) return;
                float ox = b.left + (b.width() - s) * 0.5f;
                float oy = b.top + (b.height() - s) * 0.5f;
                stroke.setStrokeWidth(Math.max(1.4f, s * 0.105f));
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);

                switch (kind) {
                    case GLYPH_CLOSE:
                        canvas.drawLine(ox + s * 0.26f, oy + s * 0.26f, ox + s * 0.74f, oy + s * 0.74f, stroke);
                        canvas.drawLine(ox + s * 0.74f, oy + s * 0.26f, ox + s * 0.26f, oy + s * 0.74f, stroke);
                        break;
                    case GLYPH_FILTER:
                        path.reset();
                        path.moveTo(ox + s * 0.15f, oy + s * 0.22f);
                        path.lineTo(ox + s * 0.85f, oy + s * 0.22f);
                        path.lineTo(ox + s * 0.58f, oy + s * 0.54f);
                        path.lineTo(ox + s * 0.58f, oy + s * 0.80f);
                        path.lineTo(ox + s * 0.42f, oy + s * 0.72f);
                        path.lineTo(ox + s * 0.42f, oy + s * 0.54f);
                        path.close();
                        canvas.drawPath(path, stroke);
                        break;
                    case GLYPH_VIEW:
                        path.reset();
                        path.moveTo(ox + s * 0.12f, oy + s * 0.50f);
                        path.quadTo(ox + s * 0.50f, oy + s * 0.16f, ox + s * 0.88f, oy + s * 0.50f);
                        path.quadTo(ox + s * 0.50f, oy + s * 0.84f, ox + s * 0.12f, oy + s * 0.50f);
                        path.close();
                        canvas.drawPath(path, stroke);
                        canvas.drawCircle(ox + s * 0.50f, oy + s * 0.50f, s * 0.11f, fill);
                        break;
                    case GLYPH_SHARE:
                        // Crisp Zalo-style curved forward/share arrow
                        path.reset();
                        path.moveTo(ox + s * 0.56f, oy + s * 0.20f);
                        path.lineTo(ox + s * 0.84f, oy + s * 0.46f);
                        path.lineTo(ox + s * 0.56f, oy + s * 0.72f);
                        canvas.drawPath(path, stroke);
                        path.reset();
                        path.moveTo(ox + s * 0.18f, oy + s * 0.78f);
                        path.quadTo(ox + s * 0.22f, oy + s * 0.46f, ox + s * 0.80f, oy + s * 0.46f);
                        canvas.drawPath(path, stroke);
                        break;
                    case GLYPH_NOTE:
                        // Crisp pencil-in-note glyph
                        path.reset();
                        path.moveTo(ox + s * 0.22f, oy + s * 0.78f);
                        path.lineTo(ox + s * 0.30f, oy + s * 0.56f);
                        path.lineTo(ox + s * 0.68f, oy + s * 0.18f);
                        path.lineTo(ox + s * 0.82f, oy + s * 0.32f);
                        path.lineTo(ox + s * 0.44f, oy + s * 0.70f);
                        path.close();
                        canvas.drawPath(path, stroke);
                        break;
                    case GLYPH_DELETE:
                        // Crisp minimal trash can
                        canvas.drawLine(ox + s * 0.20f, oy + s * 0.28f, ox + s * 0.80f, oy + s * 0.28f, stroke);
                        canvas.drawLine(ox + s * 0.38f, oy + s * 0.18f, ox + s * 0.62f, oy + s * 0.18f, stroke);
                        path.reset();
                        path.moveTo(ox + s * 0.28f, oy + s * 0.28f);
                        path.lineTo(ox + s * 0.32f, oy + s * 0.82f);
                        path.lineTo(ox + s * 0.68f, oy + s * 0.82f);
                        path.lineTo(ox + s * 0.72f, oy + s * 0.28f);
                        canvas.drawPath(path, stroke);
                        break;
                    case GLYPH_MORE:
                    default:
                        float dr = s * 0.085f;
                        float cy = oy + s * 0.50f;
                        canvas.drawCircle(ox + s * 0.24f, cy, dr, fill);
                        canvas.drawCircle(ox + s * 0.50f, cy, dr, fill);
                        canvas.drawCircle(ox + s * 0.76f, cy, dr, fill);
                        break;
                }
            }

            @Override
            public void setAlpha(int alpha) {
                stroke.setAlpha(alpha);
                fill.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                stroke.setColorFilter(colorFilter);
                fill.setColorFilter(colorFilter);
            }
        };
    }

    private static Paint fillPaint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        return p;
    }

    private static Paint strokePaint(int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(color);
        return p;
    }

    private abstract static class VectorDrawable extends Drawable {
        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
