/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class RestoredShufflePlaylistTest {
    private static final byte[] VALID = {10, 3, 'a', 'b', 'c'};
    private static final byte[] TRUNCATED = {10, 9, 'a', 'b'};
    private static final Object PANEL = new Object();

    /** Mirrors the native bridge: a complete message parses, anything else is a protobuf parse failure. */
    private static final class Queue implements StreamShuffleBoundary.RestoredPlaylist {
        final List<Object> commits = new ArrayList<>();
        boolean commitFails;

        @Override public Object rvxParseRestoredPlaylist(byte[] response) throws Exception {
            if (response.length != VALID.length || response[1] != VALID.length - 2) {
                throw new IOException("While parsing a protocol message, the input ended unexpectedly");
            }
            return PANEL;
        }

        @Override public void rvxCommitRestoredPlaylist(Object panel) {
            if (commitFails) throw new IllegalStateException("commit failed");
            commits.add(panel);
        }
    }

    @Test public void aCompleteSavedResponseCommitsItsPanel() {
        Queue queue = new Queue();

        StreamShuffleBoundary.restoreShufflePlaylist(queue, VALID);

        assertEquals(1, queue.commits.size());
        assertSame(PANEL, queue.commits.get(0));
    }

    @Test public void truncatedBytesNeverEscapeAndClearThePlaylist() {
        Queue queue = new Queue();

        StreamShuffleBoundary.restoreShufflePlaylist(queue, TRUNCATED);

        assertEquals(1, queue.commits.size());
        assertNull(queue.commits.get(0));
    }

    @Test public void aMissingSavedResponseClearsThePlaylist() {
        Queue queue = new Queue();

        StreamShuffleBoundary.restoreShufflePlaylist(queue, null);
        StreamShuffleBoundary.restoreShufflePlaylist(queue, new byte[0]);

        assertEquals(2, queue.commits.size());
        assertTrue(queue.commits.stream().allMatch(commit -> commit == null));
    }

    @Test public void aFailingCommitNeverEscapes() {
        Queue queue = new Queue();
        queue.commitFails = true;

        StreamShuffleBoundary.restoreShufflePlaylist(queue, VALID);

        assertTrue(queue.commits.isEmpty());
    }
}
