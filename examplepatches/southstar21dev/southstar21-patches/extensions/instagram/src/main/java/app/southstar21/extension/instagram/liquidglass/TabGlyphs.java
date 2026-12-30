package app.southstar21.extension.instagram.liquidglass;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/** Simple versions of Instagram's tab icons in a 24 by 24 box, for the previews and the style cards. */
final class TabGlyphs {
    private TabGlyphs() {
    }

    /**
     * @param paint in the icon's color, with round caps and joins; its style and width are set here
     * @param type  {@link ExpressivePainter#HOME} to {@link ExpressivePainter#SEARCH}, or someone
     *              without a profile picture
     */
    static void draw(Canvas canvas, Paint paint, Path path, RectF rect, int type, boolean selected) {
        paint.setStrokeWidth(2f);
        paint.setStyle(selected ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
        path.reset();
        switch (type) {
            case 0: // Home
                path.moveTo(3f, 10f);
                path.lineTo(12f, 3f);
                path.lineTo(21f, 10f);
                path.lineTo(21f, 20f);
                path.lineTo(15f, 20f);
                path.lineTo(15f, 14f);
                path.lineTo(9f, 14f);
                path.lineTo(9f, 20f);
                path.lineTo(3f, 20f);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case 1: // Reels
                paint.setStyle(Paint.Style.STROKE);
                rect.set(3f, 3f, 21f, 21f);
                canvas.drawRoundRect(rect, 5f, 5f, paint);
                paint.setStyle(Paint.Style.FILL_AND_STROKE);
                path.moveTo(10f, 8.5f);
                path.lineTo(16f, 12f);
                path.lineTo(10f, 15.5f);
                path.close();
                canvas.drawPath(path, paint);
                break;
            case 2: // Messages
                path.moveTo(21f, 3f);
                path.lineTo(3f, 9.5f);
                path.lineTo(10f, 13f);
                path.lineTo(13.5f, 20.5f);
                path.close();
                canvas.drawPath(path, paint);
                if (!selected) canvas.drawLine(10f, 13f, 21f, 3f, paint);
                break;
            case 3: // Search
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(selected ? 2.8f : 2f);
                canvas.drawCircle(10.5f, 10.5f, 6.5f, paint);
                canvas.drawLine(15.5f, 15.5f, 20.5f, 20.5f, paint);
                break;
            default:
                person(canvas, paint, path, 10f);
        }
    }

    /** Someone without a profile picture, in grey, {@code r} in radius: the previews never show the user's own. */
    static void person(Canvas canvas, Paint paint, Path path, float r) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFB9BDC9);
        canvas.drawCircle(12f, 12f, r, paint);
        paint.setColor(0xFFFFFFFF);
        canvas.drawCircle(12f, 12f - 0.2f * r, 0.36f * r, paint);
        // The shoulders, up to the circle's edge.
        canvas.save();
        path.rewind();
        path.addCircle(12f, 12f, r, Path.Direction.CW);
        canvas.clipPath(path);
        canvas.drawCircle(12f, 12f + 0.98f * r, 0.68f * r, paint);
        canvas.restore();
    }

    /** Instagram's heart: two round halves and a soft point, to stroke with round joins or to fill. */
    static void heart(Path path) {
        path.reset();
        path.moveTo(12f, 7.4f);
        path.cubicTo(10.9f, 5.2f, 9.2f, 4f, 7.2f, 4f);
        path.cubicTo(4.6f, 4f, 2.6f, 6.1f, 2.6f, 8.9f);
        path.cubicTo(2.6f, 13f, 7f, 15.8f, 12f, 20.2f);
        path.cubicTo(17f, 15.8f, 21.4f, 13f, 21.4f, 8.9f);
        path.cubicTo(21.4f, 6.1f, 19.4f, 4f, 16.8f, 4f);
        path.cubicTo(14.8f, 4f, 13.1f, 5.2f, 12f, 7.4f);
        path.close();
    }
}
