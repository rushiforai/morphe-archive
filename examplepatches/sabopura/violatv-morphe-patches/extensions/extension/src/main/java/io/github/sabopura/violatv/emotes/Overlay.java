package io.github.sabopura.violatv.emotes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.style.ReplacementSpan;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/**
 * A zero-width emote of 7TV (a hat, a frame, rain) over the emote before it: it covers the space and the code after
 * that emote and takes no room, and draws its image over the middle of the emote, their bottoms level. When the line
 * breaks between the two, the overlay starts a line with nothing before it and draws nothing.
 */
final class Overlay extends ReplacementSpan {
    final Drawable image;
    private final ReplacementSpan base;
    private final int baseStart;
    private final int baseEnd;

    Overlay(Drawable image, ReplacementSpan base, int baseStart, int baseEnd) {
        this.image = image;
        this.base = base;
        this.baseStart = baseStart;
        this.baseEnd = baseEnd;
    }

    @Override
    public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
        return 0;
    }

    @Override
    public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom, Paint paint) {
        try {
            int under = base.getSize(paint, text, baseStart, baseEnd, null);
            if (x < under) return;
            int width = image.getIntrinsicWidth();
            int height = image.getIntrinsicHeight();
            int saved = canvas.save();
            try {
                canvas.translate(x - under / 2f - width / 2f, bottom - height);
                image.draw(canvas);
            } finally {
                canvas.restoreToCount(saved);
            }
        } catch (RuntimeException error) {
            // Drawn inside Twitch's text: a failure leaves the overlay out and stops the feature, not the chat.
            Guard.failed(Features.EMOTES_THIRD_PARTY, error);
        }
    }
}
