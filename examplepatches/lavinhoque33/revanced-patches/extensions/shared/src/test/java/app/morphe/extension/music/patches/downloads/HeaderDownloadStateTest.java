/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-10.
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.music.patches.downloads.HeaderDownloadState.Look;
import static app.morphe.extension.music.patches.downloads.HeaderDownloadState.Tap;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class HeaderDownloadStateTest {
    private static final boolean STREAM = true;
    private static final boolean DEVICE_FILES = false;

    private static Tap tap(boolean streamCopy, boolean saved, boolean streamRunning, boolean retained,
                           boolean running) {
        return HeaderDownloadState.tapOf(streamCopy, saved, streamRunning, retained, running);
    }

    @Test public void aListIsSavedOnceItsCopiesExistAndItsDownloadEnded() {
        assertTrue(HeaderDownloadState.isSaved(true, false));
    }

    @Test public void aRunningDownloadIsNotSavedYet() {
        assertFalse(HeaderDownloadState.isSaved(true, true));
    }

    @Test public void aListWithMissingCopiesIsNotSaved() {
        assertFalse(HeaderDownloadState.isSaved(false, false));
        assertFalse(HeaderDownloadState.isSaved(false, true));
    }

    @Test public void tapOnASavedStreamListOffersRemove() {
        assertEquals(Tap.REMOVE, tap(STREAM, true, false, false, false));
        assertEquals(Tap.REMOVE, tap(STREAM, true, false, true, false));
    }

    @Test public void tapOnARunningStreamDownloadOffersRemoveEvenBeforeAnythingIsKept() {
        assertEquals(Tap.REMOVE, tap(STREAM, false, true, false, true));
        assertEquals(Tap.REMOVE, tap(STREAM, false, true, true, true));
    }

    @Test public void tapOnAnIncompleteStreamListThatIsKeptOffersRemove() {
        assertEquals(Tap.REMOVE, tap(STREAM, false, false, true, false));
    }

    @Test public void tapOnARunningDownloadThatIsNotAStreamDownloadSaysInProgress() {
        assertEquals(Tap.IN_PROGRESS, tap(DEVICE_FILES, false, false, false, true));
        assertEquals(Tap.IN_PROGRESS, tap(STREAM, false, false, false, true));
    }

    @Test public void tapOnAListThatIsNeitherSavedKeptNorRunningDownloadsIt() {
        assertEquals(Tap.DOWNLOAD, tap(STREAM, false, false, false, false));
        assertEquals(Tap.DOWNLOAD, tap(DEVICE_FILES, false, false, false, false));
    }

    @Test public void deviceFilesOnlyNeverOffersRemoveForAStreamList() {
        assertEquals(Tap.DOWNLOAD, tap(DEVICE_FILES, true, false, false, false));
        assertEquals(Tap.DOWNLOAD, tap(DEVICE_FILES, true, false, true, false));
    }

    @Test public void aSavedListWithCheckmarksOnShowsTheCheck() {
        assertEquals(Look.CHECK, HeaderDownloadState.lookOf(true, true, Tap.REMOVE));
        assertEquals(Look.CHECK, HeaderDownloadState.lookOf(true, true, Tap.DOWNLOAD));
    }

    @Test public void aListThatRemovesButIsNotSavedShowsTheRemoveIconNotTheArrow() {
        // A running download, an interrupted one and one that lost a copy: the plain arrow must not remove.
        assertEquals(Look.REMOVE_ICON, HeaderDownloadState.lookOf(true, false, Tap.REMOVE));
        assertEquals(Look.REMOVE_ICON, HeaderDownloadState.lookOf(false, false, Tap.REMOVE));
    }

    @Test public void aSavedListWithCheckmarksOffShowsTheRemoveIconBecauseItsTapRemoves() {
        assertEquals(Look.REMOVE_ICON, HeaderDownloadState.lookOf(false, true, Tap.REMOVE));
    }

    @Test public void aListWhoseTapDoesNotRemoveKeepsTheStockArrow() {
        assertEquals(Look.STOCK, HeaderDownloadState.lookOf(true, false, Tap.DOWNLOAD));
        assertEquals(Look.STOCK, HeaderDownloadState.lookOf(true, false, Tap.IN_PROGRESS));
        assertEquals(Look.STOCK, HeaderDownloadState.lookOf(false, true, Tap.DOWNLOAD));
    }

    @Test public void theArrowIsNeverShownWhenTheTapRemoves() {
        for (boolean streamCopy : new boolean[]{true, false}) {
            for (int bits = 0; bits < 16; bits++) {
                boolean saved = (bits & 1) != 0;
                boolean streamRunning = (bits & 2) != 0;
                boolean retained = (bits & 4) != 0;
                boolean running = streamRunning || (bits & 8) != 0;

                Tap tap = tap(streamCopy, saved && !running, streamRunning, streamCopy && retained, running);
                for (boolean checkmarks : new boolean[]{true, false}) {
                    Look look = HeaderDownloadState.lookOf(checkmarks, saved && !running, tap);
                    if (tap == Tap.REMOVE) assertTrue(look != Look.STOCK);
                    if (look == Look.REMOVE_ICON) assertEquals(Tap.REMOVE, tap);
                }
            }
        }
    }
}
