package app.southstar21.extension.instagram.liquidglass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

/** One of the garage's small line icons, as a view that it fills. */
final class GarageGlyph extends View {
    private final String kind;
    private final int color;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    GarageGlyph(Context context, String kind, int color) {
        super(context);
        this.kind = kind;
        this.color = color;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        drawGlyph(canvas, paint, kind, 0, 0, Math.min(getWidth(), getHeight()), color);
    }

    /** Drawn in a 24 unit box. */
    private static void drawGlyph(Canvas canvas, Paint paint, String kind, float left, float top, float size, int color) {
        canvas.save();
        canvas.translate(left, top);
        canvas.scale(size / 24f, size / 24f);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        Path p = new Path();
        switch (kind) {
            case "check":
                p.moveTo(5, 12.5f);
                p.lineTo(10, 17);
                p.lineTo(19, 7);
                break;
            case "share":
                p.moveTo(12, 3);
                p.lineTo(12, 15);
                p.moveTo(7.5f, 7.5f);
                p.lineTo(12, 3);
                p.lineTo(16.5f, 7.5f);
                p.moveTo(7, 11);
                p.lineTo(5, 11);
                p.lineTo(5, 20);
                p.lineTo(19, 20);
                p.lineTo(19, 11);
                p.lineTo(17, 11);
                break;
            case "plus":
                p.moveTo(12, 5);
                p.lineTo(12, 19);
                p.moveTo(5, 12);
                p.lineTo(19, 12);
                break;
            case "compare": // a stage split down its middle, one half filled
                p.addRoundRect(new RectF(4, 5, 20, 19), 4, 4, Path.Direction.CW);
                canvas.drawPath(p, paint);
                p.reset();
                paint.setStyle(Paint.Style.FILL);
                p.addRoundRect(new RectF(12, 5, 20, 19), new float[]{0, 0, 4, 4, 4, 4, 0, 0}, Path.Direction.CW);
                break;
            case "copy":
                p.addRoundRect(new RectF(8, 8, 20, 20), 3, 3, Path.Direction.CW);
                p.moveTo(16, 8);
                p.lineTo(16, 4);
                p.lineTo(4, 4);
                p.lineTo(4, 16);
                p.lineTo(8, 16);
                break;
            case "pencil":
                p.moveTo(5, 19);
                p.lineTo(6, 15);
                p.lineTo(16, 5);
                p.lineTo(19, 8);
                p.lineTo(9, 18);
                p.close();
                break;
            case "trash":
                p.moveTo(4.5f, 7);
                p.lineTo(19.5f, 7);
                p.moveTo(9.5f, 7);
                p.lineTo(9.5f, 4.5f);
                p.lineTo(14.5f, 4.5f);
                p.lineTo(14.5f, 7);
                p.moveTo(6.5f, 7);
                p.lineTo(7.5f, 19.5f);
                p.lineTo(16.5f, 19.5f);
                p.lineTo(17.5f, 7);
                p.moveTo(10.5f, 11);
                p.lineTo(10.5f, 16);
                p.moveTo(13.5f, 11);
                p.lineTo(13.5f, 16);
                break;
            case "paste":
                p.addRoundRect(new RectF(5, 5, 19, 21), 3, 3, Path.Direction.CW);
                canvas.drawPath(p, paint);
                p.reset();
                paint.setStyle(Paint.Style.FILL);
                p.addRoundRect(new RectF(9, 3, 15, 7), 1.5f, 1.5f, Path.Direction.CW);
                break;
            case "dots":
                paint.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 3; i++) p.addCircle(6 + 6 * i, 12, 1.8f, Path.Direction.CW);
                break;
            case "send":
                p.moveTo(4, 12);
                p.lineTo(20, 5);
                p.lineTo(14, 21);
                p.lineTo(11, 15);
                p.close();
                break;
            default:
                break;
        }
        canvas.drawPath(p, paint);
        canvas.restore();
        paint.setStyle(Paint.Style.FILL);
    }

    /** A circle half filled: the stage's dark or light mode. */
    static final class HalfMoon extends android.graphics.drawable.Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF oval = new RectF();

        HalfMoon(int color) {
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float s = b.width() / 24f;
            canvas.save();
            canvas.translate(b.left, b.top);
            canvas.scale(s, s);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2f);
            canvas.drawCircle(12, 12, 8.5f, paint);
            paint.setStyle(Paint.Style.FILL);
            oval.set(3.5f, 3.5f, 20.5f, 20.5f);
            canvas.drawArc(oval, 90, 180, true, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }

}
