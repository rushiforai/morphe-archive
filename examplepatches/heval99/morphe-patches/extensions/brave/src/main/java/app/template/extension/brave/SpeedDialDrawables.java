package app.template.extension.brave;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** The speed dial's code-drawn tile icons (no resources are added to the app). */
final class SpeedDialDrawables {
    private SpeedDialDrawables() { }

    /** A filled circle with one letter: the tile of a site without a usable favicon. */
    static final class Letter extends Drawable {
        private final Paint circle = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String letter;

        Letter(String letter, int color) {
            this.letter = letter;
            circle.setColor(color);
            text.setColor(0xFFFFFFFF);
            text.setTypeface(Typeface.DEFAULT_BOLD);
            text.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float r = Math.min(b.width(), b.height()) / 2f;
            canvas.drawCircle(b.exactCenterX(), b.exactCenterY(), r, circle);
            text.setTextSize(r * 0.95f);
            float y = b.exactCenterY() - (text.descent() + text.ascent()) / 2f;
            canvas.drawText(letter, b.exactCenterX(), y, text);
        }

        @Override public void setAlpha(int alpha) { circle.setAlpha(alpha); text.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { circle.setColorFilter(cf); text.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** A circle with a folder glyph: the tile of a bookmark folder. */
    static final class Folder extends Drawable {
        private final Paint circle = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF body = new RectF();

        Folder(int background, int glyphColor) {
            circle.setColor(background);
            glyph.setColor(glyphColor);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float size = Math.min(b.width(), b.height());
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            canvas.drawCircle(cx, cy, size / 2f, circle);
            // A folder about half the circle wide: a tab on the top left and a rounded body.
            float w = size * 0.5f;
            float h = w * 0.78f;
            float left = cx - w / 2f;
            float top = cy - h / 2f;
            float corner = w * 0.08f;
            path.reset();
            path.moveTo(left, top + corner);
            path.lineTo(left, top + h * 0.2f);
            path.lineTo(left + w, top + h * 0.2f);
            path.lineTo(left + w, top + h * 0.12f);
            path.lineTo(left + w * 0.48f, top + h * 0.12f);
            path.lineTo(left + w * 0.38f, top);
            path.lineTo(left + corner, top);
            path.close();
            canvas.drawPath(path, glyph);
            body.set(left, top + h * 0.26f, left + w, top + h);
            canvas.drawRoundRect(body, corner, corner, glyph);
        }

        @Override public void setAlpha(int alpha) { circle.setAlpha(alpha); glyph.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { circle.setColorFilter(cf); glyph.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
