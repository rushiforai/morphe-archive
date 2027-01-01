package app.voidhack.extension.applemusic.smartplaylist;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistExample.Mode;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;

import static app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistStyle.tint;

/** Geometry is in dp around the horizontal center. Labels have separate bands above and below. */
final class SmartPlaylistDiagramView extends View {
    private final SmartPlaylistStyle ui;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path left = new Path(), right = new Path(), lens = new Path(), tile = new Path();
    private final String commute, weekend, library, later;
    private final SmartPlaylistIcon note;
    private final int blue, violet;
    private Mode mode;
    private boolean exclude;

    SmartPlaylistDiagramView(SmartPlaylistPage page) {
        super(page.activity);
        ui = page.ui;
        commute = page.label("commute");
        weekend = page.label("weekend");
        library = page.label("library");
        later = "− " + page.label("later");
        blue = ui.dark ? 0xFF459BFF : 0xFF1474E8;
        violet = ui.dark ? 0xFF9980FF : 0xFF6852E5;
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        paint.setTextSize(12);
        paint.setStrokeCap(Paint.Cap.ROUND);
        left.addCircle(-27, 71, 42, Path.Direction.CW);
        right.addCircle(27, 71, 42, Path.Direction.CW);
        lens.op(left, right, Path.Op.INTERSECT);
        tile.addRoundRect(-39, 32, 39, 110, 18, 18, Path.Direction.CW);
        note = new SmartPlaylistIcon(Symbol.NOTE, ui.link, 38);
        note.setBounds(-19, 52, 19, 90);
    }

    void show(Mode mode, boolean exclude) {
        this.mode = mode;
        this.exclude = exclude;
        setContentDescription((mode == Mode.EXCLUDE_ONLY ? library : commute + ", " + weekend)
                + (exclude ? ", " + later : ""));
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float scale = Math.min(getWidth() / 220f, getHeight() / 136f);
        c.translate(getWidth() * .5f, 0);
        c.scale(scale, scale);
        boolean whole = mode == Mode.EXCLUDE_ONLY;
        boolean shared = mode == Mode.SHARED;
        if (whole) {
            label(c, library, 0, ui.link);
            glow(c, tile, tint(ui.accent, 115), tint(ui.accent, 28), ui.link);
            note.draw(c);
        } else {
            label(c, commute, -49, blue);
            label(c, weekend, 49, violet);
            if (shared) {
                smoke(c, left);
                smoke(c, right);
                glow(c, lens, 0xFF49B9FF, 0xFF7457FA, ui.dark ? 0xFFBDDFFF : violet);
            } else {
                glow(c, left, tint(blue, 181), tint(blue, 58), blue);
                glow(c, right, tint(violet, 166), tint(violet, 57), violet);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0x35FFFFFF);
                c.drawPath(lens, paint);
            }
        }
        if (exclude) {
            float x = whole ? 34 : shared ? 10 : 54;
            float y = whole ? 101 : shared ? 94 : 98;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(ui.card);
            c.drawCircle(x, y, 17, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.8f);
            paint.setColor(ui.coral);
            c.drawCircle(x, y, 14, paint);
            paint.setStrokeWidth(2.5f);
            c.drawLine(x - 6, y, x + 6, y, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(ui.roseText);
            c.drawText(later, x - paint.measureText(later) / 2, 130, paint);
        }
    }

    private void label(Canvas c, String text, float center, int color) {
        float x = center - (paint.measureText(text) + 11) / 2;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(color);
        c.drawCircle(x + 3, 14, 3.2f, paint);
        paint.setColor(ui.primary);
        c.drawText(text, x + 11, 18, paint);
    }

    private void smoke(Canvas c, Path shape) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(tint(ui.primary, ui.dark ? 15 : 13));
        c.drawPath(shape, paint);
        outline(c, shape, tint(ui.secondary, 115), 1);
    }

    private void glow(Canvas c, Path shape, int top, int bottom, int edge) {
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 29, 0, 113, top, bottom, Shader.TileMode.CLAMP));
        paint.setColor(Color.WHITE);
        c.drawPath(shape, paint);
        paint.setShader(null);
        outline(c, shape, edge, 1.5f);
    }

    private void outline(Canvas c, Path shape, int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        c.drawPath(shape, paint);
    }
}
