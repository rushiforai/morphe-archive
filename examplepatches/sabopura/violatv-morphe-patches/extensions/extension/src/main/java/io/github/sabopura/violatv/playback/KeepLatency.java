package io.github.sabopura.violatv.playback;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D16. A live stream drifts behind the broadcaster after each stall, and Twitch only catches up by
 * jumping. While the switch is on, the delay of the live stream on screen is held near the chosen value by
 * speed instead: more than [SLACK_MILLIS] behind it plays at [FASTER] until back at the value, more than
 * [SLACK_MILLIS] ahead (too close to stall) at [SLOWER]. A speed the viewer chose (D9) is left alone.
 */
final class KeepLatency {
    private static final int FEATURE = Features.PLAYBACK_KEEP_LATENCY;
    static final long SLACK_MILLIS = 1_500;
    static final float FASTER = 1.1f;
    static final float SLOWER = 0.9f;
    /** The speed ViolaTV set (1 while it set none), and the player it set it on (not held: a player closed goes). */
    private static float set = 1f;
    private static WeakReference<Object> media = new WeakReference<>(null);

    private KeepLatency() {
    }

    static long target() {
        try {
            return Math.round(Double.parseDouble(Settings.choice(Features.CHOICE_PLAYBACK_KEEP_LATENCY_SECONDS)) * 1000);
        } catch (NumberFormatException unknown) {
            return 4_000;
        }
    }

    /** Each tick of the player on screen. */
    static void tick(Object player) {
        try {
            if (!on() || !OnScreen.live(player)) {
                settle();
                return;
            }
            Float chosen = PlayerEvents.rateOf(player);
            if (chosen != null && Math.abs(chosen - 1f) > 0.01f) {
                set = 1f;
                return;
            }
            Object now = OnScreen.media(player);
            long latency = PlayerEvents.latencyOf(now);
            if (now == null || latency <= 0) return;
            float next = next(set, latency, target());
            if (next != set || now != media.get()) {
                PlayerEvents.setSpeed(now, next);
                set = next;
                media = new WeakReference<>(now);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The speed for [latency] when [current] is ViolaTV's speed now: hysteresis around [target]. */
    static float next(float current, long latency, long target) {
        if (latency > target + SLACK_MILLIS) return FASTER;
        if (latency < target - SLACK_MILLIS) return SLOWER;
        if (current == FASTER && latency <= target) return 1f;
        if (current == SLOWER && latency >= target) return 1f;
        return current;
    }

    /**
     * Back to 1x if ViolaTV changed the speed. A player closed meanwhile (the stream left while it caught up) may be
     * one Twitch let go: there is nothing to put back on it (QA 1.1.0, Q6-R1-14).
     */
    static void settle() {
        Object held = media.get();
        media.clear();
        boolean changed = set != 1f;
        set = 1f;
        if (!changed || held == null) return;
        try {
            PlayerEvents.setSpeed(held, 1f);
        } catch (IllegalStateException released) {
            // IVS refuses a player it let go: its speed went with it.
        }
    }

    /** A native player is about to load: IVS keeps its speed across loads, so ViolaTV's goes. */
    static void loading(Object player) {
        try {
            if (set == 1f) return;
            Object loading = PlayerEvents.mediaOf(player);
            if (loading != null && loading == media.get()) settle();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
