/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.tabs;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The red dot or count on the Activity (heart) tab of the bottom bar.
 *
 * <p>Each tab of the bar is an item Threads asks for its badge: none, a dot, or a number. The patch
 * puts {@link #badge} at the end of every such answer, with the tab it belongs to. For the Activity
 * tab, while the switch is on, the answer becomes Threads' own "no badge", so the bar draws the
 * heart without a dot or number. Every other tab, Messages included, keeps its badge, and so does
 * Activity itself: new replies and likes are still there when you open it.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and Threads' badge goes back
 * unchanged. The bar keeps what it drew until something on it changes, so a change of the switch
 * waits for a restart.
 */
public final class ActivityBadge {
    /** The Activity tab's screen name, one of the names Threads gives each tab of the bottom bar. */
    static final String ACTIVITY_TAB = "ig_text_newsfeed_you";
    static final String HIDDEN = "hid the Activity tab's badge";
    /** Counted when the Activity tab had no badge to hide. */
    static final String NONE = "the Activity tab had no badge";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left the Activity badge to Threads: ";
    /** The outcome last logged. Threads asks each time it draws the bar, so a log line marks a change. */
    private static volatile String lastLogged;

    private ActivityBadge() { }

    /**
     * At the end of a tab's badge getter, with the tab and the badge Threads is about to answer.
     * Answers Threads' "no badge" for the Activity tab while the switch is on, and Threads' badge
     * otherwise. Never throws.
     */
    public static Object badge(Object tab, Object badge) {
        try {
            return decide(tabName(tab), noBadge(), badge);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_ACTIVITY_BADGE, "Activity tab", failure);
            return badge;
        }
    }

    /**
     * The badge to answer for the tab named {@code name}, given Threads' "no badge" {@code none}
     * and the badge Threads had. Kept apart from Threads' reads so it can be checked on its own.
     */
    static Object decide(String name, Object none, Object badge) {
        try {
            if (!ACTIVITY_TAB.equals(name)) return badge;
            HookStatus.invoked(FamilyNames.HIDE_ACTIVITY_BADGE);
            if (none == null || badge == none) {
                HookStatus.counted(FamilyNames.HIDE_ACTIVITY_BADGE, NONE);
                return badge;
            }
            String off = offBecause();
            HookStatus.counted(FamilyNames.HIDE_ACTIVITY_BADGE, off == null ? HIDDEN : LEFT_TO_THREADS + off);
            String outcome = off == null ? "the Activity tab shows no badge"
                    : "the Activity tab shows Threads' badge, " + off;
            if (!outcome.equals(lastLogged)) {
                lastLogged = outcome;
                Logger.printDebug(() -> "Activity badge: " + outcome);
            }
            return off == null ? none : badge;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_ACTIVITY_BADGE, "Activity tab", failure);
            return badge;
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_ACTIVITY_BADGE.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }

    /**
     * The screen name of the tab a bottom bar item stands for, such as {@code ig_text_newsfeed_you}
     * or {@code ig_text_feed_slide_inbox}, or null for anything else. The patch writes Threads' own
     * reads in.
     */
    static String tabName(Object tab) {
        return null;
    }

    /** Threads' one "no badge" value, or null before the patch writes its read in. */
    static Object noBadge() {
        return null;
    }
}
