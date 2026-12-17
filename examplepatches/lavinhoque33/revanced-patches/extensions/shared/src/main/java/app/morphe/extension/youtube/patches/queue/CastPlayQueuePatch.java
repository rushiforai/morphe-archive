/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-11-20.
 */

package app.morphe.extension.youtube.patches.queue;

import app.morphe.extension.youtube.cast.CastMenuLounge;
import app.morphe.extension.youtube.patches.CastingPatch;
import app.morphe.extension.youtube.settings.Settings;

public final class CastPlayQueuePatch {
    private CastPlayQueuePatch() {
    }

    /** The ad-free receiver does not support the native queue. */
    public static boolean disablePlayQueueDialog(boolean original) {
        return CastMenuLounge.isConnected() || useStockCastRestriction(original);
    }

    /** Called only on the remote video selection path. */
    public static boolean useStockCastRestriction(boolean original) {
        return original && !Settings.RESTORE_CAST_PLAY_QUEUE.get();
    }

    /** Called for the disconnect flag when both Casting and Restore Cast Play/Queue are included. */
    public static boolean disconnectOnVideoSelect(boolean original) {
        return useStockCastRestriction(original) && CastingPatch.disconnectCastOnVideoSelect(original);
    }
}
