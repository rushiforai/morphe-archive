// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.quotes;

import static app.morphe.extension.shared.StringRef.str;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Layout;
import android.text.style.QuoteSpan;

import com.onelouder.baconreader.utils.ThemeHelper;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import io.github.joancomasfdz.extension.baconreader.ColorPalette;
import io.github.joancomasfdz.extension.baconreader.settings.Settings;

/**
 * BaconReader draws a quote with Android's default QuoteSpan: a 2 px pure blue line 2 px from the text, which almost
 * disappears on the dark themes. The line is now thicker, set apart from the text, and in the color "Quote line color"
 * picks: one of the theme's (user names' by default, as BaconReader draws them in comments) or one of Account colors'.
 */
@SuppressWarnings("unused")
public final class ClearerQuotesPatch {
    /** The width of the line, in dp. */
    private static final float STRIPE_DP = 3f;

    /** The space between the line and the quote's text, in dp. */
    private static final float GAP_DP = 8f;

    /** The values of "Quote line color" for the theme's colors, before Account colors' keys. */
    static final String[] THEME_KEYS = {"user_names", "upvotes", "downvotes", "text"};

    /** BaconReader's theme attributes of those colors, which its ThemeHelper holds for the theme in use. */
    private static final String[] THEME_ATTRIBUTES = {"linkColor", "upvoteColor", "downvoteColor", "textColor"};

    private ClearerQuotesPatch() {
    }

    /**
     * Injected right after RedditSpannerBase.appendElementInternal makes the QuoteSpan of a quote: the span it sets
     * instead, a {@link QuoteBar}, in place of Android's default.
     */
    public static QuoteSpan quoteBar(QuoteSpan original) {
        return new QuoteBar();
    }

    /** Every value "Quote line color" offers: the theme's colors, then Account colors'. */
    static String[] keys() {
        String[] keys = new String[THEME_KEYS.length + ColorPalette.KEYS.length];
        System.arraycopy(THEME_KEYS, 0, keys, 0, THEME_KEYS.length);
        System.arraycopy(ColorPalette.KEYS, 0, keys, THEME_KEYS.length, ColorPalette.KEYS.length);
        return keys;
    }

    /** The index of the color picked among {@link #keys()}, the theme's user names for a value no longer offered. */
    static int picked() {
        String value = Settings.QUOTE_LINE_COLOR.get();
        String[] keys = keys();
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(value)) return i;
        }
        return 0;
    }

    /** The name of the color at {@code index} among {@link #keys()}. */
    static String name(int index) {
        return index < THEME_KEYS.length
                ? str("revanced_baconreader_quote_line_color_" + THEME_KEYS[index])
                : ColorPalette.name(index - THEME_KEYS.length);
    }

    /** The color at {@code index} among {@link #keys()}, in the theme in use. */
    static int color(int index) {
        return index < THEME_KEYS.length
                ? ThemeHelper.getData(ResourceUtils.getIdentifier(ResourceType.ATTR, THEME_ATTRIBUTES[index]))
                : ColorPalette.COLORS[index - THEME_KEYS.length];
    }

    /** The color of the line, or {@code text}, the quote's own text color, for "Theme: text". */
    private static int lineColor(int text) {
        try {
            int picked = picked();
            return THEME_KEYS[3].equals(keys()[picked]) ? text : color(picked);
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not read the quote line's color", ex);
            return text;
        }
    }

    /**
     * A quote's line, in the color "Quote line color" picks, with a gap before the text. Still a QuoteSpan, for
     * anything that looks quotes up by their class.
     */
    public static final class QuoteBar extends QuoteSpan {
        private final float stripe;
        private final float gap;

        public QuoteBar() {
            float density = Resources.getSystem().getDisplayMetrics().density;
            stripe = STRIPE_DP * density;
            gap = GAP_DP * density;
        }

        @Override
        public int getLeadingMargin(boolean first) {
            return (int) (stripe + gap);
        }

        @Override
        public void drawLeadingMargin(Canvas canvas, Paint paint, int x, int dir, int top, int baseline, int bottom,
                                      CharSequence text, int start, int end, boolean first, Layout layout) {
            Paint.Style style = paint.getStyle();
            int color = paint.getColor();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(lineColor(color));
            canvas.drawRect(x, top, x + dir * stripe, bottom, paint);
            paint.setStyle(style);
            paint.setColor(color);
        }
    }
}
