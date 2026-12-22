/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.feed;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

import java.util.List;

/**
 * What holding the repost button under a post does (#39).
 *
 * <p>A tap on the button opens Threads' repost menu, and a hold starts a quote of the post. Every
 * layout's repost button hands both to one handler, and the patch asks this class first thing in
 * the handler's hold. With the switch on, the hold reposts the post the way the menu's Repost row
 * does: the menu's own model is built for the post, the same way the menu builds it, and its own
 * repost runs, so the count, the button's look and what Meta is sent are Threads' own.
 *
 * <p>Whether the menu would offer Repost is Threads' own choice of the menu's repost row, made again
 * for the post: Repost, Remove for a post you've already reposted, or a greyed Repost where Threads
 * won't let you. Where the menu would do anything but repost, the hold opens the menu instead, as a
 * tap does, and leaves the choice there: a post already reposted, one Threads won't let you repost
 * or asks about first, or one it hasn't loaded. A hold on a post Threads won't quote is left to Threads.
 * Off, paused, before the settings are ready, or a failure in here, and the hold quotes as it
 * always has.
 */
public final class HoldToRepost {
    static final String REPOSTED = "reposted on hold";
    /** Prefix for the count label of a hold that opened the menu; one label per fixed reason from whyNot(). */
    static final String TO_MENU = "opened the repost menu on hold: ";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left the hold to Threads: ";
    static final String FAILED = "couldn't repost straight away";

    /** The names Threads gives the repost menu's rows: Repost, Remove, and Repost greyed out. */
    static final String REPOST_ROW = "REPOST";
    static final String REMOVE_ROW = "REMOVE";
    static final String REPOST_OFF_ROW = "REPOST_DISABLED";

    private HoldToRepost() { }

    /**
     * Called first thing in the repost button's hold, with the handler, the post's kind and id,
     * whether Threads is about to open a quote, and the permalink flag Threads logs the hold with.
     * True when the hold is taken care of here, and the handler returns; false lets Threads quote.
     * Never throws.
     */
    public static boolean hold(Object handler, Object kind, String postId, boolean threadsQuotes, boolean chain) {
        try {
            HookStatus.invoked(FamilyNames.HOLD_TO_REPOST);
            // A post Threads won't quote gets at most a toast from the hold. That stays as it is.
            if (!threadsQuotes) return false;
            String off = offBecause();
            if (off != null) {
                HookStatus.counted(FamilyNames.HOLD_TO_REPOST, LEFT_TO_THREADS + off);
                return false;
            }
            String why;
            try {
                why = repostNow(handler, postId);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HOLD_TO_REPOST, "repost on hold", failure);
                why = FAILED;
            }
            if (why == null) {
                HookStatus.counted(FamilyNames.HOLD_TO_REPOST, REPOSTED);
                Logger.printDebug(() -> "Hold to repost: reposted");
                return true;
            }
            HookStatus.counted(FamilyNames.HOLD_TO_REPOST, TO_MENU + why);
            String reason = why;
            Logger.printDebug(() -> "Hold to repost: opened the repost menu, " + reason);
            openMenu(handler, kind, postId, chain);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HOLD_TO_REPOST, "hold to repost", failure);
            return false;
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HOLD_TO_REPOST.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }

    /** Reposts the post through the repost menu's own model. Null when it did, else why it didn't. */
    private static String repostNow(Object handler, String postId) {
        Object model = repostMenuModel(handler, postId);
        Object post = model == null ? null : post(model);
        String why = whyNot(model, post,
                model != null && asksFirst(model),
                post == null ? null : repostRow(repostRows(post)));
        if (why == null) repostWith(model);
        return why;
    }

    /**
     * Why the repost menu's model can't repost straight away, or null when it can: only when the menu
     * would offer Repost. A post already reposted is never reposted again (the menu offers to remove
     * it instead), and a row this doesn't know, or none, leaves the choice to the menu.
     */
    static String whyNot(Object model, Object post, boolean asksFirst, String row) {
        if (model == null) return "no repost menu";
        if (post == null) return "post not loaded";
        if (asksFirst) return "Threads asks first";
        if (REMOVE_ROW.equals(row)) return "already reposted";
        if (REPOST_OFF_ROW.equals(row)) return "repost turned off";
        if (!REPOST_ROW.equals(row)) return "no repost row";
        return null;
    }

    /** The name of the first repost row among the menu's [rows], or null when there's none. */
    static String repostRow(List<?> rows) {
        if (rows == null) return null;
        for (Object row : rows) {
            if (!(row instanceof Enum)) continue;
            String name = ((Enum<?>) row).name();
            if (name.equals(REPOST_ROW) || name.equals(REMOVE_ROW) || name.equals(REPOST_OFF_ROW)) return name;
        }
        return null;
    }

    /**
     * The repost menu's model for the post, built by the menu's own factory from the handler's
     * session and analytics module and the post's id. The patch writes it in.
     */
    static Object repostMenuModel(Object handler, String postId) {
        return null;
    }

    /** The post the menu's model loaded for its id, or null. The patch writes the read in. */
    static Object post(Object model) {
        return null;
    }

    /**
     * Whether the menu's Repost row would show Threads' check first instead of reposting. The patch
     * writes the read in.
     */
    static boolean asksFirst(Object model) {
        return false;
    }

    /**
     * The repost rows the menu's factory picks for the post (Repost, Remove or a greyed Repost), from
     * the post the way the factory picks them, in a new list. The patch writes the calls in.
     */
    static List<?> repostRows(Object post) {
        return null;
    }

    /** Runs the menu's Repost row's repost on its model. The patch writes the call in. */
    static void repostWith(Object model) {
    }

    /** Opens the repost menu for the post, as a tap on the repost button does. The patch writes the call in. */
    static void openMenu(Object handler, Object kind, String postId, boolean chain) {
    }
}
