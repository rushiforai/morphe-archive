/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.player;

import app.morphe.extension.shared.utils.Logger;

/**
 * Guards the queue that YouTube Music fetches from the server when the app starts without a running player.
 * <p>
 * The server answers that request even when the account has nothing to resume. Stock 9.40 applies such an
 * empty queue anyway and shows a miniplayer without a track: black artwork, no title, a Replay button,
 * and next and previous disabled. Later stock versions skip an empty queue behind a server flag. This guard
 * skips it on every version that has the warm start restore and restores the queue saved on the device
 * instead, as the app already does when the server queue is empty in its other restore path.
 */
@SuppressWarnings("unused") // Injection point.
public final class WarmStartQueueGuard {
    private WarmStartQueueGuard() { }

    /**
     * Injection point. Called with the server queue of the warm start restore before it is applied.
     *
     * @param serverQueueEmpty whether the response has no queue entries.
     * @return true to abandon the restore like a failed fetch, false to restore the queue as stock does.
     */
    public static boolean shouldSkipRestore(boolean serverQueueEmpty) {
        if (serverQueueEmpty) {
            Logger.printDebug(() -> "WarmStartQueueGuard: server queue is empty, restoring from the device");
        }

        return serverQueueEmpty;
    }
}
