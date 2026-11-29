package io.github.sabopura.violatv.chat;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;

import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E6, and the one hook of a chat line's last step. Twitch shows a time in front of the messages of
 * a channel's history, and none for the messages that arrive while watching. A line's parts (time, badges,
 * name, message) are joined into its text in one of two methods of its span group, each bind. While the switch
 * is on, a line without a time gets the time it was first joined (when it arrived), in Twitch's format. The
 * same hook then lets feature E10 (ChatInfo) add its taps.
 */
public final class Timestamps {
    private static final int FEATURE = Features.CHAT_TIMESTAMPS;
    /** Twitch's grey for secondary text, readable on light and dark. */
    static final int GREY = 0xFF8C8C96;
    /** When each line was first joined, by its span group. */
    private static final Map<Object, Long> FIRST_SEEN = Collections.synchronizedMap(new WeakHashMap<>());

    private Timestamps() {
    }

    /** Hook (ReplaceReturn of the span group's joining, with the group): a time for a line without one, then E10's taps. */
    public static SpannedString joined(SpannedString text, Object group) {
        SpannedString shown = text;
        try {
            if (text != null && on() && timestampOf(group) == null) shown = stamped(text, firstSeen(group));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return ChatInfo.line(shown);
    }

    static long firstSeen(Object group) {
        synchronized (FIRST_SEEN) {
            Long seen = FIRST_SEEN.get(group);
            if (seen == null) FIRST_SEEN.put(group, seen = System.currentTimeMillis());
            return seen;
        }
    }

    /** [text] with [millis] in front, as Twitch writes a time ("H:mm") and in its grey. */
    static SpannedString stamped(SpannedString text, long millis) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        out.append(new SimpleDateFormat("H:mm", Locale.ROOT).format(new Date(millis))).append(' ');
        out.setSpan(new ForegroundColorSpan(GREY), 0, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.append(text);
        return new SpannedString(out);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with a read of the span group's time (null when Twitch shows none). */
    static Object timestampOf(Object group) {
        return null;
    }
}
