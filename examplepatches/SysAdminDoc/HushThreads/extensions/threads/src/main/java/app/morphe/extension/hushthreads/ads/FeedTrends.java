/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.ads;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The trends ticker and the welcome card at the top of For you.
 *
 * <p>Neither comes with the feed's pages. The ticker, a row (or cards) of topics people are
 * talking about, has a query of its own: before each fetch Threads asks a server switch whether the
 * ticker is on, and when it isn't, posts an empty ticker and stops. The patch hands that answer to
 * {@link #ticker} right where Threads branches on it, so with the switch on the fetch takes
 * Threads' own way for a ticker that's off. The welcome card is fetched once by the feed's welcome
 * card use case, which asks {@link #welcomeCard} first and, told no, skips the fetch and finishes
 * as it would after it, so there's no card to draw.
 *
 * <p>Trending topic cards between posts are feed items, and {@link FeedAds}' trends rule takes
 * those out with the page filter.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and Threads' own answer
 * stands. Both are asked when Threads fetches, at start and on a refresh, so a change of the switch
 * shows after a restart.
 */
public final class FeedTrends {
    static final String TICKER_HIDDEN = "trends ticker kept from loading";
    static final String TICKER_OFF = "trends ticker already off in Threads";
    static final String WELCOME_HIDDEN = "welcome card kept from loading";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left to Threads: ";
    /** The outcome last logged, so a log line marks a change. */
    private static volatile String lastLogged;

    private FeedTrends() { }

    /**
     * Where the ticker's fetch branches on its server switch, with that switch's answer (0 or 1).
     * Answers the switch's answer, or false while Hide trends is on. Never throws.
     */
    public static boolean ticker(int threadsAnswer) {
        boolean on = threadsAnswer != 0;
        try {
            HookStatus.invoked(FamilyNames.HIDE_TRENDS);
            String off = offBecause();
            if (off != null) {
                HookStatus.counted(FamilyNames.HIDE_TRENDS, LEFT_TO_THREADS + off);
                log("ticker " + (on ? "shown, " : "off in Threads, ") + off);
                return on;
            }
            HookStatus.counted(FamilyNames.HIDE_TRENDS, on ? TICKER_HIDDEN : TICKER_OFF);
            log("ticker hidden");
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_TRENDS, "trends ticker", failure);
            return on;
        }
    }

    /**
     * Before the welcome card use case asks for the card. False while Hide trends is on, and the use
     * case then finishes without asking. Never throws.
     */
    public static boolean welcomeCard() {
        try {
            HookStatus.invoked(FamilyNames.HIDE_TRENDS);
            String off = offBecause();
            HookStatus.counted(FamilyNames.HIDE_TRENDS, off == null ? WELCOME_HIDDEN : LEFT_TO_THREADS + off);
            log(off == null ? "welcome card hidden" : "welcome card shown, " + off);
            return off != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_TRENDS, "welcome card", failure);
            return true;
        }
    }

    private static void log(String outcome) {
        if (outcome.equals(lastLogged)) return;
        lastLogged = outcome;
        Logger.printDebug(() -> "Feed trends: " + outcome);
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_TRENDS.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
