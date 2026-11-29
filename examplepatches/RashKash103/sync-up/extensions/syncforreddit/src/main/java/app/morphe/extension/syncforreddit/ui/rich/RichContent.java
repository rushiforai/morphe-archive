package app.morphe.extension.syncforreddit.ui.rich;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Spanned;
import android.text.style.ReplacementSpan;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;

/**
 * Lets a patch put something drawn, rather than written, into a post or a comment.
 *
 * <p><b>Why this exists.</b> Sync has no slot for a widget. A body is drawn by one text view out
 * of one builder, and the converter that fills it understands a fixed set of HTML tags —
 * <code>a b big blockquote br cite code del div em hr i img li ol p s small strong sub sup tt u
 * ul</code> — with no tag of our own and no colour attribute anywhere. Putting a real view into
 * the post instead means the feed's recycled rows, a different layout for each of Sync's view
 * types, and the comments screen besides: a great deal of machinery to hold upright for something
 * cosmetic.
 *
 * <p><b>How it works instead.</b> A patch writes a marker into the body it is already building,
 * as ordinary characters, from {@link #open} and {@link #close}. They are private-use characters,
 * so nothing in a real post can be mistaken for them, and the converter carries them through as
 * text. {@link #decorate} is then called on the builder the moment the parse has filled it, and
 * lays the drawer's span over whatever the markers enclosed.
 *
 * <p><b>The markers are covered rather than cut out.</b> The builder will set a span over a run
 * but has no way to remove one, so each marker keeps its characters and is covered by a span that
 * occupies no width and draws nothing. The reader sees none of it, and nothing has to reach into
 * the builder's own text.
 *
 * <p><b>Where this reaches.</b> The hook is the HTML parse itself, so every body the app builds
 * comes through: a post, a comment, and the shortened preview under a feed row. None of them is
 * patched separately. Note that it is the <em>parse</em> and not the builder's own finish — a
 * post's body never calls that one, because the view is handed the builder rather than the text,
 * which is measured and cost two rounds to find.
 *
 * <p><b>Adding a kind.</b> Write a {@link Drawer} and add one line to the registry below. The
 * patch that writes the marker needs no bytecode of its own beyond depending on
 * <code>richContent</code>, and nothing here is touched again.
 *
 * <p><b>One edge.</b> A marker is stored with the body it was written into, so a body cached by a
 * build that had a drawer and read by one that does not still carries it. An unknown kind is
 * therefore covered over in the same way rather than left to draw as a row of empty boxes.
 *
 * @noinspection unused
 */
public final class RichContent {
    /**
     * The marker characters, from the Private Use Area so that no real post can hold them, and
     * valid XML, which matters: the converter is a SAX parse and would refuse a control
     * character.
     *
     * <p>A marker reads {@code OPENS kind SPLITS payload SHUTS} … {@code CLOSES}.
     */
    private static final char OPENS = '';

    private static final char SHUTS = '';

    private static final char CLOSES = '';

    private static final char SPLITS = '';

    private static final int SPAN_FLAGS = Spanned.SPAN_EXCLUSIVE_EXCLUSIVE;

    /** Every kind that can be drawn. One line per {@link Drawer}. */
    private static final Map<String, Drawer> DRAWERS = new HashMap<>();

    static {
        register(new BarDrawer());
        register(new RightDrawer());
        register(new SwapDrawer());
    }

    private RichContent() {}

    private static void register(Drawer drawer) {
        DRAWERS.put(drawer.kind(), drawer);
    }

    /**
     * @return The characters to write into a body in front of the words to be drawn over. The
     *         payload is handed back to the drawer untouched, so it must hold no marker
     *         character; nothing that builds one has any reason to.
     */
    public static String open(String kind, String payload) {
        return OPENS + kind + SPLITS + payload + SHUTS;
    }

    /** @return The characters to write after those words. */
    public static String close() {
        return String.valueOf(CLOSES);
    }

