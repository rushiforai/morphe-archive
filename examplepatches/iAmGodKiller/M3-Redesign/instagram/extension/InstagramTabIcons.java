package app.morphe.extension.instagram.patches.savedtab;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Crisp hardware-accelerated vector tab icons for Instagram's bottom tab bar:
 * - {@link SavedBookmarkDrawable}: 24dp x 24dp bookmark outline / filled icon.
 * - {@link ProfilePersonDrawable}: 24dp x 24dp person outline / filled icon matching our YouTube icon geometry.
 */
final class InstagramTabIcons {

    private InstagramTabIcons() {
    }

    static final class SavedBookmarkDrawable extends Drawable {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int intrinsicPx;
        private boolean selectedState;

        SavedBookmarkDrawable(float density) {
            this.intrinsicPx = Math.max(1, Math.round(24f * density));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xFFF5F5F5);
        }

        void setColor(int color) {
            if (paint.getColor() != color) {
                paint.setColor(color);
                invalidateSelf();
            }
        }

        void setSelectedState(boolean selected) {
            if (this.selectedState != selected) {
                this.selectedState = selected;
                invalidateSelf();
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicPx;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            int bw = bounds.width();
            int bh = bounds.height();
            if (bw <= 0 || bh <= 0) return;

            float size = Math.min(bw, bh);
            float scale = size / 24f;
            float ox = bounds.left + (bw - size) * 0.5f;
            float oy = bounds.top + (bh - size) * 0.5f;

            paint.setStyle(selectedState ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            paint.setStrokeWidth(2.1f * scale);

            float left = ox + 4.4f * scale;
            float right = ox + 19.6f * scale;
            float top = oy + 3.0f * scale;
            float bottom = oy + 20.8f * scale;
            float corner = 1.8f * scale;
            float midX = ox + 12.0f * scale;
            float notchY = oy + 15.2f * scale;

            path.reset();
            path.moveTo(left + corner, top);
            path.lineTo(right - corner, top);
            path.quadTo(right, top, right, top + corner);
            path.lineTo(right, bottom);
            path.lineTo(midX, notchY);
            path.lineTo(left, bottom);
            path.lineTo(left, top + corner);
            path.quadTo(left, top, left + corner, top);
            path.close();

            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static final class ProfilePersonDrawable extends Drawable {

        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path torsoPath = new Path();
        private final int intrinsicPx;
        private boolean selectedState;
        private int color = 0xFFF5F5F5;
        @Nullable
        private ColorFilter currentColorFilter;

        ProfilePersonDrawable(float density) {
            this.intrinsicPx = Math.max(1, Math.round(24f * density));
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
            strokePaint.setColor(color);
            fillPaint.setColor(color);
        }

        boolean setColorAndCheck(int newColor) {
            if (this.color != newColor) {
                this.color = newColor;
                strokePaint.setColor(newColor);
                fillPaint.setColor(newColor);
                invalidateSelf();
                return true;
            }
            return false;
        }

        boolean setSelectedStateAndCheck(boolean selected) {
            if (this.selectedState != selected) {
                this.selectedState = selected;
                invalidateSelf();
                return true;
            }
            return false;
        }

        boolean setColorFilterAndCheck(@Nullable ColorFilter colorFilter) {
            if (this.currentColorFilter != colorFilter) {
                setColorFilter(colorFilter);
                return true;
            }
            return false;
        }

        @Override
        public int getIntrinsicWidth() {
            return intrinsicPx;
        }

        @Override
        public int getIntrinsicHeight() {
            return intrinsicPx;
        }

        private static void buildTorsoBowlPath(
                Path path,
                float left,
                float top,
                float right,
                float bottom,
                float scale
        ) {
            float w = right - left;
            float h = bottom - top;
            float cx = (left + right) * 0.5f;
            float shoulderR = Math.min(w * 0.215f, h * 0.39f);
            float sideMidY = top + shoulderR;

            path.reset();
            path.moveTo((left + shoulderR) * scale, top * scale);
            path.lineTo((right - shoulderR) * scale, top * scale);
            path.cubicTo(
                    (right - shoulderR * 0.38f) * scale, top * scale,
                    right * scale, (top + shoulderR * 0.40f) * scale,
                    right * scale, sideMidY * scale
            );
            path.cubicTo(
                    right * scale, (sideMidY + (bottom - sideMidY) * 0.62f) * scale,
                    (cx + (right - cx) * 0.56f) * scale, bottom * scale,
                    cx * scale, bottom * scale
            );
            path.cubicTo(
                    (cx - (cx - left) * 0.56f) * scale, bottom * scale,
                    left * scale, (sideMidY + (bottom - sideMidY) * 0.62f) * scale,
                    left * scale, sideMidY * scale
            );
            path.cubicTo(
                    left * scale, (top + shoulderR * 0.40f) * scale,
                    (left + shoulderR * 0.38f) * scale, top * scale,
                    (left + shoulderR) * scale, top * scale
            );
            path.close();
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            int bw = bounds.width();
            int bh = bounds.height();
            if (bw <= 0 || bh <= 0) return;

            float size = Math.min(bw, bh);
            float scale = size / 24f;
            float ox = bounds.left + (bw - size) * 0.5f;
            float oy = bounds.top + (bh - size) * 0.5f;

            canvas.save();
            canvas.translate(ox, oy);

            // Identical outer silhouette to our YouTube profile icon (24x24 grid):
            final float cx = 12.0f;
            final float headCy = 6.90f;
            final float headR = 4.10f;
            final float tLeft = 3.50f;
            final float tTop = 12.85f;
            final float tRight = 20.50f;
            final float tBottom = 21.20f;

            if (selectedState) {
                canvas.drawCircle(cx * scale, headCy * scale, headR * scale, fillPaint);
                buildTorsoBowlPath(torsoPath, tLeft, tTop, tRight, tBottom, scale);
                canvas.drawPath(torsoPath, fillPaint);
            } else {
                // Calibrated to Instagram's ~2.0dp nav-bar stroke weight while keeping exact outer bounds.
                final float strokeDp = 2.0f;
                final float half = strokeDp * 0.5f;
                strokePaint.setStrokeWidth(strokeDp * scale);

                canvas.drawCircle(cx * scale, headCy * scale, (headR - half) * scale, strokePaint);
                buildTorsoBowlPath(
                        torsoPath,
                        tLeft + half,
                        tTop + half,
                        tRight - half,
                        tBottom - half,
                        scale
                );
                canvas.drawPath(torsoPath, strokePaint);
            }

            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            strokePaint.setAlpha(alpha);
            fillPaint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
            this.currentColorFilter = colorFilter;
            strokePaint.setColorFilter(colorFilter);
            fillPaint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
