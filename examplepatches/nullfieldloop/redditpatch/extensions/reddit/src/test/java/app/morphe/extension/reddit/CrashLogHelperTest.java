/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.file.Files;
import org.junit.Test;

public class CrashLogHelperTest {
    @Test
    public void writesReadsAndClearsLocalExceptionLogs() throws Exception {
        File tmpDir = Files.createTempDirectory("redditpatch-crashlog-test").toFile();
        File logFile = new File(tmpDir, CrashLogHelper.LOG_FILE_NAME);
        try {
            CrashLogHelper.installToFile(logFile);
            CrashLogHelper.logException("TEST", new IllegalStateException("boom"));

            String content = CrashLogHelper.readFile(logFile);
            assertTrue(content.contains("TEST"));
            assertTrue(content.contains("IllegalStateException: boom"));

            CrashLogHelper.clearLogs(null);
            assertEquals("", CrashLogHelper.readFile(logFile));
        } finally {
            logFile.delete();
            tmpDir.delete();
        }
    }
}
