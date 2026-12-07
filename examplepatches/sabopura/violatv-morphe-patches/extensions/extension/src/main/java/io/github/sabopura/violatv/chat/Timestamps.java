package io.github.sabopura.violatv.chat;

import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.SpannedString;
import android.text.style.ForegroundColorSpan;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.function.LongSupplier;

import io.github.sabopura.violatv.core.ByIdentity;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature E6, and the one hook of a chat line's last step. Twitch shows a time in front of the messages of
 * a channel's history, and none for the messages that arrive while watching. A live line's text is made by a maker
 * (a lambda over the live message, which keeps the time it was sent) into a span group, at each bind; the group's parts
 * (time, badges, name, message) are joined into its text in one of two methods of the group. While the switch is on, a
 * line of the live chat without a time gets the time its message was sent, in Twitch's format: the same at every bind
 * (the group is made anew each bind; a time taken when a line was first joined changed whenever a line was drawn again,
 * Q6-R2-36). A message the viewer sent shows before Twitch hears it back, without its time: it gets the time it was
 * first shown, the same at every bind. A line no live message made keeps Twitch's look: a video's chat replay showed
 * the time of day it was watched (2026-12-01, Q8-10). The same hook then lets feature E10 (ChatInfo) add its taps.
 * Where the patch can't find the live line's maker (a newer Twitch), a line without a time gets the time it was first
 * joined, as in 1.0.0, rather than none (QA 1.1.0, Q11).
 *
 * Which lines get a time (Twitch 32.2.0): the live chat's messages, the viewer's own included, and whispers (their rows
 * are made by the same maker); and the reply bar quotes a live message with its time, as Twitch's quotes a message of
 * the history with its own. Twitch draws a reply thread's rows, Hype Chats, announcements and subscriptions with
 * other makers, and the chat replay of a video keeps its own times: those keep Twitch's look.
 */
public final class Timestamps {
    private static final int FEATURE = Features.CHAT_TIMESTAMPS;
    /** Twitch's grey for secondary text, readable on light and dark. */
    static final int GREY = 0xFF8C8C96;
    /**
     * When the message of each span group a live message's maker made was sent, in seconds, by the group. Twitch's span
     * groups and messages are data classes: two equal ones are two lines (Q12-R3).
     */
    private static final ByIdentity<Long> SENT = new ByIdentity<>();
    /** When each live message without its time (the viewer's own) was first shown, in seconds. */
    private static final ByIdentity<Long> SEEN = new ByIdentity<>();
    /** When each span group was first joined, in seconds, while the live line's maker isn't hooked. */
    private static final ByIdentity<Long> JOINED = new ByIdentity<>();
    static LongSupplier clock = System::currentTimeMillis;

    private Timestamps() {
    }

    /**
     * Hook (ReplaceReturn of the live line's maker, with the maker): notes when the message of the span group [group]
     * was sent, for its joining.
     */
    public static Object made(Object group, Object maker) {
        try {
            Object message = group == null || !on() ? null : message(maker);
            if (message != null) SENT.put(group, sent(message));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return group;
    }

    /** When live [message] was sent, in seconds; for one without its time (the viewer's own), when it was first shown. */
    static long sent(Object message) {
        Long sent = secondsOf(message);
        if (sent != null && sent > 0) return sent;
        Long seen = SEEN.get(message);
        if (seen != null) return seen;
        long now = clock.getAsLong() / 1000;
        SEEN.put(message, now);
        return now;
    }

    /** Hook (ReplaceReturn of the span group's joining, with the group): the time of a live line without one, then E10's taps. */
    public static SpannedString joined(SpannedString text, Object group) {
        SpannedString shown = text;
        try {
            if (text != null && on() && timestampOf(group) == null) {
                Long sent = sentKnown() != 0 ? SENT.get(group) : firstJoined(group);
                if (sent != null) shown = stamped(text, sent * 1000);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return ChatInfo.line(shown);
    }

    /** When [group] was first joined, in seconds. */
    static Long firstJoined(Object group) {
        synchronized (JOINED) {
            Long joined = JOINED.get(group);
            if (joined != null) return joined;
            long now = clock.getAsLong() / 1000;
            JOINED.put(group, now);
            return now;
        }
    }

    /** The live message [maker] makes its line from, or null (a lambda of another kind, which R8 may have merged with it). */
    static Object message(Object maker) {
        try {
            return messageOf(maker);
        } catch (ClassCastException anotherKind) {
            return null;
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

    /** A bridge: the patch fills this with 1 when it hooked the live line's maker (when each message was sent is known). */
    static int sentKnown() {
        return 0;
    }

    /** A bridge: the patch fills this with a read of the span group's time (null when Twitch shows none). */
    static Object timestampOf(Object group) {
        return null;
    }

    /** A bridge: the patch fills this with a read of the maker's live message (a cast that fails for other lambdas). */
    static Object messageOf(Object maker) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's "timestampSeconds" (when it was sent, or null). */
    static Long secondsOf(Object message) {
        return null;
    }
}
