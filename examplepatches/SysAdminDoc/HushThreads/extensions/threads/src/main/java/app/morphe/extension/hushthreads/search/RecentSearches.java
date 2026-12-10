/*
 * Forked from https://github.com/SysAdminDoc/HushGram at da5815b6 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.morphe.extension.hushthreads.search;

import java.util.function.BooleanSupplier;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * What the Don't save recent searches patch asks before Threads remembers a search.
 *
 * <p>When you open a result from Search or search for a word, Threads does two things to remember
 * it: it puts it at the top of its recent searches cache, which Search's Recent list shows, and it
 * tells Meta's servers, which keep Recent for your account. The search in messages keeps a Recent
 * list of its own and tells the servers about it in the same call. The patch asks {@link #keep}
 * first in all three, and a false skips the method, so nothing new reaches Recent while the switch
 * is on. Searches already there stay until you clear them, and searching itself works as before.
 *
 * <p>With the switch off, HushThreads paused, the settings not read yet or anything thrown, the
 * answer is true and Threads saves the search as it always has.
 */
public final class RecentSearches {
    /** The step a failure is reported under. */
    static final String SAVE = "save a recent search";

    /** What's counted for each search kept out of Recent. */
    static final String SKIPPED = "kept out of Recent";

    private RecentSearches() {
    }

    /** First thing in the cache's add, the call that tells the servers and the messages search's add. False skips the method. */
    public static boolean keep() {
        return keepWhen(RecentSearches::switchedOn);
    }

    static boolean keepWhen(BooleanSupplier on) {
        try {
            HookStatus.invoked(FamilyNames.DONT_SAVE_RECENT_SEARCHES);
            if (!on.getAsBoolean()) return true;
            HookStatus.counted(FamilyNames.DONT_SAVE_RECENT_SEARCHES, SKIPPED);
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DONT_SAVE_RECENT_SEARCHES, SAVE, failure);
            return true;
        }
    }

    /** Reads no setting before they're ready. Paused, the switch reads as off. */
    private static boolean switchedOn() {
        return Utils.settingsReady() && Settings.DONT_SAVE_RECENT_SEARCHES.get();
    }
}
