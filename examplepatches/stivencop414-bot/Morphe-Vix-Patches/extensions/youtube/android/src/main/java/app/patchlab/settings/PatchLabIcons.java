package app.patchlab.settings;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Crisp native Android vector iconography matching PatchLab_menu_21.49.124.html (24x24 viewBox,
 * 1.8 stroke, round caps & joins). Zero emojis, zero external assets required.
 */
public final class PatchLabIcons {

    private PatchLabIcons() {}

    public static Drawable create(Context ctx, String name, int color, int sizeDp) {
        float density = ctx.getResources().getDisplayMetrics().density;
        int px = Math.max(1, Math.round(sizeDp * density));
        return new VectorDrawable(name == null ? "gear" : name, color, px);
    }

    private static final class VectorDrawable extends Drawable {
        private final String name;
        private final int sizePx;
        private final Paint paint;
        private final RectF tmpRect = new RectF();
        private final Path tmpPath = new Path();

        VectorDrawable(String name, int color, int sizePx) {
            this.name = name;
            this.sizePx = sizePx;
            this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            this.paint.setColor(color);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public int getIntrinsicWidth() { return sizePx; }

        @Override
        public int getIntrinsicHeight() { return sizePx; }

        @Override
        public void draw(Canvas c) {
            int w = getBounds().width();
            int h = getBounds().height();
            if (w <= 0 || h <= 0) { w = sizePx; h = sizePx; }
            float sx = w / 24f;
            float sy = h / 24f;
            float s = Math.min(sx, sy);
            c.save();
            c.translate(getBounds().left + (w - 24f * s) * 0.5f, getBounds().top + (h - 24f * s) * 0.5f);
            c.scale(s, s);
            paint.setStrokeWidth(1.85f);

            switch (name) {
                case "palette":
                    c.drawCircle(12f, 12f, 8.8f, paint);
                    c.drawCircle(8.5f, 10.5f, 0.9f, paint);
                    c.drawCircle(11.5f, 7.5f, 0.9f, paint);
                    c.drawCircle(15.2f, 8.5f, 0.9f, paint);
                    c.drawCircle(16.2f, 12.2f, 0.9f, paint);
                    break;
                case "play":
                    c.drawCircle(12f, 12f, 9f, paint);
                    drawTriangle(c, 10f, 8.5f, 15.8f, 12f, 10f, 15.5f);
                    break;
                case "video":
                    tmpRect.set(3f, 5f, 21f, 19f);
                    c.drawRoundRect(tmpRect, 3f, 3f, paint);
                    drawTriangle(c, 10f, 9f, 15f, 12f, 10f, 15f);
                    break;
                case "download":
                    c.drawLine(12f, 4.5f, 12f, 13.5f, paint);
                    c.drawLine(8.5f, 10f, 12f, 13.5f, paint);
                    c.drawLine(15.5f, 10f, 12f, 13.5f, paint);
                    c.drawLine(5.5f, 18.5f, 18.5f, 18.5f, paint);
                    c.drawLine(5.5f, 18.5f, 5.5f, 15.5f, paint);
                    c.drawLine(18.5f, 18.5f, 18.5f, 15.5f, paint);
                    break;
                case "quality":
                    tmpRect.set(3f, 5f, 21f, 19f);
                    c.drawRoundRect(tmpRect, 2.5f, 2.5f, paint);
                    c.drawLine(7f, 9.5f, 7f, 14.5f, paint);
                    c.drawLine(11f, 9.5f, 11f, 14.5f, paint);
                    c.drawLine(7f, 12f, 11f, 12f, paint);
                    c.drawLine(14.5f, 9.5f, 14.5f, 14.5f, paint);
                    tmpRect.set(13f, 9.5f, 18f, 14.5f);
                    c.drawArc(tmpRect, -90f, 180f, false, paint);
                    break;
                case "audio":
                    c.drawLine(5f, 19f, 5f, 11f, paint);
                    c.drawLine(5f, 7f, 5f, 5f, paint);
                    c.drawCircle(5f, 9f, 1.8f, paint);
                    c.drawLine(12f, 19f, 12f, 16f, paint);
                    c.drawLine(12f, 12f, 12f, 5f, paint);
                    c.drawCircle(12f, 14f, 1.8f, paint);
                    c.drawLine(19f, 19f, 19f, 10f, paint);
                    c.drawLine(19f, 6f, 19f, 5f, paint);
                    c.drawCircle(19f, 8f, 1.8f, paint);
                    break;
                case "perf":
                    tmpRect.set(3.5f, 4.5f, 20.5f, 21.5f);
                    c.drawArc(tmpRect, 150f, 240f, false, paint);
                    c.drawLine(12f, 13f, 16.5f, 8.5f, paint);
                    c.drawCircle(12f, 13f, 1.5f, paint);
                    break;
                case "network":
                    tmpRect.set(3f, 6f, 21f, 24f);
                    c.drawArc(tmpRect, 225f, 90f, false, paint);
                    tmpRect.set(6.5f, 9.5f, 17.5f, 20.5f);
                    c.drawArc(tmpRect, 225f, 90f, false, paint);
                    c.drawCircle(12f, 17.5f, 1.2f, paint);
                    break;
                case "filter":
                    tmpPath.rewind();
                    tmpPath.moveTo(3.5f, 4.5f);
                    tmpPath.lineTo(20.5f, 4.5f);
                    tmpPath.lineTo(14f, 12f);
                    tmpPath.lineTo(14f, 19f);
                    tmpPath.lineTo(10f, 20.5f);
                    tmpPath.lineTo(10f, 12f);
                    tmpPath.close();
                    c.drawPath(tmpPath, paint);
                    break;
                case "shorts":
                    tmpRect.set(6.5f, 3.5f, 17.5f, 20.5f);
                    c.drawRoundRect(tmpRect, 4f, 4f, paint);
                    drawTriangle(c, 10.2f, 9.2f, 14.8f, 12f, 10.2f, 14.8f);
                    break;
                case "thumbs":
                    tmpPath.rewind();
                    tmpPath.moveTo(7f, 10f);
                    tmpPath.lineTo(7f, 19f);
                    tmpPath.lineTo(3.5f, 19f);
                    tmpPath.lineTo(3.5f, 10f);
                    tmpPath.close();
                    c.drawPath(tmpPath, paint);
                    tmpPath.rewind();
                    tmpPath.moveTo(7f, 10f);
                    tmpPath.lineTo(11f, 4.5f);
                    tmpPath.lineTo(13.5f, 5.5f);
                    tmpPath.lineTo(12.5f, 10f);
                    tmpPath.lineTo(19.5f, 10f);
                    tmpPath.lineTo(18f, 19f);
                    tmpPath.lineTo(7f, 19f);
                    c.drawPath(tmpPath, paint);
                    break;
                case "sponsor":
                    tmpPath.rewind();
                    tmpPath.moveTo(12f, 3f);
                    tmpPath.lineTo(19.5f, 6.2f);
                    tmpPath.lineTo(19.5f, 12.2f);
                    tmpPath.cubicTo(19.5f, 16.5f, 16.2f, 19.8f, 12f, 21f);
                    tmpPath.cubicTo(7.8f, 19.8f, 4.5f, 16.5f, 4.5f, 12.2f);
                    tmpPath.lineTo(4.5f, 6.2f);
                    tmpPath.close();
                    c.drawPath(tmpPath, paint);
                    c.drawLine(9f, 12f, 11.2f, 14.2f, paint);
                    c.drawLine(11.2f, 14.2f, 15.5f, 9.8f, paint);
                    break;
                case "ai":
                    tmpPath.rewind();
                    tmpPath.moveTo(12f, 3.5f);
                    tmpPath.lineTo(14.3f, 9.7f);
                    tmpPath.lineTo(20.5f, 12f);
                    tmpPath.lineTo(14.3f, 14.3f);
                    tmpPath.lineTo(12f, 20.5f);
                    tmpPath.lineTo(9.7f, 14.3f);
                    tmpPath.lineTo(3.5f, 12f);
                    tmpPath.lineTo(9.7f, 9.7f);
                    tmpPath.close();
                    c.drawPath(tmpPath, paint);
                    break;
                case "privacy":
                    tmpRect.set(5f, 10.5f, 19f, 20.5f);
                    c.drawRoundRect(tmpRect, 2.2f, 2.2f, paint);
                    tmpRect.set(8f, 4.5f, 16f, 14.5f);
                    c.drawArc(tmpRect, 180f, 180f, false, paint);
                    c.drawCircle(12f, 15.5f, 1.3f, paint);
                    break;
                case "backup":
                    tmpRect.set(4f, 4f, 20f, 20f);
                    c.drawRoundRect(tmpRect, 2.5f, 2.5f, paint);
                    c.drawLine(12f, 8f, 12f, 15.5f, paint);
                    c.drawLine(9f, 12.5f, 12f, 15.5f, paint);
                    c.drawLine(15f, 12.5f, 12f, 15.5f, paint);
                    break;
                case "advanced":
                    c.drawLine(8f, 8f, 4f, 12f, paint);
                    c.drawLine(4f, 12f, 8f, 16f, paint);
                    c.drawLine(16f, 8f, 20f, 12f, paint);
                    c.drawLine(20f, 12f, 16f, 16f, paint);
                    c.drawLine(13.5f, 6f, 10.5f, 18f, paint);
                    break;
                case "info":
                    c.drawCircle(12f, 12f, 9f, paint);
                    c.drawLine(12f, 11f, 12f, 16.5f, paint);
                    c.drawCircle(12f, 8f, 0.7f, paint);
                    break;
                case "search":
                    c.drawCircle(10.5f, 10.5f, 6.2f, paint);
                    c.drawLine(15.2f, 15.2f, 20.5f, 20.5f, paint);
                    break;
                case "chevron":
                    c.drawLine(9.5f, 6.5f, 15f, 12f, paint);
                    c.drawLine(15f, 12f, 9.5f, 17.5f, paint);
                    break;
                case "layers":
                    drawDiamond(c, 12f, 7f, 8.5f, 4f);
                    c.drawLine(3.5f, 12f, 12f, 16f, paint);
                    c.drawLine(20.5f, 12f, 12f, 16f, paint);
                    c.drawLine(3.5f, 16.5f, 12f, 20.5f, paint);
                    c.drawLine(20.5f, 16.5f, 12f, 20.5f, paint);
                    break;
                case "repeat":
                    c.drawLine(4f, 7f, 19f, 7f, paint);
                    c.drawLine(16f, 4f, 19f, 7f, paint);
                    c.drawLine(16f, 10f, 19f, 7f, paint);
                    c.drawLine(20f, 17f, 5f, 17f, paint);
                    c.drawLine(8f, 14f, 5f, 17f, paint);
                    c.drawLine(8f, 20f, 5f, 17f, paint);
                    break;
                default:
                    c.drawCircle(12f, 12f, 3.2f, paint);
                    c.drawCircle(12f, 12f, 8.2f, paint);
                    break;
            }
            c.restore();
        }

        private void drawTriangle(Canvas c, float x1, float y1, float x2, float y2, float x3, float y3) {
            tmpPath.rewind();
            tmpPath.moveTo(x1, y1);
            tmpPath.lineTo(x2, y2);
            tmpPath.lineTo(x3, y3);
            tmpPath.close();
            c.drawPath(tmpPath, paint);
        }

        private void drawDiamond(Canvas c, float cx, float cy, float rx, float ry) {
            tmpPath.rewind();
            tmpPath.moveTo(cx, cy - ry);
            tmpPath.lineTo(cx + rx, cy);
            tmpPath.lineTo(cx, cy + ry);
            tmpPath.lineTo(cx - rx, cy);
            tmpPath.close();
            c.drawPath(tmpPath, paint);
        }

        @Override
        public void setAlpha(int alpha) { paint.setAlpha(alpha); }

        @Override
        public void setColorFilter(ColorFilter colorFilter) { paint.setColorFilter(colorFilter); }

        @Override
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
