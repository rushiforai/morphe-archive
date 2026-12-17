/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

/** Rejects work from a previous submission even when the field contains the same text again. */
final class AssistantQuerySession {
    private long token;
    private boolean submitted;

    void submit() {
        token++;
        submitted = true;
    }

    long token() {
        return token;
    }

    boolean accepts(long resultToken) {
        return submitted && token == resultToken;
    }

    void invalidate() {
        submitted = false;
    }
}
