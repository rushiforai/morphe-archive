/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-27.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.spoof;

import java.io.IOException;

/** A complete stream response that explicitly refused playback and contained no media. */
public final class StreamAccessDeniedException extends IOException {
    StreamAccessDeniedException() {
        super("Stream access denied");
    }

    /** Enabled only when both the loader and the player can report the refusal without retrying it. */
    static boolean isPatchIncluded() {
        return false;
    }

    /** The player can wrap a data source failure before reporting it. */
    @SuppressWarnings("unused")
    public static boolean isStreamDenial(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof StreamAccessDeniedException) return true;
        }
        return false;
    }
}
