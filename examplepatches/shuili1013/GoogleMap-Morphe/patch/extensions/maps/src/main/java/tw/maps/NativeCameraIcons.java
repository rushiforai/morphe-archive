package tw.maps;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Our own icons, drawn here: white on a round ground with a white rim, as Maps' own are. An orange ground with a camera
 * and its waves for speed cameras, a violet one with a surveillance camera on its bracket for technology enforcement,
 * and a teal one with a clock between two marks for average speed checks, which by night is a bright green: Maps' route
 * is cyan then, and its map teal.
 */
final class NativeCameraIcons {
    static final int MARKER_DP = 30, CARD_DP = 40;
    private static final int ORANGE = 0xFFE8710A, VIOLET = 0xFF8430CE, ORANGE_DAY = 0xFFD45E00, VIOLET_DAY = 0xFF6D1FB5, WHITE = 0xFFFFFFFF;
    /** What has to do with average speed checks, and only that. */
    private static final int ZONE = 0xFF5FE88A, ZONE_DAY = 0xFF007982;
    /** What is drawn on that by night, where white could not be read. */
    private static final int ZONE_INK = 0xFF0B2A12;
    /** The ground's middle and the glyph are laid out on 24 by 24. */
    private static final float GRID = 24;

    private static final Map<String, Bitmap> drawn = new HashMap<>();

    private NativeCameraIcons() {}

    /** Deeper by day, on white. */
    static int colour(CameraPlace.Kind kind, boolean dark) {
        switch (kind) {
            case ZONE: return dark ? ZONE : ZONE_DAY;
            case ENFORCEMENT: return dark ? VIOLET : VIOLET_DAY;
            default: return dark ? ORANGE : ORANGE_DAY;
        }
    }

    /** That of the glyph and any text on the colour above. */
    private static int ink(CameraPlace.Kind kind, boolean dark) { return kind == CameraPlace.Kind.ZONE && dark ? ZONE_INK : WHITE; }

    /** [dp] wide, with a soft shadow in that if [rim], and with none and no rim otherwise. */
    static synchronized Bitmap icon(CameraPlace.Kind kind, int dp, float density, boolean rim, boolean dark) {
        return drawn.computeIfAbsent(kind + "," + dp + "," + density + "," + rim + dark, k -> draw(kind, Math.round(dp * density), rim, dark));
    }

    /**
     * The icon and [text] on a capsule of the colours of the speedometer. As much is left empty before it as the text
     * takes, so that the middle of the picture, which goes on the road, is that of the icon.
     */
    static Bitmap capsule(CameraPlace.Kind kind, String text, float density, boolean dark) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setTypeface(CameraAheadView.letters);
        paint.setTextSize(15 * density);
        float edge = 3 * density, height = 30 * density, inset = 3 * density;
        // As wide for 90 as for 450, so that it does not move on the way.
        float words = Math.max(paint.measureText(text), paint.measureText("000" + text.substring(Math.max(0, text.indexOf(' ')))));
        float width = height + 5 * density + words + 11 * density;
        Bitmap bitmap = Bitmap.createBitmap((int) Math.ceil(width + 2 * edge), (int) Math.ceil(height + 2 * edge), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(edge, edge);
        paint.setColor(dark ? 0xFF000000 : WHITE);
        paint.setShadowLayer(edge * 0.8f, 0, 0, dark ? 0x3DFFFFFF : 0x4D000000);
        canvas.drawRoundRect(0, 0, width, height, height / 2, height / 2, paint);
        paint.clearShadowLayer();
        float size = height - 2 * inset;
        canvas.drawBitmap(icon(kind, Math.round(size / density), density, false, dark), null, new RectF(inset, inset, inset + size, inset + size), paint);
        paint.setColor(dark ? 0xFFE8EAED : 0xFF202124);
        Paint.FontMetrics font = paint.getFontMetrics();
        canvas.drawText(text, height + 5 * density + (words - paint.measureText(text)) / 2, height / 2 - (font.ascent + font.descent) / 2, paint);
        return bitmap;
    }

