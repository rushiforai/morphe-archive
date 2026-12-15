/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class NativeClipFilesTest {
    @Rule public TemporaryFolder cache = new TemporaryFolder();

    @Test
    public void reopeningCacheRemovesAbandonedClipsButKeepsUnrelatedAndNewFiles() throws IOException {
        NativeClipFiles previousProcess = new NativeClipFiles(cache.getRoot());
        File abandonedReady = previousProcess.create();
        File abandonedPending = previousProcess.create();
        File unrelatedWav = cache.newFile("preview.wav");
        File unrelatedCache = cache.newFile("vot_clip_preview.mp3");
        File unrelatedDirectory = cache.newFolder("vot_clip_resources.wav");

        NativeClipFiles currentProcess = new NativeClipFiles(cache.getRoot());
        File current = currentProcess.create();
        File next = currentProcess.create();

        assertFalse(abandonedReady.exists());
        assertFalse(abandonedPending.exists());
        assertTrue(unrelatedWav.isFile());
        assertTrue(unrelatedCache.isFile());
        assertTrue(unrelatedDirectory.isDirectory());
        assertTrue(current.isFile());
        assertTrue(next.isFile());
    }
}
