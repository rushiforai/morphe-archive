/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.zaxor.extension.threads.feed;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;
import app.zaxor.extension.threads.shared.settings.Setting;

/**
 * The "Interested in this post?" card under some posts, and its search twin, "Is this relevant to
 * your search?".
 *
 * <p>Threads asks these to tune what it recommends: a title with two buttons (Interested and Not
 * interested, or Yes and No) and an X. One Compose function draws both, called from the list of
 * parts that makes up a post. The patch asks {@link #show} first thing in that function, and while
 * the switch is on the answer is no and the function returns before drawing anything, so the card
 * is gone and the post below moves up. Nothing is answered for you: a card that isn't drawn can't
 * be tapped, and Threads gets no Interested or Not interested from it.
 *
 * <p>Off, paused, before the settings are ready, or a failure in here, and the card is drawn. The
 * answer is read each time Threads draws a post, so a change of the switch shows on posts as they
 * come onto the screen.
 */
public final class InterestPrompts {
    static final String HIDDEN = "hid an interest prompt";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left the interest prompt to Threads: ";
    /** The outcome last logged. Threads asks for every card it draws, so a log line marks a change. */
    private static volatile String lastLogged;

    private InterestPrompts() { }

    /** First thing in the function that draws the card. False while the switch is on. Never throws. */
    public static boolean show() {
        try {
            HookStatus.invoked(FamilyNames.HIDE_INTEREST_PROMPTS);
            String off = offBecause();
            HookStatus.counted(FamilyNames.HIDE_INTEREST_PROMPTS, off == null ? HIDDEN : LEFT_TO_THREADS + off);
            String outcome = off == null ? "hidden" : "shown, " + off;
            if (!outcome.equals(lastLogged)) {
                lastLogged = outcome;
                Logger.printDebug(() -> "Interest prompt: " + outcome);
            }
            return off != null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_INTEREST_PROMPTS, "interest prompt", failure);
            return true;
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.HIDE_INTEREST_PROMPTS.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }
}
