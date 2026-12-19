/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.function.Function;

/** What {@link PillAvailability} decides. Pure rules, so they can be tested without Android. */
final class PillAvailabilityLogic {
    private PillAvailabilityLogic() {}

    /**
     * Resolve the copy for the playing ID, or the initial response ID before a track starts.
     * A prefetched response must not light the pill of an unrelated playing track.
     */
    @Nullable
    static String videoWithCopy(@Nullable String playing, @Nullable String response, Function<String, String> copyOf) {
        String id = playing != null && !playing.isEmpty() ? playing : response;
        return id == null || id.isEmpty() ? null : copyOf.apply(id);
    }

    /**
     * An answer of the app's own checks, true for available, stays true; a false one is overruled for a video with a
     * copy and only for it.
     */
    static boolean opens(boolean appsAnswer, boolean videoHasCopy) {
        return appsAnswer || videoHasCopy;
    }

    /**
     * The pill's look. A video copy keeps it lit. An online-video hybrid clip (saved audio beside an online video)
     * is lit while online; offline its video cannot come, so it is not offered: the pill is dim unless the clip
     * shows the video already, where the app's look stands so the press back to Song still works.
     */
    static boolean look(boolean appsAnswer, boolean videoHasCopy, boolean hybrid, boolean online,
                        boolean videoMode) {
        if (videoHasCopy) return true;
        if (!hybrid) return appsAnswer;

        return online || videoMode && appsAnswer;
    }

    /**
     * Whether the app's own switch flips an online-video hybrid clip in place: online in both directions, offline
     * only back to Song, the saved audio.
     */
    static boolean hybridSwitches(boolean online, boolean videoMode) {
        return online || videoMode;
    }
}
