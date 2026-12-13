/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.notifications;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * Threads' "Turn on notifications" prompts: the "Your notifications are off" card in Activity, and
 * the ones Meta sends as promotions, in chat after you share a post or reply, or as a sheet when
 * you open Activity or come back to Threads.
 *
 * <p>Threads paces them all through one pacer per kind of prompt, which reads when you last saw or
 * dismissed one. The patch hands the pacer's answer to {@link #activity} where Activity branches on
 * it, and to {@link #promotion} where the promotions' pacing filter returns it, after the filter
 * has logged it. While the switch is on a yes becomes a no, which Threads takes the way it takes
 * its own pacing, so the prompt isn't drawn. Nothing about notifications changes: the permission,
 * the push registration and what Threads reports stay as they are.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and Threads gets its own
 * answer back. Threads asks each time it decides, so a change of the switch shows the next time a
 * prompt is due.
 */
public final class NotificationPrompts {
    static final String HELD_BACK_ACTIVITY = "held back the notification prompt in Activity";
    static final String HELD_BACK = "held back a notification prompt";
    /** Counted when Threads' own pacing had already said no. */
    static final String NO_PROMPT = "Threads had no notification prompt to show";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left the notification prompt to Threads: ";
    /** The outcome last logged. Threads asks on every check, so a log line marks a change. */
    private static volatile String lastLogged;

    private NotificationPrompts() { }

    /**
     * Where Activity branches on whether its notification card may show, with Threads' answer, 1 for
     * yes. Answers no while the switch is on, and Threads' answer otherwise. Never throws.
     */
    public static boolean activity(int threads) {
        return decide(threads, "Activity notification prompt", HELD_BACK_ACTIVITY);
    }

    /**
     * Where the pacing filter of Threads' notification promotions returns, with its answer, 1 for
     * yes. Answers no while the switch is on, and Threads' answer otherwise. Never throws.
     */
    public static boolean promotion(int threads) {
        return decide(threads, "notification prompt filter", HELD_BACK);
    }

    private static boolean decide(int threads, String hook, String heldBack) {
        boolean show = threads != 0;
        try {
            HookStatus.invoked(FamilyNames.HIDE_NOTIFICATION_PROMPTS);
            if (!show) {
                HookStatus.counted(FamilyNames.HIDE_NOTIFICATION_PROMPTS, NO_PROMPT);
                return false;
            }
            String off = offBecause();
            HookStatus.counted(FamilyNames.HIDE_NOTIFICATION_PROMPTS, off == null ? heldBack : LEFT_TO_THREADS + off);
            String outcome = off == null ? hook + " held back" : hook + " left to Threads, " + off;
            if (!outcome.equals(lastLogged)) {
                lastLogged = outcome;
                Logger.printDebug(() -> "Notification prompts: " + outcome);
            }
            return off != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_NOTIFICATION_PROMPTS, hook, failure);
            return show;
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_NOTIFICATION_PROMPTS.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
