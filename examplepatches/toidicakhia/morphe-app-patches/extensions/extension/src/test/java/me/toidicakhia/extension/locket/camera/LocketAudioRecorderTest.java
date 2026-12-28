/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Tests for extension-side microphone capture decisions and alignment.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketAudioRecorderTest {

    @TempDir
    File tempDir;

    @Test
    void captureRequiresEnabledToggleAndPermission() {
        assertTrue(LocketAudioRecorder.resolveShouldCapture(false, true, true, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(true, true, true, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(false, false, true, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(false, true, false, true));
        assertFalse(LocketAudioRecorder.resolveShouldCapture(false, true, true, false));
    }

    @Test
    void audioOffsetMatchesStartLatencyAndIsBounded() {
        assertEquals(0L, LocketAudioRecorder.resolveAudioOffsetUs(0L, 5L));
        assertEquals(125_000L, LocketAudioRecorder.resolveAudioOffsetUs(1_000_000L, 126_000_000L));
        assertEquals(-75_000L, LocketAudioRecorder.resolveAudioOffsetUs(100_000_000L, 25_000_000L));
        assertEquals(2_000_000L,
                LocketAudioRecorder.resolveAudioOffsetUs(1_000_000L, 9_000_000_000L));
        assertEquals(-2_000_000L,
                LocketAudioRecorder.resolveAudioOffsetUs(9_000_000_000L, 1_000_000L));
    }

    @Test
    void backupVerificationRejectsEmptyOrTruncatedCopies() throws Exception {
        File backup = new File(tempDir, "orig.mp4");
        Files.write(backup.toPath(), "original-video".getBytes(StandardCharsets.UTF_8));
        long size = backup.length();

        assertTrue(LocketAudioRecorder.isBackupVerified(backup, size, -1L));
        assertTrue(LocketAudioRecorder.isBackupVerified(backup, size, size));
        assertFalse(LocketAudioRecorder.isBackupVerified(backup, size, size + 1L));
        assertFalse(LocketAudioRecorder.isBackupVerified(backup, size - 1L, -1L));
        assertFalse(LocketAudioRecorder.isBackupVerified(backup, 0L, -1L));
    }

    @Test
    void writeWithBackupRestoresOriginalOnWriteFailure() throws Exception {
        File target = new File(tempDir, "target.mp4");
        File backup = new File(tempDir, "backup.mp4");
        File merged = new File(tempDir, "merged.mp4");
        Files.write(target.toPath(), "original-video".getBytes(StandardCharsets.UTF_8));
        Files.write(backup.toPath(), "original-video".getBytes(StandardCharsets.UTF_8));
        Files.write(merged.toPath(), "merged-video-data".getBytes(StandardCharsets.UTF_8));

        AtomicInteger opens = new AtomicInteger();
        AtomicReference<Throwable> error = new AtomicReference<>();
        int result = LocketAudioRecorder.writeWithBackup(backup, merged, () -> {
            // Simulate "wt" truncation on open, then I/O failure during the first write.
            FileOutputStream fos = new FileOutputStream(target, false);
            if (opens.getAndIncrement() == 0) {
                return new FilterOutputStream(fos) {
                    @Override
                    public void write(byte[] b, int off, int len) throws IOException {
                        throw new IOException("simulated write failure");
                    }
                };
            }
            return fos;
        }, error);

        assertEquals(LocketAudioRecorder.WRITE_FAILED_RESTORED, result);
        assertEquals("original-video", new String(Files.readAllBytes(target.toPath()), StandardCharsets.UTF_8));
        assertTrue(error.get() instanceof IOException);
    }

    @Test
    void writeWithBackupReportsRestoreFailureSoBackupIsRetained() throws Exception {
        File target = new File(tempDir, "target.mp4");
        File backup = new File(tempDir, "backup.mp4");
        File merged = new File(tempDir, "merged.mp4");
        Files.write(target.toPath(), "original-video".getBytes(StandardCharsets.UTF_8));
        Files.write(backup.toPath(), "original-video".getBytes(StandardCharsets.UTF_8));
        Files.write(merged.toPath(), "merged-video-data".getBytes(StandardCharsets.UTF_8));

        AtomicInteger opens = new AtomicInteger();
        int result = LocketAudioRecorder.writeWithBackup(backup, merged, () -> {
            if (opens.getAndIncrement() == 0) {
                return new FilterOutputStream(new FileOutputStream(target, false)) {
                    @Override
                    public void write(byte[] b, int off, int len) throws IOException {
                        throw new IOException("simulated write failure");
                    }
                };
            }
            throw new IOException("simulated restore failure");
        }, null);

        assertEquals(LocketAudioRecorder.WRITE_FAILED_RESTORE_FAILED, result);
    }
}
