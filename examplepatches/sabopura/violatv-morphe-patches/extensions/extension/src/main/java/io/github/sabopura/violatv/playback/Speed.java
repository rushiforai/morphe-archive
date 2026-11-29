package io.github.sabopura.violatv.playback;

import android.app.AlertDialog;
import android.view.View;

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

    /** The row's tap: a list of speeds, the current one checked. */
    static void choose() {
        Object player = OnScreen.presenter();
        View shown = OnScreen.view();
        if (player == null || shown == null) return;
        String[] labels = new String[RATES.length];
        int checked = -1;
        float now = current();
        for (int i = 0; i < RATES.length; i++) {
            labels[i] = format(RATES[i]);
            if (Math.abs(RATES[i] - now) < 0.01f) checked = i;
        }
        new AlertDialog.Builder(shown.getContext())
                .setTitle(Notice.text("Playback speed", "再生速度"))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    set(player, RATES[which]);
                    PlayerMenu.refresh();
                })
                .show();
    }

    static void set(Object player, float rate) {
        try {
            PlayerEvents.setRate(player, rate);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Each tick of the player on screen: a live stream faster than 1x goes back to 1x at the broadcaster's edge. */
    static void tick(Object player, View shown) {
        try {
            if (!on()) return;
            Float rate = PlayerEvents.rateOf(player);
            if (rate == null || rate <= 1f || !OnScreen.live(player)) return;
            long latency = PlayerEvents.latencyOf(OnScreen.media(player));
            if (latency > 0 && latency <= EDGE_MILLIS) {
                PlayerEvents.setRate(player, 1f);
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
