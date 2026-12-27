package app.jumpjump.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

import static app.jumpjump.extension.ModChangelogSplash.dp;

final class BrandIcons {
    private BrandIcons() {
    }

    static Drawable github(Context context, int sizeDp, int color) {
        return new VectorDrawable24(dp(context, sizeDp), color, false);
    }

    static Drawable telegram(Context context, int sizeDp) {
        return new VectorDrawable24(dp(context, sizeDp), 0xFF29A9EB, true);
    }

    private static final class VectorDrawable24 extends Drawable {
        private final int size;
        private final int color;
        private final boolean telegram;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        VectorDrawable24(int size, int color, boolean telegram) {
            this.size = size;
            this.color = color;
            this.telegram = telegram;
            setBounds(0, 0, size, size);
            buildPath();
        }

        private void buildPath() {
            float s = size / 24f;
            path.reset();
            if (telegram) {
                // Classic Telegram paper-plane glyph inside a 24x24 circle.
                path.moveTo(17.91f * s, 7.62f * s);
                path.lineTo(15.65f * s, 18.27f * s);
                path.cubicTo(15.48f * s, 19.02f * s, 15.03f * s, 19.20f * s, 14.40f * s, 18.85f * s);
                path.lineTo(10.95f * s, 16.31f * s);
                path.lineTo(9.29f * s, 17.91f * s);
                path.cubicTo(9.10f * s, 18.10f * s, 8.95f * s, 18.25f * s, 8.59f * s, 18.25f * s);
                path.lineTo(8.84f * s, 14.74f * s);
                path.lineTo(15.22f * s, 8.98f * s);
                path.cubicTo(15.50f * s, 8.73f * s, 15.16f * s, 8.59f * s, 14.79f * s, 8.84f * s);
                path.lineTo(6.91f * s, 13.80f * s);
                path.lineTo(3.51f * s, 12.74f * s);
                path.cubicTo(2.77f * s, 12.51f * s, 2.76f * s, 12.00f * s, 3.67f * s, 11.65f * s);
                path.lineTo(16.95f * s, 6.53f * s);
                path.cubicTo(17.56f * s, 6.30f * s, 18.10f * s, 6.67f * s, 17.91f * s, 7.62f * s);
                path.close();
            } else {
                // GitHub Invertocat mark (24x24 viewBox, centered with even-odd clarity).
                path.moveTo(12.0f * s, 1.5f * s);
                path.cubicTo(6.20f * s, 1.5f * s, 1.5f * s, 6.20f * s, 1.5f * s, 12.0f * s);
                path.cubicTo(1.5f * s, 16.64f * s, 4.51f * s, 20.57f * s, 8.68f * s, 21.96f * s);
                path.cubicTo(9.21f * s, 22.06f * s, 9.40f * s, 21.73f * s, 9.40f * s, 21.45f * s);
                path.cubicTo(9.40f * s, 21.20f * s, 9.39f * s, 20.54f * s, 9.39f * s, 19.66f * s);
                path.cubicTo(6.46f * s, 20.30f * s, 5.85f * s, 18.25f * s, 5.85f * s, 18.25f * s);
                path.cubicTo(5.37f * s, 17.03f * s, 4.68f * s, 16.71f * s, 4.68f * s, 16.71f * s);
                path.cubicTo(3.72f * s, 16.06f * s, 4.75f * s, 16.07f * s, 4.75f * s, 16.07f * s);
                path.cubicTo(5.81f * s, 16.14f * s, 6.36f * s, 17.16f * s, 6.36f * s, 17.16f * s);
                path.cubicTo(7.30f * s, 18.77f * s, 8.83f * s, 18.30f * s, 9.43f * s, 18.03f * s);
                path.cubicTo(9.53f * s, 17.35f * s, 9.80f * s, 16.88f * s, 10.10f * s, 16.62f * s);
                path.cubicTo(7.77f * s, 16.35f * s, 5.31f * s, 15.45f * s, 5.31f * s, 11.43f * s);
                path.cubicTo(5.31f * s, 10.28f * s, 5.72f * s, 9.34f * s, 6.39f * s, 8.61f * s);
                path.cubicTo(6.28f * s, 8.34f * s, 5.92f * s, 7.27f * s, 6.49f * s, 5.83f * s);
                path.cubicTo(6.49f * s, 5.83f * s, 7.38f * s, 5.55f * s, 9.38f * s, 6.91f * s);
                path.cubicTo(10.22f * s, 6.67f * s, 11.11f * s, 6.56f * s, 12.0f * s, 6.55f * s);
                path.cubicTo(12.89f * s, 6.56f * s, 13.78f * s, 6.67f * s, 14.62f * s, 6.91f * s);
                path.cubicTo(16.62f * s, 5.55f * s, 17.50f * s, 5.83f * s, 17.50f * s, 5.83f * s);
                path.cubicTo(18.08f * s, 7.27f * s, 17.71f * s, 8.34f * s, 17.61f * s, 8.61f * s);
                path.cubicTo(18.28f * s, 9.34f * s, 18.69f * s, 10.28f * s, 18.69f * s, 11.43f * s);
                path.cubicTo(18.69f * s, 15.46f * s, 16.23f * s, 16.35f * s, 13.89f * s, 16.61f * s);
                path.cubicTo(14.27f * s, 16.94f * s, 14.60f * s, 17.58f * s, 14.60f * s, 18.56f * s);
                path.cubicTo(14.60f * s, 19.97f * s, 14.59f * s, 21.11f * s, 14.59f * s, 21.45f * s);
                path.cubicTo(14.59f * s, 21.74f * s, 14.78f * s, 22.07f * s, 15.32f * s, 21.96f * s);
                path.cubicTo(19.49f * s, 20.57f * s, 22.5f * s, 16.64f * s, 22.5f * s, 12.0f * s);
                path.cubicTo(22.5f * s, 6.20f * s, 17.80f * s, 1.5f * s, 12.0f * s, 1.5f * s);
                path.close();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            paint.setStyle(Paint.Style.FILL);
            if (telegram) {
                float r = size * 0.5f;
                paint.setColor(color);
                canvas.drawCircle(r, r, r, paint);
                canvas.save();
                // Slightly nudge paper plane left/down for optical centering inside the circle.
                canvas.translate(size * 0.03f, -size * 0.01f);
                paint.setColor(0xFFFFFFFF);
                canvas.drawPath(path, paint);
                canvas.restore();
            } else {
                paint.setColor(color);
                canvas.drawPath(path, paint);
            }
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
