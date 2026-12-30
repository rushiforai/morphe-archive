package app.southstar21.extension.instagram.look;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.icu.text.BreakIterator;
import android.text.Layout;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.MetricAffectingSpan;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Instagram makes names bold with spans that only change the typeface while the text is drawn
 * (links and its own bold style), so its text is laid out at the regular weight and drawn at the
 * bold one. With its own font the two are nearly as wide; with most other fonts the bold is a few
 * percent wider, so lines break, ellipsize and get trimmed where Instagram's own font wouldn't.
 * This gives such text a span that measures it at the weight it is drawn at, once per layout.
 */
final class FontMeasure {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Font");
    private static final ThreadLocal<TextPaint> PROBE = new ThreadLocal<TextPaint>() {
        @Override
        protected TextPaint initialValue() {
            return new TextPaint();
        }
    };
    private static final ThreadLocal<BreakIterator> CHARS = new ThreadLocal<BreakIterator>() {
        @Override
        protected BreakIterator initialValue() {
            return BreakIterator.getCharacterInstance();
        }
    };
    private static boolean failed;
    private static boolean offsetFailed;

    private FontMeasure() {
    }

    /** Measures its range with the typeface a draw-only span gives it. Draws the same. */
    static final class MeasureAs extends MetricAffectingSpan {
        final Typeface typeface;

        MeasureAs(Typeface typeface) {
            this.typeface = typeface;
        }

        @Override
        public void updateMeasureState(TextPaint paint) {
            paint.setTypeface(typeface);
        }

        @Override
        public void updateDrawState(TextPaint paint) {
            paint.setTypeface(typeface);
        }
    }

    /**
     * [text], or a copy of it with a MeasureAs span over each span that changes the typeface only
     * when drawn. The original is never changed: Instagram keeps and shares its text.
     */
    static CharSequence measured(CharSequence text) {
        Typeface base = FontApply.base;
        if (base == null || failed || !(text instanceof Spanned)) return text;
        try {
            Spanned spanned = (Spanned) text;
            CharacterStyle[] styles = spanned.getSpans(0, spanned.length(), CharacterStyle.class);
            if (styles.length == 0) return text;
            SpannableString copy = null;
            TextPaint probe = PROBE.get();
            for (CharacterStyle style : styles) {
                if (style instanceof MeasureAs) return text;
                if (style instanceof MetricAffectingSpan) continue;
                probe.setTypeface(base);
                style.updateDrawState(probe);
                Typeface drawn = probe.getTypeface();
                if (drawn == null || drawn == base) continue;
                int start = spanned.getSpanStart(style);
                int end = spanned.getSpanEnd(style);
                if (start < 0 || end <= start) continue;
                if (copy == null) copy = new SpannableString(text);
                copy.setSpan(new MeasureAs(drawn), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            return copy != null ? copy : text;
        } catch (Throwable t) {
            failed = true;
            Health.report(FEATURE, t);
            return text;
        }
    }

    /**
     * Paint.getOffsetForAdvance, which Litho uses to make room for its own ellipsis, reads the text
     * as plain characters at the paint's typeface. This measures the spans too (the bold names), so
     * the shortened text fits the line it was cut for.
     */
    static int offsetForAdvance(Paint paint, CharSequence text, int start, int end, int contextStart,
                                int contextEnd, boolean rtl, float advance) {
        if (FontApply.base == null || offsetFailed || rtl || !(text instanceof Spanned)
                || !(paint instanceof TextPaint)) {
            return paint.getOffsetForAdvance(text, start, end, contextStart, contextEnd, rtl, advance);
        }
        try {
            TextPaint p = (TextPaint) paint;
            CharSequence measured = measured(text);
            int lo = start;
            int hi = end;
            // The longest run from start that is no wider than the advance.
            while (lo < hi) {
                int mid = (lo + hi + 1) >>> 1;
                if (Layout.getDesiredWidth(measured, start, mid, p) <= advance) lo = mid;
                else hi = mid - 1;
            }
            // Back to where a character as the reader sees it starts, so the cut never splits an
            // emoji sequence, a flag or a letter from its accent.
            if (lo > start && lo < end) {
                BreakIterator chars = CHARS.get();
                chars.setText(text.subSequence(start, end).toString());
                if (!chars.isBoundary(lo - start)) lo = start + Math.max(0, chars.preceding(lo - start));
            }
            return lo;
        } catch (Throwable t) {
            offsetFailed = true;
            Health.report(FEATURE, t);
            return paint.getOffsetForAdvance(text, start, end, contextStart, contextEnd, rtl, advance);
        }
    }
}
