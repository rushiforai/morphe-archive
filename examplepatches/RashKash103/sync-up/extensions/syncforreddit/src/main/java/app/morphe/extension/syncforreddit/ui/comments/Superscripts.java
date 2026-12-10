package app.morphe.extension.syncforreddit.ui.comments;

import android.graphics.Paint;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.LineHeightSpan;
import android.text.style.SuperscriptSpan;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;

/**
 * Makes room for a superscript on the first line, which Android does not.
 *
 * <p><b>A comment written entirely as superscript is drawn with its top cut off.</b> Reddit's
 * `^(…)` becomes a {@link SuperscriptSpan}, which lifts the text by half its ascent and shrinks
 * it — and that is <i>all</i> it does: it does not tell the layout that the line now needs more
 * room above the baseline. The first line has nothing above it to borrow from, so the raised
 * glyphs are drawn outside the view and clipped against the author line. Reported as issue #66,
 * against a comment that is one superscript line and nothing else.
 *
 * <p><b>It is Sync's, not this bundle's</b> — measured by opening the same comment in a build
 * carrying nothing but `Spoof client` and `Enable Android debugging`, neither of which touches
 * how a comment is drawn, where it is clipped identically. It is corrected here anyway, because
 * a reader cannot read what is cut off and the correction costs one span.
 *
 * <p><b>The first line and nowhere else, which the first go did not respect.</b> Every line
 * holding a superscript was given the room, on the reasoning that a raised glyph part-way down
 * would otherwise be drawn over the line above it. Measured against a control build carrying
 * every patch but this one: it is not. A superscript further down draws correctly as Sync drew
 * it, because the leading of the line above absorbs a glyph that has been shrunk as well as
 * lifted — so the room asked for there bought nothing and spaced the words out instead. Only the
 * line with nothing above it is short of room.
 *
 * <p><b>And it compounded, which is what made it a bug rather than a nicety.</b>
 * `TextView.setText` wraps a `Spanned` in a new one of its own, so the text read back is never
 * the object that was handed over and a guard asking whether <i>this</i> text had been given
 * room never matched. Each pass laid another span over the same words and each span subtracted
 * its own lift, so every time a row was bound again the words moved further apart. Turning
 * Sync's own `Show website previews` on is what made it plain: a preview marks each link with a
 * superscript number, so a post body carrying four links came out with gaps between its lines
 * several times the height of the text. Reported on issue #64 as previews misbehaving when a
 * comment thread is collapsed and opened, since that is what binds a row again.
 *
 * <p>So the span now asks for a floor rather than a subtraction — applying it twice says the
 * same thing as applying it once — and the text is left alone entirely where it already carries
 * one.
 *
 * @noinspection unused
 */
public final class Superscripts {
    /**
     * How much of the text's own height a superscript is lifted by.
     *
     * <p>`SuperscriptSpan` shifts the baseline up by half the ascent of the paint it is drawn
     * with, so that is what has to be given back. Taken from the paint rather than written down,
     * since a reader choosing a larger text has a larger lift.
     */
    private static final float OF_THE_ASCENT = 0.5f;

    private Superscripts() {}

    /**
     * Called as the view is about to be handed the text that was built for it.
     *
     * <p><b>Deferred by a frame, because the text is not there yet.</b> The call sits at the
     * start of the method that sets it -- nothing can branch over index 0, which is the trap
     * this repository has already paid for twice -- so the spans are only there to read once
     * that method has run. Waiting also means the view has been laid out, which is what says
     * which superscript is on the first line.
     */
    public static void makeRoom(Object view) {
        if (!(view instanceof TextView)) {
            return;
        }
        TextView text = (TextView) view;
        text.post(() -> room(text));
    }

    private static void room(TextView view) {
        try {
            CharSequence said = view.getText();
            if (said == null || said.length() == 0 || !(said instanceof Spanned)) {
                return;
            }
            Spanned spanned = (Spanned) said;

            // Already given room. Asked of the text itself rather than of a note kept beside
            // the view, because `setText` hands back a copy and a note can never match it.
            if (spanned.getSpans(0, said.length(), Room.class).length > 0) {
                return;
            }

            SuperscriptSpan[] raised =
                    spanned.getSpans(0, said.length(), SuperscriptSpan.class);
            if (raised.length == 0) {
                return;
            }

            int lift = Math.round(-view.getPaint().ascent() * OF_THE_ASCENT);
            if (lift <= 0) {
                return;
            }

            int from = -1;
            int to = -1;
            for (SuperscriptSpan one : raised) {
                int start = spanned.getSpanStart(one);
                int end = spanned.getSpanEnd(one);
                // Only something the text opens with can be on the line with nothing above it.
                if (start != 0 || end <= start) {
                    continue;
                }
                from = start;
                to = Math.max(to, end);
            }
            if (from < 0 || to <= from) {
                // The superscripts are all somewhere the line above makes room for. Leave the
                // text exactly as Sync built it: handing it back costs a second layout and buys
                // nothing.
                return;
            }

            Paint.FontMetricsInt asked = view.getPaint().getFontMetricsInt();
            SpannableString room = new SpannableString(said);
            room.setSpan(
                    new Room(asked.ascent - lift, asked.top - lift),
                    from,
                    to,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            view.setText(room);
        } catch (Throwable ex) {
            // A comment drawn as Sync drew it is a far better outcome than one that throws.
            Logger.printInfo(() -> "superscripts: could not make room: " + ex);
        }
    }

    /**
     * Asks the line it covers for enough room above the baseline for a lifted glyph.
     *
     * <p><b>A floor, not a subtraction.</b> Saying it twice has to say the same thing as saying
     * it once: a line can carry more than one of these, a row is bound again every time it is
     * reused, and the first go subtracted its own lift each time — which is how a post body came
     * to be drawn with several lines' worth of space between its words.
     */
    private static final class Room implements LineHeightSpan {
        private final int ascent;

        private final int top;

        private Room(int ascent, int top) {
            this.ascent = ascent;
            this.top = top;
        }

        @Override
        public void chooseHeight(CharSequence text, int start, int end, int spanstartv,
                                 int lineHeight, Paint.FontMetricsInt metrics) {
            // Both, because a text view measures with `top` and draws against `ascent`, and
            // giving back only one leaves the glyphs either clipped or overlapping.
            metrics.ascent = Math.min(metrics.ascent, ascent);
            metrics.top = Math.min(metrics.top, top);
        }
    }
}
