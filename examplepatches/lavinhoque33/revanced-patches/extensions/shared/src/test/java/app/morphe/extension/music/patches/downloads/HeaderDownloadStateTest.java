/*
 * Modified by lavin33, 2026-12-04.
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

    @Test public void tapsControlTransfersWithoutStartingRemoval() {
        assertEquals(Tap.MANAGE, tap(STREAM, true, false, false, false));
        assertEquals(Tap.PAUSE, tap(STREAM, false, true, false, true));
        assertEquals(Tap.PAUSE, tap(STREAM, false, true, true, true));
        assertEquals(Tap.RESUME, tap(STREAM, false, false, true, false));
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

    @Test public void controlsCoverTheArrowAndRespectCompletedCheckVisibility() {
        assertEquals(Look.CHECK, HeaderDownloadState.lookOf(true, true, Tap.MANAGE));
        assertEquals(Look.CONTROL, HeaderDownloadState.lookOf(false, true, Tap.MANAGE));
        for (boolean checks : new boolean[]{true, false}) {
            assertEquals(Look.CONTROL, HeaderDownloadState.lookOf(checks, false, Tap.PAUSE));
            assertEquals(Look.CONTROL, HeaderDownloadState.lookOf(checks, false, Tap.RESUME));
            assertEquals(Look.STOCK, HeaderDownloadState.lookOf(checks, false, Tap.DOWNLOAD));
            assertEquals(Look.STOCK, HeaderDownloadState.lookOf(checks, false, Tap.IN_PROGRESS));
        }
    }
}
