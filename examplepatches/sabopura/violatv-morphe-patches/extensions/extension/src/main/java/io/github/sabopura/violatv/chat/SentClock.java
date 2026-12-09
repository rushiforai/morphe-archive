package io.github.sabopura.violatv.chat;

import android.os.SystemClock;

import java.util.Map;
import java.util.function.LongSupplier;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Journal;
import io.github.sabopura.violatv.core.Settings;

/**
 * How far the phone's clock is from Twitch's, learned from the "tmi-sent-ts" of messages as they come (QA 1.1.0,
 * Q6-R2-07, Q13d): on a phone whose clock was set by hand a minute off, every message would read as history, and
 * danmaku would not fly, chat.layers never split nor chat.mentions vibrate.
 *
 * <p>Each message's lag is when it came, by the phone's clock, less when it was sent, by Twitch's: the phone's offset
 * plus how old the message is. So the offset is never more than the least lag heard. While live messages come, their
 * lags hold level; in history (the chat's recent messages as it opens, a thread's old replies) each one's lag is below
 * the one before. The least is trusted once two messages, a second apart and [SETTLE_MS] after it last fell, came
 * within [TOL_MS] of it; it falling by more than [EPS_MS] takes the trust back until it is borne out again. Until then
 * the phone's clock is taken as it is, which is right on a phone set right. When the phone's clock is set again (its
 * time moves apart from the time since boot), what was learned is dropped and learned again.
 *
 * <p>Every live message is heard once, as chat.filters' hook makes it into a row ([ChatFilters.message]), while
 * danmaku, chat.layers or chat.mentions is on; never a row bound again while scrolling. An error of the learning stops
 * the learning alone, noted once: the phone's clock is taken from then on.
 */
public final class SentClock {
    /** A fall of the least smaller than this is the wobble of the way, not news of the offset. */
    static final long EPS_MS = 500;
    /** How far above the least a message may come and still bear it out. */
    static final long TOL_MS = 2_000;
    /** How long after the least fell a message may bear it out: more than [TOL_MS], so a message come again never does. */
    static final long SETTLE_MS = 3_000;
    /** How far apart two messages that bear it out come: one batch of history bears it out once at most. */
    static final long APART_MS = 1_000;
    static final long SET_AGAIN_MS = 10_000;
    static LongSupplier boot = SystemClock::elapsedRealtime;
    static LongSupplier wall = System::currentTimeMillis;
    /**
     * The least lag heard; where it stood when it last fell, from which a fall is counted (a busy chat's history falls
     * by less than [EPS_MS] a message and by seconds in all); the time since boot of that fall; the messages that
     * bore it out since and when the last came.
     */
    private static long least;
    private static long base;
    private static long leastAt;
    private static int checks;
    private static long checkedAt;
    /** The phone's clock and the time since boot at the last message. */
    private static long lastWall;
    private static long lastBoot;
    /** The offset taken, once borne out; null takes the phone's clock as it is. Read off the lock, swapped whole. */
    private static volatile Long learned;
    private static volatile boolean failed;

    static {
        forget();
    }

    private SentClock() {
    }

    /** When the message with [tags] was sent, by Twitch's clock; -1 without a time. */
    public static long sent(Map<?, ?> tags) {
        Object sent = tags == null ? null : tags.get("tmi-sent-ts");
        if (sent == null) return -1;
        try {
            return Long.parseLong(String.valueOf(sent));
        } catch (NumberFormatException notATime) {
            return -1;
        }
    }

    /** Whether the clock is learned from messages now: a feature that tells live from history is on, and it never failed. */
    static boolean learns() {
        return !failed && (Settings.enabled(Features.DANMAKU_CHAT) || Settings.enabled(Features.CHAT_LAYERS) || Settings.enabled(Features.CHAT_MENTIONS));
    }

    /** A message with [tags] came just now. */
    static synchronized void heard(Map<?, ?> tags) {
        long sent = sent(tags);
        if (sent < 0) return;
        long now = wall.getAsLong();
        long since = boot.getAsLong();
        // The phone's clock was set again: what was learned of it is no more.
        if (least != Long.MAX_VALUE && Math.abs((now - lastWall) - (since - lastBoot)) > SET_AGAIN_MS) forget();
        lastWall = now;
        lastBoot = since;
        long lag = now - sent;
        if (lag < base - EPS_MS) {
            base = least = lag;
            leastAt = since;
            checks = 0;
        } else {
            least = Math.min(least, lag);
            if (checks < 2 && since - leastAt >= SETTLE_MS && lag <= least + TOL_MS && (checks == 0 || since - checkedAt >= APART_MS)) {
                checks++;
                checkedAt = since;
            }
        }
        learned = checks >= 2 ? Long.valueOf(least) : null;
    }

    /** The learning failed with [error]: the phone's clock is taken from now on, and the error noted once. */
    static synchronized void failed(Throwable error) {
        if (failed) return;
        failed = true;
        learned = null;
        Journal.error("the reading of Twitch's clock failed; the phone's clock is used until the app restarts", error);
    }

    static synchronized void forget() {
        base = least = Long.MAX_VALUE;
        checks = 0;
        learned = null;
    }

    /** Whether the offset of the phone's clock is learned. */
    public static boolean known() {
        return learned != null;
    }

    /** Whether a message sent at [sent] is live at [now] (the phone's clock): sent in the last [within], by Twitch's clock. */
    public static boolean live(long sent, long now, long within) {
        Long skew = learned;
        return Math.abs(now - sent - (skew == null ? 0 : skew)) <= within;
    }
}
