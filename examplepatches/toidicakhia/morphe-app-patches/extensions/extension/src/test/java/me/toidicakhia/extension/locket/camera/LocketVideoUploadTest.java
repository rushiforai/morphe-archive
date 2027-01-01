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
package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketVideoUploadTest {

    @TempDir
    File tempDir;

    @Test
    void trimIncludesTheSelectedEndFrameOnVariableFrameRateVideo() {
        LocketVideoTrim.Frames frames =
                new LocketVideoTrim.Frames(new long[] {0, 33_333, 75_000, 100_001, 144_500}, 170_000);

        assertNull(frames.range(0, 4));

        LocketVideoTrim.Range singleFrame = frames.range(1, 1);
        assertEquals(33_333, singleFrame.startUs);
        assertEquals(75_000, singleFrame.endUs);
        assertEquals(42, singleFrame.durationMs);

        LocketVideoTrim.Range throughEnd = frames.range(1, 4);
        assertEquals(33_333, throughEnd.startUs);
        assertEquals(Long.MIN_VALUE, throughEnd.endUs);
        assertEquals(137, throughEnd.durationMs);
    }

    @Test
    void trimRejectsInvalidFrameBoundariesInsteadOfLeakingArrayErrors() {
        LocketVideoTrim.Frames frames =
                new LocketVideoTrim.Frames(new long[] {0, 33_333}, 50_000);

        assertThrows(IllegalArgumentException.class, () -> frames.range(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> frames.range(1, 0));
        assertThrows(IllegalArgumentException.class, () -> frames.range(0, 2));
    }

    @Test
    void trimRejectsAnEmptyFrameList() {
        LocketVideoTrim.Frames frames = new LocketVideoTrim.Frames(new long[0], 0);

        assertThrows(IllegalArgumentException.class, () -> frames.range(0, 0));
    }

    static final class FailureWithExceptionField {
        final Throwable exception;

        FailureWithExceptionField(Throwable exception) {
            this.exception = exception;
        }

        @Override
        public String toString() {
            return "Failure(wrapped: " + exception.getMessage() + ")";
        }
    }

    @Test
    void transcodeFailureCauseUnwrapsThrowableAndResultWrappers() {
        IllegalStateException direct = new IllegalStateException("Video frame processing error");
        assertEquals(direct, LocketVideoUpload.transcodeFailureCause(direct));
        assertEquals(direct, LocketVideoUpload.transcodeFailureCause(new FailureWithExceptionField(direct)));
        assertNull(LocketVideoUpload.transcodeFailureCause(null));
        assertNull(LocketVideoUpload.transcodeFailureCause("Failure(text only)"));
    }

    @Test
    void abandonedTranscodeDefersCleanupUntilFinish() throws Exception {
        File draftDir = new File(tempDir, "draft");
        assertTrue(draftDir.mkdirs());
        File source = new File(draftDir, "capture.pending.raw.mp4");
        File transcodeVideo = new File(draftDir, "capture.transcode.mp4");
        File transcodePoster = new File(draftDir, "capture.transcode.jpg");
        File pendingVideo = new File(draftDir, "capture.pending.mp4");
        Files.write(source.toPath(), "raw".getBytes(StandardCharsets.UTF_8));
        Files.write(transcodeVideo.toPath(), "tx".getBytes(StandardCharsets.UTF_8));
        Files.write(transcodePoster.toPath(), "jpg".getBytes(StandardCharsets.UTF_8));
        Files.write(pendingVideo.toPath(), "fallback".getBytes(StandardCharsets.UTF_8));

        LocketVideoUpload.TranscodeSession session =
                new LocketVideoUpload.TranscodeSession(draftDir, source, transcodeVideo, transcodePoster, null);
        session.abandoned.set(true);
        session.releaseSourceWhenFinished();

        assertTrue(source.exists());
        assertTrue(transcodeVideo.exists());
        assertTrue(transcodePoster.exists());

        session.finish();

        assertFalse(source.exists());
        assertFalse(transcodeVideo.exists());
        assertFalse(transcodePoster.exists());
        assertTrue(pendingVideo.exists());
        assertTrue(draftDir.exists());
    }

    @Test
    void deferredDraftDeletionWaitsForRunningTranscode() throws Exception {
        File draftDir = new File(tempDir, "draft-fail");
        assertTrue(draftDir.mkdirs());
        File source = new File(draftDir, "capture.pending.raw.mp4");
        File transcodeVideo = new File(draftDir, "capture.transcode.mp4");
        File transcodePoster = new File(draftDir, "capture.transcode.jpg");
        Files.write(source.toPath(), "raw".getBytes(StandardCharsets.UTF_8));
        Files.write(transcodeVideo.toPath(), "tx".getBytes(StandardCharsets.UTF_8));
        Files.write(transcodePoster.toPath(), "jpg".getBytes(StandardCharsets.UTF_8));

        LocketVideoUpload.TranscodeSession session =
                new LocketVideoUpload.TranscodeSession(draftDir, source, transcodeVideo, transcodePoster, null);
        session.abandoned.set(true);
        session.deferDraftDeletion();

        assertTrue(draftDir.exists());
        assertTrue(transcodeVideo.exists());

        session.finish();

        assertFalse(draftDir.exists());
    }
}
