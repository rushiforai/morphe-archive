/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * A sleep timer in the music player's menu. After the time picked, or when the track playing ends,
 * Telegram's player is paused where it is, never closed and never moved to another track.
 *
 * <p>The time left is counted on the clock that keeps going while the phone sleeps. Nothing is
 * saved and no alarm is set, so the timer goes when Telegram's process does.
 */
public final class SleepTimer {
    private SleepTimer() {}

    /** The minutes the picker offers, in order. */
    static final int[] MINUTES = {5, 15, 30, 45, 60};

    private static final long MINUTE = 60_000L;
    /** How long to go between looks at the clock. */
    static final long TICK = 10_000L;
    /**
     * A timer noticed this late ran out while the phone slept with nothing playing. Playing keeps the
     * phone awake, so whatever plays now was started after it, and isn't paused.
     */
    static final long TOO_LATE = MINUTE;
    /** How long after a track was held at its end the player may still report that same end. */
    static final long HELD = 1_000L;

    /** Telegram's player, swapped out by tests. The real one calls the stubs the patch writes. */
    interface Telegram {
        /** The message playing or paused in the player, or null. */
        Object playing();

        /** Whether the player is paused, or has nothing in it. */
        boolean paused();

        /** Pauses the message, fading out first when asked to. */
        void pause(Object message, boolean fade);

        /** Moves the message back to its start without changing whether it plays. */
        void seekStart(Object message);
    }

    static Telegram telegram = new Telegram() {
        @Override public Object playing() { return Lyrics.playing(); }

        @Override public boolean paused() { return SleepTimer.paused(); }

        @Override public void pause(Object message, boolean fade) { SleepTimer.pause(message, fade); }

        @Override public void seekStart(Object message) { SleepTimer.seekStart(message); }
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable LOOK = SleepTimer::look;

    /** When to pause, on the clock that counts sleep too, or 0 with no time set. */
    private static long pauseAt;
    private static boolean atTrackEnd;
    private static WeakReference<Object> held = new WeakReference<>(null);
    private static long heldAt;

    /** Adds the timer to the player's menu, under Lyrics. */
    static void menu(Object options, View clicked) {
        if (!on()) return;
        try {
            Context context = clicked.getContext();
            int icon = context.getResources().getIdentifier("msg_autodelete", "drawable", context.getPackageName());
            Lyrics.addItem(options, icon, title(), () -> {
                try {
                    pick(context);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.LYRICS, "sleep timer picker", failure);
                }
            });
            HookStatus.counted(FamilyNames.LYRICS, "sleep timer menu item");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LYRICS, "sleep timer menu item", failure);
        }
    }

    /** The menu item's name and the picker's title, with what's left of a running timer. */
    static String title() {
        if (atTrackEnd) return L10n.t("Sleep timer: end of track");
        long left = left();
        return left > 0 ? L10n.f("Sleep timer: %d min left", (int) ((left + MINUTE - 1) / MINUTE)) : L10n.t("Sleep timer");
    }

    static void pick(Context context) {
        Activity activity = SideMenuPanel.activityOf(context);
        if (activity == null || activity.isFinishing()) return;
        List<CharSequence> rows = new ArrayList<>();
        for (int minutes : MINUTES) rows.add(L10n.f("%d minutes", minutes));
        rows.add(L10n.t("End of this track"));
        if (armed()) rows.add(L10n.t("Turn off timer"));
        Utils.dialogBuilder(activity)
                .setTitle(title())
                .setItems(rows.toArray(new CharSequence[0]), (shown, which) -> chosen(which))
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
    }

    private static void chosen(int which) {
        if (which < MINUTES.length) {
            start(MINUTES[which]);
        } else if (which == MINUTES.length) {
            startAtTrackEnd();
        } else {
            cancel();
            Utils.showToastShort(L10n.t("Sleep timer off"));
        }
    }

    static void start(int minutes) {
        cancel();
        if (!on()) return;
        pauseAt = SystemClock.elapsedRealtime() + minutes * MINUTE;
        next();
        HookStatus.counted(FamilyNames.LYRICS, "sleep timer set");
        Utils.showToastShort(L10n.f("Pausing in %d minutes", minutes));
    }

    static void startAtTrackEnd() {
        cancel();
        if (!on()) return;
        atTrackEnd = true;
        HookStatus.counted(FamilyNames.LYRICS, "sleep timer set");
        Utils.showToastShort(L10n.t("Pausing when this track ends"));
    }

    static void cancel() {
        MAIN.removeCallbacks(LOOK);
        pauseAt = 0;
        atTrackEnd = false;
    }

    static boolean armed() {
        return atTrackEnd || left() > 0;
    }

    private static long left() {
        return pauseAt == 0 ? 0 : pauseAt - SystemClock.elapsedRealtime();
    }

    private static void next() {
        MAIN.removeCallbacks(LOOK);
        MAIN.postDelayed(LOOK, Math.max(0, Math.min(TICK, left())));
    }

    private static void look() {
        if (pauseAt == 0) return;
        long left = left();
        if (left > 0 && on()) {
            next();
            return;
        }
        cancel();
        if (left > 0 || left < -TOO_LATE || !on()) return;
        try {
            Object playing = telegram.playing();
            if (playing == null || telegram.paused()) return;
            telegram.pause(playing, true);
            HookStatus.counted(FamilyNames.LYRICS, "sleep timer paused the player");
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LYRICS, "sleep timer pause", failure);
        }
    }

    /**
     * Asked when a song or voice message has played to its end, before Telegram moves on.
     *
     * @return true when the player was paused at the start of that track instead
     */
    public static boolean trackEnded() {
        try {
            Object playing = telegram.playing();
            if (playing == null) return false;
            // Pausing can have the player report the same end once more.
            if (held.get() == playing && SystemClock.elapsedRealtime() - heldAt < HELD) return true;
            if (!atTrackEnd) return false;
            cancel();
            if (!on()) return false;
            held = new WeakReference<>(playing);
            heldAt = SystemClock.elapsedRealtime();
            // Back to the start first: a player told to pause at its end stays ended, and play does nothing there.
            telegram.seekStart(playing);
            telegram.pause(playing, false);
            HookStatus.counted(FamilyNames.LYRICS, "sleep timer paused the player");
            return true;
        } catch (Throwable failure) {
            held.clear();
            HookStatus.threw(FamilyNames.LYRICS, "sleep timer at the end of a track", failure);
            return false;
        }
    }

    /** Whether the switch is on, this build has the timer and HushTelegram isn't paused. */
    static boolean on() {
        HookStatus.invoked(FamilyNames.LYRICS);
        try {
            return Utils.settingsReady() && Settings.SLEEP_TIMER.get() && PatchFamily.Capability.SLEEP_TIMER.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.LYRICS, "sleep timer switch", failure);
            return false;
        }
    }

    /** Forgets the timer and the track it held. For tests. */
    static void resetForTests() {
        cancel();
        held.clear();
        heldAt = 0;
    }

    /** Whether Telegram's player is paused. Replaced when patching. */
    public static boolean paused() { return true; }

    /** Pauses a message in Telegram's player. Replaced when patching. */
    public static void pause(Object message, boolean fade) {}

    /** Moves a message in Telegram's player back to its start. Replaced when patching. */
    public static void seekStart(Object message) {}
}
