package io.github.sabopura.violatv.rewards;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature F3. Twitch's Drops banner above the chat counts down a minute and goes when the countdown ends.
 * Its state is made with the time left (Math.max of the time to the end and 0). While the switch is on, the
 * time left is a value no real countdown has (more than the whole minute), and where the banner shows, such a
 * countdown is not started, so the banner stays until the viewer closes it or the Drop changes.
 */
public final class DropsBanner {
    private static final int FEATURE = Features.REWARDS_DROPS_BANNER;
    /** The whole countdown, as Twitch makes it. */
    static final long MINUTE = 60_000;

    private DropsBanner() {
    }

    /** Hook (ReplaceCalls of Math.max(long, long) where the Drops banner's state is made): more than a minute while on. */
    public static long remaining(long left, long none) {
        try {
            if (on()) return MINUTE + 1;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return Math.max(left, none);
    }

    /** Hook (ReplaceCalls of the highlight view's countdown start): no countdown for a banner kept on screen. */
    public static void start(Object view, Object countdown) {
        Object started = countdown;
        try {
            if (countdown != null && remainingOf(countdown) > durationOf(countdown)) started = null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        countdown(view, started);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with the highlight view's countdown start (null stops it). */
    static void countdown(Object view, Object countdown) {
    }

    /** A bridge: the patch fills this with a read of a countdown's whole length. */
    static long durationOf(Object countdown) {
        return 0;
    }

    /** A bridge: the patch fills this with a read of a countdown's time left. */
    static long remainingOf(Object countdown) {
        return 0;
    }
}
