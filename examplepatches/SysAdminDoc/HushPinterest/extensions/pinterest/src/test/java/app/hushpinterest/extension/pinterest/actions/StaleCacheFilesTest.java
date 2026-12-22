/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class StaleCacheFilesTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    private static final long NOW = 1_800_000_000_000L;

    private File file(File dir, String name, long modified) throws IOException {
        File file = new File(dir, name);
        Files.write(file.toPath(), new byte[] {1});
        assertTrue(file.setLastModified(modified));
        return file;
    }

    @Test public void onlyFilesAnHourOldThatNobodyKeepsGo() throws Exception {
        File dir = temporary.newFolder("cache");
        File old = file(dir, "1.video", NOW - StaleCacheFiles.AGE_MS);
        File older = file(dir, "2.audio", NOW - 3 * StaleCacheFiles.AGE_MS);
        File kept = file(dir, "3.video", NOW - 3 * StaleCacheFiles.AGE_MS);
        File young = file(dir, "4.video", NOW - StaleCacheFiles.AGE_MS + 1000);
        File ahead = file(dir, "5.video", NOW + StaleCacheFiles.AGE_MS);
        File folder = new File(dir, "6.d");
        assertTrue(folder.mkdir());
        assertTrue(folder.setLastModified(NOW - 3 * StaleCacheFiles.AGE_MS));

        assertEquals(2, StaleCacheFiles.sweep(dir, NOW, "3.video"::equals));
        assertFalse(old.exists());
        assertFalse(older.exists());
        assertTrue("one the caller keeps stays", kept.exists());
        assertTrue("younger than an hour stays", young.exists());
        assertTrue("a time ahead of now is a clock that moved", ahead.exists());
        assertTrue("folders aren't touched", folder.isDirectory());
    }

    @Test public void aMissingFolderSweepsNothing() {
        assertEquals(0, StaleCacheFiles.sweep(null, NOW, name -> false));
        assertEquals(0, StaleCacheFiles.sweep(new File(temporary.getRoot(), "none"), NOW, name -> false));
    }
}
