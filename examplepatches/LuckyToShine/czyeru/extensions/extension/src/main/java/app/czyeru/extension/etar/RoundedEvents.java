package app.czyeru.extension.etar;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;

/**
 * Draws Etar's event rectangles with rounded corners. The patch sends the Canvas.drawRect calls of the
 * day, week and month views here, so the rectangle, paint and style (filled or outlined) stay Etar's.
 */
@SuppressWarnings("unused")
public final class RoundedEvents {
    /** Corner radius in dp, small enough to keep short events readable. */
    private static final float RADIUS_DP = 6f;

    private RoundedEvents() {
    }

    public static void drawRect(Canvas canvas, Rect rect, Paint paint) {
        float radius = Math.min(
                RADIUS_DP * Resources.getSystem().getDisplayMetrics().density,
                Math.min(rect.width(), rect.height()) / 2f);
        // Etar turns anti-aliasing off for sharp rectangles; curves need it on.
        boolean antiAlias = paint.isAntiAlias();
        paint.setAntiAlias(true);
        canvas.drawRoundRect(rect.left, rect.top, rect.right, rect.bottom, radius, radius, paint);
        paint.setAntiAlias(antiAlias);
    }
}
