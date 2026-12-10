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

/**
 * What holding the repost button under a post does (#39).
 *
 * <p>A tap on the button opens Threads' repost menu, and a hold starts a quote of the post. Every
 * layout's repost button hands both to one handler, and the patch asks this class first thing in
 * the handler's hold. With the switch on, the hold reposts the post the way the menu's Repost row
 * does: the menu's own model is built for the post, the same way the menu builds it, and its own
 * repost runs, so the count, the button's look and what Meta is sent are Threads' own.
 *
 * <p>Where the menu would do more than repost, the hold opens the menu instead, as a tap does, and
 * leaves the choice there: a post already reposted (the menu offers Remove), a post Threads asks
 * about first, or a post it hasn't loaded. A hold on a post Threads won't quote is left to Threads.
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
                post == null ? null : reposted(post));
        if (why == null) repostWith(model);
        return why;
    }

    /**
     * Why the repost menu's model can't repost straight away, or null when it can. A post already
     * reposted is never reposted again: the menu offers to remove it instead.
     */
    static String whyNot(Object model, Object post, boolean asksFirst, Boolean reposted) {
        if (model == null) return "no repost menu";
        if (post == null) return "post not loaded";
        if (asksFirst) return "Threads asks first";
        if (Boolean.TRUE.equals(reposted)) return "already reposted";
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
     * Whether you've already reposted the post, as the menu reads it to choose between Repost and
     * Remove, or null when the post doesn't say. The patch writes the reads in.
     */
    static Boolean reposted(Object post) {
        return null;
    }

    /** Runs the menu's Repost row's repost on its model. The patch writes the call in. */
    static void repostWith(Object model) {
    }

    /** Opens the repost menu for the post, as a tap on the repost button does. The patch writes the call in. */
    static void openMenu(Object handler, Object kind, String postId, boolean chain) {
    }
}
