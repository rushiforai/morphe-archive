package oto.navigation;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

final class LayoutPreview extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean floatingNavigation;
    private final boolean floatingPlayer;
    private final int surface;
    private final int primary;
    private final int artwork;
    private final int ink;
    private final int mutedInk;
    private final int barSurface;

    LayoutPreview(Context context, boolean floatingNavigation, boolean floatingPlayer,
                  int surface, int primary, int onSurface) {
        super(context);
        this.floatingNavigation = floatingNavigation;
        this.floatingPlayer = floatingPlayer;
        this.surface = surface;
        this.primary = primary;
        artwork = translucent(primary, 100);
        ink = translucent(onSurface, 155);
        mutedInk = translucent(onSurface, 78);
        barSurface = translucent(onSurface, 28);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(surface);
        canvas.save();
        if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) {
            canvas.translate(getWidth(), 0);
            canvas.scale(-1, 1);
        }
        canvas.scale(getWidth() / 108f, getHeight() / 180f);

        drawShape(canvas, 11, 12, 49, 18, 3, ink);
        for (int row = 0; row < 5; row++) {
            int y = 28 + row * 20;
            drawShape(canvas, 11, y, 25, y + 14, 3, artwork);
            drawShape(canvas, 31, y + 2, 78, y + 5, 1.5f, ink);
            drawShape(canvas, 31, y + 9, 61, y + 12, 1.5f, mutedInk);
        }

        int playerBottom = floatingNavigation ? 149 : 153;
        int playerLeft = floatingPlayer ? 7 : 0;
        drawShape(canvas, playerLeft, playerBottom - 22, 108 - playerLeft, playerBottom,
                floatingPlayer ? 11 : 0, artwork);
        drawShape(canvas, playerLeft + 5, playerBottom - 18, playerLeft + 19, playerBottom - 4,
                floatingPlayer ? 4 : 1, primary);
        drawShape(canvas, playerLeft + 24, playerBottom - 15, playerLeft + 53, playerBottom - 12, 1.5f, ink);
        drawShape(canvas, playerLeft + 24, playerBottom - 9, playerLeft + 42, playerBottom - 6, 1.5f, mutedInk);
        drawShape(canvas, 88 - playerLeft, playerBottom - 15, 90 - playerLeft, playerBottom - 7, 1, ink);
        drawShape(canvas, 92 - playerLeft, playerBottom - 15, 94 - playerLeft, playerBottom - 7, 1, ink);

        int navigationLeft = floatingNavigation ? 7 : 0;
        int navigationBottom = floatingNavigation ? 174 : 180;
        drawShape(canvas, navigationLeft, 153, 108 - navigationLeft, navigationBottom,
                floatingNavigation ? 11 : 0, barSurface);
        int iconTop = floatingNavigation ? 160 : 158;
        drawShape(canvas, 15, iconTop - 2, 31, iconTop + 9, 5, artwork);
        for (int tab = 0; tab < 4; tab++) {
            int x = 20 + tab * 21;
            drawShape(canvas, x, iconTop, x + 6, iconTop + 6, 2, tab == 0 ? primary : ink);
            if (!floatingNavigation) drawShape(canvas, x - 2, 169, x + 8, 171, 1, mutedInk);
        }
        canvas.restore();
    }

    private void drawShape(Canvas canvas, float left, float top, float right, float bottom,
                           float radius, int color) {
        paint.setColor(color);
        canvas.drawRoundRect(left, top, right, bottom, radius, radius, paint);
    }

    private static int translucent(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
