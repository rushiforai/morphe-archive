package app.morphe.extension.syncforreddit.ui.rich;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.text.style.LineBackgroundSpan;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * Draws a proportional bar across a line, with a label held against its right-hand end.
 *
 * <p>The payload is the share of the whole, whether it is the reader's own, and the words to set
 * against the right: <code>"39.71,0,40% · 83"</code>. A share of nought and no words draws the
 * empty track alone, which is what a poll still keeping its results back wants. Nothing about any
 * of it is particular to a poll — anything with a part, a whole and a figure can be written this
 * way.
 *
 * <p><b>Why a line background and not a replacement.</b> A
 * {@link android.text.style.ReplacementSpan} is asked how wide it is while the text is being
 * measured, which is before anything knows how wide the view will be, so it can only ever guess
 * and a bar that guesses is a bar that does not reach the edge. A {@link LineBackgroundSpan} is
 * instead handed the left and right of the line as it is drawn, so the bar is exactly as wide as
 * the text column, whatever the view, the layout, the screen or the fold. The cost is that it
 * draws behind the line rather than in place of it, which is why the line it is put on carries
 * nothing but a zero-width space: everything seen here is drawn, not written.
 */
final class BarDrawer implements Drawer {
    /** How much of the text colour each part keeps, out of 255. */
    private static final int TRACK = 26;

    private static final int FILL = 58;

    /**
     * The reader's own answer is drawn hard, ringed, and ticked.
     *
     * <p>Three things rather than one, on purpose: a fill a little darker than its neighbours is
     * not something anyone finds without comparing every row, which is what the first attempt
     * did and it was reported as not visible.
     */
    private static final int CHOSEN = 150;

    private static final int RING = 170;

    private static final int LABEL = 190;

    /** Of the line's height, how much the bar itself takes. */
    private static final float THICKNESS = 0.72f;

    /** Kept rather than made, since this runs for every line of every drawn body. */
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF rect = new RectF();

    private final Path path = new Path();

    @Override
    public String kind() {
        return "bar";
    }

    @Override
    @Nullable
    public Object spanFor(String payload) {
        try {
            int first = payload.indexOf(',');
            int second = payload.indexOf(',', first + 1);
            if (first < 0 || second < 0) {
                return null;
            }
            float share = Float.parseFloat(payload.substring(0, first));
            boolean chosen = payload.charAt(first + 1) == '1';
            String label = payload.substring(second + 1);
            return new Bar(Math.max(0f, Math.min(100f, share)) / 100f, chosen, label);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "rich: a bar could not read \"" + payload + "\": " + ex);
            return null;
        }
    }

    @Override
    public String plain(String payload) {
        // A share with no bar to show it against says nothing, and the figures belong to the
        // bar rather than to the words.
        return "";
    }

    /** A tick, drawn rather than written: a character would be at the mercy of the font. */
    private void tick(Canvas canvas, float rightEdge, float middle, float size, int colour) {
        float left = rightEdge - size;
        path.rewind();
        path.moveTo(left, middle);
        path.lineTo(left + size * 0.38f, middle + size * 0.36f);
        path.lineTo(left + size, middle - size * 0.38f);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f, size * 0.2f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(colour);
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
    }

    private final class Bar implements LineBackgroundSpan {
        private final float share;

        private final boolean chosen;

        private final String label;

        Bar(float share, boolean chosen, String label) {
            this.share = share;
            this.chosen = chosen;
            this.label = label;
        }

        @Override
        public void drawBackground(Canvas canvas, Paint drawing, int left, int right, int top,
                                   int baseline, int bottom, CharSequence text, int start,
                                   int end, int line) {
            // The colour the words are being drawn in, so everything here follows whatever theme
            // the reader is on without being told which one it is.
            int colour = drawing.getColor();
            int red = Color.red(colour);
            int green = Color.green(colour);
            int blue = Color.blue(colour);

            float height = (bottom - top) * THICKNESS;
            float middle = (top + bottom) / 2f;
            float up = middle - height / 2f;
            float down = middle + height / 2f;
            float radius = height / 2f;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(TRACK, red, green, blue));
            rect.set(left, up, right, down);
            canvas.drawRoundRect(rect, radius, radius, paint);

            float taken = (right - left) * share;
            if (taken > 0f) {
                // A sliver still reads as a bar rather than as a smudge.
                paint.setColor(Color.argb(chosen ? CHOSEN : FILL, red, green, blue));
                rect.set(left, up, left + Math.max(taken, radius * 2f), down);
                canvas.drawRoundRect(rect, radius, radius, paint);
            }

            if (chosen) {
                // A ring around the whole bar, which is found at a glance down a column of them
                // in a way that a difference in shade is not.
                float pen = Math.max(2f, height * 0.085f);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(pen);
                paint.setColor(Color.argb(RING, red, green, blue));
                rect.set(left + pen / 2f, up + pen / 2f, right - pen / 2f, down - pen / 2f);
                canvas.drawRoundRect(rect, radius, radius, paint);
                paint.setStyle(Paint.Style.FILL);
            }

            float edge = right - radius;
            if (!label.isEmpty()) {
                paint.setColor(Color.argb(LABEL, red, green, blue));
                paint.setTextSize(drawing.getTextSize() * 0.92f);
                paint.setTypeface(drawing.getTypeface());
                paint.setTextAlign(Paint.Align.RIGHT);
                canvas.drawText(label, edge, middle - (paint.descent() + paint.ascent()) / 2f,
                        paint);
                paint.setTextAlign(Paint.Align.LEFT);
                edge -= paint.measureText(label) + height * 0.4f;
            }

            if (chosen) {
                tick(canvas, edge, middle, height * 0.46f, Color.argb(255, red, green, blue));
            }
        }
    }
}
