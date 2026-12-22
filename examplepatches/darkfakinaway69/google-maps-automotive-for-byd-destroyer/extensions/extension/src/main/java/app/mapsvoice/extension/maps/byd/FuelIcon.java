package app.mapsvoice.extension.maps.byd;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.style.ReplacementSpan;

/**
 * A plain fuel pump in the text's own colour and size (owner, 2026-12-20: the coloured pump emoji was too busy), drawn
 * from Maps' own Material icon (local_gas_station). Covers [FALLBACK], which shows instead where the text loses its spans
 * or Maps lacks the icon: the pump character, asked for in its plain text form.
 */
final class FuelIcon extends ReplacementSpan {
    static final String FALLBACK = "\u26FD\uFE0E";
    private static final String[] NAMES = {
            "quantum_gm_ic_local_gas_station_black_24", "gs_local_gas_station_fill1_vd_theme_24",
    };
    private static volatile Drawable icon;
    private static volatile boolean looked;

    private static Drawable icon() {
        if (looked) return icon;
        looked = true;
        try {
            Context c = BydCar.context();
            if (c == null) return null;
            for (String name : NAMES) {
                int id = c.getResources().getIdentifier(name, "drawable", c.getPackageName());
                if (id != 0) {
                    Drawable d = c.getDrawable(id);
                    if (d != null) return icon = d.mutate();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** The icon's side: about the height of the text's capitals and digits, a little more. */
    private static int side(Paint paint) {
        return Math.round(paint.getTextSize() * 0.95f);
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt fm) {
        if (icon() == null) return Math.round(paint.measureText(text, start, end));
        return side(paint);
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
        Drawable d = icon();
        if (d == null) {
            canvas.drawText(text, start, end, x, y, paint);
            return;
        }
        int side = side(paint);
        // Centred on the digits: between the baseline and the top of the capitals (about 0.72 of the size above it).
        float middle = y - paint.getTextSize() * 0.36f;
        int t = Math.round(middle - side / 2f);
        synchronized (FuelIcon.class) {
            d.setBounds(Math.round(x), t, Math.round(x) + side, t + side);
            d.setColorFilter(paint.getColor(), PorterDuff.Mode.SRC_IN);
            d.draw(canvas);
        }
    }
}
