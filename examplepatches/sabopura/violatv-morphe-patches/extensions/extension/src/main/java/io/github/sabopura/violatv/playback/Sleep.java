package io.github.sabopura.violatv.playback;

import android.app.AlertDialog;
import android.content.Context;
import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D8. While the switch is on, a row in the player's settings sets a sleep timer: when it runs out,
 * the player pauses the way Twitch pauses it, with background audio too. The time is kept on the wall clock
 * and checked every [CHECK_MILLIS], so a phone that slept meanwhile still stops on time.
 */
final class Sleep {
    private static final int FEATURE = Features.PLAYBACK_SLEEP_TIMER;
    static final int[] MINUTES = {0, 15, 30, 45, 60, 90, 120};
    static final long CHECK_MILLIS = 20_000;
    /** When the timer runs out (System.currentTimeMillis), or 0 while it is off. */
    private static long deadline;
    private static Context app;

    private Sleep() {
    }

    static String label() {
        if (deadline == 0) return Notice.text("Sleep timer: off", "スリープタイマー：オフ");
        long left = Math.max(1, (deadline - System.currentTimeMillis() + 59_999) / 60_000);
        return Notice.text("Sleep timer: " + left + " min left", "スリープタイマー：あと " + left + " 分");
    }

    static String minutes(int minutes) {
        if (minutes == 0) return Notice.text("Off", "オフ");
        return Notice.text(minutes + " minutes", minutes + " 分");
    }

    static void choose() {
        View shown = OnScreen.view();
        if (shown == null) return;
        String[] labels = new String[MINUTES.length];
        for (int i = 0; i < MINUTES.length; i++) labels[i] = minutes(MINUTES[i]);
        new AlertDialog.Builder(shown.getContext())
                .setTitle(Notice.text("Sleep timer", "スリープタイマー"))
                .setItems(labels, (dialog, which) -> {
                    set(shown.getContext(), MINUTES[which], System.currentTimeMillis());
                    PlayerMenu.refresh();
                })
                .show();
    }

    /** Sets the timer to [minutes] from [now] (0 turns it off). */
    static void set(Context context, int minutes, long now) {
        app = context.getApplicationContext();
        deadline = minutes == 0 ? 0 : now + minutes * 60_000L;
        if (deadline != 0) {
            OnScreen.main().removeCallbacks(Sleep::check);
            OnScreen.main().postDelayed(Sleep::check, Math.min(CHECK_MILLIS, deadline - now));
        }
    }

    static void check() {
        try {
            if (deadline == 0) return;
            long now = System.currentTimeMillis();
            if (now < deadline) {
                OnScreen.main().postDelayed(Sleep::check, Math.min(CHECK_MILLIS, deadline - now));
                return;
            }
            deadline = 0;
            if (!on()) return;
            Object player = OnScreen.last();
            if (player == null) return;
            PlayerEvents.pause(player);
            if (app != null) Notice.show(app, "Sleep timer: paused", "スリープタイマーで止めました");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
