package io.github.sabopura.violatv.playback;

import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.Locale;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D9. Twitch offers speeds only for videos. While the switch is on, a row in the player's settings
 * sets the speed of the player on screen, live streams too, through Twitch's own speed (so Twitch's video
 * speed rows follow it). A live stream faster than 1x catches up to the broadcaster and would then stall,
 * so once it is within [EDGE_MILLIS] it goes back to 1x with a note.
 */
final class Speed {
    private static final int FEATURE = Features.PLAYBACK_SPEED;
    static final float[] RATES = {0.5f, 0.75f, 1f, 1.25f, 1.5f, 1.75f, 2f};
    static final long EDGE_MILLIS = 2_000;
    /** The presenter this row last set a speed other than 1x on (see tick). */
    private static WeakReference<Object> sped = new WeakReference<>(null);

    private static long catchUntil;

    private Speed() {
    }

    /** The speed of the player on screen (1x when Twitch has set none). */
    static float current() {
        Object player = OnScreen.presenter();
        Float rate = player == null ? null : PlayerEvents.rateOf(player);
        return rate == null ? 1f : rate;
    }

    static String format(float rate) {
        String number = rate == Math.round(rate) ? String.valueOf(Math.round(rate)) : String.format(Locale.ROOT, "%s", rate);
        return number + "x";
    }

    static String label() {
        return Notice.text("Playback speed: ", "再生速度：") + format(current());
    }

    static String[] labels() {
        String[] labels = new String[RATES.length];
        for (int i = 0; i < RATES.length; i++) labels[i] = format(RATES[i]);
        return labels;
    }

    /** The row's tap: the speeds in a sheet from the bottom (PickSheet), as the sleep timer's, the current one ticked. */
    static void choose() {
        Object player = OnScreen.presenter();
        View shown = OnScreen.view();
        if (player == null || shown == null) return;
        String[] labels = labels();
        int checked = -1;
        float now = current();
        for (int i = 0; i < RATES.length; i++) {
            if (Math.abs(RATES[i] - now) < 0.01f) checked = i;
        }
        PickSheet.show(shown.getContext(), FEATURE, Notice.text("Playback speed", "再生速度"), labels, checked, which -> {
            set(player, RATES[which]);
            PlayerMenu.refresh();
        });
    }

    static void set(Object player, float rate) {
        try {
            catchUntil = 0;
            PlayerEvents.setRate(player, rate);
            sped = new WeakReference<>(rate == 1f ? null : player);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static long delay() {
        Object player = OnScreen.presenter();
        return OnScreen.live(player) ? PlayerEvents.latencyOf(OnScreen.media(player)) : 0;
    }

    private static long goal() {
        return PlayerEvents.applied(Features.PLAYBACK_KEEP_LATENCY) && KeepLatency.on()
                ? Math.max(EDGE_MILLIS, KeepLatency.target()) : EDGE_MILLIS;
    }

    static boolean canCatchUp() {
        return current() == 1f && delay() >= goal() + 3_000;
    }

    static void catchUp() {
        Object player = OnScreen.presenter();
        set(player, 1.5f);
        catchUntil = SystemClock.uptimeMillis() + 60_000;
        PlayerMenu.refresh();
    }

    /**
     * Each tick of the player on screen: a live stream faster than 1x goes back to 1x at the broadcaster's edge. Switched
     * off (or ViolaTV paused) while a live stream plays at a speed set here, it goes back to 1x: Twitch has no speed for
     * live streams, and nothing would bring it back at the edge (G6, QA 1.1.0, Q6-V3); while IVS restarts (no IVS player
     * yet, so whether it is live is not known) it is asked again at the next tick (Q6-W7). A video keeps its speed, as
     * Twitch's own speed rows set it too.
     */
    static void tick(Object player, View shown) {
        try {
            if (!on()) {
                if (sped.get() != player || OnScreen.media(player) == null) return;
                sped = new WeakReference<>(null);
                Float rate = PlayerEvents.rateOf(player);
                if (rate != null && rate != 1f && OnScreen.live(player)) PlayerEvents.setRate(player, 1f);
                return;
            }
            Float rate = PlayerEvents.rateOf(player);
            if (rate == null || rate <= 1f || !OnScreen.live(player)) return;
            long latency = PlayerEvents.latencyOf(OnScreen.media(player));
            boolean catching = catchUntil != 0 && sped.get() == player && rate == 1.5f;
            if (catching && (latency <= 0 || SystemClock.uptimeMillis() >= catchUntil)) {
                set(player, 1f);
                Notice.show(shown.getContext(), "Back to 1x", "等速に戻しました");
            } else if (latency > 0 && latency <= (catching ? goal() : EDGE_MILLIS)) {
                set(player, 1f);
                Notice.show(shown.getContext(), "Caught up with the stream: back to 1x", "配信に追いついたので、等速に戻しました");
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
