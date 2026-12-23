/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.metaai;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * The ways into Meta AI that Threads' own controls leave. Muting @meta.ai, marking its posts Not
 * interested and hiding its replies take care of what it posts, but Threads still offers to ask it
 * things: Ask Meta AI on a trend's search results and in search suggestions, the Ask Meta AI button
 * in an empty inbox, the offer and the tip to ask it about a post on the post's page, and Ask Meta
 * AI at the top of a post's menu.
 *
 * <p>Each composable that draws one of the first four asks {@link #hides} first thing, and on a
 * yes returns before it draws anything. Search suggestions come from the server as a list, and
 * the list Threads shows asks {@link #hidesSuggestion} about each item's key, so a Meta AI
 * suggestion is skipped the way Threads skips a duplicate. The post menu asks {@link #menuRow}
 * where it reads whether Ask Meta AI is turned on for this build of Threads, and a no leaves that
 * row out. Search, the inbox, the post page and the menu's other rows stay as they are.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and Threads shows them as it
 * would have. Threads asks each time it draws or builds one, so a change of the switch shows the
 * next time one comes up.
 */
public final class MetaAi {
    static final String HIDDEN = "hid ";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left Meta AI to Threads: ";
    /** What Threads puts in front of the key of a search suggestion that asks Meta AI. */
    static final String SUGGESTION_KEY = "MetaAiSuggestion-";
    static final String SEARCH_SUGGESTION = "search suggestion";
    static final String POST_MENU = "post menu row";
    /** The outcome last logged. Threads asks for every one it draws, so a log line marks a change. */
    private static volatile String lastLogged;

    private MetaAi() { }

    /**
     * First thing in the composable that draws a Meta AI entry point, named by {@code surface}. True
     * returns before it draws anything. Never throws.
     */
    public static boolean hides(String surface) {
        HookStatus.invoked(FamilyNames.HIDE_META_AI);
        return decide(surface);
    }

    /**
     * In the loop that builds the search suggestions Threads shows, with the key of each item. True
     * for a Meta AI suggestion while the switch is on, and the loop skips it. Every other key, and
     * a null one, is false and counts nothing. Never throws.
     */
    public static boolean hidesSuggestion(String key) {
        HookStatus.invoked(FamilyNames.HIDE_META_AI);
        try {
            if (key == null || !key.startsWith(SUGGESTION_KEY)) return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_META_AI, SEARCH_SUGGESTION, failure);
            return false;
        }
        return decide(SEARCH_SUGGESTION);
    }

    /**
     * Where the post menu's builder reads whether Ask Meta AI is on in this build of Threads, with
     * Threads' answer, 1 for yes. No while the switch is on, which leaves the row out of the menu,
     * and Threads' answer otherwise. A no from Threads counts nothing. Never throws.
     */
    public static boolean menuRow(int threads) {
        HookStatus.invoked(FamilyNames.HIDE_META_AI);
        if (threads == 0) return false;
        return !decide(POST_MENU);
    }

    /** Whether to hold back the entry point named {@code surface}, counted as held back or left. Never throws. */
    private static boolean decide(String surface) {
        try {
            String off = offBecause();
            HookStatus.counted(FamilyNames.HIDE_META_AI, off == null ? HIDDEN + surface : LEFT_TO_THREADS + off);
            String outcome = off == null ? "hidden" : "shown, " + off;
            if (!outcome.equals(lastLogged)) {
                lastLogged = outcome;
                Logger.printDebug(() -> "Meta AI entry points: " + outcome);
            }
            return off == null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_META_AI, String.valueOf(surface), failure);
            return false;
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_META_AI.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
