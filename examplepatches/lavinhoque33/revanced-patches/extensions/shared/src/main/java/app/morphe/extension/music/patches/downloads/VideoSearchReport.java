/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.StringJoiner;

/** Distinguishes a definite lack of direct streams from a failure to find or save them. */
final class VideoSearchReport {
    private final StringJoiner notes = new StringJoiner("; ");
    private boolean unavailable = true;

    void declined(String client, String reason) {
        notes.add(client + ": " + reason);
    }

    void failed(String client, String reason) {
        unavailable = false;
        notes.add(client + ": " + reason);
    }

    /** Morphe's download request returns no response for these explicit empty format lists. */
    void streamMissing(String client, @Nullable String outcome) {
        if ("no streamingData".equals(outcome) || "no adaptive formats".equals(outcome)) {
            declined(client, outcome);
        } else {
            failed(client, outcome == null ? "no response" : outcome);
        }
    }

    void offered(String client) {
        failed(client, "offered direct streams that could not be saved");
    }

    boolean definitelyUnavailable() {
        return unavailable;
    }

    String reason() {
        return notes.length() == 0 ? "no eligible direct-stream client" : notes.toString();
    }
}
