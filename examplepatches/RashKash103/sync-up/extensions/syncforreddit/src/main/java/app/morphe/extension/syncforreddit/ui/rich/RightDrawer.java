package app.morphe.extension.syncforreddit.ui.rich;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.style.LineBackgroundSpan;

import androidx.annotation.Nullable;

/**
 * Sets a few words against the right-hand end of the line they are written on.
 *
 * <p>The payload is the words themselves. They are drawn rather than written, because a text view
 * lays out one line left to right and there is no span that moves part of a line to the other
 * end: setting the whole paragraph to the right would take the words in front of it along too.
 * Drawing them is the only way to have a line read from both ends at once.
 *
 * <p>The line keeps a zero-width space where the marker was, so the words drawn here take no part
 * in the layout and can never push the line into wrapping.
 */
final class RightDrawer implements Drawer {
    private static final int SHADE = 170;

    /** Kept rather than made, since this runs for every line of every drawn body. */
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    public String kind() {
        return "right";
    }

    @Override
    @Nullable
    public Object spanFor(String payload) {
        return payload.isEmpty() ? null : new Right(payload);
    }

    @Override
    public String plain(String payload) {
        // The words are the whole of it, so where they cannot be set to the right they fall back
        // into the line they came from — joined on, since what put them at the other end was the
        // only thing separating them from the words in front.
        return " · " + payload;
    }

    private final class Right implements LineBackgroundSpan {
        private final String words;

        Right(String words) {
            this.words = words;
        }

        @Override
        public void drawBackground(Canvas canvas, Paint drawing, int left, int right, int top,
                                   int baseline, int bottom, CharSequence text, int start,
                                   int end, int line) {
            int colour = drawing.getColor();
            paint.setColor(Color.argb(SHADE, Color.red(colour), Color.green(colour),
                    Color.blue(colour)));
            paint.setTextSize(drawing.getTextSize());
            paint.setTypeface(drawing.getTypeface());
            paint.setTextAlign(Paint.Align.RIGHT);
            // On the baseline the line is already using, so it sits with the words beside it
            // rather than being centred against them.
            canvas.drawText(words, right, baseline, paint);
            paint.setTextAlign(Paint.Align.LEFT);
        }
    }
}
