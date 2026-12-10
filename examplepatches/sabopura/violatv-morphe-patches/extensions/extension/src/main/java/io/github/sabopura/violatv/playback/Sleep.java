package io.github.sabopura.violatv.playback;

import android.content.Context;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.function.LongSupplier;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D8. While the switch is on, a row in the player's settings sets a sleep timer: after a chosen time, or at
 * the end of the video on screen, the player pauses the way Twitch pauses it, with background audio too. The time is
 * kept on the phone's running time (elapsedRealtime, which counts its sleep too) and checked every [CHECK_MILLIS], so a
 * phone that slept meanwhile still stops on time, and a clock set forward or back (by hand, or another time zone's
 * network) neither pauses at once nor waits a day more (QA 1.1.0, R1b-2: it was the wall clock); a
 * video's end is read from the IVS player (its length, place and speed) every [END_CHECK_MILLIS] at most, so a seek
 * or a speed change moves it. The video is the one of the same presenter and IVS player, so one still being recorded
 * may grow; another player, a video shorter than it was (another video), or the player's close ends the wait without a
 * pause.
 *
 * With the check "fade" ticked, the sound goes down step by step over the last [FADE_MILLIS] and comes back to where it
 * was right after the pause, so the next play is heard. A volume someone else sets meanwhile (Twitch's mute button
 * works by the volume) is theirs: the fade gives that player up until the timer is over, and nothing puts it back.
 */
final class Sleep {
    private static final int FEATURE = Features.PLAYBACK_SLEEP_TIMER;
    static final int[] MINUTES = {0, 15, 30, 45, 60, 90, 120};
    static final long CHECK_MILLIS = 20_000;
    static final long FADE_MILLIS = 60_000;
    static final long FADE_STEP_MILLIS = 1_000;
    /** While a video's end is waited for, how often it is checked: at most, and with little left. */
    static final long END_CHECK_MILLIS = 2_000;
    static final long END_CHECK_CLOSE_MILLIS = 500;
    /** A video is paused this long before its end, so Twitch never sees it end and never moves on to the next one. */
    static final long BEFORE_END_MILLIS = 500;
    /** The phone's running time in milliseconds (a test sets its own). */
    static LongSupplier clock = SystemClock::elapsedRealtime;
    /** When the timer runs out ([clock]), or 0 while it is off or waits for a video's end. */
    private static long deadline;
    /** The presenter whose video's end the timer waits for, its IVS player, and the video's longest length seen. */
    private static WeakReference<Object> video = new WeakReference<>(null);
    private static WeakReference<Object> videoMedia = new WeakReference<>(null);
    private static long videoLength;
    /** The IVS player whose sound the fade lowered, the volume it had, and the volume the fade set last. */
    private static WeakReference<Object> faded = new WeakReference<>(null);
    private static float before;
    private static float lowered;
    /** The IVS player whose volume someone else set during the fade: the fade leaves it alone until the timer is over. */
    private static WeakReference<Object> yielded = new WeakReference<>(null);
    private static Context app;
    /** One runnable, so a check set again replaces the one waiting (a method reference is a new object each time). */
    private static final Runnable CHECK = Sleep::check;

    private Sleep() {
    }

    /** Whether the timer waits for the end of the video [player]'s presenter plays. */
    static boolean endsVideo(Object player) {
        return player != null && video.get() == player;
    }

    static String label() {
        if (video.get() != null) return Notice.text("Sleep timer: at the end of this video", "スリープタイマー：この動画の終わり");
        if (deadline == 0) return Notice.text("Sleep timer: off", "スリープタイマー：オフ");
        long left = Math.max(1, (deadline - clock.getAsLong() + 59_999) / 60_000);
        return Notice.text("Sleep timer: " + left + " min left", "スリープタイマー：あと " + left + " 分");
    }

    static String minutes(int minutes) {
        if (minutes == 0) return Notice.text("Off", "オフ");
        return Notice.text(minutes + " minutes", minutes + " 分");
    }