    /** Of a pill on the map, in dp: how high, the edge for its shadow, and before and behind the text. */
    private static final int PILL = 30, EDGE = 3, BEFORE = 5, BEHIND = 11;
    private static final float OUTLINE = 1.9f;

    static String words(boolean end, boolean chinese) { return end ? chinese ? "區間終點" : "Zone end" : chinese ? "區間起點" : "Zone start"; }

    /** How wide the marker of a zone's start or end is with [text], or the round flag alone without, in pixels and with its edge. */
    static float wide(String text, float density) {
        if (text.isEmpty()) return (PILL + 2 * EDGE) * density;
        return (PILL + BEFORE + BEHIND + 2 * EDGE) * density + letters(density).measureText(text);
    }

    private static Paint letters(float density) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setTypeface(CameraAheadView.letters);
        paint.setTextSize(15 * density);
        return paint;
    }

    /**
     * Where a zone starts: a pill of its colour with [text], or without any the round part of it alone, and in that a flag
     * of the same colour on white, or by night on dark.
     */
    static Bitmap start(String text, float density, boolean dark) {
        float half = PILL * density / 2;
        Bitmap bitmap = pill(wide(text, density), density);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(EDGE * density, EDGE * density);
        Paint paint = letters(density);
        float width = wide(text, density) - 2 * EDGE * density;
        int ink = ink(CameraPlace.Kind.ZONE, dark), colour = colour(CameraPlace.Kind.ZONE, dark);
        ground(canvas, paint, width, half, density, colour, false);
        paint.setColor(ink);
        canvas.drawCircle(half, half, half - 3.6f * density, paint);
        if (!text.isEmpty()) write(canvas, paint, text, PILL * density + BEFORE * density, half);
        flag(canvas, paint, half, density, colour);
        return bitmap;
    }

    /**
     * Where a zone ends: a chequered flag on the zone's colour, and with a [text] a pill to the right of it, never
     * narrower than for the [words]: Maps leaves the one before on the screen for a moment. The flag is at the same place
     * in all of them.
     */
    static Bitmap end(String text, String words, float density, boolean dark) {
        float needed = wide(text, density), whole = text.isEmpty() ? needed : Math.max(needed, wide(words, density));
        return end(whole, whole, text, 1, density, dark);
    }

    /**
     * The same moving from one text to the other, none being the flag alone: [steps] pictures, the first as it is before
     * and the last as it is after, and in all of them the flag at the same place. All have room for the [words], the
     * flag alone as well: while one label takes the place of another, Maps' native renderer may draw the one with the
     * picture of the other, and in its size.
     */
    static List<Bitmap> ends(String from, String to, String words, int steps, float density, boolean dark) {
        float first = wide(from, density), last = wide(to, density), whole = Math.max(wide(words, density), Math.max(first, last));
        List<Bitmap> all = new ArrayList<>();
        for (int i = 0; i < steps; i++) {
            float at = steps == 1 ? 1 : i / (steps - 1f), wide = first + (last - first) * at;
            // One text is gone before the other comes; what has nothing to wait for has more of the time.
            float gone = to.isEmpty() ? 1 - at / 0.7f : 1 - at / 0.45f, come = from.isEmpty() ? (at - 0.3f) / 0.7f : (at - 0.55f) / 0.45f;
            boolean before = !from.isEmpty() && gone > 0;
            all.add(end(whole, wide, before ? from : to, before ? gone : come, density, dark));
        }
        return all;
    }

    /** [room] for the picture, [whole] for the pill in it, its [text] being there by [shown]. */
    private static Bitmap end(float room, float whole, String text, float shown, float density, boolean dark) {
        float half = PILL * density / 2, needed = wide(text, density), width = whole - 2 * EDGE * density, line = OUTLINE * density;
        int colour = colour(CameraPlace.Kind.ZONE, dark);
        Bitmap bitmap = pill(room, density);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(EDGE * density, EDGE * density);
        Paint paint = letters(density);
        ground(canvas, paint, width, half, density, colour, dark);
        paint.setColor(dark ? 0xFF000000 : WHITE);
        canvas.drawRoundRect(line, line, width - line, 2 * half - line, half - line, half - line, paint);
        paint.setColor(WHITE);
        canvas.drawCircle(half, half, half - line, paint);
        paint.setColor(colour);
        canvas.drawCircle(half, half, half - 2 * line, paint);
        if (!text.isEmpty() && shown > 0) {
            canvas.save();
            // On its way it is never past the pill's end.
            if (whole < needed) canvas.clipRect(2 * half, 0, Math.max(2 * half, width - half / 2), 2 * half);
            paint.setAlpha(Math.round(255 * Math.min(1, shown)));
            write(canvas, paint, text, PILL * density + BEFORE * density + Math.max(0, whole - needed) / 2, half);
            canvas.restore();
            paint.setAlpha(255);
        }
        chequered(canvas, paint, half, density, ink(CameraPlace.Kind.ZONE, dark));
        return bitmap;
    }

    private static Bitmap pill(float width, float density) {
        return Bitmap.createBitmap((int) Math.ceil(width), (int) Math.ceil((PILL + 2 * EDGE) * density), Bitmap.Config.ARGB_8888);
    }

    private static void ground(Canvas canvas, Paint paint, float width, float half, float density, int colour, boolean dark) {
        paint.setColor(colour);
        paint.setShadowLayer(EDGE * density * 0.8f, 0, 0, dark ? 0x3DFFFFFF : 0x4D000000);
        canvas.drawRoundRect(0, 0, width, 2 * half, half, half, paint);
        paint.clearShadowLayer();
    }

    private static void write(Canvas canvas, Paint paint, String text, float at, float middle) {
        Paint.FontMetrics font = paint.getFontMetrics();
        canvas.drawText(text, at, middle - (font.ascent + font.descent) / 2, paint);
    }

    /** A pennant on its pole, on 24 by 24 around the middle. */
    private static void flag(Canvas canvas, Paint paint, float half, float density, int colour) {
        canvas.save();
        canvas.translate(half, half);
        canvas.scale(PILL * density / GRID, PILL * density / GRID);
        paint.setColor(colour);
        paint.setStrokeCap(Paint.Cap.ROUND);
        line(paint, 1.5f);
        canvas.drawLine(-3.2f, -5, -3.2f, 5.4f, paint);
        paint.setStyle(Paint.Style.FILL);
        Path cloth = new Path();
        cloth.moveTo(-3.2f, -5.6f);
        cloth.lineTo(5, -2.3f);
        cloth.lineTo(-3.2f, 1);
        cloth.close();
        canvas.drawPath(cloth, paint);
        canvas.restore();
    }

    /** Four by three squares on a pole. */
    private static void chequered(Canvas canvas, Paint paint, float half, float density, int colour) {
        canvas.save();
        canvas.translate(half, half);
        canvas.scale(PILL * density / GRID, PILL * density / GRID);
        paint.setColor(colour);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(-4.5f, -5.2f, -3.3f, 5.8f, paint);
        float square = 2.15f;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) {
                float x = -3.3f + i * square, y = -5.2f + j * square;
                if ((i + j) % 2 == 0) canvas.drawRect(x, y, x + square, y + square, paint);
            }
        }
        line(paint, 0.45f);
        canvas.drawRect(-3.3f, -5, -3.3f + 4 * square, -5.2f + 3 * square, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.restore();
    }

    private static Bitmap draw(CameraPlace.Kind kind, int size, boolean rim, boolean dark) {
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float middle = size / 2f, radius = middle;
        if (rim) {
            radius *= 0.90f;
            paint.setColor(WHITE);
            paint.setShadowLayer(size * 0.045f, 0, size * 0.02f, 0x55000000);
            canvas.drawCircle(middle, middle, radius, paint);
            paint.clearShadowLayer();
            radius *= 0.88f;
        }
        paint.setColor(colour(kind, dark));
        canvas.drawCircle(middle, middle, radius, paint);

        // The glyph on a layer of its own, for the holes in it.
        canvas.saveLayer(null, null);
        float scale = 2 * radius / GRID;
        canvas.translate(middle - radius, middle - radius);
        canvas.scale(scale, scale);
        paint.setColor(ink(kind, dark));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        switch (kind) {
            case SPEED: camera(canvas, paint); break;
            case ZONE: stretch(canvas, paint); break;
            default: surveillance(canvas, paint);
        }
        canvas.restore();
        return bitmap;
    }

    private static void line(Paint paint, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
    }

    /** The picture alone and white, for the line at the top of the phone. */
    static Bitmap glyph(CameraPlace.Kind kind, int dp, float density) {
        int size = Math.round(dp * density);
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.scale(size / 24f, size / 24f);
        canvas.scale(1.25f, 1.25f, 12, 12);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(WHITE);
        switch (kind) {
            case SPEED: camera(canvas, paint); break;
            case ZONE: stretch(canvas, paint); break;
            default: surveillance(canvas, paint);
        }
        return out;
    }

    private static void hole(Paint paint, boolean on) {
        paint.setXfermode(on ? new PorterDuffXfermode(PorterDuff.Mode.CLEAR) : null);
    }

    /** A camera seen from the front and the waves it measures with. */
    private static void camera(Canvas canvas, Paint paint) {
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(new RectF(4.4f, 8.2f, 14.2f, 16.6f), 1.5f, 1.5f, paint);
        canvas.drawRoundRect(new RectF(7, 6.8f, 11.6f, 9.5f), 0.8f, 0.8f, paint);
        hole(paint, true);
        canvas.drawCircle(9.3f, 12.4f, 2.6f, paint);
        hole(paint, false);
        canvas.drawCircle(9.3f, 12.4f, 1.3f, paint);
        line(paint, 1.5f);
        for (float r : new float[] {2.7f, 5.5f}) canvas.drawArc(new RectF(14 - r, 12.4f - r, 14 + r, 12.4f + r), -42, 84, false, paint);
    }

    /** A long camera under its hood, looking down to the left, on a bracket at the wall. */
    private static void surveillance(Canvas canvas, Paint paint) {
        canvas.save();
        canvas.rotate(-20, 11, 9.5f);
        paint.setStyle(Paint.Style.FILL);
        Path hood = new Path();
        hood.addRoundRect(new RectF(4.6f, 6.2f, 17.6f, 11.6f), new float[] {1.2f, 1.2f, 1.2f, 1.2f, 1.2f, 1.2f, 0.4f, 0.4f}, Path.Direction.CW);
        canvas.drawPath(hood, paint);
        hole(paint, true);
        canvas.drawCircle(7.6f, 8.9f, 1.15f, paint);
        hole(paint, false);
        canvas.restore();
        line(paint, 1.7f);
        Path arm = new Path();
        arm.moveTo(12.6f, 12);
        arm.lineTo(13.8f, 15.9f);
        arm.lineTo(18.6f, 15.9f);
        canvas.drawPath(arm, paint);
        canvas.drawLine(18.9f, 13.4f, 18.9f, 18.4f, paint);
    }

    /** From here to there against the clock. */
    private static void stretch(Canvas canvas, Paint paint) {
        line(paint, 1.6f);
        canvas.drawCircle(12, 9.6f, 4.4f, paint);
        Path hands = new Path();
        hands.moveTo(12, 7.2f);
        hands.lineTo(12, 9.7f);
        hands.lineTo(13.8f, 10.8f);
        canvas.drawPath(hands, paint);
        canvas.drawLine(6, 17.6f, 18, 17.6f, paint);
        canvas.drawLine(5.4f, 15.9f, 5.4f, 19.3f, paint);
        canvas.drawLine(18.6f, 15.9f, 18.6f, 19.3f, paint);
    }
}
