package app.variablenine.archive.editor;

import android.graphics.Typeface;
import android.os.Build;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.QuoteSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.SuperscriptSpan;
import android.text.style.TypefaceSpan;
import android.text.style.UnderlineSpan;

import java.lang.ref.WeakReference;
import java.util.List;

import app.variablenine.archive.core.Switches;
import app.variablenine.archive.core.Switches.Switch;

/**
 * Draws a comment that is being written the way its markdown will come out: what stands
 * between two signs bold, in italics, struck through and so on, and the signs themselves
 * in grey. The text is not changed by a single letter. Only how it is drawn is.
 *
 * <p>The app's editor for comments is not one that can be handed styled text. So this
 * works one step further down, where the app turns any text it is about to draw into the
 * form Android lays out ({@link #styled}, called from the app's code for every paragraph
 * of text anywhere in the app). A text is touched there only if it is, letter for letter,
 * the one the editor for comments holds at that moment, which the editor tells
 * ({@link #value}, {@link #state}). Everything else goes back as it came, after one
 * comparison.</p>
 *
 * <p>The app's own classes have other names in every version, so they are not named
 * here. What the editor holds is read from what it says of itself as a text.</p>
 */
public final class Preview {

    /** The signs: grey enough to step back on a light page and on a dark one. */
    static final int GREY = 0xFF8A8D91;
    /** Links, on a light page and on a dark one. */
    static final int BLUE = 0xFF4C8DF6;
    private static final int BEHIND_CODE = 0x30808080;
    private static final int BEHIND_SPOILER = 0x66808080;
    /** How much larger the headings are drawn, from the first order to the sixth. */
    private static final float[] HEADINGS = {1.5f, 1.35f, 1.2f, 1.1f, 1.05f, 1f};

    private static final String VALUE_BEGINS = "TextFieldValue(text='";
    private static final String VALUE_GOES_ON = "', selection=";
    private static final String STATE_BEGINS = "TextFieldState(selection=";
    private static final String STATE_GOES_ON = ", text=\"";
    private static final String STATE_ENDS = "\")";

    /** What the editor was last about to show, as the app holds it. It never changes once made. */
    private static volatile Object value;
    /** That same object and the text read from it, so that it is read once. */
    private static volatile Object[] read;
    /** Where the editor keeps its text, if it keeps it in something that changes. */
    private static volatile WeakReference<Object> state;

    private Preview() {
    }

    /** For tests: no editor was seen. */
    static void reset() {
        value = null;
        read = null;
        state = null;
    }

    /**
     * Called by the app's editor for comments each time it puts itself together, with the
     * text it is about to show, in the form the app holds it. Never throws.
     */
    public static void value(Object shown) {
        if (shown != null) value = shown;
    }

    /**
     * Called by the app's editor for comments with the place it keeps its text in, if
     * that is one whose text changes while it stays the same. Never throws.
     */
    public static void state(Object kept) {
        try {
            if (kept == null) return;
            WeakReference<Object> now = state;
            if (now == null || now.get() != kept) state = new WeakReference<>(kept);
        } catch (Throwable ignored) {
            // The editor goes on without the preview.
        }
    }

    /**
     * Called by the app for every text it is about to lay out.
     *
     * @return the text itself, or, for the comment that is being written, the same
     *         letters with the marks of how they will be drawn. Never throws.
     */
    public static CharSequence styled(CharSequence text) {
        try {
            if (text == null || (value == null && state == null)) return text;
            int length = text.length();
            if (length < 2 || length > Markdown.LONGEST) return text;
            if (!Switches.on(Switch.PREVIEW) || !written(text)) return text;
            List<Markdown.Span> spans = Markdown.scan(text);
            if (spans.isEmpty()) return text;
            Spannable out = text instanceof Spannable ? (Spannable) text : new SpannableString(text);
            for (Markdown.Span span : spans) mark(out, span);
            return out;
        } catch (Throwable t) {
            // Whatever it is, the app draws its text as it would without this.
            return text;
        }
    }

    /** Whether a text is the one the editor holds. */
    private static boolean written(CharSequence text) {
        Object shown = value;
        if (shown != null) {
            Object[] known = read;
            if (known == null || known[0] != shown) {
                known = new Object[]{shown, valueText(String.valueOf(shown))};
                read = known;
            }
            if (same((String) known[1], text)) return true;
        }
        WeakReference<Object> kept = state;
        Object now = kept == null ? null : kept.get();
        return now != null && same(stateText(String.valueOf(now)), text);
    }

    private static boolean same(String one, CharSequence other) {
        return one != null && one.length() == other.length() && one.contentEquals(other);
    }

    /** The text in what a value says of itself. Null: it is not one that is known here. */
    static String valueText(String says) {
        if (says == null || !says.startsWith(VALUE_BEGINS)) return null;
        // The text may hold anything. What follows it cannot hold these words.
        int end = says.lastIndexOf(VALUE_GOES_ON);
        return end < VALUE_BEGINS.length() ? null : says.substring(VALUE_BEGINS.length(), end);
    }

    /** The text in what a state says of itself. Null: it is not one that is known here. */
    static String stateText(String says) {
        if (says == null || !says.startsWith(STATE_BEGINS) || !says.endsWith(STATE_ENDS)) return null;
        // The selection in front of the text is two numbers. It cannot hold these words.
        int begin = says.indexOf(STATE_GOES_ON);
        if (begin < 0) return null;
        begin += STATE_GOES_ON.length();
        int end = says.length() - STATE_ENDS.length();
        return end < begin ? null : says.substring(begin, end);
    }

    private static void mark(Spannable out, Markdown.Span span) {
        int kind = span.kind;
        switch (kind) {
            case Markdown.MARK:
                set(out, span, new ForegroundColorSpan(GREY));
                break;
            case Markdown.BOLD:
                set(out, span, new StyleSpan(Typeface.BOLD));
                break;
            case Markdown.ITALIC:
                set(out, span, new StyleSpan(Typeface.ITALIC));
                break;
            case Markdown.STRIKE:
                set(out, span, new StrikethroughSpan());
                break;
            case Markdown.CODE:
                set(out, span, new TypefaceSpan("monospace"));
                set(out, span, new BackgroundColorSpan(BEHIND_CODE));
                break;
            case Markdown.SPOILER:
                set(out, span, new BackgroundColorSpan(BEHIND_SPOILER));
                break;
            case Markdown.SUPER:
                set(out, span, new SuperscriptSpan());
                set(out, span, new RelativeSizeSpan(0.8f));
                break;
            case Markdown.LINK:
                set(out, span, new ForegroundColorSpan(BLUE));
                set(out, span, new UnderlineSpan());
                break;
            case Markdown.QUOTE:
                // A bar wide enough to be seen can be asked for from Android 9 on.
                set(out, span, Build.VERSION.SDK_INT >= 28 ? new QuoteSpan(GREY, 6, 18) : new QuoteSpan(GREY));
                break;
            default:
                if (kind >= Markdown.HEADING && kind < Markdown.HEADING + HEADINGS.length) {
                    set(out, span, new StyleSpan(Typeface.BOLD));
                    float larger = HEADINGS[kind - Markdown.HEADING];
                    if (larger != 1f) set(out, span, new RelativeSizeSpan(larger));
                }
        }
    }

    private static void set(Spannable out, Markdown.Span span, Object how) {
        out.setSpan(how, span.start, span.end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}
