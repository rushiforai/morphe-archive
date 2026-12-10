package io.github.sabopura.violatv.playback;

import android.text.TextPaint;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Chronometer;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.appearance.NocturneFit;

/**
 * The row of the player's live controls. Twitch lays the time live (stream_uptime_label) and the viewers
 * (stream_stats_text) from the row's start and its buttons from the end, with nothing between to keep them apart. Two
 * features lengthen the first two: how long the stream usually runs, after the time (StreamRhythm), and the delay, after
 * the viewers (Latency). This is the one place that decides what both say, from what both offer, so neither takes the
 * room the other counted on, whichever ticks first: the longest of PLANS that ends before the nearest button. The
 * rhythm gives way first (long, short, none), then the delay (whole, brief, none).
 *
 * Each text is measured as Twitch would draw it without ViolaTV's fitting (Twitch's spacing: NocturneFit may have set
 * the time's closer) and with each digit at its widest, so a count or a time ticking on doesn't move it; and a longer
 * plan comes back only with SLACK_EMS of room to spare, so a row on the edge doesn't flip back and forth. Before the
 * delay is known its room is kept anyway, so the rhythm doesn't take it and give it back a moment later. The row is
 * read in its own direction: right to left, its start is on the right and the buttons are on the left.
 */
final class RowRoom {
    /** The plans, longest first: the delay's text (0 whole, 1 brief, 2 none) and the rhythm's (0 long, 1 short, 2 none). */
    static final int[][] PLANS = {{0, 0}, {0, 1}, {0, 2}, {1, 2}, {2, 2}};
    static final int WHOLE = 0;
    static final int BRIEF = 1;
    static final int NONE = 2;
    /** The room, in the viewers' text sizes, a longer plan needs to spare before it comes back. */
    static final float SLACK_EMS = 0.75f;
    /** The plan each row shows now (its index in PLANS). */
    private static final Map<ViewGroup, Integer> SHOWN = new WeakHashMap<>();

    private RowRoom() {
    }

    /** The delay's text Latency shows after [stats] (WHOLE, BRIEF or NONE), or -1 before the row is laid out. */
    static int delay(TextView stats) {
        int plan = plan(stats.getParent() instanceof ViewGroup ? (ViewGroup) stats.getParent() : null, StreamRhythm.UPTIME, stats);
        return plan < 0 ? -1 : PLANS[plan][0];
    }

    /** The rhythm's text StreamRhythm shows after [uptime] (WHOLE for the long one, BRIEF, NONE), or -1 before layout. */
    static int rhythm(Chronometer uptime) {
        int plan = plan(uptime.getParent() instanceof ViewGroup ? (ViewGroup) uptime.getParent() : null, StreamRhythm.STATS, uptime);
        return plan < 0 ? -1 : PLANS[plan][1];
    }

    /**
     * The plan for [row], which holds [known] and the view named [other]; -1 before it is laid out. While Twitch has
     * shown the time or the viewers and not laid them out yet, the row keeps the plan it has.
     */
    static int plan(ViewGroup row, String other, View known) {
        if (row == null || row.getWidth() == 0) return -1;
        View found = row.findViewById(PlayerEvents.id(row, other));
        View uptime = known instanceof Chronometer ? known : found;
        View stats = known instanceof Chronometer ? found : known;
        Chronometer time = uptime instanceof Chronometer && uptime.getVisibility() == View.VISIBLE ? (Chronometer) uptime : null;
        TextView viewers = stats instanceof TextView && stats.getVisibility() == View.VISIBLE ? (TextView) stats : null;
        // The row's texts start with the time, or with the viewers where Twitch shows no time.
        View first = time != null ? time : viewers;
        if (first == null) return -1;
        if ((time != null && time.getHeight() == 0) || (viewers != null && viewers.getHeight() == 0)) {
            Integer kept = SHOWN.get(row);
            return kept == null ? -1 : kept;
        }
        String[] rhythms = time == null ? null : StreamRhythm.offered(time);
        String[] delays = viewers == null ? null : Latency.offered(viewers);
        boolean rtl = row.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int room = end(row, first, viewers, rtl) - start(row, first, rtl);
        int gap = time == null || viewers == null ? 0 : margin(time, false) + margin(viewers, true);
        float slack = SLACK_EMS * (viewers == null ? time.getTextSize() : viewers.getTextSize());
        Integer shown = SHOWN.get(row);
        int chosen = PLANS.length - 1;
        for (int i = 0; i < PLANS.length; i++) {
            int need = time == null ? 0 : timeWidth(time, text(rhythms, PLANS[i][1]));
            if (viewers != null) need += gap + width(viewers, Latency.countOf(viewers) + text(delays, PLANS[i][0]));
            if (need + (shown != null && i < shown ? slack : 0) <= room) {
                chosen = i;
                break;
            }
        }
        SHOWN.put(row, chosen);
        return chosen;
    }

