package dev.jason.gboardpatches.extension.vietextras;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Draws words as a sticker: big letters with an edge, as large as they fit. */
final class TextSticker {
    static final int MOST_LETTERS = 60;
    /** Fill and edge of each look. */
    private static final int[][] LOOKS = {
            {0xFF1F1F1F, Color.WHITE},
            {Color.WHITE, 0xFF1F1F1F},
            {0xFFFFD21F, 0xFF3B1E00},
            {0xFFE8317A, Color.WHITE},
    };
    static final String[] NAMES = {"Đen", "Trắng", "Vàng", "Hồng"};
    /** Of the size of the letters. */
    private static final float EDGE = 0.2f;
    private static final int MOST_LINES = 6;
    private static final int LONG_WORD = 10;

    private TextSticker() {
    }

    static int looks() {
        return LOOKS.length;
    }

    /** What can be drawn of this, or null. */
    static String usable(String text) {
        String clean = text == null ? "" : Normalizer.normalize(text, Normalizer.Form.NFC)
                .trim().replaceAll("[ \t]+", " ");
        return clean.isEmpty() || clean.codePointCount(0, clean.length()) > MOST_LETTERS
                || clean.indexOf('\n') >= 0 ? null : clean;
    }

    static Bitmap draw(String text, int look, int size) {
        Bitmap result = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        write(new Canvas(result), text, look, size, 0, size);
        return result;
    }

    /** A copy of the picture with the words on its upper or lower part. */
    static Bitmap over(Bitmap picture, String text, int look, boolean above) {
        int size = picture.getWidth();
        Bitmap result = picture.copy(Bitmap.Config.ARGB_8888, true);
        int height = Math.round(size * 0.36f);
        int top = above ? 0 : size - height;
        write(new Canvas(result), text, look, size, top, top + height);
        return result;
    }

    private static void write(
            Canvas canvas, String text, int look, int width, int top, int bottom) {
        int[] colors = LOOKS[Math.floorMod(look, LOOKS.length)];
        float margin = width / 32f;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        paint.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setStrokeJoin(Paint.Join.ROUND);
        float inner = width - 2 * margin;
        float room = bottom - top - 2 * margin;
        // "hahahahahahaha" in one line would be tiny.
        text = text.replaceAll("(\\p{L}{" + LONG_WORD + "})(?=\\p{L}{3})", "$1 ");
        List<String> lines = null;
        float size = width * 0.6f;
        for (; size > width / 40f; size *= 0.94f) {
            paint.setTextSize(size);
            lines = wrap(text, paint, inner - EDGE * size);
            if (lines != null && height(lines, paint) + EDGE * size <= room) break;
        }
        if (lines == null) lines = Collections.singletonList(text);
        float line = lineHeight(paint);
        float y = (top + bottom - height(lines, paint)) / 2 - bounds(lines.get(0), paint).top;
        // All edges first: the one of a line must not cover the marks of the next.
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(EDGE * size);
        paint.setColor(colors[1]);
        for (int i = 0; i < lines.size(); i++) {
            canvas.drawText(lines.get(i), width / 2f, y + i * line, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(colors[0]);
        for (int i = 0; i < lines.size(); i++) {
            canvas.drawText(lines.get(i), width / 2f, y + i * line, paint);
        }
    }

    /** From the highest mark to the lowest: "Ẫ" is higher than the font says. */
    private static float height(List<String> lines, Paint paint) {
        return (lines.size() - 1) * lineHeight(paint)
                + bounds(lines.get(lines.size() - 1), paint).bottom
                - bounds(lines.get(0), paint).top;
    }

    private static Rect bounds(String line, Paint paint) {
        Rect result = new Rect();
        paint.getTextBounds(line, 0, line.length(), result);
        return result;
    }

    private static float lineHeight(Paint paint) {
        return paint.descent() - paint.ascent();
    }

    /** Null if a word alone is too long, or if there would be too many lines. */
    private static List<String> wrap(String text, Paint paint, float width) {
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            if (paint.measureText(word) > width) return null;
            String longer = line.isEmpty() ? word : line + " " + word;
            if (paint.measureText(longer) <= width) {
                line = longer;
                continue;
            }
            lines.add(line);
            line = word;
        }
        lines.add(line);
        return lines.size() > MOST_LINES ? null : lines;
    }
}