    /**
     * Called with the builder the moment the HTML parse has filled it.
     *
     * <p>Almost every body holds no marker, and that case costs one scan of the characters and
     * nothing else.
     */
    public static void decorate(@Nullable oc.c builder) {
        if (builder == null) {
            return;
        }
        try {
            String text = builder.toString();
            if (text == null || text.indexOf(OPENS) < 0) {
                return;
            }

            int from = 0;
            while (true) {
                int opens = text.indexOf(OPENS, from);
                if (opens < 0) {
                    break;
                }
                int shuts = text.indexOf(SHUTS, opens + 1);
                if (shuts < 0) {
                    break;
                }
                int closes = text.indexOf(CLOSES, shuts + 1);
                if (closes < 0) {
                    break;
                }
                from = closes + 1;

                String head = text.substring(opens + 1, shuts);
                int splits = head.indexOf(SPLITS);
                String kind = splits < 0 ? head : head.substring(0, splits);
                String payload = splits < 0 ? "" : head.substring(splits + 1);

                // Both markers go, whether or not anything draws them, so that a kind this build
                // does not know still reads as a post rather than as a row of empty boxes.
                builder.s(new Hidden(), opens, shuts + 1, SPAN_FLAGS);
                builder.s(new Hidden(), closes, closes + 1, SPAN_FLAGS);

                Drawer drawer = DRAWERS.get(kind);
                if (drawer == null) {
                    Logger.printDebug(() -> "rich: nothing draws " + kind);
                    continue;
                }
                if (closes <= shuts + 1) {
                    continue;
                }
                Object span = drawer.spanFor(payload);
                if (span != null) {
                    builder.s(span, shuts + 1, closes, SPAN_FLAGS);
                }
            }
        } catch (Throwable ex) {
            // A body that draws as written is far better than one that does not draw at all.
            Logger.printInfo(() -> "rich: could not draw into a body: " + ex);
        }
    }

    /**
     * Called with text on its way somewhere nothing can be drawn.
     *
     * <p>Sync keeps a shortened plain-text copy of every body for the row under a feed, taken
     * from the built HTML with the tags already stripped out. It never reaches a parse, so a
     * marker left in it is drawn to the reader exactly as it is written — a run of unreadable
     * characters in the middle of the words, which is what a feed of polls looked like.
     *
     * @return The same text with every marker replaced by whatever its drawer says the words
     *         come to without the drawing, or exactly what was passed where there are none.
     */
    public static String plain(@Nullable String text) {
        if (text == null || text.indexOf(OPENS) < 0) {
            return text;
        }
        try {
            StringBuilder out = new StringBuilder(text.length());
            int from = 0;
            while (true) {
                int opens = text.indexOf(OPENS, from);
                if (opens < 0) {
                    break;
                }
                int shuts = text.indexOf(SHUTS, opens + 1);
                if (shuts < 0) {
                    break;
                }
                int closes = matchingClose(text, shuts + 1);
                if (closes < 0) {
                    break;
                }

                String head = text.substring(opens + 1, shuts);
                int splits = head.indexOf(SPLITS);
                String kind = splits < 0 ? head : head.substring(0, splits);
                String payload = splits < 0 ? "" : head.substring(splits + 1);

                out.append(text, from, opens);
                Drawer drawer = DRAWERS.get(kind);
                if (drawer != null) {
                    // The marker *and* what it enclosed, because what was drawn is not
                    // necessarily what should be read: an option's words belong under its bar
                    // and have no business sitting alone in a feed row.
                    out.append(drawer.plain(payload));
                }
                from = closes + 1;
            }
            out.append(text, from, text.length());

            // Taking runs out leaves the blank lines that stood between them.
            return tidy(out.toString());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "rich: could not plainly write a body: " + ex);
            return text;
        }
    }

    /** @return Where the run opened before {@code from} is closed, allowing for nesting. */
    private static int matchingClose(String text, int from) {
        int deep = 0;
        for (int i = from; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == OPENS) {
                deep++;
            } else if (c == CLOSES) {
                if (deep == 0) {
                    return i;
                }
                deep--;
            }
        }
        return -1;
    }

    private static String tidy(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int blank = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == CLOSES) {
                continue;
            }
            if (c == '\n') {
                // Two is a paragraph; any more is the hole something taken out has left.
                if (++blank > 2) {
                    continue;
                }
            } else if (c != ' ' && c != '\t') {
                blank = 0;
            }
            out.append(c);
        }
        return out.toString().trim();
    }

    /** Takes up no room and draws nothing, which is how a marker is made to disappear. */
    private static final class Hidden extends ReplacementSpan {
        @Override
        public int getSize(Paint paint, CharSequence text, int start, int end,
                           @Nullable Paint.FontMetricsInt metrics) {
            return 0;
        }

        @Override
        public void draw(Canvas canvas, CharSequence text, int start, int end, float x, int top,
                         int y, int bottom, Paint paint) {
            // Nothing, on purpose.
        }
    }
}
