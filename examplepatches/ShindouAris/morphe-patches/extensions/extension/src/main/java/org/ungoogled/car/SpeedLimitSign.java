package org.ungoogled.car;

import android.content.res.AssetManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;

/** Speed-limit sign shared by the phone and Android Auto overlays. */
final class SpeedLimitSign {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final boolean integrated;

    /** V3 uses full-width, unoutlined numerals even on the smaller upcoming sign. */
    SpeedLimitSign() {
        integrated = true;
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.DEFAULT_BOLD);
        paint.setFontFeatureSettings("tnum");
    }

    SpeedLimitSign(AssetManager assets) {
        integrated = false;
        Typeface face = null;
        try {
            face = Typeface.createFromAsset(assets, "ungoogled/waze/fonts/TGL_0-1451Eng.ttf");
        } catch (RuntimeException ignored) { }
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(face == null ? Typeface.DEFAULT_BOLD : face);
        paint.setTextScaleX(face == null ? 1f : 1.16f);
    }

    void draw(Canvas canvas, float left, float top, float diameter, int limit) {
        float radius = diameter / 2, cx = left + radius, cy = top + radius;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFE6261F);
        canvas.drawCircle(cx, cy, radius, paint);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, radius * 0.79f, paint);

        String text = limit >= 10 ? String.valueOf(limit) : "--";
        paint.setColor(Color.BLACK);
        if (integrated) {
            paint.setTextSize(diameter * (text.length() >= 3 ? 0.37f : 0.46f));
        } else {
            float size = diameter * 0.43f;
            paint.setTextSize(text.length() >= 3 ? size * 0.85f : size);
            paint.setStyle(Paint.Style.FILL_AND_STROKE);
            paint.setStrokeWidth(size * 0.035f);
        }
        canvas.drawText(text, cx, cy - (paint.ascent() + paint.descent()) / 2, paint);
    }
}
