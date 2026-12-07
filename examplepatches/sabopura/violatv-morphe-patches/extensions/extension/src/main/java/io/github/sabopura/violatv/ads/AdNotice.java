package io.github.sabopura.violatv.ads;

import android.text.Annotation;
import android.text.Spanned;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature A9. During an ad, Twitch writes a line under the video ("Thanks for watching this ad to support …", or
 * which kind of ad it is), beside the small picture of the stream it may show there. It writes the line when an ad
 * begins and takes it away only when the last ad of the break ends, so a break that A1 plays from another session,
 * or that A2 covers, can leave it standing over the stream. While the switch is on, the line is hidden when a break
 * is being avoided (A1) or covered (A2), unless it names a channel the viewer supports (A8); an ad that plays as
 * Twitch's keeps it. While the ad bar shows, the line is looked at again every [CHECK_MILLIS], so a break those
 * features take up after Twitch wrote it, or a change in the settings, counts at once. Only the lines ViolaTV hid
 * are shown again.
 */
public final class AdNotice {
    private static final int FEATURE = Features.ADS_AD_NOTICE;
    /** The annotation Twitch's text gives the channel's name ("bold=channelName"). */
    static final String CHANNEL = "channelName";
    static final long CHECK_MILLIS = 1_000;
    /** How long after Twitch wrote a line it is looked at, at most: the longest breaks, with slack. */
    static final long WATCH_MILLIS = StreamAds.LONGEST_MILLIS + 60_000;
    /** The lines ViolaTV hid. */
    private static final Map<TextView, Boolean> HIDDEN = Collections.synchronizedMap(new WeakHashMap<>());
    /** The lines Twitch wrote, with what it wrote, while they are looked at; a new write ends the last one's checks. */
    private static final Map<TextView, Written> WRITTEN = Collections.synchronizedMap(new WeakHashMap<>());

    /** One write of Twitch's: its text, and when. */
    static final class Written {
        final CharSequence text;
        final long at;

        Written(CharSequence text, long at) {
            this.text = text;
            this.at = at;
        }
    }

    private AdNotice() {
    }

    /** Hook (ReplaceCalls of the notice's setText): the line is hidden or shown again, then gets Twitch's text. */
    public static void text(TextView line, CharSequence text) {
        try {
            Written written = new Written(text, System.currentTimeMillis());
            WRITTEN.put(line, written);
            show(line, !hides(text));
            line.post(() -> check(line, written));
        } catch (Throwable error) {
            failed(line, error);
        }
        line.setText(text);
    }

    /**
     * On the main thread, while the ad bar holding [line] shows: the line is shown again once it no longer goes (the
     * switch, a supported channel, both features off), and hidden once a break is avoided or covered. A line hidden
     * stays hidden when the break ends, as Twitch may leave it standing after.
     */
    static void check(TextView line, Written written) {
        try {
            if (WRITTEN.get(line) != written) return;
            Object parent = line.getParent();
            if (System.currentTimeMillis() - written.at > WATCH_MILLIS || !line.isAttachedToWindow()
                    || !(parent instanceof View) || !((View) parent).isShown()) {
                WRITTEN.remove(line);
                return;
            }
            if (!goes(written.text)) show(line, true);
            else if (avoided(written.text)) show(line, false);
            line.postDelayed(() -> check(line, written), CHECK_MILLIS);
        } catch (Throwable error) {
            failed(line, error);
        }
    }

    /** Whether the line with [text] is hidden now: it may go, and a break is being avoided or covered. */
    static boolean hides(CharSequence text) {
        return goes(text) && avoided(text);
    }

    /** Whether the line with [text] may go: the switch is on, one of the two features works, and it names no channel the viewer supports. */
    static boolean goes(CharSequence text) {
        if (!Settings.enabled(FEATURE) || Guard.failed(FEATURE)) return false;
        if (!works(Features.ADS_STITCHED) && !works(Features.ADS_COVER)) return false;
        return !namesSupported(text);
    }

    /**
     * Whether a break is being avoided (A1 serves another session) or covered (A2) now. A line that names its channel
     * counts only that channel's avoided breaks, so another player's (multiview's, say) never hides it.
     */
    static boolean avoided(CharSequence text) {
        return works(Features.ADS_STITCHED) && avoidedFor(namesIn(text)) || works(Features.ADS_COVER) && StreamAds.covering();
    }

    /** Whether A1 avoids a break of one of [names] now, or of any channel when the line names none. */
    private static boolean avoidedFor(List<String> names) {
        if (names.isEmpty()) return StitchedAds.avoiding();
        for (String name : names) if (StitchedAds.avoiding(name)) return true;
        return false;
    }

    static boolean works(int feature) {
        return Settings.working(feature) && !Guard.failed(feature);
    }

    /**
     * Whether [text] names a channel the viewer supports. Twitch marks the channel's name in it with an annotation, and
     * writes it "name", or "表示名 (name)" for a display name in other letters.
     */
    static boolean namesSupported(CharSequence text) {
        for (String name : namesIn(text)) if (Support.watches(name)) return true;
        return false;
    }

    /**
     * The names [text] gives its channel: the name Twitch marks with an annotation, and the user name in "表示名 (name)"
     * for a display name in other letters. Empty when the line names no channel.
     */
    static List<String> namesIn(CharSequence text) {
        List<String> names = new ArrayList<>();
        if (!(text instanceof Spanned)) return names;
        Spanned spanned = (Spanned) text;
        Annotation[] marks = spanned.getSpans(0, spanned.length(), Annotation.class);
        if (marks == null) return names;
        for (Annotation mark : marks) {
            if (!CHANNEL.equals(mark.getValue())) continue;
            int start = spanned.getSpanStart(mark);
            int end = spanned.getSpanEnd(mark);
            if (start < 0 || end <= start || end > spanned.length()) continue;
            String name = spanned.subSequence(start, end).toString().trim();
            names.add(name);
            String user = inParentheses(name);
            if (user != null) names.add(user);
        }
        return names;
    }

    /** The user name in "表示名 (name)", or null. */
    static String inParentheses(String name) {
        int open = name.lastIndexOf('(');
        return open >= 0 && name.endsWith(")") ? name.substring(open + 1, name.length() - 1) : null;
    }

    /** Hides [line] or shows it again; only a line ViolaTV hid is shown. */
    static void show(TextView line, boolean shown) {
        if (!shown) {
            if (!HIDDEN.containsKey(line)) {
                line.setVisibility(View.GONE);
                HIDDEN.put(line, Boolean.TRUE);
            }
        } else if (HIDDEN.remove(line) != null) {
            line.setVisibility(View.VISIBLE);
        }
    }

    /** ViolaTV's own failure: the feature stops and the line shows as Twitch's. */
    private static void failed(TextView line, Throwable error) {
        Guard.failed(FEATURE, error);
        WRITTEN.remove(line);
        try {
            show(line, true);
        } catch (Throwable again) {
            Guard.failed(FEATURE, again);
        }
    }
}
