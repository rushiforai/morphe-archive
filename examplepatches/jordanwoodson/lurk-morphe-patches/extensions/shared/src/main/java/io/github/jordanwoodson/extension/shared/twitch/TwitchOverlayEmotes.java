package io.github.jordanwoodson.extension.shared.twitch;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.DynamicDrawableSpan;
import android.text.style.ReplacementSpan;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Overlay (zero-width) emotes in native chat: an emote such as rain or a hat, typed after another emote, is drawn
 * over that emote instead of beside it.
 *
 * <p>Twitch's own image span stays on the overlay's text, since Twitch finds it there to load and animate the image.
 * A second span added after it takes its place in the layout: it has no width, and draws Twitch's span moved back
 * over the emote before it. An overlay with no emote right before it stays an ordinary emote.
 */
@SuppressWarnings("unused")
public final class TwitchOverlayEmotes {
    static final String KEY = "emotes_overlay";

    private static boolean loggedFailure;

    private TwitchOverlayEmotes() {
    }

    /** Injection point: a chat line's message span, right before the line's spans are put together. */
    public static CharSequence message(CharSequence message) {
        return Settings.isEnabled(KEY) ? stacked(message) : message;
    }

    /** Replaced at patch time: whether a drawable is Twitch's chat image placeholder (what its image spans hold). */
    private static boolean isPlaceholder(Object drawable) {
        return false;
    }

    /** Replaced at patch time: the image URL of one of Twitch's chat image placeholders. */
    private static String placeholderUrl(Object placeholder) {
        return null;
    }

    /** {@code text} with its overlay emotes over the emote before them, or {@code text} itself without any. */
    static CharSequence stacked(CharSequence text) {
        try {
            if (!(text instanceof Spanned) || text.length() == 0) return text;
            Spanned spanned = (Spanned) text;
            DynamicDrawableSpan[] images = spanned.getSpans(0, spanned.length(), DynamicDrawableSpan.class);
            if (images.length < 2) return text;
            // getSpans doesn't promise the text's order.
            java.util.Arrays.sort(images, (a, b) -> Integer.compare(spanned.getSpanStart(a), spanned.getSpanStart(b)));
            Spannable out = null;
            DynamicDrawableSpan base = null;
            int baseStart = 0;
            int baseEnd = 0;
            int previousEnd = -1;
            for (DynamicDrawableSpan image : images) {
                int start = spanned.getSpanStart(image);
                int end = spanned.getSpanEnd(image);
                String url = imageUrl(image.getDrawable());
                if (start < 0 || end <= start || url == null || !TwitchChatInfo.isEmote(url)) {
                    base = null;
                    continue;
                }
                if (base != null && TwitchEmotes.isOverlay(url) && blank(text, previousEnd, start)) {
                    if (out == null) out = new SpannableString(text);
                    if (start > previousEnd) {
                        out.setSpan(new Gap(), previousEnd, start, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    out.setSpan(new Overlay(image, base, start - baseStart, baseEnd - baseStart), start, end,
                            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                } else {
                    base = image;
                    baseStart = start;
                    baseEnd = end;
                }
                previousEnd = end;
            }
            return out != null ? out : text;
        } catch (RuntimeException e) {
            fail(e);
            return text;
        }
    }

    private static String imageUrl(Drawable drawable) {
        return drawable != null && isPlaceholder(drawable) ? placeholderUrl(drawable) : null;
    }

    /** Whether only spaces stand between two emotes. */
    static boolean blank(CharSequence text, int start, int end) {
        if (start < 0 || start > end) return false;
        for (int i = start; i < end; i++) {
            if (text.charAt(i) != ' ') return false;
        }
        return true;
    }

    private static void fail(RuntimeException e) {
        if (loggedFailure) return;
        loggedFailure = true;
        Logger.w("overlay emotes: failed: " + e.getClass().getSimpleName());
    }

    /** The spaces between an emote and its overlay: no width, nothing drawn. */
    static final class Gap extends ReplacementSpan {
        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            return 0;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom,
                         Paint paint) {
        }
    }

    /** An overlay emote: no width, drawn by Twitch's own span with its middle on the middle of the base emote. */
    static final class Overlay extends ReplacementSpan {
        private final DynamicDrawableSpan image;
        private final DynamicDrawableSpan base;
        /** How far the base emote starts before the overlay, and its length: the line puts more text in front. */
        private final int back;
        private final int length;
        /** Twitch's spans may write to the metrics; what they write is only wanted for the line's height. */
        private final Paint.FontMetricsInt unused = new Paint.FontMetricsInt();

        Overlay(DynamicDrawableSpan image, DynamicDrawableSpan base, int back, int length) {
            this.image = image;
            this.base = base;
            this.back = back;
            this.length = length;
        }

        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end, Paint.FontMetricsInt metrics) {
            try {
                // A tall overlay still makes room for itself in the line's height.
                if (metrics != null) image.getSize(paint, text, start, end, metrics);
            } catch (RuntimeException e) {
                fail(e);
            }
            return 0;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top, int y, int bottom,
                         Paint paint) {
            try {
                int baseStart = Math.max(0, start - back);
                int under = base.getSize(paint, text, baseStart, baseStart + length, unused);
                int over = image.getSize(paint, text, start, end, unused);
                image.draw(canvas, text, start, end, x - (under + over) / 2f, top, y, bottom, paint);
            } catch (RuntimeException e) {
                // Drawn inside Twitch's text view: a failure leaves the overlay out, never the chat.
                fail(e);
            }
        }
    }
}
