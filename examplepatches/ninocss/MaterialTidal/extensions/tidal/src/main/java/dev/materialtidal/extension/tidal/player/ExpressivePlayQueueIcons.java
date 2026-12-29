package dev.materialtidal.extension.tidal.player;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Crisp, anti-aliased vector drawables for the Material 3 Expressive Play Queue &
 * Suggested Tracks sheet (no raster scaling artifacts, dynamic color role support).
 */
final class ExpressivePlayQueueIcons {

    private ExpressivePlayQueueIcons() {
    }

    /** Crisp 6-dot drag handle indicator ("⋮⋮") for reorderable queue rows. */
    static final class DragIndicatorDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        DragIndicatorDrawable(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = Math.max(1.45f, 1.70f * density);
            float colOffset = 2.65f * density;
            float rowStep = 4.9f * density;
            for (int row = -1; row <= 1; row++) {
                float y = cy + row * rowStep;
                canvas.drawCircle(cx - colOffset, y, r, paint);
                canvas.drawCircle(cx + colOffset, y, r, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp 3-dot vertical overflow icon ("⋮") for queue track pills and section headers. */
    static final class MoreVertDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        MoreVertDrawable(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = Math.max(1.5f, 1.8f * density);
            float spacing = 4.8f * density;
            canvas.drawCircle(cx, cy - spacing, r, paint);
            canvas.drawCircle(cx, cy, r, paint);
            canvas.drawCircle(cx, cy + spacing, r, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Morphing horizontal overflow icon ("•••" <-> "×") driven by {@code progress} in [0, 1].
     * Keeps the detached dock button clearly actionable both when closed and when open.
     */
    static final class MoreToCloseDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private float progress;

        MoreToCloseDrawable(float density) {
            this.density = density;
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setColor(int color) {
            if (fillPaint.getColor() != color) {
                fillPaint.setColor(color);
                strokePaint.setColor(color);
                invalidateSelf();
            }
        }

        void setProgress(float p) {
            float clamped = Math.max(0f, Math.min(1f, p));
            if (Math.abs(this.progress - clamped) > 0.002f) {
                this.progress = clamped;
                invalidateSelf();
            }
        }

        float getProgress() {
            return progress;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            int baseColor = fillPaint.getColor();
            int baseAlpha = Color.alpha(baseColor);

            float dotFade = Math.max(0f, 1f - progress * 1.45f);
            if (dotFade > 0.01f) {
                float r = Math.max(1.8f, 2.2f * density);
                float spacing = 6.6f * density * (1f - progress * 0.55f);
                fillPaint.setColor(MaterialYouColorEngine.withAlpha(baseColor, Math.round(baseAlpha * dotFade)));
                canvas.drawCircle(cx - spacing, cy, r, fillPaint);
                canvas.drawCircle(cx, cy, r, fillPaint);
                canvas.drawCircle(cx + spacing, cy, r, fillPaint);
                fillPaint.setColor(baseColor);
            }

            float xAlpha = Math.max(0f, Math.min(1f, (progress - 0.18f) / 0.82f));
            if (xAlpha > 0.01f) {
                float arm = 5.6f * density * (0.65f + 0.35f * xAlpha);
                float rotDeg = (1f - xAlpha) * -35f;
                strokePaint.setStrokeWidth(Math.max(1.9f, 2.3f * density));
                strokePaint.setColor(MaterialYouColorEngine.withAlpha(baseColor, Math.round(baseAlpha * xAlpha)));
                canvas.save();
                canvas.rotate(rotDeg, cx, cy);
                canvas.drawLine(cx - arm, cy - arm, cx + arm, cy + arm, strokePaint);
                canvas.drawLine(cx + arm, cy - arm, cx - arm, cy + arm, strokePaint);
                canvas.restore();
                strokePaint.setColor(baseColor);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            strokePaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            strokePaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp Material 3 rounded Shuffle icon for the queue bottom toolbar. */
    static final class ShuffleDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float density;

        ShuffleDrawable(float density) {
            this.density = density;
            paint.setColor(0xFFFFFFFF);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float s = Math.min(b.width(), b.height());
            float u = s / 24f;
            float ox = b.exactCenterX() - s * 0.5f;
            float oy = b.exactCenterY() - s * 0.5f;
            paint.setStrokeWidth(Math.max(1.6f, 2.05f * density));

            path.reset();
            path.moveTo(ox + 3.5f * u, oy + 17.5f * u);
            path.lineTo(ox + 7.2f * u, oy + 17.5f * u);
            path.cubicTo(ox + 10.6f * u, oy + 17.5f * u, ox + 13.4f * u, oy + 6.5f * u, ox + 16.8f * u, oy + 6.5f * u);
            path.lineTo(ox + 20.2f * u, oy + 6.5f * u);
            canvas.drawPath(path, paint);

            path.reset();
            path.moveTo(ox + 3.5f * u, oy + 6.5f * u);
            path.lineTo(ox + 7.2f * u, oy + 6.5f * u);
            path.lineTo(ox + 9.6f * u, oy + 9.4f * u);
            canvas.drawPath(path, paint);

            path.reset();
            path.moveTo(ox + 14.4f * u, oy + 14.6f * u);
            path.lineTo(ox + 16.8f * u, oy + 17.5f * u);
            path.lineTo(ox + 20.2f * u, oy + 17.5f * u);
            canvas.drawPath(path, paint);

            path.reset();
            path.moveTo(ox + 17.4f * u, oy + 3.6f * u);
            path.lineTo(ox + 20.5f * u, oy + 6.5f * u);
            path.lineTo(ox + 17.4f * u, oy + 9.4f * u);
            canvas.drawPath(path, paint);

            path.reset();
            path.moveTo(ox + 17.4f * u, oy + 14.6f * u);
            path.lineTo(ox + 20.5f * u, oy + 17.5f * u);
            path.lineTo(ox + 17.4f * u, oy + 20.4f * u);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp Material 3 rounded Repeat / Repeat-One icon for the queue bottom toolbar. */
    static final class RepeatDrawable extends Drawable {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final float density;
        private final boolean single;

        RepeatDrawable(float density, boolean single) {
            this.density = density;
            this.single = single;
            strokePaint.setColor(0xFFFFFFFF);
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);

            textPaint.setColor(0xFFFFFFFF);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        }

        void setColor(int color) {
            if (strokePaint.getColor() != color) {
                strokePaint.setColor(color);
                textPaint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float s = Math.min(b.width(), b.height());
            float u = s / 24f;
            float ox = b.exactCenterX() - s * 0.5f;
            float oy = b.exactCenterY() - s * 0.5f;
            strokePaint.setStrokeWidth(Math.max(1.6f, 2.0f * density));

            path.reset();
            path.moveTo(ox + 5.0f * u, oy + 10.6f * u);
            path.lineTo(ox + 5.0f * u, oy + 8.4f * u);
            path.quadTo(ox + 5.0f * u, oy + 6.4f * u, ox + 7.2f * u, oy + 6.4f * u);
            path.lineTo(ox + 19.0f * u, oy + 6.4f * u);
            canvas.drawPath(path, strokePaint);

            path.reset();
            path.moveTo(ox + 16.2f * u, oy + 3.6f * u);
            path.lineTo(ox + 19.3f * u, oy + 6.4f * u);
            path.lineTo(ox + 16.2f * u, oy + 9.2f * u);
            canvas.drawPath(path, strokePaint);

            path.reset();
            path.moveTo(ox + 19.0f * u, oy + 13.4f * u);
            path.lineTo(ox + 19.0f * u, oy + 15.6f * u);
            path.quadTo(ox + 19.0f * u, oy + 17.6f * u, ox + 16.8f * u, oy + 17.6f * u);
            path.lineTo(ox + 5.0f * u, oy + 17.6f * u);
            canvas.drawPath(path, strokePaint);

            path.reset();
            path.moveTo(ox + 7.8f * u, oy + 14.8f * u);
            path.lineTo(ox + 4.7f * u, oy + 17.6f * u);
            path.lineTo(ox + 7.8f * u, oy + 20.4f * u);
            canvas.drawPath(path, strokePaint);

            if (single) {
                textPaint.setTextSize(8.2f * u);
                Paint.FontMetrics fm = textPaint.getFontMetrics();
                float base = b.exactCenterY() - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText("1", b.exactCenterX(), base, textPaint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            textPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            textPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp Material 3 stopwatch / timer icon for Sleep Timer in the queue bottom toolbar. */
    static final class SleepTimerDrawable extends Drawable {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path bodyPath = new Path();
        private final Path cutPath = new Path();
        private final Path handStroke = new Path();
        private final Paint handMeasurePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean filled;
        private int lastW = -1;
        private int lastH = -1;

        SleepTimerDrawable(float density, boolean filled) {
            this.filled = filled;
            fillPaint.setColor(0xFFFFFFFF);
            fillPaint.setStyle(Paint.Style.FILL);
            handMeasurePaint.setStyle(Paint.Style.STROKE);
            handMeasurePaint.setStrokeCap(Paint.Cap.ROUND);
            handMeasurePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (fillPaint.getColor() != color) {
                fillPaint.setColor(color);
                invalidateSelf();
            }
        }

        private void rebuildIfNeeded(Rect b) {
            int w = b.width();
            int h = b.height();
            if (w == lastW && h == lastH) {
                return;
            }
            lastW = w;
            lastH = h;
            float s = Math.min(w, h);
            float u = s / 24f;
            float ox = b.exactCenterX() - s * 0.5f;
            float oy = b.exactCenterY() - s * 0.5f;

            bodyPath.reset();
            bodyPath.addRoundRect(
                    ox + 9.0f * u, oy + 2.0f * u, ox + 15.0f * u, oy + 4.0f * u,
                    1.0f * u, 1.0f * u, Path.Direction.CW);
            bodyPath.addRect(
                    ox + 11.0f * u, oy + 3.6f * u, ox + 13.0f * u, oy + 5.8f * u,
                    Path.Direction.CW);
            float cx = ox + 12.0f * u;
            float cy = oy + 13.4f * u;
            float r = 7.7f * u;
            bodyPath.addCircle(cx, cy, r, Path.Direction.CW);

            cutPath.reset();
            handStroke.reset();
            if (!filled) {
                handStroke.moveTo(cx, cy);
                handStroke.lineTo(cx, cy - 4.3f * u);
                handMeasurePaint.setStrokeWidth(Math.max(1.6f, 2.0f * u));
            } else {
                handStroke.moveTo(cx, cy - 4.4f * u);
                handStroke.lineTo(cx, cy);
                handStroke.lineTo(cx + 3.2f * u, cy + 1.8f * u);
                handMeasurePaint.setStrokeWidth(Math.max(1.7f, 2.1f * u));
            }
            handMeasurePaint.getFillPath(handStroke, cutPath);
            bodyPath.op(cutPath, Path.Op.DIFFERENCE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            rebuildIfNeeded(b);
            canvas.drawPath(bodyPath, fillPaint);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp Material 3 playlist_add icon for "Save as playlist". */
    static final class PlaylistAddDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        PlaylistAddDrawable(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float s = Math.min(b.width(), b.height());
            float u = s / 24f;
            float ox = b.exactCenterX() - s * 0.5f;
            float oy = b.exactCenterY() - s * 0.5f;
            paint.setStrokeWidth(Math.max(1.6f, 2.0f * density));

            canvas.drawLine(ox + 3.2f * u, oy + 6.5f * u, ox + 14.5f * u, oy + 6.5f * u, paint);
            canvas.drawLine(ox + 3.2f * u, oy + 11.5f * u, ox + 14.5f * u, oy + 11.5f * u, paint);
            canvas.drawLine(ox + 3.2f * u, oy + 16.5f * u, ox + 10.5f * u, oy + 16.5f * u, paint);

            float px = ox + 17.5f * u;
            float py = oy + 16.5f * u;
            float arm = 3.2f * u;
            canvas.drawLine(px - arm, py, px + arm, py, paint);
            canvas.drawLine(px, py - arm, px, py + arm, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp M3 staggered 3-bar clear-queue icon ("Clear queue"). */
    static final class ClearQueueDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        ClearQueueDrawable(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float size = Math.min(b.width(), b.height());
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            paint.setStrokeWidth(Math.max(1.6f, 2.0f * density));

            float halfW = size * 0.34f;
            float dy = size * 0.22f;
            float shift = size * 0.08f;
            canvas.drawLine(cx - halfW + shift, cy - dy, cx + halfW + shift, cy - dy, paint);
            canvas.drawLine(cx - halfW, cy, cx + halfW, cy, paint);
            canvas.drawLine(cx - halfW - shift, cy + dy, cx + halfW - shift, cy + dy, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp queue/mix icon for the top-right source pill ("Your Mix"). */
    static final class SourceQueueDrawable extends Drawable {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;

        SourceQueueDrawable(float density) {
            this.density = density;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            strokePaint.setColor(color);
            fillPaint.setColor(color);
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float s = Math.min(b.width(), b.height());
            float left = b.exactCenterX() - s * 0.42f;
            float top = b.exactCenterY() - s * 0.32f;
            strokePaint.setStrokeWidth(Math.max(1.3f, 1.55f * density));

            canvas.drawLine(left, top + s * 0.06f, left + s * 0.56f, top + s * 0.06f, strokePaint);
            canvas.drawLine(left, top + s * 0.30f, left + s * 0.56f, top + s * 0.30f, strokePaint);
            canvas.drawLine(left, top + s * 0.54f, left + s * 0.34f, top + s * 0.54f, strokePaint);

            float noteX = left + s * 0.66f;
            float noteY = top + s * 0.56f;
            float nr = s * 0.12f;
            canvas.drawCircle(noteX, noteY, nr, fillPaint);
            canvas.drawLine(noteX + nr * 0.85f, noteY, noteX + nr * 0.85f, top + s * 0.14f, strokePaint);
            canvas.drawLine(noteX + nr * 0.85f, top + s * 0.14f, noteX + s * 0.24f, top + s * 0.14f, strokePaint);
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp Material 3 circular refresh arrow for the Suggested Tracks header pill. */
    static final class RefreshIconDrawable extends Drawable {
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path arrowPath = new Path();
        private final RectF arcRect = new RectF();
        private final float density;

        RefreshIconDrawable(float density) {
            this.density = density;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (strokePaint.getColor() != color) {
                strokePaint.setColor(color);
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float s = Math.min(b.width(), b.height());
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float r = s * 0.34f;
            strokePaint.setStrokeWidth(Math.max(1.4f, 1.8f * density));

            arcRect.set(cx - r, cy - r, cx + r, cy + r);
            canvas.drawArc(arcRect, -35f, 290f, false, strokePaint);

            // Arrowhead at top-right (-35 deg)
            double rad = Math.toRadians(-35.0);
            float ax = cx + (float) (Math.cos(rad) * r);
            float ay = cy + (float) (Math.sin(rad) * r);
            float wing = s * 0.16f;
            arrowPath.reset();
            arrowPath.moveTo(ax - wing * 0.95f, ay - wing * 0.12f);
            arrowPath.lineTo(ax, ay);
            arrowPath.lineTo(ax + wing * 0.18f, ay - wing * 0.95f);
            canvas.drawPath(arrowPath, strokePaint);
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            strokePaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Crisp Material 3 "+" icon that smoothly switches to a "✓" checkmark on add confirmation. */
    static final class AddToQueueDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path checkPath = new Path();
        private final float density;
        private boolean checked;

        AddToQueueDrawable(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        void setChecked(boolean checked) {
            if (this.checked != checked) {
                this.checked = checked;
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float s = Math.min(b.width(), b.height());
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            paint.setStrokeWidth(Math.max(1.8f, 2.2f * density));

            if (checked) {
                checkPath.reset();
                checkPath.moveTo(cx - s * 0.24f, cy + s * 0.02f);
                checkPath.lineTo(cx - s * 0.06f, cy + s * 0.20f);
                checkPath.lineTo(cx + s * 0.26f, cy - s * 0.16f);
                canvas.drawPath(checkPath, paint);
            } else {
                float arm = s * 0.26f;
                canvas.drawLine(cx - arm, cy, cx + arm, cy, paint);
                canvas.drawLine(cx, cy - arm, cx, cy + arm, paint);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Smooth 3-bar vertical equalizer indicator rendered on the Currently Playing spotlight card.
     * Gently oscillates while playing, rests calmly when paused or when reduced motion is active.
     */
    static final class PlayingEqualizerDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF barRect = new RectF();
        private final float density;
        private ValueAnimator animator;
        private float phase = 0f;
        private boolean playing;
        private boolean reducedMotion;

        PlayingEqualizerDrawable(float density) {
            this.density = density;
            paint.setStyle(Paint.Style.FILL);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        void setReducedMotion(boolean reduced) {
            if (this.reducedMotion != reduced) {
                this.reducedMotion = reduced;
                syncAnimator();
                invalidateSelf();
            }
        }

        void setPlaying(boolean isPlaying) {
            if (this.playing != isPlaying) {
                this.playing = isPlaying;
                syncAnimator();
                invalidateSelf();
            }
        }

        private void syncAnimator() {
            boolean shouldAnimate = playing && !reducedMotion;
            if (shouldAnimate) {
                if (animator == null) {
                    animator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2.0));
                    animator.setDuration(1080L);
                    animator.setRepeatCount(ValueAnimator.INFINITE);
                    animator.setInterpolator(t -> t);
                    animator.addUpdateListener(a -> {
                        phase = (float) a.getAnimatedValue();
                        invalidateSelf();
                    });
                }
                if (!animator.isStarted()) {
                    animator.start();
                }
            } else {
                if (animator != null) {
                    animator.cancel();
                }
                phase = 0f;
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float barW = Math.max(2.2f, 3.0f * density);
            float gap = Math.max(2.0f, 2.7f * density);
            float totalW = barW * 3f + gap * 2f;
            float startX = b.exactCenterX() - totalW * 0.5f;
            float maxH = Math.min(b.height() - 2f, 15.5f * density);
            float minH = 4.5f * density;
            float cy = b.exactCenterY();
            int baseColor = paint.getColor();
            int baseAlpha = Color.alpha(baseColor);

            float[] rest = {0.42f, 0.85f, 0.58f};
            for (int i = 0; i < 3; i++) {
                float frac;
                if (playing && !reducedMotion) {
                    float wave = (float) Math.sin(phase * (1.0f + i * 0.22f) + i * 1.35f);
                    frac = 0.5f + 0.5f * wave;
                } else {
                    frac = playing ? rest[i] : 0.28f;
                }
                float bh = minH + (maxH - minH) * frac;
                float bx = startX + i * (barW + gap);
                barRect.set(bx, cy - bh * 0.5f, bx + barW, cy + bh * 0.5f);
                paint.setColor(MaterialYouColorEngine.withAlpha(
                        baseColor, Math.round(baseAlpha * (playing ? 1f : 0.62f))));
                canvas.drawRoundRect(barRect, barW * 0.5f, barW * 0.5f, paint);
            }
            paint.setColor(baseColor);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * Crisp Material 3 rounded trash / delete icon drawn directly onto a swipe-reveal canvas.
     * {@code lidOpenProgress} in [0, 1] gently lifts and tilts the lid when crossing the delete
     * threshold for tactile visual feedback.
     */
    static void drawTrashDeleteIcon(
            Canvas canvas,
            float cx,
            float cy,
            float sizePx,
            int color,
            float lidOpenProgress
    ) {
        if (canvas == null || sizePx <= 1f) {
            return;
        }
        float u = sizePx / 24f;
        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setColor(color);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(1.8f, 2.15f * u));
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);

        // Tapered rounded bin body
        Path body = new Path();
        body.moveTo(cx - 5.6f * u, cy - 2.6f * u);
        body.lineTo(cx - 4.7f * u, cy + 6.9f * u);
        body.quadTo(cx - 4.5f * u, cy + 8.6f * u, cx - 2.7f * u, cy + 8.6f * u);
        body.lineTo(cx + 2.7f * u, cy + 8.6f * u);
        body.quadTo(cx + 4.5f * u, cy + 8.6f * u, cx + 4.7f * u, cy + 6.9f * u);
        body.lineTo(cx + 5.6f * u, cy - 2.6f * u);
        canvas.drawPath(body, stroke);

        // Two clean vertical slats inside the bin
        canvas.drawLine(cx - 2.0f * u, cy + 0.2f * u, cx - 1.7f * u, cy + 5.6f * u, stroke);
        canvas.drawLine(cx + 2.0f * u, cy + 0.2f * u, cx + 1.7f * u, cy + 5.6f * u, stroke);

        // Lid + top handle (subtly lifts & tilts open past the threshold)
        float open = Math.max(0f, Math.min(1f, lidOpenProgress));
        canvas.save();
        float pivotX = cx - 6.8f * u;
        float pivotY = cy - 5.1f * u;
        canvas.translate(0f, -1.6f * u * open);
        canvas.rotate(-16f * open, pivotX, pivotY);
        canvas.drawLine(cx - 7.4f * u, cy - 5.1f * u, cx + 7.4f * u, cy - 5.1f * u, stroke);
        Path handle = new Path();
        handle.moveTo(cx - 2.8f * u, cy - 5.1f * u);
        handle.lineTo(cx - 2.8f * u, cy - 7.2f * u);
        handle.quadTo(cx - 2.8f * u, cy - 8.3f * u, cx - 1.5f * u, cy - 8.3f * u);
        handle.lineTo(cx + 1.5f * u, cy - 8.3f * u);
        handle.quadTo(cx + 2.8f * u, cy - 8.3f * u, cx + 2.8f * u, cy - 7.2f * u);
        handle.lineTo(cx + 2.8f * u, cy - 5.1f * u);
        canvas.drawPath(handle, stroke);
        canvas.restore();
    }
}
