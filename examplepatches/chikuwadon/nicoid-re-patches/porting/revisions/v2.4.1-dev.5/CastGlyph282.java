package e.e.a;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Cast artwork on the shared player icon's 24-unit viewport. */
public final class CastGlyph282 {
    private CastGlyph282() {}

    public static void draw(Canvas canvas, Paint paint) {
        canvas.drawLine(3, 5, 22, 5, paint);
        canvas.drawLine(22, 5, 22, 19, paint);
        canvas.drawLine(22, 19, 15, 19, paint);
        canvas.drawLine(3, 5, 3, 8, paint);
        canvas.drawArc(-7, 9, 13, 29, 270, 90, false, paint);
        canvas.drawArc(-3, 13, 9, 25, 270, 90, false, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(3, 19, 1.2f, paint);
    }
}
