package app.spotifybyd.extension.widget;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * One widget being drawn: its picture (without the ground, which the layout colours), the places to tap on it and the
 * place of its progress bar. Everything is measured in dp.
 */
final class Card {
    /** The font (Google Sans Flex) in its three weights. */
    static Typeface regular = Typeface.DEFAULT, medium = Typeface.DEFAULT, bold = Typeface.DEFAULT_BOLD;

    /** A place to tap. [value]: which song, playlist or place in the queue. */
    static final class Zone {
        final String action, value, label;
        final RectF at;

        Zone(String action, String value, String label, RectF at) {
            this.action = action;
            this.value = value;
            this.label = label;
            this.at = at;
        }
    }

    final float width, height, scale;
    final Look look;
    final Now now;
    final Now.Covers covers;
    final Bitmap picture;
    final List<Zone> zones = new ArrayList<>();
    /** Where the progress goes (null: none), and whether the times are under it. */
    RectF bar;
    boolean times;
    boolean usesLyrics;
    /** The same for the same picture and places, so that nothing is sent twice. */
    long mark = 17;

    private final Canvas canvas;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);

    Card(float width, float height, float scale, Look look, Now now, Now.Covers covers) {
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.look = look;
        this.now = now;
        this.covers = covers;
        picture = Bitmap.createBitmap(Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale)), Bitmap.Config.ARGB_8888);
        canvas = new Canvas(picture);
        canvas.scale(scale, scale);
        mark(look.hash(), Math.round(width * 10), Math.round(height * 10), Math.round(scale * 100));
    }

    private void mark(int... values) {
        for (int v : values) mark = mark * 1_000_003L + v;
    }

    private void mark(RectF r) {
        mark(Float.floatToIntBits(r.left), Float.floatToIntBits(r.top), Float.floatToIntBits(r.right), Float.floatToIntBits(r.bottom));
    }

    void fill(RectF r, float radius, int color) {
        if (r.width() <= 0 || r.height() <= 0) return;
        mark(r);
        mark(color);
        paint.setColor(color);
        canvas.drawRoundRect(r, radius, radius, paint);
    }

    void tile(RectF r) {
        fill(r, Math.min(16, Math.min(r.width(), r.height()) / 2), look.tile);
    }

    void icon(String icon, float centerX, float centerY, float size, int color) {
        mark(icon.hashCode(), Float.floatToIntBits(centerX), Float.floatToIntBits(centerY), Float.floatToIntBits(size), color);
        canvas.save();
        canvas.translate(centerX - size / 2, centerY - size / 2);
        canvas.scale(size / 24, size / 24);
        paint.setColor(color);
        canvas.drawPath(Icons.path(icon), paint);
        canvas.restore();
    }

    /** A picture that fills [r], cut to it from its middle; a note in its place while there is none. */
    void cover(Bitmap image, RectF r, float radius) {
        if (r.width() <= 0 || r.height() <= 0) return;
        if (image == null || image.isRecycled()) {
            fill(r, radius, look.key);
            icon(Icons.NOTE, r.centerX(), r.centerY(), Math.min(48, Math.min(r.width(), r.height()) * .5f), look.main);
            return;
        }
        mark(r);
        mark(System.identityHashCode(image), image.getGenerationId());
        float zoom = Math.max(r.width() / image.getWidth(), r.height() / image.getHeight());
        Matrix m = new Matrix();
        m.setScale(zoom, zoom);
        m.postTranslate(r.centerX() - image.getWidth() * zoom / 2, r.centerY() - image.getHeight() * zoom / 2);
        // Shrunk a lot, a picture gets rough edges when it is only filtered; halving it first keeps it smooth.
        Bitmap from = image;
        float left = zoom * scale;
        while (left < .5f && from.getWidth() > 2 && from.getHeight() > 2) {
            from = Bitmap.createScaledBitmap(from, from.getWidth() / 2, from.getHeight() / 2, true);
            m.preScale(2, 2);
            left *= 2;
        }
        android.graphics.BitmapShader shader = new android.graphics.BitmapShader(from, android.graphics.Shader.TileMode.CLAMP, android.graphics.Shader.TileMode.CLAMP);
        shader.setLocalMatrix(m);
        paint.setColor(0xFFFFFFFF);
        paint.setShader(shader);
        canvas.drawRoundRect(r, radius, radius, paint);
        paint.setShader(null);
    }

    static float lineHeight(float size) {
        return size * 1.25f;
    }

    private TextPaint font(float size, int weight, int color) {
        text.setTypeface(weight >= 700 ? bold : weight >= 500 ? medium : regular);
        text.setTextSize(size);
        text.setColor(color);
        return text;
    }

    float textWidth(String s, float size, int weight) {
        return font(size, weight, 0).measureText(s);
    }

    /** One line, cut with "…" where it doesn't fit. [top]: of its line, which is 1.25 times the size high. */
    void text(String s, float left, float top, float width, float size, int weight, int color, boolean centered) {
        if (s == null || s.isEmpty() || width < size) return;
        TextPaint p = font(size, weight, color);
        String shown = TextUtils.ellipsize(s, p, width, TextUtils.TruncateAt.END).toString();
        mark(shown.hashCode(), Float.floatToIntBits(left), Float.floatToIntBits(top), Float.floatToIntBits(size), weight, color);
        Paint.FontMetrics f = p.getFontMetrics();
        float baseline = top + lineHeight(size) / 2 - (f.ascent + f.descent) / 2;
        float x = centered ? left + (width - p.measureText(shown)) / 2 : left;
        canvas.drawText(shown, x, baseline, p);
    }

    /** The lines [s] takes at this size: at most [most], the last one cut with "…". */
    List<String> wrap(String s, float width, float size, int weight, int most) {
        TextPaint p = font(size, weight, 0);
        List<String> out = new ArrayList<>();
        String rest = s.trim();
        while (!rest.isEmpty()) {
            if (out.size() == most - 1 || p.measureText(rest) <= width) {
                out.add(rest);
                break;
            }
            int fits = Math.max(1, p.breakText(rest, true, width, null));
            int space = rest.lastIndexOf(' ', fits);
            int end = space > 0 ? space : Character.isHighSurrogate(rest.charAt(fits - 1)) && fits > 1 ? fits - 1 : fits;
            out.add(rest.substring(0, end).trim());
            rest = rest.substring(end).trim();
        }
        return out;
    }

    void zone(String action, String value, String label, RectF r) {
        mark(action.hashCode(), value == null ? 0 : value.hashCode(), label.hashCode());
        mark(r);
        zones.add(new Zone(action, value, label, new RectF(r)));
    }

    /** Keeps [r] for the progress bar. */
    void bar(RectF r, boolean withTimes) {
        bar = new RectF(r);
        times = withTimes;
        mark(r);
        mark(withTimes ? 1 : 2);
    }

    /** What the progress shows: the same number = the same picture. */
    static long barMark(Now now, RectF place, float scale, boolean times) {
        long steps = now.duration <= 0 ? 0 : Math.round(place.width() * scale * Math.min(1d, (double) now.position / now.duration));
        return times ? (now.position / 1000) * 1_000_003L + now.duration / 1000 + steps * 7 : steps + (now.duration <= 0 ? 0 : 1);
    }

    /** The progress bar as a picture of its own: it is sent every second, the rest only when it changes. */
    static Bitmap barPicture(Now now, RectF place, float scale, boolean times, Look look) {
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(place.width() * scale)), Math.max(1, Math.round(place.height() * scale)), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(scale, scale);
        float w = place.width(), h = times ? 8 : place.height(), r = h / 2;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float part = now.duration <= 0 ? 0 : (float) Math.max(0, Math.min(1, (double) now.position / now.duration));
        float done = part * (w - 4);
        RectF box = new RectF();
        if (done < h) {
            // The start: too short for a round piece of its own.
            p.setColor(look.key);
            box.set(0, 0, w, h);
            c.drawRoundRect(box, r, r, p);
            if (now.duration > 0) {
                p.setColor(look.main);
                box.set(0, 0, h, h);
                c.drawRoundRect(box, r, r, p);
            }
        } else {
            p.setColor(look.main);
            box.set(0, 0, w - 4 - done < h ? w : done, h);
            c.drawRoundRect(box, r, r, p);
            if (w - 4 - done >= h) {
                p.setColor(look.key);
                box.set(done + 4, 0, w, h);
                c.drawRoundRect(box, r, r, p);
            }
        }
        if (times && now.duration > 0) {
            TextPaint t = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
            t.setTypeface(regular);
            t.setTextSize(13);
            t.setColor(look.soft);
            String end = time(now.duration);
            c.drawText(time(Math.min(now.position, now.duration)), 0, 24, t);
            c.drawText(end, w - t.measureText(end), 24, t);
        }
        return b;
    }

    static final float BAR_WITH_TIMES = 28;

    private static String time(long ms) {
        long s = Math.max(0, ms) / 1000;
        return s >= 3600 ? String.format(java.util.Locale.US, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60)
                : String.format(java.util.Locale.US, "%d:%02d", s / 60, s % 60);
    }
}