    /** The [way]'th of [texts] (none for NONE or without texts). */
    static String text(String[] texts, int way) {
        return texts == null || way >= texts.length || texts[way] == null ? "" : texts[way];
    }

    /** Where [first] starts, from the row's start (its left, or its right in a right-to-left row). */
    static int start(ViewGroup row, View first, boolean rtl) {
        return rtl ? row.getWidth() - first.getRight() : first.getLeft();
    }

    /**
     * Where the time and the viewers must end, from the row's start: the start of the nearest visible view in the row
     * (overlapping [first] from top to bottom) that starts after [first], other than the viewers; or the row's end.
     */
    static int end(ViewGroup row, View first, View stats, boolean rtl) {
        int from = start(row, first, rtl);
        int end = row.getWidth() - (rtl ? row.getPaddingLeft() : row.getPaddingRight());
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            if (child == first || child == stats || child.getVisibility() != View.VISIBLE
                || child.getTop() >= first.getBottom() || child.getBottom() <= first.getTop()) continue;
            int at = rtl ? row.getWidth() - child.getRight() : child.getLeft();
            if (at > from) end = Math.min(end, at);
        }
        return end;
    }

    /** [view]'s margin at its start ([start]) or end, as its layout sets it. */
    static int margin(View view, boolean start) {
        ViewGroup.LayoutParams place = view.getLayoutParams();
        if (!(place instanceof ViewGroup.MarginLayoutParams)) return 0;
        ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) place;
        return start ? margins.getMarginStart() : margins.getMarginEnd();
    }

    /**
     * The width the time takes with [after] after it: Twitch's ems alone (its layout's width, which NocturneFit fits
     * the time into), else its letters and padding, at least Twitch's ems.
     */
    static int timeWidth(Chronometer uptime, String after) {
        int ems = Math.max(uptime.getMinEms(), uptime.getMaxEms());
        int twitch = ems > 0 ? ems * uptime.getLineHeight() : 0;
        if (after.isEmpty() && ems > 0) return twitch;
        return Math.max(twitch, width(uptime, timeOf(uptime) + after));
    }

    /** The time [uptime] shows, without a rhythm after it. */
    static String timeOf(Chronometer uptime) {
        String shown = String.valueOf(uptime.getText());
        String format = uptime.getFormat();
        if (format != null && format.startsWith("%s") && shown.endsWith(format.substring(2))) {
            shown = shown.substring(0, shown.length() - (format.length() - 2));
        }
        return shown;
    }

    /** The width [view] takes with [text] in it, its padding too: in Twitch's spacing, each digit at its widest. */
    static int width(TextView view, String text) {
        TextPaint paint = NocturneFit.twitchPaint(view);
        return (int) Math.ceil(paint.measureText(NocturneFit.widestDigits(text, paint))) + view.getCompoundPaddingLeft() + view.getCompoundPaddingRight();
    }
}