    /**
     * The row's tap: the times, and "the end of this video" while a video (not a live stream) is on screen, in a sheet
     * from the bottom (PickSheet); Off is ticked while the timer is off, and the end while it waits for one.
     */
    static void choose() {
        View shown = OnScreen.view();
        if (shown == null) return;
        Object player = OnScreen.presenter();
        boolean ends = player != null && OnScreen.media(player) != null && !OnScreen.live(player);
        String[] labels = new String[MINUTES.length + (ends ? 1 : 0)];
        for (int i = 0; i < MINUTES.length; i++) labels[i] = minutes(MINUTES[i]);
        if (ends) labels[MINUTES.length] = Notice.text("End of this video", "この動画の終わり");
        int ticked = video.get() != null ? MINUTES.length : deadline == 0 ? 0 : -1;
        PickSheet.show(shown.getContext(), FEATURE, Notice.text("Sleep timer", "スリープタイマー"), labels, ticked, which -> {
            try {
                if (which < MINUTES.length) set(shown.getContext(), MINUTES[which], clock.getAsLong());
                else atEnd(shown.getContext(), player);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
            PlayerMenu.refresh();
        });
    }

    /** Sets the timer to [minutes] from [now] (0 turns it off). */
    static void set(Context context, int minutes, long now) {
        app = context.getApplicationContext();
        forget();
        deadline = minutes == 0 ? 0 : now + minutes * 60_000L;
        if (deadline != 0) later(Math.min(CHECK_MILLIS, deadline - now));
    }

    /** Sets the timer to the end of the video [player]'s presenter plays now; off for a live stream or a video not loaded. */
    static void atEnd(Context context, Object player) {
        app = context.getApplicationContext();
        forget();
        Object media = OnScreen.media(player);
        if (media == null || OnScreen.live(player)) {
            Notice.show(app, "The video isn't ready yet: try again in a moment", "動画を読み込み中です。少しあとでもう一度選んでください");
            return;
        }
        video = new WeakReference<>(player);
        videoMedia = new WeakReference<>(media);
        videoLength = PlayerEvents.durationOf(media);
        later(0);
    }

    static void check() {
        try {
            Object player = video.get();
            if (deadline == 0 && player == null) return;
            if (!on()) {
                forget();
                return;
            }
            long left;
            if (player == null) {
                left = deadline - clock.getAsLong();
                player = OnScreen.last();
            } else {
                Object media = player == OnScreen.last() ? OnScreen.media(player) : null;
                // The player closed, or plays another video: the wait is over without a pause.
                if (media == null || media != videoMedia.get()) {
                    forget();
                    return;
                }
                if (OnScreen.live(player)) {
                    // No length for now (Twitch loads the video again): it waits, the sound as it is.
                    later(END_CHECK_MILLIS);
                    return;
                }
                long length = PlayerEvents.durationOf(media);
                if (length < videoLength) {
                    forget(); // Shorter than it was: another video (a video still being recorded only grows).
                    return;
                }
                videoLength = length;
                Float rate = PlayerEvents.rateOf(player);
                left = (long) ((length - PlayerEvents.positionOf(media)) / (rate == null || rate <= 0 ? 1f : rate)) - BEFORE_END_MILLIS;
            }
            if (left <= 0) {
                stop(player);
            } else if (fades() && left <= FADE_MILLIS) {
                lower(player, left);
                later(Math.min(FADE_STEP_MILLIS, left));
            } else {
                restore();
                // A video's end is checked often, so a seek near it or a faster speed is still caught before it.
                long every = video.get() == null ? CHECK_MILLIS : left > 4 * END_CHECK_MILLIS ? END_CHECK_MILLIS : END_CHECK_CLOSE_MILLIS;
                later(Math.min(every, fades() ? left - FADE_MILLIS : left));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The timer ran out: [player]'s presenter (null when no player is left) pauses, and its sound comes back. */
    private static void stop(Object player) {
        deadline = 0;
        video.clear();
        if (player != null) {
            PlayerEvents.pause(player);
            if (app != null) Notice.show(app, "Sleep timer: paused", "スリープタイマーで止めました");
        }
        restore();
        yielded.clear();
    }

    /** The fade: [player]'s sound at the share of its volume that [left] is of the fade's length. */
    private static void lower(Object player, long left) {
        Object media = OnScreen.media(player);
        if (media == null || media == yielded.get()) return;
        if (faded.get() != media) {
            restore();
            faded = new WeakReference<>(media);
            before = PlayerEvents.volumeOf(media);
            lowered = before;
        }
        if (Math.abs(PlayerEvents.volumeOf(media) - lowered) > 0.01f) {
            // Someone else set the volume (Twitch's mute, say): theirs stays, and the fade gives this player up.
            faded.clear();
            yielded = new WeakReference<>(media);
            return;
        }
        lowered = before * left / FADE_MILLIS;
        PlayerEvents.setVolume(media, lowered);
    }

    /** Gives the faded player its volume back, unless someone else set it since the fade's last step. */
    private static void restore() {
        Object media = faded.get();
        faded.clear();
        if (media != null && Math.abs(PlayerEvents.volumeOf(media) - lowered) <= 0.01f) PlayerEvents.setVolume(media, before);
    }

    /** Turns the timer off, with the sound back as it was. */
    private static void forget() {
        deadline = 0;
        video.clear();
        restore();
        yielded.clear();
        OnScreen.main().removeCallbacks(CHECK);
    }

    private static void later(long millis) {
        OnScreen.main().removeCallbacks(CHECK);
        OnScreen.main().postDelayed(CHECK, Math.max(0, millis));
    }

    private static boolean fades() {
        return Settings.checked(Features.CHECK_PLAYBACK_SLEEP_TIMER_FADE);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
