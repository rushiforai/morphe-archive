package dev.ytmruskippper.skipper;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ReplacementSpan;

/** Icons for artists that have no flag to show, drawn in the color and size of the artist text. */
enum StatusIcon {
    /** A turning arc: MusicBrainz is being asked, or the request is waiting for its turn. */
    LOOKING_UP("looking up country"),
    /** A magnifier with a cross: MusicBrainz has no artist with this name. */
    NOT_FOUND("artist not found"),
    /** A question mark in a circle: MusicBrainz knows the artist, but not the country. */
    NO_COUNTRY("country unknown"),
    /** A globe: the artist is from an area that has no flag. */
    AREA("area without a flag"),
    /** A warning triangle: no connection, a server error, or the time limit ran out. */
    FAILED("country lookup failed");

    private static final long TURN_MS = 1000;
    private final String label;

    StatusIcon(String label) {
        this.label = label;
    }

    /** The icon as text. Its characters are only seen by screen readers. */
    CharSequence asText() {
        Spannable text = new SpannableString("(" + label + ")");
        text.setSpan(new IconSpan(this), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    /** Draws into a square from 0 to 1. */
    private void draw(Canvas canvas, Paint stroke, Paint fill) {
        switch (this) {
            case LOOKING_UP: {
                float angle = 360f * (SystemClock.uptimeMillis() % TURN_MS) / TURN_MS;
                canvas.drawArc(new RectF(0.1f, 0.1f, 0.9f, 0.9f), angle, 270, false, stroke);
                break;
            }
            case NOT_FOUND: {
                canvas.drawCircle(0.42f, 0.42f, 0.33f, stroke);
                canvas.drawLine(0.66f, 0.66f, 0.93f, 0.93f, stroke);
                canvas.drawLine(0.31f, 0.31f, 0.53f, 0.53f, stroke);
                canvas.drawLine(0.53f, 0.31f, 0.31f, 0.53f, stroke);
                break;
            }
            case NO_COUNTRY: {
                canvas.drawCircle(0.5f, 0.5f, 0.42f, stroke);
                Path hook = new Path();
                hook.addArc(new RectF(0.35f, 0.24f, 0.65f, 0.54f), 180, 225);
                hook.lineTo(0.5f, 0.6f);
                canvas.drawPath(hook, stroke);
                canvas.drawCircle(0.5f, 0.74f, 0.055f, fill);
                break;
            }
            case AREA: {
                canvas.drawCircle(0.5f, 0.5f, 0.42f, stroke);
                canvas.drawOval(new RectF(0.32f, 0.08f, 0.68f, 0.92f), stroke);
                canvas.drawLine(0.08f, 0.5f, 0.92f, 0.5f, stroke);
                break;
            }
            case FAILED: {
                Path triangle = new Path();
                triangle.moveTo(0.5f, 0.1f);
                triangle.lineTo(0.95f, 0.88f);
                triangle.lineTo(0.05f, 0.88f);
                triangle.close();
                canvas.drawPath(triangle, stroke);
                canvas.drawLine(0.5f, 0.38f, 0.5f, 0.6f, stroke);
                canvas.drawCircle(0.5f, 0.74f, 0.05f, fill);
                break;
            }
        }
    }

    private static final class IconSpan extends ReplacementSpan {
        private static final float SIZE = 0.9f;
        private final StatusIcon icon;

        IconSpan(StatusIcon icon) {
            this.icon = icon;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            if (metrics != null) paint.getFontMetricsInt(metrics);
            return Math.round(paint.getTextSize() * SIZE);
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y,
                         int bottom, Paint paint) {
            float size = paint.getTextSize() * SIZE;
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float center = y + (metrics.ascent + metrics.descent) / 2;

            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(paint.getColor());
            Paint stroke = new Paint(fill);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(0.09f);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setStrokeJoin(Paint.Join.ROUND);

            canvas.save();
            canvas.translate(x, center - size / 2);
            canvas.scale(size, size);
            icon.draw(canvas, stroke, fill);
            canvas.restore();
            // Only a visible icon is drawn, so the animation stops by itself.
            if (icon == LOOKING_UP) ArtistFlags.drawNextFrame();
        }
    }
}
