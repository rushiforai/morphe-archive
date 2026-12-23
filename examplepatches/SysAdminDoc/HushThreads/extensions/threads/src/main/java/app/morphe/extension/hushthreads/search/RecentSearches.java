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
 * <p>460 adds a job that runs each time you come back to Threads. The first time, it sends the
 * searches saved on the phone to the servers. After that it swaps the phone's list for theirs, and a
 * search the servers were never told about is gone. The patch asks {@link #allowSync} where the job
 * starts, so while the switch is on the job waits and the list stays as it is. It runs the next time
 * you come back with the switch off.
 *
 * <p>With the switch off, HushThreads paused, the settings not read yet or anything thrown, both
 * answers are true and Threads saves and syncs as it always has.
 */
public final class RecentSearches {
    /** The step a failure is reported under. */
    static final String SAVE = "save a recent search";

    /** What's counted for each search kept out of Recent. */
    static final String SKIPPED = "kept out of Recent";

    /** The step a failure in {@link #allowSync} is reported under. */
    static final String SYNC = "sync recent searches";

    /** What's counted each time the job is held back. Apart from {@link #SKIPPED}, since nobody searched. */
    static final String HELD = "sync held back";

    private RecentSearches() {
    }

    /** First thing in the cache's add, the call that tells the servers and the messages search's add. False skips the method. */
    public static boolean keep() {
        return keepWhen(RecentSearches::switchedOn);
    }

    static boolean keepWhen(BooleanSupplier on) {
        return goAhead(on, SKIPPED, SAVE);
    }

    /** First thing in the job that sends the phone's searches to the servers and takes their list. False holds it back. */
    public static boolean allowSync() {
        return allowSyncWhen(RecentSearches::switchedOn);
    }

    static boolean allowSyncWhen(BooleanSupplier on) {
        return goAhead(on, HELD, SYNC);
    }

    private static boolean goAhead(BooleanSupplier on, String count, String step) {
        try {
            HookStatus.invoked(FamilyNames.DONT_SAVE_RECENT_SEARCHES);
            if (!on.getAsBoolean()) return true;
            HookStatus.counted(FamilyNames.DONT_SAVE_RECENT_SEARCHES, count);
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.DONT_SAVE_RECENT_SEARCHES, step, failure);
            return true;
        }
    }

    /** Reads no setting before they're ready. Paused, the switch reads as off. */
    private static boolean switchedOn() {
        return Utils.settingsReady() && Settings.DONT_SAVE_RECENT_SEARCHES.get();
    }
}
