package dev.jason.gboardpatches.extension.secondtoolbar;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Icon;
import android.util.DisplayMetrics;

/** Monochrome icon for the "Second Toolbar Row" toggle Access Point. */
public final class GboardSecondToolbarToggleIcon {
    private static final float ICON_SIZE_DP = 24f, VIEWPORT_24 = 24f;

    private GboardSecondToolbarToggleIcon() {}

    public static Icon createIcon(Context context) {
        if (context == null) return null;
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        Bitmap bitmap = renderBitmap(Math.max(1, Math.round(ICON_SIZE_DP * metrics.density)), metrics.densityDpi);
        return bitmap == null ? null : Icon.createWithBitmap(bitmap);
    }

    public static Bitmap renderBitmap(int sizePx, int densityDpi) {
        if (sizePx <= 0) return null;
        try {
            Bitmap bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
            if (densityDpi > 0) bitmap.setDensity(densityDpi);
            Canvas canvas = new Canvas(bitmap);
            float s = sizePx / VIEWPORT_24, r = 2.2f * s;
            Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(1.9f * s);
            stroke.setColor(Color.WHITE);
            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(Color.WHITE);
            canvas.drawRoundRect(new RectF(3.4f * s, 4.4f * s, 20.6f * s, 10.2f * s), r, r, stroke);
            canvas.drawRoundRect(new RectF(2.5f * s, 13.2f * s, 21.5f * s, 19.8f * s), r, r, fill);
            return bitmap;
        } catch (RuntimeException ignored) {
            return null;
        }
    }
}
